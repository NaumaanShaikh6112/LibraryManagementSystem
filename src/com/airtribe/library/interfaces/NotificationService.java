package com.airtribe.library.interfaces;

import com.airtribe.library.model.Book;
import com.airtribe.library.model.Patron;
import com.airtribe.library.util.LoggerUtil;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

/**
 * Concrete observer that logs and records notifications when reserved books become available.
 */
public class NotificationService implements BookAvailabilityObserver {
    private static final Logger LOGGER = LoggerUtil.getLogger(NotificationService.class);
    private final List<String> sentNotifications = new ArrayList<>();

    @Override
    public void onBookAvailable(Book book, Patron patron) {
        String message = String.format("Notification to %s (%s): '%s' (ISBN %s) is now available for pickup.",
                patron.getName(), patron.getEmail(), book.getTitle(), book.getIsbn());
        sentNotifications.add(message);
        LOGGER.info(message);
    }

    public List<String> getSentNotifications() {
        return Collections.unmodifiableList(sentNotifications);
    }
}
