package org.s21.tictactoe.datasource.model;

import java.math.BigDecimal;
import java.util.UUID;

public class WinEntity {
    private final UUID userId;
    private final float ratio;

    public WinEntity(String userId, BigDecimal ratio) {
        this.userId = UUID.fromString(userId);
        this.ratio = ratio.floatValue();
    }

    public UUID getUserId() {
        return userId;
    }

    public float getRatio() {
        return ratio;
    }
}