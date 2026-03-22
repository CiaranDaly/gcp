
public class Agent {
    private final int id;
    private int colour;           // 0 to numcolours - 1
    private boolean inConflict;  // true if any neighbor shares this colour

    public Agent(int id, int colour) {
        this.id = id;
        this.colour = colour;
    }

    public int getId()            { return id; }
    public int getcolour()         { return colour; }
    public void setcolour(int c)   { this.colour = c; }
    public boolean isInConflict() { return inConflict; }
    public void setInConflict(boolean b) { this.inConflict = b; }
}