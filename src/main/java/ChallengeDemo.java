public class ChallengeDemo {

    public static void main(String[] args) {
        ArraySequentialCollection<TaskRecord> tasks =
                new ArraySequentialCollection<>(2);

        TaskRecord setup = new TaskRecord("T-101", "Configure repository", 3);
        TaskRecord unitTests = new TaskRecord("T-102", "Create unit tests", 5);
        TaskRecord docs = new TaskRecord("T-103", "Write project documentation", 2);
        TaskRecord demo = new TaskRecord("T-104", "Build demo program", 4);

        System.out.println("Add four tasks (capacity starts at 2):");
        tasks.add(setup);
        tasks.add(unitTests);
        tasks.add(docs);
        tasks.add(demo);
        printTasks(tasks);

        System.out.println("\nInsert a task at index 2:");
        tasks.add(2, new TaskRecord("T-105", "Review code", 1));
        printTasks(tasks);

        System.out.println("\nReplace the task at index 0:");
        TaskRecord old = tasks.set(0, new TaskRecord("T-106", "Set up Git", 3));
        System.out.println("Replaced: " + old);
        printTasks(tasks);

        System.out.println("\nSearch for a task:");
        System.out.println("indexOf(unitTests) = " + tasks.indexOf(unitTests));
        System.out.println("contains(setup) = " + tasks.contains(setup));

        System.out.println("\nRemove the task at index 1:");
        TaskRecord removed = tasks.remove(1);
        System.out.println("Removed: " + removed);

        System.out.println("\nFinal collection:");
        printTasks(tasks);
        System.out.println("Final size: " + tasks.size());
    }

    private static void printTasks(ArraySequentialCollection<TaskRecord> tasks) {
        System.out.println("size = " + tasks.size()
                + ", capacity = " + tasks.capacity());
        for (int i = 0; i < tasks.size(); i++) {
            System.out.println("  [" + i + "] " + tasks.get(i));
        }
    }
}
