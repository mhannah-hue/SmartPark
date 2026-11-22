import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class Dashboardd extends JFrame {

    private final Color NAVY = new Color(22, 36, 58);
    private final Color BLUE = new Color(39, 91, 150);
    private final Color TEAL = new Color(28, 153, 143);
    private final Color BG = new Color(244, 247, 251);
    private final Color TEXT = new Color(45, 55, 72);

    private JLabel totalLabel;
    private JLabel availableLabel;
    private JLabel occupiedLabel;
    private JLabel vehicleLabel;
    private JPanel slotPanel;
    private DefaultTableModel tableModel;

    private final boolean[] occupied = new boolean[20];

    public Dashboard() {
        this("Parking Personnel");
    }

    public Dashboard(String personnelName) {
        setTitle("Smart Parking Management System");
        setSize(1200, 750);
        setMinimumSize(new Dimension(950, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);
        add(createMainContent(personnelName), BorderLayout.CENTER);

        occupied[1] = true;
        occupied[4] = true;
        occupied[8] = true;
        occupied[12] = true;
        updateDashboardCounts();
        refreshSlots();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(NAVY);
        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setBorder(new EmptyBorder(25, 15, 20, 15));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("SMART PARKING");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Arial", Font.BOLD, 19));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Management System");
        subtitle.setForeground(new Color(180, 195, 215));
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(logo);
        sidebar.add(Box.createVerticalStrut(5));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(45));

        sidebar.add(createMenuButton("Dashboard", true));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createMenuButton("Vehicle Registration", false));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createMenuButton("Parking Slots", false));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createMenuButton("Time-In / Time-Out", false));
        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(createMenuButton("Transaction History", false));

        sidebar.add(Box.createVerticalGlue());

        JButton logoutButton = createMenuButton("Log Out", false);
        logoutButton.addActionListener(e -> {
            int answer = JOptionPane.showConfirmDialog(
                    this, "Are you sure you want to log out?",
                    "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (answer == JOptionPane.YES_OPTION) {
                dispose();
                JOptionPane.showMessageDialog(null, "You have logged out.");
            }
        });
        sidebar.add(logoutButton);

        return sidebar;
    }

    private JButton createMenuButton(String text, boolean selected) {
        JButton button = new JButton(text);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Arial", Font.BOLD, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(selected ? BLUE : NAVY);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(0, 15, 0, 10));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        if (!text.equals("Dashboard") && !text.equals("Log Out")) {
            button.addActionListener(e ->
                    JOptionPane.showMessageDialog(this,
                            text + " screen will be connected to its own form.",
                            "Coming Soon", JOptionPane.INFORMATION_MESSAGE));
        }
        return button;
    }

    private JPanel createMainContent(String personnelName) {
        JPanel main = new JPanel(new BorderLayout(0, 20));
        main.setBackground(BG);
        main.setBorder(new EmptyBorder(25, 30, 25, 30));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("Dashboard");
        title.setFont(new Font("Arial", Font.BOLD, 27));
        title.setForeground(TEXT);

        JLabel welcome = new JLabel("Welcome, " + personnelName
                + "! Here's your parking overview.");
        welcome.setFont(new Font("Arial", Font.PLAIN, 13));
        welcome.setForeground(new Color(115, 125, 140));

        heading.add(title);
        heading.add(Box.createVerticalStrut(6));
        heading.add(welcome);

        JLabel date = new JLabel(java.time.LocalDate.now().toString());
        date.setFont(new Font("Arial", Font.BOLD, 13));
        date.setForeground(BLUE);

        header.add(heading, BorderLayout.WEST);
        header.add(date, BorderLayout.EAST);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        JPanel stats = new JPanel(new GridLayout(1, 4, 15, 0));
        stats.setOpaque(false);

        totalLabel = new JLabel("20");
        availableLabel = new JLabel("16");
        occupiedLabel = new JLabel("4");
        vehicleLabel = new JLabel("4");

        stats.add(createStatCard("TOTAL SLOTS", totalLabel, BLUE));
        stats.add(createStatCard("AVAILABLE", availableLabel, TEAL));
        stats.add(createStatCard("OCCUPIED", occupiedLabel, new Color(220, 145, 45)));
        stats.add(createStatCard("VEHICLES INSIDE", vehicleLabel, new Color(125, 91, 170)));

        center.add(stats);
        center.add(Box.createVerticalStrut(22));

        JPanel slotsCard = new JPanel(new BorderLayout(0, 15));
        slotsCard.setBackground(Color.WHITE);
        slotsCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 237)),
                new EmptyBorder(18, 20, 18, 20)));

        JPanel slotsHeader = new JPanel(new BorderLayout());
        slotsHeader.setOpaque(false);

        JLabel slotsTitle = new JLabel("Parking Slot Status");
        slotsTitle.setFont(new Font("Arial", Font.BOLD, 18));
        slotsTitle.setForeground(TEXT);

        JLabel legend = new JLabel("  Green: Available     Orange: Occupied  ");
        legend.setFont(new Font("Arial", Font.PLAIN, 11));
        legend.setForeground(new Color(105, 115, 130));

        slotsHeader.add(slotsTitle, BorderLayout.WEST);
        slotsHeader.add(legend, BorderLayout.EAST);

        slotPanel = new JPanel(new GridLayout(2, 10, 10, 10));
        slotPanel.setOpaque(false);

        slotsCard.add(slotsHeader, BorderLayout.NORTH);
        slotsCard.add(slotPanel, BorderLayout.CENTER);

        center.add(slotsCard);
        center.add(Box.createVerticalStrut(22));

        JPanel activityCard = new JPanel(new BorderLayout(0, 12));
        activityCard.setBackground(Color.WHITE);
        activityCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 237)),
                new EmptyBorder(18, 20, 18, 20)));

        JLabel activityTitle = new JLabel("Recent Parking Records");
        activityTitle.setFont(new Font("Arial", Font.BOLD, 18));
        activityTitle.setForeground(TEXT);

        String[] columns = {"Plate Number", "Owner Name", "Vehicle Type",
                            "Parking Slot", "Time-In", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableModel.addRow(new Object[]{"ABC-1234", "Juan Dela Cruz",
                "Car", "P-02", "08:15 AM", "Parked"});
        tableModel.addRow(new Object[]{"XYZ-5678", "Maria Santos",
                "Motorcycle", "P-05", "08:30 AM", "Parked"});
        tableModel.addRow(new Object[]{"DEF-9012", "Pedro Reyes",
                "Car", "P-09", "09:00 AM", "Parked"});

        JTable table = new JTable(tableModel);
        table.setRowHeight(30);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(238, 242, 247));
        table.setGridColor(new Color(230, 234, 240));
        table.setSelectionBackground(new Color(220, 235, 248));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        activityCard.add(activityTitle, BorderLayout.NORTH);
        activityCard.add(scrollPane, BorderLayout.CENTER);

        center.add(activityCard);

        main.add(header, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        return main;
    }

    private JPanel createStatCard(String heading, JLabel number, Color accent) {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(225, 230, 237)),
                new EmptyBorder(15, 15, 15, 15)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel label = new JLabel(heading);
        label.setFont(new Font("Arial", Font.BOLD, 11));
        label.setForeground(new Color(115, 125, 140));

        number.setFont(new Font("Arial", Font.BOLD, 29));
        number.setForeground(accent);

        card.add(label);
        card.add(Box.createVerticalStrut(12));
        card.add(number);
        return card;
    }

    private void refreshSlots() {
        if (slotPanel == null) return;

        slotPanel.removeAll();

        for (int i = 0; i < occupied.length; i++) {
            final int slotIndex = i;
            boolean isOccupied = occupied[i];

            JButton slotButton = new JButton("P-" + String.format("%02d", i + 1)
                    + "\n" + (isOccupied ? "OCCUPIED" : "AVAILABLE"));

            slotButton.setFont(new Font("Arial", Font.BOLD, 11));
            slotButton.setForeground(Color.WHITE);
            slotButton.setBackground(isOccupied
                    ? new Color(220, 145, 45) : new Color(35, 160, 115));
            slotButton.setFocusPainted(false);
            slotButton.setBorder(BorderFactory.createEmptyBorder(12, 5, 12, 5));
            slotButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

            slotButton.addActionListener(e -> JOptionPane.showMessageDialog(
                    this,
                    "Parking Slot: P-" + String.format("%02d", slotIndex + 1)
                    + "\nStatus: " + (occupied[slotIndex] ? "Occupied" : "Available"),
                    "Slot Information", JOptionPane.INFORMATION_MESSAGE));

            slotPanel.add(slotButton);
        }

        slotPanel.revalidate();
        slotPanel.repaint();
    }

    private void updateDashboardCounts() {
        int occupiedCount = 0;
        for (boolean slot : occupied) {
            if (slot) occupiedCount++;
        }

        totalLabel.setText(String.valueOf(occupied.length));
        occupiedLabel.setText(String.valueOf(occupiedCount));
        availableLabel.setText(String.valueOf(occupied.length - occupiedCount));
        vehicleLabel.setText(String.valueOf(occupiedCount));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            Dashboard dashboard = new Dashboard("Parking Personnel");
            dashboard.setVisible(true);
        });
    }
}
