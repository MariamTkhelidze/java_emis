package com.lms.ui.panels;

import com.lms.exception.InvalidDataException;
import com.lms.model.Course;
import com.lms.service.LmsContext;
import com.lms.ui.theme.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CoursesPanel extends JPanel {

    private final LmsContext ctx;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Course ID", "Code", "Title", "Instructor", "Credits", "Enrolled", "Capacity"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField search = new JTextField(20);

    public CoursesPanel(LmsContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(new EmptyBorder(28, 32, 28, 32));
        JPanel h = new JPanel(new BorderLayout());
        h.setOpaque(false);
        h.setBorder(new EmptyBorder(0, 0, 16, 0));
        h.add(UiTheme.title("Courses"), BorderLayout.NORTH);
        h.add(UiTheme.subtitle("Manage courses and capacity"), BorderLayout.SOUTH);
        add(h, BorderLayout.NORTH);
        UiTheme.styleTable(table);
        add(UiTheme.scroll(table), BorderLayout.CENTER);
        add(buildToolbar(), BorderLayout.SOUTH);
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 12));
        bar.setOpaque(false);
        search.setPreferredSize(new Dimension(220, 34));
        JButton add = UiTheme.primaryButton("+ Add Course");
        JButton edit = UiTheme.secondaryButton("Edit");
        JButton del = UiTheme.dangerButton("Delete");
        JButton srch = UiTheme.secondaryButton("Search");
        add.addActionListener(e -> showForm(null));
        edit.addActionListener(e -> editSelected());
        del.addActionListener(e -> deleteSelected());
        srch.addActionListener(e -> refresh());
        bar.add(search); bar.add(srch); bar.add(Box.createHorizontalStrut(16));
        bar.add(add); bar.add(edit); bar.add(del);
        return bar;
    }

    public void refresh() {
        model.setRowCount(0);
        String q = search.getText().trim();
        List<Course> list = q.isEmpty() ? ctx.courses.findAll() : ctx.courses.search(q);
        for (Course c : list) {
            model.addRow(new Object[]{c.getCourseId(), c.getCode(), c.getTitle(),
                    c.getInstructorName(), c.getCredits(),
                    c.getEnrolledCount(), c.getCapacity()});
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a course."); return; }
        try { showForm(ctx.courses.read((String) model.getValueAt(row, 0))); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        String id = (String) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete course " + id + "?") != JOptionPane.YES_OPTION) return;
        try { ctx.courses.delete(id); ctx.saveAll(); refresh(); }
        catch (Exception ex) { JOptionPane.showMessageDialog(this, ex.getMessage()); }
    }

    private void showForm(Course existing) {
        JTextField cid = tf(existing == null ? "" : existing.getCourseId());
        JTextField code = tf(existing == null ? "" : existing.getCode());
        JTextField title = tf(existing == null ? "" : existing.getTitle());
        JTextField instr = tf(existing == null ? "" : existing.getInstructorName());
        JTextField credits = tf(existing == null ? "3" : String.valueOf(existing.getCredits()));
        JTextField cap = tf(existing == null ? "30" : String.valueOf(existing.getCapacity()));
        if (existing != null) cid.setEditable(false);
        JPanel form = gridForm(cid, code, title, instr, credits, cap);
        if (JOptionPane.showConfirmDialog(this, form, existing == null ? "Add Course" : "Edit Course",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            int enrolled = existing == null ? 0 : existing.getEnrolledCount();
            Course c = new Course(cid.getText(), code.getText(), title.getText(), instr.getText(),
                    Integer.parseInt(credits.getText()), Integer.parseInt(cap.getText()), enrolled);
            if (existing == null) ctx.courses.create(c);
            else ctx.courses.update(c);
            ctx.saveAll();
            refresh();
        } catch (InvalidDataException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private static JTextField tf(String v) { JTextField f = new JTextField(v); f.setPreferredSize(new Dimension(200, 32)); return f; }

    private JPanel gridForm(JTextField... fields) {
        String[] labels = {"Course ID", "Code", "Title", "Instructor", "Credits", "Capacity"};
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(UiTheme.CARD);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8); g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0;
            p.add(new JLabel(labels[i]), g);
            g.gridx = 1; g.weightx = 1;
            p.add(fields[i], g);
        }
        return p;
    }
}
