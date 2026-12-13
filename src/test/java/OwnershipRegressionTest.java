// These tests run against both versions. Keep copy-constructor tests in
// the model test classes so this file still compiles against the baseline.
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class OwnershipRegressionTest {
    private static Contact contact(String id) {
        return new Contact(id, "John", "Smith", "1234567890", "Main");
    }

    private static Task task(String id) {
        return new Task(id, "Alpha", "Initial");
    }

    // Capture Strings, not a record reference that changes with the baseline store.
    private static List<String> state(Contact c) {
        return List.of(c.getContactId(), c.getFirstName(), c.getLastName(), c.getPhone(), c.getAddress());
    }

    private static List<String> state(Task t) {
        return List.of(t.getTaskId(), t.getName(), t.getDescription());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2, 3})
    @DisplayName("Rejected contact update preserves every field")
    void rejectedContactUpdatePreservesEveryField(int invalid) {
        ContactService service = new ContactService();
        service.addContact(contact("C1"));
        service.addContact(contact("C2"));
        var before = state(service.getContact("C1"));
        var other = state(service.getContact("C2"));
        String[] values = {"Jane", "Doe", "0987654321", "Oak"};
        values[invalid] = invalid == 2 ? "BADPHONE" : "x".repeat(invalid == 3 ? 31 : 11);
        assertThrows(IllegalArgumentException.class, () -> service.updateContact("C1", values[0], values[1], values[2], values[3]));
        assertAll(() -> assertEquals(before, state(service.getContact("C1"))),
                  () -> assertEquals(other, state(service.getContact("C2"))),
                  () -> assertEquals(2, service.getContactCount()));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1})
    @DisplayName("Rejected task update preserves every field")
    void rejectedTaskUpdatePreservesEveryField(int invalid) {
        TaskService service = new TaskService();
        service.addTask(task("T1"));
        service.addTask(task("T2"));
        var before = state(service.getTask("T1"));
        var other = state(service.getTask("T2"));
        String name = invalid == 0 ? "x".repeat(21) : "Bravo";
        String description = invalid == 1 ? "x".repeat(51) : "Updated";
        assertThrows(IllegalArgumentException.class, () -> service.updateTask("T1", name, description));
        assertAll(() -> assertEquals(before, state(service.getTask("T1"))),
                  () -> assertEquals(other, state(service.getTask("T2"))),
                  () -> assertEquals(2, service.getTaskCount()));
    }

    @Test
    @DisplayName("Contact input cannot change stored record")
    void contactInputCannotChangeStoredRecord() {
        ContactService service = new ContactService();
        Contact input = contact("C1");
        var before = state(input);
        service.addContact(input);
        input.setFirstName("Jane");
        input.setLastName("Doe");
        input.setPhone("0987654321");
        input.setAddress("Oak");
        assertEquals(before, state(service.getContact("C1")));
        assertEquals(1, service.getContactCount());
    }

    @Test
    @DisplayName("Task input cannot change stored record")
    void taskInputCannotChangeStoredRecord() {
        TaskService service = new TaskService();
        Task input = task("T1");
        var before = state(input);
        service.addTask(input);
        input.setName("Bravo");
        input.setDescription("Updated");
        assertEquals(before, state(service.getTask("T1")));
        assertEquals(1, service.getTaskCount());
    }

    @Test
    @DisplayName("Contact output cannot change stored record")
    void contactOutputCannotChangeStoredRecord() {
        ContactService service = new ContactService();
        service.addContact(contact("C1"));
        Contact firstCopy = service.getContact("C1");
        Contact secondCopy = service.getContact("C1");
        var before = state(secondCopy);
        firstCopy.setFirstName("Jane");
        firstCopy.setLastName("Doe");
        firstCopy.setPhone("0987654321");
        firstCopy.setAddress("Oak");
        assertEquals(before, state(secondCopy));
        assertEquals(before, state(service.getContact("C1")));
    }

    @Test
    @DisplayName("Task output cannot change stored record")
    void taskOutputCannotChangeStoredRecord() {
        TaskService service = new TaskService();
        service.addTask(task("T1"));
        Task firstCopy = service.getTask("T1");
        Task secondCopy = service.getTask("T1");
        var before = state(secondCopy);
        firstCopy.setName("Bravo");
        firstCopy.setDescription("Updated");
        assertEquals(before, state(secondCopy));
        assertEquals(before, state(service.getTask("T1")));
    }

    @Test
    @DisplayName("Contact snapshot survives successful update")
    void contactSnapshotSurvivesSuccessfulUpdate() {
        ContactService service = new ContactService();
        service.addContact(contact("C1"));
        Contact snapshot = service.getContact("C1");
        var before = state(snapshot);
        service.updateContact("C1", "Jane", "Doe", "0987654321", "Oak");
        assertEquals(before, state(snapshot));
        assertEquals(List.of("C1", "Jane", "Doe", "0987654321", "Oak"), state(service.getContact("C1")));
    }

    @Test
    @DisplayName("Task snapshot survives successful update")
    void taskSnapshotSurvivesSuccessfulUpdate() {
        TaskService service = new TaskService();
        service.addTask(task("T1"));
        Task snapshot = service.getTask("T1");
        var before = state(snapshot);
        service.updateTask("T1", "Bravo", "Updated");
        assertEquals(before, state(snapshot));
        assertEquals(List.of("T1", "Bravo", "Updated"), state(service.getTask("T1")));
    }

    @Test
    @DisplayName("Contact all null update keeps state")
    void contactAllNullUpdateKeepsState() {
        ContactService service = new ContactService();
        service.addContact(contact("C1"));
        var before = state(service.getContact("C1"));
        service.updateContact("C1", null, null, null, null);
        assertEquals(before, state(service.getContact("C1")));
        assertEquals(1, service.getContactCount());
    }

    @Test
    @DisplayName("Contact null and unknown identifiers")
    void contactNullAndUnknownIdentifiers() {
        ContactService service = new ContactService();
        service.addContact(contact("C1"));
        var before = state(service.getContact("C1"));
        assertNull(service.getContact("missing"));
        assertThrows(IllegalArgumentException.class, () -> service.getContact(null));
        assertThrows(IllegalArgumentException.class, () -> service.updateContact(null, null, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> service.updateContact("missing", null, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> service.deleteContact(null));
        assertEquals(before, state(service.getContact("C1")));
        assertEquals(1, service.getContactCount());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 2})
    @DisplayName("Contact reports first invalid field")
    void contactReportsFirstInvalidField(int firstInvalid) {
        ContactService service = new ContactService();
        service.addContact(contact("C1"));
        var before = state(service.getContact("C1"));
        String firstName = firstInvalid == 0 ? "" : null;
        String lastName = firstInvalid <= 1 ? "x".repeat(11) : null;
        var error = assertThrows(IllegalArgumentException.class, () ->
            service.updateContact("C1", firstName, lastName, "BAD", "x".repeat(31)));
        String[] messages = {
            "firstName must not be null or empty",
            "lastName must be 10 characters or fewer",
            "phone must be exactly 10 digits"
        };
        assertEquals(messages[firstInvalid], error.getMessage());
        assertEquals(before, state(service.getContact("C1")));
        assertEquals(1, service.getContactCount());
    }

    @Test
    @DisplayName("Task reports name before description")
    void taskReportsNameBeforeDescription() {
        TaskService service = new TaskService();
        service.addTask(task("T1"));
        var before = state(service.getTask("T1"));
        var error = assertThrows(IllegalArgumentException.class, () ->
            service.updateTask("T1", "x".repeat(21), "x".repeat(51)));
        assertEquals("name cannot exceed 20 characters", error.getMessage());
        assertEquals(before, state(service.getTask("T1")));
        assertEquals(1, service.getTaskCount());
    }

    @Test
    @DisplayName("Duplicate contact keeps original state")
    void duplicateContactKeepsOriginalState() {
        ContactService service = new ContactService();
        service.addContact(contact("C1"));
        var before = state(service.getContact("C1"));
        assertThrows(IllegalArgumentException.class, () ->
            service.addContact(new Contact("C1", "Other", "Person", "5555555555", "Elsewhere")));
        assertEquals(before, state(service.getContact("C1")));
        assertEquals(1, service.getContactCount());
    }

    @Test
    @DisplayName("Duplicate task keeps original state")
    void duplicateTaskKeepsOriginalState() {
        TaskService service = new TaskService();
        service.addTask(task("T1"));
        var before = state(service.getTask("T1"));
        assertThrows(IllegalArgumentException.class, () ->
            service.addTask(new Task("T1", "Other", "Elsewhere")));
        assertEquals(before, state(service.getTask("T1")));
        assertEquals(1, service.getTaskCount());
    }

    @Test
    @DisplayName("Empty later contact field preserves state")
    void emptyLaterContactFieldPreservesState() {
        ContactService service = new ContactService();
        service.addContact(contact("C1"));
        var before = state(service.getContact("C1"));
        assertThrows(IllegalArgumentException.class, () ->
            service.updateContact("C1", "Jane", null, null, ""));
        assertEquals(before, state(service.getContact("C1")));
        assertEquals(1, service.getContactCount());
    }

    @Test
    @DisplayName("Task empty strings remain valid")
    void taskEmptyStringsRemainValid() {
        TaskService service = new TaskService();
        service.addTask(task("T1"));
        service.updateTask("T1", "", "");
        assertEquals(List.of("T1", "", ""), state(service.getTask("T1")));
    }
}
