package com.personal_finance.personal_finance.repository;

import com.personal_finance.personal_finance.entity.Pot;
import com.personal_finance.personal_finance.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PotRepository extends JpaRepository<Pot, Long> {
    List<Pot> findByUser_Id(Long userId);
    boolean existsByIdAndUserId(Long potId, Long userId);
    boolean existsByUserIdAndName(Long userId, String name);
    Optional<Pot> findByNameAndUser_Id(String name, Long userId);

    List<Pot> findAllByUser(User user);
}