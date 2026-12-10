
# 3.12 Programming Challenge: Sequential Collection

**Author:** LeAnn Johnson

## Project Overview

A generic, array-based sequential collection that stores `TaskRecord` objects
(id, title, priority) in order. It does not use `ArrayList`, `LinkedList`, or
any other Java collection internally.

The collection supports indexed access, replacement, insertion, removal,
searching, clearing, and automatic resizing while preserving logical order.

## Files

| File | Purpose |
|------|---------|
| `src/main/java/SequentialCollection.java` | Interface provided by the instructor |
| `src/main/java/TaskRecord.java` | Task record provided by the instructor |
| `src/main/java/ArraySequentialCollection.java` | My array-based implementation |
| `src/main/java/ChallengeDemo.java` | Demonstration program |
| `src/test/java/SequentialCollectionTest.java` | JUnit 5 tests |
| `README.md` | Project documentation and analysis |
| `demo-output.png` | Demonstration output |
| `test-results.png` | JUnit test results |

## Development Environment

- Java 21
- BlueJ
- JUnit 5
- GitHub

## How to Build and Run (BlueJ)

1. Put all five Java source files in one BlueJ project.
2. Click **Compile**.
3. Right-click `ChallengeDemo` and choose `void main(String[] args)`.
4. Make sure JUnit 5 is enabled in BlueJ.
5. Right-click `SequentialCollectionTest` and choose **Test All**.

## Demo Output

The demonstration program:

- Creates a collection with an initial capacity of 2.
- Adds four TaskRecord objects.
- Inserts a task at index 2.
- Replaces the task at index 0.
- Searches for existing and missing tasks.
- Removes the task at index 1.
- Displays the final collection in logical order.
- Prints the final size.

During the demonstration, the capacity increases from 2 to 4 and then
from 4 to 8. The final collection contains four tasks with a capacity of 8.

![Demo output](demo-output.png)

## Representation Choice: Dynamic Array

Items are stored in a private `Object[] elements` array. A separate
`int size` counts how many positions are actually used. When the array
is full, its capacity doubles, except when growing from zero capacity
to one.

### Why an Array Fits This Workload

- **Frequent appends:** Adding at the end is O(1) when space is available.
  Doubling the capacity reduces the frequency of resizing.
- **Occasional indexed access:** `get(index)` reads an array position
  directly in O(1) time.
- **Occasional positional insertion and removal:** These operations
  require shifting elements, which can take O(n) time.
- **Sequential search:** A loop examines the logical elements until
  a match is found or the end of the collection is reached.
- **Preserving order:** Array positions represent the logical order
  of the collection.

The main trade-offs are that inserting or removing near the beginning
requires shifting elements, resizing requires copying existing elements,
and unused capacity requires additional memory.

## Representation Invariants

1. The elements array is never null.
2. The logical size must satisfy `0 <= size <= elements.length`.
3. Logical elements occupy positions 0 through size - 1.
4. Array order matches the logical order of the collection.
5. Unused positions are not treated as logical elements.
6. Unused positions are cleared after removal and clear operations
   so unnecessary references are not retained.

## Implementation and Complexity Analysis

In this analysis, n represents the number of logical elements in the
collection, not the capacity of the backing array.

| Operation | Best Case | Worst Case | Explanation |
|-----------|-----------|------------|-------------|
| `size()` | O(1) | O(1) | Returns the maintained size field. |
| `get(index)` | O(1) | O(1) | Reads an array position directly after validating the index. |
| `indexOf(element)` | O(1) | O(n) | The first element may match, or every element may need to be examined. |
| `add(element)` | O(1) | O(n) | Appends directly when space is available. A full array requires copying existing elements. Amortized cost is O(1). |
| `add(index, element)` | O(1) | O(n) | Inserting at the end with available space requires no shifting. Beginning insertion requires shifting all existing elements. Resizing may also be required. |
| `remove(index)` | O(1) | O(n) | Removing the final element requires no shifting. Removing the first element requires shifting the remaining n - 1 elements. |
| `clear()` | O(1) | O(n) | An empty collection requires no clearing. Otherwise, every logical position is set to null. |

## Written Responses

### 1. Why did you select the array-based representation?

The expected workload includes frequent appends, occasional indexed access,
and sequential searching. An array provides O(1) indexed access and efficient
appends when space is available. I also found the array representation easier
to implement and test than managing linked nodes. I had previous experience
working with a similar collection earlier in the course.

### 2. What are the most important representation invariants?

The logical size must always satisfy `0 <= size <= elements.length`.
The logical elements must occupy positions 0 through size - 1 in their
correct order. Every operation must preserve these conditions.

### 3. How does insertion preserve the order of existing elements?

The `add(index, element)` method first validates the insertion position
and ensures that enough capacity is available.

A loop starts at the final logical element and moves each element one
position to the right until it reaches the insertion position. Moving
backward prevents existing elements from being overwritten before they
are copied.

The new element is then stored at the requested index, and size increases
by one.

### 4. How does removal preserve the order of remaining elements?

The `remove(index)` method validates the index and saves the element being
removed. A loop moves each later element one position to the left.

This closes the gap without changing the relative order of the remaining
elements. The size decreases by one, and the first unused position is set
to null to prevent an unnecessary reference from being retained.

