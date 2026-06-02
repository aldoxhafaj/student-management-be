package com.studentmanagement.dto.response;

import lombok.*;

import java.time.LocalDate;

/**
 * DTO for returning student data in API responses.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private LocalDate dateOfBirth;
    private LocalDate enrollmentDate;
    private Boolean active;
}
