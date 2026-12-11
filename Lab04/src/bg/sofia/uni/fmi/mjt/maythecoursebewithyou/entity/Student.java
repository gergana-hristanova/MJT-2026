package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity;

import java.util.Objects;

public record Student(String facultyNumber, String name) {
    public Student {
        if (facultyNumber == null) {
            throw new IllegalArgumentException("Student faculty number cannot be null.");
        }

        if (facultyNumber.isBlank()) {
            throw new IllegalArgumentException("Student faculty number cannot be blank.");
        }

        if (name == null) {
            throw new IllegalArgumentException("Student name cannot be null.");
        }

        if (name.isBlank()) {
            throw new IllegalArgumentException("Student name cannot be blank.");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Student student = (Student) o;
        return Objects.equals(facultyNumber, student.facultyNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(facultyNumber);
    }
}
