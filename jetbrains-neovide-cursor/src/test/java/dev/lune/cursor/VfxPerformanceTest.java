package dev.lune.cursor;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.management.ManagementFactory;
import java.util.*;
import java.util.List;

/** Production motion + effects + Java2D at 2x; excludes native editor and GPU compositing. */
public final class VfxPerformanceTest {
  static String measure(String modes,int count,int fps,int frames){
    var image=new BufferedImage(2400,1400,BufferedImage.TYPE_INT_ARGB);
    var g=image.createGraphics();g.scale(2,2);Rectangle clip=new Rectangle(0,0,1200,700);
    Vfx effects=new Vfx(new Vfx.Settings(modes,200,.5,.2,.7,10,1.5,1,256));
    Motion[] motions=new Motion[count];Motion.Rect[] previous=new Motion.Rect[count];
    for(int i=0;i<count;i++){motions[i]=new Motion(MotionSettings.defaults());previous[i]=new Motion.Rect(40,24+i*24,10,24);motions[i].snap(previous[i]);}
    var threads=(com.sun.management.ThreadMXBean)ManagementFactory.getThreadMXBean();
    threads.setThreadCpuTimeEnabled(true);threads.setThreadAllocatedMemoryEnabled(true);
    long id=Thread.currentThread().threadId(),allocated=threads.getThreadAllocatedBytes(id),cpu=threads.getCurrentThreadCpuTime();
    long[] samples=new long[frames];int maxShapes=0;
    for(int frame=0;frame<frames;frame++){
      long start=System.nanoTime();effects.step(1.0/fps);
      g.setComposite(AlphaComposite.Clear);g.fillRect(0,0,1200,700);g.setComposite(AlphaComposite.SrcOver);
      for(int i=0;i<count;i++){
        if(frame%(fps/60)==0){
          var next=new Motion.Rect(40+(frame/(fps/60)%2)*760+i*3,24+i*24,10,24);
          effects.move(i,previous[i],next,10,24,Color.CYAN);motions[i].retarget(next,10);previous[i]=next;
        }
        motions[i].step(1.0/fps);CursorPainter.paint(g,motions[i],Color.CYAN,clip,false);
      }
      CursorPainter.paintEffects(g,effects,clip);samples[frame]=System.nanoTime()-start;
      maxShapes=Math.max(maxShapes,effects.shapes().size());
    }
    double cpuMs=(threads.getCurrentThreadCpuTime()-cpu)/1e6/frames;
    long bytes=(threads.getThreadAllocatedBytes(id)-allocated)/frames;Arrays.sort(samples);g.dispose();image.flush();
    effects.step(2);CoreTest.check(!effects.active(),"effects must expire after benchmark");CoreTest.check(maxShapes<=316,"particle + highlight budget");
    return String.format(Locale.ROOT,"{\"modes\":\"%s\",\"carets\":%d,\"fps\":%d,\"p95FrameMs\":%.4f,\"cpuMsPerFrame\":%.4f,\"estimatedCoreCPUPercent\":%.2f,\"allocatedBytesPerFrame\":%d,\"maxShapes\":%d}",modes,count,fps,samples[(int)(frames*.95)]/1e6,cpuMs,cpuMs*fps/10,bytes,maxShapes);
  }
  public static void main(String[] args)throws Exception {
    measure(String.join(",",Vfx.MODES),20,120,300);
    List<String> rows=new ArrayList<>();List<String> modes=new ArrayList<>(List.of(""));modes.addAll(Vfx.MODES);modes.add(String.join(",",Vfx.MODES));
    for(String mode:modes)for(int count:new int[]{1,20})for(int repeat=0;repeat<2;repeat++)rows.add(measure(mode,count,60,300));
    rows.add(measure(String.join(",",Vfx.MODES),20,120,600));
    String result="{\"method\":\"Offscreen Java2D production motion and VFX at 1200x700 logical / 2x resolution. 60 moves/sec, default parameters, 256 particles/editor. Two repeats; CPU estimates exclude native editor, glass pane, GPU and window server. Allocation counts are transient, not retained heap.\",\"results\":["+String.join(",",rows)+"]}\n";
    java.nio.file.Files.writeString(java.nio.file.Path.of(args[0]),result);System.out.println(result);
  }
}
