import utils.Benchmark;
import utils.GetRequestService;
import utils.SanitizeUrlsTxt;

import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class MultiThreadRequest {

    public static void main(String[] args) throws Exception {
        Benchmark.measure("MultiThread", MultiThreadRequest::run);
    }

    static void run() throws Exception {
        List<String> urls = SanitizeUrlsTxt.sanitizeUrlsTxt();
        List<Future<Optional<HttpResponse<String>>>> futures = new ArrayList<>();

        System.out.println("Initialize Requests...");
        try (ExecutorService executorService = Executors.newFixedThreadPool(10)) {
            for (String url : urls) {
                futures.add(executorService.submit(() -> GetRequestService.getSync(url)));
            }

            for (int i = 0; i < urls.size(); i++) {
                String url = urls.get(i);
                futures.get(i).get().ifPresentOrElse(
                        response -> System.out.println("Status Code URL : " + url + " -> " + response.statusCode()),
                        () -> System.out.println("Failed URL : " + url)
                );
            }
        }
    }
}
