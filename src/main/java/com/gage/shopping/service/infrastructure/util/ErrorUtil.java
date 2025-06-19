package com.gage.shopping.service.infrastructure.util;

import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.Notification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.sql.Timestamp;
import java.util.UUID;

@Component
public class ErrorUtil {

    public GenericError<Void, Notification> buildNotificationException(
            String description, CategoryErrorType categoryErrorType, HttpStatus status ){
        Timestamp date= new Timestamp(System.currentTimeMillis());

        Notification notification= Notification.builder()
                .category(categoryErrorType.name())
                .code("E".concat(String.valueOf(status.value()))
                        .concat(categoryErrorType.getCode())
                        .concat(date.toString().replaceAll("[-: .]","")))
                .message(categoryErrorType.getMessage())
                .description(description)
                .action(categoryErrorType.getAction())
                .uuid(String.valueOf(UUID.randomUUID()))
                .timestamp(date.toString())
                .severity("E")
                .build();
        return GenericError.<Void,Notification>builder().notifications(notification).build();
    }
}
