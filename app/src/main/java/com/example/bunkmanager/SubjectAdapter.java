package com.example.bunkmanager;

import android.content.Context;
import android.content.Intent;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.List;


public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.SubjectViewHolder> {
    Context context;
    List<SubjectInfo> list;

    public SubjectAdapter(Context context,List<SubjectInfo> list) {
        this.context=context;
        this.list=list;
    }

    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view= LayoutInflater.from(parent.getContext()).inflate(R.layout.subject_card,parent,false);
        return new SubjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubjectViewHolder holder, int position) {
        holder.subjectName.setText(list.get(position).getSubjectName());
        int percentage = (int)Math.round(list.get(position).getAttendancePercentage());
        holder.attendancePercentage.setProgress(percentage);


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                SubjectInfo subject=list.get(holder.getAbsoluteAdapterPosition());
                Intent intent=new Intent(context, SubjectDetails.class);
                intent.putExtra("subjectName",subject.getSubjectName());
                intent.putExtra("requiredAtt",subject.getRequiredPercentage());
                intent.putExtra("currentAtt",subject.getAttendancePercentage());
                intent.putExtra("attended",subject.getAttended());
                intent.putExtra("total",subject.getTotal());
                intent.putExtra("id",subject.getSubjectId());

                context.startActivity(intent);
            }
        });
    }



    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class SubjectViewHolder extends RecyclerView.ViewHolder {
        TextView subjectName;
        ProgressBar attendancePercentage;

        public SubjectViewHolder(@NonNull View itemView) {
            super(itemView);
            subjectName=itemView.findViewById(R.id.subjectname);
            attendancePercentage=itemView.findViewById(R.id.AttendanceprogressBar);

        }
    }
}

