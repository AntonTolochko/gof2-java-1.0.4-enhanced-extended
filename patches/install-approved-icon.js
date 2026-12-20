var z=new (Java.type('java.util.zip.ZipFile'))(arguments[0]);
var s=z.getInputStream(z.getEntry('data/interface/items.png'));
var Bytes=Java.type('java.io.ByteArrayOutputStream'), r=new Bytes(), chunk=new (Java.type('byte[]'))(8192), n;
while((n=s.read(chunk))!==-1)r.write(chunk,0,n);
s.close();z.close();
function swap(b){var k=100+b.length%50;for(var i=0;i<k;i++){var j=b.length-1-i,x=b[i];b[i]=b[j];b[j]=x;}return b;}
var IO=Java.type('javax.imageio.ImageIO'), atlas=IO.read(new (Java.type('java.io.ByteArrayInputStream'))(swap(r.toByteArray())));
if(atlas.getWidth()!==31*177 || atlas.getHeight()!==15)throw 'Unexpected item atlas';
var offset=31*176;
var approved=IO.read(new (Java.type('java.io.File'))(arguments[2]));
if(approved.getWidth()!==31||approved.getHeight()!==15||!approved.getColorModel().hasAlpha())throw 'Unexpected sprite format';
for(var y=0;y<15;y++)for(var x=0;x<31;x++)atlas.setRGB(offset+x,y,approved.getRGB(x,y));
var out=new Bytes();IO.write(atlas,'png',out);
Java.type('java.nio.file.Files').write(Java.type('java.nio.file.Paths').get(arguments[1]),swap(out.toByteArray()));

