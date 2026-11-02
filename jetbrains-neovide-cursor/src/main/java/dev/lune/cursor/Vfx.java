// Adapted from Neovide 0.16.2 cursor_vfx.rs (MIT). See THIRD_PARTY_NOTICES.md.
package dev.lune.cursor;

import java.awt.Color;
import java.util.*;
import java.util.List;

final class Vfx {
  static final List<String> MODES=List.of("railgun","torpedo","pixiedust","sonicboom","ripple","wireframe");
  record Settings(String modes,double opacity,double lifetime,double highlightLifetime,double density,
                  double speed,double phase,double curl,int limit) {
    Settings {
      modes=String.join(",",Arrays.stream((modes==null?"":modes).split(",")).map(String::trim).filter(MODES::contains).distinct().toList());
      opacity=bound(opacity,200,0,255);lifetime=bound(lifetime,.5,.05,2);highlightLifetime=bound(highlightLifetime,.2,0,2);
      density=bound(density,.7,0,100);speed=bound(speed,10,0,200);phase=bound(phase,1.5,0,20);curl=bound(curl,1,0,20);
      limit=Math.max(0,Math.min(256,limit));
    }
    private static double bound(double v,double fallback,double low,double high){return Double.isFinite(v)?Math.max(low,Math.min(high,v)):fallback;}
  }
  record Shape(boolean square,double x,double y,double size,double stroke,double alpha,Color color) {}
  private static final class Particle {
    Object owner;String mode;double x,y,vx,vy,rotation,life,width,height;Color color;
  }
  private static final class Highlight {
    Object owner;String mode;double x,y,height,age;Color color;
  }
  private static final class Random {
    long state=0x853c49e6748fea9bL;
    double unit(){
      long old=state;state=old*6364136223846793005L+((0xda3e39cb94b95bdbL<<1)|1);
      int x=(int)(((old>>>18)^old)>>>27),r=(int)(old>>>59);
      return Integer.toUnsignedLong(Integer.rotateRight(x,r))/4294967296.0;
    }
    double[] direction(){double x=unit()*2-1,y=unit()*2-1,n=Math.hypot(x,y);if(n==0)n=1;return new double[]{x/n,y/n};}
  }
  private final Settings settings;
  private final List<String> modes;
  private final List<Particle> particles=new ArrayList<>();
  private final List<Highlight> highlights=new ArrayList<>();
  private final Map<Object,Map<String,Double>> remainders=new HashMap<>();
  private final Map<String,Random> rng=new HashMap<>();
  Vfx(Settings settings){this.settings=settings;modes=List.of(settings.modes().split(","));}
  boolean active(){return !particles.isEmpty()||!highlights.isEmpty();}
  void clear(){particles.clear();highlights.clear();remainders.clear();}
  void forget(Object owner){remainders.remove(owner);particles.removeIf(p->Objects.equals(p.owner,owner));highlights.removeIf(p->Objects.equals(p.owner,owner));}
  void move(Object owner,Motion.Rect from,Motion.Rect to,double width,double height,Color color){
    var c=settings;if(c.modes().isEmpty()||c.opacity()==0||from.equals(to))return;
    double px=from.x()+from.width()/2,py=from.y()+from.height()/2;
    double x=to.x()+to.width()/2,y=to.y()+to.height()/2,dx=x-px,dy=y-py,distance=Math.hypot(dx,dy);
    if(!Double.isFinite(distance)||width<=0||height<=0)return;
    var remainder=remainders.computeIfAbsent(owner,k->new HashMap<>());
    for(String mode:modes){
      if(List.of("sonicboom","ripple","wireframe").contains(mode)){
        highlights.removeIf(p->Objects.equals(p.owner,owner)&&p.mode.equals(mode));
        if(c.highlightLifetime()>0){
          Highlight p=new Highlight();p.owner=owner;p.mode=mode;p.x=x;p.y=y;p.height=height;p.color=color;highlights.add(p);
          if(highlights.size()>256)highlights.removeFirst();
        }
        continue;
      }
      if(distance==0||c.limit()==0)continue;
      double amount=distance/height*c.density()+remainder.getOrDefault(mode,0.0),requested=Math.floor(amount);
      remainder.put(mode,amount-requested);int count=(int)Math.min(requested,c.limit());
      Random random=rng.computeIfAbsent(mode,k->new Random());
      for(int i=0;i<count;i++){
        double t=(double)(i+1)/count;Particle p=new Particle();p.owner=owner;p.mode=mode;p.width=width;p.height=height;p.color=color;p.life=t*c.lifetime();
        if(mode.equals("railgun")){
          double phase=t/Math.PI*c.phase()*(distance/height);
          p.vx=Math.sin(phase)*2*c.speed();p.vy=Math.cos(phase)*2*c.speed();p.x=px+dx*t;p.y=py+dy*t;p.rotation=Math.PI*c.curl();
        }else{
          double[] r=random.direction();
          if(mode.equals("torpedo")){
            double ux=r[0]-dx/distance*1.5,uy=r[1]-dy/distance*1.5,n=Math.hypot(ux,uy);if(n==0)n=1;
            p.vx=ux/n*c.speed();p.vy=uy/n*c.speed();
          }else{p.vx=r[0]*.5*3*c.speed();p.vy=(.4+Math.abs(r[1]))*3*c.speed();}
          double q=random.unit();p.x=px+dx*q;p.y=py+dy*q+height*.5;p.rotation=(random.unit()-.5)*Math.PI/2*c.curl();
        }
        particles.add(p);
      }
      if(particles.size()>c.limit())particles.subList(0,particles.size()-c.limit()).clear();
    }
  }
  boolean step(double dt){
    if(!Double.isFinite(dt)||dt<0)return active();
    particles.removeIf(p->{
      p.life-=dt;if(p.life<=0)return true;
      p.x+=p.vx*dt;p.y+=p.vy*dt;
      double sin=Math.sin(dt*p.rotation),cos=Math.cos(dt*p.rotation),vx=p.vx;
      p.vx=vx*cos-p.vy*sin;p.vy=vx*sin+p.vy*cos;return false;
    });
    highlights.removeIf(p->{p.age+=dt;return p.age>=settings.highlightLifetime();});return active();
  }
  List<Shape> shapes(){
    var c=settings;List<Shape> result=new ArrayList<>(particles.size()+highlights.size());
    for(Particle p:particles){double life=p.life/c.lifetime();boolean dust=p.mode.equals("pixiedust");
      result.add(new Shape(dust,p.x,p.y,p.width*(dust?.2:.5*life),dust?0:p.height*.2,life*c.opacity()/255,p.color));}
    for(Highlight p:highlights){double t=p.age/c.highlightLifetime();
      result.add(new Shape(p.mode.equals("wireframe"),p.x,p.y,t*3*p.height,p.mode.equals("sonicboom")?0:p.height*.2,(1-t*t)*c.opacity()/255,p.color));}
    return result;
  }
}
