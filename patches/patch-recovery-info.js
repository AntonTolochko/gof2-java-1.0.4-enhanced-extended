var A='jdk.internal.org.objectweb.asm.', O=Java.type(A+'Opcodes'), R=Java.type(A+'ClassReader'), W=Java.type(A+'ClassWriter');
var N=Java.type(A+'tree.ClassNode'), L=Java.type(A+'tree.InsnList'), Var=Java.type(A+'tree.VarInsnNode');
var Int=Java.type(A+'tree.IntInsnNode'), Jump=Java.type(A+'tree.JumpInsnNode'), Call=Java.type(A+'tree.MethodInsnNode'), Label=Java.type(A+'Label'), LN=Java.type(A+'tree.LabelNode');
var Insn=Java.type(A+'tree.InsnNode');
var zip=new (Java.type('java.util.zip.ZipFile'))(arguments[0]), input=zip.getInputStream(zip.getEntry('Main/b.class'));
var reader=new R(input), node=new N();reader.accept(node,0);input.close();zip.close();
var count=0, owner='Main/b', desc='(Lv;ZLjava/lang/String;)Ljava/lang/String;';
for each(var method in node.methods){
 if(method.name!=='a'||method.desc!=='(Lce;Ljavax/microedition/lcdui/Image;Ljavax/microedition/lcdui/Image;Ljavax/microedition/lcdui/Image;Ljavax/microedition/lcdui/Image;Z)V')continue;
 var a=method.instructions.toArray(),list=method.instructions;
 if(a[99].getOpcode()!==O.ALOAD||a[99].var!==2||a[98].getOpcode()!==O.IF_ICMPEQ||
    a[293].getOpcode()!==O.ALOAD||a[293].var!==1||a[294].owner!=='ce'||a[294].name!=='h')throw 'Unexpected info layout';
 var skip=new L(), keep=new LN();
 skip.add(new Var(O.ILOAD,5));skip.add(new Int(O.BIPUSH,17));skip.add(new Jump(O.IF_ICMPNE,keep));
 skip.add(new Var(O.ALOAD,4));skip.add(new Call(O.INVOKEVIRTUAL,'v','d','()I',false));
 skip.add(new Int(O.BIPUSH,9));skip.add(new Jump(O.IF_ICMPEQ,a[98].label));skip.add(keep);
 list.insertBefore(a[99],skip);
 var hook=new L();
 for(var local=2;local<=3;local++){
  hook.add(new Var(O.ALOAD,4));hook.add(new Insn(local===2?O.ICONST_0:O.ICONST_1));
  hook.add(new Var(O.ALOAD,local));hook.add(new Call(O.INVOKESTATIC,owner,'recoveryRows',desc,false));
  hook.add(new Var(O.ASTORE,local));
 }
 list.insertBefore(a[293],hook);count++;
}
if(count!==1)throw 'Missing item Info method';
var w=new W(reader,W.COMPUTE_MAXS);node.accept(w);
var m=w.visitMethod(O.ACC_PRIVATE|O.ACC_STATIC,'recoveryRows',desc,null,null);
function ins(i){m.visitInsn(i);} function v(op,n){m.visitVarInsn(op,n);}
function call(op,o,n,d){m.visitMethodInsn(op,o,n,d,false);}
function num(n){m.visitIntInsn(O.BIPUSH,n);} function str(s){m.visitLdcInsn(s);}
function go(op,l){m.visitJumpInsn(op,l);} function label(l){m.visitLabel(l);}
function appendS(){call(O.INVOKEVIRTUAL,'java/lang/StringBuffer','append','(Ljava/lang/String;)Ljava/lang/StringBuffer;');}
function appendI(){call(O.INVOKEVIRTUAL,'java/lang/StringBuffer','append','(I)Ljava/lang/StringBuffer;');}
function buffer(){m.visitTypeInsn(O.NEW,'java/lang/StringBuffer');ins(O.DUP);call(O.INVOKESPECIAL,'java/lang/StringBuffer','<init>','()V');}
function finish(){call(O.INVOKEVIRTUAL,'java/lang/StringBuffer','toString','()Ljava/lang/String;');ins(O.ARETURN);}
function attribute(n){v(O.ALOAD,0);num(n);call(O.INVOKEVIRTUAL,'v','a','(I)I');}
var bot=new Label(), done=new Label(), shieldValid=new Label(), build=new Label(), shieldValues=new Label(), botValues=new Label(), join=new Label(), decimal=new Label();
m.visitCode();
v(O.ALOAD,0);call(O.INVOKEVIRTUAL,'v','d','()I');v(O.ISTORE,3);
v(O.ILOAD,3);num(9);go(O.IF_ICMPNE,bot);
attribute(17);v(O.ISTORE,4);v(O.ILOAD,4);go(O.IFLE,done);
attribute(16);v(O.ISTORE,5);v(O.ILOAD,5);go(O.IFLE,done);
go(O.GOTO,shieldValid);
label(bot);v(O.ILOAD,3);num(15);go(O.IF_ICMPNE,done);
ins(O.ICONST_0);v(O.ISTORE,4);ins(O.ICONST_0);v(O.ISTORE,5);
label(shieldValid);
buffer();v(O.ALOAD,2);appendS();
v(O.ALOAD,2);call(O.INVOKEVIRTUAL,'java/lang/String','length','()I');go(O.IFEQ,build);
str('\n');appendS();
label(build);
v(O.ILOAD,3);num(9);go(O.IF_ICMPNE,join);
v(O.ILOAD,1);go(O.IFNE,shieldValues);
str('Recharge time\nLoading speed');appendS();finish();
label(shieldValues);
v(O.ILOAD,4);appendI();str(' ms\n');appendS();
v(O.ILOAD,5);m.visitLdcInsn(new (Java.type('java.lang.Integer'))(100000));ins(O.IMUL);
v(O.ILOAD,4);ins(O.ICONST_2);ins(O.IDIV);ins(O.IADD);v(O.ILOAD,4);ins(O.IDIV);v(O.ISTORE,6);
v(O.ILOAD,6);num(100);ins(O.IDIV);appendI();str('.');appendS();
v(O.ILOAD,6);num(100);ins(O.IREM);v(O.ISTORE,6);
v(O.ILOAD,6);num(10);go(O.IF_ICMPGE,decimal);
str('0');appendS();
label(decimal);v(O.ILOAD,6);appendI();str(' /s');appendS();finish();
label(join);v(O.ILOAD,1);go(O.IFNE,botValues);
str('Hull repair\nArmor repair');appendS();finish();
label(botValues);str('1.67 /s\n1.00 /s');appendS();finish();
label(done);v(O.ALOAD,2);ins(O.ARETURN);
m.visitMaxs(0,0);m.visitEnd();w.visitEnd();
Java.type('java.nio.file.Files').write(Java.type('java.nio.file.Paths').get(arguments[1]),w.toByteArray());

