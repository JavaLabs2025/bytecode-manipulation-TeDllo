package org.example.metrics;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
public class ClassMetrics {

    private final List<MethodMetrics> methodMetricsList = new ArrayList<>();

    private long fields;

    @Setter
    private String name;
    @Setter
    private String superName;

    public void addMethod(MethodMetrics methodMetrics) {
        methodMetricsList.add(methodMetrics);
    }

    public void incFields() {
        fields++;
    }

}
