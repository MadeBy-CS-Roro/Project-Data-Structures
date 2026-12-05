/*
 * A time slot [start, end): it starts at the pickup time and ends at the drop-off time.
 * Two slots that overlap are treated as equal (compareTo returns 0), so a conflict
 * in a schedule can be found with one findKey.
 */
public class TimeSlot implements ITimeSlot {

    private IDateTime start; // pickup date/time
    private IDateTime end;   // drop-off date/time

    // The slot is valid only if start is before end
    public TimeSlot(IDateTime start, IDateTime end) {
        if (start == null || end == null)
            throw new IllegalArgumentException("start and end can't be null");
        if (start.compareTo(end) >= 0)
            throw new IllegalArgumentException("start must be before end");
        this.start = start;
        this.end = end;
    }

    // Returns the pickup date/time
    public IDateTime getStart() {
        return start;
    }

    // Returns the drop-off date/time
    public IDateTime getEnd() {
        return end;
    }

    // Negative: this slot ends at or before the other one starts (it comes first)
    // Positive: this slot starts at or after the other one ends (it comes after)
    // Zero: the two slots overlap
    // A slot that starts exactly when the other ends is not an overlap
    @Override
    public int compareTo(ITimeSlot other) {
        if (end.compareTo(other.getStart()) <= 0)
            return -1;
        if (start.compareTo(other.getEnd()) >= 0)
            return 1;
        return 0;
    }

    public String toString() {
        return "From " + start.format() + " to " + end.format();
    }
}
