package hotel.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;

/**
 * A small window with labels, fields and a Save button.
 * If saving fails because of wrong input, the message is shown in red and
 * the form stays open.
 */
public class Form extends JDialog {

    private final JPanel fields = new JPanel(new GridBagLayout());
    private final JLabel error = Theme.label(" ", Theme.font(13), Theme.RED);
    private int row = 0;

    public Form(Component parent, String title) {
        super(SwingUtilities.getWindowAncestor(parent), title, ModalityType.APPLICATION_MODAL);
        fields.setOpaque(false);
    }

    public Form add(String label, JComponent field) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = row++;
        c.insets = new Insets(6, 0, 6, 14);
        c.anchor = GridBagConstraints.WEST;
        fields.add(Theme.label(label, Theme.bold(13), Theme.MUTED), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 0, 6, 0);
        fields.add(field, c);
        return this;
    }

    public void open(String saveText, Runnable onSave) {
        Theme.Button save = new Theme.Button(saveText, Theme.BLUE, () -> {
            try {
                onSave.run();
                dispose();
            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        });
        JPanel buttons = Theme.row(FlowLayout.RIGHT, new Theme.Button("Cancel", Theme.CARD, this::dispose), save);

        JPanel bottom = new JPanel(new BorderLayout(0, 10));
        bottom.setOpaque(false);
        bottom.add(error, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setBackground(Theme.CARD);
        content.setBorder(Theme.padding(22, 26));
        content.add(Theme.label(getTitle(), Theme.bold(19), Theme.TEXT), BorderLayout.NORTH);
        content.add(fields, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);

        getRootPane().setDefaultButton(save);      // Enter saves, Escape closes
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        pack();
        setResizable(false);
        setLocationRelativeTo(getOwner());
        setVisible(true);
    }

    private void showError(String message) {
        error.setText(message);
        pack();
    }

    // ---------- Reading the fields ----------
    public static int number(String text, String name) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number");
        }
    }

    public static LocalDate date(String text) {
        try {
            return LocalDate.parse(text.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Write the date like this: " + LocalDate.now());
        }
    }
}
