package service.impl;

import service.contract.AirlineService;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.concurrent.ThreadLocalRandom;

abstract class AbstractAirLineService implements AirlineService {

    @Override
    public BigDecimal getAmount() {
        ThreadLocalRandom random = ThreadLocalRandom.current();
        try {
            Thread.sleep(random.nextInt(200, 4001));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("timeout request", e);
        }

        if (random.nextDouble() < 0.20) {
            throw new RuntimeException("API down");
        }

        return BigDecimal.valueOf(random.nextDouble(100.00, 2000.00)).setScale(2, RoundingMode.HALF_UP);
    }
}
