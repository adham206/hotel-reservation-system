package hotel.ui;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.Icon;

/** Small line icons for the menu, drawn with simple shapes (no image files). */
public class MenuIcon implements Icon {

    private final int number;     // the place of the screen in the menu

    public MenuIcon(int number) {
        this.number = number;
    }

    @Override
    public void paintIcon(Component c, Graphics graphics, int x, int y) {
        Graphics2D g = Theme.smooth(graphics.create());
        g.translate(x, y);
        g.setColor(Theme.GOLD);
        g.setStroke(new BasicStroke(1.6f));
        switch (number) {
            case 0:                                     // dashboard: four squares
                g.drawRect(1, 1, 5, 5);
                g.drawRect(10, 1, 5, 5);
                g.drawRect(1, 10, 5, 5);
                g.drawRect(10, 10, 5, 5);
                break;
            case 1:                                     // rooms: a bed
                g.drawLine(1, 2, 1, 14);
                g.drawLine(1, 11, 15, 11);
                g.drawLine(15, 14, 15, 8);
                g.drawLine(6, 7, 15, 7);
                g.drawOval(2, 5, 4, 4);
                break;
            case 2:                                     // customers: a person
                g.drawOval(5, 1, 6, 6);
                g.drawArc(1, 9, 14, 13, 0, 180);
                break;
            case 3:                                     // reservations: a calendar
                g.drawRoundRect(1, 3, 14, 12, 3, 3);
                g.drawLine(1, 7, 15, 7);
                g.drawLine(5, 1, 5, 4);
                g.drawLine(11, 1, 11, 4);
                break;
            case 4:                                     // waiting list: a clock
                g.drawOval(1, 1, 14, 14);
                g.drawLine(8, 4, 8, 8);
                g.drawLine(8, 8, 11, 10);
                break;
            default:                                    // data structures: a tree
                g.drawLine(8, 4, 3, 12);
                g.drawLine(8, 4, 13, 12);
                g.fillOval(5, 0, 6, 6);
                g.fillOval(0, 10, 6, 6);
                g.fillOval(10, 10, 6, 6);
        }
        g.dispose();
    }

    @Override
    public int getIconWidth() {
        return 16;
    }

    @Override
    public int getIconHeight() {
        return 16;
    }
}
