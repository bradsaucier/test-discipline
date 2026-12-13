// In-memory contact store keyed by contactId.
// Add and get copy records so callers cannot edit stored state through
// retained references. Updates validate a private copy before storing it.
// Not synchronized.

import java.util.HashMap;
import java.util.Map;

public final class ContactService {

    private final Map<String, Contact> contacts = new HashMap<>();

    public void addContact(Contact contact) {
        if (contact == null) {
            throw new IllegalArgumentException("contact must not be null");
        }

        String id = contact.getContactId();
        if (contacts.containsKey(id)) {
            throw new IllegalArgumentException("contactId already exists: " + id);
        }

        contacts.put(id, new Contact(contact));
    }

    public void deleteContact(String contactId) {
        requireNonNullId(contactId);

        if (!contacts.containsKey(contactId)) {
            throw new IllegalArgumentException("contactId not found: " + contactId);
        }

        contacts.remove(contactId);
    }

    public void updateContact(String contactId, String firstName, String lastName, String phone, String address) {
        requireNonNullId(contactId);

        Contact stored = contacts.get(contactId);
        if (stored == null) {
            throw new IllegalArgumentException("contactId not found: " + contactId);
        }

        // A rejected field leaves the stored record untouched. Null means no change.
        Contact candidate = new Contact(stored);
        if (firstName != null) {
            candidate.setFirstName(firstName);
        }
        if (lastName != null) {
            candidate.setLastName(lastName);
        }
        if (phone != null) {
            candidate.setPhone(phone);
        }
        if (address != null) {
            candidate.setAddress(address);
        }
        // Commit after every supplied field has passed validation.
        contacts.put(contactId, candidate);
    }

    // Returns a copy, or null for an unknown id. The copy does not track
    // later service updates, and editing it does not change stored state.
    public Contact getContact(String contactId) {
        requireNonNullId(contactId);
        Contact stored = contacts.get(contactId);
        return stored == null ? null : new Contact(stored);
    }

    public int getContactCount() {
        return contacts.size();
    }

    private static void requireNonNullId(String contactId) {
        if (contactId == null) {
            throw new IllegalArgumentException("contactId must not be null");
        }
    }
}
