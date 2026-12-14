package com.raichess.service;

import com.raichess.dto.ImportHistoryResponse;
import com.raichess.error.ApiException;
import com.raichess.model.ImportHistory;
import com.raichess.model.ImportStatus;
import com.raichess.model.Role;
import com.raichess.model.User;
import com.raichess.repository.ImportHistoryRepository;
import com.raichess.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class ImportHistoryService {

    private final ImportHistoryRepository importHistoryRepository;
    private final UserRepository userRepository;

    public ImportHistoryService(ImportHistoryRepository importHistoryRepository, UserRepository userRepository) {
        this.importHistoryRepository = importHistoryRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public void save(String username, ImportStatus status, Integer count) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new ApiException(404, "Пользователь не найден"));
        ImportHistory history = new ImportHistory();
        history.setUser(user);
        history.setStatus(status);
        history.setCount(status == ImportStatus.FAILED ? null : count);
        importHistoryRepository.save(history);
    }

    @Transactional(readOnly = true)
    public List<ImportHistoryResponse> findAll(String username) {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new ApiException(404, "Пользователь не найден"));
        List<ImportHistory> history;
        if (user.getRole() == Role.ADMIN) {
            history = importHistoryRepository.findAllByOrderByIdDesc();
        } else {
            history = importHistoryRepository.findByUserUsernameOrderByIdDesc(username);
        }
        List<ImportHistoryResponse> result = new ArrayList<>();
        for (ImportHistory entry : history) {
            result.add(new ImportHistoryResponse(
                    entry.getId(),
                    entry.getStatus(),
                    entry.getUser().getUsername(),
                    entry.getCount()
            ));
        }
        return result;
    }
}
