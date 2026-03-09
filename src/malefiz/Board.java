package malefiz;

import java.util.List;
import java.util.Map;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;
import java.util.Random;
import java.util.stream.Collectors;

public class Board {
    protected Map<Integer, Node> nodes;
    private final Random random = new Random();
    private static List<Integer> barricades;
    private List<List<Figure>> teams;
    public Map<Figure, Integer> figuresAt;
    public List<Integer> barricadesAt;
    private List<Integer> allNodeIds;
    int bestNode;

    public List<Double> goalScore = new ArrayList<>();
    public List<Double> barricadesOnPathScore = new ArrayList<>();
    public List<Double> figuresNearBarricadeScore = new ArrayList<>();
    public List<Double> nearGoalDistanceScore = new ArrayList<>();
    public List<Double> supportedScore = new ArrayList<>();
    public List<Double> enemyProximityWeightScore = new ArrayList<>();

    public Board(Board board) {
        this.figuresAt = new HashMap<>();
        for (Figure figure : board.figuresAt.keySet()) {
            this.figuresAt.put(figure, board.figuresAt.get(figure));
        }
        this.allNodeIds = board.getAllNodeIds();
        this.barricadesAt = new ArrayList<>();
        for (int barricade : board.barricadesAt) {
            this.barricadesAt.add(barricade);
        }
        this.teams = board.teams;
        this.nodes = board.nodes;
    }

    public Board(String nodeInfo, String nodeConnection) {
        this.nodes = new HashMap<>();
        this.teams = createTeams();
        barricades = new ArrayList<>();
        buildGraph(nodeInfo, nodeConnection);
        this.figuresAt = new HashMap<>();
        for (List<Figure> team : this.getTeams()) {
            for (Figure figure : team) {
                this.figuresAt.put(figure, figure.getField());
            }
        }
        this.allNodeIds = new ArrayList<>();
        for (Node node : this.getAllNodes()) {
            this.allNodeIds.add(node.getId());
        }
        this.barricadesAt = this.getBarricades();
        this.teams = this.getTeams();
        for (List<Figure> team : this.getTeams()) {
            for (Figure figure : team) {
                this.figuresAt.put(figure, figure.getField());
            }
        }
    }

    public List<List<Figure>> createTeams() {
        List<Figure> team1 = new ArrayList<>();
        List<Figure> team2 = new ArrayList<>();

        for (int i = 0; i < 5; i++) {
            team1.add(new Figure(i, 1, 1));
        }


        for (int i = 0; i < 5; i++) {
            team2.add(new Figure(i, 2, 2));
        }

        List<List<Figure>> teams = Arrays.asList(team1, team2);
        return teams;
    }

    public void buildGraph(String nodeInfo, String nodeConnections) {
        List<Tuple<Integer, Integer>> connections = readNodeConnection(nodeConnections);
        this.nodes = readNodes(nodeInfo, connections);

        for (Tuple<Integer, Integer> connection : connections) {
            nodes.get(connection.first).addNeighbor(nodes.get(connection.second));
        }
    }

    private static List<Tuple<Integer, Integer>> readNodeConnection(String filename) {
        List<Tuple<Integer, Integer>> connections = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length == 2) {
                    int node1 = Integer.parseInt(parts[0].trim());
                    int node2 = Integer.parseInt(parts[1].trim());

                    connections.add(new Tuple<>(node1, node2));
                    connections.add(new Tuple<>(node2, node1));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return connections;
    }

