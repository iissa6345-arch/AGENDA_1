package com.example.agendaetudiant.view;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.agendaetudiant.R;
import com.example.agendaetudiant.model.Course;
import com.example.agendaetudiant.viewmodel.CourseViewModel;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.appcompat.widget.SearchView;
import java.util.List;

public class MainActivity extends AppCompatActivity implements SearchView.OnQueryTextListener {
    public static final int ADD_COURSE_REQUEST = 1;
    public static final int EDIT_COURSE_REQUEST = 2;
    public static final int DELETE_COURSE_REQUEST_CODE = 3; // Code pour la suppression

    private CourseViewModel courseViewModel;
    private CourseAdapter adapter;
    private LiveData<List<Course>> currentCourses; // LiveData actuellement observée

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Gestion du bouton d'ajout
        FloatingActionButton buttonAddCourse = findViewById(R.id.button_add_course);
        buttonAddCourse.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditCourseActivity.class);
            startActivityForResult(intent, ADD_COURSE_REQUEST);
        });

        // 1. Initialisation du RecyclerView
        RecyclerView recyclerView = findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setHasFixedSize(true);
        adapter = new CourseAdapter();
        recyclerView.setAdapter(adapter);

        // 2. Initialisation du ViewModel et observation initiale
        courseViewModel = new ViewModelProvider(this).get(CourseViewModel.class);
        currentCourses = courseViewModel.getAllCourses();
        currentCourses.observe(this, courses -> {
            adapter.setCourses(courses);
        });

        // 3. Gérer le clic sur l'élément (Modification)
        adapter.setOnItemClickListener(course -> {
            Intent intent = new Intent(MainActivity.this, AddEditCourseActivity.class);

            // Passage des données complètes à modifier
            intent.putExtra(AddEditCourseActivity.EXTRA_ID, course.getId());
            intent.putExtra(AddEditCourseActivity.EXTRA_NAME, course.getName());
            intent.putExtra(AddEditCourseActivity.EXTRA_PROFESSOR, course.getProfessor());
            intent.putExtra(AddEditCourseActivity.EXTRA_ROOM, course.getRoom());
            intent.putExtra(AddEditCourseActivity.EXTRA_DAY, course.getDayOfWeek());
            intent.putExtra(AddEditCourseActivity.EXTRA_START_TIME, course.getStartTime());
            intent.putExtra(AddEditCourseActivity.EXTRA_END_TIME, course.getEndTime());
            intent.putExtra(AddEditCourseActivity.EXTRA_TYPE, course.getType());

            startActivityForResult(intent, EDIT_COURSE_REQUEST);
        });
    }

    // --- LOGIQUE DE RECHERCHE ET FILTRAGE (MENU) ---

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main_menu, menu);

        MenuItem searchItem = menu.findItem(R.id.action_search);
        SearchView searchView = (SearchView) searchItem.getActionView();

        if (searchView != null) {
            searchView.setOnQueryTextListener(this);
            searchView.setQueryHint("Rechercher...");
        }

        return true;
    }

    @Override
    public boolean onQueryTextSubmit(String query) {
        return false;
    }

    @Override
    public boolean onQueryTextChange(String newText) {
        performSearch(newText);
        return true;
    }

    private void performSearch(String query) {
        // Arrête l'observation de l'ancienne LiveData (importante pour la performance)
        if (currentCourses != null) {
            currentCourses.removeObservers(this);
        }

        if (query.isEmpty()) {
            // Revenir à tous les cours
            currentCourses = courseViewModel.getAllCourses();
        } else {
            // Lancer la recherche
            String searchQuery = "%" + query + "%";
            currentCourses = courseViewModel.searchCourses(searchQuery);
        }

        // Observer la nouvelle LiveData (résultats de recherche ou tous les cours)
        currentCourses.observe(this, courses -> {
            adapter.setCourses(courses);
        });
    }

    // --- GESTION DES RÉSULTATS D'ACTIVITÉ (AJOUT, MODIFICATION, SUPPRESSION) ---

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (data == null) return;

        // --------------------------------------------------------------------
        // CAS 1 : SUPPRESSION
        if (requestCode == EDIT_COURSE_REQUEST && resultCode == DELETE_COURSE_REQUEST_CODE) {
            int id = data.getIntExtra(AddEditCourseActivity.EXTRA_ID, -1);

            if (id != -1) {
                // Créer un objet Course minimaliste pour la suppression par Room
                Course courseToDelete = new Course("", "", "", "", "", "", "");
                courseToDelete.setId(id);

                courseViewModel.delete(courseToDelete);
                Toast.makeText(this, "Cours supprimé !", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Erreur lors de la suppression.", Toast.LENGTH_SHORT).show();
            }
            return;
        }
        // --------------------------------------------------------------------

        // Récupération des données pour AJOUT/MODIFICATION
        String name = data.getStringExtra(AddEditCourseActivity.EXTRA_NAME);
        String professor = data.getStringExtra(AddEditCourseActivity.EXTRA_PROFESSOR);
        String room = data.getStringExtra(AddEditCourseActivity.EXTRA_ROOM);
        String day = data.getStringExtra(AddEditCourseActivity.EXTRA_DAY);
        String start = data.getStringExtra(AddEditCourseActivity.EXTRA_START_TIME);
        String end = data.getStringExtra(AddEditCourseActivity.EXTRA_END_TIME);
        String type = data.getStringExtra(AddEditCourseActivity.EXTRA_TYPE);

        Course course = new Course(name, professor, room, day, start, end, type);

        // CAS 2 : AJOUT
        if (requestCode == ADD_COURSE_REQUEST && resultCode == RESULT_OK) {
            courseViewModel.insert(course);
            Toast.makeText(this, "Cours ajouté !", Toast.LENGTH_SHORT).show();

            // CAS 3 : MODIFICATION
        } else if (requestCode == EDIT_COURSE_REQUEST && resultCode == RESULT_OK) {
            int id = data.getIntExtra(AddEditCourseActivity.EXTRA_ID, -1);
            if (id != -1) {
                course.setId(id);
                courseViewModel.update(course);
                Toast.makeText(this, "Cours mis à jour !", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Erreur de mise à jour.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}