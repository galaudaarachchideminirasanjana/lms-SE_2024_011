package lms;

import lms.model.Book;
import lms.model.DVD;
import lms.model.Student;
import lms.model.Staff;
import lms.model.Library;

public class Main {
    public static void main(String[] args) {
        // 1. Library එකක් සෑදීම
        Library library = new Library();

        // 2. පොත් දෙකක් සහ DVD එකක් එකතු කිරීම
        library.addItem(new Book("B001", "Clean Code", "Robert C. Martin"));
        library.addItem(new Book("B002", "Effective Java", "Joshua Bloch"));
        library.addItem(new DVD("D001", "Introduction to Algorithms", 120));

        // 3. Student සහ Staff සාමාජිකයන් එකතු කිරීම
        library.addMember(new Student("M001", "Nadeesha Perera"));
        library.addMember(new Staff("M002", "Mr. Kasun Silva"));

        // 4. අයිතම, සාමාජිකයන් සහ ලේට් ෆීස් ප්‍රදර්ශනය කිරීම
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

        // 5. try/catch හරහා වැලිඩේෂන් පරීක්ෂා කිරීම
        try {
            new Book("B003", "", "Author Name");
        } catch (IllegalArgumentException e) {
            System.out.println("Rejected invalid book: " + e.getMessage());
        }
    }
}