var shield = readContent(arguments[2]).particleShield;
var A='jdk.internal.org.objectweb.asm.';
var O=Java.type(A+'Opcodes'), R=Java.type(A+'ClassReader'), W=Java.type(A+'ClassWriter'), N=Java.type(A+'tree.ClassNode');
var Insn=Java.type(A+'tree.InsnNode'), IntInsn=Java.type(A+'tree.IntInsnNode'), Label=Java.type(A+'Label');
var Files=Java.type('java.nio.file.Files'), Paths=Java.type('java.nio.file.Paths');
var Zip=Java.type('java.util.zip.ZipFile'), jar=new Zip(arguments[0]), output=Paths.get(arguments[1]);
function store(name, bytes){var p=output.resolve(name);Files.createDirectories(p.getParent());Files.write(p,bytes);}
var names=0;
var es=jar.entries();
while(es.hasMoreElements()){
 var e=es.nextElement();if(!e.getName().endsWith('.class'))continue;
 var input=jar.getInputStream(e), reader=new R(input), node=new N();
 reader.accept(node,0);input.close();
 var edits=0;
 for each(var m in node.methods){
  var list=m.instructions, code=list.toArray();
  for(var j=0;j<code.length;j++){
   var i=code[j];
   if(i.getOpcode()===O.SIPUSH && i.operand===176 &&
      (node.name==='av' && m.desc==='()[Lv;' || node.name==='bl' && m.name==='i' && m.desc==='()V')){
     i.operand=177;edits++;
   }
   if(node.name==='ab' && i.getOpcode()===O.ARRAYLENGTH && j>0 && j+1<code.length){
     var f=code[j-1], jump=code[j+1].getOpcode();
     if(f.getOpcode()===O.GETSTATIC && f.owner==='bl' && ((f.desc==='[I'&&(f.name==='a'||f.name==='b'))||(f.desc==='[B'&&(f.name==='b'||f.name==='c'))) &&
        jump>=O.IF_ICMPEQ && jump<=O.IF_ICMPLE){
         list.insertBefore(i,new Insn(O.POP));list.set(i,new IntInsn(O.SIPUSH,176));edits++;
     }
   }
   if(i.owner==='co' && i.name==='a' && i.desc==='(I)Ljava/lang/String;' && j>1 && code[j-1].getOpcode()===O.IADD){
     for(var k=j-2;k>=0&&k>=j-15;k--){
       var p=code[k];
       if(p.getOpcode()===O.SIPUSH && p.operand===569){i.name='particleItemName';edits++;names++;break;}
       if(p.owner==='co'||p.getOpcode()===O.IADD||p.getOpcode()===O.INVOKESTATIC&&p.owner==='q')break;
     }
   }
  }
 }
 if(node.name==='av' && edits!==2 || node.name==='bl' && edits!==4 || node.name==='ab' && edits!==8)
      throw 'Unexpected array sites: '+node.name+' '+edits;
 if(edits===0 && node.name!=='co')continue;
 var writer=new W(reader,W.COMPUTE_MAXS);node.accept(writer);
 if(node.name==='co'){
  var m=writer.visitMethod(O.ACC_PUBLIC,'particleItemName','(I)Ljava/lang/String;',null,null);
  var vanilla=new Label();
  m.visitCode();m.visitVarInsn(O.ILOAD,1);m.visitIntInsn(O.SIPUSH,745);m.visitJumpInsn(O.IF_ICMPNE,vanilla);
  m.visitLdcInsn(shield.name); m.visitInsn(O.ARETURN);
  m.visitLabel(vanilla);m.visitVarInsn(O.ALOAD,0);m.visitVarInsn(O.ILOAD,1);
  m.visitMethodInsn(O.INVOKEVIRTUAL,'co','a','(I)Ljava/lang/String;',false);
  m.visitInsn(O.ARETURN);m.visitMaxs(0,0);m.visitEnd();
 }
 writer.visitEnd();store(e.getName(),writer.toByteArray());print(node.name+' '+edits);
}
if(names<15)throw 'Missing item-name sites: '+names;
var Bytes=Java.type('java.io.ByteArrayOutputStream'), DOut=Java.type('java.io.DataOutputStream'), DIn=Java.type('java.io.DataInputStream');
var buf=new Bytes(), data=new DOut(buf);
var entries=new DIn(jar.getInputStream(jar.getEntry('data/txt/items.bin')));
function readArr(){var n=entries.readInt(), values=[];if(n<0||n>1000)throw 'Invalid item record';for(var j=0;j<n;j++)values.push(entries.readInt());return values;}
function writeArr(values){data.writeInt(values.length);for each(var v in values)data.writeInt(v);}
var attrs=null;
for(var index=0;index<176;index++){
 for(var part=0;part<3;part++){var values=readArr();writeArr(values);if(index===54&&part===2)attrs=values;}
}
if(entries.read()!==-1 || attrs===null)throw 'Unexpected base items table';
entries.close();
print('Base shield attributes: '+attrs);
var defs={0:176,3:shield.techLevel,4:19,5:21,6:0,7:shield.minPrice,8:shield.maxPrice,16:shield.capacity,17:shield.rechargeMs};
var fields=[];
for(var i=0;i<attrs.length;i+=2){
 var key=attrs[i];
 if(key===52||key===36)continue;
 fields.push(key);fields.push(Object.prototype.hasOwnProperty.call(defs,key)?defs[key]:attrs[i+1]);delete defs[key];
}
Object.keys(defs).forEach(function(key){fields.push(Number(key));fields.push(defs[key]);});
writeArr([]);writeArr([]);writeArr(fields);
data.flush();store('data/txt/items.bin',buf.toByteArray());
var ImageIO=Java.type('javax.imageio.ImageIO'), Buffered=Java.type('java.awt.image.BufferedImage');
var fog=jar.getInputStream(jar.getEntry('data/interface/items.png')), raw=new Bytes();var chunk=new (Java.type('byte[]'))(8192), n;
while((n=fog.read(chunk))!==-1)raw.write(chunk,0,n);
fog.close();jar.close();
function swap(bytes){var n=bytes.length,k=n<100?10+n%10:n<200?50+n%20:n<300?80+n%20:100+n%50;for(var i=0;i<k;i++){var j=n-1-i,tmp=bytes[i];bytes[i]=bytes[j];bytes[j]=tmp;}return bytes;}
var atlas=ImageIO.read(new (Java.type('java.io.ByteArrayInputStream'))(swap(raw.toByteArray())));
if(atlas===null||atlas.getHeight()!==15 || atlas.getWidth()<31*176)throw 'Unexpected icon atlas';
print('Atlas '+atlas.getWidth()+'x'+atlas.getHeight());
var out=new Buffered(Math.max(atlas.getWidth(),31*177),15,Buffered.TYPE_INT_ARGB);
var graphics=out.createGraphics();graphics.drawImage(atlas,0,0,null);graphics.dispose();
var offset=31*176;
for(var x=0;x<31;x++)for(var y=0;y<15;y++){
 var cx=x-15,cy=y-7,r=Math.sqrt(cx*cx/121+cy*cy/42.25),p=0;
 if(r<0.84)p=0xff102c46;
 else if(r<=1.08)p=cy<1?0xff72f0fe:0xff29a9ce;
 if(Math.abs(cx)+Math.abs(cy)*1.7<=4.5)p=Math.abs(cx)+Math.abs(cy)<2.1?0xfff5ffff:0xff81ddfd;
 if((x===6&&y===4)||(x===23&&y===4)||(x===23&&y===11))p=0xffedffff;
 out.setRGB(offset+x,y,p|0);
}
var png=new Bytes();ImageIO.write(out,'png',png);store('data/interface/items.png',swap(png.toByteArray()));
