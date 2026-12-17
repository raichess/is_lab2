package com.raichess.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.raichess.dto.CoordinatesRequest;
import com.raichess.dto.LocationRequest;
import com.raichess.dto.PersonImportRequest;
import com.raichess.dto.PersonRequest;
import com.raichess.error.ApiException;
import com.raichess.model.Coordinates;
import com.raichess.model.Location;
import jakarta.validation.Validator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Service
public class PersonImportService {

    private final ObjectMapper objectMapper;
    private final Validator validator;
    private final CoordinatesService coordinatesService;
    private final LocationService locationService;
    private final PersonService personService;

    public PersonImportService(ObjectMapper objectMapper, Validator validator,
                               CoordinatesService coordinatesService, LocationService locationService,
                               PersonService personService) {
        this.objectMapper = objectMapper;
        this.validator = validator;
        this.coordinatesService = coordinatesService;
        this.locationService = locationService;
        this.personService = personService;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public int importPersons(InputStream input) {
        List<PersonImportRequest> requests = read(input);
        validate(requests);

        for (PersonImportRequest request : requests) {
            CoordinatesRequest coordinatesRequest = request.getCoordinates();
            Coordinates coordinates = new Coordinates();
            coordinates.setX(coordinatesRequest.getX());
            coordinates.setY(coordinatesRequest.getY());
            Integer coordinatesId = coordinatesService.create(coordinates).getId();

            LocationRequest locationRequest = request.getLocation();
            Location location = new Location();
            location.setX(locationRequest.getX());
            location.setY(locationRequest.getY());
            location.setZ(locationRequest.getZ());
            location.setName(locationRequest.getName());
            Integer locationId = locationService.create(location).getId();

            PersonRequest personRequest = new PersonRequest();
            personRequest.setName(request.getName());
            personRequest.setCoordinatesId(coordinatesId);
            personRequest.setEyeColor(request.getEyeColor());
            personRequest.setHairColor(request.getHairColor());
            personRequest.setLocationId(locationId);
            personRequest.setHeight(request.getHeight());
            personRequest.setNationality(request.getNationality());
            personService.create(personRequest);
        }

        return requests.size();
    }

    public List<PersonImportRequest> read(InputStream input) {
        List<PersonImportRequest> requests;
        try {
            requests = objectMapper.readerForListOf(PersonImportRequest.class)
                    .with(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                    .readValue(input);
        } catch (IOException e) {
            throw new ApiException(400, "Не удалось прочитать файл");
        }
        if (requests == null || requests.isEmpty()) {
            throw new ApiException(400, "Файл пустой");
        }
        return requests;
    }

    public void validate(List<PersonImportRequest> requests) {
        for (int i = 0; i < requests.size(); i++) {
            PersonImportRequest request = requests.get(i);
            if (request == null) {
                throw new ApiException(400, "Запись №" + (i + 1) + " не может быть пустой");
            }
            for (var violation : validator.validate(request)) {
                throw new ApiException(400, "Ошибка в записи №" + (i + 1) + ". " + violation.getPropertyPath() + " — " + violation.getMessage());
            }
        }
    }
}
