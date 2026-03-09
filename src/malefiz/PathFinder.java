package malefiz;

import java.util.*;

public class PathFinder {
    public static List<Integer> findBarricadesOnPath(Board board, int startId, int goalId, List<Integer> barricadeIds) {
        String pathString = "";
        List<Integer> pathBarricades = new ArrayList<>();

        Map<Integer, Integer> cameFrom = new HashMap<>();
        Map<Integer, Integer> costSoFar = new HashMap<>();

        Comparator<Node> comparator = Comparator.comparingInt(n -> costSoFar.getOrDefault(n.getId(), Integer.MAX_VALUE));
        PriorityQueue<Node> frontier = new PriorityQueue<>(comparator);

        Node startNode = board.getNode(startId);
        costSoFar.put(startId, 0);
        frontier.add(startNode);

        while (!frontier.isEmpty()) {
            Node current = frontier.poll();

            if (current.getId() == goalId) break;

            for (Node neighbor : current.getNeighbors()) {
                int neighborId = neighbor.getId();
                int newCost = costSoFar.get(current.getId()) + 1;
                if (board.getNode(current.getId()).getIsBlocked()) {
                    newCost += 4;
                }

                if (!costSoFar.containsKey(neighborId) || newCost < costSoFar.get(neighborId)) {
                    costSoFar.put(neighborId, newCost);
                    cameFrom.put(neighborId, current.getId());
                    frontier.add(neighbor);
                }
            }
        }

        // Rückverfolgung
        List<Integer> path = new ArrayList<>();
        Integer currentId = goalId;
        if (!cameFrom.containsKey(goalId)) return path;

        while (!currentId.equals(startId)) {
            path.add(currentId);
            if (barricadeIds.contains(currentId)) {
                pathBarricades.add(currentId);
            }
            currentId = cameFrom.get(currentId);
        }
        path.add(startId);
        Collections.reverse(path);

        pathString = String.join(" -> ",
                path.stream().map(String::valueOf).toList());

        Collections.reverse(pathBarricades);
        return pathBarricades;
    }

    public static List<Integer> findBarricadesOnPathStraight(Board board, int startId, int goalId, List<Integer> barricadeIds) {
        String pathString = "";
        List<Integer> pathBarricades = new ArrayList<>();

        Map<Integer, Integer> cameFrom = new HashMap<>();
        Map<Integer, Integer> costSoFar = new HashMap<>();

        Comparator<Node> comparator = Comparator.comparingInt(n -> costSoFar.getOrDefault(n.getId(), Integer.MAX_VALUE));
        PriorityQueue<Node> frontier = new PriorityQueue<>(comparator);

        Node startNode = board.getNode(startId);
        costSoFar.put(startId, 0);
        frontier.add(startNode);

        while (!frontier.isEmpty()) {
            Node current = frontier.poll();

            if (current.getId() == goalId) break;

            for (Node neighbor : current.getNeighbors()) {
                int neighborId = neighbor.getId();
                int newCost = costSoFar.get(current.getId()) + 1;
                if (board.getNode(current.getId()).getIsBlocked()) {
                    newCost += 0;
                }

                if (!costSoFar.containsKey(neighborId) || newCost < costSoFar.get(neighborId)) {
                    costSoFar.put(neighborId, newCost);
                    cameFrom.put(neighborId, current.getId());
                    frontier.add(neighbor);
                }
            }
        }

        // Rückverfolgung
        List<Integer> path = new ArrayList<>();
        Integer currentId = goalId;
        if (!cameFrom.containsKey(goalId)) return path;

        while (!currentId.equals(startId)) {
            path.add(currentId);
            if (barricadeIds.contains(currentId)) {
                pathBarricades.add(currentId);
            }
            currentId = cameFrom.get(currentId);
        }
        path.add(startId);
        Collections.reverse(path);

        pathString = String.join(" -> ",
                path.stream().map(String::valueOf).toList());

        Collections.reverse(pathBarricades);
        return pathBarricades;
    }

    public static List<Integer> findPath(Board board, int startId, int goalId, List<Integer> barricadeIds) {
        String pathString = "";
        Map<Integer, Integer> cameFrom = new HashMap<>();
        Map<Integer, Integer> costSoFar = new HashMap<>();

        Comparator<Node> comparator = Comparator.comparingInt(n -> costSoFar.getOrDefault(n.getId(), Integer.MAX_VALUE));
        PriorityQueue<Node> frontier = new PriorityQueue<>(comparator);

        Node startNode = board.getNode(startId);
        costSoFar.put(startId, 0);
        frontier.add(startNode);

        while (!frontier.isEmpty()) {
            Node current = frontier.poll();

            if (current.getId() == goalId) break;

            for (Node neighbor : current.getNeighbors()) {
                int neighborId = neighbor.getId();
                int newCost = costSoFar.get(current.getId()) + 1;
                if (barricadeIds.contains(current.getId())) {
                    newCost += 4;
                }

                if (!costSoFar.containsKey(neighborId) || newCost < costSoFar.get(neighborId)) {
                    costSoFar.put(neighborId, newCost);
                    cameFrom.put(neighborId, current.getId());
                    frontier.add(neighbor);
                }
            }
        }

        // Rückverfolgung
        List<Integer> path = new ArrayList<>();
        Integer currentId = goalId;
        if (!cameFrom.containsKey(goalId)) return path;

        while (!currentId.equals(startId)) {
            path.add(currentId);
            currentId = cameFrom.get(currentId);
        }
        path.add(startId);
        Collections.reverse(path);

        pathString = String.join(" -> ",
                path.stream().map(String::valueOf).toList());

        Collections.reverse(path);
        return path;
    }
}
