package com.placeiq.service;

import com.placeiq.dto.request.OfferCreateRequest;
import com.placeiq.dto.response.OfferResponse;

import java.util.List;

public interface OfferService {

    OfferResponse createOffer(OfferCreateRequest request);

    OfferResponse getOfferById(Long id);

    List<OfferResponse> getAllOffers();

    List<OfferResponse> getOffersByStudent(Long studentId);
}
