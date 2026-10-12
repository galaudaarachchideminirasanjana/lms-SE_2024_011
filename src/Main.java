package lms;

import lms.model.Student;
import lms.model.Staff;

public class Main {
    public static void main(String[] args) {
        // 1. Student කෙනෙක් හදා සීමාව 3 ද බලමු
        Student s = new Student("M001", "Nadeesha");
        System.out.println("Student Limit: " + s.getMaxBorrowLimit()); // අපේක්ෂිත ප්‍රතිඵලය: 3

        // 2. Staff කෙනෙක් හදා සීමාව 10 ද බලමු
        Staff st = new Staff("M002", "Kasun Silva");
        System.out.println("Staff Limit: " + st.getMaxBorrowLimit()); // අපේක්ෂිත ප්‍රතිඵලය: 10

        // 3. වැලිඩේෂන් පරීක්ෂා කිරීම (හිස් අයිඩී එකක් දීම)
        new Student("", "Test Name"); // අපේක්ෂිත ප්‍රතිඵලය: IllegalArgumentException
    }
}