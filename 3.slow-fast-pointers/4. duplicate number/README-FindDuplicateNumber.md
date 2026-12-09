# Find the Duplicate Number

## Problem

Given an array `nums` of `n + 1` integers, where each integer is in the
range `[1, n]` inclusive, there is **exactly one repeated number**. Return
it.

You must solve it **without modifying `nums`** and using **only constant
extra space**.

**Example 1**
```
Input:  nums = [1,3,4,2,2]
Output: 2
```

**Example 2**
```
Input:  nums = [3,1,3,4,2]
Output: 3
```

**Example 3**
```
Input:  nums = [3,3,3,3,3]
Output: 3
```

**Constraints**
- `1 <= n <= 10^5`
- `nums.length == n + 1`
- `1 <= nums[i] <= n`
- Every integer appears once except one, which appears two or more times

> The snippets below use `java.util.Arrays`, `java.util.Set` and
> `java.util.HashSet`:
> ```java
> import java.util.Arrays;
> import java.util.HashSet;
> import java.util.Set;
> ```

---

## Approaches at a glance

| Approach | Time | Space | Modifies `nums`? | Meets all constraints? |
|----------|------|-------|-------------------|--------------------------|
| 1. Brute Force (pairs) | O(n²) | O(1) | No | Rules yes, but **too slow** for n up to 10⁵ |
| 2. Sorting | O(n log n) | O(1)* | **Yes** | ❌ violates "don't modify" |
| 3. HashSet | O(n) | **O(n)** | No | ❌ violates "constant space" |
| 4. Slow & Fast Pointers (Floyd) | O(n) | O(1) | No | ✅ **meets everything** |

\* sorting in place; ignoring the sort's internal stack.

All four are *correct* — the table is about which ones respect the problem's
rules.

---

## Approaches

### 1. Brute Force — O(n²) time, O(1) space

**Logic:** Compare every pair `(i, j)`; the first equal pair is the duplicate.

```java
private static int usingBruteForce(int[] nums) {

    for (int i = 0; i < nums.length; i++) {
        for (int j = i + 1; j < nums.length; j++) {

            if (nums[i] == nums[j]) {
                return nums[i];
            }
        }
    }

    return -1;
}
```

**Recall trick:** *"Check every pair."* Respects the rules, but with
`n` up to 10⁵ that's ~10¹⁰ comparisons — too slow.

---

### 2. Sorting — O(n log n) time

**Logic:** Sort the array; the duplicate sits next to its twin.

```java
private static int usingSorting(int[] nums) {

    Arrays.sort(nums);

    for (int i = 1; i < nums.length; i++) {

        if (nums[i] == nums[i - 1]) {
            return nums[i];
        }
    }

    return -1;
}
```

**Recall trick:** *"Sort, then look for equal neighbours."* ❌ **Breaks the
rules:** `Arrays.sort(nums)` **modifies the input array**. (Sorting a copy
would avoid that, but then it costs O(n) extra space.)

---

### 3. HashSet — O(n) time, O(n) space

**Logic:** Walk the array; the first number already in the set is the
duplicate.

```java
private static int usingHashSet(int[] nums) {
    Set<Integer> set = new HashSet<>();

    for (int num : nums) {

        if (set.contains(num)) {
            return num;
        }

        set.add(num);
    }

    return -1;
}
```

**Recall trick:** *"Seen it before? That's the duplicate."* ❌ **Breaks the
rules:** the set uses **O(n) extra space**, but only constant space is
allowed.

---

### 4. Slow & Fast Pointers (Floyd's cycle detection) — O(n) time, O(1) space

**Key idea — turn the array into a linked list.** Treat each index `i` as a
node whose "next" is `nums[i]`:

```
index i  ──►  nums[i]
```

Because every value is in `[1, n]` and the array has `n + 1` slots, every
value is a **valid index**, and **no value is `0`** — so nothing ever points
to index `0`. Starting at index 0, the walk can never be "stuck" and must
eventually revisit a node → it enters a **cycle**.

**Why the cycle entry is the duplicate:** two different indices hold the
same value, so that value (as a node) has **two arrows pointing into it**.
In a "tail + cycle" shape, the only node with two incoming arrows is the
**cycle entry**. So: *duplicate number = entry node of the cycle* — exactly
the *Linked List Cycle II* problem.

