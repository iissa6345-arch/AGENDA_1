package com.example.agendaetudiant.repository;

import android.app.Application;
import androidx.lifecycle.LiveData;
import com.example.agendaetudiant.db.AppDatabase;
import com.example.agendaetudiant.db.CourseDao;
import com.example.agendaetudiant.model.Course;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CourseRepository {
    private CourseDao courseDao;
    private LiveData<List<Course>> allCourses;
    private static final int NUMBER_OF_THREADS = 4;
    static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public CourseRepository(Application application) {
        AppDatabase database = AppDatabase.getDatabase(application);
        courseDao = database.courseDao();
        allCourses = courseDao.getAllCourses();
    }

    public void insert(Course course) {
        databaseWriteExecutor.execute(() -> {
            courseDao.insert(course);
        });
    }

    public void update(Course course) {
        databaseWriteExecutor.execute(() -> {
            courseDao.update(course);
        });
    }

    public void delete(Course course) {
        databaseWriteExecutor.execute(() -> {
            courseDao.delete(course);
        });
    }

    public LiveData<List<Course>> getAllCourses() {
        return allCourses;
    }

    // Méthode pour le filtrage et la recherche
    public LiveData<List<Course>> searchCourses(String query) {
        // La LiveData est gérée par Room, pas besoin de thread ici.
        return courseDao.searchCourses(query);
    }
}