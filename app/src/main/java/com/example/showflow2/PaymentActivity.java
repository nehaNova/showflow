package com.example.showflow2;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Locale;

public class PaymentActivity extends AppCompatActivity {

    public static final String PREFS_NAME = "BookingPrefs";
    public static final String KEY_MOVIE_TITLE = "movieTitle";
    public static final String KEY_SELECTED_SEATS = "selectedSeats";
    public static final String KEY_SELECTED_DATE = "selectedDate";
    public static final String KEY_SELECTED_TIME = "selectedTime";
    public static final String KEY_TICKET_PRICE = "ticketPrice";
    public static final String KEY_SEAT_COUNT = "seatCount";
    public static final String KEY_POSTER_NAME = "poster_name";
    public static final String KEY_SELECTED_LOCATION = "selectedLocation";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        // Retrieve data from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        String movieTitle = prefs.getString(KEY_MOVIE_TITLE, "N/A");
        String selectedSeats = prefs.getString(KEY_SELECTED_SEATS, "N/A");
        String selectedDate = prefs.getString(KEY_SELECTED_DATE, "N/A");
        String selectedTime = prefs.getString(KEY_SELECTED_TIME, "N/A");
        float ticketPrice = prefs.getFloat(KEY_TICKET_PRICE, 0f);
        int seatCount = prefs.getInt(KEY_SEAT_COUNT, 0);
        String posterName = getIntent().getStringExtra(KEY_POSTER_NAME);

        // Find views
        ImageView moviePosterImage = findViewById(R.id.movie_poster_image);
        TextView movieTitleText = findViewById(R.id.movie_title_text);
        TextView bookingDateText = findViewById(R.id.booking_date_text);
        TextView bookingTimeText = findViewById(R.id.booking_time_text);
        TextView bookingSeatsText = findViewById(R.id.booking_seats_text);
        TextView ticketPriceText = findViewById(R.id.ticket_price_text);
        TextView subtotalText = findViewById(R.id.subtotal_text);
        TextView serviceFeeText = findViewById(R.id.service_fee_text);
        TextView totalAmountText = findViewById(R.id.total_amount_text);
        Button payNowButton = findViewById(R.id.pay_now_button);

        int posterId = 0;
        if (posterName != null && !posterName.isEmpty()) {
            posterId = getResources().getIdentifier(posterName, "drawable", getPackageName());
        }
        if (posterId != 0) {
            moviePosterImage.setImageResource(posterId);
        } else {
            moviePosterImage.setImageResource(R.drawable.dune1); // Fallback
        }

        movieTitleText.setText(movieTitle);
        bookingDateText.setText(selectedDate);
        bookingTimeText.setText(selectedTime);
        bookingSeatsText.setText(selectedSeats);
        ticketPriceText.setText(String.format(Locale.US, "%.2f", ticketPrice));

        float subtotal = seatCount * ticketPrice;
        float serviceFee = subtotal * 0.10f; // 10% service fee
        float totalAmount = subtotal + serviceFee;

        subtotalText.setText(String.format(Locale.US, "%.2f", subtotal));
        serviceFeeText.setText(String.format(Locale.US, "%.2f", serviceFee));
        totalAmountText.setText(String.format(Locale.US, "%.2f", totalAmount));
        payNowButton.setText(String.format(Locale.US, "Pay Now (Rs. %.2f)", totalAmount));

        payNowButton.setOnClickListener(v -> {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putFloat("totalAmount", totalAmount); // Save final amount for confirmation screen
            editor.commit();

            Intent intent = new Intent(PaymentActivity.this, BookingConfirmationActivity.class);
            startActivity(intent);
            finish(); // End the payment activity
        });
    }
}
