package com.personal_finance.personal_finance.repository.transaction;

import com.personal_finance.personal_finance.entity.User;
import com.personal_finance.personal_finance.entity.transaction.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findByName(String name);

    boolean existsByName(String categoryName);

    List<Category> findByUserIsNull();

    List<Category> findByUser(User user);

    Optional<Category> findByNameAndUser(String name, User user);
}
