package com.shubhangi.inventorymanagement.dto;

import java.time.LocalDateTime;

public class ApiErrorResponse{
    private LocalDateTime timeStamp;
    private int status;
    private String message;

    public ApiErrorResponse(int status, String message){
        this.timeStamp = LocalDateTime.now();
        this.status = status;
        this.message = message;
    }

    public LocalDateTime getTimeStamp(){
        return timeStamp;
    }

    public int getStatus(){
        return status;
    }

    public String getMessage(){
        return message;
    }

}