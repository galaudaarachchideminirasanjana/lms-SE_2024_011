package lms.service;

import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Member;
import lms.model.Loanable;
import lms.model.Reservable;


import java.util.Collections;
import java.util.ArrayList;
import java.util.List;
import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;

public class Library {
    private List<LibraryItem> items;
    private List<Member> members;


    public Library() {
        this.items = new ArrayList<>();
        this.members = new ArrayList<>();

    }

    public void addItem(LibraryItem item) {
        items.add(item);
    }

    public void addMember(Member member) {
        members.add(member);
    }


    public List<LibraryItem> getItems() {
        return items;
    }

    public List<Member> getMembers() {
        return members;
    }

    public void listItems(){
       // System.out.println("Items in the library");
        for(LibraryItem item:items){
            System.out.println(item);
        }
    }

    public void listMembers(){
       // System.out.println("registered members");
        for(Member member:members){
            System.out.println(member);
        }
    }

    public boolean hasItem(String id) {
        return items.stream().anyMatch(item -> item.getId().equals(id));
    }

    public void  printAllLateFees(int daysLate){

        //System.out.println("Late fees if " + daysLate + " day(s) late ");
        for (LibraryItem item : items) {
            System.out.println(item.getTitle() + " (" + item.getClass().getSimpleName() + "): " + item.calculateLateFee(daysLate));
        }
    }

    public void lend(Loanable thing, Member member) throws ItemNotAvailableException {
        thing.loan(member);
    }


    public void reserveIfPossible(LibraryItem item, Member member) {
        if (item instanceof Reservable) {
            Reservable reservableItem = (Reservable) item;
            reservableItem.reserve(member);
        } else {
          //  System.out.println(item.getTitle() + " cannot be reserved.");
        }
    }

    public void printMembersByActivity() {
        List<Member> sortedMembers = new ArrayList<>(members);
        Collections.sort(sortedMembers);
        for (Member m : sortedMembers) {
          //  System.out.println(m.getName() + " (" + m.getBorrowedCount() + " borrowed)");
        }
    }



        public void streamIfPossible(LibraryItem item) {
            if (item instanceof DVD) {
                DVD dvd = (DVD) item;
               // System.out.println("Streaming " + dvd.getTitle() + " (" + dvd.getDurationMinutes() + " min)..");
            } else {
               // System.out.println(item.getTitle() + "cant stream it isnt DVD");
            }
        }

    public Member findMember(String memberId) {
        for (Member m : members) {
            if (m.getMemberId().equals(memberId)) {
                return m;
            }
        }
        throw new MemberNotFoundException(memberId);
    }

    public LibraryItem findItem(String itemId) throws ItemNotAvailableException {
        for (LibraryItem item : items) {
            if (item.getId().equals(itemId)) {
                return item;
            }
        }
        throw new ItemNotAvailableException("No item with id '" + itemId + "'");
    }

    public void borrowItem(String itemId, String memberId) throws ItemNotAvailableException {
        Member member = findMember(memberId);
        LibraryItem item = findItem(itemId);
        item.loan(member);
    }

    public void returnItem(String itemId) throws ItemNotAvailableException {
        LibraryItem item = findItem(itemId);
        item.returnItem();
    }



    }