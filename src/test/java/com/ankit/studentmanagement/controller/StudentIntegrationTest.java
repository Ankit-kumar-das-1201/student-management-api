package com.ankit.studentmanagement.controller;

import com.ankit.studentmanagement.dto.request.StudentRequest;
import com.ankit.studentmanagement.dto.response.StudentResponse;
import com.ankit.studentmanagement.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.List;
import java.util.Objects;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.*;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StudentIntegrationTest {

    @Autowired
    private StudentRepository studentRepository;    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgreSQLContainer
            = new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"));

    @Autowired
    TestRestTemplate testRestTemplate;
    @Test
    void canEstablishConnection(){
        assertThat(postgreSQLContainer.isCreated()).isTrue();
        assertThat(postgreSQLContainer.isRunning()).isTrue();
    }

//    @Test
//    void shouldCreateStudent(){
//        StudentRequest studentRequest = new StudentRequest(
//                "Person9" ,
//                "person9@gmail.com",
//                90
//        );
//        //when
//        ResponseEntity<Void> createStudentResponse =
//                testRestTemplate.exchange(
//                        "/api/students",
//                        HttpMethod.POST,
//                        new HttpEntity<>(studentRequest),
//                        Void.class
//                );
//        //then
//        assertThat(createStudentResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
//        //get all studentRequest
//        our controller returns a paginated response:
//        Page<StudentResponse>
//        But Page is an interface, not a concrete class that Jackson can instantiate directly.
//        ResponseEntity<Page<StudentResponse>> allStudentResponse = testRestTemplate.exchange(
//                "/api/students",
//                HttpMethod.GET,
//                null,
//                new ParameterizedTypeReference<Page<StudentResponse>>() {},
//                Void.class
//        );
//        assertThat(allStudentResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
//
//        StudentResponse student = allStudentResponse.getBody()
//                .getContent()
//                .stream()
//                .filter(s -> s.email().equals(studentRequest.email()))
//                .findFirst()
//                .orElseThrow();
//
//        //comparison of student we created with studentRequest
//        assertThat(student.name()).isEqualTo(studentRequest.name());
//        assertThat(student.email()).isEqualTo(studentRequest.email());
//        assertThat(student.age()).isEqualTo(studentRequest.age());
//    }
    @Test
    void shouldCreateStudent() {

        StudentRequest studentRequest = new StudentRequest(
                "Person9",
                "person9@gmail.com",
                90
        );

        //when
        ResponseEntity<StudentResponse> createStudentResponse =
                testRestTemplate.exchange(
                        "/api/students",
                        POST,
                        new HttpEntity<>(studentRequest),
                        StudentResponse.class
                );

        //then
        assertThat(createStudentResponse.getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        StudentResponse student = createStudentResponse.getBody();

        assertThat(student).isNotNull();

        //comparison of student we created with studentRequest
        assertThat(student.name()).isEqualTo(studentRequest.name());
        assertThat(student.email()).isEqualTo(studentRequest.email());
        assertThat(student.age()).isEqualTo(studentRequest.age());
    }

    @Test
    void shouldUpdateStudent() {

        // Create a student
        StudentRequest studentRequest =
                new StudentRequest(
                        "Person 10",
                        "person10@gmail.com",
                        90
                );

        ResponseEntity<StudentResponse> createResponse =
                testRestTemplate.exchange(
                        "/api/students",
                        POST,
                        new HttpEntity<>(studentRequest),
                        StudentResponse.class
                );

        assertThat(createResponse.getStatusCode())
                .isEqualTo(HttpStatus.CREATED);

        // Getting  the ID of the created student
        StudentResponse createdStudent =
                Objects.requireNonNull(createResponse.getBody());

        Integer studentId = createdStudent.id();

        // Prepare updated student details
        StudentRequest updatedRequest =
                new StudentRequest(
                        "Person 10 Updated",
                        "person10updated@gmail.com",
                        95
                );

        //  Send PUT request
        ResponseEntity<StudentResponse> updateResponse =
                testRestTemplate.exchange(
                        "/api/students/" + studentId,
                        HttpMethod.PUT,
                        new HttpEntity<>(updatedRequest),
                        StudentResponse.class
                );

        assertThat(updateResponse.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        // Fetch the student again
        ResponseEntity<StudentResponse> getResponse =
                testRestTemplate.exchange(
                        "/api/students/" + studentId,
                        HttpMethod.GET,
                        null,
                        StudentResponse.class
                );

        System.out.println("Status: " + updateResponse.getStatusCode());
        System.out.println("Response: " + updateResponse.getBody());
        assertThat(getResponse.getStatusCode())
                .isEqualTo(HttpStatus.OK);

        StudentResponse updatedStudent =
                Objects.requireNonNull(getResponse.getBody());

        //  Verify updated data
        assertThat(updatedStudent.name())
                .isEqualTo("Person 10 Updated");

        assertThat(updatedStudent.email())
                .isEqualTo("person10updated@gmail.com");

        assertThat(updatedStudent.age())
                .isEqualTo(95);
    }


    @Test
    void shouldUpdateStudentByMe(){
        StudentRequest createStudent = new StudentRequest(
                "Person12",
                "person12@gmail.com",
                50
        );
        ResponseEntity<StudentResponse> studentResponseResponseEntity =
                testRestTemplate.exchange(
                        "/api/students",
                        POST,
                        new HttpEntity<>(createStudent),
                        StudentResponse.class
                );
        assertThat(studentResponseResponseEntity.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Integer studentId = studentResponseResponseEntity.getBody().id();

        StudentRequest updateStudent = new StudentRequest(
                "Updated Person12",
                "updatedperson12@gmail.com",
                50
        );
        ResponseEntity<StudentResponse> studentResponseResponseEntity1 =
                testRestTemplate.exchange(
                        "/api/students/" + studentId,
                        PUT,
                        new HttpEntity<>(updateStudent),
                        StudentResponse.class
                );
        assertThat(studentResponseResponseEntity1.getStatusCode()).isEqualTo(HttpStatus.OK);
        StudentResponse verfiedStudent = studentResponseResponseEntity1.getBody();

        assertThat(verfiedStudent.age()).isEqualTo(updateStudent.age());
        assertThat(verfiedStudent.email()).isEqualTo(updateStudent.email());
        assertThat(verfiedStudent.name()).isEqualTo(updateStudent.name());

    }

    @Test
    void shouldReturnStudentsWithPagination(){
        studentRepository.deleteAll();
        List<StudentRequest> studentRequestList =List.of(
                new StudentRequest(
                        "Person14","person14@gmail.com",40),
                new StudentRequest(
                        "Person15","person15@gmail.com",50),
                new StudentRequest(
                        "Person16","person16@gmail.com",60)
        );
        for(StudentRequest studentRequest : studentRequestList){
            ResponseEntity<StudentResponse> studentResponseResponseEntity =
                    testRestTemplate.exchange(
                            "/api/students",
                            POST,
                            new HttpEntity<>(studentRequest),
                            StudentResponse.class
                    );
            assertThat(studentResponseResponseEntity.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        }

        ResponseEntity<JsonNode> studentResponseResponseEntity =
                testRestTemplate.exchange(
                        "/api/students?page=0&size=2",
                        GET,
                        null,
                        JsonNode.class
                );
        assertThat(studentResponseResponseEntity.getStatusCode()).isEqualTo(HttpStatus.OK);
        JsonNode body = studentResponseResponseEntity.getBody();

        assertThat(body.get("content").size()).isEqualTo(2);
        assertThat(body.get("totalElements").asInt()).isEqualTo(3);
        assertThat(body.get("totalPages").asInt()).isEqualTo(2);
        assertThat(body.get("number").asInt()).isEqualTo(0);
        assertThat(body.get("size").asInt()).isEqualTo(2);
    }


    @Test
    void deleteStudent() {

        StudentRequest studentRequest = new StudentRequest(
                "Person 11",
                "person11@gmail.com",
                50
        );

        ResponseEntity<StudentResponse> createResponse =
                testRestTemplate.exchange(
                        "/api/students",
                        POST,
                        new HttpEntity<>(studentRequest),
                        StudentResponse.class
                );

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);

       StudentResponse createdStudent = Objects.requireNonNull(createResponse.getBody());
       Integer studentId = createdStudent.id();

       ResponseEntity<StudentResponse> studentResponseResponseEntity  =
               testRestTemplate.exchange(
                       "/api/students/" + studentId,
                       HttpMethod.DELETE,
                       null,
                       StudentResponse.class
               );
       assertThat(studentResponseResponseEntity.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

       ResponseEntity<StudentResponse> getDeletedStudentId =
               testRestTemplate.exchange(
                       "/api/students/" + studentId,
                       GET,
                       null,
                       StudentResponse.class
               );
       assertThat(getDeletedStudentId.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

    }
}