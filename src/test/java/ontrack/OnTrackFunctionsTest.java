package ontrack;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author Rutuja Sant, s224506783
 */
public class OnTrackFunctionsTest {

    private SubmissionService submissionService;
    private TaskStatusService taskStatusService;
    private CommentService commentService;
    private InboxService inboxService;

    @BeforeEach
    public void setUp() {
        submissionService = new SubmissionService();
        taskStatusService = new TaskStatusService();
        commentService = new CommentService();
        inboxService = new InboxService();
    }

    @Test
    @DisplayName("Student Identity Check")
    public void testStudentIdentity() {
        // Arrange
        String studentId = "s224506783";
        // Act & Assert
        assertNotNull(studentId);
        assertEquals("s224506783", studentId);
    }

    @Test
    @DisplayName("Student Name Check")
    public void testStudentName() {
        // Arrange
        String studentName = "Rutuja Sant";
        // Act & Assert
        assertNotNull(studentName);
        assertEquals("Rutuja Sant", studentName);
    }

    // ============================================================
    // RIGHT - Are the results right?
    // Tests that normal happy-path inputs produce correct outputs.
    // ============================================================

    @Test
    @DisplayName("Right: submitTask returns accepted submission with valid inputs")
    public void testSubmitTaskReturnsAcceptedSubmission() {
        // Arrange
        String studentId = "s224506783";
        String taskId = "SIT707-8.1P";
        List<String> attachments = List.of("report.pdf");

        // Act
        Submission result = submissionService.submitTask(studentId, taskId, attachments);

        // Assert
        assertNotNull(result);
        assertEquals(studentId, result.getStudentId());
        assertEquals(taskId, result.getTaskId());
        assertEquals(attachments, result.getAttachments());
        assertNotNull(result.getSubmissionId());
    }

    @Test
    @DisplayName("Right: getTaskStatus returns PENDING after adding status")
    public void testGetTaskStatusReturnsPending() {
        // Arrange
        String submissionId = "sub123";
        taskStatusService.addSubmissionStatus(submissionId);

        // Act
        TaskStatus status = taskStatusService.getTaskStatus(submissionId);

        // Assert
        assertEquals(TaskStatus.PENDING, status);
    }

    @Test
    @DisplayName("Right: updateStatus changes status to UNDER_REVIEW")
    public void testUpdateStatusToUnderReview() {
        // Arrange
        String submissionId = "sub123";
        taskStatusService.addSubmissionStatus(submissionId);

        // Act
        taskStatusService.updateStatus(submissionId, TaskStatus.UNDER_REVIEW);
        TaskStatus status = taskStatusService.getTaskStatus(submissionId);

        // Assert
        assertEquals(TaskStatus.UNDER_REVIEW, status);
    }

    @Test
    @DisplayName("Right: addComment returns comment with valid inputs")
    public void testAddCommentReturnsComment() {
        // Arrange
        String taskId = "SIT707-8.1P";
        String authorId = "s224506783";
        String message = "Great work!";

        // Act
        Comment result = commentService.addComment(taskId, authorId, message);

        // Assert
        assertNotNull(result);
        assertNotNull(result.getCommentId());
        assertEquals(message, result.getMessage());
        assertEquals(taskId, result.getTaskId());
    }

    @Test
    @DisplayName("Right: getTaskInbox returns correct number of submissions")
    public void testGetTaskInboxReturnsSubmissions() {
        // Arrange
        String studentId = "s224506783";
        Submission s1 = submissionService.submitTask(studentId, "SIT707-8.1P", List.of("a.pdf"));
        Submission s2 = submissionService.submitTask(studentId, "SIT707-7.1P", List.of("b.pdf"));
        inboxService.addSubmission(s1);
        inboxService.addSubmission(s2);

        // Act
        List<Submission> inbox = inboxService.getTaskInbox(studentId);

        // Assert
        assertEquals(2, inbox.size());
    }

    // ============================================================
    // BOUNDARY - Boundary conditions (CORRECT acronym)
    // ============================================================

