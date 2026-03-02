package com.example.weighttracker;

import android.Manifest;
import android.content.DialogInterface;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class GridActivity extends AppCompatActivity implements WeightAdapter.OnItemClickListener {

    private static final int SMS_PERMISSION_CODE = 100;
    private RecyclerView recyclerView;
    private WeightAdapter adapter;
    private DatabaseHelper dbHelper;
    private List<WeightEntry> weightList;
    private FloatingActionButton addWeightFab;

    // Target goal weight for SMS notifications
    private static final double GOAL_WEIGHT = 180.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grid);

        dbHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        addWeightFab = findViewById(R.id.addWeightFab);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        
        loadWeights();

        addWeightFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showWeightDialog(false, -1, "", 0.0);
            }
        });
    }

    private void loadWeights() {
        weightList = dbHelper.getAllWeights();
        adapter = new WeightAdapter(weightList, this);
        recyclerView.setAdapter(adapter);
    }

    private void showWeightDialog(final boolean isUpdate, final int id, String currentDate, double currentWeight) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(isUpdate ? "Update Weight" : "Add Weight");

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_weight, null);
        final EditText dialogDateInput = view.findViewById(R.id.dialogDateInput);
        final EditText dialogWeightInput = view.findViewById(R.id.dialogWeightInput);

        if (isUpdate) {
            dialogDateInput.setText(currentDate);
            dialogWeightInput.setText(String.valueOf(currentWeight));
        }

        builder.setView(view);

        builder.setPositiveButton("Save", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialog, int which) {
                String date = dialogDateInput.getText().toString();
                String weightStr = dialogWeightInput.getText().toString();

                if (date.isEmpty() || weightStr.isEmpty()) {
                    Toast.makeText(GridActivity.this, "Please enter all fields", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    double weight = Double.parseDouble(weightStr);
                    boolean success;
                    if (isUpdate) {
                        success = dbHelper.updateWeight(id, date, weight);
                    } else {
                        success = dbHelper.addWeight(date, weight);
                    }

                    if (success) {
                        Toast.makeText(GridActivity.this, isUpdate ? "Updated" : "Added", Toast.LENGTH_SHORT).show();
                        loadWeights();

                        // Check goal to trigger notification
                        if (!isUpdate && weight <= GOAL_WEIGHT) {
                            checkSmsPermission();
                        }
                    } else {
                        Toast.makeText(GridActivity.this, "Operation failed", Toast.LENGTH_SHORT).show();
                    }
                } catch (NumberFormatException e) {
                    Toast.makeText(GridActivity.this, "Invalid weight format", Toast.LENGTH_SHORT).show();
                }
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    @Override
    public void onDeleteClick(int position) {
        WeightEntry entry = weightList.get(position);
        boolean deleted = dbHelper.deleteWeight(entry.getId());
        if (deleted) {
            Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
            loadWeights();
        } else {
            Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onEditClick(int position) {
        WeightEntry entry = weightList.get(position);
        showWeightDialog(true, entry.getId(), entry.getDate(), entry.getWeight());
    }

    private void checkSmsPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS},
                    SMS_PERMISSION_CODE);
        } else {
            sendGoalReachedNotification();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == SMS_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "SMS Permission Granted", Toast.LENGTH_SHORT).show();
                sendGoalReachedNotification();
            } else {
                Toast.makeText(this, "Permission Denied - Notifications Disabled", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void sendGoalReachedNotification() {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            // Send to emulator port
            smsManager.sendTextMessage("5554", null, "Congrats! You have reached your weight goal.", null, null);
            Toast.makeText(this, "Goal SMS sent!", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Failed to send SMS", Toast.LENGTH_SHORT).show();
            e.printStackTrace();
        }
    }
}