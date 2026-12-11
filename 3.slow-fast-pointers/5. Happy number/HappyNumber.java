
import java.util.HashSet;
import java.util.Set;

public class HappyNumber {

	public static void main(String[] args) {
		/*
		 * Write an algorithm to determine if a number n is happy.
		 * 
		 * A happy number is a number defined by the following process:
		 * 
		 * Starting with any positive integer, replace the number by the sum of the
		 * squares of its digits. Repeat the process until the number equals 1 (where it
		 * will stay), or it loops endlessly in a cycle which does not include 1. Those
		 * numbers for which this process ends in 1 are happy. Return true if n is a
		 * happy number, and false if not.
		 * 
		 * 
		 * 
		 * Example 1:
		 * 
		 * Input: n = 19 Output: true Explanation: 1 + 81 = 82 64 + 4 = 68 36 + 64 = 100
		 * 100 1 + 0 + 0 = 1
		 * 
		 * Example 2: Input: n = 2 Output: false
		 * 
		 * Constraints:
		 * 
		 * 1 <= n <= 231 - 1
		 */

		int n = 19;
		boolean isHappy = usingSlowFastPointers(n);
		System.out.println(isHappy);

	}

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

	private static int getSumOfSqOfDigit(int n) {
		int sum = 0;

		while (n > 0) {
			int digit = n % 10;

			sum = sum + (digit * digit);

			n = n / 10;
		}

		return sum;
	}

}
