package dev.lune.cursor;
import java.awt.Color;
import java.util.List;
import static dev.lune.cursor.CoreTest.*;

final class VfxTest {
  static Motion.Rect rect(double x){return new Motion.Rect(x,0,10,20);}
  static Vfx.Settings settings(String modes){return new Vfx.Settings(modes,200,.5,.2,1,10,0,0,256);}
  static void run(){
    test("railgun source geometry and independent tail lifetime",()->{
      Vfx v=new Vfx(settings("railgun"));v.move(1,rect(0),rect(40),10,20,Color.RED);
      var p=v.shapes();check(p.size()==2,"two particles");near(p.get(0).x(),25);near(p.get(0).y(),10);
      near(p.get(0).size(),2.5);near(p.get(0).stroke(),4);near(p.get(0).alpha(),100.0/255);
      v.step(.1);p=v.shapes();near(p.get(1).y(),12);near(p.get(1).size(),4);
      check(p.get(1).color().equals(Color.RED),"emitted color stays fixed");check(v.active(),"tail remains active");
      v.step(.5);check(!v.active(),"expired particles stop animation");
    });
    test("sub-cell emission, stationary updates and caret cleanup",()->{
      Vfx v=new Vfx(settings("railgun"));v.move(1,rect(0),rect(10),10,20,Color.RED);check(v.shapes().isEmpty(),"fraction retained");
      v.move(1,rect(10),rect(20),10,20,Color.RED);check(v.shapes().size()==1,"fraction emits later");
      v.move(1,rect(20),rect(20),10,20,Color.BLUE);check(v.shapes().size()==1,"no stationary emission");
      v.forget(1);check(!v.active(),"removed caret leaves no effects");
    });
    test("all highlight modes use original envelope and geometry",()->{
      for(String mode:List.of("sonicboom","ripple","wireframe")){
        Vfx v=new Vfx(settings(mode));v.move(1,rect(0),rect(40),10,20,Color.RED);v.step(.1);
        var s=v.shapes().get(0);near(s.x(),45);near(s.y(),10);near(s.size(),30);near(s.alpha(),150.0/255);
        check(s.square()==mode.equals("wireframe"),"highlight shape");near(s.stroke(),mode.equals("sonicboom")?0:4);
        v.step(.1);check(!v.active(),"highlight expires");
      }
    });
    test("torpedo backward trajectory and falling pixiedust",()->{
      for(String mode:List.of("torpedo","pixiedust")){
        Vfx v=new Vfx(settings(mode));v.move(1,rect(0),rect(100),10,20,Color.RED);
        var before=v.shapes().getLast();v.step(.01);var after=v.shapes().getLast();
        check(mode.equals("torpedo")?after.x()<before.x():after.y()>before.y(),"mode direction");
        if(mode.equals("pixiedust")){check(after.square(),"dust is square");near(after.size(),2);}
      }
    });
    test("combined multi-caret effects share one hard budget",()->{
      Vfx v=new Vfx(new Vfx.Settings("railgun,torpedo,pixiedust",200,.5,.2,100,10,1.5,1,12));
      for(int i=0;i<20;i++)v.move(i,rect(0),rect(1e7),10,20,Color.RED);
      check(v.shapes().size()==12,"bounded editor budget");v.clear();check(!v.active(),"reset clears tail");
    });
    test("invalid settings normalize and zero lifetime disables highlights",()->{
      Vfx v=new Vfx(new Vfx.Settings("bogus,railgun,ripple,railgun",200,Double.NaN,0,Double.POSITIVE_INFINITY,10,1.5,1,-1));
      v.move(1,rect(0),rect(40),10,20,Color.RED);check(!v.active(),"invalid inputs cannot allocate or animate");
    });
  }
}
