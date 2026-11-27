package lms;

import lms.model.*;
import lms.model.Book;
import lms.model.DVD;
import lms.model.Magazine;
import lms.model.Student;
import lms.model.Staff;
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

        System.out.println("--- Late fees if 3 day(s) late ---");
        library.printAllLateFees(3);


        System.out.println("--- Loans ---");
        library.lend(book, new Student("S001", "Nadeesha Perera"));
        library.lend(book, new Staff("ST001", "Mr. Kasun Silva"));
        library.lend(dvd, new Staff("ST001", "Mr. Kasun Silva"));

        System.out.println("--- Reservations ---");
        library.reserveIfPossible(book, new Staff("ST001", "Mr. Kasun Silva"));
        library.reserveIfPossible(dvd, new Staff("ST001", "Mr. Kasun Silva"));
        System.out.println("--- Loans ---");

        System.out.println("--- Members ranked by activity ---");
        library.printMembersByActivity();


        //LibraryItem item = new LibraryItem("X", "Y");  experiment 01 lab 03
    }
    //LibraryItem item = d1;
//item.getDurationMinutes();

}