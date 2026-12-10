public record TaskRecord(
        String id,
        String title,
        int priority) {

    public TaskRecord {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException(
                    "Task id is required.");
        }

        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "Task title is required.");
        }

        if (priority < 1 || priority > 5) {
            throw new IllegalArgumentException(
                    "Priority must be between 1 and 5.");
        }
    }
}
