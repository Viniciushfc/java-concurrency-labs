import utils.Benchmark;
import utils.GetRequestService;
import utils.SanitizeUrlsTxt;

public class SequencialRequest {

    public static void main(String[] args) throws Exception {
        Benchmark.measure("Sequencial", SequencialRequest::run);
    }

    static void run() {
        System.out.println("Initialize Requests...");
        for (String url : SanitizeUrlsTxt.sanitizeUrlsTxt()) {
            GetRequestService.getSync(url).ifPresentOrElse(
                    response -> System.out.println("Status Code URL : " + url + " -> " + response.statusCode()),
                    () -> System.out.println("Failed URL : " + url)
            );
        }
    }
}
