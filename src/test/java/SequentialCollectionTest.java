import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class SequentialCollectionTest {

    // Builds a small collection of Strings: [A, B, C]
    private ArraySequentialCollection<String> makeAbc() {
        ArraySequentialCollection<String> list = new ArraySequentialCollection<>();
        list.add("A");
        list.add("B");
        list.add("C");
        return list;
    }

    @Test
    public void newCollectionIsEmpty() {
        ArraySequentialCollection<String> list = new ArraySequentialCollection<>();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
    }

    @Test
    public void appendOneElement() {
        ArraySequentialCollection<String> list = new ArraySequentialCollection<>();
        list.add("A");
        assertEquals(1, list.size());
        assertFalse(list.isEmpty());
        assertEquals("A", list.get(0));
    }

    @Test
    public void appendSeveralPreservesOrder() {
        ArraySequentialCollection<String> list = makeAbc();
        assertEquals(3, list.size());
        assertEquals("A", list.get(0));
        assertEquals("B", list.get(1));
        assertEquals("C", list.get(2));
    }

    @Test
    public void insertAtBeginning() {
        ArraySequentialCollection<String> list = makeAbc();
        list.add(0, "X");
        assertEquals(4, list.size());
        assertEquals("X", list.get(0));
        assertEquals("A", list.get(1));
        assertEquals("B", list.get(2));
        assertEquals("C", list.get(3));
    }

    @Test
    public void insertInMiddle() {
        ArraySequentialCollection<String> list = makeAbc();
        list.add(1, "X");
        assertEquals(4, list.size());
        assertEquals("A", list.get(0));
        assertEquals("X", list.get(1));
        assertEquals("B", list.get(2));
        assertEquals("C", list.get(3));
    }

    @Test
    public void insertAtCurrentSize() {
        ArraySequentialCollection<String> list = makeAbc();
        list.add(3, "X");
        assertEquals(4, list.size());
        assertEquals("C", list.get(2));
        assertEquals("X", list.get(3));
    }

    @Test
    public void setReplacesAndReturnsPreviousValue() {
        ArraySequentialCollection<String> list = makeAbc();
        String old = list.set(1, "X");
        assertEquals("B", old);
        assertEquals("X", list.get(1));
        assertEquals(3, list.size());
    }

    @Test
    public void removeFirstElement() {
        ArraySequentialCollection<String> list = makeAbc();
        String removed = list.remove(0);
        assertEquals("A", removed);
        assertEquals(2, list.size());
        assertEquals("B", list.get(0));
        assertEquals("C", list.get(1));
    }

    @Test
    public void removeMiddleElement() {
        ArraySequentialCollection<String> list = makeAbc();
        String removed = list.remove(1);
        assertEquals("B", removed);
        assertEquals(2, list.size());
        assertEquals("A", list.get(0));
        assertEquals("C", list.get(1));
    }

    @Test
    public void removeFinalElement() {
        ArraySequentialCollection<String> list = makeAbc();
        String removed = list.remove(2);
        assertEquals("C", removed);
        assertEquals(2, list.size());
        assertEquals("B", list.get(1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(2));
    }

    @Test
    public void indexOfReturnsFirstMatch() {
        ArraySequentialCollection<String> list = makeAbc();
        list.add("A");
        assertEquals(0, list.indexOf("A"));
        assertEquals(2, list.indexOf("C"));
        assertTrue(list.contains("B"));
    }

    @Test
    public void indexOfReturnsMinusOneWhenMissing() {
        ArraySequentialCollection<String> list = makeAbc();
        assertEquals(-1, list.indexOf("Z"));
        assertFalse(list.contains("Z"));
    }

    @Test
    public void nullSearchAndRetrievalWork() {
        ArraySequentialCollection<String> list = new ArraySequentialCollection<>();
        list.add("A");
        list.add(null);
        list.add("B");
        assertEquals(3, list.size());
        assertNull(list.get(1));
        assertEquals(1, list.indexOf(null));
        assertTrue(list.contains(null));
        assertEquals(2, list.indexOf("B"));
        assertFalse(makeAbc().contains(null));
    }

    @Test
    public void clearCreatesReusableEmptyCollection() {
        ArraySequentialCollection<String> list = makeAbc();
        list.clear();
        assertTrue(list.isEmpty());
        assertEquals(0, list.size());
        assertEquals(-1, list.indexOf("A"));

        list.add("X");
        assertEquals(1, list.size());
        assertEquals("X", list.get(0));
    }

    @Test
    public void invalidIndicesThrowAndLeaveCollectionUnchanged() {
        ArraySequentialCollection<String> list = makeAbc();

        assertThrows(IndexOutOfBoundsException.class, () -> list.get(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(3));
        assertThrows(IndexOutOfBoundsException.class, () -> list.set(3, "X"));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(-1));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(3));
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(-1, "X"));
        assertThrows(IndexOutOfBoundsException.class, () -> list.add(4, "X"));

        assertEquals(3, list.size());
        assertEquals("A", list.get(0));
        assertEquals("B", list.get(1));
        assertEquals("C", list.get(2));
    }

    @Test
    public void emptyCollectionRejectsGetAndRemove() {
        ArraySequentialCollection<String> list = new ArraySequentialCollection<>();
        assertThrows(IndexOutOfBoundsException.class, () -> list.get(0));
        assertThrows(IndexOutOfBoundsException.class, () -> list.remove(0));
        list.add(0, "A");
        assertEquals(1, list.size());
    }

    // ----- Array-specific tests -----

    @Test
    public void growthFromZeroCapacity() {
        ArraySequentialCollection<String> list = new ArraySequentialCollection<>(0);
        assertEquals(0, list.capacity());
        list.add("A");
        assertEquals(1, list.capacity());
        assertEquals("A", list.get(0));
    }

    @Test
    public void appendThatTriggersResizing() {
        ArraySequentialCollection<String> list = new ArraySequentialCollection<>(2);
        list.add("A");
        list.add("B");
        assertEquals(2, list.capacity());
        list.add("C");
        assertEquals(4, list.capacity());
        assertEquals(3, list.size());
    }

    @Test
    public void orderPreservedAfterResizing() {
        ArraySequentialCollection<Integer> list = new ArraySequentialCollection<>(1);
        for (int i = 0; i < 20; i++) {
            list.add(i);
        }
        assertEquals(20, list.size());
        for (int i = 0; i < 20; i++) {
            assertEquals(i, list.get(i));
        }
    }

    @Test
    public void multipleResizingEvents() {
        ArraySequentialCollection<Integer> list = new ArraySequentialCollection<>(1);
        list.add(0);
        assertEquals(1, list.capacity());
        list.add(1);
        assertEquals(2, list.capacity());
        list.add(2);
        assertEquals(4, list.capacity());
        list.add(3);
        list.add(4);
        assertEquals(8, list.capacity());
    }

    @Test
    public void insertIntoFullArrayResizesAndKeepsOrder() {
        ArraySequentialCollection<String> list = new ArraySequentialCollection<>(3);
        list.add("A");
        list.add("B");
        list.add("C");
        list.add(1, "X");
        assertEquals(6, list.capacity());
        assertEquals("A", list.get(0));
        assertEquals("X", list.get(1));
        assertEquals("B", list.get(2));
        assertEquals("C", list.get(3));
    }

    @Test
    public void capacityStaysAtLeastSize() {
        ArraySequentialCollection<Integer> list = new ArraySequentialCollection<>(0);
        for (int i = 0; i < 25; i++) {
            list.add(i);
            assertTrue(list.capacity() >= list.size());
        }
        for (int i = 0; i < 25; i++) {
            list.remove(0);
            assertTrue(list.capacity() >= list.size());
        }
        assertTrue(list.isEmpty());
    }

    @Test
    public void negativeInitialCapacityThrows() {
        assertThrows(IllegalArgumentException.class,
                () -> new ArraySequentialCollection<String>(-1));
    }

    @Test
    public void worksWithTaskRecord() {
        ArraySequentialCollection<TaskRecord> tasks = new ArraySequentialCollection<>();
        TaskRecord setup = new TaskRecord("T-101", "Configure repository", 3);
        TaskRecord tests = new TaskRecord("T-102", "Create unit tests", 5);
        tasks.add(setup);
        tasks.add(tests);
        assertEquals(1, tasks.indexOf(new TaskRecord("T-102", "Create unit tests", 5)));
        assertTrue(tasks.contains(setup));
        assertFalse(tasks.contains(new TaskRecord("T-999", "Not added", 1)));
    }
}
