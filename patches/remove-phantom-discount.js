var J = Java.type, asm = 'jdk.internal.org.objectweb.asm.';
var O = J(asm + 'Opcodes'), Reader = J(asm + 'ClassReader'), Writer = J(asm + 'ClassWriter');
var ClassNode = J(asm + 'tree.ClassNode'), Var = J(asm + 'tree.VarInsnNode');
var Field = J(asm + 'tree.FieldInsnNode'), Insn = J(asm + 'tree.InsnNode');
var Files = J('java.nio.file.Files'), Paths = J('java.nio.file.Paths');
var jar = new (J('java.util.zip.ZipFile'))(arguments[0]);
var reader;
try {
    var stream = jar.getInputStream(jar.getEntry('ch.class'));
    try { reader = new Reader(stream); } finally { stream.close(); }
} finally { jar.close(); }

var node = new ClassNode();
reader.accept(node, 0);
var prices = Java.from(node.methods.toArray()).filter(function(method) {
    return method.name === 'c' && method.desc === '()I';
});
if (prices.length !== 1) throw 'Missing ship price getter';
var price = prices[0];
var instructions = Java.from(price.instructions.toArray()).filter(function(insn) {
    return insn.getOpcode() >= 0;
});
if (instructions.length !== 11 || instructions[2].operand !== 10 ||
    instructions[4].owner !== 'ba' || instructions[4].name !== 'a' || instructions[4].desc !== '()Z' ||
    instructions[6].cst !== 50000 || instructions[9].owner !== 'ch' || instructions[9].name !== 'f' ||
    instructions[9].desc !== 'I') throw 'Unexpected Phantom discount bytecode';

price.instructions.clear();
if (price.localVariables !== null) price.localVariables.clear();
price.instructions.add(new Var(O.ALOAD, 0));
price.instructions.add(new Field(O.GETFIELD, 'ch', 'f', 'I'));
price.instructions.add(new Insn(O.IRETURN));
var writer = new Writer(reader, Writer.COMPUTE_MAXS);
node.accept(writer);
Files.write(Paths.get(arguments[1]), writer.toByteArray());
