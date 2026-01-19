package com.task.jobscheduler.model.form;

import lombok.Getter;

@Getter
public class JobForm {
    
    private String idempotencyKey;
    private String payload;
}
