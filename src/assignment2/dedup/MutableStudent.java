package assignment2.dedup;

import java.util.Objects;

/**
 * Demonstrates the severe hazards of using mutable fields in hashCode() and equals().
 * When a field contributing to hashCode() is mutated after insertion into a HashSet,
 * the element remains trapped in its original hash bucket. Lookups using contains()
 * compute a new hash code, search a different bucket, and fail to find the element,
 * causing silent corruption and memory leaks.
 */
public class MutableStudent {
    private String regNo;
    private String name;

    public MutableStudent(String regNo, String name) {
        this.regNo = regNo;
        this.name = name;
    }

    public String getRegNo() {
        return regNo;
    }

    public void setRegNo(String regNo) {
        this.regNo = regNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof MutableStudent)) return false;
        MutableStudent other = (MutableStudent) o;
        return Objects.equals(regNo, other.regNo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(regNo);
    }

    @Override
    public String toString() {
        return regNo + " " + name;
    }
}
