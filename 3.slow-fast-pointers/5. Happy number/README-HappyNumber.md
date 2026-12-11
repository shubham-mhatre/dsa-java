# Happy Number

## Problem

A number is **happy** if repeatedly replacing it with the **sum of the
squares of its digits** eventually reaches `1` (where it stays). If instead
the process loops forever in a cycle that does not include `1`, the number
is **not** happy.

Given a positive integer `n`, return `true` if it is happy, otherwise `false`.

**Example 1**
```
Input:  n = 19
Output: true
Explanation:
  1² + 9²     = 82
  8² + 2²     = 68
  6² + 8²     = 100
  1² + 0² + 0² = 1
```

**Example 2**
```
Input:  n = 2
Output: false
```

**Constraints**
- `1 <= n <= 2^31 - 1`

> The snippets below use `java.util.HashSet` and `java.util.Set`:
> ```java
> import java.util.HashSet;
> import java.util.Set;
> ```

---

## Key idea — it's a cycle-detection problem

Define `next(n)` = the sum of the squares of `n`'s digits. Repeatedly
applying it gives a sequence of numbers — exactly like following `next`
pointers in a linked list, except the "nodes" are **numbers**.

The sequence always ends in one of two ways:
- it reaches **`1`**, and `next(1) = 1` — a **self-loop** → **happy**
- it falls into the cycle **`4 → 16 → 37 → 58 → 89 → 145 → 42 → 20 → 4`**
  and never reaches 1 → **not happy**

**Why it can't run forever without repeating:** after the first step the
value is at most `810` (a 10-digit number gives at most `10 × 81`). So the
sequence lives in a small finite space and must eventually repeat.

**Shared helper — the `next()` function:**
```java
private static int getSumOfSqOfDigit(int n) {
    int sum = 0;

    while (n > 0) {
        int digit = n % 10;

        sum = sum + (digit * digit);

        n = n / 10;
    }

    return sum;
}
```

---

## Approaches

### 1. Brute Force (HashSet of seen numbers)

**Logic:** Keep applying `next()`. If you reach `1` → happy. If you ever see
a number **you've already seen** (before reaching 1) → you're in a cycle
that doesn't include 1 → not happy.

```java
private static boolean usingBruteForce(int n) {

    Set<Integer> visited = new HashSet<>();

    while (n != 1) {

        // Check if number is already visited
        if (visited.contains(n)) {
            return false;
        }

        // Store the number
        visited.add(n);

        // Calculate sum of squares of digits
        n = getSumOfSqOfDigit(n);
    }

    return true;
}
```

**Recall trick:** *"Seen this number before? Then it's looping → not happy.
Reached 1? Happy."* Correct and simple, but it **stores every number it
visits**.

---

### 2. Slow & Fast Pointers (Floyd) — O(1) extra space

**Logic:** Treat `next()` as the "next pointer". `slow` applies it **once**
per loop, `fast` applies it **twice**. They are guaranteed to meet (both
reach 1, or both end up circling in the other cycle). **When they meet,
`n` is happy exactly if the meeting value is `1`.**

```java
private static boolean usingSlowFastPointers(int n) {
    int slow = n;
    int fast = n;

    while (true) {
        slow = getSumOfSqOfDigit(slow);
        fast = getSumOfSqOfDigit(fast);
        fast = getSumOfSqOfDigit(fast);

        if (slow == fast) {
            return slow == 1;
        }
    }
}
```

**Recall trick:** *"Slow does one next(), fast does two. When they meet:
meeting value 1 → happy, otherwise → not happy."*

**Why `return slow == 1` is the whole answer:** `1` is a fixed point
(`next(1) = 1`), so if the sequence reaches 1, both pointers get stuck there
and meet **on 1**. If it falls into the 8-number cycle instead, they meet
**somewhere in that cycle** — never on 1.

**Why `while (true)` is safe:** the sequence always reaches 1 or enters the
8-cycle (finite state space), so the pointers always meet.

**Trace 1 — `n = 19` (happy)** — chain: `19 → 82 → 68 → 100 → 1 → 1 …`

| loop | slow | fast | slow == fast? |
|------|------|------|----------------|
| start | 19 | 19 | — |
| 1 | `f(19)` = 82 | `f(f(19))` = `f(82)` = 68 | no |
| 2 | `f(82)` = 68 | `f(f(68))` = `f(100)` = 1 | no |
| 3 | `f(68)` = 100 | `f(f(1))` = 1 | no |
| 4 | `f(100)` = 1 | `f(f(1))` = 1 | **yes → `slow == 1` → `true`** ✅ |

**Trace 2 — `n = 2` (not happy)** — chain: `2 → 4 → 16 → 37 → 58 → 89 → 145 → 42 → 20 → 4 …`

| loop | slow | fast |
|------|------|------|
| start | 2 | 2 |
| 1 | 4 | 16 |
| 2 | 16 | 58 |
| 3 | 37 | 145 |
| 4 | 58 | 20 |
| 5 | 89 | 16 |
| 6 | 145 | 58 |
| 7 | 42 | 145 |
| 8 | 20 | 20 → **meet on 20 ≠ 1 → `false`** ✅ |

**Edge case:** `n = 1` → both pointers are already on 1 and stay there → they
meet on 1 → `true`.

---

## Complexity

- **Time:** O(log n) for the first digit-sum (a number has ~log₁₀ n digits).
  After that every value is ≤ 810, so the remaining steps cost a constant.
  Both approaches share this.
- **Space:**
  - HashSet approach: stores one number per step before a repeat. In
    practice that's just a handful of values (the standard analysis quotes
    O(log n)).
  - Slow & fast: **O(1)** — just two integers.

## Comparison

| Approach | Time | Space | Key Idea |
|----------|------|-------|----------|
| Brute Force (HashSet) | O(log n) | small set (≈ O(log n))* | Remember seen numbers; a repeat means a cycle without 1 |
| Slow & Fast (Floyd) | O(log n) | **O(1)** | Two pointers over `next()`; meet on 1 → happy, otherwise not |

\* a handful of values in practice.

---

## TL;DR (for future me)

- **Best solution:** Floyd's slow/fast pointers with `next(n)` = sum of
  squares of digits — O(1) extra space. *"Slow = one next(), fast = two.
  When they meet: meeting value 1 → happy, else not happy."*
- **Brute force:** HashSet of seen numbers; a repeat → not happy; reaching 1
  → happy.
- **Why it's finite:** after one step the value is ≤ 810, so the sequence
  must reach 1 or repeat. Every unhappy number falls into the cycle
  `4, 16, 37, 58, 89, 145, 42, 20`.
- **Gotcha:** `1` is a self-loop (`next(1) = 1`), so both pointers meet *on*
  1 for happy numbers — the `slow == 1` check is what separates the two
  outcomes.
- **Underlying pattern:** cycle detection works on any "next-state" process,
  not just linked lists — same idea as *Linked List Cycle* and *Find the
  Duplicate Number*.