    private static Map<Integer, Node> readNodes(String filename,
                                                List<Tuple<Integer, Integer>> connections) {
        Map<Integer, Node> nodes = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line = br.readLine();
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(";");
                if (parts.length >= 2) {
                    int id = Integer.parseInt(parts[0].trim());
                    boolean isBlocked;

                    Node node = new Node(id);


                    isBlocked = Boolean.parseBoolean(parts[1].trim());
                    node.setIsBlocked(isBlocked);

                    if (isBlocked) {
                        barricades.add(node.getId());
                    }

                    node.assignDistance(Integer.parseInt(parts[4]));
                    //node.manhattanDistance(Integer.parseInt(parts[2]), Integer.parseInt(parts[3]), 9, 12);

                    nodes.put(id, node);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return nodes;
    }

    public Map<Figure, List<Integer>> findPossibleMoves(Board board, List<Figure> figures, int steps) {
        Map<Figure, List<Integer>> possibleMoves = new LinkedHashMap<>();
        figures.sort(Comparator.comparing(Figure::getId));


        for (Figure figure : figures) {
            Integer start = board.figuresAt.get(figure);
            Set<Integer> reachable = new HashSet<>();
            Set<Integer> visited = new HashSet<>();
            visited.add(start);

            searchReach(board, start, steps, visited, reachable, figure);

            reachable.remove(start);

            List<Integer> sortedReachable = new ArrayList<>(reachable);
            sortedReachable.sort(Comparator.naturalOrder());
            possibleMoves.put(figure, sortedReachable);
        }
        return possibleMoves;
    }

    public void searchReach(Board board, Integer current, int stepsLeft, Set<Integer> visited, Set<Integer> reachable, Figure figure) {
        if (stepsLeft == 0) {
            reachable.add(current);
            return;
        }

        for (Node next : board.getNode(current).getNeighbors()) {
            int nextId = next.getId();
            Figure other = board.getFigureAt(nextId);

            if (visited.contains(nextId) || nextId == 1 || nextId == 2 || (barricadesAt.contains(nextId) && stepsLeft > 1)) {
                continue;
            }

            if (other != null && other.getTeamId() == figure.getTeamId() && stepsLeft <= 1) {
                continue;
            }

            visited.add(nextId);
            searchReach(board, nextId, stepsLeft - 1, visited, reachable, figure);
            visited.remove(nextId);
        }
    }

    public Integer getBarricadePlacement(int currentTeamIndex, DistanceMap distanceMap, Board board, boolean realMove) {
        Set<Integer> excludedIds = Set.of(1, 2, 11, 12, 13, 14, 15, 16, 17, 18, 19, 121);
        List<Integer> candidates = new ArrayList<>();

        for (Integer node : allNodeIds) {
            if (excludedIds.contains(node)) continue;
            if (barricadesAt.contains(node)) continue;
            if (figuresAt.containsValue(node)) continue;

            candidates.add(node);
        }

        double bestScore = Double.NEGATIVE_INFINITY;
        Integer bestNode = null;

        double bestSafeWeight = 0;
        double bestBlockFurthestEnemy = 0;
        double bestBlockPathOfEnemy = 0;
        double bestBlockNearEnemy = 0;

        Map<Figure, List<Integer>> enemysShortestPaths = new HashMap<>();
        for (Figure enemy : this.teams.get((currentTeamIndex + 1) % 2)) {
            enemysShortestPaths.put(enemy, PathFinder.findPath(board, figuresAt.get(enemy), 121, barricadesAt));
        }

        double safeWeight = 1.0;
        double blockFurthestEnemy = 2.5;
        double blockNearEnemy = 0.8;
        for (Integer node : candidates) {
            double score = 0.0;

            double currentSafeWeight = 0;
            double currentBlockFurthestEnemy = 0;
            double currentBlockPathOfEnemy = 0;
            double currentBlockNearEnemy = 0;

            for (Figure figure : this.teams.get(currentTeamIndex)) {
                for (Figure enemy : this.teams.get((currentTeamIndex + 1) % 2)) {
                    if (distanceMap.getDistance(figuresAt.get(figure), node) + distanceMap.getDistance(figuresAt.get(enemy), node) <= 6
                            && board.getNode(figuresAt.get(enemy)).getHeuristicDistance() < board.getNode(node).getHeuristicDistance()
                            && board.getNode(node).getHeuristicDistance() < board.getNode(figuresAt.get(figure)).getHeuristicDistance()
                            && enemysShortestPaths.get(enemy).contains(node)
                    ) {
                        currentSafeWeight += safeWeight * (1.0 / (1 + (38 - board.getNode(figuresAt.get(figure)).getHeuristicDistance())));
                        score += safeWeight * (1.0 / (1 + (38 - board.getNode(figuresAt.get(figure)).getHeuristicDistance())));
                    }
                }
            }

            Figure leadingEnemy = Collections.max(this.teams.get((currentTeamIndex + 1) % 2),
                    Comparator.comparingDouble(f -> board.getNode(figuresAt.get(f)).getHeuristicDistance()));

            if (enemysShortestPaths.get(leadingEnemy).contains(node) && distanceMap.getDistance(figuresAt.get(leadingEnemy), node) <= 6) {
                currentBlockFurthestEnemy += blockFurthestEnemy * (1.0 / (1 + (38 - board.getNode(node).getHeuristicDistance())));
                score += blockFurthestEnemy * (1.0 / (1 + (38 - board.getNode(node).getHeuristicDistance())));
            }


            for (Figure enemy : this.teams.get((currentTeamIndex + 1) % 2)) {
                if (enemysShortestPaths.get(enemy).contains(node) && distanceMap.getDistance(figuresAt.get(enemy), node)
                        <= 6 && board.getNode(node).getHeuristicDistance() > board.getNode(figuresAt.get(enemy)).getHeuristicDistance()) {
                    currentBlockNearEnemy += blockNearEnemy * (1.0 / (1 + (38 - board.getNode(node).getHeuristicDistance()) + distanceMap.getDistance(node, figuresAt.get(enemy))));
                    score += blockNearEnemy * (1.0 / (1 + (38 - board.getNode(node).getHeuristicDistance()) + distanceMap.getDistance(node, figuresAt.get(enemy))));
                }
            }

            if (board.getNode(node).getNeighbors().size() >= 3 && !board.getNode(node).getNeighbors().contains(board.getNode(121))) {
                score += 0.07;
            }

            if (score > bestScore) {
                bestSafeWeight = currentSafeWeight;
                bestBlockFurthestEnemy = currentBlockFurthestEnemy;
                bestBlockPathOfEnemy = currentBlockPathOfEnemy;
                bestBlockNearEnemy = currentBlockNearEnemy;
                bestScore = score;
                bestNode = node;
            }
        }
        if (realMove && Main.debug) {
            System.out.println("safeWeight: " + bestSafeWeight);
            System.out.println("blockFurthestEnemy: " + bestBlockFurthestEnemy);
            System.out.println("blockPathOfEnemy: " + bestBlockPathOfEnemy);
            System.out.println("blockNearEnemy: " + bestBlockNearEnemy);
            System.out.println(bestNode);
        }
        return bestNode;
    }

    public void moveFigure(Figure figure, Board board, int dest, DistanceMap distanceMap, Integer agentId, boolean playersMove, boolean realMove) {
        Figure other = null;
        if (figuresAt.containsValue(dest)) {
            other = figuresAt.entrySet().stream()
                    .filter(e -> e.getValue().equals(dest))
                    .map(Map.Entry::getKey)
                    .findFirst()
                    .orElse(null);
        }
        if (other == null || figuresAt.get(figure) == dest) {
            figuresAt.replace(figure, dest);
            if (barricadesAt.contains(dest)) {
                if (playersMove) {
                    Scanner scanner = new Scanner(System.in);
                    System.out.print("Auf welches Feld soll die Barriere?: ");
                    String barricade = scanner.nextLine();
                    try {
                        this.bestNode = Integer.parseInt(barricade.trim());
                    } catch (Exception e) {
                        List<Map.Entry<Figure, Integer>> sortedEntries = figuresAt.entrySet().stream()
                                .sorted(Comparator
                                        .comparing((Map.Entry<Figure, Integer> k) -> k.getKey().getTeamId())
                                        .thenComparing(k -> k.getKey().getId()))
                                .collect(Collectors.toList());
                        System.out.println("Die Figuren befinden sich auf den Feldern: " + sortedEntries);
                        System.out.println("Die Barrikaden befinden sich auf den Feldern: " + barricadesAt);
                        System.out.println("Die Barrikade kann nicht dort Platziert werden!!!");
                        System.out.println("Bitte wähle ein anderes Feld!");
                        moveFigure(figure, board, dest, distanceMap, agentId, playersMove, realMove);
                        return;
                    }
                } else {
                    this.bestNode = getBarricadePlacement(agentId, distanceMap, board, realMove);
                }
                Set<Integer> excludedIds = Set.of(1, 2, 11, 12, 13, 14, 15, 16, 17, 18, 19, 121);
                if (!barricadesAt.contains(this.bestNode) && !figuresAt.containsValue(this.bestNode) && allNodeIds.contains(this.bestNode) && !excludedIds.contains(this.bestNode)) {
                    if (realMove && !playersMove) {
                        System.out.println("Dein gegner versetzt eine Barrikade:");
                        System.out.println(String.format("Von: %s Nach: %s", dest, bestNode));
                    }
                    barricadesAt.remove(barricadesAt.indexOf(dest));
                    barricadesAt.add(bestNode);
                } else {
                    List<Map.Entry<Figure, Integer>> sortedEntries = figuresAt.entrySet().stream()
                            .sorted(Comparator
                                    .comparing((Map.Entry<Figure, Integer> k) -> k.getKey().getTeamId())
                                    .thenComparing(k -> k.getKey().getId()))
                            .collect(Collectors.toList());
                    System.out.println("Die Figuren befinden sich auf den Feldern: " + sortedEntries);
                    System.out.println("Die Barrikaden befinden sich auf den Feldern: " + barricadesAt);
                    System.out.println("Die Barrikade kann nicht dort Platziert werden!!!");
                    System.out.println("Bitte wähle ein anderes Feld!");
                    moveFigure(figure, board, dest, distanceMap, agentId, playersMove, realMove);
                    return;
                }
            }
        } else {
            int teamId = other.getTeamId();
            if (teamId == 1) {
                moveFigure(other, board, 1, distanceMap, agentId, false, realMove);
            } else if (teamId == 2) {
                moveFigure(other, board, 2, distanceMap, agentId, false, realMove);
            }
            figuresAt.replace(figure, dest);
        }
    }
    public int rollDice() {
        return random.nextInt(6) + 1;
    }

    private double evaluate(double distToGoal, List<Integer> barricadesOnPath, int supported, int nearGoalDistance) {
        double goalWeight = 1.75;
        double barricadesOnPathWeight = -1.25;
        double supportedWeight = 0.1;
        double nearGoalDistanceWeight = 0.5;


        double score = 0.0;

        double rawScore = 38 - distToGoal;
        double normalized = 0.1 + 0.9 * (rawScore / 38.0);
        score += goalWeight * normalized;
        goalScore.add(goalWeight * normalized);

        score += barricadesOnPathWeight * (1.0 / (1 + (6 - barricadesOnPath.size())));
        barricadesOnPathScore.add(barricadesOnPathWeight * (1.0 / (1 + (6 - barricadesOnPath.size()))));

        /*if (supported > 0) {
            score += supportedWeight * (1.0 / (1 + (5 - supported)));
            supportedScore.add(supportedWeight * (1.0 / (1 + (5 - supported))));
        }*/

        if (nearGoalDistance > 0) {
            score += nearGoalDistanceWeight * (1.0 / (1 + nearGoalDistance));
            nearGoalDistanceScore.add(nearGoalDistanceWeight * (1.0 / (1 + nearGoalDistance)));
        }

        return score;
    }

    public double evaluateState(Board board, List<Figure> figures, List<List<Figure>> teams, DistanceMap distanceMap) {
        double totalScore = 0;
        Map<Figure, Double> figureValues = new HashMap<>();
        for (Figure f : figures) {
            int distToGoal = distanceMap.getDistance(board.figuresAt.get(f), 121);

            List<Integer> barricadesOnPath = PathFinder.findBarricadesOnPath(board, figuresAt.get(f),121, barricadesAt);
            //List<Integer> barricadesOnPath = PathFinder.findBarricadesOnPathStraight(board, figuresAt.get(f),121, barricadesAt);

            // Agent 3
            int supported = 0;
            for (Figure fig : figures) {
                if (fig.getId() == f.getId()) continue;
                if (distanceMap.getDistance(figuresAt.get(fig), figuresAt.get(f)) <= 6) supported++;
            }

            // Agent 4
            int nearGoalDistance = 0;
            if (distanceMap.getDistance(figuresAt.get(f), 121) <= 18) {
                nearGoalDistance = distanceMap.getDistance(figuresAt.get(f), 121);
            }


            totalScore += evaluate(distToGoal,barricadesOnPath, supported, nearGoalDistance);
        }

        return totalScore;
    }

    private double evaluateSimple(double distToGoal, List<Integer> barricadesOnPath, int supported, int nearGoalDistance) {
        double goalWeight = 1.5;
        double barricadesOnPathWeight = -1.25;
        double supportedWeight = 0.1;
        double nearGoalDistanceWeight = 0.5; // vorher 0,75


        double score = 0.0;

        double rawScore = 38 - distToGoal;
        double normalized = 0.1 + 0.9 * (rawScore / 38.0);
        score += goalWeight * normalized;
        goalScore.add(goalWeight * normalized);

        score += barricadesOnPathWeight * (1.0 / (1 + (6 - barricadesOnPath.size())));
        barricadesOnPathScore.add(barricadesOnPathWeight * (1.0 / (1 + (6 - barricadesOnPath.size()))));

        /*if (supported > 0) {
            score += supportedWeight * (1.0 / (1 + (5 - supported)));
            supportedScore.add(supportedWeight * (1.0 / (1 + (5 - supported))));
        }*/

        if (nearGoalDistance > 0) {
            score += nearGoalDistanceWeight * (1.0 / (1 + nearGoalDistance));
            nearGoalDistanceScore.add(nearGoalDistanceWeight * (1.0 / (1 + nearGoalDistance)));
        }

        return score;
    }

    public double evaluateStateSimple(Board board, List<Figure> figures, List<List<Figure>> teams, DistanceMap distanceMap) {
        double totalScore = 0;
        Map<Figure, Double> figureValues = new HashMap<>();
        for (Figure f : figures) {
            int distToGoal = distanceMap.getDistance(board.figuresAt.get(f), 121);

            List<Integer> barricadesOnPath = PathFinder.findBarricadesOnPath(board, figuresAt.get(f),121, barricadesAt);
            //List<Integer> barricadesOnPath = PathFinder.findBarricadesOnPathStraight(board, figuresAt.get(f),121, barricadesAt);

            // Agent 3
            int supported = 0;
            for (Figure fig : figures) {
                if (fig.getId() == f.getId()) continue;
                if (distanceMap.getDistance(figuresAt.get(fig), figuresAt.get(f)) <= 6) supported++;
            }

            // Agent 4
            int nearGoalDistance = 0;
            if (distanceMap.getDistance(figuresAt.get(f), 121) <= 18) {
                nearGoalDistance = distanceMap.getDistance(figuresAt.get(f), 121);
            }


            totalScore += evaluateSimple(distToGoal,barricadesOnPath, supported, nearGoalDistance);
        }

        return totalScore;
    }


    public  Node getNode(int id) {
        return nodes.get(id);
    }

    public Collection<Node> getAllNodes() {
        return nodes.values();
    }

    public List<List<Figure>> getTeams() {
        return teams;
    }

    public List<Integer> getBarricades() {
        return barricades;
    }

    public List<Integer> getAllNodeIds() {
        return allNodeIds;
    }

    private Figure getFigureAt(int nodeId) {
        return figuresAt.entrySet().stream()
                .filter(e -> e.getValue().equals(nodeId))
                .map(Map.Entry::getKey)
                .findFirst()
                .orElse(null);
    }
}
