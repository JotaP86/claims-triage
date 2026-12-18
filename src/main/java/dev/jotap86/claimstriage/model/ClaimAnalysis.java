package dev.jotap86.claimstriage.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "claim_analysis")
public class ClaimAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 5000)
    private String claimText;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Category category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Urgency urgency;

    @Column(length = 1000)
    private String summary;

    @Column(length = 2000)
    private String suggestedReply;

    @Column(nullable = false)
    private String provider;

    @Column(nullable = false)
    private Instant createdAt;

    // JPA necesita un constructor vacío
    protected ClaimAnalysis() {
    }

    public ClaimAnalysis(String claimText, Category category, Urgency urgency,
                         String summary, String suggestedReply, String provider) {
        this.claimText = claimText;
        this.category = category;
        this.urgency = urgency;
        this.summary = summary;
        this.suggestedReply = suggestedReply;
        this.provider = provider;
        this.createdAt = Instant.now();
    }

    public Long getId() { return id; }
    public String getClaimText() { return claimText; }
    public Category getCategory() { return category; }
    public Urgency getUrgency() { return urgency; }
    public String getSummary() { return summary; }
    public String getSuggestedReply() { return suggestedReply; }
    public String getProvider() { return provider; }
    public Instant getCreatedAt() { return createdAt; }
}
