# Algorithms

## FIFO Vehicle Assignment

The dispatcher processes pumps in ascending ID order.

For each available pump:
1. Check whether the waiting queue is empty.
2. Read the first vehicle from the queue.
3. Start service on the available pump.
4. Remove the vehicle from the queue.
5. Store the generated service completion event in the result.

Busy pumps are skipped.

## Statistics Calculation

Average waiting time is calculated as:

Average Waiting Time = Total Waiting Time / Completed Vehicles

If no vehicles have completed service, the average waiting time is zero.

## Complexity

- Queue enqueue: O(1)
- Queue dequeue: O(1)
- Queue peek: O(1)
- Queue snapshot: O(n)
- Dispatcher assignment: O(p + n + k), excluding pump sorting during construction
- Pump display: O(p log p)
- Statistics display: O(1)

Where:
- p = number of pumps
- k = number of vehicles assigned
- n = number of vehicles in the queue


StationApp runs Station with the manual queue, Scheduler and Dispatcher. Pump snapshots are already ordered. See [production behavior and costs](PROJECT_REPORT_FA.md).
