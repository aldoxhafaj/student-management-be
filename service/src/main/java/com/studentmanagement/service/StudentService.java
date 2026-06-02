package com.studentmanagement.service;

import com.studentmanagement.dto.request.StudentCreateRequest;
import com.studentmanagement.dto.request.StudentUpdateRequest;
import com.studentmanagement.dto.response.PagedResponse;
import com.studentmanagement.dto.response.StudentResponse;
import com.studentmanagement.model.entity.Student;
import org.springframework.data.domain.Pageable;

import java.util.List;

/**
 * Service interface for student business operations.
 */
public interface StudentService {

    StudentResponse createStudent(StudentCreateRequest request);

    StudentResponse getStudentById(Long id);

    PagedResponse<StudentResponse> getAllStudents(String search, Pageable pageable);

    StudentResponse updateStudent(Long id, StudentUpdateRequest request);

    void deleteStudent(Long id);

    List<Student> getAllStudentsForExport();
}
