package org.example.metrics;

import lombok.Getter;
import lombok.Setter;

@Getter
public class MethodMetrics {

    private long assignments;
    private long branches;
    private long conditions;

    @Setter
    private String name;
    @Setter
    private String descriptor;

    public void incAssignments() {
        assignments++;
    }

    public void incBranches() {
        branches++;
    }

    public void incConditions() {
        conditions++;
    }

    public void incConditions(long amount) {
        conditions += amount;
    }
}
