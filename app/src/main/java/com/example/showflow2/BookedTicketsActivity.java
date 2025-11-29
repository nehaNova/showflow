package com.example.showflow2;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class BookedTicketsActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BookingsAdapter adapter;
    private List<Booking> bookingList = new ArrayList<>();
    private DatabaseHelper dbHelper;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booked_tickets);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        // Handle the back button press
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Default back behavior is sufficient, so we can just call super.onBackPressed()
                // or simply finish the activity if we want to be explicit.
                finish();
            }
        });

        dbHelper = DatabaseHelper.getInstance(this);
        recyclerView = findViewById(R.id.bookings_recycler_view);
        emptyView = findViewById(R.id.empty_view);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BookingsAdapter(bookingList);
        recyclerView.setAdapter(adapter);

        loadBookings();
    }

    private void loadBookings() {
        new Thread(() -> {
            List<Booking> loadedBookings = new ArrayList<>();
            SQLiteDatabase db = dbHelper.getReadableDatabase();
            Cursor cursor = db.query(DatabaseHelper.TABLE_BOOKINGS, null, null, null, null, null, DatabaseHelper.KEY_BOOKING_INTERNAL_ID + " DESC");
            if (cursor.moveToFirst()) {
                do {
                    String bookingId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_BOOKING_ID));
                    String eventName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_EVENT_NAME));
                    String dateTime = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_DATE_TIME));
                    String location = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_LOCATION));
                    String ticketsInfo = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TICKETS_INFO));
                    double totalAmount = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.KEY_TOTAL_AMOUNT));

                    loadedBookings.add(new Booking(bookingId, eventName, dateTime, location, ticketsInfo, totalAmount));
                } while (cursor.moveToNext());
            }
            cursor.close();

            runOnUiThread(() -> {
                if (loadedBookings.isEmpty()) {
                    recyclerView.setVisibility(View.GONE);
                    emptyView.setVisibility(View.VISIBLE);
                } else {
                    bookingList.clear();
                    bookingList.addAll(loadedBookings);
                    adapter.notifyDataSetChanged();
                    recyclerView.setVisibility(View.VISIBLE);
                    emptyView.setVisibility(View.GONE);
                }
            });
        }).start();
    }
}
