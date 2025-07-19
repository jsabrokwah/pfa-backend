package com.personal_finance.personal_finance.service;


import com.personal_finance.personal_finance.repository.PotRepository;
import org.springframework.stereotype.Component;

@Component("potOwnerShipService")
public class PotOwnerShipCheck {

    private final PotRepository potRepository;


    public PotOwnerShipCheck(PotRepository potRepository) {
        this.potRepository = potRepository;
    }

    public boolean checkOwnerShip(Long id, Long userId) {
        return potRepository.existsByIdAndUserId(id, userId);
    }


}
