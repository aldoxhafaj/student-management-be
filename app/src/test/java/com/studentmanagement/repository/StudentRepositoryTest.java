package com.studentmanagement.repository;

import com.studentmanagement.model.entity.Student;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class StudentRepositoryTest {

    @Autowired
    private StudentRepository studentRepository;

    private Student sampleStudent;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
        sampleStudent = Student.builder()
                .firstName("John")
                .lastName("Doe")
                .email("john.doe@example.com")
                .dateOfBirth(LocalDate.of(2000, 1, 15))
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .active(true)
                .build();
        sampleStudent = studentRepository.save(sampleStudent);
    }

    @Test
    void findByEmail_Exists_ReturnsStudent() {
        Optional<Student> result = studentRepository.findByEmail("john.doe@example.com");
        assertThat(result).isPresent();
        assertThat(result.get().getFirstName()).isEqualTo("John");
    }

    @Test
    void findByEmail_NotExists_ReturnsEmpty() {
        Optional<Student> result = studentRepository.findByEmail("unknown@example.com");
        assertThat(result).isEmpty();
    }

    @Test
    void existsByEmail_Exists_ReturnsTrue() {
        assertThat(studentRepository.existsByEmail("john.doe@example.com")).isTrue();
    }

    @Test
    void existsByEmail_NotExists_ReturnsFalse() {
        assertThat(studentRepository.existsByEmail("unknown@example.com")).isFalse();
    }

    @Test
    void searchStudents_ByFirstName_ReturnsMatching() {
        Page<Student> result = studentRepository.searchStudents("John", PageRequest.of(0, 10));
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void searchStudents_ByEmail_ReturnsMatching() {
        Page<Student> result = studentRepository.searchStudents("john.doe", PageRequest.of(0, 10));
        assertThat(result.getContent()).hasSize(1);
    }

    @Test
    void searchStudents_NoMatch_ReturnsEmpty() {
        Page<Student> result = studentRepository.searchStudents("xyz123", PageRequest.of(0, 10));
        assertThat(result.getContent()).isEmpty();
    }
}
