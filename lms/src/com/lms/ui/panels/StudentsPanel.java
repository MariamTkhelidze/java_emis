package com.lms.ui.panels;

import com.lms.exception.InvalidDataException;
import com.lms.model.Student;
import com.lms.service.LmsContext;
import com.lms.ui.theme.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StudentsPanel extends JPanel {

    private final LmsContext ctx;
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Student ID", "Name", "Email", "Phone", "Courses"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JTextField search = new JTextField(20);

    public StudentsPanel(LmsContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout());
        setBackground(UiTheme.BG);
        setBorder(new EmptyBorder(28, 32, 28, 32));
        add(buildHeader(), BorderLayout.NORTH);
        UiTheme.styleTable(table);
        add(UiTheme.scroll(table), BorderLayout.CENTER);
        add(buildToolbar(), BorderLayout.SOUTH);
    }

    private JPanel buildHeader() {
        JPanel h = new JPanel(new BorderLayout());
        h.setOpaque(false);
        h.setBorder(new EmptyBorder(0, 0, 16, 0));
        h.add(UiTheme.title("Students"), BorderLayout.NORTH);
        h.add(UiTheme.subtitle("Manage student records"), BorderLayout.SOUTH);
        return h;
    }

    private JPanel buildToolbar() {
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 12));
        bar.setOpaque(false);
        search.setPreferredSize(new Dimension(220, 34));
        JButton add = UiTheme.primaryButton("+ Add");
        JButton edit = UiTheme.secondaryButton("Edit");
        JButton del = UiTheme.dangerButton("Delete");
        JButton srch = UiTheme.secondaryButton("Search");
        add.addActionListener(e -> showForm(null));
        edit.addActionListener(e -> editSelected());
        del.addActionListener(e -> deleteSelected());
        srch.addActionListener(e -> refreshWithSearch());
        bar.add(search); bar.add(srch); bar.add(Box.createHorizontalStrut(16));
        bar.add(add); bar.add(edit); bar.add(del);
        return bar;
    }

    public void refresh() { refreshWithSearch(); }

    private void refreshWithSearch() {
        model.setRowCount(0);
        String q = search.getText().trim();
        List<Student> list = q.isEmpty() ? ctx.students.findAll() : ctx.students.search(q);
        for (Student s : list) {
            model.addRow(new Object[]{
                    s.getStudentId(), s.getFullName(), s.getEmail(), s.getPhone(),
                    s.getEnrolledCourseIds().size()});
        }
    }

    private void editSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Select a student."); return; }
        try {
            showForm(ctx.students.read((String) model.getValueAt(row, 0)));
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { warn("Select a student."); return; }
        String id = (String) model.getValueAt(row, 0);
        if (JOptionPane.showConfirmDialog(this, "Delete " + id + "?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            ctx.students.delete(id);
            ctx.saveAll();
            refresh();
        } catch (Exception ex) { error(ex.getMessage()); }
    }

    private void showForm(Student existing) {
        JTextField id = field(existing == null ? "" : existing.getId());
        JTextField sid = field(existing == null ? "" : existing.getStudentId());
        JTextField fn = field(existing == null ? "" : existing.getFirstName());
        JTextField ln = field(existing == null ? "" : existing.getLastName());
        JTextField em = field(existing == null ? "" : existing.getEmail());
        JTextField ph = field(existing == null ? "" : existing.getPhone());
        if (existing != null) { id.setEditable(false); sid.setEditable(false); }
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiTheme.CARD);
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8); g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        int r = 0;
        addRow(form, g, r++, "Internal ID", id);
        addRow(form, g, r++, "Student ID", sid);
        addRow(form, g, r++, "First Name", fn);
        addRow(form, g, r++, "Last Name", ln);
        addRow(form, g, r++, "Email", em);
        addRow(form, g, r++, "Phone", ph);
        int res = JOptionPane.showConfirmDialog(this, form,
                existing == null ? "Add Student" : "Edit Student",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        try {
            Student s = new Student(id.getText(), fn.getText(), ln.getText(),
                    em.getText(), sid.getText(), ph.getText());
            if (existing == null) ctx.students.create(s);
            else {
                for (String cid : existing.getEnrolledCourseIds()) s.enrollCourse(cid);
                ctx.students.update(s);
            }
            ctx.saveAll();
            refresh();
        } catch (InvalidDataException ex) { error(ex.getMessage()); }
        catch (Exception ex) { error(ex.getMessage()); }
    }

    private static JTextField field(String v) { JTextField f = new JTextField(v); f.setPreferredSize(new Dimension(200, 32)); return f; }

    private static void addRow(JPanel p, GridBagConstraints g, int row, String label, JComponent c) {
        g.gridx = 0; g.gridy = row; g.weightx = 0;
        p.add(new JLabel(label), g);
        g.gridx = 1; g.weightx = 1;
        p.add(c, g);
    }

    private void warn(String m) { JOptionPane.showMessageDialog(this, m, "Notice", JOptionPane.WARNING_MESSAGE); }
    private void error(String m) { JOptionPane.showMessageDialog(this, m, "Error", JOptionPane.ERROR_MESSAGE); }
}
