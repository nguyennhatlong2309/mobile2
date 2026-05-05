package com.example.myproject.ui.profile;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.myproject.LoginActivity;
import com.example.myproject.MainActivity;
import com.example.myproject.R;
import com.example.myproject.SessionManager;
import com.example.myproject.data.DatabaseHelper;
import com.example.myproject.data.model.User;

public class ProfileFragment extends Fragment {

    private EditText edtName, edtEmail;
    private TextView tvChangeAvatar, tvChangePassword, tvLogout;
    private Button btnSaveProfile;
    private DatabaseHelper dbHelper;
    private SessionManager session;
    private int currentUserId;
    private User currentUser;

    private final ActivityResultLauncher<Intent> avatarPickerLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> { /* avatar picked - can expand later */ }
    );

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.page_profile, container, false);

        session = SessionManager.getInstance(requireContext());
        currentUserId = session.getUserId();
        dbHelper = DatabaseHelper.getInstance(requireContext());

        edtName = view.findViewById(R.id.edtName);
        edtEmail = view.findViewById(R.id.edtEmail);
        tvChangeAvatar = view.findViewById(R.id.tvChangeAvatar);
        tvChangePassword = view.findViewById(R.id.tvChangePassword);
        tvLogout = view.findViewById(R.id.tvLogout);
        btnSaveProfile = view.findViewById(R.id.btnSaveProfile);

        loadUserData();

        btnSaveProfile.setOnClickListener(v -> saveProfile());
        tvLogout.setOnClickListener(v -> logout());
        tvChangePassword.setOnClickListener(v -> showChangePasswordDialog());

        return view;
    }

    private void loadUserData() {
        currentUser = dbHelper.getUserById(currentUserId);
        if (currentUser != null) {
            edtName.setText(currentUser.getName());
            edtEmail.setText(currentUser.getEmail());
        }
    }

    private void saveProfile() {
        String name = edtName.getText().toString().trim();
        if (TextUtils.isEmpty(name)) {
            edtName.setError("Name is required");
            return;
        }
        if (currentUser != null) {
            currentUser.setName(name);
            int updated = dbHelper.updateUser(currentUser);
            if (updated > 0) {
                session.createLoginSession(currentUser.getId(), currentUser.getEmail(), name);
                Toast.makeText(getContext(), "Profile updated", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void logout() {
        new androidx.appcompat.app.AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (dialog, which) -> {
                    session.logout();
                    Intent intent = new Intent(getActivity(), LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    if (getActivity() != null) getActivity().finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showChangePasswordDialog() {
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_change_password, null);
        EditText edtOld = dialogView.findViewById(R.id.edtOldPassword);
        EditText edtNew = dialogView.findViewById(R.id.edtNewPassword);
        EditText edtConfirm = dialogView.findViewById(R.id.edtConfirmPassword);
        Button btnChange = dialogView.findViewById(R.id.btnChangePassword);

        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(requireContext())
                .setTitle("Change Password")
                .setView(dialogView)
                .create();

        btnChange.setOnClickListener(v -> {
            String oldPw = edtOld.getText().toString().trim();
            String newPw = edtNew.getText().toString().trim();
            String confirm = edtConfirm.getText().toString().trim();

            if (TextUtils.isEmpty(oldPw)) {
                edtOld.setError("Required");
                return;
            }
            if (currentUser != null && !currentUser.getPassword().equals(oldPw)) {
                edtOld.setError("Incorrect password");
                return;
            }
            if (TextUtils.isEmpty(newPw) || newPw.length() < 6) {
                edtNew.setError("At least 6 characters");
                return;
            }
            if (!newPw.equals(confirm)) {
                edtConfirm.setError("Passwords do not match");
                return;
            }

            int updated = dbHelper.updatePassword(currentUserId, newPw);
            if (updated > 0) {
                currentUser.setPassword(newPw);
                Toast.makeText(getContext(), "Password changed", Toast.LENGTH_SHORT).show();
                dialog.dismiss();
            }
        });

        dialog.show();
    }
}
