var J = Java.type, asm = 'jdk.internal.org.objectweb.asm.';
var O = J(asm + 'Opcodes'), Reader = J(asm + 'ClassReader'), Writer = J(asm + 'ClassWriter');
var ClassNode = J(asm + 'tree.ClassNode'), MethodNode = J(asm + 'tree.MethodNode');
var Insn = J(asm + 'tree.InsnNode'), Var = J(asm + 'tree.VarInsnNode');
var Call = J(asm + 'tree.MethodInsnNode'), Field = J(asm + 'tree.FieldInsnNode');
var Zip = J('java.util.zip.ZipFile'), ZipOut = J('java.util.zip.ZipOutputStream');
var Entry = J('java.util.zip.ZipEntry'), Files = J('java.nio.file.Files'), Paths = J('java.nio.file.Paths');

// Keep the original IDs for the save, names, descriptions and medal sprites.
var retained = [0, 2, 3, 9, 11, 12, 13, 14, 30];

function method(node, name, desc) {
    for each (var candidate in node.methods) {
        if (candidate.name === name && candidate.desc === desc) return candidate;
    }
    throw 'Missing method ' + node.name + '.' + name + desc;
}

function call(name, desc) {
    return new Call(O.INVOKESTATIC, 'ba', name, desc, false);
}

function patchMedals(node) {
    node.fields.add(new (J(asm + 'tree.FieldNode'))(O.ACC_PUBLIC | O.ACC_STATIC | O.ACC_FINAL,
        'retainedMedalIds', '[I', null, null));
    var init = method(node, '<clinit>', '()V');
    var end = init.instructions.getLast();
    var ids = new MethodNode();
    ids.visitIntInsn(O.BIPUSH, retained.length);
    ids.visitIntInsn(O.NEWARRAY, O.T_INT);
    retained.forEach(function(id, index) {
        ids.visitInsn(O.DUP);
        ids.visitIntInsn(O.BIPUSH, index);
        ids.visitIntInsn(O.BIPUSH, id);
        ids.visitInsn(O.IASTORE);
    });
    ids.visitFieldInsn(O.PUTSTATIC, 'ba', 'retainedMedalIds', '[I');
    if (end.getOpcode() !== O.RETURN) throw 'Unexpected medal initializer';
    init.instructions.insertBefore(end, ids.instructions);

    var levels = new MethodNode(O.ACC_PUBLIC | O.ACC_STATIC, 'retainedMedalLevels', '()[I', null, null);
    levels.visitIntInsn(O.BIPUSH, retained.length);
    levels.visitIntInsn(O.NEWARRAY, O.T_INT);
    retained.forEach(function(id, index) {
        levels.visitInsn(O.DUP);
        levels.visitIntInsn(O.BIPUSH, index);
        levels.visitFieldInsn(O.GETSTATIC, 'ba', 'a', '[I');
        levels.visitIntInsn(O.BIPUSH, id);
        levels.visitInsn(O.IALOAD);
        levels.visitInsn(O.IASTORE);
    });
    levels.visitInsn(O.ARETURN);
    node.methods.add(levels);

    var evaluate = method(node, 'a', '(Lcr;)V');
    var switches = Java.from(evaluate.instructions.toArray()).filter(function(insn) {
        return insn.getOpcode() === O.TABLESWITCH && insn.min === 1 && insn.max === 36;
    });
    if (switches.length !== 1) throw 'Unexpected medal award switch';
    var awards = switches[0];
    for (var id = awards.min; id <= awards.max; id++) {
        if (retained.indexOf(id) < 0) awards.labels.set(id - awards.min, awards.dflt);
    }

    var totals = method(node, 'f', '()V');
    var compact = totals.maxLocals;
    var reads = 0;
    for each (var insn in totals.instructions.toArray()) {
        if (insn.getOpcode() !== O.GETSTATIC || insn.owner !== 'ba' || insn.name !== 'a' || insn.desc !== '[I') continue;
        totals.instructions.set(insn, new Var(O.ALOAD, compact));
        reads++;
    }
    if (reads !== 5) throw 'Unexpected medal total reads: ' + reads;
    totals.instructions.insert(new Var(O.ASTORE, compact));
    totals.instructions.insert(call('retainedMedalLevels', '()[I'));

    var commit = method(node, 'd', '()V');
    var commits = Java.from(commit.instructions.toArray()).filter(function(insn) {
        return insn.getOpcode() === O.INVOKESTATIC && insn.owner === 'ba' && insn.name === 'f';
    });
    if (commits.length !== 2) throw 'Unexpected medal commit layout';
    // Drop the tail that grants the Nerd meta medal.
    while (commits[0].getNext() !== null) commit.instructions.remove(commits[0].getNext());
    commit.instructions.add(new Insn(O.RETURN));
    if (commit.localVariables !== null) commit.localVariables.clear();

    var restore = method(node, 'a', '([I)V');
    restore.instructions.insertBefore(restore.instructions.getLast(), call('f', '()V'));
}

function patchMenu(node) {
    var constructor = method(node, '<init>', '([Ljava/lang/String;Ljava/lang/String;)V');
    var list = constructor.instructions, matched = 0;
    for each (var insn in list.toArray()) {
        if (insn.owner === 'ba' && insn.name === 'a' && insn.desc === '()[I') {
            list.set(insn, call('retainedMedalLevels', '()[I'));
            matched++;
        } else if (insn.owner === 'ba' && insn.name === 'a' && insn.desc === '[[I') {
            list.set(insn, new Field(O.GETSTATIC, 'ba', 'retainedMedalIds', '[I'));
            matched++;
        } else if (insn.owner === 'ce' && insn.name === '<init>' && insn.desc === '(II)V') {
            var id = insn.getPrevious().getPrevious().getPrevious().getPrevious();
            if (id.getOpcode() !== O.ILOAD || id.var !== 4) throw 'Unexpected medal row construction';
            list.insertBefore(id, new Field(O.GETSTATIC, 'ba', 'retainedMedalIds', '[I'));
            list.insert(id, new Insn(O.IALOAD));
            matched++;
        }
    }
    if (matched !== 3) throw 'Unexpected medal menu layout';
}

var source = new Zip(arguments[0]);
var output = new ZipOut(Files.newOutputStream(Paths.get(arguments[1])));
try {
    var entries = source.entries(), block = new (J('byte[]'))(8192);
    while (entries.hasMoreElements()) {
        var entry = entries.nextElement(), name = String(entry.getName());
        var destination = new Entry(name);
        destination.setTime(946684800000);
        output.putNextEntry(destination);
        var stream = source.getInputStream(entry);
        try {
            if (name === 'ba.class' || name === 'Main/e.class') {
                var reader = new Reader(stream), node = new ClassNode();
                reader.accept(node, 0);
                if (name === 'ba.class') patchMedals(node); else patchMenu(node);
                var writer = new Writer(reader, Writer.COMPUTE_MAXS);
                node.accept(writer);
                output.write(writer.toByteArray());
            } else {
                for (var read; (read = stream.read(block)) !== -1;) output.write(block, 0, read);
            }
        } finally { stream.close(); }
        output.closeEntry();
    }
} finally {
    try { output.close(); } finally { source.close(); }
}
