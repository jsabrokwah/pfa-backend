package com.personal_finance.personal_finance.repository;

import com.personal_finance.personal_finance.entity.Pot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PotRepository extends JpaRepository<Pot, Long> {

    // Find all pots belonging to a specific user
    List<Pot> findByUser_Id(Long userId);

    // Find a specific pot by its ID and ensure it belongs to a specific user
    Optional<Pot> findByIdAndUser_Id(Long potId, Long userId);

    // Optional: Check if a pot with a given name already exists for a specific user
    Optional<Pot> findByNameAndUser_Id(String name, Long userId);
}