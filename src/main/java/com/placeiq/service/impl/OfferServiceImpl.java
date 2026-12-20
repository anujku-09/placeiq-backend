package com.placeiq.service.impl;

import com.placeiq.dto.request.OfferCreateRequest;
import com.placeiq.dto.response.OfferResponse;
import com.placeiq.entity.Application;
import com.placeiq.entity.Offer;
import com.placeiq.entity.PlacementDrive;
import com.placeiq.entity.Student;
import com.placeiq.entity.enums.ApplicationStatus;
import com.placeiq.entity.enums.OfferTier;
import com.placeiq.exception.DuplicateResourceException;
import com.placeiq.exception.InvalidStateTransitionException;
import com.placeiq.exception.ResourceNotFoundException;
import com.placeiq.mapper.OfferMapper;
import com.placeiq.repository.ApplicationRepository;
import com.placeiq.repository.OfferRepository;
import com.placeiq.repository.PlacementDriveRepository;
import com.placeiq.repository.StudentRepository;
import com.placeiq.service.OfferService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Records placement offers inside a single transaction so persisting the offer,
 * marking the linked application as {@code SELECTED}, and updating the student's
 * placement status/highest offer tier never drift out of sync.
 */
@Service
@RequiredArgsConstructor
public class OfferServiceImpl implements OfferService {

    private final OfferRepository offerRepository;
    private final StudentRepository studentRepository;
    private final PlacementDriveRepository driveRepository;
    private final ApplicationRepository applicationRepository;
    private final OfferMapper offerMapper;

    @Override
    @Transactional
    public OfferResponse createOffer(OfferCreateRequest request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + request.studentId()));

        PlacementDrive drive = driveRepository.findById(request.driveId())
                .orElseThrow(() -> new ResourceNotFoundException("Placement drive not found with id: " + request.driveId()));

        if (offerRepository.existsByStudentIdAndDriveId(student.getId(), drive.getId())) {
            throw new DuplicateResourceException(
                    "Offer already exists for student " + student.getId() + " in drive " + drive.getId()
            );
        }

        Application application = applicationRepository.findByStudentIdAndDriveId(student.getId(), drive.getId())
                .orElse(null);

        if (application != null) {
            if (application.getStatus() == ApplicationStatus.REJECTED) {
                throw new InvalidStateTransitionException(
                        "Cannot record an offer for a rejected application (id: " + application.getId() + ")"
                );
            }
            application.setStatus(ApplicationStatus.SELECTED);
            applicationRepository.save(application);
        }

        BigDecimal packageLpa = request.packageLpa() != null ? request.packageLpa() : drive.getPackageLpa();
        OfferTier tier = request.offerTier() != null ? request.offerTier() : drive.getOfferTier();
        LocalDate offerDate = request.offerDate() != null ? request.offerDate() : LocalDate.now();
        boolean accepted = request.accepted() == null || request.accepted();

        Offer offer = Offer.builder()
                .student(student)
                .drive(drive)
                .application(application)
                .packageLpa(packageLpa)
                .offerTier(tier)
                .offerDate(offerDate)
                .accepted(accepted)
                .build();

        Offer savedOffer = offerRepository.save(offer);

        if (accepted) {
            student.setPlaced(true);
            if (tier.isStrictlyHigherThan(student.getHighestOfferTier())) {
                student.setHighestOfferTier(tier);
            }
            if (student.getHighestPackageLpa() == null
                    || packageLpa.compareTo(student.getHighestPackageLpa()) > 0) {
                student.setHighestPackageLpa(packageLpa);
            }
            studentRepository.save(student);
        }

        return offerMapper.toResponse(savedOffer);
    }

    @Override
    @Transactional(readOnly = true)
    public OfferResponse getOfferById(Long id) {
        Offer offer = offerRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found with id: " + id));
        return offerMapper.toResponse(offer);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfferResponse> getAllOffers() {
        return offerRepository.findAllByOrderByOfferDateDesc()
                .stream()
                .map(offerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OfferResponse> getOffersByStudent(Long studentId) {
        if (!studentRepository.existsById(studentId)) {
            throw new ResourceNotFoundException("Student not found with id: " + studentId);
        }
        return offerRepository.findByStudentIdOrderByOfferDateDesc(studentId)
                .stream()
                .map(offerMapper::toResponse)
                .toList();
    }
}
