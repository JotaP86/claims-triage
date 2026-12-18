package dev.jotap86.claimstriage.web;

import dev.jotap86.claimstriage.model.ClaimAnalysis;

import java.time.Instant;

public record ClaimResponse(
        Long id,
        String category,
        String urgency,
        String summary,
        String suggestedReply,
        String provider,
        Instant createdAt) {

    public static ClaimResponse from(ClaimAnalysis a) {
        return new ClaimResponse(
                a.getId(),
                a.getCategory().name(),
                a.getUrgency().name(),
                a.getSummary(),
                a.getSuggestedReply(),
                a.getProvider(),
                a.getCreatedAt());
    }
}
