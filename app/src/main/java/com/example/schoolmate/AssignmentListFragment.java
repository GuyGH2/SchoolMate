package com.example.schoolmate;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class AssignmentListFragment extends Fragment {

    private static final String ARG_TYPE = "type";

    private String assignmentType;
    private RecyclerView recyclerView;
    private LinearLayout layoutEmptyState;
    private TextView textViewEmptyTitle;

    private List<Assignment> fullAssignmentList;
    private List<Assignment> filteredAssignmentList;
    private AssignmentAdapter adapter;

    public AssignmentListFragment() {
        // Required empty public constructor
    }

    public static AssignmentListFragment newInstance(String type) {
        AssignmentListFragment fragment = new AssignmentListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_TYPE, type);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            assignmentType = getArguments().getString(ARG_TYPE);
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_task_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        recyclerView = view.findViewById(R.id.recyclerViewAssignments);
        layoutEmptyState = view.findViewById(R.id.layoutEmptyState);
        textViewEmptyTitle = view.findViewById(R.id.textViewEmptyTitle);

        fullAssignmentList = new ArrayList<>();
        filteredAssignmentList = new ArrayList<>();

        if (getActivity() instanceof StudentWorkActivity) {
            StudentWorkActivity activity = (StudentWorkActivity) getActivity();
            fullAssignmentList = activity.getAssignmentList();
        }

        adapter = new AssignmentAdapter(getContext(), filteredAssignmentList, new AssignmentAdapter.OnAssignmentClickListener() {
            @Override
            public void onEditClick(Assignment assignment, int position) {
                if (getActivity() instanceof StudentWorkActivity) {
                    ((StudentWorkActivity) getActivity()).showAddEditAssignmentDialog(assignment);
                }
            }

            @Override
            public void onDeleteClick(Assignment assignment, int position) {
                if (getActivity() instanceof StudentWorkActivity) {
                    ((StudentWorkActivity) getActivity()).showDeleteConfirmationDialog(assignment);
                }
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        filterList();
    }

    // Filters the main list based on this fragment's assignmentType ("Homework", "Exam", or "Project")
    public void filterList() {
        if (getActivity() instanceof StudentWorkActivity) {
            fullAssignmentList = ((StudentWorkActivity) getActivity()).getAssignmentList();
        }

        filteredAssignmentList.clear();
        for (Assignment assignment : fullAssignmentList) {
            if (assignmentType != null && assignmentType.equalsIgnoreCase(assignment.getType())) {
                filteredAssignmentList.add(assignment);
            }
        }

        if (adapter != null) {
            adapter.notifyDataSetChanged();
        }

        updateEmptyState();
    }

    private void updateEmptyState() {
        if (filteredAssignmentList.isEmpty()) {
            if (textViewEmptyTitle != null) {
                textViewEmptyTitle.setText("No " + assignmentType + " added yet");
            }
            layoutEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
        }
    }
}
