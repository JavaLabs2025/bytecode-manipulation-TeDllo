package org.example.visitor;

import lombok.Getter;
import org.example.metrics.ClassMetrics;
import org.example.metrics.MethodMetrics;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

@Getter
public class ClassMetricsVisitor extends ClassVisitor {

    private final ClassMetrics classMetrics = new ClassMetrics();

    public ClassMetricsVisitor() {
        super(Opcodes.ASM9);
    }

    @Override
    public void visit(int version, int access, String name, String signature, String superName, String[] interfaces) {
        classMetrics.setName(name);
        classMetrics.setSuperName(superName);
    }

    @Override
    public FieldVisitor visitField(int access, String name, String desc, String signature, Object value) {
        classMetrics.incFields();
        return null;
    }

    @Override
    public MethodVisitor visitMethod(int access, String name, String desc, String signature, String[] exceptions) {
        var methodMetrics = new MethodMetrics();
        methodMetrics.setName(name);
        methodMetrics.setDescriptor(desc);
        classMetrics.addMethod(methodMetrics);
        return new MethodMetricsVisitor(methodMetrics);
    }

}
