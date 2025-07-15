package com.personal_finance.personal_finance.repository;

import com.personal_finance.personal_finance.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;


@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    boolean existsByUserId(Long userId);
    boolean existsByIdAndUserId(Long id, Long userId);
    List<Budget> findAllByUserId(Long userId);
}
