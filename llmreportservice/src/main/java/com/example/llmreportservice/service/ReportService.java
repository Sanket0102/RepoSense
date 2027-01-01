package com.example.llmreportservice.service;

import com.example.llmreportservice.dto.UserQuestionSummaryDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class ReportService {

    public byte[] generateCSV(List<UserQuestionSummaryDto> userQuestionSummaryDtos){
        String fileName = "UserUsageReport_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv";
        StringBuilder csv = new StringBuilder();

        csv.append("Username,Name,Content,ChunkCount,Created At");

        for(UserQuestionSummaryDto dto : userQuestionSummaryDtos){
            csv.append(escapeCsv(dto.getUserName())).append(",");
            csv.append(escapeCsv(dto.getName())).append(",");
            csv.append(escapeCsv(dto.getContent())).append(",");
            csv.append(dto.getChunkCount()).append(",");
            csv.append(escapeCsv(
                    String.valueOf(dto.getCreatedAt())));

            csv.append("\n");
        }

        return csv.toString().getBytes(StandardCharsets.UTF_8);
    }
    private String escapeCsv(String value) {

        if (value == null) {
            return "";
        }

        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
