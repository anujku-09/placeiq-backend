package com.placeiq.service.impl;

import com.placeiq.dto.request.StudentRequest;
import com.placeiq.dto.response.PagedResponse;
import com.placeiq.dto.response.StudentResponse;
import com.placeiq.entity.Student;
import com.placeiq.exception.DuplicateResourceException;
import com.placeiq.exception.ResourceNotFoundException;
import com.placeiq.mapper.StudentMapper;
import com.placeiq.repository.StudentRepository;
import com.placeiq.service.StudentService;
import com.placeiq.specification.StudentSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implements student CRUD operations with uniqueness checks and read-only transactions
 * on queries so Hibernate skips unnecessary dirty-checking overhead.
 */
@Service
@RequiredArgsConstructor
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    @Override
    @Transactional
    public StudentResponse createStudent(StudentRequest request) {
        String rollNumber = request.rollNumber().trim();
        String email = request.email().trim();

        if (studentRepository.existsByRollNumberIgnoreCase(rollNumber)) {
            throw new DuplicateResourceException("Student already exists with roll number: " + rollNumber);
        }
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Student already exists with email: " + email);
        }

        Student saved = studentRepository.save(studentMapper.toEntity(request));
        return studentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return studentMapper.toResponse(findStudent(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PagedResponse<StudentResponse> getStudents(String branch, Integer graduationYear, Pageable pageable) {
        Page<StudentResponse> page = studentRepository
                .findAll(StudentSpecification.withFilters(branch, graduationYear), pageable)
                .map(studentMapper::toResponse);
        return PagedResponse.from(page);
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = findStudent(id);

        String newRoll = request.rollNumber().trim();
        String newEmail = request.email().trim();

        if (!student.getRollNumber().equalsIgnoreCase(newRoll)
                && studentRepository.existsByRollNumberIgnoreCase(newRoll)) {
            throw new DuplicateResourceException("Student already exists with roll number: " + newRoll);
        }
        if (!student.getEmail().equalsIgnoreCase(newEmail)
                && studentRepository.existsByEmailIgnoreCase(newEmail)) {
            throw new DuplicateResourceException("Student already exists with email: " + newEmail);
        }

        studentMapper.updateEntity(student, request);
        return studentMapper.toResponse(studentRepository.save(student));
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        Student student = findStudent(id);
        studentRepository.delete(student);
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id: " + id));
    }
}
