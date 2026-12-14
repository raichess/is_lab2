package com.raichess.dto;

import jakarta.validation.constraints.NotNull;

public class CoordinatesRequest {

    @NotNull(message = "x не может быть null")
    private Double x;

    @NotNull(message = "y не может быть null")
    private Double y;

    public Double getX() {
        return x;
    }

    public void setX(Double x) {
        this.x = x;
    }

    public Double getY() {
        return y;
    }

    public void setY(Double y) {
        this.y = y;
    }
}
