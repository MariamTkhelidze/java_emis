package com.lms.ui.panels;

import com.lms.exception.InvalidDataException;
import com.lms.model.Grade;
import com.lms.service.LmsContext;
import com.lms.ui.theme.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class GradesPanel extends JPanel {

    private final LmsContext ctx;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Grade ID", "Student ID", "Course ID", "Assignment", "Score", "Max", "%"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel gpaLabel = new JLabel(" ");

    public GradesPanel(LmsContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(new EmptyBorder(28, 32, 28, 32));
        JPanel h = new JPanel(new BorderLayout());
        h.setOpaque(false);
        h.setBorder(new EmptyBorder(0, 0, 16, 0));
        h.add(UiTheme.title("Grades"), BorderLayout.NORTH);
        h.add(UiTheme.subtitle("Assignments, scores, and GPA calculation"), BorderLayout.SOUTH);
        add(h, BorderLayout.NORTH);
        UiTheme.styleTable(table);
        add(UiTheme.scroll(table), BorderLayout.CENTER);
        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        gpaLabel.setFont(UiTheme.FONT_BODY);
        gpaLabel.setForeground(UiTheme.MUTED);
        gpaLabel.setBorder(new EmptyBorder(8, 0, 0, 0));
        south.add(gpaLabel, BorderLayout.NORTH);
        south.add(buildToolbar(), BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 12));
        bar.setOpaque(false);
        JButton add = UiTheme.primaryButton("+ Add Grade");
        JButton edit = UiTheme.secondaryButton("Edit");
        JButton del = UiTheme.dangerButton("Delete");
        JButton gpa = UiTheme.secondaryButton("Calculate GPA");
        add.addActionListener(e -> showForm(null));
        edit.addActionListener(e -> editSelected());
        del.addActionListener(e -> deleteSelected());
        gpa.addActionListener(e -> calcGpa());
        bar.add(add); bar.add(edit); bar.add(del); bar.add(gpa);
        return bar;
    }

    public void refresh() {
        model.setRowCount(0);
        for (Grade g : ctx.grades.findAll()) {
            model.addRow(new Object[]{
                    g.getGradeId(), g.getStudentId(), g.getCourseId(),
                    g.getAssignmentName(), g.getScore(), g.getMaxScore(),
                    String.format("%.1f%%", g.getPercentage())});
        }
    }

    private void calcGpa() {
        String sid = JOptionPane.showInputDialog(this, "Enter Student ID:");
        if (sid == null || sid.isBlank()) return;
        double avg = ctx.grades.averageForStudent(sid.trim());
        double gpa = ctx.grades.gpaForStudent(sid.trim());
        gpaLabel.setText(String.format("Student %s — Average: %.1f%% | GPA: %.2f / 4.0",
                sid.trim(), avg, gpa));
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        try {
            Grade g = ctx.grades.read((String) model.getValueAt(row, 0));
            showForm(g);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        String id = (String) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete grade " + id + "?") != JOptionPane.YES_OPTION) return;
        try { ctx.grades.delete(id); ctx.saveAll(); refresh(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void showForm(Grade existing) {
        JTextField gid = tf(existing == null ? "G" + System.currentTimeMillis() % 100000 : existing.getGradeId());
        JTextField sid = tf(existing == null ? "" : existing.getStudentId());
        JTextField cid = tf(existing == null ? "" : existing.getCourseId());
        JTextField asn = tf(existing == null ? "" : existing.getAssignmentName());
        JTextField score = tf(existing == null ? "0" : String.valueOf(existing.getScore()));
        JTextField max = tf(existing == null ? "100" : String.valueOf(existing.getMaxScore()));
        if (existing != null) gid.setEditable(false);
        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.add(new JLabel("Grade ID")); form.add(gid);
        form.add(new JLabel("Student ID")); form.add(sid);
        form.add(new JLabel("Course ID")); form.add(cid);
        form.add(new JLabel("Assignment")); form.add(asn);
        form.add(new JLabel("Score")); form.add(score);
        form.add(new JLabel("Max Score")); form.add(max);
        if (JOptionPane.showConfirmDialog(this, form, existing == null ? "Add Grade" : "Edit Grade",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            Grade g = new Grade(gid.getText(), sid.getText(), cid.getText(), asn.getText(),
                    Double.parseDouble(score.getText()), Double.parseDouble(max.getText()));
            if (existing == null) ctx.grades.create(g);
            else ctx.grades.update(g);
            ctx.saveAll();
            refresh();
        } catch (InvalidDataException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private static JTextField tf(String v) { return new JTextField(v); }
}
