package com.example.schoolmate;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class StudentWorkPagerAdapter extends FragmentStateAdapter {

    private String[] tabTitles = new String[]{"Homework", "Exams", "Projects"};

    public StudentWorkPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return AssignmentListFragment.newInstance("Homework");
            case 1:
                return AssignmentListFragment.newInstance("Exam");
            case 2:
                return AssignmentListFragment.newInstance("Project");
            default:
                return AssignmentListFragment.newInstance("Homework");
        }
    }

    @Override
    public int getItemCount() {
        return tabTitles.length;
    }

    public String getTabTitle(int position) {
        return tabTitles[position];
    }
}
