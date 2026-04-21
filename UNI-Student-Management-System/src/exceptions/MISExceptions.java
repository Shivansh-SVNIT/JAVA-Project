package exceptions;

public class MISExceptions {

    public static class InvalidLoginException extends Exception {
        public InvalidLoginException(String message) { super(message); }
    }


    public static class UnauthorizedAccessException extends Exception {
        public UnauthorizedAccessException(String message) { super(message); }
    }

    /** Thrown when the role number entered at login is not 1/2/3. */
    public static class InvalidRoleException extends Exception {
        public InvalidRoleException(String message) { super(message); }
    }
   

    /** Thrown when the JDBC connection to the given department DB cannot be opened. */
    public static class DatabaseConnectionException extends Exception {
        public DatabaseConnectionException(String message) { super(message); }
        public DatabaseConnectionException(String message, Throwable cause) { super(message, cause); }
    }

    /** Thrown when a required department name is blank or null. */
    public static class InvalidDepartmentException extends Exception {
        public InvalidDepartmentException(String message) { super(message); }
    }


    // ─────────────────────────────────────────────
    //  STUDENT SERVICE
    // ─────────────────────────────────────────────

    /** Thrown when a student ID is not found in the students table. */
    public static class StudentNotFoundException extends Exception {
        public StudentNotFoundException(String message) { super(message); }
    }

    /** Thrown when registerCourse is called but the course code does not exist. */
    public static class InvalidCourseException extends Exception {
        public InvalidCourseException(String message) { super(message); }
    }

    /** Thrown when the student tries to register a course but the seat count is full. */
    public static class CourseFullException extends Exception {
        public CourseFullException(String message) { super(message); }
    }

    /** Thrown when semester credit total would exceed 20 after adding the new course. */
    public static class CreditLimitExceededException extends Exception {
        public CreditLimitExceededException(String message) { super(message); }
    }

    /** Thrown when a student tries to register an elective before all core courses. */
    public static class CoreCoursesNotCompletedException extends Exception {
        public CoreCoursesNotCompletedException(String message) { super(message); }
    }

    /** Thrown when the prerequisite course has not been passed yet. */
    public static class PrerequisiteNotMetException extends Exception {
        public PrerequisiteNotMetException(String message) { super(message); }
    }

    /** Thrown when a student tries to register a course they are already enrolled in. */
    public static class AlreadyEnrolledException extends Exception {
        public AlreadyEnrolledException(String message) { super(message); }
    }

    /** Thrown when dropCourse is called after the drop deadline has passed. */
    public static class DropDeadlinePassedException extends Exception {
        public DropDeadlinePassedException(String message) { super(message); }
    }

    /** Thrown when a student tries to drop a course they are not registered in. */
    public static class CourseNotRegisteredException extends Exception {
        public CourseNotRegisteredException(String message) { super(message); }
    }

    /** Thrown when SGPA/CGPA is requested but not all grades are assigned yet. */
    public static class GradesIncompleteException extends Exception {
        public GradesIncompleteException(String message) { super(message); }
    }

    /** Thrown when the student has zero valid credits (all FF) making SGPA undefined. */
    public static class NoValidCreditsException extends Exception {
        public NoValidCreditsException(String message) { super(message); }
    }

    /** Thrown when the complaint description or name is blank. */
    public static class InvalidComplaintException extends Exception {
        public InvalidComplaintException(String message) { super(message); }
    }

    /** Thrown when viewComplaints finds no complaint matching the given name. */
    public static class ComplaintNotFoundException extends Exception {
        public ComplaintNotFoundException(String message) { super(message); }
    }

    /** Thrown when a schedule query returns no rows for the student. */
    public static class ScheduleNotFoundException extends Exception {
        public ScheduleNotFoundException(String message) { super(message); }
    }


    // ─────────────────────────────────────────────
    //  PROFESSOR SERVICE
    // ─────────────────────────────────────────────

    /** Thrown when a professor ID is not found in the professor table. */
    public static class ProfessorNotFoundException extends Exception {
        public ProfessorNotFoundException(String message) { super(message); }
    }

