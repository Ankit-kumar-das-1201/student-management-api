package com.ankit.studentmanagement.service.impl;

import com.ankit.studentmanagement.dto.request.StudentRequest;
import com.ankit.studentmanagement.dto.response.StudentResponse;
import com.ankit.studentmanagement.entity.Student;
import com.ankit.studentmanagement.exception.StudentEmailAlreadyExistsException;
import com.ankit.studentmanagement.exception.StudentNotFoundException;
import com.ankit.studentmanagement.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {


    StudentServiceImpl studentService;

    @Mock
    StudentRepository studentRepository;

    @Captor
    ArgumentCaptor<Student> studentArgumentCaptor;

    @BeforeEach
    void setUp() {
        studentService = new StudentServiceImpl(studentRepository);
    }

    @Test
    void shouldCreateStudent() {
        //given
        StudentRequest studentRequest = new StudentRequest("Person4", "Person4@gmail.com", 54);

        //when
        when(studentRepository.save(any(Student.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        studentService.createStudent(studentRequest);


        //then
        verify(studentRepository).save(studentArgumentCaptor.capture());
        Student studentCaptured = studentArgumentCaptor.getValue();

        assertThat(studentCaptured.getName()).isEqualTo(studentRequest.name());
        assertThat(studentCaptured.getEmail()).isEqualTo(studentRequest.email());
        assertThat(studentCaptured.getAge()).isEqualTo(studentRequest.age());

    }

    @Test
    void shouldGetAllStudents() {
        //given
        Pageable pageable = PageRequest.of(0, 10);
        when(studentRepository.findAll(pageable))
                .thenReturn(Page.empty(pageable));

        //when
        Page<StudentResponse> responsePage = studentService.getAllStudents(pageable);

        //then
        verify(studentRepository).findAll(pageable);
    }

    @Test
    void shouldUpdateStudents() {
        //given
        Student existingStudent = new Student(5, 50, "Person5", "Person5@gmail.com");
        Student anotherStudent = new Student(6, 60, "Person6", "Person6@gmail.com");

        when(studentRepository.findById(5))
                .thenReturn(Optional.of(existingStudent));

        when(studentRepository.findStudentByEmail("Person6@gmail.com"))
                .thenReturn(Optional.of(anotherStudent));

        StudentRequest studentRequest = new StudentRequest(
                "Person5",
                "Person6@gmail.com",
                50
        );
        //when
        //then
        assertThatThrownBy(() ->
                studentService.updateStudents(5, studentRequest))
                .isInstanceOf(StudentEmailAlreadyExistsException.class);

        verify(studentRepository, never()).save(any());
    }

    @Test
    void shouldOnlyUpdateStudentName() {

        Student student = new Student(
                7,
                70,
                "Person7",
                "Person7@gmail.com"
        );
        String newName = "Person8";
        when(studentRepository.findById(7))
                .thenReturn(Optional.of(student));

      studentService.updateStudentName(7, newName);

      verify(studentRepository).save(studentArgumentCaptor.capture());
      Student studentCapture = studentArgumentCaptor.getValue();

      assertThat(studentCapture.getName()).isEqualTo(newName);
      assertThat(studentCapture.getAge()).isEqualTo(70);
      assertThat(studentCapture.getEmail()).isEqualTo("Person7@gmail.com");
    }

    @Test
    void shouldThrowStudentNotFoundExceptionWhenIdDoesNotExist(){
        Integer id = 5;

        when(studentRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(()->
        studentService.deleteStudent(id))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessage("Student with id : " + id + " is not Found");

        verify(studentRepository, never()).deleteById(any());
    }

    @Test
    void shouldDeleteStudent(){
        Student student = new Student(8,80,"Person8","person8@gmail.com");

        when(studentRepository.findById(8)).thenReturn(Optional.of(student));

        studentService.deleteStudent(8);

        verify(studentRepository).findById(8);
        verify(studentRepository).delete(student);
    }





























}