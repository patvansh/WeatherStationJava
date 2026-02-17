import java.io.*;
import java.util.*;
import javax.swing.JFileChooser;

class Stats {
    double min, max, sum;
    int count;

    public Stats(double temp) {
        min = temp;
        max = temp;
        sum = temp;
        count = 1;
    }

    public void update(double temp) {
        if (temp < min) min = temp;
        if (temp > max) max = temp;
        sum += temp;
        count++;
    }

    public double mean() {
        return sum / count;
    }
}

public class StationTemperatureApp {

    public static void main(String[] args) {

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Select weather_stations.csv");

        if (chooser.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) {
            System.out.println("No file selected.");
            return;
        }

        File file = chooser.getSelectedFile();
        HashMap<String, Stats> map = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new InputStreamReader(new FileInputStream(file), "UTF-8"))) {

            String line;

            while ((line = br.readLine()) != null) {

                if (!line.contains(";")) continue;

                try {
                    String[] parts = line.split(";");
                    String station = parts[0].trim();
                    double temp = Double.parseDouble(parts[1].trim());

                    if (!map.containsKey(station))
                        map.put(station, new Stats(temp));
                    else
                        map.get(station).update(temp);

                } catch (Exception ignored) {
                    // skip bad rows safely
                }
            }

        } catch (Exception e) {
            System.out.println("Cannot read file format.");
            return;
        }

        TreeMap<String, Stats> sorted = new TreeMap<>(map);

        System.out.println("\nStation = Min/Mean/Max\n");

        for (String station : sorted.keySet()) {
            Stats s = sorted.get(station);
            System.out.printf("%s = %.1f/%.1f/%.1f\n",
                    station, s.min, s.mean(), s.max);
        }
    }
}

