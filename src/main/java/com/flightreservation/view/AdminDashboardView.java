package com.flightreservation.view;

import com.flightreservation.controller.FlightManagementController;
import com.flightreservation.controller.FlightSearchController;
import com.flightreservation.model.Flight;

import javax.swing.*;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

/**
 * System Administrator dashboard for managing flights, routes, and schedules.
 * Stereotype: <<boundary>>
 */
public class AdminDashboardView extends JPanel {
    private final FlightManagementController adminController;
    private final FlightSearchController searchController;
    private final Frame parentFrame;

    private FlightSearchView flightSearchView;

    public AdminDashboardView(Frame parentFrame) {
        this.parentFrame = parentFrame;
        this.adminController = new FlightManagementController();
        this.searchController = new FlightSearchController();

        setLayout(new BorderLayout());
        initComponents();
    }

    private void initComponents() {
        flightSearchView = new FlightSearchView(searchController);
        add(flightSearchView, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> flightSearchView.refresh());

        JButton addBtn = new JButton("Add Flight");
        addBtn.setForeground(new Color(0, 90, 180));
        addBtn.addActionListener(e -> showAddFlightDialog());

        JButton editBtn = new JButton("Edit Flight");
        editBtn.addActionListener(e -> showEditFlightDialog());

        JButton removeBtn = new JButton("Remove Flight");
        removeBtn.setForeground(new Color(180, 40, 40));
        removeBtn.addActionListener(e -> removeSelectedFlight());

        btnPanel.add(refreshBtn);
        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(removeBtn);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private void showAddFlightDialog() {
        JDialog dialog = new JDialog(parentFrame, "Add New Flight", true);
        dialog.setSize(440, 380);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(8, 2, 8, 8));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date defaultDep = cal.getTime();
        cal.add(Calendar.HOUR_OF_DAY, 2);
        Date defaultArr = cal.getTime();

        JTextField numField = new JTextField("AC305");
        JTextField airlineField = new JTextField("Air Canada");
        JTextField originField = new JTextField("Calgary (YYC)");
        JTextField destField = new JTextField("Edmonton (YEG)");

        JSpinner depSpinner = new JSpinner(new SpinnerDateModel(defaultDep, null, null, Calendar.MINUTE));
        depSpinner.setEditor(new JSpinner.DateEditor(depSpinner, "yyyy-MM-dd HH:mm"));

        JSpinner arrSpinner = new JSpinner(new SpinnerDateModel(defaultArr, null, null, Calendar.MINUTE));
        arrSpinner.setEditor(new JSpinner.DateEditor(arrSpinner, "yyyy-MM-dd HH:mm"));

        JTextField priceField = new JTextField("149.00");
        JTextField aircraftField = new JTextField("Boeing 737-800");

        form.add(new JLabel("Flight Number:")); form.add(numField);
        form.add(new JLabel("Airline:")); form.add(airlineField);
        form.add(new JLabel("Origin:")); form.add(originField);
        form.add(new JLabel("Destination:")); form.add(destField);
        form.add(new JLabel("Departure (YYYY-MM-DD HH:MM):")); form.add(depSpinner);
        form.add(new JLabel("Arrival (YYYY-MM-DD HH:MM):")); form.add(arrSpinner);
        form.add(new JLabel("Base Price ($):")); form.add(priceField);
        form.add(new JLabel("Aircraft:")); form.add(aircraftField);

        dialog.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton saveBtn = new JButton("Create Flight");
        saveBtn.setForeground(new Color(0, 90, 180));
        saveBtn.addActionListener(e -> {
            try {
                String flightNum = numField.getText().trim();
                String airline = airlineField.getText().trim();
                String origin = originField.getText().trim();
                String dest = destField.getText().trim();
                String aircraft = aircraftField.getText().trim();
                if (flightNum.isEmpty() || airline.isEmpty() || origin.isEmpty() || dest.isEmpty() || aircraft.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "All text fields are required.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Date depDate = (Date) depSpinner.getValue();
                Date arrDate = (Date) arrSpinner.getValue();
                if (!arrDate.after(depDate)) {
                    JOptionPane.showMessageDialog(dialog, "Arrival time must be after departure time.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");

                double price = Double.parseDouble(priceField.getText().trim());
                if (price < 0) {
                    JOptionPane.showMessageDialog(dialog, "Base price cannot be negative.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Flight newFlight = new Flight(0,
                        flightNum,
                        airline,
                        origin,
                        dest,
                        fmt.format(depDate),
                        fmt.format(arrDate),
                        price,
                        aircraft);

                boolean ok = adminController.addFlight(newFlight);
                if (ok) {
                    JOptionPane.showMessageDialog(dialog, "Flight created and seats automatically generated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    flightSearchView.refresh();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to create flight. Check flight number uniqueness.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(dialog, "Invalid price number format.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);
        dialog.add(btnPanel, BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void showEditFlightDialog() {
        Flight target = flightSearchView.getSelectedFlight();
        if (target == null) {
            JOptionPane.showMessageDialog(this, "Please select a flight to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        Date currentDep = new Date();
        Date currentArr = new Date(currentDep.getTime() + 2 * 60 * 60 * 1000L);
        try {
            currentDep = fmt.parse(target.getDepartureTime());
            currentArr = fmt.parse(target.getArrivalTime());
        } catch (Exception ignored) {
        }

        JDialog dialog = new JDialog(parentFrame, "Edit Flight " + target.getFlightNumber(), true);
        dialog.setLayout(new BorderLayout(10, 10));

        JPanel editPanel = new JPanel(new GridLayout(6, 2, 8, 8));
        editPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JTextField originField = new JTextField(target.getOrigin(), 16);
        JTextField destField = new JTextField(target.getDestination(), 16);

        JSpinner depSpinner = new JSpinner(new SpinnerDateModel(currentDep, null, null, Calendar.MINUTE));
        depSpinner.setEditor(new JSpinner.DateEditor(depSpinner, "yyyy-MM-dd HH:mm"));

        JSpinner arrSpinner = new JSpinner(new SpinnerDateModel(currentArr, null, null, Calendar.MINUTE));
        arrSpinner.setEditor(new JSpinner.DateEditor(arrSpinner, "yyyy-MM-dd HH:mm"));

        JTextField priceField = new JTextField(String.valueOf(target.getBasePrice()), 10);
        JTextField aircraftField = new JTextField(target.getAircraft(), 16);

        editPanel.add(new JLabel("Origin:"));
        editPanel.add(originField);
        editPanel.add(new JLabel("Destination:"));
        editPanel.add(destField);
        editPanel.add(new JLabel("Departure (YYYY-MM-DD HH:MM):"));
        editPanel.add(depSpinner);
        editPanel.add(new JLabel("Arrival (YYYY-MM-DD HH:MM):"));
        editPanel.add(arrSpinner);
        editPanel.add(new JLabel("Base Price ($):"));
        editPanel.add(priceField);
        editPanel.add(new JLabel("Aircraft:"));
        editPanel.add(aircraftField);

        dialog.add(editPanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        JButton saveBtn = new JButton("Save Changes");
        saveBtn.setForeground(new Color(0, 90, 180));
        saveBtn.addActionListener(e -> {
            try {
                String origin = originField.getText().trim();
                String dest = destField.getText().trim();
                String aircraft = aircraftField.getText().trim();
                if (origin.isEmpty() || dest.isEmpty() || aircraft.isEmpty()) {
                    JOptionPane.showMessageDialog(dialog, "Origin, destination, and aircraft cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                Date depDate = (Date) depSpinner.getValue();
                Date arrDate = (Date) arrSpinner.getValue();
                if (!arrDate.after(depDate)) {
                    JOptionPane.showMessageDialog(dialog, "Arrival time must be after departure time.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                double price = Double.parseDouble(priceField.getText().trim());
                if (price < 0) {
                    JOptionPane.showMessageDialog(dialog, "Base price cannot be negative.", "Input Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }

                target.setOrigin(origin);
                target.setDestination(dest);
                target.setDepartureTime(fmt.format(depDate));
                target.setArrivalTime(fmt.format(arrDate));
                target.setBasePrice(price);
                target.setAircraft(aircraft);

                boolean ok = adminController.updateFlight(target);
                if (ok) {
                    JOptionPane.showMessageDialog(dialog, "Flight updated successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dialog.dispose();
                    flightSearchView.refresh();
                } else {
                    JOptionPane.showMessageDialog(dialog, "Failed to update flight.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException nfe) {
                JOptionPane.showMessageDialog(dialog, "Invalid price format.", "Input Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);
        dialog.add(btnPanel, BorderLayout.SOUTH);

        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private void removeSelectedFlight() {
        Flight target = flightSearchView.getSelectedFlight();
        if (target == null) {
            JOptionPane.showMessageDialog(this, "Please select a flight to remove.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete flight " + target.getFlightNumber() + "?\nAll associated seats will be deleted.",
                "Confirm Flight Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = adminController.removeFlight(target.getFlightId());
            if (ok) {
                JOptionPane.showMessageDialog(this, "Flight deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                flightSearchView.refresh();
            } else {
                JOptionPane.showMessageDialog(this, "Cannot delete flight with existing active reservations.", "Delete Blocked", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
