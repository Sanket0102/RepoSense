package com.llm.JavaLLMBackend.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class EmailBody {

    private String email;
    private boolean primary;
    private boolean verified;
    private String visibility;
}
