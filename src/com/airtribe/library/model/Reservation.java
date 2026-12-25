package com.airtribe.library.model;

import java.time.LocalDateTime;

/**
 * Represents a patron's reservation for an unavailable book.
 */
public class Reservation {
    private final String reservationId;
    private final String bookIsbn;
    private final String patronId;
    private final LocalDateTime timestamp;
    private boolean active;

    public Reservation(String reservationId, String bookIsbn, String patronId, LocalDateTime timestamp) {
        this.reservationId = reservationId;
        this.bookIsbn = bookIsbn;
        this.patronId = patronId;
        this.timestamp = timestamp;
        this.active = true;
    }

    public String getReservationId() {
        return reservationId;
    }

    public String getBookIsbn() {
        return bookIsbn;
    }

    public String getPatronId() {
        return patronId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        this.active = false;
    }

    @Override
    public String toString() {
        return String.format("Reservation[id=%s, isbn=%s, patron=%s, active=%s]",
                reservationId, bookIsbn, patronId, active);
    }
}
