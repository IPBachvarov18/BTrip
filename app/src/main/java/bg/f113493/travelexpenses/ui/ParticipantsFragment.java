package bg.f113493.travelexpenses.ui;

import android.app.Fragment;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;

import java.util.ArrayList;
import java.util.List;

import bg.f113493.travelexpenses.CreateParticipantActivity;
import bg.f113493.travelexpenses.R;
import bg.f113493.travelexpenses.data.TravelExpensesRepository;
import bg.f113493.travelexpenses.model.TripParticipant;

/**
 * Shows the registered and guest participants for the selected trip.
 */
public class ParticipantsFragment extends Fragment {
    private static final String ARGUMENT_TRIP_ID = "argument_trip_id";

    private long tripId;
    private TravelExpensesRepository travelExpensesRepository;
    private ArrayAdapter<String> participantListAdapter;

    public static ParticipantsFragment newInstance(long tripId) {
        ParticipantsFragment fragment = new ParticipantsFragment();
        Bundle arguments = new Bundle();
        arguments.putLong(ARGUMENT_TRIP_ID, tripId);
        fragment.setArguments(arguments);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        tripId = getArguments() == null ? -1L : getArguments().getLong(ARGUMENT_TRIP_ID, -1L);
        travelExpensesRepository = new TravelExpensesRepository(getActivity());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (participantListAdapter != null) {
            loadParticipants();
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fragment_participants, container, false);
        ListView participantSummaryListView = rootView.findViewById(R.id.participant_summary_list_view);
        Button addParticipantButton = rootView.findViewById(R.id.add_participant_button);

        participantListAdapter = new ArrayAdapter<>(getActivity(), android.R.layout.simple_list_item_1, new ArrayList<String>());
        participantSummaryListView.setAdapter(participantListAdapter);
        addParticipantButton.setOnClickListener(view -> openCreateParticipantScreen());

        loadParticipants();
        return rootView;
    }

    private void loadParticipants() {
        List<TripParticipant> participants = travelExpensesRepository.getParticipantsForTrip(tripId);
        List<String> participantLabels = new ArrayList<>();
        for (TripParticipant participant : participants) {
            participantLabels.add(participant.getListLabel());
        }
        if (participantLabels.isEmpty()) {
            participantLabels.add(getString(R.string.participant_list_empty_action_text));
        }

        participantListAdapter.clear();
        participantListAdapter.addAll(participantLabels);
        participantListAdapter.notifyDataSetChanged();
    }

    private void openCreateParticipantScreen() {
        Intent createParticipantIntent = new Intent(getActivity(), CreateParticipantActivity.class);
        createParticipantIntent.putExtra(CreateParticipantActivity.EXTRA_TRIP_ID, tripId);
        startActivity(createParticipantIntent);
    }
}
