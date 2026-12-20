var base='jdk.internal.org.objectweb.asm.';
var O=Java.type(base+'Opcodes'), Reader=Java.type(base+'ClassReader'), Writer=Java.type(base+'ClassWriter');
var Node=Java.type(base+'tree.ClassNode'), Call=Java.type(base+'tree.MethodInsnNode'), Var=Java.type(base+'tree.VarInsnNode');
var List=Java.type(base+'tree.InsnList'), Label=Java.type(base+'Label');
var Files=Java.type('java.nio.file.Files'), Paths=Java.type('java.nio.file.Paths');
var jar=new (Java.type('java.util.zip.ZipFile'))(arguments[0]), input=jar.getInputStream(jar.getEntry('Main/h.class'));
var reader=new Reader(input), node=new Node();
reader.accept(node,0);input.close();jar.close();
var owner='Main/h', desc='([Lv;)[Lv;', buy=0, sell=0;
function sorter(){return new Call(O.INVOKESTATIC,owner,'displayOrder',desc,false);}
for each(var method in node.methods){
  if(method.name==='a' && method.desc==='([Lv;)V'){
    var hook=new List();hook.add(new Var(O.ALOAD,1));hook.add(sorter());hook.add(new Var(O.ASTORE,1));
    method.instructions.insert(hook);buy++;
  }
  if(method.name==='a' && method.desc==='(Lce;)V'){
    var hits=[];
    for each(var i in method.instructions.toArray()){
      if(i.owner==='ch' && i.name==='b' && i.desc==='()[Lv;')hits.push(i);
    }
    if(hits.length!==2)throw 'Unexpected cargo list calls: '+hits.length;
    method.instructions.insert(hits[1],sorter());sell++;
  }
}
if(buy!==1||sell!==1)throw 'Missing hangar entries';
var w=new Writer(reader,Writer.COMPUTE_MAXS);node.accept(w);
var m=w.visitMethod(O.ACC_PRIVATE|O.ACC_STATIC,'displayOrder',desc,null,null);
var original=new Label(), outer=new Label(), inner=new Label(), insert=new Label(), end=new Label();
function variable(op,i){m.visitVarInsn(op,i);}
function op(i){m.visitInsn(i);}
function jump(i,l){m.visitJumpInsn(i,l);}
function call(op,owner,n,d){m.visitMethodInsn(op,owner,n,d,false);}
function label(l){m.visitLabel(l);}
m.visitCode();
variable(O.ALOAD,0);jump(O.IFNULL,original);
variable(O.ALOAD,0);op(O.ARRAYLENGTH);op(O.ICONST_2);jump(O.IF_ICMPLT,original);
variable(O.ALOAD,0);op(O.ARRAYLENGTH);m.visitTypeInsn(O.ANEWARRAY,'v');variable(O.ASTORE,1);
variable(O.ALOAD,0);op(O.ICONST_0);variable(O.ALOAD,1);op(O.ICONST_0);variable(O.ALOAD,0);op(O.ARRAYLENGTH);
call(O.INVOKESTATIC,'java/lang/System','arraycopy','(Ljava/lang/Object;ILjava/lang/Object;II)V');
op(O.ICONST_1);variable(O.ISTORE,2);
label(outer);variable(O.ILOAD,2);variable(O.ALOAD,1);op(O.ARRAYLENGTH);jump(O.IF_ICMPGE,end);
variable(O.ALOAD,1);variable(O.ILOAD,2);op(O.AALOAD);variable(O.ASTORE,3);
variable(O.ILOAD,2);variable(O.ISTORE,4);
label(inner);variable(O.ILOAD,4);jump(O.IFEQ,insert);
variable(O.ALOAD,1);variable(O.ILOAD,4);op(O.ICONST_1);op(O.ISUB);op(O.AALOAD);variable(O.ASTORE,5);
variable(O.ALOAD,5);call(O.INVOKESTATIC,owner,'itemSortKey','(Lv;)I');
variable(O.ALOAD,3);call(O.INVOKESTATIC,owner,'itemSortKey','(Lv;)I');jump(O.IF_ICMPLE,insert);
variable(O.ALOAD,1);variable(O.ILOAD,4);variable(O.ALOAD,5);op(O.AASTORE);
m.visitIincInsn(4,-1);jump(O.GOTO,inner);
label(insert);variable(O.ALOAD,1);variable(O.ILOAD,4);variable(O.ALOAD,3);op(O.AASTORE);
m.visitIincInsn(2,1);jump(O.GOTO,outer);
label(end);variable(O.ALOAD,1);op(O.ARETURN);
label(original);variable(O.ALOAD,0);op(O.ARETURN);
m.visitMaxs(0,0);m.visitEnd();
m=w.visitMethod(O.ACC_PRIVATE|O.ACC_STATIC,'itemSortKey','(Lv;)I',null,null);
m.visitCode();
variable(O.ALOAD,0);call(O.INVOKEVIRTUAL,'v','b','()I');m.visitIntInsn(O.BIPUSH,24);op(O.ISHL);
variable(O.ALOAD,0);call(O.INVOKEVIRTUAL,'v','d','()I');m.visitIntInsn(O.BIPUSH,16);op(O.ISHL);op(O.IADD);
variable(O.ALOAD,0);call(O.INVOKEVIRTUAL,'v','a','()I');op(O.IADD);op(O.IRETURN);
m.visitMaxs(0,0);m.visitEnd();w.visitEnd();
Files.write(Paths.get(arguments[1]),w.toByteArray());
print('Patched shop and cargo sell display order.');

