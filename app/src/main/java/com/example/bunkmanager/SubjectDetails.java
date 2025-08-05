package com.example.bunkmanager;


import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.Firebase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;


public class SubjectDetails extends AppCompatActivity {
    TextView subjectName;
    TextView Attendance;
    TextView reqAttendance;
    TextView totalClasses;
    TextView classesAttended;
    TextView status;
    Button presentBtn;
    Button absentBtn;
    String stat="";
    int total;
    int attended;


    Double perc;
    String id;
    ImageButton dltBtn;
    private DatabaseReference ref;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_subject_details);

        subjectName=findViewById(R.id.subjectDetailsName);
        Attendance=findViewById(R.id.attendanceDetails);
        reqAttendance=findViewById(R.id.requiredAttendanceDetails);
        totalClasses=findViewById(R.id.totalClassesDetails);
        classesAttended=findViewById(R.id.classesAttendedDetails);
        status=findViewById(R.id.statusDetails);
        presentBtn=findViewById(R.id.markPresentBtn);
        absentBtn=findViewById(R.id.markAbsentBtn);
        dltBtn=findViewById(R.id.deleteBtn);

        Intent intent=getIntent();
        subjectName.setText(intent.getStringExtra("subjectName"));
        int currAttendance=intent.getIntExtra("currentAtt",0);
        int requiredAttendance=intent.getIntExtra("requiredAtt",0);
        total=intent.getIntExtra("total",0);
        attended=intent.getIntExtra("attended",0);
        id=intent.getStringExtra("id");

        Attendance.setText("Attendance: " + currAttendance + "%");
        reqAttendance.setText("Required Attendance: " + requiredAttendance + "%");

        String uid= FirebaseAuth.getInstance().getCurrentUser().getUid();
        ref=FirebaseDatabase.getInstance().getReference("subjects").child(uid).child(id);
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer t=snapshot.child("total").getValue(Integer.class);
                Integer a=snapshot.child("attended").getValue(Integer.class);
                Double attendancePerc=snapshot.child("attendancePercentage").getValue(Double.class);
                if(t!=null){
                    total=t;
                }
                if(a!=null){
                    attended=a;
                }
                if(attendancePerc!=null){
                    perc=attendancePerc;
                }
                updateUI();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(SubjectDetails.this, "Database Error", Toast.LENGTH_SHORT).show();
            }
        });



        dltBtn.setOnClickListener(new View.OnClickListener() {

            @Override
            public void onClick(View view) {
                AlertDialog.Builder builder=new AlertDialog.Builder(SubjectDetails.this);
                View dialogView=getLayoutInflater().inflate(R.layout.delete_subject_dialog,null);
                ImageButton yes=dialogView.findViewById(R.id.yesBtn);
                ImageButton no=dialogView.findViewById(R.id.noBtn);
                builder.setView(dialogView);
                AlertDialog dialog=builder.create();
                dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                dialog.show();

                yes.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        ref.removeValue();
                        dialog.dismiss();
                        finish();
                    }
                });

                no.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        dialog.dismiss();
                    }
                });




            }
        });
    }
    public void presentPressed(View view){
        attended++;
        total++;
        updateTnA();

    }

    public void absentPressed(View view){
        total++;
        updateTnA();

    }

    public void updateUI() {
        totalClasses.setText("Total Classes:" + total);
        classesAttended.setText("Attended: " + attended);

        if(perc!=null) {
            Attendance.setText((String.format("%.2f", perc) + "%"));
        }else{
            Attendance.setText(0.0 + "%");
        }

        double attendance=perc;
        int reqattendance=getIntent().getIntExtra("requiredAtt",0);
        if(total==0 && attended==0) {
            status.setText("Status:");
            return;
        }
        if(attendance>reqattendance){
            stat="Good";

        }else{
            stat="Cooked";

        }
        status.setText("Status:" + stat);

    }

    public void updateTnA(){

        if(total>0) {
            perc = ((double) attended / total) * 100;
            perc = Math.round(perc * 100.0) / 100.0;


        }else{
            perc=0.0;
        }



        ref.child("total").setValue(total);
        ref.child("attended").setValue(attended);
        ref.child("attendancePercentage").setValue(perc);


    }


}