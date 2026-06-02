package com.studentmanagement.service.impl;

import com.studentmanagement.dto.request.StudentCreateRequest;
import com.studentmanagement.dto.request.StudentUpdateRequest;
import com.studentmanagement.dto.response.PagedResponse;
import com.studentmanagement.dto.response.StudentResponse;
import com.studentmanagement.mapper.StudentMapper;
import com.studentmanagement.model.entity.Student;
import com.studentmanagement.repository.StudentRepository;
import com.studentmanagement.service.exception.DuplicateEmailException;
import com.studentmanagement.service.exception.StudentNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private StudentMapper studentMapper;

    @InjectMocks
    private StudentServiceImpl studentService;

    private Student sampleStudent;
    private StudentResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleStudent = Student.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .dateOfBirth(LocalDate.of(2000, 1, 15))
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .active(true)
                .build();

        sampleResponse = StudentResponse.builder()
                .id(1L)
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .dateOfBirth(LocalDate.of(2000, 1, 15))
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .active(true)
                .build();
    }

    @Test
    void createStudent_Success() {
        StudentCreateRequest request = StudentCreateRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .build();

        when(studentRepository.existsByEmail("john.doe@example.com")).thenReturn(false);
        when(studentMapper.toEntity(request)).thenReturn(sampleStudent);
        when(studentRepository.save(any())).thenReturn(sampleStudent);
        when(studentMapper.toResponse(sampleStudent)).thenReturn(sampleResponse);

        StudentResponse result = studentService.createStudent(request);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getEmail()).isEqualTo("john.doe@example.com");
        verify(studentRepository).save(any());
    }

    @Test
    void createStudent_DuplicateEmail_ThrowsException() {
        StudentCreateRequest request = StudentCreateRequest.builder()
                .email("john.doe@example.com")
                .build();

        when(studentRepository.existsByEmail("john.doe@example.com")).thenReturn(true);

        assertThatThrownBy(() -> studentService.createStudent(request))
                .isInstanceOf(DuplicateEmailException.class);

        verify(studentRepository, never()).save(any());
    }

    @Test
    void getStudentById_Exists_ReturnsResponse() {
        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(studentMapper.toResponse(sampleStudent)).thenReturn(sampleResponse);

        StudentResponse result = studentService.getStudentById(1L);

        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    void getStudentById_NotFound_ThrowsException() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById(99L))
                .isInstanceOf(StudentNotFoundException.class);
    }

    @Test
    void getAllStudents_WithSearch_UsesSearchQuery() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Student> page = new PageImpl<>(List.of(sampleStudent), pageable, 1);

        when(studentRepository.searchStudents("john", pageable)).thenReturn(page);
        when(studentMapper.toResponse(sampleStudent)).thenReturn(sampleResponse);

        PagedResponse<StudentResponse> result = studentService.getAllStudents("john", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
        verify(studentRepository).searchStudents("john", pageable);
    }

    @Test
    void getAllStudents_NoSearch_FindsAll() {
        Pageable pageable = PageRequest.of(0, 10);
        Page<Student> page = new PageImpl<>(List.of(sampleStudent), pageable, 1);

        when(studentRepository.findAll(pageable)).thenReturn(page);
        when(studentMapper.toResponse(sampleStudent)).thenReturn(sampleResponse);

        PagedResponse<StudentResponse> result = studentService.getAllStudents(null, pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(studentRepository).findAll(pageable);
    }

    @Test
    void updateStudent_Success() {
        StudentUpdateRequest request = StudentUpdateRequest.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("john.doe@example.com")
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .active(true)
                .build();

        StudentResponse updatedResponse = StudentResponse.builder()
                .id(1L)
                .firstName("Jane")
                .lastName("Doe")
                .email("john.doe@example.com")
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .active(true)
                .build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.save(any())).thenReturn(sampleStudent);
        when(studentMapper.toResponse(any())).thenReturn(updatedResponse);

        StudentResponse result = studentService.updateStudent(1L, request);

        assertThat(result.getFirstName()).isEqualTo("Jane");
        verify(studentMapper).updateEntityFromRequest(request, sampleStudent);
    }

    @Test
    void updateStudent_DuplicateEmail_ThrowsException() {
        StudentUpdateRequest request = StudentUpdateRequest.builder()
                .email("other@example.com")
                .build();

        when(studentRepository.findById(1L)).thenReturn(Optional.of(sampleStudent));
        when(studentRepository.existsByEmail("other@example.com")).thenReturn(true);

        assertThatThrownBy(() -> studentService.updateStudent(1L, request))
                .isInstanceOf(DuplicateEmailException.class);
    }

    @Test
    void deleteStudent_Exists_DeletesSuccessfully() {
        when(studentRepository.existsById(1L)).thenReturn(true);

        studentService.deleteStudent(1L);

        verify(studentRepository).deleteById(1L);
    }

    @Test
    void deleteStudent_NotFound_ThrowsException() {
        when(studentRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> studentService.deleteStudent(99L))
                .isInstanceOf(StudentNotFoundException.class);
    }

    @Test
    void getAllStudentsForExport_ReturnsAll() {
        when(studentRepository.findAll()).thenReturn(List.of(sampleStudent));

        List<Student> result = studentService.getAllStudentsForExport();

        assertThat(result).hasSize(1);
    }
}
