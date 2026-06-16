package com.lms.ui.panels;

import com.lms.service.LmsContext;
import com.lms.ui.theme.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private final LmsContext ctx;
    private final Runnable onRefresh;
    private final JLabel studentsVal = statValue();
    private final JLabel coursesVal = statValue();
    private final JLabel enrollVal = statValue();
    private final JLabel gradesVal = statValue();

    public DashboardPanel(LmsContext ctx, Runnable onRefresh) {
        this.ctx = ctx;
        this.onRefresh = onRefresh;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(new EmptyBorder(28, 32, 28, 32));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(UiTheme.title("Dashboard"), BorderLayout.NORTH);
        header.add(UiTheme.subtitle("Overview of your learning management system"), BorderLayout.SOUTH);

        JPanel grid = new JPanel(new GridLayout(2, 2, 20, 20));
        grid.setOpaque(false);
        grid.setBorder(new EmptyBorder(24, 0, 0, 0));
        grid.add(statCard("Total Students", studentsVal, UiTheme.PRIMARY));
        grid.add(statCard("Total Courses", coursesVal, new Color(124, 58, 237)));
        grid.add(statCard("Enrollments", enrollVal, UiTheme.SUCCESS));
        grid.add(statCard("Grades Recorded", gradesVal, new Color(234, 88, 12)));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(header, BorderLayout.NORTH);
        wrap.add(grid, BorderLayout.CENTER);

        JButton saveBtn = UiTheme.primaryButton("Save All Data");
        saveBtn.addActionListener(e -> {
            try {
                ctx.saveAll();
                JOptionPane.showMessageDialog(this, "Data saved successfully!", "Saved", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.LEFT));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(20, 0, 0, 0));
        footer.add(saveBtn);

        add(wrap, BorderLayout.CENTER);
        add(footer, BorderLayout.SOUTH);
    }

    public void refresh() {
        studentsVal.setText(String.valueOf(ctx.students.count()));
        coursesVal.setText(String.valueOf(ctx.courses.count()));
        enrollVal.setText(String.valueOf(ctx.enrollments.count()));
        gradesVal.setText(String.valueOf(ctx.grades.count()));
    }

    private static JLabel statValue() {
        JLabel l = new JLabel("0");
        l.setFont(new Font("Segoe UI", Font.BOLD, 32));
        l.setForeground(UiTheme.TEXT);
        return l;
    }

    private JPanel statCard(String label, JLabel value, Color accent) {
        JPanel card = UiTheme.card();
        card.setLayout(new BorderLayout());
        JPanel bar = new JPanel();
        bar.setBackground(accent);
        bar.setPreferredSize(new Dimension(4, 0));
        JLabel lbl = new JLabel(label);
        lbl.setFont(UiTheme.FONT_SMALL);
        lbl.setForeground(UiTheme.MUTED);
        card.add(bar, BorderLayout.WEST);
        JPanel inner = new JPanel(new BorderLayout(0, 8));
        inner.setOpaque(false);
        inner.setBorder(new EmptyBorder(0, 12, 0, 0));
        inner.add(lbl, BorderLayout.NORTH);
        inner.add(value, BorderLayout.CENTER);
        card.add(inner, BorderLayout.CENTER);
        return card;
    }
}
