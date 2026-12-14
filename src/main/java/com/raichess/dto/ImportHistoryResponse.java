package com.raichess.dto;

import com.raichess.model.ImportStatus;

public class ImportHistoryResponse {

    private final Integer id;
    private final ImportStatus status;
    private final String username;
    private final Integer count;

    public ImportHistoryResponse(Integer id, ImportStatus status, String username, Integer count) {
        this.id = id;
        this.status = status;
        this.username = username;
        this.count = count;
    }

    public Integer getId() {
        return id;
    }

    public ImportStatus getStatus() {
        return status;
    }

    public String getUsername() {
        return username;
    }

    public Integer getCount() {
        return count;
    }
}
