package malefiz;

import java.util.*;

public class DistanceMap {
    private final int[][] distances;
    private final Map<Integer, Integer> idToIndex;
    private final Map<Integer, Integer> indexToId;

    public DistanceMap(Board board) {
        List<Node> allNodes = new ArrayList<>(board.getAllNodes());
        int n = allNodes.size();
        distances = new int[n][n];
        idToIndex = new HashMap<>();
        indexToId = new HashMap<>();

        for (int i = 0; i < n; i++) {
            int nodeId = allNodes.get(i).getId();
            idToIndex.put(nodeId, i);
            indexToId.put(i, nodeId);
            Arrays.fill(distances[i], Integer.MAX_VALUE);
            distances[i][i] = 0;
        }

        for (Node start : allNodes) {
            int startIdx = idToIndex.get(start.getId());
            Queue<Node> queue = new LinkedList<>();
            Set<Integer> visited = new HashSet<>();
            queue.add(start);
            visited.add(start.getId());

            while (!queue.isEmpty()) {
                Node current = queue.poll();
                int currentIdx = idToIndex.get(current.getId());
                for (Node neighbor : current.getNeighbors()) {
                    int neighborIdx = idToIndex.get(neighbor.getId());
                    if (distances[startIdx][neighborIdx] == Integer.MAX_VALUE) {
                        distances[startIdx][neighborIdx] = distances[startIdx][currentIdx] + 1;
                        queue.add(neighbor);
                    }
                }
            }
        }
    }

    public int getDistance(int fromId, int toId) {
        Integer fromIdx = idToIndex.get(fromId);
        Integer toIdx = idToIndex.get(toId);
        if (fromIdx == null || toIdx == null) return Integer.MAX_VALUE;
        return distances[fromIdx][toIdx];
    }
}
