var stock = readContent(arguments[2]).shipStock;
var A = 'jdk.internal.org.objectweb.asm.';
var O = Java.type(A + 'Opcodes');
var Reader = Java.type(A + 'ClassReader');
var Writer = Java.type(A + 'ClassWriter');
var ClassNode = Java.type(A + 'tree.ClassNode');
var InsnList = Java.type(A + 'tree.InsnList');
var Call = Java.type(A + 'tree.MethodInsnNode');
var Var = Java.type(A + 'tree.VarInsnNode');
var Label = Java.type(A + 'Label');
var Files = Java.type('java.nio.file.Files');
var Paths = Java.type('java.nio.file.Paths');
var Zip = Java.type('java.util.zip.ZipFile');
var ByteArray = Java.type('byte[]');

var jar = new Zip(arguments[0]);
var input = jar.getInputStream(jar.getEntry('be.class'));
var reader = new Reader(input);
input.close();
jar.close();
var node = new ClassNode();
reader.accept(node, 0);
var descriptor = '([Lch;Lbd;)[Lch;';
var dealer = '(Lbd;)[Lch;';
var changed = 0;
for each (var method in node.methods) {
    if (method.name !== 'a' || method.desc !== dealer) continue;
    method.name = 'originalShipStock';
    method.access = O.ACC_PRIVATE | O.ACC_STATIC;
    changed++;
}
if (changed !== 1) throw 'Unexpected ship dealer bytecode';

var writer = new Writer(reader, Writer.COMPUTE_MAXS);
node.accept(writer);
var wrapper = writer.visitMethod(O.ACC_PUBLIC | O.ACC_STATIC, 'a', dealer, null, null);
wrapper.visitCode();
wrapper.visitVarInsn(O.ALOAD, 0);
wrapper.visitMethodInsn(O.INVOKESTATIC, 'be', 'originalShipStock', dealer, false);
wrapper.visitVarInsn(O.ALOAD, 0);
wrapper.visitMethodInsn(O.INVOKESTATIC, 'be', 'appendKoonPhantom', descriptor, false);
wrapper.visitInsn(O.ARETURN);
wrapper.visitMaxs(0, 0);
wrapper.visitEnd();
var m = writer.visitMethod(O.ACC_PRIVATE | O.ACC_STATIC, 'appendKoonPhantom', descriptor, null, null);
function op(code) { m.visitInsn(code); }
function load(i) { m.visitVarInsn(O.ALOAD, i); }
function call(code, owner, name, desc) { m.visitMethodInsn(code, owner, name, desc, false); }
function go(code, label) { m.visitJumpInsn(code, label); }
function mark(label) { m.visitLabel(label); }
var original = new Label(), allocate = new Label(), scan = new Label(), advance = new Label(), create = new Label();
m.visitCode();
load(1); call(O.INVOKEVIRTUAL, 'bd', 'b', '()I');
m.visitIntInsn(O.BIPUSH, stock.stationId); go(O.IF_ICMPNE, original);
op(O.ICONST_0); m.visitVarInsn(O.ISTORE, 2);
load(0); go(O.IFNULL, allocate);
load(0); op(O.ARRAYLENGTH); m.visitVarInsn(O.ISTORE, 2);
op(O.ICONST_0); m.visitVarInsn(O.ISTORE, 3);
mark(scan);
m.visitVarInsn(O.ILOAD, 3); m.visitVarInsn(O.ILOAD, 2); go(O.IF_ICMPGE, allocate);
load(0); m.visitVarInsn(O.ILOAD, 3); op(O.AALOAD);
call(O.INVOKEVIRTUAL, 'ch', 'b', '()I');
m.visitIntInsn(O.BIPUSH, stock.shipId); go(O.IF_ICMPNE, advance);
go(O.GOTO, original);
mark(advance); m.visitIincInsn(3, 1); go(O.GOTO, scan);
mark(allocate);
m.visitVarInsn(O.ILOAD, 2); op(O.ICONST_1); op(O.IADD); m.visitTypeInsn(O.ANEWARRAY, 'ch');
m.visitVarInsn(O.ASTORE, 3);
load(0); go(O.IFNULL, create);
load(0); op(O.ICONST_0); load(3); op(O.ICONST_0); m.visitVarInsn(O.ILOAD, 2);
call(O.INVOKESTATIC, 'java/lang/System', 'arraycopy', '(Ljava/lang/Object;ILjava/lang/Object;II)V');
mark(create);
call(O.INVOKESTATIC, 'ad', 'a', '()[Lch;');
m.visitIntInsn(O.BIPUSH, stock.shipId); op(O.AALOAD);
call(O.INVOKEVIRTUAL, 'ch', 'a', '()Lch;');
m.visitVarInsn(O.ASTORE, 4);
load(4); call(O.INVOKESTATIC, 'bl', 'a', '()Lcw;'); call(O.INVOKEVIRTUAL, 'cw', 'c', '()I');
call(O.INVOKEVIRTUAL, 'ch', 'a', '(I)V');
load(4); call(O.INVOKEVIRTUAL, 'ch', 'c', '()V');
load(3); m.visitVarInsn(O.ILOAD, 2); load(4); op(O.AASTORE);
load(3); op(O.ARETURN);
mark(original); load(0); op(O.ARETURN);
m.visitMaxs(0, 0);
m.visitEnd();
writer.visitEnd();
Files.write(Paths.get(arguments[1]), writer.toByteArray());
print('Patched dealer returns: ' + changed);
