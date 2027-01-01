package com.example.llmreportservice.dto;

import lombok.Data;
import java.util.List;

@Data
public class UserQuestionSummaryEvent {

    private List<UserQuestionSummaryDto> userQuestions;

}