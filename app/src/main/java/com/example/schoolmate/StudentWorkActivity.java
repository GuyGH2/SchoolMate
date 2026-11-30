package com.example.schoolmate;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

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

        topAppBar = findViewById(R.id.topAppBar);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        fabAddAssignment = findViewById(R.id.fabAddAssignment);

        setSupportActionBar(topAppBar);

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

        loadAssignmentsFromSharedPreferences();
        ensureUserAndLoadAssignments();
    }

    public List<Assignment> getAssignmentList() {
        return assignmentList;
    }

    private void saveAssignmentsToSharedPreferences() {
        SharedPreferences prefs = getSharedPreferences("StudentWorkPrefs", MODE_PRIVATE);
        JSONArray jsonArray = new JSONArray();
        for (Assignment a : assignmentList) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("id", a.getId());
                obj.put("title", a.getTitle());
                obj.put("submissionDate", a.getSubmissionDate());
                obj.put("type", a.getType());
                obj.put("subject", a.getSubject());
                obj.put("details", a.getDetails());
                obj.put("time", a.getTime());
                obj.put("room", a.getRoom());
                obj.put("groupMembers", a.getGroupMembers());
                obj.put("isCompleted", a.isCompleted());
                jsonArray.put(obj);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
        prefs.edit().putString("saved_assignments", jsonArray.toString()).apply();
    }

    private void loadAssignmentsFromSharedPreferences() {
        SharedPreferences prefs = getSharedPreferences("StudentWorkPrefs", MODE_PRIVATE);
        String jsonString = prefs.getString("saved_assignments", null);
        if (jsonString != null) {
            try {
                JSONArray jsonArray = new JSONArray(jsonString);
                assignmentList.clear();
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject obj = jsonArray.getJSONObject(i);
                    Assignment a = new Assignment();
                    a.setId(obj.optString("id"));
                    a.setTitle(obj.optString("title"));
                    a.setSubmissionDate(obj.optString("submissionDate"));
                    a.setType(obj.optString("type"));
                    a.setSubject(obj.optString("subject"));
                    a.setDetails(obj.optString("details"));
                    a.setTime(obj.optString("time"));
                    a.setRoom(obj.optString("room"));
                    a.setGroupMembers(obj.optString("groupMembers"));
                    a.setCompleted(obj.optBoolean("isCompleted"));
                    assignmentList.add(a);
                }
                notifyFragments();
            } catch (JSONException e) {
                e.printStackTrace();
            }
        }
    }

    private void ensureUserAndLoadAssignments() {
        currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            mAuth.signInAnonymously().addOnCompleteListener(this, task -> {
                if (task.isSuccessful()) {
                    currentUser = mAuth.getCurrentUser();
                    loadAssignmentsFromFirebase();
                }
            });
        } else {
            loadAssignmentsFromFirebase();
        }
    }

    private void loadAssignmentsFromFirebase() {
        if (currentUser == null) {
            currentUser = mAuth.getCurrentUser();
        }
        if (currentUser == null) return;

        db.collection("users")
                .document(currentUser.getUid())
                .collection("assignments")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        assignmentList.clear();
                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            Assignment assignment = doc.toObject(Assignment.class);
                            if (assignment != null) {
                                assignmentList.add(assignment);
                            }
                        }
                        saveAssignmentsToSharedPreferences();
                        notifyFragments();
                    }
                })
                .addOnFailureListener(e -> {
                    // Fail gracefully, SharedPreferences maintains tasks
                });
    }

    private void saveAssignmentToFirebase(final Assignment assignment, final boolean isEditing) {
        saveAssignmentsToSharedPreferences();
        notifyFragments();

        if (currentUser == null) {
            currentUser = mAuth.getCurrentUser();
        }

        if (currentUser != null) {
            db.collection("users")
                    .document(currentUser.getUid())
                    .collection("assignments")
                    .document(assignment.getId())
                    .set(assignment)
                    .addOnSuccessListener(aVoid -> Toast.makeText(StudentWorkActivity.this, isEditing ? "Task updated!" : "Task added!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(StudentWorkActivity.this, "Saved locally (Cloud sync failed: " + e.getMessage() + ")", Toast.LENGTH_SHORT).show());
        } else {
            mAuth.signInAnonymously().addOnCompleteListener(this, task -> {
                if (task.isSuccessful()) {
                    currentUser = mAuth.getCurrentUser();
                    saveAssignmentToFirebase(assignment, isEditing);
                }
            });
        }
    }

    private void deleteAssignmentFromFirebase(final Assignment assignment) {
        saveAssignmentsToSharedPreferences();
        notifyFragments();

        if (currentUser == null) {
            currentUser = mAuth.getCurrentUser();
        }

        if (currentUser != null) {
            db.collection("users")
                    .document(currentUser.getUid())
                    .collection("assignments")
                    .document(assignment.getId())
                    .delete()
                    .addOnSuccessListener(aVoid -> Toast.makeText(StudentWorkActivity.this, "Task deleted", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(StudentWorkActivity.this, "Deleted locally (Cloud sync failed: " + e.getMessage() + ")", Toast.LENGTH_SHORT).show());
        }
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

        final boolean isEditing = (existingAssignment != null);

        final String selectedType;
        if (isEditing) {
            textViewDialogTitle.setText("Edit Task");
            selectedType = existingAssignment.getType() != null ? existingAssignment.getType() : "Homework";
            editTextTitle.setText(existingAssignment.getTitle());
            editTextSubject.setText(existingAssignment.getSubject());
            editTextDate.setText(existingAssignment.getSubmissionDate());
            editTextDetails.setText(existingAssignment.getDetails());
            editTextTime.setText(existingAssignment.getTime());
            editTextRoom.setText(existingAssignment.getRoom());
            editTextGroupMembers.setText(existingAssignment.getGroupMembers());
        } else {
            textViewDialogTitle.setText("Add New Task");
            int currentTab = viewPager.getCurrentItem();
            if (currentTab == 1) {
                selectedType = "Exam";
            } else if (currentTab == 2) {
                selectedType = "Project";
            } else {
                selectedType = "Homework";
            }
        }

        if ("Exam".equalsIgnoreCase(selectedType)) {
            inputLayoutDetails.setVisibility(View.GONE);
            inputLayoutGroupMembers.setVisibility(View.GONE);
            inputLayoutTime.setVisibility(View.VISIBLE);
            inputLayoutRoom.setVisibility(View.VISIBLE);
        } else if ("Project".equalsIgnoreCase(selectedType)) {
            inputLayoutDetails.setVisibility(View.VISIBLE);
            inputLayoutDetails.setHint("Project Notes");
            editTextDetails.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
            inputLayoutGroupMembers.setVisibility(View.VISIBLE);
            inputLayoutTime.setVisibility(View.GONE);
            inputLayoutRoom.setVisibility(View.GONE);
        } else {
            inputLayoutDetails.setVisibility(View.VISIBLE);
            inputLayoutDetails.setHint("Page Number (e.g. 42)");
            editTextDetails.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
            inputLayoutGroupMembers.setVisibility(View.GONE);
            inputLayoutTime.setVisibility(View.GONE);
            inputLayoutRoom.setVisibility(View.GONE);
        }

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

        editTextDate.addTextChangedListener(new android.text.TextWatcher() {
            private boolean isUpdating = false;

            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(android.text.Editable s) {
                if (isUpdating) return;
                isUpdating = true;

                String str = s.toString().replaceAll("[^\\d]", "");
                StringBuilder formatted = new StringBuilder();

                if (!str.isEmpty()) {
                    if (str.length() >= 2) {
                        formatted.append(str.substring(0, 2)).append("/");
                        if (str.length() >= 4) {
                            formatted.append(str.substring(2, 4)).append("/");
                            if (str.length() >= 8) {
                                formatted.append(str.substring(4, 8));
                            } else {
                                formatted.append(str.substring(4));
                            }
                        } else {
                            formatted.append(str.substring(2));
                        }
                    } else {
                        formatted.append(str);
                    }
                }

                String res = formatted.toString();
                if (!res.equals(s.toString())) {
                    editTextDate.setText(res);
                    editTextDate.setSelection(res.length());
                }

                isUpdating = false;
            }
        });

        builder.setPositiveButton(isEditing ? "Save" : "Add", (dialog, which) -> {
            String title = editTextTitle.getText().toString().trim();
            String subject = editTextSubject.getText().toString().trim();
            String date = editTextDate.getText().toString().trim();
            String details = editTextDetails.getText().toString().trim();
            String time = editTextTime.getText().toString().trim();
            String room = editTextRoom.getText().toString().trim();
            String groupMembers = editTextGroupMembers.getText().toString().trim();

            if (TextUtils.isEmpty(title)) {
                Toast.makeText(StudentWorkActivity.this, "Title cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            if (TextUtils.isEmpty(date) || !date.matches("\\d{2}/\\d{2}/\\d{4}")) {
                Toast.makeText(StudentWorkActivity.this, "Please enter a valid date in DD/MM/YYYY format", Toast.LENGTH_SHORT).show();
                return;
            }

            if ("Homework".equalsIgnoreCase(selectedType) && !TextUtils.isEmpty(details)) {
                if (!details.matches("\\d+")) {
                    Toast.makeText(StudentWorkActivity.this, "Page number must contain only numbers", Toast.LENGTH_SHORT).show();
                    return;
                }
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
        notifyFragmentRecursive(getSupportFragmentManager());
    }

    private void notifyFragmentRecursive(androidx.fragment.app.FragmentManager fm) {
        for (Fragment fragment : fm.getFragments()) {
            if (fragment instanceof AssignmentListFragment) {
                ((AssignmentListFragment) fragment).filterList();
            }
            if (fragment.isAdded()) {
                notifyFragmentRecursive(fragment.getChildFragmentManager());
            }
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_navigation, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_dashboard) {
            // Already on Dashboard
            return true;
        } else if (id == R.id.nav_groups) {
            startActivity(new Intent(this, GroupsActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
