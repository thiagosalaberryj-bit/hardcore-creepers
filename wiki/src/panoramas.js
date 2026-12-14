// Static pixel panoramas. Keep the book's daylight valley and frame the other
// locations around the central heading at both narrow and panoramic widths.
function paintBanner(canvas,page){
 if(page==='libro')return valleyScene(canvas,568,216)(10)
 const ctx=canvas.getContext('2d')
 const w=canvas.width=544,h=canvas.height=118
 let seed=535
 const rand=n=>{seed=seed*16807%2147483647;return Math.floor(n*seed/2147483647)}
 function box(x,y,a,b,c){
  ctx.fillStyle=c
  ctx.fillRect(Math.floor(x),Math.floor(y),a,b)
 }
 function sky(colors){
  colors.forEach((c,i)=>box(0,i*h/colors.length,w,Math.ceil(h/colors.length),c))
 }
 function glow(x,y,color){
  for(let i=4;i>0;i--)box(x-7*i,y-7*i,i*14,i*14,color+'22')
  box(x-5,y-5,10,10,color)
 }
 function ridge(base,amp,col,snow){
  for(let x=0;x<w;x+=3){
   const y=base-amp*Math.abs(Math.sin(x/48+base)+.37*Math.sin(x/13))+rand(4)
   box(x,y,3,h,col)
   if(snow&&y<base-amp*.88)box(x,y,3,4+rand(9),snow)
  }
 }
 function pine(x,y,n){
  box(x-2,y-n,4,n,'#302834')
  for(let j=1;j<=5;j++){
   const width=2+Math.round(j*n/28)
   box(x-width,y-n+j*n/8,width*2,Math.ceil(n/6),'#183437')
   box(x-width,y-n+j*n/8,width,Math.ceil(n/8),'#296250')
   box(x-width,y-n+j*n/8,width+3,3,'#badde5')
  }
 }
 function torch(x,y){
  box(x-1,0,2,y,'#282437')
  box(x-5,y,10,14,'#20192a')
  box(x-3,y+2,6,9,'#ef842d')
  box(x-2,y+3,4,6,'#fff4a9')
  box(x-12,y-4,24,22,'#ffd56f24')
 }
 if(page==='dias'){
  sky(['#654990','#a16ba9','#ea8893','#ffaf73','#ffd28c','#fff4bc'])
  glow(108,51,'#fff9bd')
  for(let i=0;i<30;i++)box(rand(w),rand(56),10+rand(50),2+rand(3),'#ffe3af60')
  ridge(90,23,'#ab6178')
  ridge(107,36,'#70476a')
  for(let x=0;x<w;x+=4){
   const y=97-22*Math.cos(x/84)+rand(4)
   box(x,y,4,60,'#432e4e')
   box(x,y,4,4,'#ed9850')
   if(rand(3)===0)box(x,y-4,2,6,'#ffbe65')
  }
  for(const x of [30,59,438,470,514]){
   const y=65+rand(15)
   box(x,y-19,5,48,'#38294b')
   box(x-16,y-27,38,18,'#632653')
   box(x-10,y-33,25,9,'#9a4053')
   box(x-16,y-27,9,4,'#da624d')
  }
 }else if(page==='instalar'){
  sky(['#2d72c5','#488fe0','#68b6ed','#8ed6f9','#d9f3ff'])
  for(let i=0;i<20;i++)box(rand(w),rand(60),30+rand(40),3+rand(5),'#d0f2ff9c')
  ridge(93,40,'#637ea2','#d6f0ff')
  ridge(105,34,'#3c5771','#93bddc')
  ridge(117,16,'#82a8ba','#e7fcff')
  for(let x=0;x<w;x+=13)if(Math.abs(x-w/2)>106)pine(x,102+rand(12),35+rand(59))
 }else if(page==='config'){
  sky(['#141223','#25223b','#39304d','#524062'])
  for(let x=0;x<w;x+=10){
   const n=9+rand(38)
   box(x,0,10,n,'#1d192d')
   box(x,h-n,10,n,'#3e3454')
   box(x,h-n,10,3,'#645077')
   if(rand(4)===0)box(x,h-n+8,3,4,'#bf7ae3')
  }
  for(const x of [20,147,390,517]){
   box(x,0,13,h,'#291d26')
   box(x+2,0,4,h,'#694432')
   box(x-5,21,23,8,'#573a33')
  }
  box(0,11,w,11,'#392329')
  box(0,14,w,5,'#694734')
  for(const x of [60,118,429,490])torch(x,36+rand(26))
  for(const x of [77,448])for(let i=0;i<7;i++){
   const a=x+rand(32),b=58+rand(39)
   box(a,b,8,62,'#7c43c3');box(a,b,3,43,'#c483ff');box(a+2,b-4,4,5,'#ecd7ff')
  }
 }else{
  sky(['#1c3150','#446592','#7aa39f'])
  for(let i=0;i<100;i++)box(rand(w),rand(83),2,2,'#fffce09a')
  glow(400,46,'#fff1ae')
  ridge(103,29,'#27405a')
  for(const x of [19,104,420,505]){
   const y=x===19||x===505?26:44
   for(let j=0;j<12;j++){
    box(x-7+j*5,y-22+Math.floor(j/3)*2,5,4,'#e6aa40')
    box(x-7+j*5,y-18+Math.floor(j/3)*2,5,31,'#a42833')
   }
   box(x,y,42,106,'#373248')
   for(let j=0;j<10;j++){
    box(x+2,y+j*7+1,38,6,j%2?'#605574':'#50475e')
    box(x+9+j%2*16,y+j*7,2,7,'#373248')
   }
   for(let i=0;i<4;i++)box(x+i*12,y-7,7,9,'#827791')
   box(x+15,y+9,11,18,'#292335')
   box(x+17,y+11,7,14,'#ffce61')
   box(x+19,y+13,3,10,'#fff7b4')
  }
  for(let i=0;i<45;i++)box(rand(w),84+rand(23),25,36,'#182a39')
 }
}
