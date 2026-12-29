package com.wtn.marksservice.client;

import com.wtn.marksservice.dto.CourseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "courseservice")
public interface CourseClient {

    @GetMapping("/courses/{id}")
    CourseDTO getCourseById(
            @PathVariable("id") int id);
}