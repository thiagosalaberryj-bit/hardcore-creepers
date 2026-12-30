// Same lens as the Singularidad explosion, drawn at twice the resolution for the sky.
const fs=require("node:fs"),zlib=require("node:zlib")
const {Canvas,n,chunk,blockDisk}=require("./singularidad.cjs")
const W=144,H=96,cols=16,rows=10
const pixels=Buffer.alloc((W*cols*4+1)*H*rows)
for(let f=0;f<cols*rows;f++){
  const canvas=new Canvas(W,H)
  blockDisk(canvas,f/(cols*rows),W/2,H/2,2)
  for(let j=0;j<H;j++)for(let i=0;i<W;i++){
    const rgb=canvas.buf.readUIntBE((j*W+i)*3,3)
    const row=Math.floor(f/cols)*H+j,col=f%cols*W+i
    if(rgb)pixels.writeUInt32BE(rgb*256+255,row*(W*cols*4+1)+1+col*4)
  }
}
const hdr=Buffer.concat([n(W*cols),n(H*rows),Buffer.from([8,6,0,0,0])])
fs.writeFileSync("src/main/resources/assets/hc5core/textures/environment/horizon.png",
  Buffer.concat([Buffer.from("89504e470d0a1a0a","hex"),chunk("IHDR",hdr),
    chunk("IDAT",zlib.deflateSync(pixels,{level:9})),chunk("IEND",Buffer.alloc(0))]))
