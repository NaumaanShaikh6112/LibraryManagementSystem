package com.airtribe.library.model;

/**
 * Represents a book in the library catalog with copy tracking and status.
 */
public class Book {
    private final String isbn;
    private String title;
    private String author;
    private int publicationYear;
    private String genre;
    private int totalCopies;
    private int availableCopies;
    private BookStatus status;

    public Book(String isbn, String title, String author, int publicationYear, String genre, int totalCopies) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.publicationYear = publicationYear;
        this.genre = genre;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
        this.status = totalCopies > 0 ? BookStatus.AVAILABLE : BookStatus.BORROWED;
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public int getPublicationYear() {
        return publicationYear;
    }

    public void setPublicationYear(int publicationYear) {
        this.publicationYear = publicationYear;
    }

    public String getGenre() {
        return genre;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public void setTotalCopies(int totalCopies) {
        int diff = totalCopies - this.totalCopies;
        this.totalCopies = totalCopies;
        this.availableCopies = Math.max(0, this.availableCopies + diff);
        refreshStatus();
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public BookStatus getStatus() {
        return status;
    }

    public void setStatus(BookStatus status) {
        this.status = status;
    }

    public boolean isAvailable() {
        return availableCopies > 0;
    }

    public void decrementAvailableCopy() {
        if (availableCopies > 0) {
            availableCopies--;
        }
        refreshStatus();
    }

    public void incrementAvailableCopy() {
        if (availableCopies < totalCopies) {
            availableCopies++;
        }
        refreshStatus();
    }

    private void refreshStatus() {
        if (availableCopies > 0) {
            this.status = BookStatus.AVAILABLE;
        } else if (this.status != BookStatus.RESERVED) {
            this.status = BookStatus.BORROWED;
        }
    }

    @Override
    public String toString() {
        return String.format("Book[isbn=%s, title='%s', author='%s', year=%d, genre='%s', available=%d/%d, status=%s]",
                isbn, title, author, publicationYear, genre, availableCopies, totalCopies, status);
    }
}
