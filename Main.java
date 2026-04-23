import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

class LogEntry {
    String timestamp;
    String userId;
    String action;

    LogEntry(String t, String u, String a) {
        timestamp = t;
        userId = u;
        action = a;
    }
}

class ActivityAggregator {
    Map<String, Integer> map = new ConcurrentHashMap<>();

    public void add(String user) {
        if (map.containsKey(user)) {
            map.put(user, map.get(user) + 1);
        } else {
            map.put(user, 1);
        }
    }

    public Map<String, Integer> get() {
        return map;
    }
}

class LogProcessor implements Runnable {

    File file;
    ActivityAggregator ag;

    LogProcessor(File f, ActivityAggregator a) {
        file = f;
        ag = a;
    }

    public void run() {
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            String line;

            while ((line = br.readLine()) != null) {
                String[] p = line.split(" ");

                if (p.length < 3) continue;

                String u = p[1];

                ag.add(u);
            }

            br.close();
        } catch (Exception e) {
            System.out.println("error " + file.getName());
        }
    }
}

class ReportGenerator {

    public static void write(Map<String, Integer> m) {
        try {
            BufferedWriter bw = new BufferedWriter(new FileWriter("report.txt"));

            bw.write("===== USER ACTIVITY REPORT =====\n");

            for (String k : m.keySet()) {
                bw.write(k + ": " + m.get(k) + " actions\n");
            }

            bw.close();
        } catch (Exception e) {
            System.out.println("write error");
        }
    }
}

public class Main {

    public static void main(String[] args) {

        File dir = new File("logs");

        if (!dir.exists()) {
            System.out.println("folder not found");
            return;
        }

        File[] files = dir.listFiles();

        if (files == null || files.length == 0) {
            System.out.println("no files");
            return;
        }

        ActivityAggregator ag = new ActivityAggregator();

        List<Thread> list = new ArrayList<>();

        for (File f : files) {
            Thread t = new Thread(new LogProcessor(f, ag));
            list.add(t);
            t.start();
        }

        for (Thread t : list) {
            try {
                t.join();
            } catch (Exception e) {
            }
        }

        ReportGenerator.write(ag.get());

        System.out.println("done");
    }
}