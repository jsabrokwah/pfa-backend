package com.personal_finance.personal_finance.repository;

import com.personal_finance.personal_finance.entity.Category;
import com.personal_finance.personal_finance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    Optional<Category> findCategoryById(Long id);

    Optional<Category> findByName(String name);

    boolean existsByName(String categoryName);

    List<Category> findByUserIsNull();

    List<Category> findByUser(User user);

    Optional<Category> findByNameAndUser(String name, User user);

    Optional<Category> findByUserAndId(User user, Long id);
}