```java
private static int usingSlowFastPointer(int[] nums) {

    int slow = 0;
    int fast = 0;

    while (true) {
        slow = nums[slow];
        fast = nums[fast];
        fast = nums[fast];

        if (slow == fast) {
            slow = 0;
            while (slow != fast) {
                slow = nums[slow];
                fast = nums[fast];
            }
            return slow;
        }
    }
}
```

- **Phase 1:** `slow` takes 1 hop (`nums[slow]`), `fast` takes 2 hops
  (`nums[nums[fast]]`). They are guaranteed to meet inside the cycle.
- **Phase 2:** reset `slow` to `0`, leave `fast` at the meeting point, and
  move **both one hop at a time**. They meet at the **cycle entry** — the
  duplicate.

**Recall trick:** *"Array = linked list (i → nums[i]). Find the cycle (phase
1), then find its entry (phase 2). The entry is the duplicate."*

**Why phase 2 works:** the same math as *Linked List Cycle II* —
`a = (k − 1)·L + c`, where `a` = hops from the start to the entry, `c` =
hops from the meeting point to the entry, `L` = cycle length. Walking `a`
hops from the start and from the meeting point lands both on the entry.

**Why `while (true)` is safe:** the problem guarantees a duplicate, which
guarantees a cycle, so the loop always terminates.

**Trace — Example 1:** `nums = [1,3,4,2,2]`

Chain from index 0: `0 → 1 → 3 → 2 → 4 → 2 → 4 …` (cycle: `2 ⇄ 4`, entry = 2)

*Phase 1 — find a meeting point*

| loop | slow | fast | slow == fast? |
|------|------|------|----------------|
| start | 0 | 0 | — |
| 1 | `nums[0]` = 1 | `nums[nums[0]]` = `nums[1]` = 3 | no |
| 2 | `nums[1]` = 3 | `nums[nums[3]]` = `nums[2]` = 4 | no |
| 3 | `nums[3]` = 2 | `nums[nums[4]]` = `nums[2]` = 4 | no |
| 4 | `nums[2]` = 4 | `nums[nums[4]]` = `nums[2]` = 4 | **yes → meet at index 4** |

*Phase 2 — find the entry* (`slow` reset to 0, `fast` stays at 4)

| step | slow | fast | slow == fast? |
|------|------|------|----------------|
| reset | 0 | 4 | no |
| 1 | `nums[0]` = 1 | `nums[4]` = 2 | no |
| 2 | `nums[1]` = 3 | `nums[2]` = 4 | no |
| 3 | `nums[3]` = 2 | `nums[4]` = 2 | **yes → return 2** ✅ |

**Other examples**
- `[3,1,3,4,2]`: chain `0 → 3 → 4 → 2 → 3 …`; phase 1 meets at index 2,
  phase 2 reaches index 3 → **3** ✅
- `[3,3,3,3,3]`: chain `0 → 3 → 3 …` (a self-loop at 3); phase 1 meets at 3
  immediately, phase 2 returns **3** ✅

---

## Comparison

| Approach | Time | Space | Key Idea |
|----------|------|-------|----------|
| Brute Force | O(n²) | O(1) | Compare every pair |
| Sorting | O(n log n) | O(1)* | Sort, then find equal neighbours (modifies input) |
| HashSet | O(n) | O(n) | Remember seen numbers |
| Slow & Fast (Floyd) | O(n) | O(1) | Array as linked list → duplicate = cycle entry |

---

## TL;DR (for future me)

- **Best solution:** Floyd's slow/fast pointers — O(n) time, O(1) space,
  doesn't modify the array. The **only** approach that meets every
  constraint.
- **Mapping to remember:** index `i` → `nums[i]`. Values are in `[1, n]`, so
  every value is a valid index and nothing points to index 0.
- **Duplicate = cycle entry** (the node with two incoming arrows) →
  *Linked List Cycle II* in disguise.
- **Phase 1:** slow 1 hop, fast 2 hops → meet. **Phase 2:** reset slow to 0,
  both 1 hop → meet at the entry = the duplicate.
- **Sorting** modifies the input; **HashSet** uses O(n) space;
  **brute force** is O(n²) — all correct, but each breaks a rule or is too
  slow.
- **Underlying pattern:** "treat values as next-pointers" turns array
  problems into cycle-detection problems — the same trick appears in
  *Linked List Cycle II* and *Happy Number*.
