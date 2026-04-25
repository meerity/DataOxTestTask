package com.example.dataoxtask.controller;

import com.example.dataoxtask.model.Vacancy;
import com.example.dataoxtask.repository.VacancyRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/vacancies")
@RequiredArgsConstructor
@Tag(name = "Vacancy API", description = "Endpoints for viewing and filtering collected vacancies")
public class VacancyController {

    private final VacancyRepository vacancyRepository;

    @GetMapping
    @Operation(summary = "Get list of active vacancies",
            description = "Returns vacancies with pagination support. Optionally can be filtered by location.")
    public Page<Vacancy> getVacancies(
            @Parameter(description = "Filter by location (e.g., Germany, Remote)")
            @RequestParam(required = false) String location,

            @Parameter(description = "Page number (starting from 0)")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "Number of items per page")
            @RequestParam(defaultValue = "20") int size) {

        Pageable pageable = PageRequest.of(page, size);

        if (location != null && !location.trim().isEmpty()) {
            return vacancyRepository.findByIsActiveTrueAndLocationContainingIgnoreCase(location.trim(), pageable);
        }

        return vacancyRepository.findByIsActiveTrue(pageable);
    }
}