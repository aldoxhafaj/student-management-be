package com.studentmanagement.mapper;

import com.studentmanagement.dto.request.StudentCreateRequest;
import com.studentmanagement.dto.request.StudentUpdateRequest;
import com.studentmanagement.dto.response.StudentResponse;
import com.studentmanagement.model.entity.Student;
import org.mapstruct.*;

/**
 * MapStruct mapper for Student entity and DTOs.
 */
@Mapper(componentModel = "spring")
public interface StudentMapper {

    StudentResponse toResponse(Student student);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", defaultValue = "true")
    Student toEntity(StudentCreateRequest request);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromRequest(StudentUpdateRequest request, @MappingTarget Student student);
}
