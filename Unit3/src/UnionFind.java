import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;

public class UnionFind {
    private HashMap<Integer, Integer> pre;
    private HashMap<Integer, HashSet<Integer>> connections;

    public UnionFind() {
        pre = new HashMap<>();
        connections = new HashMap<>();
    }

    public void add(int id) {
        if (!pre.containsKey(id)) {
            pre.put(id, id);
            connections.put(id, new HashSet<>());
        }
    }

    public int find(int id) {
        if (!pre.containsKey(id)) {
            return -1;
        } else {
            int root = id;
            while (root != pre.get(root)) {
                root = pre.get(root);
            }
            int now = id;
            while (now != root) {
                int next = pre.get(now);
                pre.put(now, root);
                now = next;
            }
            return root;
        }
    }

    public void union(int id1, int id2) {
        connections.get(id1).add(id2);
        connections.get(id2).add(id1);
        int root1 = find(id1);
        int root2 = find(id2);
        if (root1 == -1 || root2 == -1) {
            return;
        }
        if (root1 == root2) {
            return;
        }
        pre.put(root2, root1);
    }

    public void disconnect(int id1, int id2) {
        connections.get(id1).remove(id2);
        connections.get(id2).remove(id1);
        rebuild(id1, id2);
    }

    private void rebuild(int id1, int id2) {
        if (find(id1) != find(id2)) {
            return;
        }

        pre.put(id2, id2);

        HashSet<Integer> visited = new HashSet<>();
        Queue<Integer> queue = new LinkedList<>();
        queue.add(id1);
        visited.add(id1);
        pre.put(id1, id1);

        while (!queue.isEmpty()) {
            int now = queue.poll();
            for (int next : connections.get(now)) {
                if (!visited.contains(next)) {
                    visited.add(next);
                    queue.add(next);
                    pre.put(next, id1);
                }
            }
        }

        if (pre.get(id2) != id1) {
            queue.add(id2);
            visited.add(id2);
            while (!queue.isEmpty()) {
                int now = queue.poll();
                for (int next : connections.get(now)) {
                    if (!visited.contains(next)) {
                        visited.add(next);
                        queue.add(next);
                        pre.put(next, id2);
                    }
                }
            }
        }
    }
}
