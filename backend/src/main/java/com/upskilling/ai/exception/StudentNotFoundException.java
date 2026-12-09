package com.upskilling.ai.exception;

public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(Long studentId) {
        super("Student not found: " + studentId);
    }
}
