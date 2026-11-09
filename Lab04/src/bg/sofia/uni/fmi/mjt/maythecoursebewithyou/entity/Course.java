package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity;

import java.util.Objects;

public record Course(String code, String title, Department department, int capacity) {
    public Course {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Course capacity cannot be zero or negative.");
        }

        if (code == null) {
            throw new IllegalArgumentException("Course code cannot be null.");
        }

        if (code.isBlank()) {
            throw new IllegalArgumentException("Course code cannot be blank.");
        }

        if (department == null) {
            throw new IllegalArgumentException("Course department cannot be null.");
        }

        if (title == null) {
            throw new IllegalArgumentException("Course title cannot be null.");
        }

        if (title.isBlank()) {
            throw new IllegalArgumentException("Course title cannot be blank.");
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Course course = (Course) o;
        return Objects.equals(code, course.code);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(code);
    }
}
