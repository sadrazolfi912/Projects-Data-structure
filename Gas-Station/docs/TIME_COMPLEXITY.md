# Time and space

For q queued vehicles, p pumps, t distinct future seconds, e scheduled events and k events in the current batch:

- Fifo enqueue, dequeue, peek, size and isEmpty take O(1). Queue memory is O(q). Snapshot takes O(q) time and space.
- Scheduling takes O(log(t+1)) amortized time including list growth. Removing a batch takes O(log(t+1)+k). The calendar occupies O(t+e). Scheduling all arrivals costs O(n log(n+1)) in the worst case.
- Dispatcher sorts once in O(p log p), then validates using a queue copy and scans in O(p+q). Recording end events may add O(p log(t+1)). Copying a snapshot costs expected O(q+p+k) time and space. QueueView takes O(q+k) plus output length.
- PumpDisplay sorts for presentation. StatisticsDisplay uses a constant number of scalar values. Rendering every queued vehicle at every step can be quadratic over a congested run, even though individual queue updates are constant time.


StationApp runs Station with the manual queue, Scheduler and Dispatcher. Pump snapshots are already ordered. See [production behavior and costs](PROJECT_REPORT_FA.md).
