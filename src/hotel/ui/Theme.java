package hotel.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.table.DefaultTableCellRenderer;

/** Colors, fonts and ready-made components, so all the screens look the same. */
public class Theme {

    public static final Color NAVY = new Color(0x14213D);
    public static final Color NAVY_LIGHT = new Color(0x24365C);
    public static final Color GOLD = new Color(0xE0A83A);
    public static final Color BACKGROUND = new Color(0xF3F5F9);
    public static final Color CARD = Color.WHITE;
    public static final Color LINE = new Color(0xDDE2EB);
    public static final Color TEXT = new Color(0x1D2738);
    public static final Color MUTED = new Color(0x667085);
    public static final Color BLUE = new Color(0x2F6FDE);
    public static final Color GREEN = new Color(0x1E8E5A);
    public static final Color RED = new Color(0xCC3D3D);

    /** Segoe UI on Windows. Java uses its default font when it is not installed. */
    private static final String FONT = "Segoe UI";

    public static Font font(int size) {
        return new Font(FONT, Font.PLAIN, size);
    }

    public static Font bold(int size) {
        return new Font(FONT, Font.BOLD, size);
    }

    /** A very light version of a color, used behind text of the same color. */
    public static Color soft(Color color) {
        return new Color(255 - (255 - color.getRed()) / 8, 255 - (255 - color.getGreen()) / 8,
                255 - (255 - color.getBlue()) / 8);
    }

    public static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static Border padding(int vertical, int horizontal) {
        return BorderFactory.createEmptyBorder(vertical, horizontal, vertical, horizontal);
    }

    // ==================== Components ====================
    /** A white panel with round corners. */
    public static class Card extends JPanel {

        public Card(LayoutManager layout) {
            super(layout);
            setOpaque(false);
            setBorder(padding(16, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            g2.setColor(CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
            g2.setColor(LINE);
            g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
        }
    }

    /** A flat button with round corners. */
    public static class Button extends JButton {

        private Color color;

        public Button(String text, Color color, Runnable onClick) {
            super(text);
            setFont(bold(13));
            setColor(color);
            setBorder(padding(9, 16));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> onClick.run());
        }

        /** White means a secondary button with a border. */
        public final void setColor(Color color) {
            this.color = color;
            setForeground(color == CARD ? TEXT : color == GOLD ? NAVY : Color.WHITE);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = smooth(g);
            boolean hover = getModel().isRollover();
            g2.setColor(!isEnabled() ? LINE : !hover ? color : color == CARD ? BACKGROUND : color.darker());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            if (color == CARD) {
                g2.setColor(LINE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
            }
            if (isFocusOwner()) {                       // shows the place of the Tab key
                g2.setColor(MUTED);
                g2.drawRoundRect(2, 2, getWidth() - 5, getHeight() - 5, 8, 8);
            }
            super.paintComponent(g);
        }
    }

    public static JTextField field(String text) {
        JTextField field = new JTextField(text, 18);
        field.setFont(font(14));
        field.setForeground(TEXT);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(LINE), padding(7, 9)));
        return field;
    }

    public static <T> JComboBox<T> comboBox() {
        UIManager.put("ComboBox.background", CARD);
        UIManager.put("ComboBox.selectionBackground", soft(BLUE));
        UIManager.put("ComboBox.selectionForeground", TEXT);
        JComboBox<T> box = new JComboBox<>();
        box.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton arrow = new JButton() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        Graphics2D g2 = smooth(g);
                        int x = getWidth() / 2;
                        int y = getHeight() / 2;
                        g2.setColor(MUTED);
                        g2.fillPolygon(new int[]{x - 5, x + 5, x}, new int[]{y - 2, y - 2, y + 4}, 3);
                    }
                };
                arrow.setBorder(null);
                return arrow;
            }
        });
        box.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                    boolean selected, boolean focused) {
                super.getListCellRendererComponent(list, value, index, selected, false);
                setBackground(selected && index >= 0 ? soft(BLUE) : CARD);   // index -1 is the closed box
                setForeground(TEXT);
                setBorder(padding(6, 9));
                return this;
            }
        });
        box.setFont(font(14));
        box.setBackground(CARD);
        box.setForeground(TEXT);
        box.setBorder(BorderFactory.createLineBorder(LINE));
        box.setPreferredSize(new Dimension(250, 36));
        return box;
    }

    /** A clean table. Status words are shown in a color. */
    public static void style(JTable table) {
        table.setFont(font(14));
        table.setForeground(TEXT);
        table.setRowHeight(38);
        table.setShowVerticalLines(false);
        table.setGridColor(LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(soft(BLUE));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focused, int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setFont(bold(12));
                setForeground(MUTED);
                setBackground(BACKGROUND);
                setBorder(padding(0, 12));
                return this;
            }
        });
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focused, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, false, row, column);
                Color color = statusColor(String.valueOf(value));
                setForeground(color);
                setFont(color == TEXT ? font(14) : bold(13));
                setBorder(padding(0, 12));
                return this;
            }
        });
    }

    private static Color statusColor(String text) {
        switch (text) {
            case "Free":
            case "Room ready":
                return GREEN;
            case "Occupied":
            case "Overdue":
            case "Expired":
                return RED;
            case "Staying":
            case "Upcoming":
                return BLUE;
            case "Checked out":
            case "Waiting":
                return MUTED;
            default:
                return TEXT;
        }
    }

    public static JScrollPane scroll(JComponent content) {
        JScrollPane pane = new JScrollPane(content);
        pane.setBorder(BorderFactory.createLineBorder(LINE));
        pane.getViewport().setBackground(CARD);
        pane.getVerticalScrollBar().setUnitIncrement(16);
        pane.getHorizontalScrollBar().setUnitIncrement(16);
        styleScrollBar(pane.getVerticalScrollBar());
        styleScrollBar(pane.getHorizontalScrollBar());
        return pane;
    }

    private static void styleScrollBar(JScrollBar bar) {
        boolean vertical = bar.getOrientation() == SwingConstants.VERTICAL;
        bar.setPreferredSize(vertical ? new Dimension(10, 0) : new Dimension(0, 10));
        bar.setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(0xB9C1CF);
                thumbDarkShadowColor = thumbHighlightColor = thumbLightShadowColor = thumbColor;
                trackColor = BACKGROUND;
            }

            @Override
            protected JButton createDecreaseButton(int orientation) {
                return noButton();
            }

            @Override
            protected JButton createIncreaseButton(int orientation) {
                return noButton();
            }

            private JButton noButton() {
                JButton button = new JButton();
                button.setPreferredSize(new Dimension(0, 0));
                return button;
            }
        });
    }

    /** Components beside each other. The negative border removes the outer gaps. */
    public static JPanel row(int align, Component... items) {
        JPanel row = new JPanel(new FlowLayout(align, 8, 0));
        row.setOpaque(false);
        row.setBorder(padding(0, -8));
        for (Component item : items) {
            row.add(item);
        }
        return row;
    }

    /** The title of a screen with a small description under it. */
    public static JPanel header(String title, String description) {
        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.setOpaque(false);
        panel.add(label(title, bold(25), TEXT), BorderLayout.NORTH);
        panel.add(label(description, font(14), MUTED), BorderLayout.CENTER);
        return panel;
    }
}
