package com.api.api.exeception;

public class CoursNotFoundException extends RuntimeException {
    public CoursNotFoundException(Long id) {
        super("Cours non trouvé avec l'ID: " + id);
    }
}

