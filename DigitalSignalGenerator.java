import java.util.*;

public class DigitalSignalGenerator {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.println("Enter 1 for Digital Input (Line Coding) or 2 for Analog Input (PCM/DM):");
        int type = sc.nextInt();

        if (type == 1) {
            handleLineCoding(sc);
        } else {
            handleAnalogCoding(sc);
        }
    }

    // -------------------------------------
    // 1️⃣  LINE CODING SECTION
    // -------------------------------------
    static void handleLineCoding(Scanner sc) {
        System.out.println("Enter binary data stream (e.g., 1011001): ");
        String data = sc.next();

        System.out.println("\nChoose Line Coding Scheme:");
        System.out.println("1. NRZ-L\n2. NRZ-I\n3. Manchester\n4. Differential Manchester\n5. AMI\n6. B8ZS\n7. HDB3");
        int choice = sc.nextInt();

        List<Integer> encoded = new ArrayList<>();

        switch (choice) {
            case 1: encoded = nrzl(data); break;
            case 2: encoded = nrzi(data); break;
            case 3: encoded = manchester(data); break;
            case 4: encoded = differentialManchester(data); break;
            case 5: encoded = ami(data); break;
            case 6: encoded = b8zs(data); break;
            case 7: encoded = hdb3(data); break;
            default: System.out.println("Invalid Choice!");
        }

        System.out.println("\nEncoded Signal: " + encoded);

        System.out.println("\nDo you want to decode this signal? (y/n)");
        char ans = sc.next().charAt(0);
        if (ans == 'y' || ans == 'Y') {
            System.out.println("Decoded Data: " + decode(choice, encoded));
        }
    }

    // Decoders for main schemes
    static String decode(int scheme, List<Integer> signal) {
        StringBuilder data = new StringBuilder();

        switch (scheme) {
            case 1: // NRZ-L
                for (int x : signal) data.append(x == 1 ? '1' : '0');
                break;

            case 2: // NRZ-I
                int last = 1;
                for (int x : signal) {
                    if (x != last) data.append('1');
                    else data.append('0');
                    last = x;
                }
                break;

            case 3: // Manchester
                for (int i = 0; i < signal.size(); i += 2) {
                    int first = signal.get(i);
                    int second = signal.get(i + 1);
                    data.append((first == -1 && second == 1) ? '1' : '0');
                }
                break;

            case 4: // Differential Manchester
                int prev = 1;
                for (int i = 0; i < signal.size(); i += 2) {
                    int first = signal.get(i);
                    data.append((first == prev) ? '1' : '0');
                    prev = signal.get(i + 1);
                }
                break;

            case 5: // AMI
                for (int x : signal) data.append(x == 0 ? '0' : '1');
                break;

            default:
                data.append("(Decoder not implemented for B8ZS/HDB3)");
        }
        return data.toString();
    }

    // LINE CODING METHODS
    static List<Integer> nrzl(String data) {
        List<Integer> signal = new ArrayList<>();
        for (char bit : data.toCharArray()) signal.add(bit == '1' ? 1 : -1);
        return signal;
    }

    static List<Integer> nrzi(String data) {
        List<Integer> signal = new ArrayList<>();
        int last = 1;
        for (char bit : data.toCharArray()) {
            if (bit == '1') last = -last;
            signal.add(last);
        }
        return signal;
    }

    static List<Integer> manchester(String data) {
        List<Integer> signal = new ArrayList<>();
        for (char bit : data.toCharArray()) {
            if (bit == '1') { signal.add(-1); signal.add(1); }
            else { signal.add(1); signal.add(-1); }
        }
        return signal;
    }

    static List<Integer> differentialManchester(String data) {
        List<Integer> signal = new ArrayList<>();
        int last = 1;
        for (char bit : data.toCharArray()) {
            if (bit == '0') last = -last;
            signal.add(last);
            signal.add(-last);
        }
        return signal;
    }

    static List<Integer> ami(String data) {
        List<Integer> signal = new ArrayList<>();
        int last = -1;
        for (char bit : data.toCharArray()) {
            if (bit == '1') { last = -last; signal.add(last); }
            else signal.add(0);
        }
        return signal;
    }

    static List<Integer> b8zs(String data) {
        List<Integer> amiSignal = ami(data);
        List<Integer> result = new ArrayList<>(amiSignal);
        for (int i = 0; i <= result.size() - 8; i++) {
            boolean allZero = true;
            for (int j = 0; j < 8; j++) if (result.get(i + j) != 0) allZero = false;
            if (allZero) {
                int polarity = (i > 0) ? result.get(i - 1) : 1;
                int violation = -polarity;
                int[] pattern = {0,0,0,polarity,violation,0,violation,polarity};
                for (int j = 0; j < 8; j++) result.set(i + j, pattern[j]);
            }
        }
        return result;
    }

    static List<Integer> hdb3(String data) {
        List<Integer> amiSignal = ami(data);
        List<Integer> result = new ArrayList<>(amiSignal);
        int zeroCount = 0, polarity = 1, pulseCount = 0;

        for (int i = 0; i < result.size(); i++) {
            if (result.get(i) == 0) zeroCount++;
            else {
                pulseCount++;
                zeroCount = 0;
                polarity = result.get(i);
            }
            if (zeroCount == 4) {
                if (pulseCount % 2 == 0) {
                    result.set(i - 3, polarity);
                    result.set(i, polarity);
                } else {
                    result.set(i, -polarity);
                }
                zeroCount = 0;
                pulseCount = 0;
            }
        }
        return result;
    }

    // -------------------------------------
    // 2️⃣  PCM & DELTA MODULATION SECTION
    // -------------------------------------
    static void handleAnalogCoding(Scanner sc) {
        System.out.println("Enter number of samples:");
        int n = sc.nextInt();
        double[] samples = new double[n];

        System.out.println("Enter amplitude samples (e.g., 1.0 2.5 3.0 ...):");
        for (int i = 0; i < n; i++) samples[i] = sc.nextDouble();

        System.out.println("\nChoose scheme:\n1. PCM\n2. Delta Modulation");
        int choice = sc.nextInt();

        if (choice == 1) {
            String[] pcm = pcmEncode(samples, 4); // 4-bit quantization
            System.out.println("\nPCM Encoded Output:");
            for (String s : pcm) System.out.print(s + " ");
        } else {
            List<Integer> dm = deltaModulate(samples, 0.5);
            System.out.println("\nDelta Modulated Output:");
            System.out.println(dm);
        }
    }

    // PCM Encoder
    static String[] pcmEncode(double[] samples, int bits) {
        int levels = (int) Math.pow(2, bits);
        double max = Arrays.stream(samples).max().getAsDouble();
        double min = Arrays.stream(samples).min().getAsDouble();
        double step = (max - min) / (levels - 1);

        String[] encoded = new String[samples.length];
        for (int i = 0; i < samples.length; i++) {
            int level = (int) Math.round((samples[i] - min) / step);
            encoded[i] = String.format("%" + bits + "s", Integer.toBinaryString(level)).replace(' ', '0');
        }
        return encoded;
    }

    // Delta Modulation
    static List<Integer> deltaModulate(double[] samples, double delta) {
        List<Integer> output = new ArrayList<>();
        double last = samples[0];
        for (int i = 1; i < samples.length; i++) {
            if (samples[i] > last) {
                output.add(1);
                last += delta;
            } else {
                output.add(0);
                last -= delta;
            }
        }
        return output;
    }
}