    @Test
    @DisplayName("Boundary: Conformance - invalid student id format rejected")
    public void testInvalidStudentIdFormatRejected() {
        // Arrange
        String invalidId = "rutuja";

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            submissionService.submitTask(invalidId, "SIT707-8.1P", List.of("a.pdf"));
        });
    }

    @Test
    @DisplayName("Boundary: Ordering - inbox preserves insertion order")
    public void testInboxPreservesInsertionOrder() {
        // Arrange
        String studentId = "s224506783";
        Submission s1 = submissionService.submitTask(studentId, "SIT707-6.1P", List.of("1.pdf"));
        Submission s2 = submissionService.submitTask(studentId, "SIT707-7.1P", List.of("2.pdf"));
        Submission s3 = submissionService.submitTask(studentId, "SIT707-8.1P", List.of("3.pdf"));
        inboxService.addSubmission(s1);
        inboxService.addSubmission(s2);
        inboxService.addSubmission(s3);

        // Act
        List<Submission> inbox = inboxService.getTaskInbox(studentId);

        // Assert
        assertEquals("SIT707-6.1P", inbox.get(0).getTaskId());
        assertEquals("SIT707-7.1P", inbox.get(1).getTaskId());
        assertEquals("SIT707-8.1P", inbox.get(2).getTaskId());
    }

    @Test
    @DisplayName("Boundary: Range - comment at exactly 500 chars accepted")
    public void testCommentAtExactly500CharsAccepted() {
        // Arrange
        String message = "a".repeat(500);

        // Act
        Comment result = commentService.addComment("SIT707-8.1P", "s224506783", message);

        // Assert
        assertEquals(500, result.getMessage().length());
    }

    @Test
    @DisplayName("Boundary: Range - comment at 501 chars rejected")
    public void testCommentAt501CharsRejected() {
        // Arrange
        String message = "a".repeat(501);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            commentService.addComment("SIT707-8.1P", "s224506783", message);
        });
    }

    @Test
    @DisplayName("Boundary: Reference - get status for unknown id throws")
    public void testGetStatusForUnknownIdThrows() {
        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> {
            taskStatusService.getTaskStatus("unknown_id");
        });
    }

    @Test
    @DisplayName("Boundary: Existence - get inbox returns empty list (not null)")
    public void testGetInboxReturnsEmptyListNotNull() {
        // Act
        List<Submission> result = inboxService.getTaskInbox("s224506783");

        // Assert
        assertNotNull(result);
        assertEquals(0, result.size());
    }

    @Test
    @DisplayName("Boundary: Cardinality - exactly three comments stored for same taskId")
    public void testExactlyThreeCommentsStored() {
        // Arrange
        String taskId = "SIT707-8.1P";
        commentService.addComment(taskId, "s224506783", "c1");
        commentService.addComment(taskId, "s224506783", "c2");
        commentService.addComment(taskId, "s224506783", "c3");

        // Act
        List<Comment> comments = commentService.getComments(taskId);

        // Assert
        assertEquals(3, comments.size());
    }

    @Test
    @DisplayName("Boundary: Time - comments have non-decreasing timestamps")
    public void testCommentsHaveNonDecreasingTimestamps() {
        // Arrange
        String taskId = "SIT707-8.1P";
        Comment c1 = commentService.addComment(taskId, "s224506783", "First");
        Comment c2 = commentService.addComment(taskId, "s224506783", "Second");

        // Act & Assert
        assertFalse(c2.getTimestamp().isBefore(c1.getTimestamp()));
    }

    // ============================================================
    // INVERSE - Inverse relationships
    // ============================================================

    @Test
    @DisplayName("Inverse: update status then get returns updated value")
    public void testUpdateStatusThenGetReturnsUpdatedValue() {
        // Arrange
        String id = "sub123";
        taskStatusService.addSubmissionStatus(id);

        // Act
        taskStatusService.updateStatus(id, TaskStatus.COMPLETED);
        TaskStatus status = taskStatusService.getTaskStatus(id);

        // Assert
        assertEquals(TaskStatus.COMPLETED, status);
    }

    @Test
    @DisplayName("Inverse: add submission then inbox contains it")
    public void testAddSubmissionThenInboxContainsIt() {
        // Arrange
        String studentId = "s224506783";
        Submission s = submissionService.submitTask(studentId, "SIT707-8.1P", List.of("file.pdf"));

        // Act
        inboxService.addSubmission(s);
        List<Submission> inbox = inboxService.getTaskInbox(studentId);

        // Assert
        assertTrue(inbox.stream().anyMatch(item -> item.getSubmissionId().equals(s.getSubmissionId())));
    }

    // ============================================================
    // CROSS-CHECK - Cross-checking results
    // ============================================================

    @Test
    @DisplayName("Cross-check: inbox size matches add count")
    public void testInboxSizeMatchesAddCount() {
        // Arrange
        String studentId = "s224506783";
        for (int i = 0; i < 5; i++) {
            inboxService.addSubmission(submissionService.submitTask(studentId, "SIT707-1.1P", List.of("f.pdf")));
        }

        // Act
        int size = inboxService.getTaskInbox(studentId).size();

        // Assert
        assertEquals(5, size);
    }

    @Test
    @DisplayName("Cross-check: comment count matches add count")
    public void testCommentCountMatchesAddCount() {
        // Arrange
        String taskId = "SIT707-8.1P";
        for (int i = 0; i < 4; i++) {
            commentService.addComment(taskId, "s224506783", "msg" + i);
        }

        // Act
        int size = commentService.getComments(taskId).size();

        // Assert
        assertEquals(4, size);
    }

    // ============================================================
    // ERROR CONDITIONS - Forcing error conditions
    // ============================================================

    @Test
    @DisplayName("Error: null studentId to submitTask throws exception")
    public void testSubmitTaskWithNullStudentIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            submissionService.submitTask(null, "SIT707-8.1P", List.of("a.pdf"));
        });
    }

    @Test
    @DisplayName("Error: blank studentId to submitTask throws exception")
    public void testSubmitTaskWithBlankStudentIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            submissionService.submitTask(" ", "SIT707-8.1P", List.of("a.pdf"));
        });
    }

    @Test
    @DisplayName("Error: null taskId to submitTask throws exception")
    public void testSubmitTaskWithNullTaskIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            submissionService.submitTask("s123", null, List.of("a.pdf"));
        });
    }

    @Test
    @DisplayName("Error: empty attachments to submitTask throws exception")
    public void testSubmitTaskWithEmptyAttachmentsThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            submissionService.submitTask("s123", "SIT707-8.1P", List.of());
        });
    }

    @Test
    @DisplayName("Error: null submissionId to getTaskStatus throws exception")
    public void testGetTaskStatusWithNullSubmissionIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            taskStatusService.getTaskStatus(null);
        });
    }

    @Test
    @DisplayName("Error: blank submissionId to getTaskStatus throws exception")
    public void testGetTaskStatusWithBlankSubmissionIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            taskStatusService.getTaskStatus("");
        });
    }

    @Test
    @DisplayName("Error: unknown submissionId to getTaskStatus throws exception")
    public void testGetTaskStatusWithUnknownSubmissionIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            taskStatusService.getTaskStatus("non-existent");
        });
    }

    @Test
    @DisplayName("Error: null taskId to addComment throws exception")
    public void testAddCommentWithNullTaskIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            commentService.addComment(null, "s224506783", "hello");
        });
    }

    @Test
    @DisplayName("Error: blank authorId to addComment throws exception")
    public void testAddCommentWithBlankAuthorIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            commentService.addComment("T1", "", "hello");
        });
    }

    @Test
    @DisplayName("Error: message over 500 chars to addComment throws exception")
    public void testAddCommentWithMessageOver500CharsThrows() {
        String longMessage = "a".repeat(501);
        assertThrows(IllegalArgumentException.class, () -> {
            commentService.addComment("T1", "s224506783", longMessage);
        });
    }

    @Test
    @DisplayName("Error: null studentId to getTaskInbox throws exception")
    public void testGetTaskInboxWithNullStudentIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            inboxService.getTaskInbox(null);
        });
    }

    @Test
    @DisplayName("Error: blank studentId to getTaskInbox throws exception")
    public void testGetTaskInboxWithBlankStudentIdThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            inboxService.getTaskInbox("");
        });
    }

    @Test
    @DisplayName("Error: null submission to addSubmission throws exception")
    public void testAddSubmissionWithNullThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            inboxService.addSubmission(null);
        });
    }

    // ============================================================
    // PERFORMANCE - Performance characteristics
    // ============================================================

    @Test
    @DisplayName("Performance: add 1000 comments under 1 second")
    public void testAdd1000CommentsUnder1Second() {
        // Arrange
        String taskId = "PERF-TASK";
        long startTime = System.nanoTime();

        // Act
        for (int i = 0; i < 1000; i++) {
            commentService.addComment(taskId, "s1", "m" + i);
        }
        long duration = System.nanoTime() - startTime;

        // Assert
        assertTrue(duration < 1_000_000_000L, "Adding 1000 comments took longer than 1 second: " + duration + "ns");
        assertEquals(1000, commentService.getComments(taskId).size());
    }

    @Test
    @DisplayName("Performance: add 1000 submissions under 1 second")
    public void testAdd1000SubmissionsUnder1Second() {
        // Arrange
        String studentId = "s224506783";
        long startTime = System.nanoTime();

        // Act
        for (int i = 0; i < 1000; i++) {
            Submission s = submissionService.submitTask(studentId, "TASK1-1.1P", List.of("f.pdf"));
            inboxService.addSubmission(s);
        }
        long duration = System.nanoTime() - startTime;

        // Assert
        assertTrue(duration < 1_000_000_000L, "Adding 1000 submissions took longer than 1 second: " + duration + "ns");
        assertEquals(1000, inboxService.getTaskInbox(studentId).size());
    }
}
