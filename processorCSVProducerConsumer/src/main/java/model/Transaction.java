package model;

import java.math.BigDecimal;
import java.util.UUID;

public record Transaction(UUID id,
                          UUID idAccountOrigin,
                          UUID idAccountDestini,
                          BigDecimal amount,
                          String Status) {
}
