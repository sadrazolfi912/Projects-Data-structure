# API Contract

## Public implementation

`ArrayStack, ExpressionEvaluator, CalculatorFrame`

## General rules

- Invalid required arguments are rejected with an informative exception.
- Internal mutable state is not exposed directly.
- Operations preserve the data structure's invariants.
- File and network operations (where applicable) surface I/O failures to the caller.
