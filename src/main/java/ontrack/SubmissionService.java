package ontrack;

import java.util.List;
import java.util.regex.Pattern;

/**
 * @author Rutuja Sant, s224506783
 */
public class SubmissionService {
    private static final Pattern STUDENT_ID_PATTERN = Pattern.compile("s\\d+");
    private static final Pattern TASK_ID_PATTERN = Pattern.compile("[A-Z]+\\d+-\\d+\\.\\d+[A-Z]");

    public Submission submitTask(String studentId, String taskId, List<String> attachments) {
        if (studentId == null || !STUDENT_ID_PATTERN.matcher(studentId).matches()) {
            throw new IllegalArgumentException("Invalid student id");
        }
        if (taskId == null || !TASK_ID_PATTERN.matcher(taskId).matches()) {
            throw new IllegalArgumentException("Invalid task id");
        }
        if (attachments == null || attachments.isEmpty()) {
            throw new IllegalArgumentException("attachments must not be empty");
        }
        return new Submission(studentId, taskId, attachments);
    }
}
