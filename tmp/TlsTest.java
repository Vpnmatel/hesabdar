import java.net.URL;
import java.net.HttpURLConnection;
public class TlsTest {
  public static void main(String[] a) throws Exception {
    String[] urls = {
      "https://repo.huaweicloud.com/repository/maven/androidx/compose/compose-bom/2024.09.03/compose-bom-2024.09.03.pom",
      "https://mirrors.cloud.tencent.com/nexus/repository/maven-public/androidx/compose/compose-bom/2024.09.03/compose-bom-2024.09.03.pom",
      "https://repo1.maven.org/maven2/",
      "https://maven.aliyun.com/repository/public/androidx/compose/compose-bom/2024.09.03/compose-bom-2024.09.03.pom"
    };
    for (String u : urls) {
      try {
        HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
        c.setRequestMethod("GET"); c.setConnectTimeout(8000); c.setReadTimeout(8000);
        int code = c.getResponseCode();
        System.out.println(code + "  " + u);
      } catch (Exception e) {
        System.out.println("ERR " + e.toString().substring(0, Math.min(90, e.toString().length())) + "  " + u);
      }
    }
  }
}
