package com.example.showflow2; // Make sure this package name is correct

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SearchView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ExploreActivity extends AppCompatActivity {

    private final Map<View, String> cardMovieTitles = new HashMap<>();
    private final Map<View, String> cardPosterNames = new HashMap<>();
    private final Map<View, TextView> cardSectionHeaders = new HashMap<>();
    private final List<View> allCards = new ArrayList<>();

    private TextView topMoviesHeader, nowPlayingHeader, liveShowsHeader, upcomingMoviesHeader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_explore);

        initializeViewsAndData();
        setupClickListeners();
        setupSearch();
    }

    private void initializeViewsAndData() {
        topMoviesHeader = findViewById(R.id.top_movies_header);
        nowPlayingHeader = findViewById(R.id.now_playing_header);
        liveShowsHeader = findViewById(R.id.live_shows_header);
        upcomingMoviesHeader = findViewById(R.id.upcoming_movies_header);

        addCard(R.id.top_movie_card_1, "Dune: Part Two", "dune1", topMoviesHeader);
        addCard(R.id.top_movie_card_2, "The Lord of the Rings", "lord", topMoviesHeader);
        addCard(R.id.top_movie_card_3, "Inception", "inception", topMoviesHeader);

        addCard(R.id.now_playing_card_1, "Kantara: Chapter 1", "kanthara", nowPlayingHeader);
        addCard(R.id.now_playing_card_2, "Sunny Sanskari Ki Tulsi Kumari", "sunny", nowPlayingHeader);
        addCard(R.id.now_playing_card_3, "Thama", "thama", nowPlayingHeader);
        addCard(R.id.now_playing_card_4, "Go Goa Gone 2", "gogoa", nowPlayingHeader);
        addCard(R.id.now_playing_card_5, "Lord Curzon Ki Haveli", "haveli", nowPlayingHeader);

        addCard(R.id.live_show_card_1, "Lionel Messi’s GOAT Tour", "messi", liveShowsHeader);
        addCard(R.id.live_show_card_2, "Diljit Dosanjh Dil-Luminati", "dil", liveShowsHeader);
        addCard(R.id.live_show_card_3, "Coldplay Concert India", "coldplay", liveShowsHeader);

        addCard(R.id.upcoming_movie_card_1, "The Fall Guy", "fallguy", upcomingMoviesHeader);
        addCard(R.id.upcoming_movie_card_2, "Inside Out 2", "insideout", upcomingMoviesHeader);
        addCard(R.id.upcoming_movie_card_3, "Kingdom of the Planet of the Apes", "apes", upcomingMoviesHeader);
        addCard(R.id.upcoming_movie_card_4, "Challengers", "challengers", upcomingMoviesHeader);
        addCard(R.id.upcoming_movie_card_5, "Ghostbusters: Frozen Empire", "goastbuster2", upcomingMoviesHeader);
        addCard(R.id.upcoming_movie_card_6, "IF", "id", upcomingMoviesHeader);
    }

    private void addCard(int cardId, String title, String posterName, TextView header) {
        View card = findViewById(cardId);
        if (card != null) {
            allCards.add(card);
            cardMovieTitles.put(card, title);
            cardPosterNames.put(card, posterName);
            cardSectionHeaders.put(card, header);
        }
    }

    private void setupClickListeners() {
        ImageView bookedTicketsIcon = findViewById(R.id.booked_tickets_icon);
        bookedTicketsIcon.setOnClickListener(v -> {
            Intent intent = new Intent(ExploreActivity.this, BookedTicketsActivity.class);
            startActivity(intent);
        });

        for (View card : allCards) {
            card.setOnClickListener(v -> {
                String movieTitle = cardMovieTitles.get(v);
                String posterName = cardPosterNames.get(v);
                handleMovieSelection(movieTitle, posterName);
            });

            card.setOnLongClickListener(v -> {
                String posterName = cardPosterNames.get(v);
                if (posterName != null) {
                    showPopupWindow(posterName);
                }
                return true; // Consume the long click
            });
        }
    }

    private void showPopupWindow(String posterName) {
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.popup_movie_preview);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        ImageView popupPosterImage = dialog.findViewById(R.id.popup_poster_image);
        int resId = getResources().getIdentifier(posterName, "drawable", getPackageName());
        if (resId != 0) {
            popupPosterImage.setImageResource(resId);
        }

        dialog.show();
    }

    private void handleMovieSelection(String movieTitle, String posterName) {
        if (movieTitle == null || posterName == null) {
            return;
        }

        float ticketPrice = 250.0f; // Base ticket price

        Intent intent = new Intent(ExploreActivity.this, SeatSelectionActivity.class);
        intent.putExtra("movie_title", movieTitle);
        intent.putExtra("ticket_price", ticketPrice);
        intent.putExtra("poster_name", posterName);
        startActivity(intent);
    }

    private void setupSearch() {
        SearchView searchView = findViewById(R.id.search_view);

        int searchPlateId = getResources().getIdentifier("android:id/search_src_text", null, null);
        EditText searchText = searchView.findViewById(searchPlateId);
        if (searchText != null) {
            searchText.setTextColor(Color.WHITE);
            searchText.setHintTextColor(Color.LTGRAY);
        }

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterCards(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterCards(newText);
                return true;
            }
        });
    }

    private void filterCards(String query) {
        String lowerCaseQuery = query.toLowerCase(Locale.getDefault());

        for (View card : allCards) {
            String title = cardMovieTitles.get(card);
            if (title != null && title.toLowerCase(Locale.getDefault()).contains(lowerCaseQuery)) {
                card.setVisibility(View.VISIBLE);
            } else {
                card.setVisibility(View.GONE);
            }
        }
        updateSectionHeadersVisibility();
    }

    private void updateSectionHeadersVisibility() {
        updateHeaderVisibility(topMoviesHeader, cardSectionHeaders, allCards);
        updateHeaderVisibility(nowPlayingHeader, cardSectionHeaders, allCards);
        updateHeaderVisibility(liveShowsHeader, cardSectionHeaders, allCards);
        updateHeaderVisibility(upcomingMoviesHeader, cardSectionHeaders, allCards);
    }

    private void updateHeaderVisibility(TextView header, Map<View, TextView> cardHeaders, List<View> cards) {
        if (header == null) return;

        boolean sectionHasVisibleCards = false;
        for (View card : cards) {
            if (cardHeaders.get(card) == header && card.getVisibility() == View.VISIBLE) {
                sectionHasVisibleCards = true;
                break;
            }
        }
        header.setVisibility(sectionHasVisibleCards ? View.VISIBLE : View.GONE);
    }
}