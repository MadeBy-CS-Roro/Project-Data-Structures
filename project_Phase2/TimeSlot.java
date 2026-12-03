public class TimeSlot implements ITimeSlot{
    
    private IDateTime start;
    private IDateTime end;

    public TimeSlot(IDateTime start, IDateTime end) throws IllegalArgumentException{
        this.start = start;
        this.end = end;
    }

    public IDateTime getStart(){
        return start;
    }

    public IDateTime getEnd(){
        return end;
    }

    @Override 
    public int compareTo(ITimeSlot other){
        if(end.compareTo(other.getStart()) <= 0)
            return -1;
        else if(start.compareTo(other.getEnd()) >= 0)
            return 1;
        else 
            return 0;
    } 

    public String toString(){
        return "From " + start.format() + " to " + end.format();
    }
}
