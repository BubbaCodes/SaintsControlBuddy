import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;

public class GenerateControllerIcons {
    private static final int SIZE = 32;
    private static final Color BACKGROUND = new Color(48, 55, 68);
    private static final Color OUTLINE = new Color(220, 226, 232);
    private static final Font LARGE = new Font(Font.SANS_SERIF, Font.BOLD, 18);
    private static final Font SMALL = new Font(Font.SANS_SERIF, Font.BOLD, 12);

    public static void main(String[] args) throws IOException {
        String[][] labels = {
                {"A", "B", "X", "Y", "LB", "RB", "LT", "RT", "LS", "RS", "M", "V"},
                {"cross", "circle", "square", "triangle", "L1", "R1", "L2", "R2", "L3", "R3", "OPT", "SH"},
                {"B", "A", "Y", "X", "L", "R", "ZL", "ZR", "LS", "RS", "+", "-"}
        };
        Color[] xbox = {new Color(37, 134, 54), new Color(198, 51, 55),
                new Color(32, 114, 183), new Color(206, 155, 22)};
        Color[] playstation = {new Color(128, 184, 239), new Color(240, 143, 158),
                new Color(230, 161, 212), new Color(120, 217, 182)};
        BufferedImage image = new BufferedImage(12 * SIZE, 4 * SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(2));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 12; col++) {
                int x = col * SIZE;
                int y = row * SIZE;
                boolean face = col < 4;
                g.setColor(row == 0 && face ? xbox[col] : BACKGROUND);
                if (face) {
                    g.fillOval(x + 2, y + 2, 28, 28);
                    g.setColor(OUTLINE);
                    g.drawOval(x + 2, y + 2, 28, 28);
                } else {
                    g.fillRoundRect(x + 2, y + 5, 28, 22, 6, 6);
                    g.setColor(OUTLINE);
                    g.drawRoundRect(x + 2, y + 5, 28, 22, 6, 6);
                }
                if (row == 1 && face) {
                    g.setColor(playstation[col]);
                    switch (col) {
                        case 0 -> { g.drawLine(x + 10, y + 10, x + 22, y + 22); g.drawLine(x + 22, y + 10, x + 10, y + 22); }
                        case 1 -> g.drawOval(x + 9, y + 9, 14, 14);
                        case 2 -> g.drawRect(x + 9, y + 9, 14, 14);
                        case 3 -> g.drawPolygon(new int[] {x + 16, x + 24, x + 8}, new int[] {y + 8, y + 23, y + 23}, 3);
                    }
                } else {
                    drawText(g, labels[row][col], face ? LARGE : SMALL, x, y);
                }
            }
        }
        String[] common = {"^", "v", "<", ">", "LS", "RS"};
        for (int col = 0; col < common.length; col++) {
            int x = col * SIZE;
            int y = 3 * SIZE;
            g.setColor(BACKGROUND);
            g.fillOval(x + 2, y + 2, 28, 28);
            g.setColor(OUTLINE);
            g.drawOval(x + 2, y + 2, 28, 28);
            drawText(g, common[col], col < 4 ? LARGE : SMALL, x, y);
        }
        g.dispose();
        Path target = Path.of("common", "src", "main", "resources", "assets", "saintscontrolbuddy",
                "textures", "font", "controller_icons.png");
        Files.createDirectories(target.getParent());
        if (!ImageIO.write(image, "png", target.toFile())) {
            throw new IOException("No PNG writer available");
        }
    }

    private static void drawText(Graphics2D g, String text, Font font, int x, int y) {
        g.setFont(font);
        g.setColor(Color.WHITE);
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, x + (SIZE - metrics.stringWidth(text)) / 2,
                y + (SIZE - metrics.getHeight()) / 2 + metrics.getAscent());
    }
}
