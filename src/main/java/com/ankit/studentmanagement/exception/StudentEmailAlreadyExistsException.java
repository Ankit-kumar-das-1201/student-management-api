package com.ankit.studentmanagement.exception;

public class StudentEmailAlreadyExistsException extends RuntimeException {
    public StudentEmailAlreadyExistsException(String email) {
        super("Student with email: " + email +" already exist");
    }
}
