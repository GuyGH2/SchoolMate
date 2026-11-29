package com.example.schoolmate;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class StudentWorkActivity extends AppCompatActivity {

    private MaterialToolbar topAppBar;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private FloatingActionButton fabAddAssignment;

    private List<Assignment> assignmentList;
    private StudentWorkPagerAdapter pagerAdapter;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_dashboard);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        topAppBar = findViewById(R.id.topAppBar);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        fabAddAssignment = findViewById(R.id.fabAddAssignment);

        // Logout navigation icon
        topAppBar.setNavigationIcon(android.R.drawable.ic_lock_power_off);
        topAppBar.setNavigationContentDescription("Logout");
        topAppBar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mAuth.signOut();
                Toast.makeText(StudentWorkActivity.this, "Logged out", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(StudentWorkActivity.this, MainActivity.class));
                finish();
            }
        });

        // Menu click to open GroupsActivity
        topAppBar.inflateMenu(R.menu.menu_student_work);
        topAppBar.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == R.id.action_groups) {
                startActivity(new Intent(StudentWorkActivity.this, GroupsActivity.class));
                return true;
            }
            return false;
        });

        assignmentList = new ArrayList<>();
        pagerAdapter = new StudentWorkPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);

        new TabLayoutMediator(tabLayout, viewPager, new TabLayoutMediator.TabConfigurationStrategy() {
            @Override
            public void onConfigureTab(@NonNull TabLayout.Tab tab, int position) {
                tab.setText(pagerAdapter.getTabTitle(position));
            }
        }).attach();

        fabAddAssignment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAddEditAssignmentDialog(null);
            }
        });

        loadAssignmentsFromFirebase();
    }

    public List<Assignment> getAssignmentList() {
        return assignmentList;
    }

    private void loadAssignmentsFromFirebase() {
        if (currentUser == null) return;

        db.collection("users")
                .document(currentUser.getUid())
                .collection("assignments")
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        assignmentList.clear();
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            Assignment assignment = doc.toObject(Assignment.class);
                            if (assignment != null) {
                                assignmentList.add(assignment);
                            }
                        }
                        notifyFragments();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(StudentWorkActivity.this, "Error loading: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveAssignmentToFirebase(final Assignment assignment, final boolean isEditing) {
        if (currentUser == null) return;

        db.collection("users")
                .document(currentUser.getUid())
                .collection("assignments")
                .document(assignment.getId())
                .set(assignment)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(StudentWorkActivity.this, isEditing ? "Task updated!" : "Task added!", Toast.LENGTH_SHORT).show();
                        notifyFragments();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(StudentWorkActivity.this, "Failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void deleteAssignmentFromFirebase(final Assignment assignment) {
        if (currentUser == null) return;

        db.collection("users")
                .document(currentUser.getUid())
                .collection("assignments")
                .document(assignment.getId())
                .delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        Toast.makeText(StudentWorkActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
                        notifyFragments();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Toast.makeText(StudentWorkActivity.this, "Delete failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    public void showAddEditAssignmentDialog(final Assignment existingAssignment) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_task, null);
        builder.setView(dialogView);

        final TextView textViewDialogTitle = dialogView.findViewById(R.id.textViewDialogTitle);
        final EditText editTextTitle = dialogView.findViewById(R.id.editTextTitle);
        final EditText editTextSubject = dialogView.findViewById(R.id.editTextSubject);
        final EditText editTextDate = dialogView.findViewById(R.id.editTextDate);
        final EditText editTextDetails = dialogView.findViewById(R.id.editTextDetails);
        final EditText editTextTime = dialogView.findViewById(R.id.editTextTime);
        final EditText editTextRoom = dialogView.findViewById(R.id.editTextRoom);
        final EditText editTextGroupMembers = dialogView.findViewById(R.id.editTextGroupMembers);

        final TextInputLayout inputLayoutDetails = dialogView.findViewById(R.id.inputLayoutDetails);
        final TextInputLayout inputLayoutTime = dialogView.findViewById(R.id.inputLayoutTime);
        final TextInputLayout inputLayoutRoom = dialogView.findViewById(R.id.inputLayoutRoom);
        final TextInputLayout inputLayoutGroupMembers = dialogView.findViewById(R.id.inputLayoutGroupMembers);

        final RadioGroup radioGroupType = dialogView.findViewById(R.id.radioGroupType);
        final RadioButton radioHomework = dialogView.findViewById(R.id.radioHomework);
        final RadioButton radioExam = dialogView.findViewById(R.id.radioExam);
        final RadioButton radioProject = dialogView.findViewById(R.id.radioProject);

        final boolean isEditing = (existingAssignment != null);

        Runnable updateFieldsVisibility = new Runnable() {
            @Override
            public void run() {
                int checkedId = radioGroupType.getCheckedRadioButtonId();
                if (checkedId == R.id.radioExam) {
                    inputLayoutDetails.setVisibility(View.GONE);
                    inputLayoutGroupMembers.setVisibility(View.GONE);
                    inputLayoutTime.setVisibility(View.VISIBLE);
                    inputLayoutRoom.setVisibility(View.VISIBLE);
                } else if (checkedId == R.id.radioProject) {
                    inputLayoutDetails.setVisibility(View.VISIBLE);
                    inputLayoutDetails.setHint("Project Notes");
                    inputLayoutGroupMembers.setVisibility(View.VISIBLE);
                    inputLayoutTime.setVisibility(View.GONE);
                    inputLayoutRoom.setVisibility(View.GONE);
                } else {
                    inputLayoutDetails.setVisibility(View.VISIBLE);
                    inputLayoutDetails.setHint("Details (e.g. Page 42)");
                    inputLayoutGroupMembers.setVisibility(View.GONE);
                    inputLayoutTime.setVisibility(View.GONE);
                    inputLayoutRoom.setVisibility(View.GONE);
                }
            }
        };

        radioGroupType.setOnCheckedChangeListener((group, checkedId) -> updateFieldsVisibility.run());

        if (isEditing) {
            textViewDialogTitle.setText("Edit Task");
            editTextTitle.setText(existingAssignment.getTitle());
            editTextSubject.setText(existingAssignment.getSubject());
            editTextDate.setText(existingAssignment.getSubmissionDate());
            editTextDetails.setText(existingAssignment.getDetails());
            editTextTime.setText(existingAssignment.getTime());
            editTextRoom.setText(existingAssignment.getRoom());
            editTextGroupMembers.setText(existingAssignment.getGroupMembers());

            if ("Exam".equalsIgnoreCase(existingAssignment.getType())) {
                radioExam.setChecked(true);
            } else if ("Project".equalsIgnoreCase(existingAssignment.getType())) {
                radioProject.setChecked(true);
            } else {
                radioHomework.setChecked(true);
            }
        } else {
            textViewDialogTitle.setText("Add New Task");
            int currentTab = viewPager.getCurrentItem();
            if (currentTab == 1) {
                radioExam.setChecked(true);
            } else if (currentTab == 2) {
                radioProject.setChecked(true);
            } else {
                radioHomework.setChecked(true);
            }
        }

        updateFieldsVisibility.run();

        editTextDate.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();
            DatePickerDialog datePickerDialog = new DatePickerDialog(
                    StudentWorkActivity.this,
                    (view, selectedYear, selectedMonth, selectedDay) -> {
                        String formattedDate = String.format(Locale.US, "%02d/%02d/%04d", selectedDay, selectedMonth + 1, selectedYear);
                        editTextDate.setText(formattedDate);
                    },
                    calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)
            );
            datePickerDialog.show();
        });

        builder.setPositiveButton(isEditing ? "Save" : "Add", (dialog, which) -> {
            String title = editTextTitle.getText().toString().trim();
            String subject = editTextSubject.getText().toString().trim();
            String date = editTextDate.getText().toString().trim();
            String details = editTextDetails.getText().toString().trim();
            String time = editTextTime.getText().toString().trim();
            String room = editTextRoom.getText().toString().trim();
            String groupMembers = editTextGroupMembers.getText().toString().trim();

            String selectedType = "Homework";
            int checkedId = radioGroupType.getCheckedRadioButtonId();
            if (checkedId == R.id.radioExam) {
                selectedType = "Exam";
            } else if (checkedId == R.id.radioProject) {
                selectedType = "Project";
            }

            if (TextUtils.isEmpty(title)) {
                Toast.makeText(StudentWorkActivity.this, "Title cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            if (TextUtils.isEmpty(date)) {
                Toast.makeText(StudentWorkActivity.this, "Please select a date", Toast.LENGTH_SHORT).show();
                return;
            }

            if (isEditing) {
                existingAssignment.setTitle(title);
                existingAssignment.setSubject(subject);
                existingAssignment.setSubmissionDate(date);
                existingAssignment.setType(selectedType);
                existingAssignment.setDetails(details);
                existingAssignment.setTime(time);
                existingAssignment.setRoom(room);
                existingAssignment.setGroupMembers(groupMembers);
                saveAssignmentToFirebase(existingAssignment, true);
            } else {
                String newId = String.valueOf(System.currentTimeMillis());
                Assignment newAssignment = new Assignment(newId, title, date, selectedType, subject, details, time, room, groupMembers);
                assignmentList.add(newAssignment);
                saveAssignmentToFirebase(newAssignment, false);
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss());
        builder.create().show();
    }

    public void showDeleteConfirmationDialog(final Assignment assignment) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Task")
                .setMessage("Are you sure you want to delete '" + assignment.getTitle() + "'?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    assignmentList.remove(assignment);
                    deleteAssignmentFromFirebase(assignment);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    public void notifyFragments() {
        for (Fragment fragment : getSupportFragmentManager().getFragments()) {
            if (fragment instanceof AssignmentListFragment) {
                ((AssignmentListFragment) fragment).filterList();
            }
        }
    }
}
