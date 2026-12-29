package com.wtn.studentservice.client;

import com.wtn.studentservice.dto.CourseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@FeignClient(name = "courseservice")
public interface CourseClient {

    @GetMapping("/courses")
    List<CourseDTO> getAllCourses();
}