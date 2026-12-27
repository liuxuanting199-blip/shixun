package com.lexical.spark.exception;

import com.lexical.spark.entity.UserStory;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GlobalExceptionHandlerTest {

    @Test
    void optimisticLockConflictIsReportedAsRetryableConflict() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        var response = handler.handleRuntime(new ObjectOptimisticLockingFailureException(UserStory.class, 3L));

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals(409, response.getBody().getCode());
        assertEquals("故事状态刚刚发生变化，请刷新后重试", response.getBody().getMessage());
    }
}
