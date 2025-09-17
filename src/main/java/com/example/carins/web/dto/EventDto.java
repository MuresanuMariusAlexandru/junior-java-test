package com.example.carins.web.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;

public record EventDto (LocalDate date, EventType eventType, Integer amount)
        implements Comparable<EventDto>{

    @Override
    public int compareTo(EventDto other) {
        return this.date.compareTo(other.date); // sorts ascending by date
    }
}
