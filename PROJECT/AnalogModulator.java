import java.util.Scanner;

public class AnalogModulator {

    /**
     * TO-DO: Implement Pulse Code Modulation.
     */
  /**
     * Generates a binary string using Pulse Code Modulation (PCM).
     */
    public static String generatePCM(Scanner scanner) {
        System.out.println("--- PCM Generation ---");

        // 1. Get parameters from the user
        System.out.print("Enter Amplitude (e.g., 5.0): ");
        double amplitude = scanner.nextDouble();
        System.out.print("Enter Frequency (e.g., 2.0 Hz): ");
        double frequency = scanner.nextDouble();
        System.out.print("Enter Duration (e.g., 1.0 second): ");
        double duration = scanner.nextDouble();
        System.out.print("Enter Sample Rate (e.g., 20 samples/sec): ");
        int sampleRate = scanner.nextInt();
        System.out.print("Enter Quantization Bits (e.g., 3 bits for 8 levels): ");
        int quantBits = scanner.nextInt();
        scanner.nextLine(); // Consume the newline character

        int numSamples = (int)(duration * sampleRate);
        int numLevels = (int)Math.pow(2, quantBits);
        double maxVolt = amplitude;
        double minVolt = -amplitude;
        // Calculate the size of each quantization "step"
        double stepSize = (maxVolt - minVolt) / numLevels;

        StringBuilder bitStream = new StringBuilder();
        System.out.println("Generating " + numSamples + " samples...");

        for (int i = 0; i < numSamples; i++) {
            // --- Step 1: Sample the signal ---
            // Calculate the time for the current sample
            double time = i / (double)sampleRate;
            // Get the analog voltage at that exact time
            double sample = amplitude * Math.sin(2 * Math.PI * frequency * time);

            // --- Step 2: Quantize the sample ---
            // Find which quantization level the sample falls into
            // We shift the sample from [-A, +A] to [0, 2A]
            int level = (int)((sample - minVolt) / stepSize);
            
            // Clamp the level to be within [0, numLevels-1]
            if (level >= numLevels) level = numLevels - 1;
            if (level < 0) level = 0;

            // --- Step 3: Encode the level to binary ---
            String binaryLevel = Integer.toBinaryString(level);
            
            // Pad with leading zeros to match the number of quantBits
            // e.g., if quantBits=3 and level=1, binaryLevel="1" -> "001"
            String paddedBinary = String.format("%" + quantBits + "s", binaryLevel).replace(' ', '0');
            
            bitStream.append(paddedBinary);
        }
        
        System.out.println("Resulting bit stream length: " + bitStream.length());
        return bitStream.toString();
    }
    /**
     * TO-DO: Implement Delta Modulation.
     */
    public static String generateDM(Scanner scanner) {
        System.out.println("--- Delta Modulation Generation ---");
        System.out.println("DM is not implemented. Returning dummy data.");
        // TO-DO: Ask user for Amplitude, Frequency, Duration, Sample Rate, Step Size
        // 1. Create a sine wave.
        // 2. Create a "staircase" approximation.
        // 3. At each sample, if (signal > staircase), output '1' and increase staircase.
        // 4. If (signal < staircase), output '0' and decrease staircase.
        return "1101001110"; // Return dummy data
    }
}