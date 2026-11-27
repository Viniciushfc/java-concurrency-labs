package utils;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.time.Duration;
import java.util.Optional;

public class GetRequestService {

    private static final HttpClient CLIENT = HttpClient.newBuilder()
            .sslContext(insecureSslContext())
            .build();

    public static Optional<HttpResponse<String>> getSync(String url) {
        try {
            HttpRequest httpRequest = HttpRequest
                    .newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .GET()
                    .build();
            return Optional.of(CLIENT.send(httpRequest, HttpResponse.BodyHandlers.ofString()));

        } catch (Exception e) {
            return Optional.empty();
        }
    }

    private static SSLContext insecureSslContext() {
        TrustManager[] trustAll = new TrustManager[]{
                new X509TrustManager() {
                    public X509Certificate[] getAcceptedIssuers() {
                        return new X509Certificate[0];
                    }

                    public void checkClientTrusted(X509Certificate[] c, String a) {
                    }

                    public void checkServerTrusted(X509Certificate[] c, String a) {
                    }
                }
        };
        try {
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, trustAll, new SecureRandom());
            return sc;
        } catch (Exception e) {
            throw new IllegalStateException("Failed to create SSLContext", e);
        }
    }
}
