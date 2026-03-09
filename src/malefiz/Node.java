package malefiz;

import java.util.ArrayList;
import java.util.List;

public class Node {
    private final int id;
    private List<Node> neighbors;
    private boolean isBlocked;
    private double heuristicDistance;

    public Node(int id) {
        this.id = id;
        //this.figure = null;
        this.neighbors = new ArrayList<>();
        this.isBlocked = false;
    }

    public void assignDistance(int distance) {
        this.heuristicDistance = Math.abs(distance - 38);
    }

    public void manhattanDistance(int x, int y, int xGoal, int yGoal) {
        this.heuristicDistance = Math.abs(x - xGoal) + Math.abs(y - yGoal);
    }

    public void setHeuristicDistance(double heuristicDistance) {
        this.heuristicDistance = heuristicDistance;
    }

    public double getHeuristicDistance() {
        return heuristicDistance;
    }

    public int getId(){
        return id;
    }

    public List<Node> getNeighbors() {
        return neighbors;
    }

    public boolean getIsBlocked() {
        return isBlocked;
    }

    public void addNeighbor(Node neighbor) {
        if (!neighbors.contains(neighbor)) {
            neighbors.add(neighbor);
        }
    }

    public void  setIsBlocked(boolean blocked) {
        this.isBlocked = blocked;
    }

    @Override
    public String toString() {
        return "Feld " + id;
        //return "Node{" + "id=" + id + ", blocked=" + isBlocked + ", figure=" + figure + '}';
    }
}
