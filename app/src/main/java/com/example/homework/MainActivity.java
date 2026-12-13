package com.example.homework;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final int PREVIEW_LIMIT = 3;

    private EditText editPhone;
    private Button btnBlacklist;
    private Button btnWhitelist;
    private TextView txtBlacklist;
    private TextView txtWhitelist;

    private final ActivityResultLauncher<String[]> requestPermissionsLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    this::onPermissionResult
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editPhone = findViewById(R.id.editPhone);
        btnBlacklist = findViewById(R.id.btnBlacklist);
        btnWhitelist = findViewById(R.id.btnWhitelist);
        txtBlacklist = findViewById(R.id.txtBlacklist);
        txtWhitelist = findViewById(R.id.txtWhitelist);

        NotificationHelper.createChannel(this);
        requestNeededPermissions();
        updateLists();

        btnBlacklist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String number = editPhone.getText().toString().trim();

                if (number.isEmpty()) {
                    Toast.makeText(MainActivity.this,
                            "Please enter a number",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                int result = FileHelper.tryAddNumberUnique(
                        MainActivity.this,
                        FileHelper.getBlacklistFile(),
                        number
                );

                if (result == FileHelper.RESULT_OK) {
                    editPhone.setText("");
                    updateLists();
                    Toast.makeText(MainActivity.this,
                            "Added to blacklist",
                            Toast.LENGTH_SHORT).show();
                } else if (result == FileHelper.RESULT_ALREADY_EXISTS) {
                    Toast.makeText(MainActivity.this,
                            "Already in blacklist",
                            Toast.LENGTH_SHORT).show();
                } else if (result == FileHelper.RESULT_EXISTS_IN_OTHER_LIST) {
                    Toast.makeText(MainActivity.this,
                            "This number is already in whitelist",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Invalid number",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnWhitelist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String number = editPhone.getText().toString().trim();

                if (number.isEmpty()) {
                    Toast.makeText(MainActivity.this,
                            "Please enter a number",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                int result = FileHelper.tryAddNumberUnique(
                        MainActivity.this,
                        FileHelper.getWhitelistFile(),
                        number
                );

                if (result == FileHelper.RESULT_OK) {
                    editPhone.setText("");
                    updateLists();
                    Toast.makeText(MainActivity.this,
                            "Added to whitelist",
                            Toast.LENGTH_SHORT).show();
                } else if (result == FileHelper.RESULT_ALREADY_EXISTS) {
                    Toast.makeText(MainActivity.this,
                            "Already in whitelist",
                            Toast.LENGTH_SHORT).show();
                } else if (result == FileHelper.RESULT_EXISTS_IN_OTHER_LIST) {
                    Toast.makeText(MainActivity.this,
                            "This number is already in blacklist",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(MainActivity.this,
                            "Invalid number",
                            Toast.LENGTH_SHORT).show();
                }
            }
        });

        txtBlacklist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showListActionsDialog("Blacklist", FileHelper.getBlacklistFile());
            }
        });

        txtWhitelist.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                showListActionsDialog("Whitelist", FileHelper.getWhitelistFile());
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateLists();
    }

    private void openListManager(String filename, String listTitle) {
        Intent intent = new Intent(this, ListManagerActivity.class);
        intent.putExtra(ListManagerActivity.EXTRA_FILE_NAME, filename);
        intent.putExtra(ListManagerActivity.EXTRA_TITLE, listTitle);
        startActivity(intent);
    }

    private void showListActionsDialog(String listTitle, String filename) {
        new AlertDialog.Builder(this)
                .setTitle(listTitle)
                .setItems(new CharSequence[]{"Manage list", "Cancel"}, (dialog, which) -> {
                    if (which == 0) {
                        openListManager(filename, listTitle);
                    } else {
                        dialog.dismiss();
                    }
                })
                .show();
    }

    private void requestNeededPermissions() {
        String[] needed = requiredPermissions();
        List<String> toRequest = new ArrayList<>();
        for (String permission : needed) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                toRequest.add(permission);
            }
        }
        if (!toRequest.isEmpty()) {
            requestPermissionsLauncher.launch(toRequest.toArray(new String[0]));
        }
    }

    private static String[] requiredPermissions() {
        List<String> list = new ArrayList<>();
        list.add(Manifest.permission.RECEIVE_SMS);
        list.add(Manifest.permission.READ_SMS);
        list.add(Manifest.permission.READ_PHONE_STATE);
        list.add(Manifest.permission.READ_CALL_LOG);
        list.add(Manifest.permission.CALL_PHONE);
        list.add(Manifest.permission.ANSWER_PHONE_CALLS);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        return list.toArray(new String[0]);
    }

    private void onPermissionResult(Map<String, Boolean> result) {
        boolean allGranted = true;
        for (Boolean granted : result.values()) {
            if (granted == null || !granted) {
                allGranted = false;
                break;
            }
        }
        if (!allGranted) {
            Toast.makeText(this,
                    "Grant permissions for blocking calls and SMS to work.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void updateLists() {
        List<String> blacklist = FileHelper.readNumbers(this,
                FileHelper.getBlacklistFile());

        List<String> whitelist = FileHelper.readNumbers(this,
                FileHelper.getWhitelistFile());

        txtBlacklist.setText(listPreviewToString(blacklist));
        txtWhitelist.setText(listPreviewToString(whitelist));
    }

    private static String listPreviewToString(List<String> list) {
        if (list.isEmpty()) return "Empty";

        StringBuilder sb = new StringBuilder();
        int count = Math.min(PREVIEW_LIMIT, list.size());
        for (int i = 0; i < count; i++) {
            String num = list.get(i);
            sb.append(num).append("\n");
        }
        if (list.size() > PREVIEW_LIMIT) {
            sb.append("... and ").append(list.size() - PREVIEW_LIMIT).append(" more");
        }
        return sb.toString();
    }
}