    /** Thrown when a professor tries to access/modify a course not assigned to them. */
    public static class CourseNotAssignedException extends Exception {
        public CourseNotAssignedException(String message) { super(message); }
    }

    /** Thrown when a professor tries to assign an invalid grade string (not in AA–FF set). */
    public static class InvalidGradeException extends Exception {
        public InvalidGradeException(String message) { super(message); }
    }

    /** Thrown when the class name entered does not match any class in professor_course. */
    public static class InvalidClassNameException extends Exception {
        public InvalidClassNameException(String message) { super(message); }
    }

    /** Thrown when there are no students enrolled in the queried course/class. */
    public static class NoStudentsEnrolledException extends Exception {
        public NoStudentsEnrolledException(String message) { super(message); }
    }

    /** Thrown when the new credits value supplied is ≤ 0. */
    public static class InvalidCreditsException extends Exception {
        public InvalidCreditsException(String message) { super(message); }
    }

    /** Thrown when a syllabus update string is blank or null. */
    public static class InvalidSyllabusException extends Exception {
        public InvalidSyllabusException(String message) { super(message); }
    }

    /** Thrown when a timing string is blank or in an unrecognised format. */
    public static class InvalidTimingException extends Exception {
        public InvalidTimingException(String message) { super(message); }
    }

    /** Thrown when the new enrollment limit is ≤ 0. */
    public static class InvalidEnrollmentLimitException extends Exception {
        public InvalidEnrollmentLimitException(String message) { super(message); }
    }

    /** Thrown when the professor schedule query returns no rows. */
    public static class ProfessorScheduleNotFoundException extends Exception {
        public ProfessorScheduleNotFoundException(String message) { super(message); }
    }


    // ─────────────────────────────────────────────
    //  ADMIN SERVICE
    // ─────────────────────────────────────────────

    /** Thrown when createCourse is given a course code that already exists. */
    public static class DuplicateCourseException extends Exception {
        public DuplicateCourseException(String message) { super(message); }
    }

    /** Thrown when removeCourse or editCourseDetails cannot find the given course code. */
    public static class CourseNotFoundException extends Exception {
        public CourseNotFoundException(String message) { super(message); }
    }

    /** Thrown when removeCourse is attempted but students are still enrolled. */
    public static class CourseHasEnrolledStudentsException extends Exception {
        public CourseHasEnrolledStudentsException(String message) { super(message); }
    }

    /** Thrown when assignProfessorToCourse uses a prof ID that does not exist. */
    public static class ProfessorAssignmentException extends Exception {
        public ProfessorAssignmentException(String message) { super(message); }
    }

    /** Thrown when addStudent is given an SID that already exists. */
    public static class DuplicateStudentException extends Exception {
        public DuplicateStudentException(String message) { super(message); }
    }

    /** Thrown when editStudentDetails cannot find the given student ID. */
    public static class StudentUpdateException extends Exception {
        public StudentUpdateException(String message) { super(message); }
    }

    /** Thrown when addProfessor is given an ID that already exists. */
    public static class DuplicateProfessorException extends Exception {
        public DuplicateProfessorException(String message) { super(message); }
    }

    /** Thrown when EditProfdetails cannot find the professor to update. */
    public static class ProfessorUpdateException extends Exception {
        public ProfessorUpdateException(String message) { super(message); }
    }

    /** Thrown when closeComplaint is called with an ID that does not exist. */
    public static class ComplaintResolutionException extends Exception {
        public ComplaintResolutionException(String message) { super(message); }
    }

    /** Thrown when closeComplaint finds the complaint is already resolved. */
    public static class ComplaintAlreadyResolvedException extends Exception {
        public ComplaintAlreadyResolvedException(String message) { super(message); }
    }

    /** Thrown when addSchedule gets a blank/invalid course code or timing. */
    public static class InvalidScheduleException extends Exception {
        public InvalidScheduleException(String message) { super(message); }
    }

    /** Thrown when the student limit entered for a class is ≤ 0. */
    public static class InvalidStudentLimitException extends Exception {
        public InvalidStudentLimitException(String message) { super(message); }
    }
}
