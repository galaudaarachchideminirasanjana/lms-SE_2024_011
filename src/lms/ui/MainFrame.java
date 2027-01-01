package lms.ui;

import lms.exception.ItemNotAvailableException;
import lms.exception.MemberNotFoundException;
import lms.model.Member;
import lms.service.LibraryController;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;

public class MainFrame extends JFrame {
    private final LibraryController controller;
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel statusLabel;

    private final JComboBox<String> typeCombo;
    private final JTextField idField;
    private final JTextField titleField;
    private final JTextField detailField;
    private final JComboBox<String> memberCombo;

    private final JTextField searchField;
    private final JButton searchButton;
    private final JButton reportButton;

    public MainFrame(LibraryController controller) {
        this.controller = controller;

        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 460);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        // NORTH: Heading + Search bar
        JLabel heading = new JLabel("Library Management System", SwingConstants.CENTER);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 20f));
        heading.setBorder(new EmptyBorder(10, 10, 4, 10));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
        searchField = new JTextField(18);
        searchButton = new JButton("Search");
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(heading, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // WEST: Form wrapped in BorderLayout.NORTH so it stays compact
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 6, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("New item"));

        typeCombo = new JComboBox<>(new String[]{"Book", "DVD", "Magazine"});
        idField = new JTextField();
        titleField = new JTextField();
        detailField = new JTextField();
        JButton addButton = new JButton("Add Item");

        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeCombo);
        formPanel.add(new JLabel("ID:"));
        formPanel.add(idField);
        formPanel.add(new JLabel("Title:"));
        formPanel.add(titleField);
        formPanel.add(new JLabel("Detail:"));
        formPanel.add(detailField);
        formPanel.add(new JLabel());
        formPanel.add(addButton);

        JPanel westWrapper = new JPanel(new BorderLayout());
        westWrapper.setBorder(new EmptyBorder(0, 8, 0, 4));
        westWrapper.add(formPanel, BorderLayout.NORTH);
        add(westWrapper, BorderLayout.WEST);

        // CENTER: Table
        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Title", "Type", "Detail", "Status"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(new EmptyBorder(0, 4, 0, 8));
        add(scrollPane, BorderLayout.CENTER);

        // SOUTH: Status (WEST) + Member picker, Borrow/Return & Loan Report (EAST)
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.setBorder(new EmptyBorder(4, 10, 8, 10));

        statusLabel = new JLabel("Ready");
        southPanel.add(statusLabel, BorderLayout.WEST);

        memberCombo = new JComboBox<>();
        for (Member member : controller.getMembers()) {
            memberCombo.addItem(member.getMemberId() + " - " + member.getName());
        }

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton borrowButton = new JButton("Borrow");
        JButton returnButton = new JButton("Return");
        reportButton = new JButton("Loan Report");

        buttonPanel.add(new JLabel("Member:"));
        buttonPanel.add(memberCombo);
        buttonPanel.add(borrowButton);
        buttonPanel.add(returnButton);
        buttonPanel.add(reportButton);
        southPanel.add(buttonPanel, BorderLayout.EAST);

        add(southPanel, BorderLayout.SOUTH);

        // Event listeners
        addButton.addActionListener(e -> onAdd());
        borrowButton.addActionListener(e -> onBorrow());
        returnButton.addActionListener(e -> onReturn());
        searchButton.addActionListener(e -> onSearch());
        searchField.addActionListener(e -> onSearch());
        reportButton.addActionListener(e -> JOptionPane.showMessageDialog(
                this,
                controller.loanReport(),
                "Loan Report",
                JOptionPane.INFORMATION_MESSAGE
        ));

        refreshTable();
    }

    private void onSearch() {
        refreshTable(controller.search(searchField.getText()));
    }

    private void onAdd() {
        String type = (String) typeCombo.getSelectedItem();
        String id = idField.getText();
        String title = titleField.getText();
        String detail = detailField.getText();

        try {
            controller.addItem(type, id, title, detail);
            idField.setText("");
            titleField.setText("");
            detailField.setText("");
            onSearch();
            statusLabel.setText("Added " + id.trim());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Invalid input",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void onBorrow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item from the table.",
                    "No selection",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String itemId = tableModel.getValueAt(row, 0).toString();
        String selectedMember = (String) memberCombo.getSelectedItem();
        String memberId = selectedMember == null ? "" : selectedMember.split(" - ")[0].trim();

        try {
            controller.borrow(itemId, memberId);
            onSearch();
            statusLabel.setText(itemId + " borrowed by " + memberId);
        } catch (ItemNotAvailableException | MemberNotFoundException ex) {
            statusLabel.setText("Cannot borrow: " + ex.getMessage());
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Borrow failed",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void onReturn() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an item from the table.",
                    "No selection",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String itemId = tableModel.getValueAt(row, 0).toString();

        try {
            controller.giveBack(itemId);
            onSearch();
            statusLabel.setText("Returned " + itemId);
        } catch (ItemNotAvailableException | MemberNotFoundException ex) {
            statusLabel.setText("Cannot return: " + ex.getMessage());
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Return failed",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }

    public void refreshTable() {
        refreshTable(controller.getTableRows());
    }

    public void refreshTable(List<LibraryController.ItemRow> rows) {
        tableModel.setRowCount(0);
        for (LibraryController.ItemRow row : rows) {
            tableModel.addRow(new Object[]{
                    row.id(),
                    row.title(),
                    row.type(),
                    row.detail(),
                    row.status()
            });
        }
    }
}