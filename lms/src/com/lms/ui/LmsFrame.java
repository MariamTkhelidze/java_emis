package com.lms.ui;

import com.lms.service.LmsContext;
import com.lms.ui.panels.*;
import com.lms.ui.theme.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Main window: sidebar navigation + responsive center content (CardLayout). */
public class LmsFrame extends JFrame {

    private final LmsContext ctx;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final DashboardPanel dashboard;
    private final StudentsPanel studentsPanel;
    private final CoursesPanel coursesPanel;
    private final EnrollmentsPanel enrollmentsPanel;
    private final GradesPanel gradesPanel;
    private JButton activeNav;

    public LmsFrame(LmsContext ctx) {
        super("LMS — Learning Management System");
        this.ctx = ctx;
        UiTheme.apply();
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 600));
        setSize(1200, 720);
        setLocationRelativeTo(null);

        dashboard = new DashboardPanel(ctx, this::refreshAll);
        studentsPanel = new StudentsPanel(ctx);
        coursesPanel = new CoursesPanel(ctx);
        enrollmentsPanel = new EnrollmentsPanel(ctx);
        gradesPanel = new GradesPanel(ctx);

        content.setBackground(UiTheme.BG);
        content.add(dashboard, "dashboard");
        content.add(studentsPanel, "students");
        content.add(coursesPanel, "courses");
        content.add(enrollmentsPanel, "enrollments");
        content.add(gradesPanel, "grades");

        setLayout(new BorderLayout());
        add(buildSidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        showPanel("dashboard", null);
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel(new BorderLayout());
        side.setBackground(UiTheme.SIDEBAR);
        side.setPreferredSize(new Dimension(220, 0));

        JPanel brand = new JPanel(new BorderLayout());
        brand.setBackground(UiTheme.SIDEBAR);
        brand.setBorder(new EmptyBorder(24, 20, 24, 20));
        JLabel logo = new JLabel("LMS");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 26));
        logo.setForeground(Color.WHITE);
        JLabel sub = new JLabel("Learning Management");
        sub.setFont(UiTheme.FONT_SMALL);
        sub.setForeground(new Color(148, 163, 184));
        brand.add(logo, BorderLayout.NORTH);
        brand.add(sub, BorderLayout.SOUTH);

        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setBackground(UiTheme.SIDEBAR);
        nav.setBorder(new EmptyBorder(8, 0, 8, 0));

        nav.add(navItem("Dashboard", "dashboard"));
        nav.add(navItem("Students", "students"));
        nav.add(navItem("Courses", "courses"));
        nav.add(navItem("Enrollments", "enrollments"));
        nav.add(navItem("Grades", "grades"));

        side.add(brand, BorderLayout.NORTH);
        side.add(nav, BorderLayout.CENTER);
        return side;
    }

    private JButton navItem(String label, String card) {
        JButton b = UiTheme.navButton(label);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        b.addActionListener(e -> showPanel(card, b));
        return b;
    }

    private void showPanel(String card, JButton btn) {
        cards.show(content, card);
        if (btn != null) {
            if (activeNav != null) {
                activeNav.setBackground(UiTheme.SIDEBAR);
                activeNav.setForeground(new Color(203, 213, 225));
            }
            btn.setBackground(UiTheme.SIDEBAR_ACTIVE);
            btn.setForeground(Color.WHITE);
            activeNav = btn;
        }
        refreshAll();
    }

    public void refreshAll() {
        dashboard.refresh();
        studentsPanel.refresh();
        coursesPanel.refresh();
        enrollmentsPanel.refresh();
        gradesPanel.refresh();
    }

    public void saveAll() {
        try {
            ctx.saveAll();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Save Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
