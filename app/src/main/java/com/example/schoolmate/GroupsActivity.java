package com.example.schoolmate;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.List;

public class GroupsActivity extends AppCompatActivity {

    private MaterialToolbar topAppBar;
    private RecyclerView recyclerView;
    private LinearLayout layoutEmptyState;
    private ProgressBar progressBar;
    private FloatingActionButton fabAddGroup;

    private List<Group> groupList;
    private StudyGroupAdapter adapter;

    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private FirebaseUser currentUser;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_groups);

        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        currentUser = mAuth.getCurrentUser();

        topAppBar = findViewById(R.id.topAppBar);
        recyclerView = findViewById(R.id.recyclerViewGroups);
        layoutEmptyState = findViewById(R.id.layoutEmptyState);
        progressBar = findViewById(R.id.progressBar);
        fabAddGroup = findViewById(R.id.fabAddGroup);

        // Back navigation listener
        topAppBar.setNavigationIcon(android.R.drawable.ic_menu_revert);
        topAppBar.setNavigationContentDescription("Back");
        topAppBar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        setSupportActionBar(topAppBar);

        groupList = new ArrayList<>();
        adapter = new StudyGroupAdapter(this, groupList, new StudyGroupAdapter.OnGroupClickListener() {
            @Override
            public void onGroupClick(Group group, int position) {
                // Open Group Chat Activity
                Intent intent = new Intent(GroupsActivity.this, GroupChatActivity.class);
                intent.putExtra("groupId", group.getId());
                intent.putExtra("groupName", group.getName());
                startActivity(intent);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        fabAddGroup.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showCreateGroupDialog();
            }
        });

        loadUserGroupsFromFirebase();
    }

    private void showCreateGroupDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_create_group, null);
        builder.setView(dialogView);

        final EditText editTextGroupName = dialogView.findViewById(R.id.editTextGroupName);
        final EditText editTextGroupDescription = dialogView.findViewById(R.id.editTextGroupDescription);

        builder.setPositiveButton("Create", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String name = editTextGroupName.getText().toString().trim();
                String description = editTextGroupDescription.getText().toString().trim();

                if (TextUtils.isEmpty(name)) {
                    Toast.makeText(GroupsActivity.this, "Group name cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }

                createGroupInFirebase(name, description);
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.create().show();
    }

    private void createGroupInFirebase(String name, String description) {
        if (currentUser == null) return;

        String groupId = String.valueOf(System.currentTimeMillis());
        List<String> memberIds = new ArrayList<>();
        memberIds.add(currentUser.getUid());

        Group newGroup = new Group(groupId, name, description, currentUser.getUid(), memberIds);

        progressBar.setVisibility(View.VISIBLE);

        db.collection("groups")
                .document(groupId)
                .set(newGroup)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void aVoid) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(GroupsActivity.this, "Group created successfully!", Toast.LENGTH_SHORT).show();
                        loadUserGroupsFromFirebase();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(GroupsActivity.this, "Failed to create group: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // Loads all groups where current user's UID is in memberIds list
    public void loadUserGroupsFromFirebase() {
        if (currentUser == null) return;

        progressBar.setVisibility(View.VISIBLE);

        db.collection("groups")
                .whereArrayContains("memberIds", currentUser.getUid())
                .get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot queryDocumentSnapshots) {
                        progressBar.setVisibility(View.GONE);
                        groupList.clear();

                        for (DocumentSnapshot doc : queryDocumentSnapshots.getDocuments()) {
                            Group group = doc.toObject(Group.class);
                            if (group != null) {
                                groupList.add(group);
                            }
                        }

                        adapter.notifyDataSetChanged();
                        updateEmptyState();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        progressBar.setVisibility(View.GONE);
                        Toast.makeText(GroupsActivity.this, "Failed to load groups: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        updateEmptyState();
                    }
                });
    }

    private void updateEmptyState() {
        if (groupList.isEmpty()) {
            layoutEmptyState.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
        } else {
            layoutEmptyState.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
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
            startActivity(new Intent(this, StudentWorkActivity.class));
            return true;
        } else if (id == R.id.nav_groups) {
            // Already on Study Groups
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
