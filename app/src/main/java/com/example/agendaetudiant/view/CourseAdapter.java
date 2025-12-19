package com.example.agendaetudiant.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.agendaetudiant.R;
import com.example.agendaetudiant.model.Course;
import java.util.ArrayList;
import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.CourseHolder> {
    private List<Course> courses = new ArrayList<>();
    private OnItemClickListener listener;

    @NonNull
    @Override
    public CourseHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.course_item, parent, false);
        return new CourseHolder(itemView);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseHolder holder, int position) {
        Course currentCourse = courses.get(position);

        // 1. Liaison des champs standards
        holder.textViewName.setText(currentCourse.getName());
        holder.textViewTimeDay.setText(
                currentCourse.getDayOfWeek() + ", " + currentCourse.getStartTime() + " - " + currentCourse.getEndTime()
        );

        // 2. Liaison des champs améliorés
        holder.textViewProfessor.setText(currentCourse.getProfessor());
        holder.textViewRoom.setText(currentCourse.getRoom());
        holder.textViewType.setText(currentCourse.getType());

        // NOTE: Vous pouvez ajouter ici la logique pour l'indicateur de couleur si besoin.
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    public void setCourses(List<Course> courses) {
        this.courses = courses;
        notifyDataSetChanged();
    }

    public Course getCourseAt(int position) {
        return courses.get(position);
    }

    class CourseHolder extends RecyclerView.ViewHolder {
        // Anciens champs conservés
        private TextView textViewName;
        private TextView textViewTimeDay;

        // Nouveaux champs pour les layouts améliorés
        private TextView textViewProfessor;
        private TextView textViewRoom;
        private TextView textViewType;

        public CourseHolder(View itemView) {
            super(itemView);
            textViewName = itemView.findViewById(R.id.text_view_name);
            textViewTimeDay = itemView.findViewById(R.id.text_view_time_day);

            // CORRECTION : Initialisation des nouveaux IDs
            textViewProfessor = itemView.findViewById(R.id.text_view_professor);
            textViewRoom = itemView.findViewById(R.id.text_view_room);
            textViewType = itemView.findViewById(R.id.text_view_type);

            // Gestion du clic pour la modification/suppression
            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (listener != null && position != RecyclerView.NO_POSITION) {
                    listener.onItemClick(courses.get(position));
                }
            });
        }
    }

    public interface OnItemClickListener {
        void onItemClick(Course course);
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }
}