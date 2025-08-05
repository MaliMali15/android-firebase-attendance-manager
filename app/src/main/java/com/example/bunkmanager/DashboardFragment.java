package com.example.bunkmanager;

import android.animation.ObjectAnimator;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.bunkmanager.databinding.FragmentDashboardBinding;
import com.github.mikephil.charting.charts.PieChart;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;


public class DashboardFragment extends Fragment {
    DatabaseReference ref;
    List<SubjectInfo> list;
    PieChart pieChart;
    private FragmentDashboardBinding binding;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        String uid= FirebaseAuth.getInstance().getCurrentUser().getUid();
        ref=FirebaseDatabase.getInstance().getReference("subjects").child(uid);

        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        setRecyclerLayout();
        topNbottom();
        makeList();
        return binding.getRoot();
    }

    private void topNbottom(){
        Query qTop=ref.orderByChild("attendancePercentage").limitToLast(3);
        qTop.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return;
                List<SubjectInfo> good=new ArrayList<>();
                for(DataSnapshot child: snapshot.getChildren()){
                    Double perc=child.child("attendancePercentage").getValue(Double.class);
                    Double req=child.child("requiredPercentage").getValue(Double.class);
                    if(perc>=req){
                    good.add(0,child.getValue(SubjectInfo.class));
                    }
                }
                binding.topSubRecycler.setAdapter(new SubjectAdapter(requireContext(),good));
                binding.topSubRecycler.setVisibility(good.isEmpty()?View.GONE:View.VISIBLE);
                binding.topRecyclerText.setVisibility(good.isEmpty()?View.VISIBLE:View.GONE);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if(!isAdded()){
                    return;
                }
                Toast.makeText(requireContext(), "Database error", Toast.LENGTH_SHORT).show();
            }
        });


        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return;
                List<SubjectInfo> bad=new ArrayList<>();
                if(snapshot.exists()) {
                    for (DataSnapshot child : snapshot.getChildren()) {
                        Double perc = child.child("attendancePercentage").getValue(Double.class);
                        Integer req = child.child("requiredPercentage").getValue(Integer.class);
                        if (perc != null && req != null) {
                            if (perc < req) {
                                bad.add(child.getValue(SubjectInfo.class));
                            }
                        }
                    }
                }
                binding.bottomSubRecycler.setAdapter(new SubjectAdapter(requireContext(),bad));
                binding.bottomSubRecycler.setVisibility(bad.isEmpty()?View.GONE:View.VISIBLE);
                binding.bottomRecyclerText.setVisibility(bad.isEmpty()?View.VISIBLE:View.GONE);

            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if(!isAdded()){
                    return;
                }
                Toast.makeText(requireContext(), "Database Error", Toast.LENGTH_SHORT).show();
            }
        });


    }
    private void setRecyclerLayout(){
        binding.topSubRecycler.setLayoutManager(new LinearLayoutManager(requireContext(),LinearLayoutManager.HORIZONTAL,false));
        binding.bottomSubRecycler.setLayoutManager(new LinearLayoutManager(requireContext(),LinearLayoutManager.HORIZONTAL,false));
    }

    private void makeList(){

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (!isAdded()) return;
                list=new ArrayList<>();
                for(DataSnapshot child:snapshot.getChildren()){
                    list.add(child.getValue(SubjectInfo.class));
                }
                if(list!=null) {
                    updateSummary();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                if(!isAdded()){
                    return;
                }
                Toast.makeText(requireContext(), "Database error", Toast.LENGTH_SHORT).show();
            }
        });


    }

    private void updateSummary(){
        int total = 0;
        int attended=0;
        double overallAtt=0;
        String formatted="0.0";
        for(SubjectInfo sub:list){
            attended+=sub.getAttended();
            total+= sub.getTotal();
        }
        int missed=total-attended;
        if(total!=0) {
            overallAtt = ((double) attended / total) * 100;
            formatted=String.format("%.2f",overallAtt);
        }

        binding.OverallAtt.setText("Overall Attendance: " + formatted + "%" );
        binding.dashChart.setProgress((int)overallAtt,true);
        binding.totalClassesSummary.setText("Total Classes: " + total);
        binding.classesAttendedSummary.setText("Classes Attended: " + attended );
        binding.missedClassesSummary.setText("Classes Missed: " + missed );

        if(overallAtt>75.00){
            binding.overallStatus.setText("Status: Safe");
        }else{
            binding.overallStatus.setText("Status: Cooked");

        }
        animate((int)overallAtt);
    }

    private void animate(int progress){
        ObjectAnimator progressAnimator=ObjectAnimator.ofInt(binding.dashChart,"progress",0,progress);
        progressAnimator.setDuration(1000);
        progressAnimator.start();
    }
}

