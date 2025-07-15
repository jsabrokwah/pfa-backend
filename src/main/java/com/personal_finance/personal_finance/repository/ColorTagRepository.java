package com.personal_finance.personal_finance.repository;

import com.personal_finance.personal_finance.entity.ColorTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface ColorTagRepository extends JpaRepository<ColorTag, Integer> {
    Optional<ColorTag> findColorTagById(Long id);
}
