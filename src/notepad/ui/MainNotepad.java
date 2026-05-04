package notepad.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import notepad.dao.NoteDAO;
import notepad.model.Note;
import notepad.report.NoteReport;

public class MainNotepad extends JFrame {
    private JTextArea textArea;
    private JTextField txtTitle;
    private JButton btnSave, btnDelete, btnClear, btnSearch, btnReport;
    private JTable notesTable;
    private DefaultTableModel tableModel;
    private int userId;
    private String username;
    private NoteDAO noteDAO;
    private int currentNoteId = -1;

    public MainNotepad(int userId, String username) {
        this.userId = userId;
        this.username = username;
        this.noteDAO = new NoteDAO();
        setTitle("Notepad - Welcome " + username);
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
        loadNotesTable();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Top Panel: Title and buttons
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel titlePanel = new JPanel(new BorderLayout(5, 0));
        titlePanel.add(new JLabel("Title:"), BorderLayout.WEST);
        txtTitle = new JTextField();
        txtTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titlePanel.add(txtTitle, BorderLayout.CENTER);
        topPanel.add(titlePanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnSave = new JButton("💾 Save");
        btnDelete = new JButton("🗑 Delete");
        btnClear = new JButton("✏️ Clear");
        btnSearch = new JButton("🔍 Search");
        btnReport = new JButton("📄 Generate Report");

        styleButton(btnSave, new Color(33, 150, 243));
        styleButton(btnDelete, new Color(244, 67, 54));
        styleButton(btnClear, new Color(255, 152, 0));
        styleButton(btnSearch, new Color(156, 39, 176));
        styleButton(btnReport, new Color(76, 175, 80));

        buttonPanel.add(btnSave);
        buttonPanel.add(btnDelete);
        buttonPanel.add(btnClear);
        buttonPanel.add(btnSearch);
        buttonPanel.add(btnReport);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        // Center: Text Area
        textArea = new JTextArea();
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Editor"));
        add(scrollPane, BorderLayout.CENTER);

        // Bottom: Notes Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Title", "Date"}, 0);
        notesTable = new JTable(tableModel);
        notesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        notesTable.getTableHeader().setReorderingAllowed(false);
        notesTable.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                int row = notesTable.getSelectedRow();
                if (row >= 0) {
                    int noteId = (int) tableModel.getValueAt(row, 0);
                    loadNoteContent(noteId);
                }
            }
        });
        JScrollPane tableScroll = new JScrollPane(notesTable);
        tableScroll.setBorder(BorderFactory.createTitledBorder("My Notes"));
        tableScroll.setPreferredSize(new Dimension(1000, 200));
        add(tableScroll, BorderLayout.SOUTH);

        // Event Handlers
        btnSave.addActionListener(e -> saveOrUpdateNote());
        btnDelete.addActionListener(e -> deleteNote());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> searchNotes());
        btnReport.addActionListener(e -> NoteReport.generateReport(userId, username));
    }

    private void styleButton(JButton btn, Color bgColor) {
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
    }

    private void loadNotesTable() {
        tableModel.setRowCount(0);
        List<Note> notes = noteDAO.getNotesByUser(userId);
        for (Note note : notes) {
            tableModel.addRow(new Object[]{
                note.getId(),
                note.getTitle(),
                note.getCreatedDate() != null ? note.getCreatedDate().toString() : ""
            });
        }
    }

    private void loadNoteContent(int noteId) {
        Note note = noteDAO.getNoteById(noteId);
        if (note != null) {
            txtTitle.setText(note.getTitle());
            textArea.setText(note.getContent());
            currentNoteId = note.getId();
        }
    }

    private void saveOrUpdateNote() {
        String title = txtTitle.getText().trim();
        String content = textArea.getText();

        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a title");
            return;
        }

        boolean success;
        if (currentNoteId == -1) {
            success = noteDAO.addNote(userId, title, content);
        } else {
            success = noteDAO.updateNote(currentNoteId, title, content);
        }

        if (success) {
            JOptionPane.showMessageDialog(this, "Note saved successfully!");
            clearForm();
            loadNotesTable();
        } else {
            JOptionPane.showMessageDialog(this, "Error saving note");
        }
    }

    private void deleteNote() {
        if (currentNoteId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a note to delete");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this note?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            if (noteDAO.deleteNote(currentNoteId)) {
                JOptionPane.showMessageDialog(this, "Note deleted");
                clearForm();
                loadNotesTable();
            } else {
                JOptionPane.showMessageDialog(this, "Error deleting note");
            }
        }
    }

    private void clearForm() {
        txtTitle.setText("");
        textArea.setText("");
        currentNoteId = -1;
        txtTitle.requestFocus();
    }

    private void searchNotes() {
        String keyword = JOptionPane.showInputDialog(this, "Enter search keyword (title or content):");
        if (keyword != null && !keyword.trim().isEmpty()) {
            List<Note> results = noteDAO.searchNotes(userId, keyword);
            tableModel.setRowCount(0);
            for (Note note : results) {
                tableModel.addRow(new Object[]{note.getId(), note.getTitle(), note.getCreatedDate()});
            }
            if (results.isEmpty()) {
                JOptionPane.showMessageDialog(this, "No notes found for: " + keyword);
            }
        } else if (keyword != null) {
            loadNotesTable(); // Reload all if empty search
        }
    }
}