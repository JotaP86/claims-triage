package dev.jotap86.claimstriage.repository;

import dev.jotap86.claimstriage.model.ClaimAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimAnalysisRepository extends JpaRepository<ClaimAnalysis, Long> {

    List<ClaimAnalysis> findAllByOrderByCreatedAtDesc();
}
