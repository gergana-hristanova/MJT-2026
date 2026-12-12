package bg.sofia.uni.fmi.mjt.vibe.entity;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class BatchAssignmentTest {
    @Test
    public void testConstructorAllowsEmptyCollectionsAndScoresAboveOne() {
        BatchAssignment assignment = new BatchAssignment(Map.of(), List.of(), 1.5);

        assertEquals(Map.of(), assignment.promptToModel(),
                "Expected an empty assignment map to be valid");
        assertEquals(List.of(), assignment.unassignedPromptIds(),
                "Expected an empty unassigned list to be valid");
        assertEquals(1.5, assignment.totalScore(), 1e-10,
                "Expected total score above one to be valid");
    }

    @Test
    public void testConstructorThrowsWithNullCollections() {
        assertThrows(IllegalArgumentException.class,
                () -> new BatchAssignment(null, List.of(), 0.0),
                "Expected constructor to reject a null assignment map");
        assertThrows(IllegalArgumentException.class,
                () -> new BatchAssignment(Map.of(), null, 0.0),
                "Expected constructor to reject a null unassigned list");
    }

    @Test
    public void testConstructorThrowsWithInvalidTotalScore() {
        assertThrows(IllegalArgumentException.class,
                () -> new BatchAssignment(Map.of(), List.of(), -0.1),
                "Expected constructor to reject a negative total score");
        assertThrows(IllegalArgumentException.class,
                () -> new BatchAssignment(Map.of(), List.of(), Double.NaN),
                "Expected constructor to reject a NaN total score");
        assertThrows(IllegalArgumentException.class,
                () -> new BatchAssignment(Map.of(), List.of(), Double.POSITIVE_INFINITY),
                "Expected constructor to reject an infinite total score");
    }

    @Test
    public void testConstructorThrowsWithInvalidAssignmentIds() {
        Map<String, String> nullPromptIdAssignment = new HashMap<>();
        nullPromptIdAssignment.put(null, "atlas");
        Map<String, String> nullModelIdAssignment = new HashMap<>();
        nullModelIdAssignment.put("p1", null);

        assertThrows(IllegalArgumentException.class,
                () -> new BatchAssignment(Map.of(" ", "atlas"), List.of(), 0.0),
                "Expected constructor to reject a blank prompt id");
        assertThrows(IllegalArgumentException.class,
                () -> new BatchAssignment(nullPromptIdAssignment, List.of(), 0.0),
                "Expected constructor to reject a null prompt id");
        assertThrows(IllegalArgumentException.class,
                () -> new BatchAssignment(Map.of("p1", " "), List.of(), 0.0),
                "Expected constructor to reject a blank model id");
        assertThrows(IllegalArgumentException.class,
                () -> new BatchAssignment(nullModelIdAssignment, List.of(), 0.0),
                "Expected constructor to reject a null model id");
    }

    @Test
    public void testConstructorThrowsWithInvalidUnassignedPromptIds() {
        List<String> nullPromptIds = new ArrayList<>();
        nullPromptIds.add(null);

        assertThrows(IllegalArgumentException.class,
                () -> new BatchAssignment(Map.of(), List.of(" "), 0.0),
                "Expected constructor to reject a blank unassigned prompt id");
        assertThrows(IllegalArgumentException.class,
                () -> new BatchAssignment(Map.of(), nullPromptIds, 0.0),
                "Expected constructor to reject a null unassigned prompt id");
    }

    @Test
    public void testCollectionsAreDefensivelyCopiedAndUnmodifiable() {
        Map<String, String> mutableAssignments = new HashMap<>();
        mutableAssignments.put("p1", "atlas");
        List<String> mutableUnassignedIds = new ArrayList<>();
        mutableUnassignedIds.add("p2");
        BatchAssignment assignment = new BatchAssignment(mutableAssignments, mutableUnassignedIds, 0.5);
        mutableAssignments.put("p3", "bolt");
        mutableUnassignedIds.add("p4");

        assertEquals(Map.of("p1", "atlas"), assignment.promptToModel(),
                "Expected changes to the original map not to affect the assignment");
        assertEquals(List.of("p2"), assignment.unassignedPromptIds(),
                "Expected changes to the original list not to affect the assignment");
        assertThrows(UnsupportedOperationException.class,
                () -> assignment.promptToModel().put("p3", "bolt"),
                "Expected assignment map to be unmodifiable");
        assertThrows(UnsupportedOperationException.class,
                () -> assignment.unassignedPromptIds().add("p4"),
                "Expected unassigned prompt ids to be unmodifiable");
    }
}
