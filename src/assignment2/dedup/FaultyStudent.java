package assignment2.dedup;

/**
 * Replicating the Junior Developer's flawed implementation from the assignment briefing:
 * Overrides equals() based on regNo, but omits hashCode().
 * Violates Java's general contract: unequal hash codes for equal objects.
 */
public class FaultyStudent {
    private final String regNo;
    private final String name;

    public FaultyStudent(String regNo, String name) {
        this.regNo = regNo != null ? regNo.trim() : "";
        this.name = name != null ? name.trim() : "";
    }

    public String getRegNo() {
        return regNo;
    }

    public String getName() {
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FaultyStudent)) return false;
        FaultyStudent other = (FaultyStudent) o;
        return regNo.equals(other.regNo);
    }

    // CRITICAL FLAW: hashCode() is NOT overridden!
    // Inherits java.lang.Object.hashCode() (System.identityHashCode)

    @Override
    public String toString() {
        return regNo + " " + name + " [idHash=" + System.identityHashCode(this) + "]";
    }
}
