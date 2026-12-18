import java.io.*;
import java.net.*;
import java.util.concurrent.*;
import javax.net.ssl.HttpsURLConnection;

/**
 * Simple reverse proxy: listens on 127.0.0.1:8123, forwards each request
 * to https://mirrors.cloud.tencent.com/nexus/repository/maven-public/<path>
 * using the JVM's (working) TLS stack, and streams the response back.
 */
public class MavenProxy {
    static final String BACKEND = "https://mirrors.cloud.tencent.com/nexus/repository/maven-public";
    static final int PORT = 8123;
    static final int THREADS = 64;

    public static void main(String[] args) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(THREADS);
        try (ServerSocket ss = new ServerSocket(PORT, 200, InetAddress.getByName("127.0.0.1"))) {
            System.out.println("MavenProxy listening on " + PORT);
            while (true) {
                Socket s = ss.accept();
                pool.submit(() -> handle(s));
            }
        }
    }

    static void handle(Socket s) {
        try {
            s.setSoTimeout(120000);
            InputStream in = s.getInputStream();
            OutputStream out = s.getOutputStream();
            BufferedReader br = new BufferedReader(new InputStreamReader(in));
            String reqLine = br.readLine();
            if (reqLine == null) { s.close(); return; }
            String[] parts = reqLine.split(" ");
            System.out.println("[" + Thread.currentThread().getName() + "] " + reqLine);
            if (parts.length < 2) { s.close(); return; }
            String method = parts[0];
            String path = parts[1];
            // read headers
            String line;
            long contentLength = 0;
            while ((line = br.readLine()) != null && !line.isEmpty()) {
                if (line.toLowerCase().startsWith("content-length:")) {
                    contentLength = Long.parseLong(line.split(":")[1].trim());
                }
            }
            byte[] body = new byte[0];
            if (contentLength > 0 && ("PUT".equals(method) || "POST".equals(method))) {
                body = new byte[(int) contentLength];
                readFully(in, body);
            }
            URL url = new URL(BACKEND + path);
            HttpURLConnection c = (HttpURLConnection) url.openConnection();
            c.setRequestMethod(method);
            c.setConnectTimeout(30000);
            c.setReadTimeout(120000);
            c.setInstanceFollowRedirects(false);
            if (body.length > 0) {
                c.setDoOutput(true);
                c.getOutputStream().write(body);
            }
            int code = c.getResponseCode();
            StringBuilder head = new StringBuilder();
            head.append("HTTP/1.1 ").append(code).append(" ").append(c.getResponseMessage()).append("\r\n");
            boolean chunked = false;
            for (int i = 0; ; i++) {
                String h = c.getHeaderFieldKey(i);
                if (h == null) break;
                String v = c.getHeaderField(i);
                String hl = h.toLowerCase();
                if (hl.equals("transfer-encoding") || hl.equals("connection") || hl.equals("keep-alive")) continue;
                if (hl.equals("content-length")) { head.append("Content-Length: ").append(v).append("\r\n"); continue; }
                // strip content-encoding except identity to avoid decompression mismatch
                if (hl.equals("content-encoding")) { head.append("Content-Encoding: ").append(v).append("\r\n"); continue; }
                head.append(h).append(": ").append(v).append("\r\n");
            }
            head.append("Connection: close\r\n\r\n");
            out.write(head.toString().getBytes("UTF-8"));
            InputStream src = code >= 400 ? c.getErrorStream() : c.getInputStream();
            if (src != null) {
                byte[] buf = new byte[65536];
                int n;
                while ((n = src.read(buf)) > 0) out.write(buf, 0, n);
            }
            c.disconnect();
            out.flush();
            s.close();
        } catch (Exception e) {
            try {
                s.close();
            } catch (Exception ignored) {}
        }
    }

    static void readFully(InputStream in, byte[] buf) throws IOException {
        int off = 0;
        while (off < buf.length) {
            int n = in.read(buf, off, buf.length - off);
            if (n < 0) throw new EOFException();
            off += n;
        }
    }
}
