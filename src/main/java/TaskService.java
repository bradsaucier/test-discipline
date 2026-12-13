// In-memory task store keyed by taskId.
// Add and get copy records so callers cannot edit stored state through
// retained references. Updates validate a private copy before storing it.
// Not synchronized.

import java.util.HashMap;
import java.util.Map;

public final class TaskService {

    private final Map<String, Task> tasks = new HashMap<>();

    public void addTask(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("task must not be null");
        }

        String id = task.getTaskId();
        if (tasks.containsKey(id)) {
            throw new IllegalArgumentException("taskId already exists: " + id);
        }

        tasks.put(id, new Task(task));
    }

    public void deleteTask(String taskId) {
        requireNonNullId(taskId);

        if (!tasks.containsKey(taskId)) {
            throw new IllegalArgumentException("taskId not found: " + taskId);
        }

        tasks.remove(taskId);
    }

    public void updateTask(String taskId, String name, String description) {
        requireNonNullId(taskId);

        Task stored = tasks.get(taskId);
        if (stored == null) {
            throw new IllegalArgumentException("taskId not found: " + taskId);
        }

        // A rejected field leaves the stored record untouched. Null means no change.
        Task candidate = new Task(stored);
        if (name != null) {
            candidate.setName(name);
        }
        if (description != null) {
            candidate.setDescription(description);
        }
        // Commit after every supplied field has passed validation.
        tasks.put(taskId, candidate);
    }

    // Returns a copy, or null for an unknown id. The copy does not track
    // later service updates, and editing it does not change stored state.
    public Task getTask(String taskId) {
        requireNonNullId(taskId);
        Task stored = tasks.get(taskId);
        return stored == null ? null : new Task(stored);
    }

    public int getTaskCount() {
        return tasks.size();
    }

    private static void requireNonNullId(String taskId) {
        if (taskId == null) {
            throw new IllegalArgumentException("taskId must not be null");
        }
    }
}
