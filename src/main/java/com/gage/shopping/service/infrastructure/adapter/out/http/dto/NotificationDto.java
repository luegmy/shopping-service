package com.gage.shopping.service.infrastructure.adapter.out.http.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.*;

import java.util.Map;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class NotificationDto {

    private String category;
    private String code;
    private String message;
    private String plainMessage;
    private String action;
    @JsonIgnore
    private Map<String,String> metadata;
    private String uuid;
    private String timestamp;
    private String severity;


    public NotificationDto(NotificationDto notification) {
        this.code = notification.getCode();
        this.message = notification.getMessage();
        this.plainMessage = notification.getPlainMessage();
        this.action = notification.getAction();
        this.metadata = notification.getMetadata();
        this.uuid = notification.getUuid();
        this.timestamp = notification.getTimestamp();
        this.severity = notification.getSeverity();
        this.category = notification.getCategory();
    }
}
