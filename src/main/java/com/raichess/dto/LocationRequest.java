package com.raichess.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class LocationRequest {

    @NotNull(message = "x не может быть null")
    private Double x;

    @NotNull(message = "y не может быть null")
    private Double y;

    @NotNull(message = "z не может быть null")
    private Long z;

    @Pattern(regexp = ".*\\S.*", message = "Название не может быть пустой строкой")
    private String name;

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

    public Long getZ() {
        return z;
    }

    public void setZ(Long z) {
        this.z = z;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
