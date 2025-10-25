import java.util.ArrayList;
import java.util.List;

public class LineEncoder {

    /**
     * Helper function to turn a list of voltage levels (one per bit)
     * into PlotData for drawing.
     */
    public static PlotData createPlotFromVoltages(List<Double> voltages) {
        List<Double> x = new ArrayList<>();
        List<Double> y = new ArrayList<>();

        for (int i = 0; i < voltages.size(); i++) {
            double level = voltages.get(i);
            x.add((double) i);
            y.add(level);
            x.add((double) i + 1);
            y.add(level);
        }
        return new PlotData(x, y);
    }

    // --- ENCODER IMPLEMENTATIONS ---

    public static PlotData encodeNrzL(String bits) {
        List<Double> voltages = new ArrayList<>();
        for (char bit : bits.toCharArray()) {
            voltages.add(bit == '1' ? 1.0 : -1.0);
        }
        return createPlotFromVoltages(voltages);
    }

    public static PlotData encodeNrzI(String bits) {
        List<Double> voltages = new ArrayList<>();
        double lastLevel = 1.0; // Assume we start High
        
        for (int i = 0; i < bits.length(); i++) {
            if (bits.charAt(i) == '1') {
                lastLevel = -lastLevel; // '1' = Invert
            }
            // '0' = Stay the same
            voltages.add(lastLevel);
        }
        return createPlotFromVoltages(voltages);
    }

    public static PlotData encodeManchester(String bits) {
        List<Double> x = new ArrayList<>();
        List<Double> y = new ArrayList<>();

        for (int i = 0; i < bits.length(); i++) {
            if (bits.charAt(i) == '0') {
                // 0 is High-to-Low
                x.add((double) i);      y.add(1.0);
                x.add(i + 0.5);         y.add(1.0);
                x.add(i + 0.5);         y.add(-1.0);
                x.add((double) i + 1);  y.add(-1.0);
            } else {
                // 1 is Low-to-High
                x.add((double) i);      y.add(-1.0);
                x.add(i + 0.5);         y.add(-1.0);
                x.add(i + 0.5);         y.add(1.0);
                x.add((double) i + 1);  y.add(1.0);
            }
        }
        return new PlotData(x, y);
    }

    public static PlotData encodeDiffManchester(String bits) {
        List<Double> x = new ArrayList<>();
        List<Double> y = new ArrayList<>();
        double lastLevel = 1.0; // Assume last bit ended High

        for (int i = 0; i < bits.length(); i++) {
            if (bits.charAt(i) == '0') {
                // '0' = Transition at START and MIDDLE
                lastLevel = -lastLevel;
                x.add((double) i);      y.add(lastLevel);
                x.add(i + 0.5);         y.add(lastLevel);
                lastLevel = -lastLevel;
                x.add(i + 0.5);         y.add(lastLevel);
                x.add((double) i + 1);  y.add(lastLevel);
            } else {
                // '1' = Transition ONLY in the MIDDLE
                x.add((double) i);      y.add(lastLevel);
                x.add(i + 0.5);         y.add(lastLevel);
                lastLevel = -lastLevel;
                x.add(i + 0.5);         y.add(lastLevel);
                x.add((double) i + 1);  y.add(lastLevel);
            }
        }
        return new PlotData(x, y);
    }

    public static List<Double> encodeAmi(String bits) {
        List<Double> voltages = new ArrayList<>();
        boolean lastPulseWasPositive = false;

        for (char bit : bits.toCharArray()) {
            if (bit == '0') {
                voltages.add(0.0);
            } else {
                if (lastPulseWasPositive) {
                    voltages.add(-1.0);
                    lastPulseWasPositive = false;
                } else {
                    voltages.add(1.0);
                    lastPulseWasPositive = true;
                }
            }
        }
        return voltages;
    }

    // --- SCRAMBLING IMPLEMENTATIONS ---

    public static List<Double> scrambleB8ZS(List<Double> amiVoltages) {
        List<Double> scrambled = new ArrayList<>(amiVoltages);
        double lastPulse = -1.0; // Default for case where stream starts with 8 zeros.
        for (int i = 0; i <= scrambled.size() - 8; i++) {
            boolean eightZeros = true;
            for (int j = 0; j < 8; j++) {
                if (scrambled.get(i + j) != 0.0) {
                    eightZeros = false;
                    break;
                }
            }

            if (eightZeros) {
                // Correctly find the last pulse *before* this 8-zero sequence
                lastPulse = -1.0; // Default if no pulse came before
                for (int k = i - 1; k >= 0; k--) {
                    if (scrambled.get(k) != 0.0) {
                        lastPulse = scrambled.get(k);
                        break;
                    }
                }
                // Found 8 zeros, apply 000VB0VB
                double V = lastPulse;
                double B = -lastPulse;

                scrambled.set(i + 3, V);
                scrambled.set(i + 4, B);
                scrambled.set(i + 6, V);
                scrambled.set(i + 7, B);
                
                // The last pulse for the *next* substitution is now B
                lastPulse = B; 
                i = i + 7; // Skip remaining bits of the substitution
            }
        }
        return scrambled;
    }

    public static List<Double> scrambleHDB3(List<Double> amiVoltages) {
        System.out.println("HDB3 scrambling is not implemented.");
        // TO-DO: Implement HDB3 logic here
        // 1. Keep track of 'lastPulse' polarity (like B8ZS).
        // 2. Keep track of 'parity' (number of '1's since last substitution).
        // 3. Loop and find "0000".
        // 4. If "0000" found:
        //    a. If parity is ODD: Replace with "000V". Update lastPulse = V.
        //    b. If parity is EVEN: Replace with "B00V". Update lastPulse = V.
        //    c. Reset parity count to 0.
        // 5. If a '1' is found, update lastPulse and increment parity.
        return amiVoltages; // Return unmodified list for now
    }
}