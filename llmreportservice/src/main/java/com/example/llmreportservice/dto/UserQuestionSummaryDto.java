package com.example.llmreportservice.dto;

import lombok.*;

import java.time.Instant;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class UserQuestionSummaryDto {

    private String userName;
    private String name;
    private String content;
    private String chunkCount;
    private Instant createdAt;
    private List<String> emailIds;

}
