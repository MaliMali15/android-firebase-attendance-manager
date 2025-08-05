package com.example.bunkmanager;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.bunkmanager.databinding.ActivityRegisterBinding;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;


public class Register extends AppCompatActivity {
    private ActivityRegisterBinding binding;
    private FirebaseAuth auth;
    private DatabaseReference ref;

    Button registerBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding=ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        auth=FirebaseAuth.getInstance();

        ref= FirebaseDatabase.getInstance().getReference("users");


        registerBtn=binding.registerBtn;

        registerBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String username=binding.usernameEditText.getText().toString().trim();
                String userId=binding.idEditText.getText().toString().trim();
                String password=binding.passwordEditText.getText().toString().trim();
                if(TextUtils.isEmpty(username)){
                    binding.usernameEditText.setError("Username Required");
                    return;
                }
                if (TextUtils.isEmpty(userId)) {
                    binding.idEditText.setError("UserId required");
                    return;
                }
                if (TextUtils.isEmpty(password)) {
                    binding.passwordEditText.setError("Password required");
                    return;
                }
                if (password.length() < 8) {
                    binding.passwordEditText.setError("Password must be at least 8 characters");
                    return;
                }
               auth.createUserWithEmailAndPassword(userId,password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                   @Override
                   public void onComplete(@NonNull Task<AuthResult> task) {
                       if(task.isSuccessful()){
                           String uid=FirebaseAuth.getInstance().getCurrentUser().getUid();
                           ref.child(uid).setValue(new UserInfo(username,userId));

                           Intent intent=new Intent(Register.this,MainActivity.class);
                           intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                           startActivity(intent);

                       }else{

                           Toast.makeText(Register.this, "Registeration Failed", Toast.LENGTH_SHORT).show();
                       }

                   }
               });
            }


        });

        binding.loginRedirect.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent=new Intent(Register.this, Login.class);
                startActivity(intent);
                finish();
            }
        });





    }
}