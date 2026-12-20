package com.placeiq.mapper;

import com.placeiq.dto.request.StudentRequest;
import com.placeiq.dto.response.StudentResponse;
import com.placeiq.entity.Student;
import org.springframework.stereotype.Component;

import java.util.Locale;

/**
 * Translates between {@link Student} entities and API DTOs while normalizing
 * branch codes and roll numbers to uppercase for consistent filtering.
 */
@Component
public class StudentMapper {

    public Student toEntity(StudentRequest request) {
        return Student.builder()
                .rollNumber(request.rollNumber().trim().toUpperCase(Locale.ROOT))
                .fullName(request.fullName().trim())
                .email(request.email().trim().toLowerCase(Locale.ROOT))
                .branch(request.branch().trim().toUpperCase(Locale.ROOT))
                .graduationYear(request.graduationYear())
                .cgpa(request.cgpa())
                .activeBacklogs(request.activeBacklogs())
                .tenthPercent(request.tenthPercent())
                .twelfthPercent(request.twelfthPercent())
                .build();
    }

    public void updateEntity(Student student, StudentRequest request) {
        student.setRollNumber(request.rollNumber().trim().toUpperCase(Locale.ROOT));
        student.setFullName(request.fullName().trim());
        student.setEmail(request.email().trim().toLowerCase(Locale.ROOT));
        student.setBranch(request.branch().trim().toUpperCase(Locale.ROOT));
        student.setGraduationYear(request.graduationYear());
        student.setCgpa(request.cgpa());
        student.setActiveBacklogs(request.activeBacklogs());
        student.setTenthPercent(request.tenthPercent());
        student.setTwelfthPercent(request.twelfthPercent());
    }

    public StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getRollNumber(),
                student.getFullName(),
                student.getEmail(),
                student.getBranch(),
                student.getGraduationYear(),
                student.getCgpa(),
                student.getActiveBacklogs(),
                student.getTenthPercent(),
                student.getTwelfthPercent(),
                student.isPlaced(),
                student.getHighestOfferTier(),
                student.getHighestPackageLpa(),
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }
}
