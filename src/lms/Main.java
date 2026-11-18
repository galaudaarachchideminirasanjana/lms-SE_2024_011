package lms;

import lms.model.*;
import lms.service.Library;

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

        /*Book b = new Book("B9", "Test", "Someone");
        LibraryItem same = b;
        library.addItem(b);
        library.addItem(same); */
    }
    //LibraryItem item = d1;
//item.getDurationMinutes();

}