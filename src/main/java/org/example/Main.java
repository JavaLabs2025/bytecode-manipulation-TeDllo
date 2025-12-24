package org.example;

import org.example.metrics.ClassMetrics;
import org.example.metrics.TotalMetrics;
import org.example.visitor.ClassMetricsVisitor;
import org.objectweb.asm.ClassReader;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public class Main {

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            System.out.println("Expected args: <jar path> <destination file path>");
        }

        var jarPath = args[0];
        var destinationFilePath = args[1];

        TotalMetrics totalMetrics = new TotalMetrics();

        try (JarFile sampleJar = new JarFile(jarPath)) {
            Enumeration<JarEntry> enumeration = sampleJar.entries();

            while (enumeration.hasMoreElements()) {
                JarEntry entry = enumeration.nextElement();
                if (entry.getName().endsWith(".class")) {
                    ClassReader cr = new ClassReader(sampleJar.getInputStream(entry));
                    ClassMetricsVisitor cmv = new ClassMetricsVisitor();
                    cr.accept(cmv, 0);
                    totalMetrics.addClassMetrics(cmv.getClassMetrics());
                }
            }
        }

        totalMetrics.print(destinationFilePath);
    }
}
