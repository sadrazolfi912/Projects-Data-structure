# P07 Technical Report — Stack Calculator

1. **Goal:** Evaluate infix arithmetic and make stack operations visible.
2. **Data structures:** Two manually implemented array-backed stacks: operands and operators.
3. **Algorithm:** Tokenize numbers/operators; apply shunting-yard precedence and associativity; reduce operators using the operand stack; reject malformed syntax and division by zero.
4. **Complexity:** O(n) time and O(n) space for n tokens; each token is pushed/popped a constant number of times.
5. **Input/output:** Infix string; numeric result, postfix trace and step snapshots. Swing GUI accepts input and displays both stacks simultaneously, one recorded operation at a time; the user can advance manually or use timed automatic playback.
6. **Tests:** Precedence, parentheses, unary operators, right-associative exponentiation, malformed expressions and division by zero.
7. **Visual output:** Swing window has expression input, two live stack columns, step details, manual Next Step and adjustable-speed Auto Play controls. Each recorded step contains snapshots of both stacks.
8. **Limitations:** GUI displays the completed evaluation trace rather than a timed animation; a future enhancement can add step controls and adjustable playback speed.


## Implementation notes

See the source packages and the focused design documents in this `docs/` directory.
