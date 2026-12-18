import java.net.URL;
import java.net.HttpURLConnection;
import javax.net.ssl.HttpsURLConnection;
public class TlsTest2 {
  public static void main(String[] a) throws Exception {
    String[] urls = {
      "https://mirrors.cloud.tencent.com/nexus/repository/maven-public/androidx/customview/customview/1.0.0/customview-1.0.0.aar",
      "https://repo.huaweicloud.com/repository/maven/androidx/customview/customview/1.0.0/customview-1.0.0.aar"
    };
    for (String u : urls) {
      try {
        HttpsURLConnection c = (HttpsURLConnection) new URL(u).openConnection();
        c.setRequestMethod("GET"); c.setConnectTimeout(8000); c.setReadTimeout(8000);
        int code = c.getResponseCode();
        System.out.println(code + "  " + u);
      } catch (Exception e) {
        System.out.println("ERR " + e.toString() + "  " + u);
      }
    }
  }
}
