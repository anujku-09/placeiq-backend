package com.placeiq.repository;

import com.placeiq.entity.Application;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    boolean existsByStudentIdAndDriveId(Long studentId, Long driveId);

    @EntityGraph(attributePaths = {"student", "drive"})
    Optional<Application> findWithDetailsById(Long id);

    @EntityGraph(attributePaths = {"student", "drive"})
    Optional<Application> findByStudentIdAndDriveId(Long studentId, Long driveId);

    @EntityGraph(attributePaths = {"student", "drive"})
    List<Application> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    @EntityGraph(attributePaths = {"student", "drive"})
    Page<Application> findByDriveId(Long driveId, Pageable pageable);
}
