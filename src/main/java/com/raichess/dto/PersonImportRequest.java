package com.raichess.dto;

import com.raichess.model.Color;
import com.raichess.model.Country;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class PersonImportRequest {

    @NotBlank(message = "Имя не может быть пустым")
    private String name;

    @Valid
    @NotNull(message = "Координаты обязательны")
    private CoordinatesRequest coordinates;

    private Color eyeColor;

    @NotNull(message = "Цвет волос обязателен")
    private Color hairColor;

    @Valid
    @NotNull(message = "Локация обязательна")
    private LocationRequest location;

    @NotNull(message = "Рост обязателен")
    @Positive(message = "Рост должен быть больше 0")
    private Float height;

    private Country nationality;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public CoordinatesRequest getCoordinates() {
        return coordinates;
    }

    public void setCoordinates(CoordinatesRequest coordinates) {
        this.coordinates = coordinates;
    }

    public Color getEyeColor() {
        return eyeColor;
    }

    public void setEyeColor(Color eyeColor) {
        this.eyeColor = eyeColor;
    }

    public Color getHairColor() {
        return hairColor;
    }

    public void setHairColor(Color hairColor) {
        this.hairColor = hairColor;
    }

    public LocationRequest getLocation() {
        return location;
    }

    public void setLocation(LocationRequest location) {
        this.location = location;
    }

    public Float getHeight() {
        return height;
    }

    public void setHeight(Float height) {
        this.height = height;
    }

    public Country getNationality() {
        return nationality;
    }

    public void setNationality(Country nationality) {
        this.nationality = nationality;
    }
}
