import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public class GenerateControllerImages {
    private static final Color DARK = new Color(31, 35, 42);
    private static final Color OUTLINE = new Color(19, 23, 29);
    private static final Color LIGHT = new Color(220, 226, 232);

    public static void main(String[] args) throws IOException {
        Path directory = Path.of("common", "src", "main", "resources", "assets", "saintscontrolbuddy", "textures", "gui");
        Files.createDirectories(directory);
        for (String family : new String[] {"xbox", "playstation", "switch", "generic"}) {
            BufferedImage image = new BufferedImage(320, 180, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            boolean playstation = family.equals("playstation");
            boolean nintendo = family.equals("switch");

            g.setColor(new Color(39, 43, 50));
            g.fillRoundRect(45, 17, 83, 34, 20, 20);
            g.fillRoundRect(192, 17, 83, 34, 20, 20);
            Path2D body = new Path2D.Double();
            body.moveTo(79, 27);
            body.curveTo(47, 28, 36, 44, 28, 72);
            body.curveTo(20, 98, 11, 140, 19, 157);
            body.curveTo(23, 167, 34, 168, 45, 159);
            body.curveTo(57, 149, 66, 131, 80, 119);
            body.curveTo(92, 109, 104, 108, 116, 108);
            body.lineTo(204, 108);
            body.curveTo(216, 108, 228, 109, 240, 119);
            body.curveTo(254, 131, 263, 149, 275, 159);
            body.curveTo(286, 168, 297, 167, 301, 157);
            body.curveTo(309, 140, 300, 98, 292, 72);
            body.curveTo(284, 44, 273, 28, 241, 27);
            body.closePath();
            g.setColor(playstation ? new Color(224, 229, 234)
                    : nintendo ? new Color(53, 56, 61) : new Color(70, 75, 82));
            g.fill(body);
            g.setColor(OUTLINE);
            g.draw(body);

            if (playstation) {
                Path2D center = new Path2D.Double();
                center.moveTo(102, 69);
                center.lineTo(218, 69);
                center.lineTo(236, 121);
                center.curveTo(220, 110, 211, 109, 199, 109);
                center.lineTo(121, 109);
                center.curveTo(109, 109, 100, 110, 84, 121);
                center.closePath();
                g.setColor(DARK);
                g.fill(center);
                g.setColor(new Color(91, 166, 203));
                g.fillRoundRect(109, 27, 102, 36, 11, 11);
                g.setColor(new Color(48, 53, 62));
                g.fillRoundRect(112, 28, 96, 32, 9, 9);
                dpad(g, 73, 65, false);
                stick(g, 116, 100);
                stick(g, 204, 100);
                faceButtons(g, 247, 65, family);
                smallButton(g, 100, 52);
                smallButton(g, 220, 52);
                smallButton(g, 160, 88);
            } else {
                stick(g, 71, 61);
                dpad(g, 116, 100, !nintendo);
                stick(g, 204, 100);
                faceButtons(g, 249, 61, family);
                smallButton(g, 140, 56);
                smallButton(g, 180, 56);
                smallButton(g, 160, 43);
                smallButton(g, 160, 76);
            }
            g.dispose();
            Path target = directory.resolve("controller_" + family + ".png");
            if (!ImageIO.write(image, "png", target.toFile())) {
                throw new IOException("No PNG writer for " + target);
            }
        }
    }

    private static void stick(Graphics2D g, int x, int y) {
        g.setColor(OUTLINE);
        g.fillOval(x - 20, y - 20, 40, 40);
        g.setColor(new Color(99, 106, 115));
        g.fillOval(x - 16, y - 16, 32, 32);
        g.setColor(DARK);
        g.fillOval(x - 13, y - 13, 26, 26);
        g.setColor(new Color(76, 83, 91));
        g.drawOval(x - 11, y - 11, 22, 22);
    }

    private static void dpad(Graphics2D g, int x, int y, boolean disc) {
        if (disc) {
            g.setColor(OUTLINE);
            g.fillOval(x - 21, y - 21, 42, 42);
            g.setColor(new Color(72, 79, 87));
            g.fillOval(x - 18, y - 18, 36, 36);
        }
        g.setColor(OUTLINE);
        g.fillRoundRect(x - 6, y - 18, 12, 36, 3, 3);
        g.fillRoundRect(x - 18, y - 6, 36, 12, 3, 3);
        g.setColor(new Color(102, 110, 118));
        g.fillOval(x - 3, y - 3, 6, 6);
    }

    private static void faceButtons(Graphics2D g, int x, int y, String family) {
        String[] labels = family.equals("switch") ? new String[] {"X", "A", "B", "Y"}
                : family.equals("playstation") ? new String[] {"△", "○", "×", "□"}
                : family.equals("xbox") ? new String[] {"Y", "B", "A", "X"}
                : new String[] {"", "", "", ""};
        Color[] colors = family.equals("xbox")
                ? new Color[] {new Color(244, 201, 60), new Color(240, 105, 99),
                    new Color(91, 208, 112), new Color(107, 171, 241)}
                : new Color[] {LIGHT, LIGHT, LIGHT, LIGHT};
        button(g, x, y - 18, labels[0], colors[0]);
        button(g, x + 18, y, labels[1], colors[1]);
        button(g, x, y + 18, labels[2], colors[2]);
        button(g, x - 18, y, labels[3], colors[3]);
    }

    private static void button(Graphics2D g, int x, int y, String text, Color color) {
        g.setColor(OUTLINE);
        g.fillOval(x - 9, y - 9, 18, 18);
        g.setColor(new Color(62, 68, 76));
        g.fillOval(x - 7, y - 7, 14, 14);
        g.setColor(color);
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        int width = g.getFontMetrics().stringWidth(text);
        g.drawString(text, x - width / 2, y + 4);
    }

    private static void smallButton(Graphics2D g, int x, int y) {
        g.setColor(OUTLINE);
        g.fillOval(x - 5, y - 5, 10, 10);
        g.setColor(new Color(110, 117, 125));
        g.drawOval(x - 4, y - 4, 8, 8);
    }
}
