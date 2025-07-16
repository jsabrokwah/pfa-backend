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
                pot.getUser() != null ? pot.getUser().getId() : null, // Include userId
                pot.getName(),
                pot.getTargetAmount(),
                pot.getCurrentAmount(),
                pot.getThemeColor(),
                pot.getStartDate(),
                pot.getEndDate(),
                pot.getStatus(), // Ensure this matches your Pot entity's field name for status
                pot.getCreatedAt(),
                pot.getUpdatedAt()
        );
    }

    // Converts a PotRequest DTO to a Pot entity
    // Note: User entity, currentAmount, and creation timestamps will be set in the service layer.
    public Pot toEntity(PotRequest request) {
        if (request == null) {
            return null;
        }
        return Pot.builder()
                .name(request.name())
                .targetAmount(request.targetAmount())
                .themeColor(request.themeColor())
                .createdAt(request.startDate())
                .updatedAt(request.endDate())
                .status(request.status()) // Initial status from request
                // currentAmount initialized in @PrePersist or service
                // createdAt and updatedAt handled by @PrePersist/@PreUpdate
                // User will be set in the service method
                .build();
    }
}
