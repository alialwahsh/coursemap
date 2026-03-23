package coursemap;

import java.util.*;

public class PrerequisiteGraph {
    // course -> list of courses that depend on it
    private final HashMap<String, List<String>> adjacencyList = new HashMap<>();
    // course -> list of its prerequisites
    private final HashMap<String, List<String>> prerequisites = new HashMap<>();

    public void addCourse(String code) {
        adjacencyList.putIfAbsent(code, new ArrayList<>());
        prerequisites.putIfAbsent(code, new ArrayList<>());
    }

    public void addPrerequisite(String course, String prereq) {
        addCourse(course);
        addCourse(prereq);
        // prereq -> course (prereq must come before course)
        adjacencyList.get(prereq).add(course);
        prerequisites.get(course).add(prereq);
    }

    public List<String> getPrerequisites(String code) {
        return prerequisites.getOrDefault(code, Collections.emptyList());
    }

    public boolean canTake(String code, Set<String> completedCourses) {
        List<String> prereqs = prerequisites.get(code);
        if (prereqs == null) return true;
        return completedCourses.containsAll(prereqs);
    }

    public List<String> getAvailableCourses(Set<String> completedCourses) {
        List<String> available = new ArrayList<>();
        for (String code : prerequisites.keySet()) {
            if (!completedCourses.contains(code) && canTake(code, completedCourses)) {
                available.add(code);
            }
        }
        Collections.sort(available);
        return available;
    }

    // BFS-based topological sort (Kahn's algorithm)
    public List<String> getSuggestedOrder() {
        Map<String, Integer> inDegree = new HashMap<>();
        for (String code : adjacencyList.keySet()) {
            inDegree.putIfAbsent(code, 0);
        }
        for (List<String> neighbors : adjacencyList.values()) {
            for (String n : neighbors) {
                inDegree.merge(n, 1, Integer::sum);
            }
        }

        Queue<String> queue = new LinkedList<>();
        // start with courses that have no prereqs
        List<String> zeroDegree = new ArrayList<>();
        for (var entry : inDegree.entrySet()) {
            if (entry.getValue() == 0) zeroDegree.add(entry.getKey());
        }
        Collections.sort(zeroDegree);
        queue.addAll(zeroDegree);

        List<String> order = new ArrayList<>();
        while (!queue.isEmpty()) {
            String current = queue.poll();
            order.add(current);
            List<String> neighbors = adjacencyList.getOrDefault(current, Collections.emptyList());
            List<String> ready = new ArrayList<>();
            for (String neighbor : neighbors) {
                inDegree.merge(neighbor, -1, Integer::sum);
                if (inDegree.get(neighbor) == 0) {
                    ready.add(neighbor);
                }
            }
            Collections.sort(ready);
            queue.addAll(ready);
        }

        return order;
    }

    // cycle detection using DFS with coloring
    public boolean hasCycle() {
        // 0 = white (unvisited), 1 = gray (in progress), 2 = black (done)
        Map<String, Integer> color = new HashMap<>();
        for (String code : adjacencyList.keySet()) {
            color.put(code, 0);
        }
        for (String code : adjacencyList.keySet()) {
            if (color.get(code) == 0) {
                if (dfsCycle(code, color)) return true;
            }
        }
        return false;
    }

    private boolean dfsCycle(String node, Map<String, Integer> color) {
        color.put(node, 1); // gray
        for (String neighbor : adjacencyList.getOrDefault(node, Collections.emptyList())) {
            if (color.getOrDefault(neighbor, 0) == 1) return true;  // back edge
            if (color.getOrDefault(neighbor, 0) == 0 && dfsCycle(neighbor, color)) return true;
        }
        color.put(node, 2); // black
        return false;
    }
}
