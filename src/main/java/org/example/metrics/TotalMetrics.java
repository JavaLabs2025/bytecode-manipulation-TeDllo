package org.example.metrics;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;
import java.util.stream.Collectors;

public class TotalMetrics {

    private final List<ClassMetrics> classesMetrics = new ArrayList<>();

    public void addClassMetrics(ClassMetrics classMetrics) {
        classesMetrics.add(classMetrics);
    }

    public void print(String destinationFile) throws IOException {
        var classToSuper = getClassToSuper();
        var classToItsMethodSignatures = getClassToItsMethodDescriptors();
        
        int maxInheritanceDepth = getMaxInheritanceDepth(classToSuper);
        double avgInheritanceDepth = getAvgInheritanceDepth(classToSuper);
        double abc = getAbcMetric();
        double avgOverriddenMethods = getAvgOverriddenMethods(classToSuper, classToItsMethodSignatures);
        double avgFields = getAvgFields();

        String json = """
            {
              "maxInheritanceDepth": %d,
              "averageInheritanceDepth": %.2f,
              "abc": %.2f,
              "averageOverriddenMethodsNumber": %.2f,
              "averageFieldsNumber": %.2f
            }
            """.formatted(
            maxInheritanceDepth,
            avgInheritanceDepth,
            abc,
            avgOverriddenMethods,
            avgFields
        );

        System.out.println(json);

        try (PrintWriter writer = new PrintWriter(new FileWriter(destinationFile))) {
            writer.println(json);
        }
    }

    private Map<String, String> getClassToSuper() {
        Map<String, String> classToSuper = new HashMap<>();
        for (ClassMetrics cm : classesMetrics) {
            classToSuper.put(cm.getName(), cm.getSuperName());
        }
        return classToSuper;
    }

    private Map<String, Set<String>> getClassToItsMethodDescriptors() {
        Map<String, Set<String>> classToMethods = new HashMap<>();
        for (ClassMetrics cm : classesMetrics) {
            String className = cm.getName();
            Set<String> methodSignatures = cm.getMethodMetricsList().stream()
                .filter(m -> !m.getName().equals("<init>") && !m.getName().equals("<clinit>"))
                .map(m -> m.getName() + m.getDescriptor())
                .collect(Collectors.toSet());
            classToMethods.put(className, methodSignatures);
        }
        return classToMethods;
    }

    private int getMaxInheritanceDepth(Map<String, String> classToSuper) {
        int maxDepth = 0;
        for (String className : classToSuper.keySet()) {
            int depth = calculateInheritanceDepth(className, classToSuper);
            maxDepth = Math.max(maxDepth, depth);
        }
        return maxDepth;
    }

    private double getAvgInheritanceDepth(Map<String, String> classToSuper) {
        if (classToSuper.isEmpty()) {
            return 0.0;
        }
        List<Integer> depths = new ArrayList<>();
        for (String className : classToSuper.keySet()) {
            depths.add(calculateInheritanceDepth(className, classToSuper));
        }
        return depths.stream()
            .mapToInt(Integer::intValue)
            .average()
            .orElse(0.0);
    }

    private int calculateInheritanceDepth(String className, Map<String, String> classToSuper) {
        int depth = 0;
        String current = className;
        while (true) {
            String parent = classToSuper.get(current);
            if (parent == null) {
                break;
            }
            depth++;
            current = parent;
        }
        return depth;
    }

    private double getAbcMetric() {
        long totalAssignments = 0;
        long totalBranches = 0;
        long totalConditions = 0;

        for (ClassMetrics cm : classesMetrics) {
            for (MethodMetrics mm : cm.getMethodMetricsList()) {
                totalAssignments += mm.getAssignments();
                totalBranches += mm.getBranches();
                totalConditions += mm.getConditions();
            }
        }

        // ABC = sqrt(A^2 + B^2 + C^2)
        return Math.sqrt(
            totalAssignments * totalAssignments +
            totalBranches * totalBranches +
            totalConditions * totalConditions
        );
    }

    private double getAvgOverriddenMethods(Map<String, String> classToSuper, Map<String, Set<String>> classToMethods) {
        if (classesMetrics.isEmpty()) {
            return 0.0;
        }

        int totalOverridden = 0;

        for (ClassMetrics cm : classesMetrics) {
            String className = cm.getName();
            Set<String> currentMethods = classToMethods.get(className);
            if (currentMethods == null || currentMethods.isEmpty()) {
                continue;
            }

            Set<String> parentMethods = new HashSet<>();
            String parent = classToSuper.get(className);
            
            while (parent != null) {
                Set<String> parentMethodSet = classToMethods.get(parent);
                if (parentMethodSet != null) {
                    parentMethods.addAll(parentMethodSet);
                }
                parent = classToSuper.get(parent);
            }

            Set<String> overridden = new HashSet<>(currentMethods);
            overridden.retainAll(parentMethods);
            totalOverridden += overridden.size();
        }

        return (double) totalOverridden / classesMetrics.size();
    }

    private double getAvgFields() {
        if (classesMetrics.isEmpty()) {
            return 0.0;
        }
        long totalFields = classesMetrics.stream()
            .mapToLong(ClassMetrics::getFields)
            .sum();
        return (double) totalFields / classesMetrics.size();
    }
}
