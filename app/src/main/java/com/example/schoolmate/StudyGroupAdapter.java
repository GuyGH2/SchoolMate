package com.example.schoolmate;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class StudyGroupAdapter extends RecyclerView.Adapter<StudyGroupAdapter.GroupViewHolder> {

    public interface OnGroupClickListener {
        void onGroupClick(Group group, int position);
    }

    private final Context context;
    private final List<Group> groupList;
    private final OnGroupClickListener listener;

    public StudyGroupAdapter(Context context, List<Group> groupList, OnGroupClickListener listener) {
        this.context = context;
        this.groupList = groupList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GroupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_study_group, parent, false);
        return new GroupViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GroupViewHolder holder, int position) {
        final Group group = groupList.get(position);

        holder.textViewGroupName.setText(group.getName());
        holder.textViewGroupDescription.setText(group.getDescription());

        int count = (group.getMemberIds() != null) ? group.getMemberIds().size() : 0;
        holder.textViewMemberCount.setText(count + " Members");

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    int pos = holder.getBindingAdapterPosition();
                    if (pos != RecyclerView.NO_POSITION) {
                        listener.onGroupClick(group, pos);
                    }
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return groupList.size();
    }

    public static class GroupViewHolder extends RecyclerView.ViewHolder {

        TextView textViewGroupName;
        TextView textViewGroupDescription;
        TextView textViewMemberCount;

        public GroupViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewGroupName = itemView.findViewById(R.id.textViewGroupName);
            textViewGroupDescription = itemView.findViewById(R.id.textViewGroupDescription);
            textViewMemberCount = itemView.findViewById(R.id.textViewMemberCount);
        }
    }
}
