package expectiminimax;

import malefiz.Board;
import malefiz.DistanceMap;
import malefiz.Figure;
import malefiz.Main;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static expectiminimax.NodeType.*;

public class Expectiminimax {

    public List<Double> goalScore = new ArrayList<>();
    public List<Double> barricadesOnPathScore = new ArrayList<>();
    public List<Double> figuresNearBarricadeScore = new ArrayList<>();
    public List<Double> nearGoalDistanceScore = new ArrayList<>();
    public List<Double> supportedScore = new ArrayList<>();


    public static double expectiminimax(Node root, int depth, int agentId, DistanceMap distanceMap, int rolled) {
        Board state = root.getBoard();
        NodeType nodeType = root.getType();

        List<Figure> team;
        if (nodeType == MAX || root.getParentType() == MIN) {
            team = state.getTeams().get(agentId);
        } else if (nodeType == MIN || root.getParentType() == MAX) {
            team = state.getTeams().get((agentId + 1) % 2);
        } else {
            team = null;
        }

        Main.conNodes += 1;

        if (depth <= 0 || nodeType == NodeType.TERMINAL) {
            root.setType(NodeType.TERMINAL);
            //System.out.println(board.evaluateStateSimple((agentId + 1) % 2));
            //System.out.println(board.evaluateState(board, team, distanceMap));
            root.setValue(state.evaluateState(state, state.getTeams().get(agentId), state.getTeams(), distanceMap));
            root.goalScore = state.goalScore;
            root.barricadesOnPathScore = state.barricadesOnPathScore;
            root.figuresNearBarricadeScore = state.figuresNearBarricadeScore;
            root.nearGoalDistanceScore = state.nearGoalDistanceScore;
            root.supportedScore = state.supportedScore;
            root.figuresAtTree = state.figuresAt;
            root.barricadesAtTree = state.barricadesAt;
            root.enemyProximityWeightScore = state.enemyProximityWeightScore;
            return root.getValue();
        }

        if (nodeType == CHANCE) {
            double val = 0.0;
            double maxVal = Double.NEGATIVE_INFINITY;
            for (int i = 1; i <= 6; i++) {
                Board nextState = new Board(state);
                double testVal = 0.0;
                Node child = new Node((Objects.equals(nextState.getTeams().get(agentId), team) ? MAX : MIN), nodeType, nextState,0.0);
                double value = expectiminimax(child, depth - 1, agentId, distanceMap, i);
                root.addChildren(child);
                val += ((1.0 / 6.0) * value);
                testVal = ((1.0 / 6.0) * value);
                maxVal = Math.max(maxVal, testVal);
                if (testVal == maxVal) {
                    root.goalScore = child.goalScore;
                    root.barricadesOnPathScore = child.barricadesOnPathScore;
                    root.figuresNearBarricadeScore = child.figuresNearBarricadeScore;
                    root.nearGoalDistanceScore = child.nearGoalDistanceScore;
                    root.supportedScore = child.supportedScore;
                    root.figuresAtTree = child.figuresAtTree;
                    root.barricadesAtTree = child.barricadesAtTree;
                    root.enemyProximityWeightScore = child.enemyProximityWeightScore;
                }
            }
            root.setValue(val);
            return val;
        }

        if (nodeType == MAX) {
            double minVal = Double.NEGATIVE_INFINITY;

            Map<Figure, List<Integer>> allMoves = state.findPossibleMoves(state, team, rolled);
            for (int i = 0; i < team.size(); i++) {
                Figure figure = team.get(i);
                List<Integer> moves = allMoves.get(figure);
                if (moves == null) continue;

                for (int j = 0; j < moves.size(); j++) {
                    Board nextState = new Board(state);
                    Map<Figure, List<Integer>> nextAllMoves = nextState.findPossibleMoves(state, team, rolled);
                    nextState.moveFigure(state.getTeams().get(agentId).get(i), root.getBoard(), nextAllMoves.get(figure).get(j), distanceMap, agentId, false, false);
                    Node child = new Node(CHANCE, nodeType, nextState, 0.0);
                    double value = expectiminimax(child, depth - 1, agentId, distanceMap, rolled);
                    child.setParts((state.figuresAt.get(figure) + " " + nextAllMoves.get(figure).get(j)).split(" "));
                    root.addChildren(child);
                    minVal = Math.max(value, minVal);
                    if (value == minVal) {
                        root.goalScore = child.goalScore;
                        root.barricadesOnPathScore = child.barricadesOnPathScore;
                        root.figuresNearBarricadeScore = child.figuresNearBarricadeScore;
                        root.nearGoalDistanceScore = child.nearGoalDistanceScore;
                        root.supportedScore = child.supportedScore;
                        root.figuresAtTree = child.figuresAtTree;
                        root.barricadesAtTree = child.barricadesAtTree;
                        root.enemyProximityWeightScore = child.enemyProximityWeightScore;
                    }
                }
            }
            root.setValue(minVal);
            return minVal;
        }

        if (nodeType == MIN) {
            double maxVal = Double.POSITIVE_INFINITY;

            Map<Figure, List<Integer>> allMoves = state.findPossibleMoves(state, team, rolled);
            for (int i = 0; i < team.size(); i++) {
                Figure figure = team.get(i);
                List<Integer> moves = allMoves.get(figure);
                if (moves == null) continue;

                for (int j = 0; j < moves.size(); j++) {
                    Board nextState = new Board(state);
                    Map<Figure, List<Integer>> nextAllMoves = nextState.findPossibleMoves(state, team, rolled);
                    nextState.moveFigure(state.getTeams().get((agentId + 1) % 2).get(i), root.getBoard(), nextAllMoves.get(figure).get(j), distanceMap, agentId, false, false);
                    Node child = new Node(CHANCE, nodeType, nextState, 0.0);
                    double value = expectiminimax(child, depth - 1, agentId, distanceMap, i);
                    child.setParts((state.figuresAt.get(figure) + " " + nextAllMoves.get(figure).get(j)).split(" "));
                    root.addChildren(child);
                    maxVal = Math.min(value, maxVal);
                    if (value == maxVal) {
                        root.goalScore = child.goalScore;
                        root.barricadesOnPathScore = child.barricadesOnPathScore;
                        root.figuresNearBarricadeScore = child.figuresNearBarricadeScore;
                        root.nearGoalDistanceScore = child.nearGoalDistanceScore;
                        root.supportedScore = child.supportedScore;
                        root.figuresAtTree = child.figuresAtTree;
                        root.barricadesAtTree = child.barricadesAtTree;
                        root.enemyProximityWeightScore = child.enemyProximityWeightScore;
                    }
                }
            }
            root.setValue(maxVal);
            return maxVal;
        }
        return 0.0;
    }

