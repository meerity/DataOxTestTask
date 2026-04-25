package com.example.dataoxtask.repository;

import com.example.dataoxtask.model.Vacancy;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface VacancyRepository extends JpaRepository<Vacancy, Long> {
    Optional<Vacancy> findByExternalId(String externalId);

    @Modifying
    @Transactional
    @Query("UPDATE Vacancy v SET v.isActive = false WHERE v.externalId NOT IN :activeIds")
    void deactivateMissingVacancies(@Param("activeIds") List<String> activeIds);

    Page<Vacancy> findByIsActiveTrue(org.springframework.data.domain.Pageable pageable);

    Page<Vacancy> findByIsActiveTrueAndLocationContainingIgnoreCase(String location, org.springframework.data.domain.Pageable pageable);
}