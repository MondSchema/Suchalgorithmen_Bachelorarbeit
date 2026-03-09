package malefiz;

import expectiminimax.Expectiminimax;
import expectiminimax.NodeType;

import java.util.*;
import java.util.stream.Collectors;

public class Main {
    public static boolean debug = false;

    public static int conNodes = 0;

    public static List<Double> times = new ArrayList<Double>();

    public static String[] findMoves(expectiminimax.Node root, double val) {
        String[] move = "0 0".split(" ");
        for (expectiminimax.Node node : root.getChildren()) {
            if (Objects.equals(node.getParts()[1], String.valueOf(121))) {
                move = node.getParts();
                break;
            }
            if (node.getValue() == val) {
                move = node.getParts();
            }
        }
        return move;
    }

    public static String[] agentMove(Board board, int rolled, int currentTeamIndex, int treeDepth, DistanceMap distanceMap) {
        String[] parts = "0 0".split(" ");

        long startTime = System.nanoTime();
        expectiminimax.Node root = new expectiminimax.Node(NodeType.MAX, null, board, 0.0);
        double val = Expectiminimax.expectiminimax(root, treeDepth + 1, currentTeamIndex, distanceMap, rolled);
        //double val = Expectiminimax.starMinimax(root, treeDepth + 1, currentTeamIndex, distanceMap, rolled, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY);

        if (debug) {
            System.out.println();
            System.out.println("goalScore: " + root.goalScore);
            System.out.println("enemyProximityWeightScore : " + root.enemyProximityWeightScore);
            System.out.println("barricadesOnPathScore : " + root.barricadesOnPathScore);
            System.out.println("figuresNearBarricadeScore : " + root.figuresNearBarricadeScore);
            System.out.println("nearGoalDistanceScore : " + root.nearGoalDistanceScore);
            System.out.println("supportedScore : " + root.supportedScore);
            if(!root.figuresAtTree.isEmpty()) {
                List<Map.Entry<Figure, Integer>> sortedEntries = root.figuresAtTree.entrySet().stream()
                        .sorted(Comparator
                                .comparing((Map.Entry<Figure, Integer> e) -> e.getKey().getTeamId())
                                .thenComparing(e -> e.getKey().getId()))
                        .collect(Collectors.toList());
                System.out.println("figuresAt : " + sortedEntries);
            }
            if(!root.barricadesAtTree.isEmpty()) {
                System.out.println("barricadesAt : " + root.barricadesAtTree);
            }
            System.out.println("score : " + root.getValue());
            System.out.println();
        }

        long endTime = System.nanoTime();
        times.add(((endTime - startTime) / 1_000_000_000.0));

        if (debug) {
            //System.out.println("Ergebnis: " + val);
            System.out.println("Laufzeit: " + ((endTime - startTime) / 1_000_000_000.0) + " s");
            //System.out.println(board.getTeams());
        }

        parts = findMoves(root, val);
        //parts = findMovesSoftMax(root, val);
        return parts;
    }

    public static String[] simpleAgentMove(Board board, int rolled, int currentTeamIndex, int treeDepth, DistanceMap distanceMap) {
        String[] parts = "0 0".split(" ");

        long startTime = System.nanoTime();
        expectiminimax.Node root = new expectiminimax.Node(NodeType.MAX, null, board, 0.0);
        double val = Expectiminimax.expectiminimaxSimple(root, treeDepth + 1, currentTeamIndex, distanceMap, rolled);

        long endTime = System.nanoTime();

        if (debug) {
            //System.out.println("Ergebnis: " + val);
            System.out.println("Laufzeit: " + ((endTime - startTime) / 1_000_000_000.0) + " s");
            System.out.println(board.getTeams());
        }

        parts = findMoves(root, val);
        return parts;
    }

    public static String[] playerMove(Board board, int rolled, List<Figure> currentTeam, Scanner scanner) {
        if (debug) {
            Map<Figure, List<Integer>> possibleMoves = board.findPossibleMoves(board, currentTeam, rolled);
            System.out.println(possibleMoves);
        }
        System.out.print("Welche Figur wohin?: ");
        String move = scanner.nextLine();
        return move.trim().split(" ");
    }

