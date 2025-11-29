package com.example.showflow2;

import android.content.ContentValues;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Locale;
import java.util.Random;

public class BookingConfirmationActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_confirmation);

        dbHelper = DatabaseHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowHomeEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> navigateToHome());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                navigateToHome();
            }
        });

        SharedPreferences prefs = getSharedPreferences(PaymentActivity.PREFS_NAME, MODE_PRIVATE);
        String eventName = prefs.getString(PaymentActivity.KEY_MOVIE_TITLE, "N/A");
        String selectedDate = prefs.getString(PaymentActivity.KEY_SELECTED_DATE, "N/A");
        String selectedTime = prefs.getString(PaymentActivity.KEY_SELECTED_TIME, "N/A");
        String selectedLocation = prefs.getString(PaymentActivity.KEY_SELECTED_LOCATION, "N/A"); // <-- GET LOCATION
        int seatCount = prefs.getInt(PaymentActivity.KEY_SEAT_COUNT, 0);
        float ticketPrice = prefs.getFloat(PaymentActivity.KEY_TICKET_PRICE, 0f);
        float totalAmount = seatCount * ticketPrice * 1.1f;

        // Find views
        TextView bookingIdText = findViewById(R.id.booking_id_text);
        TextView eventNameText = findViewById(R.id.event_name_text);
        TextView dateTimeText = findViewById(R.id.date_time_text);
        TextView locationText = findViewById(R.id.location_text);
        TextView ticketsText = findViewById(R.id.tickets_text);
        TextView totalAmountPaidText = findViewById(R.id.total_amount_paid_text);
        Button viewTicketsButton = findViewById(R.id.view_tickets_button);
        Button goToHomeButton = findViewById(R.id.go_to_home_button);

        // Generate a random Booking ID
        String bookingId = "TXN" + (1000000 + new Random().nextInt(9000000));
        bookingIdText.setText(bookingId);

        String dateTime = String.format("%s, %s", selectedDate, selectedTime);
        String ticketsInfo = String.format(Locale.US, "%d Standard Tickets", seatCount);

        // Populate the views
        eventNameText.setText(eventName);
        dateTimeText.setText(dateTime);
        locationText.setText(selectedLocation); // <-- USE THE SAVED LOCATION
        ticketsText.setText(ticketsInfo);
        totalAmountPaidText.setText(String.format(Locale.US, "%.2f", totalAmount));

        // Save booking to the SQLite database
        saveBookingToDatabase(bookingId, eventName, dateTime, selectedLocation, ticketsInfo, totalAmount); // <-- PASS LOCATION

        viewTicketsButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, BookedTicketsActivity.class);
            startActivity(intent);
        });

        goToHomeButton.setOnClickListener(v -> navigateToHome());
    }

    private void saveBookingToDatabase(String bookingId, String eventName, String dateTime, String location, String ticketsInfo, float totalAmount) {
        new Thread(() -> {
            SQLiteDatabase db = dbHelper.getWritableDatabase();
            ContentValues values = new ContentValues();
            values.put(DatabaseHelper.KEY_BOOKING_ID, bookingId);
            values.put(DatabaseHelper.KEY_EVENT_NAME, eventName);
            values.put(DatabaseHelper.KEY_DATE_TIME, dateTime);
            values.put(DatabaseHelper.KEY_LOCATION, location); // <-- SAVE LOCATION TO DB
            values.put(DatabaseHelper.KEY_TICKETS_INFO, ticketsInfo);
            values.put(DatabaseHelper.KEY_TOTAL_AMOUNT, totalAmount);

            long newRowId = db.insert(DatabaseHelper.TABLE_BOOKINGS, null, values);

            runOnUiThread(() -> {
                if (newRowId != -1) {
                    Toast.makeText(BookingConfirmationActivity.this, "Booking saved!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(BookingConfirmationActivity.this, "Error saving booking.", Toast.LENGTH_SHORT).show();
                }
            });
        }).start();
    }
    private void navigateToHome() {
        Intent intent = new Intent(this, ExploreActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}
