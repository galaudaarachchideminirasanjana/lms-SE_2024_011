package lms;

import lms.model.*;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.Student;
import lms.model.Staff;
import lms.service.Library;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;

public class Main {
    public static void main(String[] args) {

        Library library = new Library();


        library.addItem(new Book("B001", "Clean Code", "Robert C. Martin"));
        library.addItem(new Book("B002", "Effective Java", "Joshua Bloch"));
        library.addItem(new DVD("D001", "Introduction to Algorithms", 120));


        library.addMember(new Student("M001", "Nadeesha Perera"));
        library.addMember(new Staff("M002", "Mr. Kasun Silva"));


        System.out.println("Items in the library");
        for (var item : library.getItems()) {
            System.out.println(item);
        }

        System.out.println("--- Registered members");
        for (var member : library.getMembers()) {
            System.out.println(member);
        }

        System.out.println("--- Late fees if 3 day(s) late ---");
        for (var item : library.getItems()) {
            System.out.println(item.getTitle() + ": " + item.calculateLateFee(3));
        }

        System.out.println("--- Testing Stream Function ---");
        DVD dvd = new DVD("D001", "Introduction to Algorithms", 120);
        Book book = new Book("B001", "Clean Code", "Robert C. Martin");
        library.streamIfPossible(dvd);
        library.streamIfPossible(book);

        try {
            new Book("B003", "", "Author Name");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected invalid book: " + e.getMessage());
        }

        System.out.println("--- Late fees if 3 day(s) late ---");
        library.printAllLateFees(3);

        System.out.println("--- Loans ---");
        try {
            library.lend(book, new Student("S001", "Nadeesha Perera"));
            library.lend(book, new Staff("ST001", "Mr. Kasun Silva"));
            library.lend(dvd, new Staff("ST001", "Mr. Kasun Silva"));
        } catch (lms.exception.ItemNotAvailableException e) {
            System.out.println("Cannot lend: " + e.getMessage());
        }

        System.out.println("--- Reservations ---");
        library.reserveIfPossible(book, new Staff("ST001", "Mr. Kasun Silva"));
        library.reserveIfPossible(dvd, new Staff("ST001", "Mr. Kasun Silva"));
        System.out.println("--- Loans ---");

        System.out.println("--- Members ranked by activity ---");
        library.printMembersByActivity();

        System.out.println("--- Exception Scenarios ---");
        attempt(library, "B001", "M001"); // normal borrow
        attempt(library, "B001", "M002"); // already on loan (ItemNotAvailableException)
        attempt(library, "X404", "M001"); // missing item (ItemNotAvailableException)
        attempt(library, "B002", "NOPE"); // unknown member (MemberNotFoundException)

        //LibraryItem item = new LibraryItem("X", "Y");  experiment 01 lab 03
    }

    private static void attempt(Library library, String itemId, String memberId) {
        try {
            library.borrowItem(itemId, memberId);
            System.out.println("OK: " + memberId + " borrowed " + itemId);
        } catch (ItemNotAvailableException e) {
            System.out.println("UNAVAILABLE: " + e.getMessage());
        } catch (MemberNotFoundException e) {
            System.out.println("UNKNOWN MEMBER [" + e.getMemberId() + "]: " + e.getMessage());
        } finally {
            System.out.println("  (attempt finished for " + itemId + " / " + memberId + ")");
        }
    }


    //LibraryItem item = d1;
//item.getDurationMinutes();

}