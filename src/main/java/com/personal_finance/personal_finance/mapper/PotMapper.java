package com.personal_finance.personal_finance.mapper;



import com.personal_finance.personal_finance.dto.request.PotRequest;
import com.personal_finance.personal_finance.dto.transaction.response.PotResponse;
import com.personal_finance.personal_finance.entity.Pot;
import org.springframework.stereotype.Component;

@Component
public class PotMapper {

    public PotResponse toDto(Pot pot) {
        if (pot == null) {
            return null;
        }
        return new PotResponse(
                pot.getId(),
                pot.getUser() != null ? pot.getUser().getId() : null,
                pot.getName(),
                pot.getTargetAmount(),
                pot.getCurrentAmount(),
                pot.getColorTag(),
                pot.getStartDate(),
                pot.getEndDate(),
                pot.getStatus(),
                pot.getCreatedAt(),
                pot.getUpdatedAt()
        );
    }

   public Pot toEntity(PotRequest request) {
        if (request == null) {
            return null;
        }
        return Pot.builder()
                .name(request.name())
                .targetAmount(request.targetAmount())
                .startDate(request.startDate())
                .createdAt(request.startDate())
                .updatedAt(request.endDate())
                .status(request.status())
                .build();
    }
}
