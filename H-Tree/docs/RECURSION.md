# Recursive Algorithm

## Base Case

When depth reaches zero, the function stops.

## Recursive Case

1. Create the current H shape.
2. Calculate four child centers.
3. Reduce the child length by sqrt(2).
4. Call the function four times with depth - 1.

## Shape Count

| Depth | H Shapes |
|---|---:|
| 1 | 1 |
| 2 | 5 |
| 3 | 21 |
| 4 | 85 |
| 5 | 341 |
| 6 | 1365 |
| 7 | 5461 |