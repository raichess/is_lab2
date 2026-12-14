package com.raichess.controller;

import com.raichess.dto.PersonFilter;
import com.raichess.dto.PersonRequest;
import com.raichess.error.ApiException;
import com.raichess.model.ImportStatus;
import com.raichess.model.Person;
import com.raichess.service.ImportHistoryService;
import com.raichess.service.PersonImportService;
import com.raichess.service.PersonService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.Principal;

@RestController
@RequestMapping("/api/persons")
public class PersonController {

    private final PersonService service;
    private final PersonImportService importService;
    private final ImportHistoryService importHistoryService;

    public PersonController(PersonService service, PersonImportService importService,
                            ImportHistoryService importHistoryService) {
        this.service = service;
        this.importService = importService;
        this.importHistoryService = importHistoryService;
    }

    @GetMapping
    public Page<Person> list(PersonFilter filter, @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return service.find(filter, pageable);
    }

    @GetMapping("/{id}")
    public Person get(@PathVariable int id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<Person> create(@Valid @RequestBody PersonRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(request));
    }

    @PostMapping("/import")
    public ResponseEntity<Integer> importPersons(@RequestParam("file") MultipartFile file, Principal principal) {
        String username = principal.getName();
        int count;
        try {
            count = importFile(file);
        } catch (RuntimeException e) {
            importHistoryService.save(username, ImportStatus.FAILED, null);
            throw e;
        }
        importHistoryService.save(username, ImportStatus.SUCCESS, count);
        return ResponseEntity.status(HttpStatus.CREATED).body(count);
    }

    @PutMapping("/{id}")
    public Person update(@PathVariable int id, @Valid @RequestBody PersonRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable int id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    private int importFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new ApiException(400, "Файл пустой");
        }
        try (InputStream input = file.getInputStream()) {
            return importService.importPersons(input);
        } catch (IOException e) {
            ApiException error = new ApiException(400, "Не удалось прочитать файл");
            error.initCause(e);
            throw error;
        }
    }
}
