package com.ankit.studentmanagement.controller;

import com.ankit.studentmanagement.dto.request.LoginRequest;
import com.ankit.studentmanagement.dto.request.StudentRequest;
import com.ankit.studentmanagement.dto.request.UserRegisterRequest;
import com.ankit.studentmanagement.dto.response.LoginResponse;
import com.ankit.studentmanagement.dto.response.StudentResponse;
import com.ankit.studentmanagement.entity.Role;
import com.ankit.studentmanagement.repository.RoleRepository;
import com.ankit.studentmanagement.repository.StudentRepository;
import com.ankit.studentmanagement.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.*;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import tools.jackson.databind.JsonNode;

import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.http.HttpMethod.*;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class StudentIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgreSQLContainer
            = new PostgreSQLContainer<>(DockerImageName.parse("postgres:16-alpine"));

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private TestRestTemplate testRestTemplate;

    private HttpHeaders authHeaders;

    @BeforeEach
    void setUpAuth() {
        studentRepository.deleteAll();
        userRepository.deleteAll();

        if (roleRepository.findByName("ROLE_USER").isEmpty()) {
            Role userRole = new Role();
            userRole.setName("ROLE_USER");
            roleRepository.save(userRole);
        }

        UserRegisterRequest registerRequest = new UserRegisterRequest();
        registerRequest.setUsername("testuser");
        registerRequest.setPassword("Test@1234");
        testRestTemplate.postForEntity("/api/v1/auth/register", registerRequest, Void.class);

        LoginRequest loginRequest = new LoginRequest();
        loginRequest.setUsername("testuser");
        loginRequest.setPassword("Test@1234");
        ResponseEntity<LoginResponse> loginResponse =
                testRestTemplate.postForEntity("/api/v1/auth/login", loginRequest, LoginResponse.class);

        String token = Objects.requireNonNull(loginResponse.getBody()).getAccessToken();
        authHeaders = new HttpHeaders();
        authHeaders.setBearerAuth(token);
        authHeaders.setContentType(MediaType.APPLICATION_JSON);
    }

    @Test
    void canEstablishConnection() {
        assertThat(postgreSQLContainer.isCreated()).isTrue();
        assertThat(postgreSQLContainer.isRunning()).isTrue();
    }

    @Test
    void shouldCreateStudent() {
        StudentRequest studentRequest = new StudentRequest("Person9", "person9@gmail.com", 90);

        ResponseEntity<StudentResponse> createStudentResponse =
                testRestTemplate.exchange(
                        "/api/v1/students",
                        POST,
                        new HttpEntity<>(studentRequest, authHeaders),
                        StudentResponse.class
                );

        assertThat(createStudentResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        StudentResponse student = Objects.requireNonNull(createStudentResponse.getBody());
        assertThat(student.name()).isEqualTo(studentRequest.name());
        assertThat(student.email()).isEqualTo(studentRequest.email());
        assertThat(student.age()).isEqualTo(studentRequest.age());
    }

    @Test
    void shouldUpdateStudent() {
        StudentRequest studentRequest = new StudentRequest("Person 10", "person10@gmail.com", 90);

        ResponseEntity<StudentResponse> createResponse =
                testRestTemplate.exchange(
                        "/api/v1/students",
                        POST,
                        new HttpEntity<>(studentRequest, authHeaders),
                        StudentResponse.class
                );

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Integer studentId = Objects.requireNonNull(createResponse.getBody()).id();

        StudentRequest updatedRequest = new StudentRequest("Person 10 Updated", "person10updated@gmail.com", 95);

        ResponseEntity<StudentResponse> updateResponse =
                testRestTemplate.exchange(
                        "/api/v1/students/" + studentId,
                        PUT,
                        new HttpEntity<>(updatedRequest, authHeaders),
                        StudentResponse.class
                );

        assertThat(updateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        ResponseEntity<StudentResponse> getResponse =
                testRestTemplate.exchange(
                        "/api/v1/students/" + studentId,
                        GET,
                        new HttpEntity<>(authHeaders),
                        StudentResponse.class
                );

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        StudentResponse updatedStudent = Objects.requireNonNull(getResponse.getBody());
        assertThat(updatedStudent.name()).isEqualTo("Person 10 Updated");
        assertThat(updatedStudent.email()).isEqualTo("person10updated@gmail.com");
        assertThat(updatedStudent.age()).isEqualTo(95);
    }

    @Test
    void shouldUpdateStudentByMe() {
        StudentRequest createStudent = new StudentRequest("Person12", "person12@gmail.com", 50);

        ResponseEntity<StudentResponse> createResponse =
                testRestTemplate.exchange(
                        "/api/v1/students",
                        POST,
                        new HttpEntity<>(createStudent, authHeaders),
                        StudentResponse.class
                );
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Integer studentId = Objects.requireNonNull(createResponse.getBody()).id();

        StudentRequest updateStudent = new StudentRequest("Updated Person12", "updatedperson12@gmail.com", 50);

        ResponseEntity<StudentResponse> updateResponse =
                testRestTemplate.exchange(
                        "/api/v1/students/" + studentId,
                        PUT,
                        new HttpEntity<>(updateStudent, authHeaders),
                        StudentResponse.class
                );
        assertThat(updateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        StudentResponse verifiedStudent = Objects.requireNonNull(updateResponse.getBody());
        assertThat(verifiedStudent.age()).isEqualTo(updateStudent.age());
        assertThat(verifiedStudent.email()).isEqualTo(updateStudent.email());
        assertThat(verifiedStudent.name()).isEqualTo(updateStudent.name());
    }

    @Test
    void shouldReturnStudentsWithPagination() {
        List<StudentRequest> studentRequestList = List.of(
                new StudentRequest("Person14", "person14@gmail.com", 40),
                new StudentRequest("Person15", "person15@gmail.com", 50),
                new StudentRequest("Person16", "person16@gmail.com", 60)
        );
        for (StudentRequest studentRequest : studentRequestList) {
            ResponseEntity<StudentResponse> response =
                    testRestTemplate.exchange(
                            "/api/v1/students",
                            POST,
                            new HttpEntity<>(studentRequest, authHeaders),
                            StudentResponse.class
                    );
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        }

        ResponseEntity<JsonNode> pageResponse =
                testRestTemplate.exchange(
                        "/api/v1/students?page=0&size=2",
                        GET,
                        new HttpEntity<>(authHeaders),
                        JsonNode.class
                );
        assertThat(pageResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        JsonNode body = Objects.requireNonNull(pageResponse.getBody());

        assertThat(body.get("content").size()).isEqualTo(2);
        assertThat(body.get("totalElements").asInt()).isEqualTo(3);
        assertThat(body.get("totalPages").asInt()).isEqualTo(2);
        assertThat(body.get("number").asInt()).isEqualTo(0);
        assertThat(body.get("size").asInt()).isEqualTo(2);
    }

    @Test
    void deleteStudent() {
        StudentRequest studentRequest = new StudentRequest("Person 11", "person11@gmail.com", 50);

        ResponseEntity<StudentResponse> createResponse =
                testRestTemplate.exchange(
                        "/api/v1/students",
                        POST,
                        new HttpEntity<>(studentRequest, authHeaders),
                        StudentResponse.class
                );

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Integer studentId = Objects.requireNonNull(createResponse.getBody()).id();

        ResponseEntity<StudentResponse> deleteResponse =
                testRestTemplate.exchange(
                        "/api/v1/students/" + studentId,
                        DELETE,
                        new HttpEntity<>(authHeaders),
                        StudentResponse.class
                );
        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<StudentResponse> getDeletedResponse =
                testRestTemplate.exchange(
                        "/api/v1/students/" + studentId,
                        GET,
                        new HttpEntity<>(authHeaders),
                        StudentResponse.class
                );
        assertThat(getDeletedResponse.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }
}