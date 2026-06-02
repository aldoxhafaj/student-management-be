package com.studentmanagement.web.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.studentmanagement.dto.request.StudentCreateRequest;
import com.studentmanagement.dto.request.StudentUpdateRequest;
import com.studentmanagement.dto.response.PagedResponse;
import com.studentmanagement.dto.response.StudentResponse;
import com.studentmanagement.excel.StudentExcelExportService;
import com.studentmanagement.model.entity.Student;
import com.studentmanagement.service.StudentService;
import com.studentmanagement.service.exception.DuplicateEmailException;
import com.studentmanagement.service.exception.StudentNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private StudentService studentService;

    @MockBean
    private StudentExcelExportService excelExportService;

    private ObjectMapper objectMapper;
    private StudentResponse sampleResponse;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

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
    void createStudent_ValidRequest_ReturnsCreated() throws Exception {
        StudentCreateRequest request = StudentCreateRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .dateOfBirth(LocalDate.of(2000, 1, 15))
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .build();

        when(studentService.createStudent(any())).thenReturn(sampleResponse);

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"))
                .andExpect(jsonPath("$.email").value("john.doe@example.com"));
    }

    @Test
    void createStudent_InvalidRequest_ReturnsBadRequest() throws Exception {
        StudentCreateRequest request = StudentCreateRequest.builder()
                .firstName("")
                .lastName("")
                .email("invalid")
                .build();

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors").isArray());
    }

    @Test
    void createStudent_DuplicateEmail_ReturnsConflict() throws Exception {
        StudentCreateRequest request = StudentCreateRequest.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .build();

        when(studentService.createStudent(any()))
                .thenThrow(new DuplicateEmailException("john.doe@example.com"));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void getAllStudents_ReturnsPagedResponse() throws Exception {
        PagedResponse<StudentResponse> pagedResponse = PagedResponse.<StudentResponse>builder()
                .content(List.of(sampleResponse))
                .page(0)
                .size(10)
                .totalElements(1)
                .totalPages(1)
                .last(true)
                .build();

        when(studentService.getAllStudents(any(), any())).thenReturn(pagedResponse);

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void getStudentById_Exists_ReturnsOk() throws Exception {
        when(studentService.getStudentById(1L)).thenReturn(sampleResponse);

        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void getStudentById_NotFound_Returns404() throws Exception {
        when(studentService.getStudentById(99L))
                .thenThrow(new StudentNotFoundException(99L));

        mockMvc.perform(get("/api/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void updateStudent_ValidRequest_ReturnsOk() throws Exception {
        StudentUpdateRequest request = StudentUpdateRequest.builder()
                .firstName("Jane")
                .lastName("Doe")
                .email("jane.doe@example.com")
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .active(true)
                .build();

        StudentResponse updatedResponse = StudentResponse.builder()
                .id(1L)
                .firstName("Jane")
                .lastName("Doe")
                .email("jane.doe@example.com")
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .active(true)
                .build();

        when(studentService.updateStudent(eq(1L), any())).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/students/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Jane"));
    }

    @Test
    void deleteStudent_Exists_ReturnsNoContent() throws Exception {
        doNothing().when(studentService).deleteStudent(1L);

        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteStudent_NotFound_Returns404() throws Exception {
        doThrow(new StudentNotFoundException(99L)).when(studentService).deleteStudent(99L);

        mockMvc.perform(delete("/api/students/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void exportToExcel_ReturnsFile() throws Exception {
        byte[] mockExcel = new byte[]{1, 2, 3};
        when(studentService.getAllStudentsForExport()).thenReturn(Collections.emptyList());
        when(excelExportService.exportStudentsToExcel(any())).thenReturn(mockExcel);

        mockMvc.perform(get("/api/students/export"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "form-data; name=\"attachment\"; filename=\"students.xlsx\""));
    }
}
