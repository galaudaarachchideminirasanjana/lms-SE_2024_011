package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;

import java.util.List;

public class LibraryController {
    private final Library library;

    public LibraryController(Library library) {
        this.library = library;
    }

    public void addItem(String type, String id, String title, String detail) {
        String cleanId = id == null ? "" : id.trim();
        String cleanTitle = title == null ? "" : title.trim();
        String cleanDetail = detail == null ? "" : detail.trim();

        if (cleanId.isEmpty() || cleanTitle.isEmpty()) {
            throw new IllegalArgumentException("ID and Title are required");
        }
        if (library.hasItem(cleanId)) {
            throw new IllegalArgumentException("Item ID already exists: " + cleanId);
        }

        LibraryItem item;
        switch (type) {
            case "Book" -> item = new Book(cleanId, cleanTitle, cleanDetail);
            case "DVD" -> item = new DVD(cleanId, cleanTitle, parseWholeNumber(cleanDetail));
            case "Magazine" -> item = new Magazine(cleanId, cleanTitle, parseWholeNumber(cleanDetail));
            default -> throw new IllegalArgumentException("Unknown item type: " + type);
        }

        library.addItem(item);
    }

    private int parseWholeNumber(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Duration must be a whole number");
        }
    }

    public void borrow(String itemId, String memberId) throws ItemNotAvailableException {
        library.borrowItem(itemId, memberId);
    }

    public void giveBack(String itemId) throws ItemNotAvailableException {
        library.returnItem(itemId);
    }

    public List<LibraryItem> getItems() {
        return library.getItems();
    }

    public List<Member> getMembers() {
        return library.getMembers();
    }
}