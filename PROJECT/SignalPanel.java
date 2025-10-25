import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

public class SignalPanel extends JPanel {

    private final PlotData plotData;
    private final String bits;
    private final int PADDING = 50;

    public SignalPanel(PlotData plotData, String bits) {
        this.plotData = plotData;
        this.bits = bits;
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int panelWidth = getWidth();
        int panelHeight = getHeight();
        double xScale = (double) (panelWidth - 2 * PADDING) / bits.length();
        double yScale = (double) (panelHeight - 2 * PADDING) / 4.0; 
        int xOrigin = PADDING;
        int yOrigin = panelHeight / 2;

        // --- Draw Axes ---
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(2));
        g2.drawLine(PADDING, yOrigin, panelWidth - PADDING, yOrigin); // X-axis
        g2.drawLine(xOrigin, PADDING, xOrigin, panelHeight - PADDING); // Y-axis

        // --- Draw Axis Labels and Grid ---
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        g2.drawString(" 0V", xOrigin - 25, yOrigin + 5);
        g2.drawString("+1V", xOrigin - 25, (int) (yOrigin - 1.0 * yScale));
        g2.drawString("-1V", xOrigin - 25, (int) (yOrigin + 1.0 * yScale));
        g2.drawString("Time", panelWidth - PADDING - 15, yOrigin + 20);

        g2.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10.0f, new float[]{3.0f}, 0.0f));

        for (int i = 0; i <= bits.length(); i++) {
            int xPos = xOrigin + (int) (i * xScale);
            g2.setColor(Color.LIGHT_GRAY);
            g2.drawLine(xPos, PADDING, xPos, panelHeight - PADDING); // Grid line

            g2.setColor(Color.BLACK);
            g2.drawString(Integer.toString(i), xPos - 3, yOrigin + 20); // X-axis number

            if (i < bits.length()) {
                g2.setFont(new Font("Arial", Font.BOLD, 16));
                String bitLabel = String.valueOf(bits.charAt(i));
                int textWidth = g2.getFontMetrics().stringWidth(bitLabel);
                g2.drawString(bitLabel, xOrigin + (int) ((i + 0.5) * xScale) - (textWidth / 2), PADDING - 10);
                g2.setFont(new Font("Arial", Font.PLAIN, 12));
            }
        }

        // --- Plot the Signal ---
        g2.setColor(Color.BLUE);
        g2.setStroke(new BasicStroke(3));
        int[] xPoints = new int[plotData.x().size()];
        int[] yPoints = new int[plotData.y().size()];

        for (int i = 0; i < plotData.x().size(); i++) {
            xPoints[i] = xOrigin + (int) (plotData.x().get(i) * xScale);
            yPoints[i] = yOrigin - (int) (plotData.y().get(i) * yScale);
        }
        g2.drawPolyline(xPoints, yPoints, xPoints.length);
    }
}