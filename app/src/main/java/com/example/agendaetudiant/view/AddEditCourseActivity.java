package com.example.agendaetudiant.view;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.agendaetudiant.R;
import com.example.agendaetudiant.utils.AlarmReceiver;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AddEditCourseActivity extends AppCompatActivity {

    // Clés Intent
    public static final String EXTRA_ID = "com.example.agendaetudiant.EXTRA_ID";
    public static final String EXTRA_NAME = "com.example.agendaetudiant.EXTRA_NAME";
    public static final String EXTRA_PROFESSOR = "com.example.agendaetudiant.EXTRA_PROFESSOR";
    public static final String EXTRA_ROOM = "com.example.agendaetudiant.EXTRA_ROOM";
    public static final String EXTRA_DAY = "com.example.agendaetudiant.EXTRA_DAY";
    public static final String EXTRA_START_TIME = "com.example.agendaetudiant.EXTRA_START_TIME";
    public static final String EXTRA_END_TIME = "com.example.agendaetudiant.EXTRA_END_TIME";
    public static final String EXTRA_TYPE = "com.example.agendaetudiant.EXTRA_TYPE";

    private EditText editTextName, editTextProfessor, editTextRoom;
    private EditText editTextStartTime, editTextEndTime;
    private Spinner spinnerDay, spinnerType;
    private Button buttonDelete;
    private int courseId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit);

        // 1. Initialisation des vues
        editTextName = findViewById(R.id.edit_text_name);
        editTextProfessor = findViewById(R.id.edit_text_professor);
        editTextRoom = findViewById(R.id.edit_text_room);
        editTextStartTime = findViewById(R.id.edit_text_start_time);
        editTextEndTime = findViewById(R.id.edit_text_end_time);
        spinnerDay = findViewById(R.id.spinner_day);
        spinnerType = findViewById(R.id.spinner_type);
        buttonDelete = findViewById(R.id.button_delete);
        Button buttonSave = findViewById(R.id.button_save);

        // 2. Initialisation des Spinners
        setupSpinners();

        // 3. Gestion du Time Picker
        editTextStartTime.setOnClickListener(v -> showTimePicker(editTextStartTime));
        editTextEndTime.setOnClickListener(v -> showTimePicker(editTextEndTime));

        // 4. Vérification du mode (Ajout ou Modification)
        Intent intent = getIntent();
        if (intent.hasExtra(EXTRA_ID)) {
            // Mode MODIFICATION
            setTitle("Modifier Cours");
            courseId = intent.getIntExtra(EXTRA_ID, -1);
            editTextName.setText(intent.getStringExtra(EXTRA_NAME));
            editTextProfessor.setText(intent.getStringExtra(EXTRA_PROFESSOR));
            editTextRoom.setText(intent.getStringExtra(EXTRA_ROOM));
            editTextStartTime.setText(intent.getStringExtra(EXTRA_START_TIME));
            editTextEndTime.setText(intent.getStringExtra(EXTRA_END_TIME));

            // Pré-sélection des valeurs des Spinners
            selectSpinnerItem(spinnerDay, intent.getStringExtra(EXTRA_DAY));
            selectSpinnerItem(spinnerType, intent.getStringExtra(EXTRA_TYPE));

            buttonDelete.setVisibility(View.VISIBLE);
            buttonDelete.setOnClickListener(v -> deleteCourse());

        } else {
            // Mode AJOUT
            setTitle("Ajouter Cours");
            buttonDelete.setVisibility(View.GONE);
        }

        buttonSave.setOnClickListener(v -> saveCourse());
    }

    // --- Méthodes de l'activité ---

    private void setupSpinners() {
        ArrayAdapter<CharSequence> dayAdapter = ArrayAdapter.createFromResource(this,
                R.array.days_array, android.R.layout.simple_spinner_item);
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerDay.setAdapter(dayAdapter);

        ArrayAdapter<CharSequence> typeAdapter = ArrayAdapter.createFromResource(this,
                R.array.types_array, android.R.layout.simple_spinner_item);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerType.setAdapter(typeAdapter);
    }

    private void selectSpinnerItem(Spinner spinner, String value) {
        ArrayAdapter adapter = (ArrayAdapter) spinner.getAdapter();
        if (adapter != null) {
            for (int i = 0; i < adapter.getCount(); i++) {
                if (adapter.getItem(i).toString().equalsIgnoreCase(value)) {
                    spinner.setSelection(i);
                    return;
                }
            }
        }
    }

    private void showTimePicker(final EditText timeField) {
        new TimePickerDialog(this, (view, hourOfDay, minute) -> {
            String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
            timeField.setText(time);
        }, 8, 0, true).show();
    }

    // Dans com.example.agendaetudiant.view.AddEditCourseActivity.java (Méthode saveCourse)

    private void saveCourse() {
        String name = editTextName.getText().toString().trim();
        String professor = editTextProfessor.getText().toString().trim();
        String room = editTextRoom.getText().toString().trim();
        String day = spinnerDay.getSelectedItem().toString();
        String start = editTextStartTime.getText().toString().trim();
        String end = editTextEndTime.getText().toString().trim();
        String type = spinnerType.getSelectedItem().toString();

        // VALIDATION
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(professor) || TextUtils.isEmpty(room) ||
                TextUtils.isEmpty(start) || TextUtils.isEmpty(end)) {
            Toast.makeText(this, "Veuillez remplir tous les champs !", Toast.LENGTH_SHORT).show();
            return;
        }
        if (start.compareTo(end) >= 0) {
            Toast.makeText(this, "L'heure de début doit être antérieure à l'heure de fin.", Toast.LENGTH_LONG).show();
            return;
        }

        // Retourner les données à la MainActivity
        Intent data = new Intent();
        data.putExtra(EXTRA_NAME, name);
        data.putExtra(EXTRA_PROFESSOR, professor);
        data.putExtra(EXTRA_ROOM, room);
        data.putExtra(EXTRA_DAY, day);
        data.putExtra(EXTRA_START_TIME, start);
        data.putExtra(EXTRA_END_TIME, end);
        data.putExtra(EXTRA_TYPE, type);

        // Si nous sommes en mode modification, l'ID est nécessaire pour la modification
        if (courseId != -1) {
            data.putExtra(EXTRA_ID, courseId);
            // Annuler l'ancienne alarme avant de la replanifier
            cancelNotification(courseId);
        }

        setResult(RESULT_OK, data);

        // --- CORRECTION DU PROBLEME D'ID DE NOTIFICATION ---
        int notificationId;
        if (courseId != -1) {
            // Mode modification : utiliser l'ID du cours existant
            notificationId = courseId;
        } else {
            // Mode ajout : générer un ID unique temporaire basé sur le nom
            // Le nom du cours + l'heure est suffisamment unique ici pour une notification
            notificationId = (name + start).hashCode();
        }


        finish();
    }

    // Gestion de la suppression (Déclenchement du signal vers MainActivity)
    private void deleteCourse() {
        if (courseId == -1) {
            return;
        }

        // Annuler l'alarme avant de supprimer
        cancelNotification(courseId);

        Intent data = new Intent();
        data.putExtra(EXTRA_ID, courseId);

        // Utilisation du code de suppression
        setResult(MainActivity.DELETE_COURSE_REQUEST_CODE, data);
        finish();
    }

    // --- LOGIQUE DE NOTIFICATION (BONUS) ---

    private int convertDayToCalendarInt(String day) {
        switch (day) {
            case "Lundi": return Calendar.MONDAY;
            case "Mardi": return Calendar.TUESDAY;
            case "Mercredi": return Calendar.WEDNESDAY;
            case "Jeudi": return Calendar.THURSDAY;
            case "Vendredi": return Calendar.FRIDAY;
            case "Samedi": return Calendar.SATURDAY;
            default: return -1;
        }
    }

    private void scheduleNotification(int notificationId, String name, String startTime, String day) {

        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("COURSE_ID", notificationId);
        intent.putExtra("COURSE_NAME", name);
        intent.putExtra("COURSE_TIME", startTime);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        Calendar calendar = Calendar.getInstance();
        int dayOfWeek = convertDayToCalendarInt(day);

        // Si la conversion échoue, on annule.
        if (dayOfWeek == -1) return;

        calendar.set(Calendar.DAY_OF_WEEK, dayOfWeek);

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
            Date date = sdf.parse(startTime);

            Calendar timeCalendar = Calendar.getInstance();
            timeCalendar.setTime(date);

            calendar.set(Calendar.HOUR_OF_DAY, timeCalendar.get(Calendar.HOUR_OF_DAY));
            calendar.set(Calendar.MINUTE, timeCalendar.get(Calendar.MINUTE));
            calendar.set(Calendar.SECOND, 0);

        } catch (Exception e) {
            e.printStackTrace();
            return;
        }

        // Décalage : -10 minutes pour le rappel
        calendar.add(Calendar.MINUTE, -10);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);

        // Si l'alarme est planifiée dans le passé (semaine actuelle déjà passée), on décale à la semaine prochaine
        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.WEEK_OF_YEAR, 1);
        }

        alarmManager.setRepeating(
                AlarmManager.RTC_WAKEUP,
                calendar.getTimeInMillis(),
                AlarmManager.INTERVAL_DAY * 7, // Répétition hebdomadaire
                pendingIntent
        );
    }

    private void cancelNotification(int notificationId) {
        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                this,
                notificationId,
                intent,
                PendingIntent.FLAG_NO_CREATE | PendingIntent.FLAG_IMMUTABLE
        );

        if (pendingIntent != null) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            alarmManager.cancel(pendingIntent);
        }
    }
}