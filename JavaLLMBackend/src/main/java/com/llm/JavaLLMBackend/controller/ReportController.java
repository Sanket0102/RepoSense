package com.llm.JavaLLMBackend.controller;

import com.llm.JavaLLMBackend.dto.request.EmailsRequest;
import com.llm.JavaLLMBackend.repositories.UsersRepository;
import com.llm.JavaLLMBackend.services.KafkaService;
import com.llm.JavaLLMBackend.services.UsersServices;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/reports")
public class ReportController {

    @Autowired
    private KafkaService kafkaService;

    @Autowired
    private UsersServices usersServices;

    @PostMapping("/generate-report/{userId}")
    public ResponseEntity<String> generateReport(@PathVariable("userId") UUID userId, @RequestBody EmailsRequest emailIds){
        try {
            kafkaService.sendMessage(userId,emailIds.getEmails());
            return ResponseEntity.ok("Report Generated");
        }
        catch (RuntimeException e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().body("Report Failed");
        }
    }

    @GetMapping("/get-emails/{user_id}")
    public ResponseEntity<List<String>> getEmails(@PathVariable("user_id") UUID user_id){
        List<String> emailList = usersServices.getEmailList(user_id);
        return ResponseEntity.ok(emailList);
    }
}
