import org.testng.Assert;
import org.testng.annotations.Test;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.io.FileInputStream;


public class UrlHealthCheckTest {

    public boolean isUrlUp(String url) {
        try {
            HttpURLConnection con =
                    (HttpURLConnection) new URL(url).openConnection();
            con.setRequestMethod("GET");
            con.setConnectTimeout(10000);
            con.setReadTimeout(10000);

            int responseCode = con.getResponseCode();
            return responseCode >= 200 && responseCode < 400;
        } catch (Exception e) {
            return false;
        }
    }

    @Test
    public void monitorUrls() throws Exception {

        Properties prop = new Properties();
        prop.load(new FileInputStream("src/test/resources/config.properties"));

        String[] urls = prop.getProperty("prod.urls").split(",");
        List<String> failedUrls = new ArrayList<>();

        for (String url : urls) {
            if (!isUrlUp(url.trim())) {
                failedUrls.add(url);
            }
        }

        if (!failedUrls.isEmpty()) {
            Assert.fail("🚨 URL(s) DOWN: " + failedUrls);
        }
    }
}
