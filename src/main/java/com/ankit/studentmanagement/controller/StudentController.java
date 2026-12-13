package com.ankit.studentmanagement.controller;

import com.ankit.studentmanagement.dto.request.StudentRequest;
import com.ankit.studentmanagement.dto.response.StudentResponse;
import com.ankit.studentmanagement.repository.StudentRepository;
import com.ankit.studentmanagement.service.StudentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;
import org.springdoc.core.annotations.ParameterObject;

@Tag(
        name = "Student Management API",
        description = "Rest API for managing Students"
)
@RestController
@RequestMapping("/api/v1/students")
public class StudentController {


    private final StudentService studentService;


    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping
    public ResponseEntity<Page<StudentResponse>> getAllStudents(@ParameterObject Pageable pageable){
        return ResponseEntity.ok(studentService.getAllStudents(pageable));
    }



    @GetMapping("/{id}")
    public  ResponseEntity<StudentResponse> getStudentById(@PathVariable Integer id){
        return ResponseEntity.ok(studentService.getStudentById(id));
    }
    @PostMapping
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody StudentRequest request){
    return ResponseEntity.status(HttpStatus.CREATED).body(studentService.createStudent(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentResponse> updateStudents(@PathVariable Integer id , @Valid @RequestBody StudentRequest request){
        return ResponseEntity.ok(studentService.updateStudents(id, request));
    }

    @DeleteMapping("/{id}")
    public  ResponseEntity<Void> deleteStudent (@PathVariable Integer id){
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }
   @GetMapping("/search")
    public ResponseEntity<List<StudentResponse>> searchStudentByName(@RequestParam String name){
        return ResponseEntity.ok(studentService.searchStudentsByName(name));
   }

   @GetMapping("/filter/older-than")
    public ResponseEntity<List<StudentResponse>> findStudentsOlderThan(@RequestParam Integer age){
        return ResponseEntity.ok(studentService.findStudentsOlderThan(age));
   }


   @GetMapping("/by-email")
    public ResponseEntity<StudentResponse> findStudentByEmail(@RequestParam String email){
       StudentResponse student = studentService.findStudentByEmail(email);
       return ResponseEntity.ok(student);
   }

}
