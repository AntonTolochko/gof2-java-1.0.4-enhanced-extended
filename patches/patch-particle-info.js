var A='jdk.internal.org.objectweb.asm.';
var O=Java.type(A+'Opcodes'), Reader=Java.type(A+'ClassReader'), Writer=Java.type(A+'ClassWriter');
var Node=Java.type(A+'tree.ClassNode'), Call=Java.type(A+'tree.MethodInsnNode'), Label=Java.type(A+'Label');
var Files=Java.type('java.nio.file.Files'), Paths=Java.type('java.nio.file.Paths');
var jar=new (Java.type('java.util.zip.ZipFile'))(arguments[0]), input=jar.getInputStream(jar.getEntry('Main/b.class'));
var reader=new Reader(input), node=new Node();
reader.accept(node,0);input.close();jar.close();
var owner='Main/b', descriptor='(Lco;[SI)Ljava/lang/String;', count=0;
for each(var method in node.methods){
    var code=method.instructions.toArray(), list=method.instructions;
    for(var i=0;i<code.length-1;i++){
        var load=code[i], call=code[i+1];
        if(load.getOpcode()!==O.SALOAD||call.owner!=='co'||call.name!=='a'||call.desc!=='(I)Ljava/lang/String;')continue;
        if(!Java.from(code).slice(Math.max(0,i-6),i).some(function(x){
          return x.getOpcode()===O.GETFIELD && x.owner==='Main/b' && x.name==='a' && x.desc==='[S';
        }))continue;
        list.remove(load);
        list.set(call,new Call(O.INVOKESTATIC,owner,'itemDescription',descriptor,false));
        count++;
    }
}
if(count!==2)throw 'Unexpected description lookup count '+count;
var writer=new Writer(reader,Writer.COMPUTE_MAXS);node.accept(writer);
var m=writer.visitMethod(O.ACC_PRIVATE|O.ACC_STATIC,'itemDescription',descriptor,null,null), original=new Label();
m.visitCode();
m.visitVarInsn(O.ILOAD,2);m.visitIntInsn(O.SIPUSH,176);m.visitJumpInsn(O.IF_ICMPNE,original);
m.visitLdcInsn('A particle shield generator that surrounds the ship with a bubble of antimatter.');
m.visitInsn(O.ARETURN);
m.visitLabel(original);
m.visitVarInsn(O.ALOAD,0);m.visitVarInsn(O.ALOAD,1);m.visitVarInsn(O.ILOAD,2);m.visitInsn(O.SALOAD);
m.visitMethodInsn(O.INVOKEVIRTUAL,'co','a','(I)Ljava/lang/String;',false);
m.visitInsn(O.ARETURN);m.visitMaxs(0,0);m.visitEnd();writer.visitEnd();
Files.write(Paths.get(arguments[1]),writer.toByteArray());
print('Fixed '+count+' item description lookups.');

