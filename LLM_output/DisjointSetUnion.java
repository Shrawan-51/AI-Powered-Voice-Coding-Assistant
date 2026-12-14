package LLM_output;

import java.util.HashMap;
import java.util.Map;

public class DisjointSetUnion {
    private Map<Integer, Integer> parent;
    private Map<Integer, Integer> rank;

    public DisjointSetUnion() {
        parent = new HashMap<>();
        rank = new HashMap<>();
    }

    // Creates a new set with a single element
    public void makeSet(int i) {
        parent.put(i, i);
        rank.put(i, 0);
    }

    // Finds the representative of the set that element i is an element of
    public int find(int i) {
        if (!parent.containsKey(i)) {
            return -1;
        }

        // Path compression
        if (parent.get(i) != i) {
            parent.put(i, find(parent.get(i)));
        }
        return parent.get(i);
    }

    // Unites the set that includes element i and the set that includes element j
    public void union(int i, int j) {
        int rootI = find(i);
        int rootJ = find(j);

        if (rootI == -1 || rootJ == -1) {
            return;
        }

        if (rootI != rootJ) {
            // Union by rank
            int rankI = rank.get(rootI);
            int rankJ = rank.get(rootJ);

            if (rankI < rankJ) {
                parent.put(rootI, rootJ);
            } else if (rankI > rankJ) {
                parent.put(rootJ, rootI);
            } else {
                parent.put(rootJ, rootI);
                rank.put(rootI, rankI + 1);
            }
        }
    }

    // Example usage
    public static void main(String[] args) {
        DisjointSetUnion dsu = new DisjointSetUnion();

        // Make sets for elements 1 through 5
        for (int i = 1; i <= 5; i++) {
            dsu.makeSet(i);
        }

        dsu.union(1, 2);
        dsu.union(2, 3);
        dsu.union(4, 5);

        System.out.println("Find(3) root: " + dsu.find(3)); // Should be same as find(1) and find(2)
        System.out.println("Find(1) root: " + dsu.find(1));
        System.out.println("Are 1 and 3 in the same set? " + (dsu.find(1) == dsu.find(3)));

        System.out.println("Find(5) root: " + dsu.find(5));
        System.out.println("Are 1 and 5 in the same set? " + (dsu.find(1) == dsu.find(5)));

        // Union sets containing 3 and 5
        dsu.union(3, 5);
        System.out.println("After union(3, 5), are 1 and 5 in the same set? " + (dsu.find(1) == dsu.find(5)));
    }
}
