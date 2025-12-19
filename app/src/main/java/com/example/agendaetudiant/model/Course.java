package com.example.agendaetudiant.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "courses_table")
public class Course {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String name;
    private String professor;
    private String room;
    private String dayOfWeek;
    private String startTime;
    private String endTime;
    private String type; // CM, TD, TP, Autre

    public Course(String name, String professor, String room, String dayOfWeek, String startTime, String endTime, String type) {
        this.name = name;
        this.professor = professor;
        this.room = room;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
        this.type = type;
    }

    // --- Getters et Setters ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public String getProfessor() {
        return professor;
    }

    public String getRoom() {
        return room;
    }

    public String getDayOfWeek() {
        return dayOfWeek;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getType() {
        return type;
    }
}