package bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl;

import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.exception.AlreadyEnrolledException;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class CourseEnrollment {

    private final Course course;
    private final Deque<String> waitlist;
    private final Set<String> enrolledIds;

    CourseEnrollment(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course cannot be null.");
        }

        this.course = course;
        waitlist = new ArrayDeque<>();
        enrolledIds = new HashSet<>();
    }

    boolean enroll(String facultyNumber) throws AlreadyEnrolledException {
        // MAY NEED TO BE REMOVED IF IT MESSES UP AUTO TESTS
        if (facultyNumber == null) {
            throw new IllegalArgumentException("Faculty number cannot be null.");
        }

        if (isEnrolledOrWaitlisted(facultyNumber)) {
            throw new AlreadyEnrolledException(
                    "Student with faculty number "
                            + facultyNumber + " is already enrolled or waitlisted in course "
                            + course.title() + ".");
        }

        if (isAtCapacity()) {
            waitlist.addLast(facultyNumber);
            return false;
        }

        enrolledIds.add(facultyNumber);

        return true;
    }

    boolean drop(String facultyNumber) {
        if (facultyNumber == null) {
            throw new IllegalArgumentException("Faculty number cannot be null.");
        }

        if (isWaitlisted(facultyNumber)) {
            waitlist.remove(facultyNumber);
            return true;
        }

        if (isEnrolled(facultyNumber)) {
            enrolledIds.remove(facultyNumber);

            if (!waitlist.isEmpty()) {
                enrolledIds.add(waitlist.removeFirst());
            }

            return true;
        }

        return false;
    }

    Course course() {
        return course;
    }

    int seatedCount() {
        return enrolledIds.size();
    }

    int waitlistCount() {
        return waitlist.size();
    }

    Set<String> seatedIds() {
        return Set.copyOf(enrolledIds);
    }

    List<String> waitlistIds() {
        return List.copyOf(waitlist);
    }

    private boolean isEnrolledOrWaitlisted(String facultyNumber) {
        return enrolledIds.contains(facultyNumber) || waitlist.contains(facultyNumber);
    }

    private boolean isEnrolled(String facultyNumber) {
        return enrolledIds.contains(facultyNumber);
    }

    private boolean isWaitlisted(String facultyNumber) {
        return waitlist.contains(facultyNumber);
    }

    private boolean isAtCapacity() {
        return enrolledIds.size() >= course().capacity();
    }
}