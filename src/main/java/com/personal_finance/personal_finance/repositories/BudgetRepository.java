package com.personal_finance.personal_finance.repositories;

import com.personal_finance.personal_finance.entities.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;


@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
}
