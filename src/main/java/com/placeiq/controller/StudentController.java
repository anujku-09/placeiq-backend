package com.placeiq.controller;

import com.placeiq.dto.request.StudentRequest;
import com.placeiq.dto.response.PagedResponse;
import com.placeiq.dto.response.StudentResponse;
import com.placeiq.service.StudentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Tag(name = "Students")
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(body));
    }

    @GetMapping("/{id}")
    public StudentResponse findOne(@PathVariable Long id) {
        return studentService.getStudentById(id);
    }

    @GetMapping
    public PagedResponse<StudentResponse> list(
            @RequestParam(required = false) String branch,
            @RequestParam(required = false) Integer graduationYear,
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return studentService.getStudents(branch, graduationYear, pageable);
    }

    @PutMapping("/{id}")
    public StudentResponse update(@PathVariable Long id, @Valid @RequestBody StudentRequest body) {
        return studentService.updateStudent(id, body);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
}
