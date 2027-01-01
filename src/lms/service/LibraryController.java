package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Magazine;
import lms.model.Member;
import java.util.Map;

import java.util.ArrayList;
import java.util.List;

public class LibraryController {
    private final Library library;

    public record ItemRow(String id, String title, String type, String detail, String status) {}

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


    public String loanReport() {
        Map<String, Long> counts = library.loansPerMember();
        int availableCount = library.availableItems().size();

        StringBuilder sb = new StringBuilder("Items currently on loan:\n");
        if (counts.isEmpty()) {
            sb.append("  (none)\n");
        } else {
            counts.forEach((name, count) ->
                    sb.append("  ").append(name).append(": ").append(count).append("\n"));
        }
        sb.append("\nAvailable: ").append(availableCount);

        List<String> borrowedBooks = library.borrowedBookTitlesSorted();
        if (!borrowedBooks.isEmpty()) {
            sb.append("\nBorrowed books: ").append(String.join(", ", borrowedBooks));
        }

        return sb.toString();

    }


    public List<ItemRow> getTableRows() {
        return toItemRows(library.getItems());
    }

    public List<ItemRow> search(String text) {
        if (text == null || text.isBlank()) {
            return getTableRows();
        }
        return toItemRows(library.search(text));
    }



    private List<ItemRow> toItemRows(List<LibraryItem> sourceItems) {
        List<ItemRow> rows = new ArrayList<>();
        for (LibraryItem item : library.getItems()) {
            String type;
            String detail;
            if (item instanceof Book b) {
                type = "Book";
                detail = b.getAuthor();
            } else if (item instanceof DVD d) {
                type = "DVD";
                detail = d.getDurationMinutes() + " min";
            } else if (item instanceof Magazine m) {
                type = "Magazine";
                detail = "Issue " + m.getIssueNumber();
            } else {
                type = item.getClass().getSimpleName();
                detail = "";
            }

            String status = "Available";
            if (item.isBorrowed()) {
                Member borrower = item.getBorrower();
                status = borrower != null ? "On loan: " + borrower.getName() : "Borrowed";
            }

            rows.add(new ItemRow(item.getId(), item.getTitle(), type, detail, status));
        }
        return rows;
    }
}