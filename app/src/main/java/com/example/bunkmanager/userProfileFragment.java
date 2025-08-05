package com.example.bunkmanager;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.bunkmanager.databinding.FragmentUserProfileBinding;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;


public class userProfileFragment extends Fragment {
    DatabaseReference ref;
    private FragmentUserProfileBinding binding;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        String uid=FirebaseAuth.getInstance().getCurrentUser().getUid();
        ref=FirebaseDatabase.getInstance().getReference("users").child(uid);

        binding=FragmentUserProfileBinding.inflate(inflater,container, false);
        updateUi();
        binding.logoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                logout();
            }
        });
        return binding.getRoot();
    }

    private void updateUi(){
        ref.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                UserInfo user=snapshot.getValue(UserInfo.class);
                if(user!=null){
                    binding.profileUsernameDisplay.setText(user.getUsername());
                    binding.profileEmailDisplay.setText(user.getUserId());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });





    }
    public void logout(){
        FirebaseAuth.getInstance().signOut();
        Intent intent=new Intent(getContext(), Login.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        requireActivity().finish();
    }
}