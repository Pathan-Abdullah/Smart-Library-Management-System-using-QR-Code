package com.library.management.dto;

public class ReturnResponseDTO {
    private String message;
    private int fineAmount;

    public ReturnResponseDTO(String message, int fineAmount) {
        this.message = message;
        this.fineAmount = fineAmount;
    }

    public String getMessage() {
        return message;
    }

    public int getFineAmount() {
        return fineAmount;
    }
}