The method then returns the removed element.

### 5. Which operation is most expensive, and why?

One of the most expensive operations is inserting at the beginning of
a full array.

The existing n elements must first be copied into a larger array.
The elements must then be shifted one position to the right.

Although this requires approximately 2n copying and shifting operations,
the overall time complexity remains O(n).

### 6. What boundary case required the most careful implementation?

Insertion at index size required careful consideration because it is
valid for `add(index, element)` but invalid for `get`, `set`, and `remove`.

I used two separate validation methods:

- `checkElementIndex` validates positions from 0 through size - 1.
- `checkInsertionIndex` validates positions from 0 through size.

Another important boundary case was growing from zero capacity.
Doubling zero would still result in zero, so the first addition to
a collection with zero capacity increases the capacity to one.

### 7. How do the tests provide evidence that invariants are preserved?

The tests verify returned values, logical size, element order, and
capacity after collection operations.

The invalid index test verifies that unsuccessful operations leave
the collection unchanged.

The resizing tests verify that existing elements remain in their
original order after the array grows. Additional tests verify that
capacity remains at least as large as size during repeated additions
and removals.

### 8. Under what workload might a linked list be preferable?

A singly linked list might be preferable if the program frequently
inserted or removed elements at the beginning of the collection.

These operations can be performed by updating references instead
of shifting existing elements. A linked list also does not require
resizing and copying an entire backing array.

However, indexed access and locating middle positions require
traversal. Each node also requires additional memory for its
next reference.

## Array-Specific Analysis

### Why Geometric Growth Is Better Than Growing by One

If the array increased its capacity by one each time it became full,
every subsequent append would require copying the existing elements.

Building a collection of n elements this way would require approximately
n²/2 copying operations, resulting in O(n²) total copying work.

Doubling the capacity means resizing occurs less frequently.
The total copying work across n appends starting from an empty
collection with a fixed initial capacity is O(n), resulting in
an amortized append cost of O(1).

### Resizing Append Versus Amortized Append

An individual append that triggers resizing takes O(n) time because
the existing elements must be copied into a larger array.

An append that does not require resizing takes O(1) time.

Because the capacity doubles, the total cost of a sequence of n
appends starting from an empty collection is O(n). Therefore,
the amortized cost per append is O(1).

Amortized complexity describes the cost distributed across a sequence
of operations rather than the worst-case cost of an individual operation.

### Time and Space Trade-Off of Unused Capacity

After doubling the capacity, approximately half of the array may
be unused. This additional storage reduces how frequently the
array must resize.

Increasing capacity by a smaller amount would reduce unused storage
but require more frequent copying.

The current implementation does not shrink the backing array after
removal, so unused capacity may remain even when the logical size
decreases.

## Testing Summary

`SequentialCollectionTest` contains 24 JUnit 5 tests.

### Shared Collection Tests

- New collection is empty.
- Append one element.
- Append several elements and preserve order.
- Insert at the beginning.
- Insert in the middle.
- Insert at the current size.
- Replace an element and return the previous value.
- Remove the first element.
- Remove a middle element.
- Remove the final element.
- Search returns the first matching index.
- Search returns -1 when an element is missing.
- Null search and retrieval work correctly.
- Clear creates a reusable empty collection.
- Invalid indices throw the required exception and leave the
  collection unchanged.
- An empty collection rejects invalid retrieval and removal.

### Array-Specific Tests

- Growth from zero capacity.
- Append that triggers resizing.
- Order preservation after resizing.
- Multiple resizing events.
- Insertion into a full array preserves order.
- Capacity remains at least as large as size.
- Negative initial capacity throws IllegalArgumentException.

### Domain Object Test

- Collection works correctly with TaskRecord objects and uses
  logical equality when searching.

### Test Results

| Measurement | Result |
|-------------|--------|
| Required minimum tests | 12 |
| Implemented tests | 24 |
| Passed | 24 |
| Errors | 0 |
| Failures | 0 |
| Recorded execution time | 107 ms |

All 24 JUnit tests passed successfully in BlueJ.

The tests provide evidence that the implementation preserves logical
order, maintains size correctly, handles boundary conditions, and
supports the required collection operations.

![All 24 tests passing](test-results.png)

## Design Notes

- The collection uses generics and supports multiple reference types,
  including String, Integer, and TaskRecord.
- Null elements are permitted.
- Searching uses `Objects.equals` to support null-safe logical equality.
- TaskRecord is a Java record, so equality compares its ID, title,
  and priority.
- The `capacity()` method is specific to ArraySequentialCollection and
  is not part of the shared SequentialCollection interface.
- The default initial capacity is 10.
- Negative initial capacity throws IllegalArgumentException.
- Zero initial capacity is permitted and grows to one on the first add.
- Removal and clear operations release unused references.
- The implementation does not automatically sort elements by priority.

## AI Use and Verification

ChatGPT was used after completing the programming challenge to review
my finished work against the assignment rubric and identify any missing
submission requirements.

No AI assistance was used to develop the implementation, write the
tests, or complete the original complexity analysis.

I independently compiled and tested my program in BlueJ, with all
24 tests passing and zero errors or failures.

## Repository

https://github.com/leannd123/sequential-collection-3-12
