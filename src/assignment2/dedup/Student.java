package assignment2.dedup;

import java.util.Objects;

/**
 * Corrected, production-grade Student entity strictly satisfying
 * the java.lang.Object equals() and hashCode() contract.
 *
 * Contract Guarantees:
 * 1. Reflexive: s.equals(s) is always true.
 * 2. Symmetric: s1.equals(s2) iff s2.equals(s1).
 * 3. Transitive: s1.equals(s2) && s2.equals(s3) implies s1.equals(s3).
 * 4. Consistent: Multiple invocations consistently return true or false.
 * 5. Null Comparison: s.equals(null) is always false.
 * 6. hashCode Consistency: If s1.equals(s2), then s1.hashCode() == s2.hashCode().
 */
public final class Student implements Comparable<Student> {
    private final String regNo;
    private final String name;

    public Student(String regNo, String name) {
        if (regNo == null || regNo.isBlank()) {
            throw new IllegalArgumentException("Registration number cannot be null or blank");
        }
        this.regNo = regNo.trim();
        this.name = Objects.requireNonNullElse(name, "Unknown").trim();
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
        if (!(o instanceof Student)) return false;
        Student student = (Student) o;
        return regNo.equals(student.regNo);
    }

    @Override
    public int hashCode() {
        // Must use the EXACT same field(s) as equals()
        return regNo.hashCode();
    }

    @Override
    public int compareTo(Student o) {
        // Natural ordering consistent with equals(): primary regNo, secondary name
        int cmp = this.regNo.compareTo(o.regNo);
        if (cmp != 0) return cmp;
        return this.name.compareTo(o.name);
    }

    @Override
    public String toString() {
        return regNo + " " + name;
    }
}
