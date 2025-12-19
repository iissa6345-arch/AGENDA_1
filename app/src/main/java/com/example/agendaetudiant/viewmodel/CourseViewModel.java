package com.example.agendaetudiant.viewmodel;

import android.app.Application;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.agendaetudiant.model.Course;
import com.example.agendaetudiant.repository.CourseRepository;
import java.util.List;

public class CourseViewModel extends AndroidViewModel {
    private CourseRepository repository;
    private LiveData<List<Course>> allCourses;

    public CourseViewModel(Application application) {
        super(application);
        repository = new CourseRepository(application);
        allCourses = repository.getAllCourses();
    }

    public void insert(Course course) {
        repository.insert(course);
    }

    public void update(Course course) {
        repository.update(course);
    }

    public void delete(Course course) {
        repository.delete(course);
    }

    public LiveData<List<Course>> getAllCourses() {
        return allCourses;
    }

    // Méthode pour le filtrage et la recherche
    public LiveData<List<Course>> searchCourses(String query) {
        return repository.searchCourses(query);
    }
}