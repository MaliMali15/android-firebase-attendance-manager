package com.example.bunkmanager;

import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.app.AlertDialog;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

/** Fragment that shows the subject grid and add-subject dialog. */
public class SubjectsFragment extends Fragment {

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {
        // 1) Inflate fragment layout
        View view = inflater.inflate(R.layout.fragment_subjects, container, false);

        // 2) View refs
        RecyclerView recyclerView = view.findViewById(R.id.recyclerView);
        FloatingActionButton fab   = view.findViewById(R.id.addSubFab);

        // 3) Firebase + adapter setup
        String uid=FirebaseAuth.getInstance().getCurrentUser().getUid();
        DatabaseReference rootRef = FirebaseDatabase.getInstance().getReference("subjects").child(uid);
        List<SubjectInfo> list    = new ArrayList<>();
        SubjectAdapter adapter    = new SubjectAdapter(requireContext(), list);

        recyclerView.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        recyclerView.setAdapter(adapter);

        // listen for realtime updates
        rootRef.addValueEventListener(new ValueEventListener() {
            @Override public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    SubjectInfo sub = child.getValue(SubjectInfo.class);
                    if (sub != null) list.add(sub);
                }
                adapter.notifyDataSetChanged();
            }

            @Override public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(requireContext(), "Database Error", Toast.LENGTH_SHORT).show();
            }
        });

        // 4) FAB – add new subject
        fab.setOnClickListener(v -> showAddDialog(rootRef));

        return view;   // important: return the inflated UI
    }

    /* Shows the "Add Subject" dialog and writes to Firebase. */
    private void showAddDialog(DatabaseReference rootRef) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.custom_dialog, null, false);

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setView(dialogView)
                .create();
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        dialog.show();

        Button   addBtn   = dialogView.findViewById(R.id.DialogAddBtn);
        Button   cancelBtn= dialogView.findViewById(R.id.dialogCancelBtn);
        EditText subName  = dialogView.findViewById(R.id.addSubEditText);
        EditText reqPct   = dialogView.findViewById(R.id.addAttendanceReqEditText);

        addBtn.setOnClickListener(b -> {
            String name  = subName.getText().toString().trim();
            String req   = reqPct.getText().toString().trim();

            if (!name.isEmpty() && !req.isEmpty()) {
                String key = rootRef.push().getKey();
                SubjectInfo subject =new SubjectInfo(key, name, Integer.parseInt(req), 0.0, 0, 0);
                rootRef.child(key).setValue(subject);
                dialog.dismiss();
            } else {
                Toast.makeText(requireContext(), "Fill all fields", Toast.LENGTH_SHORT).show();
            }
        });

        cancelBtn.setOnClickListener(b -> dialog.dismiss());
    }
}
