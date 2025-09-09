package com.example.demo.domain;

import java.time.LocalDate;

public record UserRecord(Long id, String name, String email, LocalDate birthDate) {
}
