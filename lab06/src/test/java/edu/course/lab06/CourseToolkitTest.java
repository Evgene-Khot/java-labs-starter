package edu.course.lab06;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Set;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoxTest {
    @Test
    void boxWorksWithStringAndIntegerTypes() {
        Box<String> textBox = new Box<>("hello");
        Box<Integer> numberBox = new Box<>(42);

        assertEquals("hello", textBox.get());
        assertEquals(42, numberBox.get());

        textBox.set("world");
        numberBox.set(7);

        assertEquals("world", textBox.get());
        assertEquals(7, numberBox.get());

        // Не компилируется: textBox.set(42); тип Box<String> запрещает передать Integer.
    }
}

class StackTest {
    @Test
    void newStackIsEmpty() {
        Stack<String> stack = new Stack<>();

        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void pushPeekAndPopUseLastInFirstOutOrder() {
        Stack<String> stack = new Stack<>();
        stack.push("first");
        stack.push("second");

        assertFalse(stack.isEmpty());
        assertEquals(2, stack.size());
        assertEquals("second", stack.peek());
        assertEquals("second", stack.pop());
        assertEquals("first", stack.pop());
        assertTrue(stack.isEmpty());
        assertEquals(0, stack.size());
    }

    @Test
    void stackWorksWithAnotherElementType() {
        Stack<Integer> stack = new Stack<>();
        stack.push(10);
        stack.push(20);

        assertEquals(20, stack.pop());
        assertEquals(10, stack.peek());
    }

    @Test
    void peekAndPopOnEmptyStackThrowNoSuchElementException() {
        Stack<String> stack = new Stack<>();

        assertThrows(NoSuchElementException.class, stack::peek);
        assertThrows(NoSuchElementException.class, stack::pop);
        assertTrue(stack.isEmpty());
    }

    @Test
    void pushRejectsNull() {
        Stack<String> stack = new Stack<>();

        assertThrows(NullPointerException.class, () -> stack.push(null));
        assertTrue(stack.isEmpty());
    }
}

class TaskAnalyticsTest {
    private final TaskAnalytics analytics = new TaskAnalytics();

    @Test
    void countsTasksByStatus() {
        List<TaskProfile> tasks = List.of(
                task("T-1", "backend", 5, TaskStatus.READY),
                task("T-2", "qa", 2, TaskStatus.READY),
                task("T-3", "backend", 5, TaskStatus.COMPLETED)
        );

        Map<TaskStatus, Integer> counts = analytics.countByStatus(tasks);

        assertEquals(Map.of(TaskStatus.READY, 2, TaskStatus.COMPLETED, 1), counts);
    }

    @Test
    void collectsUniqueCategories() {
        List<TaskProfile> tasks = List.of(
                task("T-1", "backend", 5, TaskStatus.READY),
                task("T-2", "qa", 2, TaskStatus.READY),
                task("T-3", "backend", 5, TaskStatus.COMPLETED)
        );

        Set<String> categories = analytics.uniqueCategories(tasks);

        assertEquals(Set.of("backend", "qa"), categories);
    }

    @Test
    void sortsByHoursThenIdWithoutChangingTheInputList() {
        TaskProfile fiveHoursT9 = task("T-9", "backend", 5, TaskStatus.READY);
        TaskProfile twoHours = task("T-2", "qa", 2, TaskStatus.IN_PROGRESS);
        TaskProfile fiveHoursT7 = task("T-7", "qa", 5, TaskStatus.COMPLETED);
        TaskProfile fiveHoursT1 = task("T-1", "backend", 5, TaskStatus.BLOCKED);
        List<TaskProfile> tasks = new ArrayList<>(List.of(
                fiveHoursT9, twoHours, fiveHoursT7, fiveHoursT1
        ));

        List<TaskProfile> sorted = analytics.sortByEstimatedHoursThenId(tasks);

        assertEquals(List.of(twoHours, fiveHoursT1, fiveHoursT7, fiveHoursT9), sorted);
        assertSame(fiveHoursT9, tasks.get(0));
        assertSame(twoHours, tasks.get(1));
        assertSame(fiveHoursT7, tasks.get(2));
        assertSame(fiveHoursT1, tasks.get(3));
    }

    private static TaskProfile task(String id, String category, int hours, TaskStatus status) {
        return new TaskProfile(id, "Title " + id, category, hours, status);
    }
}
