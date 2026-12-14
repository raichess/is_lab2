package com.raichess.repository;

import com.raichess.model.ImportHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ImportHistoryRepository extends JpaRepository<ImportHistory, Integer> {

    List<ImportHistory> findAllByOrderByIdDesc();

    List<ImportHistory> findByUserUsernameOrderByIdDesc(String username);
}
