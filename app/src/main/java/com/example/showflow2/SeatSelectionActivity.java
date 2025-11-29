package com.example.showflow2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

public class SeatSelectionActivity extends AppCompatActivity {

    // --- NEW: Define your lists of cities and theaters here ---
    private final String[] cities = {
            "Manipal", "Udupi", "Mangalore", "Bangalore", "Mumbai", "Delhi", "Chennai",
            "Kolkata", "Hyderabad", "Pune", "Ahmedabad", "Jaipur", "Lucknow",
            "Kanpur", "Nagpur", "Indore", "Thane", "Bhopal", "Patna", "Goa"
    };

    private final String[] theaters = {
            "INOX", "PVR", "MAX", "Cinepolis", "Big Cinemas"
    };

    private TextView movieTitleHeader;
    private TextView selectedSeatsText;
    private TextView totalPriceText;
    private Button proceedToPaymentButton;
    private GridLayout seatGridLayout;

    private String movieTitle;
    private float baseTicketPrice;
    private String posterName;
    private final Set<String> selectedSeats = new HashSet<>();
    private final Set<TextView> unavailableSeats = new HashSet<>();
    private final Random random = new Random();

    private View selectedDateView = null;
    private View selectedTimeView = null;
    private View selectedLocationView = null;
    private View selectedScreenView = null;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_seat_selection);

        movieTitle = getIntent().getStringExtra("movie_title");
        baseTicketPrice = getIntent().getFloatExtra("ticket_price", 0.0f);
        posterName = getIntent().getStringExtra("poster_name");

        movieTitleHeader = findViewById(R.id.movie_title_header);
        selectedSeatsText = findViewById(R.id.selected_seats_text);
        totalPriceText = findViewById(R.id.total_price_text);
        proceedToPaymentButton = findViewById(R.id.proceed_to_payment_button);
        seatGridLayout = findViewById(R.id.seat_grid_layout);

        movieTitleHeader.setText(movieTitle);

        setupDynamicDates();
        initializeDateSelection();
        initializeTimeSelection();
        initializeLocationSelection(); // Will now build buttons dynamically
        initializeScreenSelection();  // Will now build buttons dynamically
        initializeSeatSelection();

        proceedToPaymentButton.setOnClickListener(v -> handleProceedToPayment());

        updatePaymentInfo();
    }

    private void handleProceedToPayment() {
        if (selectedSeats.isEmpty()) {
            Toast.makeText(this, "Please select at least one seat.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedDateView == null) {
            Toast.makeText(this, "Please select a date.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedTimeView == null) {
            Toast.makeText(this, "Please select a time.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedLocationView == null) {
            Toast.makeText(this, "Please select a location.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (selectedScreenView == null) {
            Toast.makeText(this, "Please select a screen.", Toast.LENGTH_SHORT).show();
            return;
        }

        String dateStr = ((TextView) ((LinearLayout) selectedDateView).getChildAt(1)).getText().toString();
        String timeStr = ((TextView) selectedTimeView).getText().toString();
        String locationStr = ((TextView) selectedLocationView).getText().toString(); // Get selected location

        List<String> sortedSeats = new ArrayList<>(selectedSeats);
        Collections.sort(sortedSeats);
        String seatsStr = String.join(", ", sortedSeats);

        // Save data to pass to the next screen
        SharedPreferences prefs = getSharedPreferences(PaymentActivity.PREFS_NAME, MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(PaymentActivity.KEY_MOVIE_TITLE, movieTitle);
        editor.putString(PaymentActivity.KEY_SELECTED_SEATS, seatsStr);
        editor.putString(PaymentActivity.KEY_SELECTED_DATE, dateStr);
        editor.putString(PaymentActivity.KEY_SELECTED_TIME, timeStr);
        editor.putString(PaymentActivity.KEY_SELECTED_LOCATION, locationStr); // Save location
        editor.putFloat(PaymentActivity.KEY_TICKET_PRICE, baseTicketPrice);
        editor.putInt(PaymentActivity.KEY_SEAT_COUNT, selectedSeats.size());
        editor.apply();

        // Start PaymentActivity
        Intent intent = new Intent(SeatSelectionActivity.this, PaymentActivity.class);
        intent.putExtra(PaymentActivity.KEY_POSTER_NAME, posterName);
        startActivity(intent);
    }

    private void setupDynamicDates() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.getDefault());
        SimpleDateFormat dateFormat = new SimpleDateFormat("d MMM", Locale.getDefault());

        List<LinearLayout> dateViews = new ArrayList<>();
        dateViews.add(findViewById(R.id.date_10_sep));
        dateViews.add(findViewById(R.id.date_11_sep));
        dateViews.add(findViewById(R.id.date_12_sep));
        dateViews.add(findViewById(R.id.date_13_sep));

        for (LinearLayout dateView : dateViews) {
            if (dateView != null && dateView.getChildCount() == 2) {
                TextView dayTextView = (TextView) dateView.getChildAt(0);
                TextView dateTextView = (TextView) dateView.getChildAt(1);

                dayTextView.setText(dayFormat.format(calendar.getTime()));
                dateTextView.setText(dateFormat.format(calendar.getTime()));

                calendar.add(Calendar.DAY_OF_YEAR, 1);
            }
        }
    }

    private void initializeDateSelection() {
        LinearLayout dateLayout = findViewById(R.id.date_selection_layout);
        for (int i = 0; i < dateLayout.getChildCount(); i++) {
            View dateView = dateLayout.getChildAt(i);
            dateView.setOnClickListener(v -> handleDateSelection(v));
        }
    }

    private void handleDateSelection(View view) {
        if (selectedDateView != null) {
            selectedDateView.setBackground(ContextCompat.getDrawable(this, R.drawable.unselected_background));
        }
        view.setBackground(ContextCompat.getDrawable(this, R.drawable.selected_background));
        selectedDateView = view;
        resetSeatSelection();
    }

    private void initializeTimeSelection() {
        LinearLayout timeLayout = findViewById(R.id.time_selection_layout);
        for (int i = 0; i < timeLayout.getChildCount(); i++) {
            View timeView = timeLayout.getChildAt(i);
            timeView.setOnClickListener(v -> handleTimeSelection(v));
        }
    }

    private void handleTimeSelection(View view) {
        if (selectedTimeView != null) {
            selectedTimeView.setBackground(ContextCompat.getDrawable(this, R.drawable.unselected_background));
        }
        view.setBackground(ContextCompat.getDrawable(this, R.drawable.selected_background));
        selectedTimeView = view;
        resetSeatSelection();
    }

    // --- NEW: Dynamically creates city buttons ---
    private void initializeLocationSelection() {
        LinearLayout locationLayout = findViewById(R.id.location_selection_layout);
        locationLayout.removeAllViews(); // Clear any existing views from XML editor

        for (String city : cities) {
            TextView cityView = createSelectionButton(city);
            cityView.setOnClickListener(v -> handleLocationSelection(v));
            locationLayout.addView(cityView);
        }
    }

    private void handleLocationSelection(View view) {
        if (selectedLocationView != null) {
            selectedLocationView.setBackground(ContextCompat.getDrawable(this, R.drawable.unselected_background));
        }
        view.setBackground(ContextCompat.getDrawable(this, R.drawable.selected_background));
        selectedLocationView = view;
        resetSeatSelection();
    }

    // --- NEW: Dynamically creates theater buttons ---
    private void initializeScreenSelection() {
        LinearLayout screenLayout = findViewById(R.id.screen_selection_layout);
        screenLayout.removeAllViews(); // Clear any existing views

        for (String theater : theaters) {
            TextView theaterView = createSelectionButton(theater);
            theaterView.setOnClickListener(v -> handleScreenSelection(v));
            screenLayout.addView(theaterView);
        }
    }

    private void handleScreenSelection(View view) {
        if (selectedScreenView != null) {
            selectedScreenView.setBackground(ContextCompat.getDrawable(this, R.drawable.unselected_background));
        }
        view.setBackground(ContextCompat.getDrawable(this, R.drawable.selected_background));
        selectedScreenView = view;
        resetSeatSelection();
    }

    // --- NEW: Helper method to create styled buttons ---
    private TextView createSelectionButton(String text) {
        TextView button = new TextView(this);
        button.setText(text);
        button.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        button.setTextSize(16); // Set text size
        button.setBackgroundResource(R.drawable.unselected_background);

        // Convert dp to pixels for padding and margins
        float density = getResources().getDisplayMetrics().density;
        int horizontalPadding = (int) (16 * density);
        int verticalPadding = (int) (8 * density);
        button.setPadding(horizontalPadding, verticalPadding, horizontalPadding, verticalPadding);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        int marginEnd = (int) (8 * density);
        params.setMarginEnd(marginEnd);
        button.setLayoutParams(params);

        return button;
    }

    private void resetSeatSelection() {
        selectedSeats.clear();
        unavailableSeats.clear();

        for (int i = 0; i < seatGridLayout.getChildCount(); i++) {
            View child = seatGridLayout.getChildAt(i);
            if (child instanceof TextView) {
                TextView seat = (TextView) child;
                seat.setBackground(ContextCompat.getDrawable(this, R.drawable.unselected_background));
                seat.setTextColor(ContextCompat.getColor(this, android.R.color.white));
                seat.setOnClickListener(v -> handleSeatClick(seat));
            }
        }
        initializeUnavailableSeats();
        updatePaymentInfo();
    }

    private void initializeSeatSelection() {
        initializeUnavailableSeats();
    }

    private void initializeUnavailableSeats() {
        unavailableSeats.clear();

        for (int i = 0; i < seatGridLayout.getChildCount(); i++) {
            View child = seatGridLayout.getChildAt(i);
            if (child instanceof TextView) {
                TextView seat = (TextView) child;
                if (random.nextInt(10) < 2) { // ~20% unavailable
                    seat.setBackgroundColor(ContextCompat.getColor(this, R.color.unavailable_seat_color));
                    seat.setTextColor(ContextCompat.getColor(this, R.color.dark_grey_text));
                    unavailableSeats.add(seat);
                    seat.setOnClickListener(null);
                } else {
                    seat.setBackground(ContextCompat.getDrawable(this, R.drawable.unselected_background));
                    seat.setTextColor(ContextCompat.getColor(this, android.R.color.white));
                    seat.setOnClickListener(v -> handleSeatClick(seat));
                }
            }
        }
    }

    private void handleSeatClick(TextView seat) {
        String seatId = seat.getText().toString();

        if (unavailableSeats.contains(seat)) {
            return;
        }

        if (selectedSeats.contains(seatId)) {
            selectedSeats.remove(seatId);
            seat.setBackground(ContextCompat.getDrawable(this, R.drawable.unselected_background));
        } else {
            selectedSeats.add(seatId);
            seat.setBackground(ContextCompat.getDrawable(this, R.drawable.selected_background));
        }
        updatePaymentInfo();
    }

    private void updatePaymentInfo() {
        if (selectedSeats.isEmpty()) {
            selectedSeatsText.setText("None");
            totalPriceText.setText("Rs. 0.00");
        } else {
            List<String> sortedSeats = new ArrayList<>(selectedSeats);
            Collections.sort(sortedSeats);
            selectedSeatsText.setText(String.join(", ", sortedSeats));

            double totalPrice = calculateTotalPrice();
            totalPriceText.setText(String.format(Locale.US, "Rs. %.2f", totalPrice));
        }
    }

    private double calculateTotalPrice() {
        return selectedSeats.size() * baseTicketPrice;
    }
}