package bg.f113493.travelexpenses.model;

/**
 * Represents a person participating in a specific trip.
 */
public class TripParticipant {
    private final long id;
    private final long tripId;
    private final String displayName;
    private final String preferredCurrencyCode;
    private final boolean guest;

    public TripParticipant(long id, long tripId, String displayName, String preferredCurrencyCode, boolean guest) {
        this.id = id;
        this.tripId = tripId;
        this.displayName = displayName;
        this.preferredCurrencyCode = preferredCurrencyCode;
        this.guest = guest;
    }

    public long getId() {
        return id;
    }

    public long getTripId() {
        return tripId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getPreferredCurrencyCode() {
        return preferredCurrencyCode;
    }

    public boolean isGuest() {
        return guest;
    }

    public String getListLabel() {
        String participantType = guest ? "гост" : "регистриран";
        return displayName + " · " + preferredCurrencyCode + " · " + participantType;
    }
}
