package lms.model;

public interface Reservable {
   // double calculateLatefee(int daysLate);
    void reserve(Member m);
    void cancelReservation();
    boolean isReserved();

}