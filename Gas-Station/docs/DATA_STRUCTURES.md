# Storage and invariants

Fifo<T> maintains a singly linked chain, head, tail and count. The first insertion initializes the head. Removing the last element clears the tail. Null values are rejected, empty reads return Optional.empty(), and snapshot copies in FIFO order. VehicleQueue preserves the existing Dispatcher API and delegates to this chain. There is no configured capacity beyond available memory and the int size counter.

Scheduler maps seconds to batches in a TreeMap. Separate end and arrival lists avoid ordinal priority and preserve ties. The simulation owns vehicle identity and pump lifecycle. The calendar only orders events.
