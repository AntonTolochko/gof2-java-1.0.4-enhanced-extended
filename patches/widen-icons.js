var J=Java.type, A='jdk.internal.org.objectweb.asm.', O=J(A+'Opcodes'), Reader=J(A+'ClassReader'), Writer=J(A+'ClassWriter');
var Node=J(A+'tree.ClassNode'), Method=J(A+'tree.MethodNode'), Insn=J(A+'tree.InsnNode'), Num=J(A+'tree.IntInsnNode'), List=J(A+'tree.InsnList');
var Zip=J('java.util.zip.ZipFile'), Out=J('java.util.zip.ZipOutputStream'), Entry=J('java.util.zip.ZipEntry'), File=J('java.io.File'), Files=J('java.nio.file.Files');
var Bytes=J('java.io.ByteArrayOutputStream'), ImageIO=J('javax.imageio.ImageIO'), Image=J('java.awt.image.BufferedImage');
var descriptor='(IILjavax/microedition/lcdui/Image;Ljavax/microedition/lcdui/Image;III)V';
var input=new Zip(arguments[0]), output=new Out(Files.newOutputStream(new File(arguments[1]).toPath()));
var stats={};
var width = readContent(arguments[2]).interface.itemCellWidth;
var extra = width - 31, inset = extra / 2;
function bits(stream){
    var buffer=new Bytes(), block=new (J('byte[]'))(8192), n;
    while((n=stream.read(block))!==-1)buffer.write(block,0,n);
    stream.close();
    return buffer.toByteArray();
}
function swap(bytes){
    var size=bytes.length, count=size<100?10+size%10:size<200?50+size%20:size<300?80+size%20:100+size%50;
    for(var i=0;i<count;i++){var j=size-1-i, pixel=bytes[i];bytes[i]=bytes[j];bytes[j]=pixel;}
    return bytes;
}
function widen(bytes, name){
    var source=ImageIO.read(new (J('java.io.ByteArrayInputStream'))(swap(bytes)));
    var count=source.getWidth()/31;
    if(count!==(name.indexOf('_sel')>=0?1:5)||source.getHeight()!==15)throw name;
    var target=new Image(count*width,15,Image.TYPE_INT_ARGB);
    // Duplicate the central background column. This keeps both curved ends intact.
    for(var cell=0;cell<count;cell++)for(var y=0;y<15;y++)for(var x=0;x<width;x++){
        var from=x<15?x:x<=15+extra?15:x-extra;
        target.setRGB(cell*width+x,y,source.getRGB(cell*31+from,y));
    }
    var buffer=new Bytes();ImageIO.write(target,'png',buffer);
    return swap(buffer.toByteArray());
}
function patch(bytes, name){
    var reader=new Reader(bytes), node=new Node();reader.accept(node,0);
    var calls=0,widthReads=0;
    for each(var method in node.methods.toArray()){
        if(name==='e.class'){
            if(method.name!=='a'||method.desc!==descriptor)continue;
            var wide=new Method(O.ACC_PUBLIC|O.ACC_STATIC,'drawWideItem',descriptor,null,null);
            method.accept(wide);
            var positions=0;
            for each(var q in wide.instructions.toArray()){
                if(q.getOpcode()===O.GETSTATIC&&q.owner==='e'&&q.name==='a'){
                    wide.instructions.set(q,new Num(O.BIPUSH,width));widthReads++;
                }
                if(q.getOpcode()===O.ILOAD&&q.var===4&&++positions===2){
                    var shift=new List(); shift.add(new Insn(O.ICONST_0+inset));shift.add(new Insn(O.IADD));
                    wide.instructions.insert(q,shift);
                }
            }
            if(positions!==2||widthReads!==2)throw 'Unexpected renderer';
            node.methods.add(wide);calls++;
            continue;
        }
        var instructions=method.instructions.toArray(), itemRow=false;
        for each(var q in instructions){
            if(q.getOpcode()===O.INVOKESTATIC&&q.owner==='e'&&q.name==='a'&&q.desc===descriptor){
                q.name='drawWideItem';calls++;itemRow=true;
            }
            if(itemRow&&q.getOpcode()===O.GETSTATIC&&q.owner==='e'&&q.name==='a'&&q.desc==='I'){
                method.instructions.set(q,new Num(O.BIPUSH,width));widthReads++;
            }
            if(q.getOpcode()>=O.IRETURN&&q.getOpcode()<=O.RETURN&&calls<3)itemRow=false;
        }
    }
    stats[name]=[calls,widthReads];
    if(!calls||!widthReads)throw 'Missing patch sites '+name;
    var writer=new Writer(reader,Writer.COMPUTE_MAXS);node.accept(writer);return writer.toByteArray();
}
try{
    var entries=input.entries();
    while(entries.hasMoreElements()){
        var entry=entries.nextElement(), name=String(entry.getName()), bytes=bits(input.getInputStream(entry));
        if(name==='e.class'||name==='Main/h.class'||name==='Main/b.class')bytes=patch(bytes,name);
        if(name==='data/interface/item_types.png'||name==='data/interface/item_types_sel.png')bytes=widen(bytes,name);
        output.putNextEntry(new Entry(name));output.write(bytes);output.closeEntry();
    }
}finally{output.close();input.close();}
print(JSON.stringify(stats));
