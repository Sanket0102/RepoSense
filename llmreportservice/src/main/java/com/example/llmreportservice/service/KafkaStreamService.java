package com.example.llmreportservice.service;

import com.example.llmreportservice.dto.UserQuestionSummaryDto;
import com.example.llmreportservice.dto.UserQuestionSummaryEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class KafkaStreamService {

    @Autowired
    private ReportService reportService;

    @Autowired
    private EmailService emailService;

    @KafkaListener(topics = "user-topic",groupId = "user-group")
    public void getUserUsageData(UserQuestionSummaryEvent event){
        event.getUserQuestions().stream().forEach(obj -> {
            System.out.println(obj.getUserName());
        });

        List<UserQuestionSummaryDto> userQuestionSummaryDtos = event.getUserQuestions();
        List<String> emailIds = userQuestionSummaryDtos.stream()
                .map(UserQuestionSummaryDto::getEmailIds)
                .filter(Objects::nonNull)
                .flatMap(List::stream)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());

        byte[] csv = reportService.generateCSV(userQuestionSummaryDtos);

        emailService.sendReport(csv,emailIds);

    }
}
