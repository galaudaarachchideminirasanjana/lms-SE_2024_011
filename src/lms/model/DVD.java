package lms.model;

public class DVD extends LibraryItem {
    private int durationMinutes;

    // කන්ස්ට්‍රක්ටරය
    public DVD(String id, String title, int durationMinutes) {
        super(id, title);       // පාපන්තියේ කන්ස්ට්‍රක්ටරය ඇඳීම
        this.durationMinutes = durationMinutes;
    }

    // Getter
    public int getDurationMinutes() {
        return durationMinutes;
    }

    // දඩ මුදල ගණනය කිරීම වෙනස් කිරීම (Override කිරීම)
    @Override
    public double calculateLateFee(int daysLate) {
        // DVD සඳහා දවසකට 25.0 බැගින් අය කෙරේ
        return daysLate * 25.0;
    }
}