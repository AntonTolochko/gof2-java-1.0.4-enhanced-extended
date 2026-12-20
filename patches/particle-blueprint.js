var J=Java.type,A='jdk.internal.org.objectweb.asm.',O=J(A+'Opcodes'), R=J(A+'ClassReader'), W=J(A+'ClassWriter'), N=J(A+'tree.ClassNode'), M=J(A+'tree.MethodNode');
var Insn=J(A+'tree.InsnNode'), Num=J(A+'tree.IntInsnNode'), Var=J(A+'tree.VarInsnNode'), Call=J(A+'tree.MethodInsnNode'), List=J(A+'tree.InsnList'), Label=J(A+'Label');
var F=J('java.io.File'), Files=J('java.nio.file.Files'), Z=J('java.util.zip.ZipFile'), ZO=J('java.util.zip.ZipOutputStream'), ZE=J('java.util.zip.ZipEntry');
var Bytes=J('java.io.ByteArrayOutputStream'), In=J('java.io.DataInputStream'), Out=J('java.io.DataOutputStream'), BI=J('java.io.ByteArrayInputStream');
var DI='java/io/DataInputStream', DO='java/io/DataOutputStream';
var config = readContent(arguments[2]);
var bp = config.blueprint, sellerConfig = bp.seller;
var input=new Z(arguments[0]), output=new ZO(Files.newOutputStream(new F(arguments[1]).toPath()));
function bits(stream){
    var buffer=new Bytes(), block=new (J('byte[]'))(8192), n;
    while((n=stream.read(block))!==-1)buffer.write(block,0,n);
    stream.close();
    return buffer.toByteArray();
}
function recipe(bytes){
    var stream=new In(new BI(bytes)), buffer=new Bytes(), writer=new Out(buffer);
    for(var item=0;item<177;item++)for(var part=0;part<3;part++){
        var row=[];for(var i=0,n=stream.readInt();i<n;i++)row.push(stream.readInt());
        if(item===176&&part<2){
            if(row.length)throw 'Already has a recipe';
            row=bp.ingredients.map(function(ingredient) { return part===0 ? ingredient.itemId : ingredient.quantity; });
        }
        writer.writeInt(row.length);for each(var value in row)writer.writeInt(value);
    }
    if(stream.available())throw 'Extra item data';
    return buffer.toByteArray();
}
function insert(list, at, instructions){
    var block=new List();for each(var instruction in instructions)block.add(instruction);
    list.insertBefore(at,block);
}
function start(node,name,desc){
    var m=new M(O.ACC_PRIVATE|O.ACC_STATIC,name,desc,null,null);
    node.methods.add(m);m.visitCode();return m;
}
function end(m){m.visitMaxs(0,0);m.visitEnd();}
function load(m,n){m.visitVarInsn(O.ALOAD,n);}
function num(m,n){m.visitIntInsn(O.SIPUSH,n);}
function op(m,i){m.visitInsn(i);}
function code(m,owner,name,desc,kind){m.visitMethodInsn(kind||O.INVOKEVIRTUAL,owner,name,desc,false);}
function field(m,kind,owner,name,desc){m.visitFieldInsn(kind,owner,name,desc);}
function newObject(m,name){m.visitTypeInsn(O.NEW,name);op(m,O.DUP);}
function blueprint(m){code(m,'bl','a','()[Lh;',O.INVOKESTATIC);num(m,13);op(m,O.AALOAD);}
function pushSellerRace(m){
    if(sellerConfig.race<=5)op(m,O.ICONST_0+sellerConfig.race);else num(m,sellerConfig.race);
}
function seller(node){
    var m=start(node,'particleLounge','([Lca;)[Lca;'), unchanged=new Label(), existing=new Label();
    code(m,'bl','a','()Lbd;',O.INVOKESTATIC);code(m,'bd','b','()I');num(m,sellerConfig.stationId);m.visitJumpInsn(O.IF_ICMPNE,unchanged);

    load(m,0);m.visitJumpInsn(O.IFNONNULL,existing);
    op(m,O.ICONST_0);m.visitTypeInsn(O.ANEWARRAY,'ca');m.visitVarInsn(O.ASTORE,0);
    m.visitLabel(existing);
    var create=new Label();
    load(m,0);op(m,O.ARRAYLENGTH);m.visitJumpInsn(O.IFEQ,create);
    load(m,0);op(m,O.ICONST_0);op(m,O.AALOAD);code(m,'ca','a','()I');num(m,16);m.visitJumpInsn(O.IF_ICMPNE,create);
    load(m,0);op(m,O.ICONST_0);op(m,O.AALOAD);blueprint(m);field(m,O.GETFIELD,'h','a','Z');code(m,'ca','a','(Z)V');
    load(m,0);op(m,O.ARETURN);
    m.visitLabel(create);
    load(m,0);op(m,O.ARRAYLENGTH);op(m,O.ICONST_1);op(m,O.IADD);m.visitTypeInsn(O.ANEWARRAY,'ca');m.visitVarInsn(O.ASTORE,1);
    load(m,0);op(m,O.ICONST_0);load(m,1);op(m,O.ICONST_1);load(m,0);op(m,O.ARRAYLENGTH);
    code(m,'java/lang/System','arraycopy','(Ljava/lang/Object;ILjava/lang/Object;II)V',O.INVOKESTATIC);
    newObject(m,'ca');num(m,16);m.visitLdcInsn(sellerConfig.name);num(m,sellerConfig.stationId);num(m,sellerConfig.systemId);pushSellerRace(m);op(m,O.ICONST_1);
    op(m,O.ICONST_M1);num(m,176);m.visitLdcInsn(J('java.lang.Integer').valueOf(bp.price));
    code(m,'ca','<init>','(ILjava/lang/String;IIIZIII)V',O.INVOKESPECIAL);m.visitVarInsn(O.ASTORE,2);
    load(m,2);op(m,O.ICONST_1);pushSellerRace(m);code(m,'e','a','(ZI)[B',O.INVOKESTATIC);code(m,'ca','a','([B)V');
    load(m,2);blueprint(m);field(m,O.GETFIELD,'h','a','Z');code(m,'ca','a','(Z)V');
    load(m,1);op(m,O.ICONST_0);load(m,2);op(m,O.AASTORE);
    code(m,'bl','a','()Lbd;',O.INVOKESTATIC);load(m,1);code(m,'bd','a','([Lca;)V');
    load(m,1);op(m,O.ARETURN);
    m.visitLabel(unchanged);load(m,0);op(m,O.ARETURN);end(m);
}
function saveHelpers(node){
    var m=start(node,'writeParticleBlueprint','(Ljava/io/DataOutputStream;)V');
    blueprint(m);m.visitVarInsn(O.ASTORE,1);
    for(var i=0;i<5;i++){load(m,0);load(m,1);field(m,O.GETFIELD,'h','a','[I');num(m,i);op(m,O.IALOAD);code(m,DO,'writeInt','(I)V');}
    for each(var pair in [['b','I'],['a','Z'],['c','I'],['d','I']]){
        load(m,0);load(m,1);field(m,O.GETFIELD,'h',pair[0],pair[1]);code(m,DO,pair[1]==='I'?'writeInt':'writeBoolean','('+pair[1]+')V');
    }
    load(m,0);load(m,1);field(m,O.GETFIELD,'h','a','Ljava/lang/String;');
    var write=new Label();op(m,O.DUP);m.visitJumpInsn(O.IFNONNULL,write);op(m,O.POP);m.visitLdcInsn('');
    m.visitLabel(write);code(m,DO,'writeUTF','(Ljava/lang/String;)V');op(m,O.RETURN);end(m);
    m=start(node,'readParticleBlueprint','(Ljava/io/DataInputStream;Lz;)V');
    newObject(m,'h');num(m,176);code(m,'h','<init>','(I)V',O.INVOKESPECIAL);m.visitVarInsn(O.ASTORE,2);
    var done=new Label(), name=new Label();
    load(m,0);code(m,DI,'available','()I');num(m,35);m.visitJumpInsn(O.IF_ICMPLT,done);
    for(var i=0;i<5;i++){load(m,2);field(m,O.GETFIELD,'h','a','[I');num(m,i);load(m,0);code(m,DI,'readInt','()I');op(m,O.IASTORE);}
    for each(var pair in [['b','I'],['a','Z'],['c','I'],['d','I']]){
        load(m,2);load(m,0);code(m,DI,pair[1]==='I'?'readInt':'readBoolean','()'+pair[1]);field(m,O.PUTFIELD,'h',pair[0],pair[1]);
    }
    load(m,2);load(m,0);code(m,DI,'readUTF','()Ljava/lang/String;');op(m,O.DUP);code(m,'java/lang/String','length','()I');
    m.visitJumpInsn(O.IFNE,name);op(m,O.POP);op(m,O.ACONST_NULL);m.visitLabel(name);field(m,O.PUTFIELD,'h','a','Ljava/lang/String;');
    m.visitLabel(done);
    load(m,1);field(m,O.GETFIELD,'z','a','[Lh;');num(m,13);load(m,2);op(m,O.AASTORE);
    for each(var medal in [[13,'a','Z',config.medals.handymanGold],[14,'c','I',config.medals.engineerGold]]){
        if(medal[3]<14)continue;
        var keep=new Label();
        load(m,2);field(m,O.GETFIELD,'h',medal[1],medal[2]);m.visitJumpInsn(O.IFGT,keep);
        load(m,1);field(m,O.GETFIELD,'z','a','[I');num(m,medal[0]);op(m,O.IALOAD);op(m,O.ICONST_1);
        m.visitJumpInsn(O.IF_ICMPNE,keep);
        load(m,1);field(m,O.GETFIELD,'z','a','[I');num(m,medal[0]);op(m,O.ICONST_2);op(m,O.IASTORE);
        m.visitLabel(keep);
    }
    op(m,O.RETURN);end(m);
}
function patch(bytes,filename){
    var reader=new R(bytes), node=new N();reader.accept(node,0);
    var count=0;
    for each(var method in node.methods.toArray()){
        var a=method.instructions.toArray(), list=method.instructions;
        for(var i=0;i<a.length;i++){
            var q=a[i];
            if(filename==='ba.class'&&method.name==='<clinit>'&&q.operand===13&&a[i-1].getOpcode()===O.ICONST_0&&a[i+1].getOpcode()===O.IASTORE){q.operand=[config.medals.handymanGold,config.medals.engineerGold][count++];}
            if(filename==='Main/d.class'&&method.name==='a'&&method.desc==='()V'&&q.owner==='bd'&&q.desc==='()[Lca;'){
                list.insert(q,new Call(O.INVOKESTATIC,'Main/d','particleLounge','([Lca;)[Lca;',false));count++;
            }
            if(filename==='Main/d.class'&&q.owner==='co'&&q.desc==='(I)Ljava/lang/String;'&&i>4&&a[i-1].getOpcode()===O.IADD&&a[i-4].operand===516){
                q.name='blueprintSellerLine';count++;
            }
            if(filename==='ab.class'&&(method.desc==='([B)Lz;'||method.desc==='()[B')){
                var reading=method.desc==='([B)Lz;';
                if(q.getOpcode()===O.ARRAYLENGTH&&a[i-1].getOpcode()===O.ALOAD&&a[i-1].var===5&&a[i+1].getOpcode()===O.IF_ICMPGE&&
                   (reading?a[i+4].desc==='h':a[i+4].getOpcode()===O.AALOAD)){
                    insert(list,q,[new Insn(O.POP),new Num(O.BIPUSH,13)]);list.remove(q);count++;
                }
                if(q.name==='close'&&q.owner===(reading?DI:DO)){
                    var extra=[new Var(O.ALOAD,2)];
                    if(reading)extra.push(new Var(O.ALOAD,3));
                    extra.push(new Call(O.INVOKESTATIC,'ab',reading?'readParticleBlueprint':'writeParticleBlueprint',reading?'(Ljava/io/DataInputStream;Lz;)V':'(Ljava/io/DataOutputStream;)V',false));
                    insert(list,a[i-1],extra);count++;
                }
            }
        }
    }
    if(filename==='Main/d.class')seller(node);
    if(filename==='ab.class')saveHelpers(node);
    if(filename==='co.class'){
        var m=new M(O.ACC_PUBLIC,'blueprintSellerLine','(I)Ljava/lang/String;',null,null), original=new Label();
        node.methods.add(m);m.visitCode();m.visitVarInsn(O.ILOAD,1);num(m,532);m.visitJumpInsn(O.IF_ICMPNE,original);
        m.visitLdcInsn(sellerConfig.offer);op(m,O.ARETURN);
        m.visitLabel(original);load(m,0);m.visitVarInsn(O.ILOAD,1);code(m,'co','a','(I)Ljava/lang/String;');op(m,O.ARETURN);end(m);
    }
    var expected={'ab.class':4,'Main/d.class':3,'ba.class':2,'co.class':0};
    if(count!==expected[filename])throw filename+' expected '+expected[filename]+', got '+count;
    var writer=new W(reader,W.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
}
try{
    var entries=input.entries();
    while(entries.hasMoreElements()){
        var entry=entries.nextElement(), name=String(entry.getName()), bytes=bits(input.getInputStream(entry));
        if(['ab.class','Main/d.class','ba.class','co.class'].indexOf(name)>=0)bytes=patch(bytes,name);
        if(name==='data/txt/items.bin')bytes=recipe(bytes);
        var packed = new ZE(name);
        packed.setTime(946684800000);
        output.putNextEntry(packed);output.write(bytes);output.closeEntry();
    }
}finally{output.close();input.close();}

