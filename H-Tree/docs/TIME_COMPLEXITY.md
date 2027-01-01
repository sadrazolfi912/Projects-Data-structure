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

## Geometry and rendering

The recursion has T(d)=4T(d−1)+Θ(1), with (4^d−1)/3 shapes and S=4^d−1 strokes. Segment creation, fitting and one Canvas redraw each cost Θ(S) time. Retained model and temporary projection each occupy Θ(S) space, in addition to the O(d) call stack and the canvas pixel buffer. Resizing reprojects existing lines without regenerating the tree. The SVG export takes linear time and output space for bounded numeric strings.
