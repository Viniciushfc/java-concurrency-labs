import utils.ExecutorTransfers;

public class ConcurrencyControl {
    public static void main(String[] args) {
        ExecutorTransfers.executorNotThreadSafe();

        System.out.println("-------------------------------------------");

        ExecutorTransfers.executorThreadSafe();
    }
}
