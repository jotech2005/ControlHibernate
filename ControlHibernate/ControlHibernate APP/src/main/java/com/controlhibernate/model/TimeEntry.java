package com.controlhibernate.model;

import jakarta.persistence.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "time_entries")
public class TimeEntry {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String person;

    @Column(name = "entry_type", nullable = false)
    private String type;

    @Column(nullable = false)
    private LocalDate date;

    @Column(name = "entry_time", nullable = false)
    private LocalTime entryTime;

    @Column(name = "exit_time")
    private LocalTime exitTime;

    @Column(name = "expected_entry_time")
    private LocalTime expectedEntryTime = LocalTime.of(6, 0);

    @Column(name = "expected_exit_time")
    private LocalTime expectedExitTime = LocalTime.of(14, 0);

    @Column(name = "weather")
    private String weatherDescription;

    @Column(name = "duration_minutes")
    private long durationMinutes;

    public TimeEntry() {
    }

    public TimeEntry(String person, String type, LocalDate date, LocalTime entryTime, LocalTime exitTime, String weatherDescription) {
        this.person = person;
        this.type = type;
        this.date = date;
        this.entryTime = entryTime;
        this.exitTime = exitTime;
        this.weatherDescription = weatherDescription;
        this.durationMinutes = calculateDurationMinutes();
        if (this.expectedEntryTime == null) {
            this.expectedEntryTime = LocalTime.of(6, 0);
        }
        if (this.expectedExitTime == null) {
            this.expectedExitTime = LocalTime.of(14, 0);
        }
    }

    private long calculateDurationMinutes() {
        if (entryTime != null && exitTime != null) {
            return Duration.between(LocalDateTime.of(date, entryTime), LocalDateTime.of(date, exitTime)).toMinutes();
        }
        return 0;
    }

    public void recomputeDuration() {
        this.durationMinutes = calculateDurationMinutes();
    }

    public Long getId() {
        return id;
    }

    public String getPerson() {
        return person;
    }

    public void setPerson(String person) {
        this.person = person;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getEntryTime() {
        return entryTime;
    }

    public void setEntryTime(LocalTime entryTime) {
        this.entryTime = entryTime;
    }

    public LocalTime getExitTime() {
        return exitTime;
    }

    public void setExitTime(LocalTime exitTime) {
        this.exitTime = exitTime;
    }

    public LocalTime getExpectedEntryTime() {
        return expectedEntryTime;
    }

    public void setExpectedEntryTime(LocalTime expectedEntryTime) {
        this.expectedEntryTime = expectedEntryTime;
    }

    public LocalTime getExpectedExitTime() {
        return expectedExitTime;
    }

    public void setExpectedExitTime(LocalTime expectedExitTime) {
        this.expectedExitTime = expectedExitTime;
    }

    public String getWeatherDescription() {
        return weatherDescription;
    }

    public void setWeatherDescription(String weatherDescription) {
        this.weatherDescription = weatherDescription;
    }

    public long getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(long durationMinutes) {
        this.durationMinutes = durationMinutes;
    }
}
