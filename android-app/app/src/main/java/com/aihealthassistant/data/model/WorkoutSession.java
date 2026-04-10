package com.aihealthassistant.data.model;

import java.util.List;

public class WorkoutSession {
    public int id;
    public String workout_type;
    public String muscle_group;
    public int duration_minutes;
    public int energy_rating;
    public String notes;
    public String date;
    public String created_at;
    public List<ExerciseLog> exercises;
}

