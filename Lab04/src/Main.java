import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.MayTheCourseBeWithYouAPI;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.StatisticsDashboard;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Course;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Department;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.entity.Student;
import bg.sofia.uni.fmi.mjt.maythecoursebewithyou.impl.MayTheCourseBeWithYou;

void main() {
    MayTheCourseBeWithYouAPI app = new MayTheCourseBeWithYou();
    Course mjt = new Course("MJT", "Modern Java Technologies", Department.COMPUTER_SCIENCE, 2);
    app.enlistCourse(mjt);
    Student ivan = new Student("1", "Иван");
    Student mariya = new Student("2", "Мария");
    Student petar = new Student("3", "Петър");
    app.enroll(ivan, "MJT");   // true  (1-во място)
    app.enroll(mariya, "MJT"); // true  (2-ро място, курсът вече е пълен)
    app.enroll(petar, "MJT");  // false (1-ви на опашката)
    StatisticsDashboard dashboard = app.getStatisticsDashboard();
    dashboard.getEnrolledStudents("MJT"); // {Иван, Мария}
    dashboard.getWaitlist("MJT");         // [Петър]
    dashboard.countStudentsPerCourse();   // {MJT=2}
    app.enroll(ivan, "MJT");   // AlreadyEnrolledException
    app.enroll(petar, "MJT");  // AlreadyEnrolledException (вече е в опашката)

    app.drop(mariya, "MJT");   // true

    dashboard.getEnrolledStudents("MJT"); // {Иван, Петър}
    dashboard.getWaitlist("MJT");         // []

    app.drop(ivan, "MJT");     // true (опашката е празна, никой не заема място)
    dashboard.getEnrolledStudents("MJT"); // {Петър}

    app.drop(ivan, "MJT");     // false (Иван вече не е записан)

    Course delisted = app.delistCourse("MJT"); // връща курса MJT и го маха от системата
    app.enroll(mariya, "MJT"); // CourseNotEnlistedException (вече не е enlist-нат)
}
