package assignment2.tickets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Domain model representing a Railway e-Ticket with structured metadata
 * and a list of dynamic ticket key-value fields.
 */
public class Ticket {
    private final String pnr;
    private final String trainNo;
    private final String trainName;
    private final String journeyDate;
    private final List<String> fields;

    public Ticket(String pnr, String trainNo, String trainName, String journeyDate, List<String> fields) {
        if (pnr == null || pnr.isBlank()) {
            throw new IllegalArgumentException("PNR cannot be null or empty");
        }
        this.pnr = pnr;
        this.trainNo = Objects.requireNonNullElse(trainNo, "UNKNOWN");
        this.trainName = Objects.requireNonNullElse(trainName, "EXPRESS");
        this.journeyDate = Objects.requireNonNullElse(journeyDate, "2026-11-15");
        this.fields = fields != null ? new ArrayList<>(fields) : new ArrayList<>();
    }

    public String getPnr() {
        return pnr;
    }

    public String getTrainNo() {
        return trainNo;
    }

    public String getTrainName() {
        return trainName;
    }

    public String getJourneyDate() {
        return journeyDate;
    }

    public List<String> getFields() {
        return Collections.unmodifiableList(fields);
    }

    /**
     * Factory to generate a synthetic ticket with N custom fields (e.g. passenger details, stops, fares).
     */
    public static Ticket generateSynthetic(String pnr, int fieldCount) {
        List<String> list = new ArrayList<>(fieldCount);
        list.add("PNR: " + pnr);
        list.add("TRAIN: 12626 - KERALA EXPRESS");
        list.add("FROM: NDLS (NEW DELHI) TO: TVC (TRIVANDRUM)");
        list.add("DATE: 2026-11-20 | CLASS: 3A | QUOTA: GENERAL");
        list.add("BASE FARE: INR 2150.00 | GST: INR 107.50 | TOTAL: INR 2257.50");

        for (int i = 5; i < fieldCount; i++) {
            list.add("FIELD_" + i + ": Passenger_" + (i - 4) + " | Berth: B" + ((i % 6) + 1) + " | Status: CONFIRMED");
        }
        return new Ticket(pnr, "12626", "KERALA EXPRESS", "2026-11-20", list);
    }
}
