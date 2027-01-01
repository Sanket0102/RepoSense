package com.llm.JavaLLMBackend.services;

import com.llm.JavaLLMBackend.dto.UserQuestionSummaryDto;
import com.llm.JavaLLMBackend.dto.UserQuestionSummaryEvent;
import com.llm.JavaLLMBackend.repositories.UsersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class KafkaService {

    @Autowired
    private KafkaTemplate<String,Object> kafkaTemplate;

    @Autowired
    private UsersRepository usersRepository;

    public boolean sendMessage(UUID userId,List<String> emailIds){
            List<UserQuestionSummaryDto> dtos = toUserQuestionSummary(userId,emailIds);
            UserQuestionSummaryEvent event = new UserQuestionSummaryEvent();
            event.setUserQuestions(dtos);
            kafkaTemplate.send("user-topic", event)
                    .whenComplete((result,exception) -> {
                        if(exception != null){
                            System.out.println("Kafka Sending Failed");
                            exception.printStackTrace();
                        }
                        else{
                            System.out.println("Message Sent Successfully");
                            System.out.println("Partition : " + result.getRecordMetadata().partition());
                            System.out.println("Offset : " + result.getRecordMetadata().offset());
                        }
                    });
            return true;

    }

    public List<UserQuestionSummaryDto> toUserQuestionSummary(UUID userId,List<String> emailIds){
     List<UserQuestionSummaryDto> list = usersRepository.getUserQuestion(userId).stream().map( obj -> {
                    UserQuestionSummaryDto dto = new UserQuestionSummaryDto();
                    dto.setUserName(obj.getGithubUsername());
                    dto.setName(obj.getGithubUsername());
                    dto.setCreatedAt(obj.getCreatedAt());
                    dto.setChunkCount(obj.getChunkCount());
                    dto.setContent(obj.getContent());
                    dto.setEmailIds(emailIds);
                    return dto;
                }
        ).toList();
     return list;
    }

}
