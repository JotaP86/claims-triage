package dev.jotap86.claimstriage.service;

public class ClaimNotFoundException extends RuntimeException {

    public ClaimNotFoundException(Long id) {
        super("No existe ningún análisis con id " + id);
    }
}
