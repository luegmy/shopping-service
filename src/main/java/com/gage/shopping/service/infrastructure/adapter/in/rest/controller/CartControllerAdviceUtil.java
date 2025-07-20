package com.gage.shopping.service.infrastructure.adapter.in.rest.controller;

import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.Notification;
import com.gage.shopping.service.infrastructure.util.CategoryErrorType;
import com.gage.shopping.service.infrastructure.adapter.in.rest.dto.GenericError;
import org.springframework.http.HttpStatus;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

public final class CartControllerAdviceUtil {

    private CartControllerAdviceUtil() {
    }

    public static GenericError<Void, Notification> buildNotificationException(
            String description, CategoryErrorType categoryErrorType, HttpStatus status) {
        Timestamp date = new Timestamp(System.currentTimeMillis());

        Notification notification = Notification.builder()
                .category(categoryErrorType.name())
                .code("E".concat(String.valueOf(status.value()))
                        .concat(categoryErrorType.getCode())
                        .concat(date.toString().replaceAll("[-: .]", "")))
                .message(categoryErrorType.getMessage())
                .description(description)
                .action(categoryErrorType.getAction())
                .uuid(UUID.randomUUID().toString())
                .timestamp(date.toString())
                .severity("E")
                .build();
        return GenericError.<Void, Notification>builder().notification(notification).build();
    }

    public static GenericError<Void, Notification> buildNotificationException(
            List<String> fieldErrors,
            CategoryErrorType categoryErrorType) {

        List<Notification> notifications = fieldErrors.stream()
                .map(fieldError -> Notification.builder()
                        .category(categoryErrorType.name())
                        .message(categoryErrorType.getMessage())
                        .description(fieldError)
                        .action(categoryErrorType.getAction())
                        .build())
                .toList();
        return GenericError.<Void, Notification>builder()
                .notifications(notifications)
                .build();
    }

}
