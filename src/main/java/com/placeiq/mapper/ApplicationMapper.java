package com.placeiq.mapper;

import com.placeiq.dto.response.ApplicationResponse;
import com.placeiq.entity.Application;
import org.springframework.stereotype.Component;

/**
 * Flattens an {@link Application} entity together with its student and drive summary fields.
 */
@Component
public class ApplicationMapper {

    public ApplicationResponse toResponse(Application application) {
        return new ApplicationResponse(
                application.getId(),
                application.getStudent().getId(),
                application.getStudent().getRollNumber(),
                application.getStudent().getFullName(),
                application.getStudent().getBranch(),
                application.getDrive().getId(),
                application.getDrive().getCompanyName(),
                application.getDrive().getRoleTitle(),
                application.getDrive().getOfferTier(),
                application.getDrive().getPackageLpa(),
                application.getStatus(),
                application.getRemarks(),
                application.getCreatedAt(),
                application.getUpdatedAt()
        );
    }
}
