//Student Name: Chi Phuc Nguyen      Student ID: n01651670
package hoangtran.tran.n01613506.lab12;
public class CourseModal {
    private String id;
    private String courseName;
    private String courseDescription;
    public CourseModal() {
    }

    public CourseModal(String id, String courseName, String courseDescription) {
        this.id = id;
        this.courseName = courseName;
        this.courseDescription = courseDescription;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseDescription() {
        return courseDescription;
    }

}