package com.example.agendaetudiant.db;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import com.example.agendaetudiant.model.Course;
import java.util.List;

@Dao
public interface CourseDao {

    @Insert
    void insert(Course course);

    @Update
    void update(Course course);

    @Delete
    void delete(Course course);

    // Récupère tous les cours, triés par jour de la semaine et heure de début
    @Query("SELECT * FROM courses_table ORDER BY CASE dayOfWeek WHEN 'Lundi' THEN 1 WHEN 'Mardi' THEN 2 WHEN 'Mercredi' THEN 3 WHEN 'Jeudi' THEN 4 WHEN 'Vendredi' THEN 5 WHEN 'Samedi' THEN 6 ELSE 7 END, startTime ASC")
    LiveData<List<Course>> getAllCourses();

    // Requête de recherche/filtrage
    @Query("SELECT * FROM courses_table WHERE name LIKE :searchQuery OR professor LIKE :searchQuery OR room LIKE :searchQuery OR dayOfWeek LIKE :searchQuery ORDER BY CASE dayOfWeek WHEN 'Lundi' THEN 1 WHEN 'Mardi' THEN 2 WHEN 'Mercredi' THEN 3 WHEN 'Jeudi' THEN 4 WHEN 'Vendredi' THEN 5 WHEN 'Samedi' THEN 6 ELSE 7 END, startTime ASC")
    LiveData<List<Course>> searchCourses(String searchQuery);
}