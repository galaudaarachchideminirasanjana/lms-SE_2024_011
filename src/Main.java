package lms;

import lms.model.Student;
import lms.model.Staff;

public class Main {
    public static void main(String[] args) {

        Student s = new Student("M001", "Nadeesha");
        System.out.println("Student Limit: " + s.getMaxBorrowLimit());


        Staff st = new Staff("M002", "Kasun Silva");
        System.out.println("Staff Limit: " + st.getMaxBorrowLimit());


        new Student("", "Test Name");
    }
}