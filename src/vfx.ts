// Adapted from Neovide 0.16.2 cursor_vfx.rs (MIT). See THIRD_PARTY_NOTICES.md.
import type {Config, VfxMode} from './config.ts';
import type {Rect} from './motion.ts';
export interface EffectShape {
  kind:'oval'|'rect'; x:number; y:number; size:number; stroke:number; alpha:number; color:string;
}
interface Particle {owner:unknown;mode:VfxMode;x:number;y:number;vx:number;vy:number;rotation:number;life:number;width:number;height:number;color:string}
interface Highlight {owner:unknown;mode:VfxMode;x:number;y:number;height:number;age:number;color:string}
// Upstream PCG sequence; bounded emission keeps the integer work off the idle path.
class Random {
  state=0x853c49e6748fea9bn;
  next():number {
    const old=this.state;this.state=BigInt.asUintN(64,old*6364136223846793005n+BigInt.asUintN(64,(0xda3e39cb94b95bdbn<<1n)|1n));
    const x=Number(BigInt.asUintN(32,((old>>18n)^old)>>27n)),r=Number(old>>59n);
    return ((x>>>r)|(x<<((-r)&31)))>>>0;
  }
  unit():number{return this.next()/4294967296;}
  direction():[number,number]{const x=this.unit()*2-1,y=this.unit()*2-1,n=Math.hypot(x,y)||1;return [x/n,y/n];}
}
export class Vfx {
  private particles:Particle[]=[];
  private highlights:Highlight[]=[];
  private remainders=new Map<unknown,Map<VfxMode,number>>();
  private rng=new Map<VfxMode,Random>();
  readonly config:Config;
  constructor(config:Config){this.config=config;}
  get active():boolean{return this.particles.length>0||this.highlights.length>0;}
  clear():void{this.particles=[];this.highlights=[];this.remainders.clear();}
  forget(owner:unknown):void{
    this.remainders.delete(owner);this.particles=this.particles.filter(p=>p.owner!==owner);this.highlights=this.highlights.filter(p=>p.owner!==owner);
  }
  translate(dx:number,dy:number):void{for(const p of [...this.particles,...this.highlights]){p.x+=dx;p.y+=dy;}}
  move(owner:unknown,from:Rect,to:Rect,width:number,height:number,color:string):void{
    const c=this.config;if(!c.vfx.length||c.vfxOpacity===0)return;
    if(from.x===to.x&&from.y===to.y&&from.width===to.width&&from.height===to.height)return;
    const px=from.x+from.width/2,py=from.y+from.height/2;
    const x=to.x+to.width/2,y=to.y+to.height/2,dx=x-px,dy=y-py,distance=Math.hypot(dx,dy);
    if(!Number.isFinite(distance)||width<=0||height<=0)return;
    let remainder=this.remainders.get(owner);if(!remainder){remainder=new Map();this.remainders.set(owner,remainder);}
    for(const mode of c.vfx){
      if(mode==='sonicboom'||mode==='ripple'||mode==='wireframe'){
        this.highlights=this.highlights.filter(p=>p.owner!==owner||p.mode!==mode);
        if(c.highlightLifetime>0){this.highlights.push({owner,mode,x,y,height,age:0,color});if(this.highlights.length>256)this.highlights.shift();}
        continue;
      }
      if(!distance||c.particleCount===0)continue;
      const amount=distance/height*c.particleDensity+(remainder.get(mode)??0),requested=Math.floor(amount);
      remainder.set(mode,amount-requested);
      // Sample the entire path when capped, never loop once per uncapped particle.
      const count=Math.min(requested,c.particleCount);
      let random=this.rng.get(mode);if(!random){random=new Random();this.rng.set(mode,random);}
      for(let i=0;i<count;i++){
        const t=(i+1)/count;
        let vx:number,vy:number,ox:number,oy:number,rotation:number;
        if(mode==='railgun'){
          const phase=t/Math.PI*c.particlePhase*(distance/height);
          vx=Math.sin(phase)*2*c.particleSpeed;vy=Math.cos(phase)*2*c.particleSpeed;
          ox=px+dx*t;oy=py+dy*t;rotation=Math.PI*c.particleCurl;
        }else{
          const [rx,ry]=random.direction();
          if(mode==='torpedo'){const ux=rx-dx/distance*1.5,uy=ry-dy/distance*1.5,n=Math.hypot(ux,uy)||1;vx=ux/n*c.particleSpeed;vy=uy/n*c.particleSpeed;}
          else {vx=rx*.5*3*c.particleSpeed;vy=(.4+Math.abs(ry))*3*c.particleSpeed;}
          const q=random.unit();ox=px+dx*q;oy=py+dy*q+height*.5;
          rotation=(random.unit()-.5)*Math.PI/2*c.particleCurl;
        }
        this.particles.push({owner,mode,x:ox,y:oy,vx,vy,rotation,life:t*c.particleLifetime,width,height,color});
      }
      if(this.particles.length>c.particleCount)this.particles.splice(0,this.particles.length-c.particleCount);
    }
  }
  step(dt:number):boolean{
    if(!Number.isFinite(dt)||dt<0)return this.active;
    this.particles=this.particles.filter(p=>{
      p.life-=dt;if(p.life<=0)return false;
      p.x+=p.vx*dt;p.y+=p.vy*dt;
      const sin=Math.sin(dt*p.rotation),cos=Math.cos(dt*p.rotation),vx=p.vx;
      p.vx=vx*cos-p.vy*sin;p.vy=vx*sin+p.vy*cos;return true;
    });
    this.highlights=this.highlights.filter(p=>{p.age+=dt;return p.age<this.config.highlightLifetime;});
    return this.active;
  }
  shapes():EffectShape[]{
    const c=this.config;
    return [
      ...this.particles.map(p=>{const life=p.life/c.particleLifetime,dust=p.mode==='pixiedust';return {
        kind:dust?'rect' as const:'oval' as const,x:p.x,y:p.y,size:p.width*(dust?.2:.5*life),stroke:dust?0:p.height*.2,
        alpha:life*c.vfxOpacity/255,color:p.color,
      };}),
      ...this.highlights.map(p=>{const t=p.age/c.highlightLifetime;return {
        kind:p.mode==='wireframe'?'rect' as const:'oval' as const,x:p.x,y:p.y,size:t*3*p.height,
        stroke:p.mode==='sonicboom'?0:p.height*.2,alpha:(1-t*t)*c.vfxOpacity/255,color:p.color,
      };}),
    ];
  }
}
