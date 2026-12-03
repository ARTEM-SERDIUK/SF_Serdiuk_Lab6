package com.example.lab6.model;

import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@Component
@Scope("prototype")
public class VoteReceipt {
    private final String receiptCode = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    private final String timestamp = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));

    public String getInfo(String voter, String candidateName) {
        return "Квитанція #" + receiptCode + " (" + timestamp + "): " + voter + " -> " + candidateName;
    }
}