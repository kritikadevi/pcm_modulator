import java.util.List;
import java.util.Scanner;
import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class DigitalSignalGenerator {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        String dataStream = "";

        // --- 0. ASK FOR INPUT TYPE ---
        System.out.println("--- Digital Signal Generator ---");
        System.out.println("Select input type:");
        System.out.println("  1. Digital (Enter binary string)");
        System.out.println("  2. Analog (Generate from PCM/DM)");
        System.out.print("Choice: ");
        String inputType = scanner.nextLine();

        if (inputType.equals("1")) {
            System.out.println("Enter a binary data stream (e.g., 0100000001):");
            dataStream = scanner.nextLine();
        } else if (inputType.equals("2")) {
            System.out.println("Select modulation (1) PCM or (2) DM:");
            System.out.print("Choice: ");
            String modChoice = scanner.nextLine();
            if (modChoice.equals("1")) {
                dataStream = AnalogModulator.generatePCM(scanner);
            } else if (modChoice.equals("2")) {
                dataStream = AnalogModulator.generateDM(scanner);
            } else {
                System.out.println("Invalid modulation choice. Exiting.");
            }
            System.out.println("Generated data: " + dataStream);
        } else {
            System.out.println("Invalid input type. Exiting.");
            scanner.close();
            return;
        }

        if (dataStream.isEmpty() || !dataStream.matches("[01]+")) {
            System.out.println("Invalid or empty binary string. Exiting.");
            scanner.close();
            return;
        }

        // --- 2. Find and Show Longest Palindrome ---
        String palindrome = findLongestPalindrome(dataStream);
        System.out.println("\nOriginal Data:      " + dataStream);
        System.out.println("Longest Palindrome: " + palindrome + " (Length: " + palindrome.length() + ")");

        // --- 3. Ask for Encoding Scheme ---
        System.out.println("\nSelect Line Coding Scheme:");
        System.out.println("  1. NRZ-L");
        System.out.println("  2. NRZ-I");
        System.out.println("  3. Manchester");
        System.out.println("  4. Differential Manchester");
        System.out.println("  5. AMI (with optional scrambling)");
        System.out.print("Enter choice: ");
        String choice = scanner.nextLine();

        PlotData plotData = null;
        String title = "Encoded Signal";

        // --- 4. Route to the Correct Encoder ---
        switch (choice) {
            case "1":
                plotData = LineEncoder.encodeNrzL(dataStream);
                title = "NRZ-L";
                break;
            case "2":
                plotData = LineEncoder.encodeNrzI(dataStream);
                title = "NRZ-I";
                break;
            case "3":
                plotData = LineEncoder.encodeManchester(dataStream);
                title = "Manchester";
                break;
            case "4":
                plotData = LineEncoder.encodeDiffManchester(dataStream);
                title = "Differential Manchester";
                break;
            case "5":
                title = "AMI";
                List<Double> amiLevels = LineEncoder.encodeAmi(dataStream);
                List<Double> finalLevels = amiLevels;

                System.out.println("Do you want scrambling? (y/n):");
                String scrambleChoice = scanner.nextLine().toLowerCase();
                
                if (scrambleChoice.equals("y")) {
                    System.out.println("Scrambling (1) B8ZS or (2) HDB3?");
                    String scrambleType = scanner.nextLine();
                    
                    if (scrambleType.equals("1")) {
                        title = "AMI with B8ZS";
                        finalLevels = LineEncoder.scrambleB8ZS(amiLevels);
                    } else if (scrambleType.equals("2")) {
                        title = "AMI with HDB3";
                        finalLevels = LineEncoder.scrambleHDB3(amiLevels);
                    }
                }
                plotData = LineEncoder.createPlotFromVoltages(finalLevels);
                break;
            default:
                System.out.println("Invalid choice.");
                break;
        }

 // --- 5. Plot the Results ---
if (plotData != null) {
    final PlotData finalPlotData = plotData;
    final String finalTitle = title + ": " + dataStream;
    final String finalDataStream = dataStream; // <-- ADD THIS LINE

    SwingUtilities.invokeLater(() -> {
        createAndShowGui(finalPlotData, finalDataStream, finalTitle); // <-- FIX THIS LINE
    });
}     
        // --- 6. Extra Credit: Decoder ---
        // TO-DO: Ask user if they want to decode.
        // If yes, call a new 'Decoder.decode(plotData)' function.
        // That function must analyze the (x,y) points, not the original 'dataStream'.

        scanner.close();
    }

    /**
     * Creates and displays the JFrame window with the signal plot.
     */
    private static void createAndShowGui(PlotData plotData, String bits, String title) {
        JFrame frame = new JFrame(title);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        SignalPanel signalPanel = new SignalPanel(plotData, bits);
        frame.add(signalPanel);
        frame.setSize(1000, 400); // Made window wider
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    /**
     * Finds the longest palindromic substring in a binary string (O(n^2)).
     */
    public static String findLongestPalindrome(String s) {
        int n = s.length();
        boolean[][] dp = new boolean[n][n];
        int start = 0;
        int maxLength = 1;

        for (int i = 0; i < n; i++) dp[i][i] = true;

        for (int i = 0; i < n - 1; i++) {
            if (s.charAt(i) == s.charAt(i + 1)) {
                dp[i][i + 1] = true;
                start = i;
                maxLength = 2;
            }
        }

        for (int length = 3; length <= n; length++) {
            for (int i = 0; i <= n - length; i++) {
                int j = i + length - 1;
                if (dp[i + 1][j - 1] && s.charAt(i) == s.charAt(j)) {
                    dp[i][j] = true;
                    if (length > maxLength) {
                        start = i;
                        maxLength = length;
                    }
                }
            }
        }
        return s.substring(start, start + maxLength);
    }
}