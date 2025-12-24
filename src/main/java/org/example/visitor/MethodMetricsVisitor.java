package org.example.visitor;

import org.example.metrics.MethodMetrics;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Label;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MethodMetricsVisitor extends MethodVisitor {

    private static final Set<Integer> STORE_OPCODES = Set.of(Opcodes.ISTORE, Opcodes.LSTORE, Opcodes.FSTORE, Opcodes.DSTORE, Opcodes.ASTORE);
    private static final Set<Integer> NEW_OPCODES = Set.of(Opcodes.NEW, Opcodes.ANEWARRAY);
    private static final Set<Integer> CONDITION_OPCODES = Set.of(
        Opcodes.IFEQ, Opcodes.IFNE, Opcodes.IFLT, Opcodes.IFGE, Opcodes.IFGT, Opcodes.IFLE,
        Opcodes.IF_ICMPEQ, Opcodes.IF_ICMPNE, Opcodes.IF_ICMPLT, Opcodes.IF_ICMPGE,
        Opcodes.IF_ICMPGT, Opcodes.IF_ICMPLE, Opcodes.IF_ACMPEQ, Opcodes.IF_ACMPNE,
        Opcodes.IFNULL, Opcodes.IFNONNULL
    );

    private final MethodMetrics methodMetrics;

    public MethodMetricsVisitor(MethodMetrics methodMetrics) {
        super(Opcodes.ASM9);
        this.methodMetrics = methodMetrics;
    }

    // Assignments

    @Override
    public void visitVarInsn(int opcode, int varIndex) {
        if (STORE_OPCODES.contains(opcode)) {
            methodMetrics.incAssignments();
        }
    }

    @Override
    public void visitIincInsn(int varIndex, int increment) {
        methodMetrics.incAssignments();
    }

    // Branches

    @Override
    public void visitInvokeDynamicInsn(String name, String descriptor, Handle bootstrapMethodHandle, Object... bootstrapMethodArguments) {
        methodMetrics.incBranches();
    }

    @Override
    public void visitMultiANewArrayInsn(String descriptor, int numDimensions) {
        methodMetrics.incBranches();
    }

    @Override
    public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
        // new is handled in typeInsn
        if (!name.equals("<init>") && !name.equals("<clinit>")) {
            methodMetrics.incBranches();
        }
    }

    @Override
    public void visitTypeInsn(int opcode, String type) {
        if (NEW_OPCODES.contains(opcode)) {
            methodMetrics.incBranches();
        }
    }

    // Conditions

    @Override
    public void visitLookupSwitchInsn(Label dflt, int[] keys, Label[] labels) {
        methodMetrics.incConditions(labels.length);
    }

    @Override
    public void visitTableSwitchInsn(int min, int max, Label dflt, Label... labels) {
        var distinct = new HashSet<>(List.of(dflt));
        Collections.addAll(distinct, labels);
        methodMetrics.incConditions((distinct.size()));
    }

    @Override
    public void visitJumpInsn(int opcode, Label label) {
        if (CONDITION_OPCODES.contains(opcode)) {
            methodMetrics.incConditions();
        }
    }
}
