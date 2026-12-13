package com.example.homework;

import android.os.Bundle;
import android.text.InputType;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ListManagerActivity extends AppCompatActivity {

    public static final String EXTRA_FILE_NAME = "extra_file_name";
    public static final String EXTRA_TITLE = "extra_title";

    private String fileName;
    private String listTitle;

    private TextView txtTitle;
    private EditText editNumber;
    private Button btnAdd;
    private ListView listNumbers;

    private ArrayAdapter<String> adapter;
    private final List<String> numbers = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list_manager);

        fileName = getIntent().getStringExtra(EXTRA_FILE_NAME);
        listTitle = getIntent().getStringExtra(EXTRA_TITLE);

        if (fileName == null || fileName.trim().isEmpty()) {
            Toast.makeText(this, "Invalid list.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        if (listTitle == null || listTitle.trim().isEmpty()) {
            listTitle = "List";
        }

        txtTitle = findViewById(R.id.txtListTitle);
        editNumber = findViewById(R.id.editNewNumber);
        btnAdd = findViewById(R.id.btnAddNumber);
        listNumbers = findViewById(R.id.listNumbers);

        txtTitle.setText(listTitle + " Manager");
        editNumber.setHint("Add number to " + listTitle.toLowerCase());

        adapter = new ArrayAdapter<>(this, R.layout.list_item_number, R.id.tvNumber, numbers);
        listNumbers.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> {
            String number = editNumber.getText().toString().trim();
            if (number.isEmpty()) {
                Toast.makeText(this, "Enter a number.", Toast.LENGTH_SHORT).show();
                return;
            }

            int result = FileHelper.tryAddNumberUnique(this, fileName, number);

            if (result == FileHelper.RESULT_OK) {
                editNumber.setText("");
                refreshList();
                Toast.makeText(this, "Number added.", Toast.LENGTH_SHORT).show();
            } else if (result == FileHelper.RESULT_ALREADY_EXISTS) {
                Toast.makeText(this, "Already in " + listTitle.toLowerCase() + ".", Toast.LENGTH_SHORT).show();
            } else if (result == FileHelper.RESULT_EXISTS_IN_OTHER_LIST) {
                String otherList = fileName.equals(FileHelper.getBlacklistFile()) ? "whitelist" : "blacklist";
                Toast.makeText(this, "This number is already in " + otherList + ".", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Invalid number.", Toast.LENGTH_SHORT).show();
            }
        });

        listNumbers.setOnItemClickListener((parent, view, position, id) ->
                showActionsDialog(position)
        );

        refreshList();
    }

    private void refreshList() {
        numbers.clear();
        numbers.addAll(FileHelper.readNumbers(this, fileName));
        adapter.notifyDataSetChanged();
    }

    private void showActionsDialog(int position) {
        String selectedNumber = numbers.get(position);

        new AlertDialog.Builder(this)
                .setTitle("Number: " + selectedNumber)
                .setItems(new CharSequence[]{"Edit", "Delete", "Cancel"}, (dialog, which) -> {
                    if (which == 0) {
                        showEditDialog(position, selectedNumber);
                    } else if (which == 1) {
                        deleteNumber(position);
                    } else {
                        dialog.dismiss();
                    }
                })
                .show();
    }

    private void showEditDialog(int position, String currentNumber) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_PHONE);
        input.setText(currentNumber);

        new AlertDialog.Builder(this)
                .setTitle("Edit number")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String updatedNumber = input.getText().toString().trim();
                    int result = FileHelper.tryUpdateNumberAtUnique(this, fileName, position, updatedNumber);
                    if (result == FileHelper.RESULT_OK) {
                        refreshList();
                        Toast.makeText(this, "Number updated.", Toast.LENGTH_SHORT).show();
                    } else if (result == FileHelper.RESULT_ALREADY_EXISTS) {
                        Toast.makeText(this, "Already in " + listTitle.toLowerCase() + ".", Toast.LENGTH_SHORT).show();
                    } else if (result == FileHelper.RESULT_EXISTS_IN_OTHER_LIST) {
                        String otherList = fileName.equals(FileHelper.getBlacklistFile()) ? "whitelist" : "blacklist";
                        Toast.makeText(this, "This number is already in " + otherList + ".", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Invalid number.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteNumber(int position) {
        boolean removed = FileHelper.removeNumberAt(this, fileName, position);
        if (removed) {
            refreshList();
            Toast.makeText(this, "Number deleted.", Toast.LENGTH_SHORT).show();
        }
    }
}