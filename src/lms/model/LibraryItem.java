package lms.model;

import lms.exception.ItemNotAvailableException;



public abstract class LibraryItem implements Loanable {
    private String id;
    private String title;
    private boolean isBorrowed;
    private Member borrower;

    public LibraryItem(String id, String title) {
        setId(id);
        setTitle(title);
        this.isBorrowed = false;
    }
    public Member getBorrower() {
        return borrower;
    }

    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public boolean isBorrowed() {
        return isBorrowed;
    }

    public void setId(String id) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Id cannot be blank");
        }
        this.id = id;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Title cannot be blank");
        }
        this.title = title;
    }

    public void borrowItem() {

        this.isBorrowed = true;
    }

  /*  public void returnItem() {
        this.isBorrowed = false;
    }*/


    public abstract double calculateLateFee(int daysLate);

    //  return daysLate * 10.0;


    @Override
    public String toString() {

        return getClass().getSimpleName() +
                "(id='" + id + "', title='" + title + "', borrowed=" + isBorrowed + ")";
    }


    @Override
    public void loan(Member member) throws ItemNotAvailableException {
        if (isBorrowed || this.borrower != null) {
            throw new ItemNotAvailableException(title + " is already on loan.");
        }
        if (member.getBorrowedCount() >= member.getMaxBorrowLimit()) {
            throw new ItemNotAvailableException(
                    member.getName() + " has reached the limit of " + member.getMaxBorrowLimit() + " items."
            );
        }
        this.isBorrowed = true;
        this.borrower = member;
        member.incrementBorrowedCount();
       // System.out.println(title + " loaned to " + member.getName());
    }

    @Override
    public void returnItem() throws ItemNotAvailableException {
        if (!isBorrowed && this.borrower == null) {
            throw new ItemNotAvailableException(title + " is not on loan.");
        }
        if (this.borrower != null) {
            this.borrower.decrementBorrowedCount();
            this.borrower = null;
        }
        this.isBorrowed = false;
        //System.out.println(title + " returned.");
    }

}