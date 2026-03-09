package expectiminimax;

import malefiz.Board;
import malefiz.Figure;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Node {
    private NodeType type;
    private NodeType parentType;
    private List<Node> children;
    private Board board;
    private String[] parts;
    private Double value;

    public List<Double> goalScore = new ArrayList<>();
    public List<Double> barricadesOnPathScore = new ArrayList<>();
    public List<Double> figuresNearBarricadeScore = new ArrayList<>();
    public List<Double> nearGoalDistanceScore = new ArrayList<>();
    public List<Double> supportedScore = new ArrayList<>();
    public Map<Figure, Integer> figuresAtTree = new HashMap<>();
    public List<Integer> barricadesAtTree = new ArrayList<>();
    public List<Double> enemyProximityWeightScore = new ArrayList<>();

    public Node(NodeType type, NodeType parentType, Board board, Double value) {
        this.type = type;
        this.parentType = parentType;
        this.children = new ArrayList<>();
        this.board = board;
        this.value = value;
    }

    public NodeType getType() {
        return type;
    }

    public NodeType getParentType() { return parentType; }

    public List<Node> getChildren() {
        return children;
    }

    public void addChildren(Node node) {
        children.add(node);
    }

    public Double getValue() {
        return value;
    }

    public void setType(NodeType type) {
        this.type = type;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public Board getBoard() {
        return board;
    }

    public void setParts(String[] parts) {
        this.parts = parts;
    }

    public String[] getParts() {
        return parts;
    }

    @Override
    public String toString() {
        return "nodeType=" + type + ";" + "children=" + children;
    }
}

