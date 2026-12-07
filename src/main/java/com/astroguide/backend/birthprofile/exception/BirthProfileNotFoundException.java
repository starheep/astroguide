package com.astroguide.backend.birthprofile.exception;

public class BirthProfileNotFoundException extends RuntimeException {

    public BirthProfileNotFoundException(Long id) {
        super("Birth profile not found with id: " + id);
    }
}
