package com.raichess.controller;

import com.raichess.dto.ImportHistoryResponse;
import com.raichess.service.ImportHistoryService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.Principal;
import java.util.List;

@RestController
public class ImportHistoryController {

    private final ImportHistoryService importHistoryService;

    public ImportHistoryController(ImportHistoryService importHistoryService) {
        this.importHistoryService = importHistoryService;
    }

    @GetMapping("/api/import-history")
    public List<ImportHistoryResponse> list(Principal principal) {
        return importHistoryService.findAll(principal.getName());
    }
}
