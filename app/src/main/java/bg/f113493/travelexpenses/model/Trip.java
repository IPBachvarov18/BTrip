package bg.f113493.travelexpenses.model;

/**
 * Represents one travel group where participants can record and split expenses.
 */
public class Trip {
    private final long id;
    private final String title;
    private final String destination;
    private final String startDate;
    private final String endDate;
    private final String description;

    public Trip(long id, String title, String destination, String startDate, String endDate, String description) {
        this.id = id;
        this.title = title;
        this.destination = destination;
        this.startDate = startDate;
        this.endDate = endDate;
        this.description = description;
    }

    public long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDestination() {
        return destination;
    }

    public String getStartDate() {
        return startDate;
    }

    public String getEndDate() {
        return endDate;
    }

    public String getDescription() {
        return description;
    }

    public String getListLabel() {
        return title + " · " + destination + "\n" + startDate + " - " + endDate;
    }
}
