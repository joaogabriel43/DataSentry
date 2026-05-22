package com.datasentry.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ValidationRunRepository extends JpaRepository<ValidationRun, Long> {

    @Query(value = "SELECT * FROM validation_runs ORDER BY started_at DESC LIMIT 50", nativeQuery = true)
    List<ValidationRun> findTop50ByOrderByStartedAtDesc();
}