    public static void main(String[] args) {
        String nodeInfo = null;
        String nodeConnections = null;
        if (args.length >= 2) {
            nodeInfo = args[0];
            nodeConnections = args[1];
        }
        if (args.length >= 3) {
            if (Objects.equals(args[2], "debugMode")) {
                debug = true;
            }
        }

        List<String> wins = new ArrayList<>();
        List<List<Integer>> l_con_nodes = new ArrayList<>();

        for (int i = 0; i < 1; i++) {
            List<Integer> s_l_con_nodes = new ArrayList<>();
            Scanner scanner = new Scanner(System.in);
            int agentIndex = 0;
            int currentTeamIndex = 0;
            int turn = 1;

            int treeDepth = 4;
            boolean turnRetry = false;

            int goalFieldId = 121;
            int rolled = 0;

            boolean playersMove = false;

            Board board = new Board(nodeInfo, nodeConnections);
            DistanceMap distanceMap = new DistanceMap(board);

            while (true) {
                List<Figure> currentTeam = board.getTeams().get(currentTeamIndex);

                if (!turnRetry) {
                    //rolled = 5;
                    rolled = board.rollDice();
                } else {
                    turnRetry = false;
                }

                //Map<Figure, List<Node>> possibleMoves = board.findPossibleMoves(currentTeam, rolled);
                Map<Figure, List<Integer>> possibleMoves = board.findPossibleMoves(board, currentTeam, rolled);
                if (possibleMoves.values().stream().flatMap(List::stream).collect(Collectors.toList()).isEmpty()) {
                    System.out.println("Es wurden keine legalen Züge gefunden.");
                    System.out.println("Zug wird übersprungen!");
                    currentTeamIndex = (currentTeamIndex + 1) % board.getTeams().size();
                    turn++;
                    continue;
                }
                String[] parts = "0 0".split(" ");

                System.out.println("\n--- Team " + (currentTeamIndex + 1) + " ist am Zug | Zug: " + turn + " ---");
                System.out.println(rolled);
                if (debug) {
                    System.out.println(board.barricadesAt);
                    //System.out.println(board.getBarricades());
                }

                if (currentTeamIndex == agentIndex) {
                    conNodes = 0;
                    playersMove = false;
                    parts = agentMove(board, rolled, currentTeamIndex, treeDepth, distanceMap);
                    s_l_con_nodes.add(conNodes);
                    if (debug) {
                        System.out.println("Anzahl an Konstruierten Knoten: " + conNodes);
                    }
                    //System.out.println(Arrays.toString(parts));
                    //System.out.println(possibleMoves);
                } else if (currentTeamIndex == 2) {
                    playersMove = false;
                    //parts = agentMove(board, state, rolled, currentTeamIndex, 2, distanceMap);
                    parts = simpleAgentMove(board, rolled, currentTeamIndex, treeDepth, distanceMap);
                    //System.out.println(Arrays.toString(parts));
                    //System.out.println(possibleMoves);
                } else if (currentTeamIndex == 1) {
                    playersMove = true;
                    parts = playerMove(board, rolled, currentTeam, scanner);
                    //System.out.println(board.findPossibleMoves(currentTeam, rolled));
                }

                try {
                    String[] finalParts = parts;
                    Figure f = board.figuresAt.entrySet()
                            .stream()
                            .filter(entry -> Objects.equals(entry.getValue(), Integer.parseInt(finalParts[0])))
                            .map(Map.Entry::getKey)
                            .toList().get(0);

                    if (possibleMoves.get(currentTeam.get(f.getId())).contains(Integer.parseInt(parts[1]))) {
                        //System.out.println(state.bestNode);
                        //System.out.println(board.getNode(Integer.parseInt(parts[1])).getFigure());
                        if (currentTeamIndex == agentIndex) {
                            System.out.println("Dein gegner bewegt eine Figur:");
                            System.out.println(String.format("Von: %s Nach: %s", parts[0], parts[1]));
                        } else if (currentTeamIndex == (agentIndex + 1) % 2) {
                            System.out.println("Du bewegst eine Figur:");
                            System.out.println(String.format("Von: %s Nach: %s", parts[0], parts[1]));
                        }
                        board.moveFigure(currentTeam.get(f.getId()), board, Integer.parseInt(parts[1]), distanceMap, currentTeamIndex, playersMove, true);
                        if (board.figuresAt.get(f) == goalFieldId) {
                            System.out.println("Team " + (currentTeamIndex + 1) + " hat gewonnen!!!");
                            wins.add(currentTeamIndex + 1 + ":" + turn);
                            System.out.println(wins);
                            System.out.println(wins.size());
                            l_con_nodes.add(s_l_con_nodes);
                            if (debug) {
                                System.out.println(times);
                                System.out.println(l_con_nodes);
                            }
                            break;
                        }
                        currentTeamIndex = (currentTeamIndex + 1) % board.getTeams().size();
                        turn++;
                    } else {
                        List<Map.Entry<Figure, Integer>> sortedEntries = board.figuresAt.entrySet().stream()
                                .sorted(Comparator
                                        .comparing((Map.Entry<Figure, Integer> e) -> e.getKey().getTeamId())
                                        .thenComparing(e -> e.getKey().getId()))
                                .collect(Collectors.toList());
                        System.out.println(sortedEntries);
                        System.out.println(board.barricadesAt);
                        System.out.println("Ungültiger Zug! Bitte erneut eingeben.");
                        turnRetry = true;
                    }
                } catch (Exception e) {
                    List<Map.Entry<Figure, Integer>> sortedEntries = board.figuresAt.entrySet().stream()
                            .sorted(Comparator
                                    .comparing((Map.Entry<Figure, Integer> k) -> k.getKey().getTeamId())
                                    .thenComparing(k -> k.getKey().getId()))
                            .collect(Collectors.toList());
                    System.out.println(sortedEntries);
                    System.out.println(board.barricadesAt);
                    System.out.println("Ungültiger Zug! Bitte erneut eingeben.");
                    turnRetry = true;
                }
            }
        }
        System.out.println(wins);
    }
}