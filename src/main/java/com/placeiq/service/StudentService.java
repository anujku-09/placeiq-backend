package com.placeiq.service;

import com.placeiq.dto.request.StudentRequest;
import com.placeiq.dto.response.PagedResponse;
import com.placeiq.dto.response.StudentResponse;
import org.springframework.data.domain.Pageable;

public interface StudentService {

    StudentResponse createStudent(StudentRequest request);

    StudentResponse getStudentById(Long id);

    PagedResponse<StudentResponse> getStudents(String branch, Integer graduationYear, Pageable pageable);

    StudentResponse updateStudent(Long id, StudentRequest request);

    void deleteStudent(Long id);
}
