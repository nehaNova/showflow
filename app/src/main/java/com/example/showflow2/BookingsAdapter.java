package com.example.showflow2;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

public class BookingsAdapter extends RecyclerView.Adapter<BookingsAdapter.BookingViewHolder> {

    private List<Booking> bookingList;

    public BookingsAdapter(List<Booking> bookingList) {
        this.bookingList = bookingList;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookingList.get(position);
        holder.bind(booking);
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    class BookingViewHolder extends RecyclerView.ViewHolder {
        private TextView eventName;
        private TextView bookingId;
        private TextView dateTime;
        private TextView location;
        private TextView totalAmount;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            eventName = itemView.findViewById(R.id.item_event_name);
            bookingId = itemView.findViewById(R.id.item_booking_id);
            dateTime = itemView.findViewById(R.id.item_date_time);
            location = itemView.findViewById(R.id.item_location);
            totalAmount = itemView.findViewById(R.id.item_total_amount);

            itemView.setOnClickListener(v -> {
                int position = getAdapterPosition();
                if (position != RecyclerView.NO_POSITION) {
                    Booking clickedBooking = bookingList.get(position);
                    Context context = v.getContext();
                    Intent intent = new Intent(context, TicketDetailsActivity.class);
                    intent.putExtra(TicketDetailsActivity.EXTRA_BOOKING, clickedBooking);
                    context.startActivity(intent);
                }
            });
        }

        public void bind(Booking booking) {
            eventName.setText(booking.getEventName());
            bookingId.setText(String.format("Booking ID: %s", booking.getBookingId()));
            dateTime.setText(String.format("Date: %s", booking.getDateTime()));
            location.setText(String.format("Location: %s", booking.getLocation()));
            totalAmount.setText(String.format(Locale.US, "Total: %.2f", booking.getTotalAmount()));
        }
    }
}
