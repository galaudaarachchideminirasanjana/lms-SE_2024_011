package lms.service;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Book;
import lms.model.DVD;
import lms.model.LibraryItem;
import lms.model.Loanable;
import lms.model.Member;
import lms.model.Reservable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

public class Library {
    private final Repository<LibraryItem> items = new Repository<>(LibraryItem::getId);
    private final Repository<Member> members = new Repository<>(Member::getMemberId);

    public void addItem(LibraryItem item) {
        items.add(item);
    }

    public void addMember(Member member) {
        members.add(member);
    }

    public List<LibraryItem> getItems() {
        return items.findAll();
    }

    public List<Member> getMembers() {
        return members.findAll();
    }

    public void listItems() {
        items.findAll().forEach(System.out::println);
    }

    public void listMembers() {
        members.findAll().forEach(System.out::println);
    }

    public boolean hasItem(String id) {
        return items.exists(id);
    }

    public void printAllLateFees(int daysLate) {
        for (LibraryItem item : items.findAll()) {
            System.out.println(
                    item.getTitle() + " (" + item.getClass().getSimpleName() + "): "
                            + item.calculateLateFee(daysLate)
            );
        }
    }

    public void lend(Loanable thing, Member member) throws ItemNotAvailableException {
        thing.loan(member);
    }

    public void reserveIfPossible(LibraryItem item, Member member) {
        if (item instanceof Reservable reservableItem) {
            reservableItem.reserve(member);
        }
    }

    public void printMembersByActivity() {
        List<Member> sortedMembers = new ArrayList<>(members.findAll());
        sortedMembers.sort(Comparator.comparing(Member::getName, String.CASE_INSENSITIVE_ORDER));
        for (Member m : sortedMembers) {
            System.out.println(m.getName() + " (" + m.getBorrowedCount() + " borrowed)");
        }
    }

    public void streamIfPossible(LibraryItem item) {
        if (item instanceof DVD dvd) {
            System.out.println("Streaming " + dvd.getTitle() + " (" + dvd.getDurationMinutes() + " min)..");
        }
    }

    public Member findMember(String memberId) {
        return members.findById(memberId)
                .orElseThrow(() -> new MemberNotFoundException(memberId));
    }

    public LibraryItem findItem(String itemId) throws ItemNotAvailableException {
        return items.findById(itemId)
                .orElseThrow(() -> new ItemNotAvailableException("No item with id '" + itemId + "'"));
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

    public List<LibraryItem> search(String text) {
        if (text == null || text.isBlank()) {
            return items.findAll();
        }
        String q = text.trim().toLowerCase();
        return items.search(item -> {
            boolean matchesId = item.getId().toLowerCase().contains(q);
            boolean matchesTitle = item.getTitle().toLowerCase().contains(q);
            boolean matchesAuthor = item instanceof Book b
                    && b.getAuthor() != null
                    && b.getAuthor().toLowerCase().contains(q);
            return matchesId || matchesTitle || matchesAuthor;
        });
    }

    public Map<String, Long> loansPerMember() {
        return items.findAll().stream()
                .filter(item -> item.isBorrowed() && item.getBorrower() != null)
                .collect(Collectors.groupingBy(
                        item -> item.getBorrower().getName(),
                        TreeMap::new,
                        Collectors.counting()
                ));
    }

    public List<LibraryItem> availableItems() {
        return items.findAll().stream()
                .filter(item -> !item.isBorrowed())
                .sorted(Comparator.comparing(LibraryItem::getTitle, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }



    public List<String> borrowedBookTitlesSorted() {
        return items.findAll().stream()
                .filter(item -> item.isBorrowed() && item instanceof Book)
                .map(LibraryItem::getTitle)
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }
}