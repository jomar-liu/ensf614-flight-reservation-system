package com.flightreservation.view;

import com.flightreservation.model.Promotion;

import javax.swing.*;
import java.awt.*;

/**
 * Modal dialog displaying the randomly selected monthly promotional offer.
 * Stereotype: <<boundary>>
 */
public class PromotionDialog extends JDialog {

    public PromotionDialog(Frame parent, Promotion promotion) {
        super(parent, "Monthly Promotional News", true);
        setResizable(false);
        initComponents(promotion);
        pack();
        setMinimumSize(new Dimension(420, getHeight()));
        setLocationRelativeTo(parent);
    }

    private void initComponents(Promotion promotion) {
        setLayout(new BorderLayout(10, 10));

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 24, 15, 24));
        panel.setBackground(new Color(248, 249, 250));

        JLabel tagLabel = new JLabel("MONTHLY PROMOTIONAL NEWS");
        tagLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        tagLabel.setForeground(new Color(0, 90, 180));
        tagLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(tagLabel);
        panel.add(Box.createVerticalStrut(8));

        JLabel titleLabel = new JLabel(promotion.getTitle());
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(titleLabel);
        panel.add(Box.createVerticalStrut(12));

        JTextArea descArea = new JTextArea(promotion.getDescription());
        descArea.setWrapStyleWord(true);
        descArea.setLineWrap(true);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setColumns(32);
        descArea.setFont(new Font("SansSerif", Font.PLAIN, 13));
        descArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        panel.add(descArea);

        add(panel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton okBtn = new JButton("Continue");
        okBtn.setForeground(new Color(0, 90, 180));
        okBtn.addActionListener(e -> dispose());
        btnPanel.add(okBtn);
        add(btnPanel, BorderLayout.SOUTH);
    }
}
