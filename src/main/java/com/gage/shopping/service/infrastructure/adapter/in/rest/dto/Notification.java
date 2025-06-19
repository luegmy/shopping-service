package com.gage.shopping.service.infrastructure.adapter.in.rest.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Notification {

    private String code;
    private String message;
    private String description;
    private String action;
    @JsonIgnore
    private Map<String,String> metadata;
    private String uuid;
    private String timestamp;
    private String severity;
    private String category;

}
