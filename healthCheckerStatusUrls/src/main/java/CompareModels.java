import utils.Benchmark;

import java.util.LinkedHashMap;
import java.util.Map;

public class CompareModels {

    public static void main(String[] args) throws Exception {
        Map<String, Long> results = new LinkedHashMap<>();
        results.put("Sequencial", Benchmark.measure("Sequencial", SequencialRequest::run));
        results.put("MultiThread", Benchmark.measure("MultiThread", MultiThreadRequest::run));
        Benchmark.compare(results);
    }
}
