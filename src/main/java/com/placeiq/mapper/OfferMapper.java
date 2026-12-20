package com.placeiq.mapper;

import com.placeiq.dto.response.OfferResponse;
import com.placeiq.entity.Offer;
import org.springframework.stereotype.Component;

/**
 * Maps {@link Offer} entities to flattened API response records.
 */
@Component
public class OfferMapper {

    public OfferResponse toResponse(Offer offer) {
        return new OfferResponse(
                offer.getId(),
                offer.getStudent().getId(),
                offer.getStudent().getRollNumber(),
                offer.getStudent().getFullName(),
                offer.getStudent().getBranch(),
                offer.getDrive().getId(),
                offer.getDrive().getCompanyName(),
                offer.getDrive().getRoleTitle(),
                offer.getApplication() == null ? null : offer.getApplication().getId(),
                offer.getPackageLpa(),
                offer.getOfferTier(),
                offer.getOfferDate(),
                offer.isAccepted(),
                offer.getCreatedAt()
        );
    }
}
