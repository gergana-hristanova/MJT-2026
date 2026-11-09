package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.MayTheCourseBeWithYouAPI;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.StatisticsDashboard;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Student;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.AlreadyEnrolledException;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.CourseAlreadyEnrolledException;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.CourseNotEnlistedException;

import java.util.HashMap;
import java.util.Map;

public class MayTheCourseBeWithYou implements MayTheCourseBeWithYouAPI {

    private final Map<String, CourseEnrollment> enlistedCourses;
    private final Map<String, Student> registeredStudents;

    public MayTheCourseBeWithYou() {
        enlistedCourses = new HashMap<>();
        registeredStudents = new HashMap<>();
    }

    @Override
    public void enlistCourse(Course course) throws CourseAlreadyEnrolledException {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        if (isEnlisted(course.code())) {
            throw new CourseAlreadyEnrolledException(
                    "A course with the code " + course.code() + " is already opened.");
        }

        enlistedCourses.put(course.code(), new CourseEnrollment(course));
    }

    @Override
    public Course delistCourse(String courseCode) throws CourseNotEnlistedException {
        if (courseCode == null) {
            throw new IllegalArgumentException("Course code cannot be null.");
        }

        if (courseCode.isBlank()) {
            throw new IllegalArgumentException("Course code cannot be blank.");
        }

        checkIfCourseIsEnlisted(courseCode);

        return enlistedCourses.remove(courseCode).course();
    }

    @Override
    public boolean enroll(Student student, String courseCode)
            throws CourseNotEnlistedException, AlreadyEnrolledException {
        verifyStudentAndCourseCode(student, courseCode);

        registeredStudents.putIfAbsent(student.facultyNumber(), student);
        return enlistedCourses.get(courseCode).enroll(student.facultyNumber());
    }

    @Override
    public boolean drop(Student student, String courseCode) throws CourseNotEnlistedException {
        verifyStudentAndCourseCode(student, courseCode);

        return enlistedCourses.get(courseCode).drop(student.facultyNumber());
    }

    @Override
    public StatisticsDashboard getStatisticsDashboard() {
        return new StatisticsDashboardImpl(enlistedCourses, registeredStudents);
    }

    private void verifyStudentAndCourseCode(Student student, String courseCode) throws CourseNotEnlistedException {
        if (student == null) {
            throw new IllegalArgumentException("Student cannot be null.");
        }

        if (courseCode == null) {
            throw new IllegalArgumentException("Course code cannot be null.");
        }

        if (courseCode.isBlank()) {
            throw new IllegalArgumentException("Course code cannot be blank.");
        }

        checkIfCourseIsEnlisted(courseCode);
    }

    private boolean isEnlisted(String courseCode) {
        return enlistedCourses.containsKey(courseCode);
    }

    private void checkIfCourseIsEnlisted(String courseCode) throws CourseNotEnlistedException {
        if (!isEnlisted(courseCode)) {
            throw new CourseNotEnlistedException("Course with code " +
                    courseCode + " is not found among enlisted courses.");
        }
    }
}
