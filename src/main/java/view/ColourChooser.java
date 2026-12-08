package view;

import javax.swing.*;
import java.awt.*;

/**
 * Picks one colour: a swatch that shows it and a "Choose…" button that opens Swing's colour chooser.
 * For a fill it can also show a "No fill" box. Used by the Create Shape and Edit shape dialogs.
 * The colour comes back as "#rrggbb" text, the same format the controllers already take.
 */
public class ColourChooser extends JPanel {
    /** The fill colour offered when a shape doesn't have one yet (light blue). */
    public static final Color DEFAULT_FILL = new Color(0x99, 0xCC, 0xFF);

    private final String title;
    private final JLabel swatch = new JLabel();
    private final JButton choose = new JButton("Choose…");
    private final JCheckBox none;
    private Color colour;

    /** A colour that must be set, such as a line colour. */
    public ColourChooser(String title, Color start) {
        this(title, start, false, false);
    }

    /**
     * @param title     the chooser window's title
     * @param start     the colour shown at first
     * @param allowNone show a "No fill" box
     * @param startNone whether "No fill" starts ticked (only used when allowNone)
     */
    public ColourChooser(String title, Color start, boolean allowNone, boolean startNone) {
        super(new FlowLayout(FlowLayout.LEFT, 4, 0));
        this.title = title;
        this.colour = start;
        this.none = allowNone ? new JCheckBox("No fill", startNone) : null;

        swatch.setOpaque(true);
        swatch.setPreferredSize(new Dimension(28, 18));
        swatch.setBorder(BorderFactory.createLineBorder(Color.GRAY));

        add(swatch);
        add(choose);
        if (none != null) {
            add(none);
            none.addActionListener(e -> refresh());
        }
        choose.addActionListener(e -> pick());
        refresh();
    }

    /** The colour as "#rrggbb", or null when "No fill" is ticked or the chooser is turned off. */
    public String getHex() {
        if (!isEnabled() || (none != null && none.isSelected())) {
            return null;
        }
        return hex(colour);
    }

    @Override
    public void setEnabled(boolean enabled) {
        super.setEnabled(enabled);
        choose.setEnabled(enabled);
        if (none != null) {
            none.setEnabled(enabled);
        }
        refresh();
    }

    private void pick() {
        Color picked = showChooser(this, title, colour);
        if (picked != null) {
            colour = picked;
            if (none != null) {
                none.setSelected(false);
            }
            refresh();
        }
    }

    /** The swatch shows the colour only when it will be used. */
    private void refresh() {
        boolean used = getHex() != null;
        swatch.setBackground(used ? colour : UIManager.getColor("Panel.background"));
        swatch.setToolTipText(used ? hex(colour) : "No fill");
    }

    /** Opens the colour chooser starting at {@code start}; returns the picked colour, or null on Cancel. */
    private static Color showChooser(Component parent, String title, Color start) {
        JColorChooser chooser = new JColorChooser(start);
        hideRecentColours(chooser);
        Color[] picked = {null};
        JDialog dialog = JColorChooser.createDialog(parent, title, true, chooser,
                e -> picked[0] = chooser.getColor(), null);
        dialog.setVisible(true);
        dialog.dispose();
        return picked[0];
    }

    /** Every pick opens a fresh chooser, so its "Recent" box would always be empty: hide it. */
    private static void hideRecentColours(Container c) {
        for (Component k : c.getComponents()) {
            if (isRecentBox(k)) {
                k.getParent().setVisible(false);
            }
            else if (k instanceof JLabel && isRecentBox(((JLabel) k).getLabelFor())) {
                k.setVisible(false);
            }
            else if (k instanceof Container) {
                hideRecentColours((Container) k);
            }
        }
    }

    private static boolean isRecentBox(Component k) {
        return k != null && "RecentSwatchPanel".equals(k.getClass().getSimpleName());
    }

    private static String hex(Color c) {
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }
}
