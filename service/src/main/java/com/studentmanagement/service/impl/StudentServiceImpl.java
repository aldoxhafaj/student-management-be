package com.studentmanagement.service.impl;

import com.studentmanagement.dto.request.StudentCreateRequest;
import com.studentmanagement.dto.request.StudentUpdateRequest;
import com.studentmanagement.dto.response.PagedResponse;
import com.studentmanagement.dto.response.StudentResponse;
import com.studentmanagement.mapper.StudentMapper;
import com.studentmanagement.model.entity.Student;
import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.service.exception.DuplicateEmailException;
import com.studentmanagement.service.exception.StudentNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of student business logic.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    @Override
    @Transactional
    public StudentResponse createStudent(StudentCreateRequest request) {
        log.info("Creating student with email: {}", request.getEmail());

        if (studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(request.getEmail());
        }

        Student student = studentMapper.toEntity(request);
        if (student.getActive() == null) {
            student.setActive(true);
        }

        Student saved = studentRepository.save(student);
        log.info("Student created with id: {}", saved.getId());
        return studentMapper.toResponse(saved);
    }

    @Override
    public StudentResponse getStudentById(Long id) {
        log.debug("Fetching student with id: {}", id);
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        return studentMapper.toResponse(student);
    }

    @Override
    public PagedResponse<StudentResponse> getAllStudents(String search, Pageable pageable) {
        log.debug("Fetching students, search='{}', page={}", search, pageable.getPageNumber());

        Page<Student> page;
        if (search != null && !search.isBlank()) {
            page = studentRepository.searchStudents(search.trim(), pageable);
        } else {
            page = studentRepository.findAll(pageable);
        }

        List<StudentResponse> content = page.getContent().stream()
                .map(studentMapper::toResponse)
                .toList();

        return PagedResponse.<StudentResponse>builder()
                .content(content)
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .last(page.isLast())
                .build();
    }

    @Override
    @Transactional
    public StudentResponse updateStudent(Long id, StudentUpdateRequest request) {
        log.info("Updating student with id: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));

        if (!student.getEmail().equals(request.getEmail())
                && studentRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateEmailException(request.getEmail());
        }

        studentMapper.updateEntityFromRequest(request, student);
        Student updated = studentRepository.save(student);
        log.info("Student updated with id: {}", updated.getId());
        return studentMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        log.info("Deleting student with id: {}", id);

        if (!studentRepository.existsById(id)) {
            throw new StudentNotFoundException(id);
        }

        studentRepository.deleteById(id);
        log.info("Student deleted with id: {}", id);
    }

    @Override
    public List<Student> getAllStudentsForExport() {
        log.info("Fetching all students for Excel export");
        return studentRepository.findAll();
    }
}
