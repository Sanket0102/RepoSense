package com.llm.JavaLLMBackend.entity;

import java.time.Instant;

public interface UserQuestionSummary {
    public String getGithubUsername();
    public String getName();
    public String getContent();
    public String getChunkCount();
    public Instant getCreatedAt();
}
