package com.personal_finance.personal_finance.repository.transaction;

import com.personal_finance.personal_finance.entity.transaction.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
