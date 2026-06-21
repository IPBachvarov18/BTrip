package bg.f113493.travelexpenses;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.data.TravelExpensesRepository;
import bg.f113493.travelexpenses.model.Trip;

/**
 * Shows all locally stored trips and opens the details screen through an Intent.
 */
public class MainActivity extends Activity {
    private TravelExpensesRepository travelExpensesRepository;
    private ArrayAdapter<String> tripListAdapter;
    private final List<Trip> displayedTrips = new ArrayList<>();

    private ListView tripListView;
    private TextView emptyTripListTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        travelExpensesRepository = new TravelExpensesRepository(this);

        tripListView = findViewById(R.id.trip_list_view);
        emptyTripListTextView = findViewById(R.id.trip_list_empty_text);

        setupTripListView();
        setupCreateTripButton();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTripsFromDatabase();
    }

    private void setupTripListView() {
        tripListAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<String>());
        tripListView.setAdapter(tripListAdapter);
        tripListView.setOnItemClickListener((parent, view, position, id) -> {
            Trip selectedTrip = displayedTrips.get(position);
            openTripDetailsScreen(selectedTrip.getId());
        });
    }

    private void setupCreateTripButton() {
        Button createTripButton = findViewById(R.id.create_trip_button);
        createTripButton.setOnClickListener(view -> openCreateTripScreen());
    }

    private void loadTripsFromDatabase() {
        displayedTrips.clear();
        displayedTrips.addAll(travelExpensesRepository.getAllTrips());

        List<String> tripLabels = new ArrayList<>();
        for (Trip trip : displayedTrips) {
            tripLabels.add(trip.getListLabel());
        }

        tripListAdapter.clear();
        tripListAdapter.addAll(tripLabels);
        tripListAdapter.notifyDataSetChanged();

        emptyTripListTextView.setVisibility(displayedTrips.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void openTripDetailsScreen(long tripId) {
        Intent tripDetailsIntent = new Intent(this, TripDetailsActivity.class);
        tripDetailsIntent.putExtra(TripDetailsActivity.EXTRA_TRIP_ID, tripId);
        startActivity(tripDetailsIntent);
    }

    private void openCreateTripScreen() {
        Intent createTripIntent = new Intent(this, CreateTripActivity.class);
        startActivity(createTripIntent);
    }
}
