package com.placeiq.controller;

import com.placeiq.dto.request.OfferCreateRequest;
import com.placeiq.dto.response.OfferResponse;
import com.placeiq.service.OfferService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/offers")
@RequiredArgsConstructor
@Tag(name = "Offers")
public class OfferController {

    private final OfferService offerService;

    @PostMapping
    public ResponseEntity<OfferResponse> record(@Valid @RequestBody OfferCreateRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(offerService.createOffer(body));
    }

    @GetMapping
    public List<OfferResponse> listAll() {
        return offerService.getAllOffers();
    }

    @GetMapping("/{id}")
    public OfferResponse findOne(@PathVariable Long id) {
        return offerService.getOfferById(id);
    }

    @GetMapping("/student/{studentId}")
    public List<OfferResponse> listByStudent(@PathVariable Long studentId) {
        return offerService.getOffersByStudent(studentId);
    }
}
