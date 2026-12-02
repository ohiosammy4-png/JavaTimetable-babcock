
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class TimetableSystem extends JFrame {

    private JTable table;
    private DefaultTableModel model;

    private JTextField courseField;
    private JTextField lecturerField;
    private JTextField venueField;
    private JTextField searchField;

    private JComboBox<String> dayBox;
    private JComboBox<String> startBox;
    private JComboBox<String> endBox;

    private JLabel totalCourses;
    private JLabel totalLecturers;
    private JLabel totalVenues;

    private final String[] days = {
        "Monday", "Tuesday", "Wednesday",
        "Thursday", "Friday"
    };

    private final String[] times = {
        "08:00", "09:00", "10:00", "11:00",
        "12:00", "13:00", "14:00", "15:00",
        "16:00", "17:00", "18:00"
    };

    public TimetableSystem() {

        setTitle("University Timetable Management System");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // TABLE MODEL

        model = new DefaultTableModel(
            new String[]{
                "Course", "Lecturer", "Venue",
                "Day", "Start Time", "End Time"
            }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 14)
        );

        // HEADER

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(25, 45, 80));
        header.setBorder(BorderFactory.createEmptyBorder(
            20, 20, 20, 20
        ));

        JLabel title = new JLabel(
            "UNIVERSITY TIMETABLE MANAGEMENT SYSTEM"
        );

        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        header.add(title, BorderLayout.WEST);

        // STATISTICS PANEL

        JPanel stats = new JPanel(new GridLayout(1, 3, 15, 0));
        stats.setBorder(BorderFactory.createEmptyBorder(
            15, 15, 15, 15
        ));

        totalCourses = new JLabel("Total Courses: 0");
        totalLecturers = new JLabel("Lecturers: 0");
        totalVenues = new JLabel("Venues: 0");

        stats.add(totalCourses);
        stats.add(totalLecturers);
        stats.add(totalVenues);

        // INPUT PANEL

        JPanel inputPanel = new JPanel(
            new GridLayout(0, 2, 10, 10)
        );

        inputPanel.setBorder(
            BorderFactory.createTitledBorder(
                "Course Information"
            )
        );

        courseField = new JTextField();
        lecturerField = new JTextField();
        venueField = new JTextField();

        dayBox = new JComboBox<>(days);
        startBox = new JComboBox<>(times);
        endBox = new JComboBox<>(times);

        inputPanel.add(new JLabel("Course Code:"));
        inputPanel.add(courseField);

        inputPanel.add(new JLabel("Lecturer:"));
        inputPanel.add(lecturerField);

        inputPanel.add(new JLabel("Venue:"));
        inputPanel.add(venueField);

        inputPanel.add(new JLabel("Day:"));
        inputPanel.add(dayBox);

        inputPanel.add(new JLabel("Start Time:"));
        inputPanel.add(startBox);

        inputPanel.add(new JLabel("End Time:"));
        inputPanel.add(endBox);

        // BUTTONS

        JButton addButton = new JButton("Add Course");
        JButton editButton = new JButton("Edit Course");
        JButton deleteButton = new JButton("Delete Course");
        JButton generateButton = new JButton("Generate Sample");
        JButton exportButton = new JButton("Export CSV");
        JButton clearButton = new JButton("Clear Fields");

        addButton.addActionListener(e -> addCourse());
        editButton.addActionListener(e -> editCourse());
        deleteButton.addActionListener(e -> deleteCourse());
        generateButton.addActionListener(e -> generateTimetable());
        exportButton.addActionListener(e -> exportTimetable());
        clearButton.addActionListener(e -> clearFields());

        JPanel buttons = new JPanel(new GridLayout(0, 2, 8, 8));

        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(generateButton);
        buttons.add(exportButton);
        buttons.add(clearButton);

        // SEARCH PANEL

        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));

        searchField = new JTextField();
        JButton searchButton = new JButton("Search");
        JButton resetButton = new JButton("Show All");

        searchPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);

        JPanel searchButtons = new JPanel();
        searchButtons.add(searchButton);
        searchButtons.add(resetButton);

        searchPanel.add(searchButtons, BorderLayout.EAST);

        searchButton.addActionListener(e -> searchCourse());
        resetButton.addActionListener(e -> {
            searchField.setText("");
            refreshTable();
        });

        // LEFT PANEL

        JPanel leftPanel = new JPanel(new BorderLayout(10, 10));
        leftPanel.setPreferredSize(new Dimension(350, 0));
        leftPanel.setBorder(BorderFactory.createEmptyBorder(
            10, 10, 10, 10
        ));

        leftPanel.add(inputPanel, BorderLayout.NORTH);
        leftPanel.add(buttons, BorderLayout.CENTER);

        // CENTER PANEL

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(
            10, 10, 10, 10
        ));

        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);

        // MAIN CONTENT

        JPanel mainPanel = new JPanel(new BorderLayout());

        mainPanel.add(leftPanel, BorderLayout.WEST);
        mainPanel.add(centerPanel, BorderLayout.CENTER);

        JPanel topPanel = new JPanel(new BorderLayout());

        topPanel.add(header, BorderLayout.NORTH);
        topPanel.add(stats, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);

        updateStatistics();

        setVisible(true);
    }

    // ADD COURSE

    private void addCourse() {

        String course = courseField.getText().trim();
        String lecturer = lecturerField.getText().trim();
        String venue = venueField.getText().trim();

        String day = (String) dayBox.getSelectedItem();
        String start = (String) startBox.getSelectedItem();
        String end = (String) endBox.getSelectedItem();

        if (course.isEmpty() || lecturer.isEmpty()
                || venue.isEmpty()) {

            showMessage("Please complete all course fields.");
            return;
        }

        if (toMinutes(start) >= toMinutes(end)) {
            showMessage("End time must be after start time.");
            return;
        }

        if (hasConflict(lecturer, venue, day, start, end, -1)) {
            showMessage(
                "Scheduling conflict detected!\n" +
                "Check the lecturer's schedule and venue availability."
            );
            return;
        }

        if (courseExists(course, -1)) {
            showMessage("This course already exists.");
            return;
        }

        model.addRow(new Object[]{
            course, lecturer, venue, day, start, end
        });

        clearFields();
        updateStatistics();

        showMessage("Course added successfully!");
    }

    // CHECK SCHEDULING CONFLICTS

    private boolean hasConflict(
            String lecturer, String venue,
            String day, String start, String end,
            int excludedRow) {

        int newStart = toMinutes(start);
        int newEnd = toMinutes(end);

        for (int i = 0; i < model.getRowCount(); i++) {

            if (i == excludedRow) continue;

            String existingLecturer =
                model.getValueAt(i, 1).toString();

            String existingVenue =
                model.getValueAt(i, 2).toString();

            String existingDay =
                model.getValueAt(i, 3).toString();

            int existingStart = toMinutes(
                model.getValueAt(i, 4).toString()
            );

            int existingEnd = toMinutes(
                model.getValueAt(i, 5).toString()
            );

            boolean sameTime =
                newStart < existingEnd &&
                newEnd > existingStart;

            if (day.equals(existingDay) && sameTime) {

                if (lecturer.equalsIgnoreCase(existingLecturer)
                        || venue.equalsIgnoreCase(existingVenue)) {
                    return true;
                }
            }
        }

        return false;
    }

    private int toMinutes(String time) {

        String[] parts = time.split(":");

        return Integer.parseInt(parts[0]) * 60
                + Integer.parseInt(parts[1]);
    }

    // CHECK DUPLICATE COURSES

    private boolean courseExists(String course, int excludedRow) {

        for (int i = 0; i < model.getRowCount(); i++) {

            if (i == excludedRow) continue;

            if (model.getValueAt(i, 0).toString()
                    .equalsIgnoreCase(course)) {
                return true;
            }
        }

        return false;
    }

    // DELETE COURSE

    private void deleteCourse() {

        int row = table.getSelectedRow();

        if (row == -1) {
            showMessage("Select a course to delete.");
            return;
        }

        row = table.convertRowIndexToModel(row);

        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this course?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );

        if (confirm == JOptionPane.YES_OPTION) {

            model.removeRow(row);
            updateStatistics();
        }
    }

    // EDIT COURSE

    private void editCourse() {

        int row = table.getSelectedRow();

        if (row == -1) {
            showMessage("Select a course to edit.");
            return;
        }

        row = table.convertRowIndexToModel(row);

        String course = courseField.getText().trim();
        String lecturer = lecturerField.getText().trim();
        String venue = venueField.getText().trim();

        if (course.isEmpty() || lecturer.isEmpty()
                || venue.isEmpty()) {
            showMessage("Enter the updated course information.");
            return;
        }

        String day = (String) dayBox.getSelectedItem();
        String start = (String) startBox.getSelectedItem();
        String end = (String) endBox.getSelectedItem();

        if (toMinutes(start) >= toMinutes(end)) {
            showMessage("Invalid time selection.");
            return;
        }

        if (courseExists(course, row)) {
            showMessage("Another course already uses this code.");
            return;
        }

        if (hasConflict(lecturer, venue, day, start, end, row)) {
            showMessage("Scheduling conflict detected.");
            return;
        }

        model.setValueAt(course, row, 0);
        model.setValueAt(lecturer, row, 1);
        model.setValueAt(venue, row, 2);
        model.setValueAt(day, row, 3);
        model.setValueAt(start, row, 4);
        model.setValueAt(end, row, 5);

        clearFields();
        updateStatistics();

        showMessage("Course updated successfully!");
    }

    // SEARCH COURSES

    private void searchCourse() {

        String search = searchField.getText()
                .trim().toLowerCase();

        model.setRowCount(0);

        // Search directly from saved records is handled
        // by the original data snapshot in this method.
        // This method is replaced by filtering below.
        refreshTable(search);
    }

    private java.util.List<Object[]> records =
            new java.util.ArrayList<>();

    private void refreshTable() {
        refreshTable("");
    }

    private void refreshTable(String search) {

        // Synchronize stored records when the table changes.
        if (search.isEmpty()) {
            records.clear();

            // This is intentionally handled by table data.
            // Existing records are maintained separately below.
            for (int i = 0; i < model.getRowCount(); i++) {
                records.add(getRow(i));
            }
        }

        model.setRowCount(0);

        for (Object[] record : records) {

            boolean matches = false;

            for (Object value : record) {
                if (value.toString().toLowerCase()
                        .contains(search)) {
                    matches = true;
                }
            }

            if (matches) model.addRow(record);
        }
    }

    private Object[] getRow(int row) {

        Object[] data = new Object[model.getColumnCount()];

        for (int i = 0; i < data.length; i++) {
            data[i] = model.getValueAt(row, i);
        }

        return data;
    }

    // GENERATE SAMPLE TIMETABLE

    private void generateTimetable() {

        model.setRowCount(0);
        records.clear();

        Object[][] sample = {

            {"CSC101", "Dr. John", "Room A",
                "Monday", "08:00", "10:00"},

            {"CSC102", "Dr. James", "Room B",
                "Tuesday", "10:00", "12:00"},

            {"CSC103", "Dr. Peter", "Lab 1",
                "Wednesday", "12:00", "14:00"},

            {"CSC104", "Dr. Grace", "Room C",
                "Thursday", "14:00", "16:00"},

            {"CSC105", "Dr. Mary", "Room D",
                "Friday", "16:00", "18:00"}
        };

        for (Object[] row : sample) {
            records.add(row);
            model.addRow(row);
        }

        updateStatistics();

        showMessage("Sample timetable generated!");
    }

    // EXPORT TIMETABLE

    private void exportTimetable() {

        JFileChooser chooser = new JFileChooser();

        chooser.setSelectedFile(
            new java.io.File("Timetable.csv")
        );

        if (chooser.showSaveDialog(this)
                != JFileChooser.APPROVE_OPTION) {
            return;
        }

        try (FileWriter writer = new FileWriter(
                chooser.getSelectedFile())) {

            writer.write(
                "Course,Lecturer,Venue,Day,Start Time,End Time\n"
            );

            for (int i = 0; i < table.getRowCount(); i++) {

                for (int j = 0; j < table.getColumnCount(); j++) {

                    String value = table.getValueAt(i, j)
                            .toString().replace("\"", "\"\"");

                    writer.write("\"" + value + "\"");

                    if (j < table.getColumnCount() - 1) {
                        writer.write(",");
                    }
                }

                writer.write("\n");
            }

            showMessage("Timetable exported successfully!");

        } catch (IOException ex) {

            showMessage("Error exporting timetable: "
                    + ex.getMessage());
        }
    }

    // UPDATE STATISTICS

    private void updateStatistics() {

        Set<String> lecturers = new HashSet<>();
        Set<String> venues = new HashSet<>();

        for (int i = 0; i < model.getRowCount(); i++) {

            lecturers.add(model.getValueAt(i, 1).toString());
            venues.add(model.getValueAt(i, 2).toString());
        }

        totalCourses.setText(
            "Total Courses: " + model.getRowCount()
        );

        totalLecturers.setText(
            "Lecturers: " + lecturers.size()
        );

        totalVenues.setText(
            "Venues: " + venues.size()
        );
    }

    // CLEAR INPUT FIELDS

    private void clearFields() {

        courseField.setText("");
        lecturerField.setText("");
        venueField.setText("");

        table.clearSelection();
    }

    private void showMessage(String message) {

        JOptionPane.showMessageDialog(this, message);
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() ->
            new TimetableSystem()
        );
    }
}
