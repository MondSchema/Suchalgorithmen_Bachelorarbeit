package malefiz;

public class Figure {
    private int id;
    private int teamId;
    private int field;
    private double value;
    private boolean clearedBaricade;

    public Figure(Figure old) {
        this.id = old.getId();
        this.teamId = old.getTeamId();
        this.field = old.getField();
    }
    public Figure(int id, int teamId, int nodeId) {
        this.id = id;
        this.teamId = teamId;
        this.field = nodeId;
    }

    public void setValue(Board board) {
        this.value = board.getNode(field).getHeuristicDistance();
    }

    public double getValue() {
        return this.value;
    }

    public void setField(int nodeId) {
        this.field = nodeId;
    }

    public void setClearedBaricade(boolean clearedBaricade) {
        this.clearedBaricade = clearedBaricade;
    }

    public boolean getClearedBaricade() {
        return this.clearedBaricade;
    }

    public int getId() {
        return this.id;
    }

    public int getTeamId() {
        return this.teamId;
    }

    public int getField() {
        return this.field;
    }

    @Override
    public String toString() {
        return "" + teamId + id + ":" + field;
        //return "Figure{" + "id=" + id + ", teamId=" + teamId + ", Field=" + field + '}';
    }
}
