package com.personal_finance.personal_finance.repositories;

import com.personal_finance.personal_finance.entities.ColorTag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;


@Repository
public interface ColorTagRepository extends JpaRepository<ColorTag, Integer> {
    Optional<ColorTag> findColorTagById(Long id);
}
