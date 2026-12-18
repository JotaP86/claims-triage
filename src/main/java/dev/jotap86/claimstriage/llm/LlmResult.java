package dev.jotap86.claimstriage.llm;

import dev.jotap86.claimstriage.model.Category;
import dev.jotap86.claimstriage.model.Urgency;

public record LlmResult(Category category, Urgency urgency, String summary, String suggestedReply) {
}
