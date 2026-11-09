package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.StatisticsDashboard;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Student;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.CourseNotEnlistedException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class StatisticsDashboardImpl implements StatisticsDashboard {

    private final Map<String, CourseEnrollment> enlistedCourses;
    private final Map<String, Student> registeredStudents;

    public StatisticsDashboardImpl(Map<String, CourseEnrollment> enlistedCourses) {
        this(enlistedCourses, new HashMap<>());
    }

    public StatisticsDashboardImpl(Map<String, CourseEnrollment> enlistedCourses,
                                   Map<String, Student> registeredStudents) {
        this.enlistedCourses = enlistedCourses;
        this.registeredStudents = registeredStudents;
    }

    @Override
    public Set<Course> getMostContestedCourses() {
        List<CourseEnrollment> enrollments = new ArrayList<>(enlistedCourses.values());
        enrollments.sort(new Comparator<CourseEnrollment>() {
            @Override
            public int compare(CourseEnrollment first, CourseEnrollment second) {
                int result = Integer.compare(second.waitlistCount(), first.waitlistCount());
                if (result == 0) {
                    result = Integer.compare(second.seatedCount(), first.seatedCount());
                }
                if (result == 0) {
                    result = first.course().title().compareTo(second.course().title());
                }
                return result;
            }
        });

        Set<Course> result = new LinkedHashSet<>();
        for (CourseEnrollment enrollment : enrollments) {
            result.add(enrollment.course());
        }

        return Collections.unmodifiableSet(result);
    }

    @Override
    public List<Student> getBusiestStudents() {
        Map<String, Integer> courseLoads = new HashMap<>();
        for (CourseEnrollment enrollment : enlistedCourses.values()) {
            for (String facultyNumber : enrollment.seatedIds()) {
                courseLoads.merge(facultyNumber, 1, Integer::sum);
            }
        }

        List<Student> result = new ArrayList<>(registeredStudents.values());
        result.sort(new Comparator<Student>() {
            @Override
            public int compare(Student first, Student second) {
                int firstLoad = getCourseLoad(courseLoads, first);
                int secondLoad = getCourseLoad(courseLoads, second);
                int comparison = Integer.compare(secondLoad, firstLoad);
                if (comparison == 0) {
                    comparison = first.facultyNumber().compareTo(second.facultyNumber());
                }
                return comparison;
            }
        });

        return List.copyOf(result);
    }

    @Override
    public Map<String, Integer> countStudentsPerCourse() {
        Map<String, Integer> result = new HashMap<>();
        for (CourseEnrollment enrollment : enlistedCourses.values()) {
            result.put(enrollment.course().code(), enrollment.seatedCount());
        }

        return Map.copyOf(result);
    }

    @Override
    public Set<Student> getEnrolledStudents(String courseCode) throws CourseNotEnlistedException {
        CourseEnrollment enrollment = getEnrollment(courseCode);
        Set<Student> result = new LinkedHashSet<>();
        for (String facultyNumber : enrollment.seatedIds()) {
            Student student = registeredStudents.get(facultyNumber);
            if (student != null) {
                result.add(student);
            }
        }

        return Set.copyOf(result);
    }

    @Override
    public List<Student> getWaitlist(String courseCode) throws CourseNotEnlistedException {
        CourseEnrollment enrollment = getEnrollment(courseCode);
        List<Student> result = new ArrayList<>();
        for (String facultyNumber : enrollment.waitlistIds()) {
            Student student = registeredStudents.get(facultyNumber);
            if (student != null) {
                result.add(student);
            }
        }

        return List.copyOf(result);
    }

    private int getCourseLoad(Map<String, Integer> courseLoads, Student student) {
        Integer courseLoad = courseLoads.get(student.facultyNumber());
        return (courseLoad == null) ? 0 : courseLoad;
    }

    private CourseEnrollment getEnrollment(String courseCode) throws CourseNotEnlistedException {
        if (courseCode == null || courseCode.isBlank()) {
            throw new IllegalArgumentException("Course code cannot be null or blank.");
        }

        CourseEnrollment enrollment = enlistedCourses.get(courseCode);
        if (enrollment == null) {
            throw new CourseNotEnlistedException(
                    "Course with code " + courseCode + " is not found among enlisted courses.");
        }

        return enrollment;
    }
}
