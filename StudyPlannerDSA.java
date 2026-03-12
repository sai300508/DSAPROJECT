import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Scanner;
import java.util.Set;
import java.util.Stack;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public class StudyPlannerDSA {

    /* ====================================================
       TASK  (stored in LinkedList)
       ==================================================== */
    static class Task implements Comparable<Task> {
        int id;
        String title;
        String subject;
        String priority;
        String due;
        boolean done;

        Task(int id, String title, String subject, String priority, String due) {
            this.id       = id;
            this.title    = title;
            this.subject  = subject;
            this.priority = priority;
            this.due      = (due == null) ? "" : due;
            this.done     = false;
        }

        int prioRank() {
            if (priority.equals("high")) return 1;
            if (priority.equals("low"))  return 3;
            return 2;
        }

        public int compareTo(Task other) {
            return this.prioRank() - other.prioRank();
        }

        public String toString() {
            String status = done ? "[v]" : "[ ]";
            String dueStr = due.isEmpty() ? "---" : due;
            return status + " #" + id + "  " + padRight(title, 32)
                 + "  " + padRight(subject, 10)
                 + "  " + padRight(priority, 4)
                 + "  due:" + dueStr;
        }
    }

    /* ====================================================
       SUBJECT  (stored in ArrayList)
       ==================================================== */
    static class Subject {
        String name;
        double hours;
        double target;
        String color;

        Subject(String name, double hours, double target, String color) {
            this.name   = name;
            this.hours  = hours;
            this.target = target;
            this.color  = color;
        }

        int percentage() {
            int p = (int) Math.round(hours / target * 100);
            return p > 100 ? 100 : p;
        }

        String bar() {
            int filled = percentage() / 5;
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < 20; i++) {
                sb.append(i < filled ? "#" : "-");
            }
            sb.append("] ").append(percentage()).append("%");
            return sb.toString();
        }

        public String toString() {
            return padRight(name, 12) + "  " + bar()
                 + "  (" + hours + "h / " + (int)target + "h)";
        }
    }

    /* ====================================================
       CALENDAR EVENT  (stored in HashMap)
       ==================================================== */
    static class CalEvent {
        String date;
        String name;
        String color;

        CalEvent(String date, String name, String color) {
            this.date  = date;
            this.name  = name;
            this.color = color;
        }
    }

    /* ====================================================
       GLOBAL DATA STORES
       ==================================================== */
    static LinkedList<Task>                   taskList    = new LinkedList<Task>();
    static ArrayList<Subject>                 subjects    = new ArrayList<Subject>();
    static HashMap<String, List<CalEvent>>    calendar    = new HashMap<String, List<CalEvent>>();
    static Stack<Task>                        undoStack   = new Stack<Task>();
    static Queue<String>                      notifQueue  = new LinkedList<String>();
    static PriorityQueue<Task>                urgentPQ    = new PriorityQueue<Task>();
    static HashMap<String, Integer>           pomoRecord  = new HashMap<String, Integer>();
    static int[]                              weeklyHours = {1, 3, 2, 4, 2, 1, 0};
    static int  nextId  = 1;
    static Scanner sc   = new Scanner(System.in);

    /* ====================================================
       MAIN
       ==================================================== */
    public static void main(String[] args) {
        seedData();
        banner();
        mainMenu();
    }

    /* ====================================================
       SEED DATA
       ==================================================== */
    static void seedData() {
        subjects.add(new Subject("Maths",   3,  20, "BLUE"));
        subjects.add(new Subject("Science", 5,  15, "GREEN"));
        subjects.add(new Subject("English", 4,  12, "PURPLE"));

        mkTask("Solve quadratic equations", "Maths",   "high", "2026-03-15");
        mkTask("Read Chapter 5 Biology",    "Science", "med",  "2026-03-13");
        mkTask("Write essay draft",         "English", "low",  "2026-03-20");
        mkTask("Practice integration",      "Maths",   "med",  "2026-03-14");
        mkTask("Lab report submission",     "Science", "high", "2026-03-12");
        taskList.get(1).done = true;

        String today = LocalDate.now().toString();
        mkEvent(today,        "Maths Test",  "BLUE");
        mkEvent("2026-03-15", "Science Lab", "GREEN");
        mkEvent("2026-03-20", "Essay Due",   "PURPLE");

        pomoRecord.put(today,        3);
        pomoRecord.put("2026-03-11", 5);
        pomoRecord.put("2026-03-10", 4);

        notifQueue.offer("Maths Test is TODAY!");
        notifQueue.offer("Lab report due today -- submit ASAP!");
        notifQueue.offer("You have done 3 pomodoros today. Keep going!");
    }

    static void mkTask(String title, String subj, String prio, String due) {
        Task t = new Task(nextId++, title, subj, prio, due);
        taskList.addLast(t);
        urgentPQ.offer(new Task(t.id, t.title, t.subject, t.priority, t.due));
    }

    static void mkEvent(String date, String name, String color) {
        if (!calendar.containsKey(date)) {
            calendar.put(date, new ArrayList<CalEvent>());
        }
        calendar.get(date).add(new CalEvent(date, name, color));
    }

    /* ====================================================
       HELPERS
       ==================================================== */
    static String padRight(String s, int n) {
        if (s.length() >= n) return s.substring(0, n);
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < n) sb.append(' ');
        return sb.toString();
    }

    static void sep() {
        System.out.println("----------------------------------------------------------");
    }

    static void head(String s) {
        System.out.println();
        System.out.println("=== " + s + " ===");
    }

    static String ask(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    static void banner() {
        System.out.println();
        System.out.println("+================================================+");
        System.out.println("|   StudyFlow DSA  --  Java Terminal App         |");
        System.out.println("|   LinkedList | Stack | Queue | PQueue | HashMap |");
        System.out.println("|   BubbleSort | MergeSort | BinarySearch | Graph |");
        System.out.println("+================================================+");
    }

    /* ====================================================
       MAIN MENU
       ==================================================== */
    static void mainMenu() {
        while (true) {
            if (!notifQueue.isEmpty()) {
                System.out.println();
                System.out.println("  [ALERT] " + notifQueue.poll());
            }
            System.out.println();
            System.out.println("+------------------------------------------+");
            System.out.println("|             MAIN MENU                    |");
            System.out.println("|  1. Dashboard  (Stats)                   |");
            System.out.println("|  2. My Tasks   (LinkedList + PriorityQ)  |");
            System.out.println("|  3. Calendar   (HashMap)                 |");
            System.out.println("|  4. Progress   (ArrayList + Array)       |");
            System.out.println("|  5. Pomodoro   (HashMap)                 |");
            System.out.println("|  6. DSA Demos  (Sort/Search/Graph)       |");
            System.out.println("|  0. Exit                                 |");
            System.out.println("+------------------------------------------+");
            String ch = ask("  Choose: ");
            if      (ch.equals("1")) dashboard();
            else if (ch.equals("2")) taskMenu();
            else if (ch.equals("3")) calMenu();
            else if (ch.equals("4")) progressMenu();
            else if (ch.equals("5")) pomoMenu();
            else if (ch.equals("6")) dsaMenu();
            else if (ch.equals("0")) { System.out.println("\nGoodbye! Keep studying!\n"); return; }
            else System.out.println("  Invalid choice.");
        }
    }

    /* ====================================================
       1. DASHBOARD
       ==================================================== */
    static void dashboard() {
        head("DASHBOARD");
        int hour = LocalTime.now().getHour();
        String g = hour < 12 ? "Good morning" : hour < 18 ? "Good afternoon" : "Good evening";
        System.out.println("  " + g + ", Student!  |  Today: " + LocalDate.now());
        sep();

        int done = 0, pend = 0;
        for (Task t : taskList) { if (t.done) done++; else pend++; }

        int todayPomos = 0;
        String today = LocalDate.now().toString();
        if (pomoRecord.containsKey(today)) todayPomos = pomoRecord.get(today);

        int totalPomos = 0;
        for (int v : pomoRecord.values()) totalPomos += v;
        double hrs = Math.round(totalPomos * 25.0 / 60 * 10) / 10.0;

        System.out.println("  Tasks Done  : " + done);
        System.out.println("  Still To-Do : " + pend);
        System.out.println("  Pomodoros   : " + todayPomos + " today");
        System.out.println("  Study Hours : " + hrs + "h total");
        sep();

        System.out.println("  Subject Progress:");
        for (Subject s : subjects) System.out.println("  " + s);
        sep();

        System.out.println("  Next Up (PriorityQueue -- high first):");
        PriorityQueue<Task> copy = new PriorityQueue<Task>(urgentPQ);
        int shown = 0;
        while (!copy.isEmpty() && shown < 4) {
            Task t = copy.poll();
            if (!t.done) { System.out.println("  " + t); shown++; }
        }
    }

    /* ====================================================
       2. TASKS
       ==================================================== */
    static void taskMenu() {
        while (true) {
            head("MY TASKS  (LinkedList)");
            System.out.println("  1. View All Tasks");
            System.out.println("  2. Add Task          (LinkedList.addLast)");
            System.out.println("  3. Add Urgent Task   (LinkedList.addFirst)");
            System.out.println("  4. Toggle Done");
            System.out.println("  5. Delete Task");
            System.out.println("  6. Undo Delete       (Stack.pop)");
            System.out.println("  7. Priority View     (PriorityQueue)");
            System.out.println("  0. Back");
            String ch = ask("  Choose: ");
            if      (ch.equals("1")) viewAllTasks();
            else if (ch.equals("2")) doAddTask(false);
            else if (ch.equals("3")) doAddTask(true);
            else if (ch.equals("4")) doToggle();
            else if (ch.equals("5")) doDelete();
            else if (ch.equals("6")) doUndo();
            else if (ch.equals("7")) viewPQ();
            else if (ch.equals("0")) return;
            else System.out.println("  Invalid choice.");
        }
    }

    static void viewAllTasks() {
        head("ALL TASKS  -- " + taskList.size() + " items");
        if (taskList.isEmpty()) { System.out.println("  No tasks yet!"); return; }
        for (Task t : taskList) System.out.println("  " + t);
    }

    static void doAddTask(boolean urgent) {
        String title = ask("  Title    : ");
        if (title.isEmpty()) { System.out.println("  Title required."); return; }
        String subj = ask("  Subject  : ");
        String prio = ask("  Priority (high / med / low) [med]: ");
        if (!prio.equals("high") && !prio.equals("low")) prio = "med";
        String due  = ask("  Due date (YYYY-MM-DD or blank): ");

        Task t = new Task(nextId++, title, subj.isEmpty() ? "General" : subj, prio, due);
        if (urgent) taskList.addFirst(t);
        else        taskList.addLast(t);
        urgentPQ.offer(new Task(t.id, t.title, t.subject, t.priority, t.due));

        System.out.println("  Task added" + (urgent ? " at FRONT (urgent)." : "."));
    }

    static void doToggle() {
        viewAllTasks();
        String s = ask("  Task ID to toggle: ");
        try {
            int id = Integer.parseInt(s);
            for (Task t : taskList) {
                if (t.id == id) {
                    t.done = !t.done;
                    System.out.println("  Marked as " + (t.done ? "DONE [v]" : "PENDING [ ]"));
                    return;
                }
            }
            System.out.println("  ID not found.");
        } catch (NumberFormatException e) {
            System.out.println("  Invalid input.");
        }
    }

    static void doDelete() {
        viewAllTasks();
        String s = ask("  Task ID to delete: ");
        try {
            int id = Integer.parseInt(s);
            Task found = null;
            for (Task t : taskList) { if (t.id == id) { found = t; break; } }
            if (found != null) {
                undoStack.push(found);
                taskList.remove(found);
                System.out.println("  Deleted. Choose Undo to restore.");
            } else {
                System.out.println("  ID not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("  Invalid input.");
        }
    }

    static void doUndo() {
        if (undoStack.isEmpty()) { System.out.println("  Nothing to undo."); return; }
        Task t = undoStack.pop();
        taskList.addLast(t);
        System.out.println("  Restored: " + t.title);
    }

    static void viewPQ() {
        head("PRIORITY QUEUE  (Min-Heap: high -> med -> low)");
        PriorityQueue<Task> copy = new PriorityQueue<Task>(urgentPQ);
        int rank = 1;
        while (!copy.isEmpty()) System.out.println("  " + rank++ + ". " + copy.poll());
    }

    /* ====================================================
       3. CALENDAR
       ==================================================== */
    static void calMenu() {
        while (true) {
            head("CALENDAR  (HashMap<String, List<CalEvent>>)");
            System.out.println("  1. View Events on a Date");
            System.out.println("  2. View All Events");
            System.out.println("  3. Add Event");
            System.out.println("  0. Back");
            String ch = ask("  Choose: ");
            if (ch.equals("1")) {
                String date = ask("  Date (YYYY-MM-DD) [blank = today]: ");
                if (date.isEmpty()) date = LocalDate.now().toString();
                List<CalEvent> evs = calendar.get(date);
                if (evs == null || evs.isEmpty()) {
                    System.out.println("  No events on " + date);
                } else {
                    System.out.println("  Events on " + date + ":");
                    for (CalEvent e : evs) System.out.println("    * " + e.name + "  [" + e.color + "]");
                }
            } else if (ch.equals("2")) {
                head("ALL EVENTS");
                List<String> keys = new ArrayList<String>(calendar.keySet());
                Collections.sort(keys);
                for (String date : keys) {
                    System.out.println("  " + date);
                    for (CalEvent e : calendar.get(date))
                        System.out.println("    * " + e.name + "  [" + e.color + "]");
                }
            } else if (ch.equals("3")) {
                String date  = ask("  Date (YYYY-MM-DD): ");
                String name  = ask("  Event name: ");
                String color = ask("  Color (BLUE/GREEN/PURPLE/YELLOW): ");
                if (!name.isEmpty()) {
                    mkEvent(date.isEmpty() ? LocalDate.now().toString() : date,
                            name,
                            color.isEmpty() ? "BLUE" : color.toUpperCase());
                    System.out.println("  Event added.");
                }
            } else if (ch.equals("0")) {
                return;
            } else {
                System.out.println("  Invalid choice.");
            }
        }
    }

    /* ====================================================
       4. PROGRESS
       ==================================================== */
    static void progressMenu() {
        while (true) {
            head("PROGRESS");
            System.out.println("  1. View Subjects         (ArrayList)");
            System.out.println("  2. Add Subject");
            System.out.println("  3. Log Study Hours");
            System.out.println("  4. Weekly Bar Chart      (int[] Array)");
            System.out.println("  5. Task Completion");
            System.out.println("  0. Back");
            String ch = ask("  Choose: ");
            if (ch.equals("1")) {
                head("SUBJECTS");
                for (Subject s : subjects) System.out.println("  " + s);
            } else if (ch.equals("2")) {
                String name = ask("  Subject name  : ");
                if (name.isEmpty()) { System.out.println("  Name required."); continue; }
                String hs = ask("  Hours done    : ");
                String ts = ask("  Target hours  : ");
                double h = hs.isEmpty() ? 0 : Double.parseDouble(hs);
                double t = ts.isEmpty() ? 20 : Double.parseDouble(ts);
                String[] cols = {"BLUE","GREEN","PURPLE","ORANGE","RED"};
                subjects.add(new Subject(name, h, t, cols[subjects.size() % 5]));
                System.out.println("  Subject added.");
            } else if (ch.equals("3")) {
                for (int i = 0; i < subjects.size(); i++)
                    System.out.println("  " + i + ". " + subjects.get(i).name);
                String is = ask("  Index: ");
                String hs = ask("  Hours to add: ");
                try {
                    int idx    = Integer.parseInt(is);
                    double add = Double.parseDouble(hs);
                    subjects.get(idx).hours += add;
                    System.out.println("  Logged " + add + "h for " + subjects.get(idx).name);
                } catch (Exception e) { System.out.println("  Invalid input."); }
            } else if (ch.equals("4")) {
                weeklyChart();
            } else if (ch.equals("5")) {
                int done = 0;
                for (Task t : taskList) if (t.done) done++;
                int total = taskList.size();
                int pct   = total == 0 ? 0 : (int)(done * 100.0 / total);
                System.out.println("\n  Tasks: " + done + " / " + total);
                StringBuilder bar = new StringBuilder("  [");
                for (int i = 0; i < 20; i++) bar.append(i < pct / 5 ? "#" : "-");
                bar.append("] ").append(pct).append("%");
                System.out.println(bar.toString());
                System.out.println("  " + (pct >= 80 ? "Amazing!!" : pct >= 40 ? "Keep it up!" : "You can do it!"));
            } else if (ch.equals("0")) {
                return;
            } else {
                System.out.println("  Invalid choice.");
            }
        }
    }

    static void weeklyChart() {
        head("WEEKLY STUDY HOURS  (int[] Array)");
        String[] days = {"Mon","Tue","Wed","Thu","Fri","Sat","Sun"};
        int max = 1;
        for (int h : weeklyHours) if (h > max) max = h;
        int rows = 6;
        for (int row = rows; row >= 1; row--) {
            System.out.print("  ");
            for (int h : weeklyHours) {
                int bar = (int) Math.ceil((double) h / max * rows);
                System.out.print(bar >= row ? "###  " : "     ");
            }
            System.out.println();
        }
        System.out.print("  ");
        for (String d : days) System.out.printf("%-5s", d);
        System.out.println();
        System.out.print("  ");
        for (int h : weeklyHours) System.out.printf("%-5s", h + "h");
        System.out.println();
    }

    /* ====================================================
       5. POMODORO
       ==================================================== */
    static void pomoMenu() {
        head("POMODORO STATS  (HashMap<String, Integer>)");
        String today = LocalDate.now().toString();

        int tDay  = pomoRecord.containsKey(today) ? pomoRecord.get(today) : 0;
        int tWeek = 0;
        for (Map.Entry<String, Integer> e : pomoRecord.entrySet()) {
            try {
                LocalDate d  = LocalDate.parse(e.getKey());
                long diff    = ChronoUnit.DAYS.between(d, LocalDate.now());
                if (diff >= 0 && diff < 7) tWeek += e.getValue();
            } catch (Exception ex) { /* skip */ }
        }
        int tAll = 0;
        for (int v : pomoRecord.values()) tAll += v;

        System.out.println("  Today     : " + tDay + " pomodoros");
        System.out.println("  This Week : " + tWeek + " pomodoros");
        System.out.println("  All Time  : " + tAll + " pomodoros  (~" + Math.round(tAll * 25.0 / 60 * 10) / 10.0 + "h)");

        System.out.println("\n  Full Log (HashMap entries, sorted):");
        List<String> keys = new ArrayList<String>(pomoRecord.keySet());
        Collections.sort(keys, Collections.<String>reverseOrder());
        for (String k : keys)
            System.out.println("    " + k + "  ->  " + pomoRecord.get(k) + " pomodoros");

        String logDate = ask("\n  Log session - date (YYYY-MM-DD or blank=today): ");
        if (logDate.isEmpty()) logDate = today;
        String cnt = ask("  How many pomodoros? ");
        try {
            int n    = Integer.parseInt(cnt);
            int prev = pomoRecord.containsKey(logDate) ? pomoRecord.get(logDate) : 0;
            pomoRecord.put(logDate, prev + n);
            System.out.println("  Logged " + n + " pomodoros on " + logDate);
        } catch (NumberFormatException e) {
            System.out.println("  Invalid number.");
        }
    }

    /* ====================================================
       6. DSA DEMOS
       ==================================================== */
    static void dsaMenu() {
        while (true) {
            head("DSA DEMOS");
            System.out.println("  1. Bubble Sort   -- Tasks by Due Date    O(n^2)");
            System.out.println("  2. Merge Sort    -- Tasks by Title A-Z   O(n log n)");
            System.out.println("  3. Binary Search -- Find Task by Title   O(log n)");
            System.out.println("  4. BFS           -- Subject Graph");
            System.out.println("  5. DFS           -- Subject Graph");
            System.out.println("  6. Stack Demo    -- Undo History (LIFO)");
            System.out.println("  7. Queue Demo    -- Notifications (FIFO)");
            System.out.println("  0. Back");
            String ch = ask("  Choose: ");
            if      (ch.equals("1")) bubbleSort();
            else if (ch.equals("2")) mergeSort();
            else if (ch.equals("3")) binarySearch();
            else if (ch.equals("4")) bfsDemo();
            else if (ch.equals("5")) dfsDemo();
            else if (ch.equals("6")) stackDemo();
            else if (ch.equals("7")) queueDemo();
            else if (ch.equals("0")) return;
            else System.out.println("  Invalid choice.");
        }
    }

    /* ---- Bubble Sort ---- */
    static void bubbleSort() {
        head("BUBBLE SORT -- Tasks by Due Date  O(n^2) Space O(1)");
        ArrayList<Task> arr = new ArrayList<Task>(taskList);

        System.out.println("  Before:");
        for (Task t : arr) System.out.println("    " + t.due + "  " + t.title);

        int n = arr.size();
        for (int i = 0; i < n - 1; i++) {
            for (int j = 0; j < n - i - 1; j++) {
                if (arr.get(j).due.compareTo(arr.get(j + 1).due) > 0) {
                    Task tmp = arr.get(j);
                    arr.set(j, arr.get(j + 1));
                    arr.set(j + 1, tmp);
                }
            }
        }

        System.out.println("\n  After (earliest first):");
        for (Task t : arr) System.out.println("    " + t.due + "  " + t.title);
        System.out.println("\n  Time: O(n^2)   Space: O(1)");
    }

    /* ---- Merge Sort ---- */
    static void mergeSort() {
        head("MERGE SORT -- Tasks by Title A-Z  O(n log n) Space O(n)");
        ArrayList<Task> arr = new ArrayList<Task>(taskList);

        System.out.println("  Before:");
        for (Task t : arr) System.out.println("    " + t.title);

        doMergeSort(arr, 0, arr.size() - 1);

        System.out.println("\n  After:");
        for (Task t : arr) System.out.println("    " + t.title);
        System.out.println("\n  Time: O(n log n)   Space: O(n)");
    }

    static void doMergeSort(ArrayList<Task> arr, int lo, int hi) {
        if (lo >= hi) return;
        int mid = (lo + hi) / 2;
        doMergeSort(arr, lo, mid);
        doMergeSort(arr, mid + 1, hi);
        doMerge(arr, lo, mid, hi);
    }

    static void doMerge(ArrayList<Task> arr, int lo, int mid, int hi) {
        ArrayList<Task> left  = new ArrayList<Task>(arr.subList(lo, mid + 1));
        ArrayList<Task> right = new ArrayList<Task>(arr.subList(mid + 1, hi + 1));
        int i = 0, j = 0, k = lo;
        while (i < left.size() && j < right.size()) {
            if (left.get(i).title.compareToIgnoreCase(right.get(j).title) <= 0)
                arr.set(k++, left.get(i++));
            else
                arr.set(k++, right.get(j++));
        }
        while (i < left.size())  arr.set(k++, left.get(i++));
        while (j < right.size()) arr.set(k++, right.get(j++));
    }

    /* ---- Binary Search ---- */
    static void binarySearch() {
        head("BINARY SEARCH -- Find Task by Title Prefix  O(log n)");
        ArrayList<Task> sorted = new ArrayList<Task>(taskList);
        doMergeSort(sorted, 0, sorted.size() - 1);

        System.out.println("  Sorted list:");
        for (int i = 0; i < sorted.size(); i++)
            System.out.println("  " + i + ". " + sorted.get(i).title);

        String key = ask("\n  Search prefix: ").toLowerCase();
        int lo = 0, hi = sorted.size() - 1, result = -1;
        while (lo <= hi) {
            int mid = (lo + hi) / 2;
            String t = sorted.get(mid).title.toLowerCase();
            if (t.startsWith(key)) { result = mid; break; }
            else if (t.compareTo(key) < 0) lo = mid + 1;
            else hi = mid - 1;
        }

        if (result >= 0)
            System.out.println("  Found at index " + result + ": " + sorted.get(result).title);
        else
            System.out.println("  Not found (binary search needs exact prefix match).");
        System.out.println("  Time: O(log n)   Space: O(1)");
    }

    /* ---- Graph (BFS / DFS) ---- */
    static LinkedHashMap<String, List<String>> buildGraph() {
        LinkedHashMap<String, List<String>> g = new LinkedHashMap<String, List<String>>();
        g.put("Maths",        Arrays.asList("Science", "English"));
        g.put("Science",      Arrays.asList("Biology", "Chemistry"));
        g.put("English",      Arrays.asList("Literature"));
        g.put("Biology",      Arrays.asList("Anatomy"));
        g.put("Chemistry",    Arrays.asList("Organic Chem"));
        g.put("Literature",   new ArrayList<String>());
        g.put("Anatomy",      new ArrayList<String>());
        g.put("Organic Chem", new ArrayList<String>());
        return g;
    }

    static void printGraph(LinkedHashMap<String, List<String>> g) {
        System.out.println("  Graph (Adjacency List):");
        for (Map.Entry<String, List<String>> e : g.entrySet()) {
            String val = e.getValue().isEmpty() ? "(leaf)" : e.getValue().toString();
            System.out.println("    " + padRight(e.getKey(), 14) + " --> " + val);
        }
    }

    static void bfsDemo() {
        head("BFS -- Subject Graph  O(V+E)");
        LinkedHashMap<String, List<String>> g = buildGraph();
        printGraph(g);
        String start = ask("\n  Start node [Maths]: ");
        if (start.isEmpty() || !g.containsKey(start)) start = "Maths";
        System.out.println("\n  BFS from '" + start + "':");

        Queue<String> queue   = new LinkedList<String>();
        Set<String>   visited = new LinkedHashSet<String>();
        queue.offer(start);
        visited.add(start);
        while (!queue.isEmpty()) {
            String node = queue.poll();
            System.out.println("    -> " + node);
            List<String> nbrs = g.get(node);
            if (nbrs != null) {
                for (String nb : nbrs) {
                    if (!visited.contains(nb)) {
                        visited.add(nb);
                        queue.offer(nb);
                    }
                }
            }
        }
        System.out.println("  Time: O(V+E)");
    }

    static void dfsDemo() {
        head("DFS -- Subject Graph  O(V+E)");
        LinkedHashMap<String, List<String>> g = buildGraph();
        printGraph(g);
        String start = ask("\n  Start node [Maths]: ");
        if (start.isEmpty() || !g.containsKey(start)) start = "Maths";
        System.out.println("\n  DFS from '" + start + "':");
        dfsHelper(g, start, new HashSet<String>(), 0);
        System.out.println("  Time: O(V+E)");
    }

    static void dfsHelper(LinkedHashMap<String, List<String>> g,
                           String node, Set<String> visited, int depth) {
        visited.add(node);
        StringBuilder indent = new StringBuilder("  ");
        for (int i = 0; i < depth; i++) indent.append("  ");
        System.out.println(indent + "-> " + node);
        List<String> nbrs = g.get(node);
        if (nbrs != null) {
            for (String nb : nbrs) {
                if (!visited.contains(nb)) dfsHelper(g, nb, visited, depth + 1);
            }
        }
    }

    /* ---- Stack Demo ---- */
    static void stackDemo() {
        head("STACK DEMO -- Undo History  LIFO  Push/Pop O(1)");
        Stack<String> hist = new Stack<String>();
        String[] actions = {
            "Added task: Solve integrals",
            "Deleted task: Write essay",
            "Toggled done: Lab report",
            "Added subject: Physics"
        };
        System.out.println("  PUSH operations:");
        for (String a : actions) {
            hist.push(a);
            System.out.println("    PUSH --> " + a);
        }
        System.out.println("  Stack size: " + hist.size());
        System.out.println("\n  POP (undo) -- LIFO order:");
        while (!hist.isEmpty()) System.out.println("    POP  <-- " + hist.pop());
        System.out.println("\n  Stack empty. All undone!");
        System.out.println("  Complexity: Push O(1)  |  Pop O(1)");
    }

    /* ---- Queue Demo ---- */
    static void queueDemo() {
        head("QUEUE DEMO -- Notifications  FIFO  Enqueue/Dequeue O(1)");
        Queue<String> q = new LinkedList<String>();
        String[] msgs = {
            "Maths Test tomorrow!",
            "5 pomodoros done -- take a long break!",
            "Essay due in 2 days",
            "Weekly study goal reached!"
        };
        System.out.println("  ENQUEUE operations:");
        for (String m : msgs) {
            q.offer(m);
            System.out.println("    ENQUEUE --> " + m);
        }
        System.out.println("  Queue size: " + q.size());
        System.out.println("\n  DEQUEUE -- FIFO order:");
        while (!q.isEmpty()) System.out.println("    DELIVER --> " + q.poll());
        System.out.println("\n  Queue empty. All delivered!");
        System.out.println("  Complexity: Enqueue O(1)  |  Dequeue O(1)");
    }
}
