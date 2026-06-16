package com.lms.ui.panels;

import com.lms.service.LmsContext;
import com.lms.ui.theme.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class EnrollmentsPanel extends JPanel {

    private final LmsContext ctx;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Enrollment ID", "Student ID", "Course ID"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);

    public EnrollmentsPanel(LmsContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(new EmptyBorder(28, 32, 28, 32));
        JPanel h = new JPanel(new BorderLayout());
        h.setOpaque(false);
        h.setBorder(new EmptyBorder(0, 0, 16, 0));
        h.add(UiTheme.title("Enrollments"), BorderLayout.NORTH);
        h.add(UiTheme.subtitle("Enroll or unenroll students (capacity enforced)"), BorderLayout.SOUTH);
        add(h, BorderLayout.NORTH);
        UiTheme.styleTable(table);
        add(UiTheme.scroll(table), BorderLayout.CENTER);
        add(buildToolbar(), BorderLayout.SOUTH);
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 12));
        bar.setOpaque(false);
        JButton enroll = UiTheme.primaryButton("+ Enroll Student");
        JButton unenroll = UiTheme.dangerButton("Unenroll");
        enroll.addActionListener(e -> enrollDialog());
        unenroll.addActionListener(e -> unenrollSelected());
        bar.add(enroll);
        bar.add(unenroll);
        return bar;
    }

    public void refresh() {
        model.setRowCount(0);
        ctx.enrollments.findAll().forEach(e ->
                model.addRow(new Object[]{e.getEnrollmentId(), e.getStudentId(), e.getCourseId()}));
    }

    private void enrollDialog() {
        JTextField eid = new JTextField("ENR" + System.currentTimeMillis() % 100000);
        JTextField sid = new JTextField();
        JTextField cid = new JTextField();
        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Enrollment ID")); form.add(eid);
        form.add(new JLabel("Student ID")); form.add(sid);
        form.add(new JLabel("Course ID")); form.add(cid);
        if (JOptionPane.showConfirmDialog(this, form, "Enroll Student",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            ctx.enrollments.enroll(eid.getText().trim(), sid.getText().trim(), cid.getText().trim());
            ctx.saveAll();
            refresh();
            JOptionPane.showMessageDialog(this, "Enrolled successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Enrollment Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void unenrollSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select an enrollment."); return; }
        String eid = (String) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Unenroll " + eid + "?") != JOptionPane.YES_OPTION) return;
        try {
            ctx.enrollments.unenroll(eid);
            ctx.saveAll();
            refresh();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
