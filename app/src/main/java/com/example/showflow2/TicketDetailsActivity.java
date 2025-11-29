package com.example.showflow2;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import com.google.android.flexbox.FlexboxLayout;

public class TicketDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_BOOKING = "extra_booking";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ticket_details);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        Booking booking = (Booking) getIntent().getSerializableExtra(EXTRA_BOOKING);

        if (booking == null) {
            Toast.makeText(this, "Error: Booking data not found.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // Find views
        TextView eventName = findViewById(R.id.details_event_name);
        TextView eventGenre = findViewById(R.id.details_event_genre);
        TextView date = findViewById(R.id.details_date);
        TextView time = findViewById(R.id.details_time);
        FlexboxLayout seatsFlexbox = findViewById(R.id.seats_flexbox);
        TextView bookingId = findViewById(R.id.details_booking_id);
        TextView copyButton = findViewById(R.id.copy_button);
        ImageView qrCodeImage = findViewById(R.id.qr_code_image);
        Button addToWalletButton = findViewById(R.id.add_to_wallet_button);

        // Populate views
        eventName.setText(booking.getEventName());
        bookingId.setText(booking.getBookingId());

        // Basic parsing of date and time
        String[] dateTimeParts = booking.getDateTime().split(", ");
        if (dateTimeParts.length == 2) {
            date.setText("Date: " + dateTimeParts[0]);
            time.setText("Time: " + dateTimeParts[1]);
        }

        // Populate seats
        String[] seats = booking.getTicketsInfo().replace(" Standard Tickets", "").split(" ");
        try {
            int numSeats = Integer.parseInt(seats[0]);
             // This is a placeholder logic. Real implementation will need actual seat numbers.
            for (int i = 0; i < numSeats; i++) {
                seatsFlexbox.addView(createSeatView("S" + (i+1)));
            }
        } catch (NumberFormatException e) {
             seatsFlexbox.addView(createSeatView("--"));
        }
       

        // Copy to clipboard
        copyButton.setOnClickListener(v -> {
            ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Booking ID", booking.getBookingId());
            clipboard.setPrimaryClip(clip);
            Toast.makeText(this, "Booking ID copied to clipboard", Toast.LENGTH_SHORT).show();
        });

        addToWalletButton.setOnClickListener(v -> {
            Toast.makeText(this, "'Add to Wallet' feature coming soon!", Toast.LENGTH_SHORT).show();
        });

    }

    private TextView createSeatView(String seatNumber) {
        TextView seatView = new TextView(this);
        seatView.setText(seatNumber);
        seatView.setGravity(Gravity.CENTER);
        seatView.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        seatView.setBackgroundResource(R.drawable.selected_background);

        FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(
                FlexboxLayout.LayoutParams.WRAP_CONTENT, FlexboxLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(8, 8, 8, 8);
        seatView.setLayoutParams(params);
        seatView.setPadding(24,12,24,12);
        return seatView;
    }
}
