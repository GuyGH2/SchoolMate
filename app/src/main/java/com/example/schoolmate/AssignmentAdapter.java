package com.example.schoolmate;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AssignmentAdapter extends RecyclerView.Adapter<AssignmentAdapter.AssignmentViewHolder> {

    // Interface for handling edit and delete button clicks
    public interface OnAssignmentClickListener {
        void onEditClick(Assignment assignment, int position);
        void onDeleteClick(Assignment assignment, int position);
    }

    private Context context;
    private List<Assignment> assignmentList;
    private OnAssignmentClickListener listener;

    public AssignmentAdapter(Context context, List<Assignment> assignmentList, OnAssignmentClickListener listener) {
        this.context = context;
        this.assignmentList = assignmentList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public AssignmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_task_card, parent, false);
        return new AssignmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AssignmentViewHolder holder, int position) {
        Assignment assignment = assignmentList.get(position);

        holder.textViewTitle.setText(assignment.getTitle());

        // Subject
        if (!TextUtils.isEmpty(assignment.getSubject())) {
            holder.textViewSubject.setText(assignment.getSubject().toUpperCase());
            holder.textViewSubject.setVisibility(View.VISIBLE);
        } else {
            holder.textViewSubject.setVisibility(View.GONE);
        }

        // Extra Info depending on type (Homework, Exam, Project)
        String type = assignment.getType();
        StringBuilder extraInfo = new StringBuilder();

        if ("Exam".equalsIgnoreCase(type)) {
            if (!TextUtils.isEmpty(assignment.getTime())) {
                extraInfo.append("Time: ").append(assignment.getTime());
            }
            if (!TextUtils.isEmpty(assignment.getRoom())) {
                if (extraInfo.length() > 0) extraInfo.append(" | ");
                extraInfo.append("Room: ").append(assignment.getRoom());
            }
        } else if ("Project".equalsIgnoreCase(type)) {
            if (!TextUtils.isEmpty(assignment.getGroupMembers())) {
                extraInfo.append("Members: ").append(assignment.getGroupMembers());
            }
            if (!TextUtils.isEmpty(assignment.getDetails())) {
                if (extraInfo.length() > 0) extraInfo.append(" - ");
                extraInfo.append(assignment.getDetails());
            }
        } else {
            // Homework or General
            if (!TextUtils.isEmpty(assignment.getDetails())) {
                extraInfo.append("Page: ").append(assignment.getDetails());
            }
        }

        if (extraInfo.length() > 0) {
            holder.textViewExtraInfo.setText(extraInfo.toString());
            holder.textViewExtraInfo.setVisibility(View.VISIBLE);
        } else {
            holder.textViewExtraInfo.setVisibility(View.GONE);
        }

        // Submission Date
        holder.textViewDate.setText("Due: " + assignment.getSubmissionDate());

        // Edit button click listener
        holder.buttonEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    int pos = holder.getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        listener.onEditClick(assignment, pos);
                    }
                }
            }
        });

        // Delete button click listener
        holder.buttonDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    int pos = holder.getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        listener.onDeleteClick(assignment, pos);
                    }
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return assignmentList.size();
    }

    // ViewHolder class to hold references to layout views
    public static class AssignmentViewHolder extends RecyclerView.ViewHolder {

        TextView textViewSubject;
        TextView textViewTitle;
        TextView textViewExtraInfo;
        TextView textViewDate;
        ImageButton buttonEdit;
        ImageButton buttonDelete;

        public AssignmentViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewSubject = itemView.findViewById(R.id.textViewSubject);
            textViewTitle = itemView.findViewById(R.id.textViewTitle);
            textViewExtraInfo = itemView.findViewById(R.id.textViewExtraInfo);
            textViewDate = itemView.findViewById(R.id.textViewDate);
            buttonEdit = itemView.findViewById(R.id.buttonEdit);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