    public static double expectiminimaxSimple(Node root, int depth, int agentId, DistanceMap distanceMap, int rolled) {
        Board state = root.getBoard();
        NodeType nodeType = root.getType();

        List<Figure> team;
        if (nodeType == MAX || root.getParentType() == MIN) {
            team = state.getTeams().get(agentId);
        } else if (nodeType == MIN || root.getParentType() == MAX) {
            team = state.getTeams().get((agentId + 1) % 2);
        } else {
            team = null;
        }

        if (depth <= 0 || nodeType == NodeType.TERMINAL) {
            root.setType(NodeType.TERMINAL);
            //System.out.println(board.evaluateStateSimple((agentId + 1) % 2));
            //System.out.println(board.evaluateState(board, team, distanceMap));
            root.setValue(state.evaluateStateSimple(state, state.getTeams().get(agentId), state.getTeams(), distanceMap));
            root.goalScore = state.goalScore;
            root.barricadesOnPathScore = state.barricadesOnPathScore;
            root.figuresNearBarricadeScore = state.figuresNearBarricadeScore;
            root.nearGoalDistanceScore = state.nearGoalDistanceScore;
            root.supportedScore = state.supportedScore;
            root.figuresAtTree = state.figuresAt;
            root.barricadesAtTree = state.barricadesAt;
            root.enemyProximityWeightScore = state.enemyProximityWeightScore;
            return root.getValue();
        }

        if (nodeType == CHANCE) {
            double val = 0.0;
            double maxVal = Double.NEGATIVE_INFINITY;
            for (int i = 1; i <= 6; i++) {
                Board nextState = new Board(state);
                double testVal = 0.0;
                Node child = new Node((Objects.equals(nextState.getTeams().get(agentId), team) ? MAX : MIN), nodeType, nextState,0.0);
                double value = expectiminimax(child, depth - 1, agentId, distanceMap, i);
                root.addChildren(child);
                val += ((1.0 / 6.0) * value);
                testVal = ((1.0 / 6.0) * value);
                maxVal = Math.max(maxVal, testVal);
                if (testVal == maxVal) {
                    root.goalScore = child.goalScore;
                    root.barricadesOnPathScore = child.barricadesOnPathScore;
                    root.figuresNearBarricadeScore = child.figuresNearBarricadeScore;
                    root.nearGoalDistanceScore = child.nearGoalDistanceScore;
                    root.supportedScore = child.supportedScore;
                    root.figuresAtTree = child.figuresAtTree;
                    root.barricadesAtTree = child.barricadesAtTree;
                    root.enemyProximityWeightScore = child.enemyProximityWeightScore;
                }
            }
            root.setValue(val);
            return val;
        }

        if (nodeType == MAX) {
            double minVal = Double.NEGATIVE_INFINITY;

            Map<Figure, List<Integer>> allMoves = state.findPossibleMoves(state, team, rolled);
            for (int i = 0; i < team.size(); i++) {
                Figure figure = team.get(i);
                List<Integer> moves = allMoves.get(figure);
                if (moves == null) continue;

                for (int j = 0; j < moves.size(); j++) {
                    Board nextState = new Board(state);
                    Map<Figure, List<Integer>> nextAllMoves = nextState.findPossibleMoves(state, team, rolled);
                    nextState.moveFigure(state.getTeams().get(agentId).get(i), root.getBoard(), nextAllMoves.get(figure).get(j), distanceMap, agentId, false, false);
                    Node child = new Node(CHANCE, nodeType, nextState, 0.0);
                    double value = expectiminimax(child, depth - 1, agentId, distanceMap, rolled);
                    child.setParts((state.figuresAt.get(figure) + " " + nextAllMoves.get(figure).get(j)).split(" "));
                    root.addChildren(child);
                    minVal = Math.max(value, minVal);
                    if (value == minVal) {
                        root.goalScore = child.goalScore;
                        root.barricadesOnPathScore = child.barricadesOnPathScore;
                        root.figuresNearBarricadeScore = child.figuresNearBarricadeScore;
                        root.nearGoalDistanceScore = child.nearGoalDistanceScore;
                        root.supportedScore = child.supportedScore;
                        root.figuresAtTree = child.figuresAtTree;
                        root.barricadesAtTree = child.barricadesAtTree;
                        root.enemyProximityWeightScore = child.enemyProximityWeightScore;
                    }
                }
            }
            root.setValue(minVal);
            return minVal;
        }

        if (nodeType == MIN) {
            double maxVal = Double.POSITIVE_INFINITY;

            Map<Figure, List<Integer>> allMoves = state.findPossibleMoves(state, team, rolled);
            for (int i = 0; i < team.size(); i++) {
                Figure figure = team.get(i);
                List<Integer> moves = allMoves.get(figure);
                if (moves == null) continue;

                for (int j = 0; j < moves.size(); j++) {
                    Board nextState = new Board(state);
                    Map<Figure, List<Integer>> nextAllMoves = nextState.findPossibleMoves(state, team, rolled);
                    nextState.moveFigure(state.getTeams().get((agentId + 1) % 2).get(i), root.getBoard(), nextAllMoves.get(figure).get(j), distanceMap, agentId, false, false);
                    Node child = new Node(CHANCE, nodeType, nextState, 0.0);
                    double value = expectiminimax(child, depth - 1, agentId, distanceMap, i);
                    child.setParts((state.figuresAt.get(figure) + " " + nextAllMoves.get(figure).get(j)).split(" "));
                    root.addChildren(child);
                    maxVal = Math.min(value, maxVal);
                    if (value == maxVal) {
                        root.goalScore = child.goalScore;
                        root.barricadesOnPathScore = child.barricadesOnPathScore;
                        root.figuresNearBarricadeScore = child.figuresNearBarricadeScore;
                        root.nearGoalDistanceScore = child.nearGoalDistanceScore;
                        root.supportedScore = child.supportedScore;
                        root.figuresAtTree = child.figuresAtTree;
                        root.barricadesAtTree = child.barricadesAtTree;
                        root.enemyProximityWeightScore = child.enemyProximityWeightScore;
                    }
                }
            }
            root.setValue(maxVal);
            return maxVal;
        }
        return 0.0;
    }
}
