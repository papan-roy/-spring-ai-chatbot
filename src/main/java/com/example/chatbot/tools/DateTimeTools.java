package com.example.chatbot.tools;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DateTimeTools {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy, hh:mm a z");

    private final ZoneId zone;

    public DateTimeTools(@Value("${chatbot.timezone:Asia/Kolkata}") String timezone) {
        this.zone = ZoneId.of(timezone);
    }

    // The model has no clock, so it calls this when the user asks about "today".
    @Tool(description = "Get the current date, day of the week and time for the user")
    public String getCurrentDateTime() {
        return ZonedDateTime.now(zone).format(FORMAT);
    }
}
