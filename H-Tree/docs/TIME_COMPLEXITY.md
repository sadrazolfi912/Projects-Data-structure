# Time and Space Complexity

## Time Complexity

The H-Tree algorithm generates four child shapes for each recursive call.

The recurrence relation is:

T(n) = 4T(n - 1) + O(1)

The total number of generated H shapes is:

H(n) = (4^n - 1) / 3

Therefore, the time complexity is:

O(4^n)

## Space Complexity

The recursion depth is n, so the recursion stack requires O(n) space.

The generated shape list contains O(4^n) elements.

Total auxiliary and output space: O(4^n).