package dev.lune.cursor;

import com.intellij.openapi.editor.*;
import com.intellij.openapi.ui.AbstractPainter;
import com.intellij.openapi.editor.impl.EditorImpl;
import com.intellij.openapi.wm.impl.IdeGlassPaneImpl;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.event.*;
import java.text.AttributedString;
import java.util.Map;

/** Real IDEA editor/painter; only window visibility and focus are supplied by a headless fixture. */
final class SteadyCursorTest {
  static void run(Editor editor,Object session) {
    var content=editor.getContentComponent();
    var oldFocus=KeyboardFocusManager.getCurrentKeyboardFocusManager();
    var root=new JRootPane(){@Override public boolean isShowing(){return true;}};
    var caret=editor.getCaretModel().getPrimaryCaret();
    var original=caret.getVisualAttributes();
    var state=CursorSettings.getInstance().getState();
    boolean blink=editor.getSettings().isBlinkCaret();
    Component[] focusOwner={content};
    try {
      root.setContentPane(editor.getComponent());root.setSize(640,400);
      root.setGlassPane(new IdeGlassPaneImpl(root));
      root.getLayeredPane().addNotify();layout(root);
      KeyboardFocusManager.setCurrentKeyboardFocusManager(new DefaultKeyboardFocusManager(){
        @Override public Component getFocusOwner(){return focusOwner[0];}
      });
      CoreTest.check(content.isShowing() && content.isFocusOwner(),"fixture must provide visible focused content");
      checkEffects(editor,session);
      checkVimColorInheritance(editor,session);
      call(session,"synchronize");
      CoreTest.check(Boolean.TRUE.equals(call(session,"canAnimate")),"fixture must attach actual glass painter");
      AbstractPainter painter=IdeaSmokeTest.field(session,"painter");
      BufferedImage idle=paint(painter,content);
      CoreTest.check(hasInk(idle),"steady cursor must remain visible while idle before the first move");
      CoreTest.check(caret.getVisualAttributes()!=original,"steady mode must hide the native blinking caret at rest");
      javax.swing.Timer timer=IdeaSmokeTest.field(session,"timer");
      CoreTest.check(!timer.isRunning(),"steady idle cursor must not need an animation timer");
      caret.moveToOffset(4);call(session,"synchronize");
      CoreTest.check(timer.isRunning(),"movement must still animate");
      Map<?,?> tracks=IdeaSmokeTest.field(session,"tracks");
      Object track=tracks.get(caret);Motion motion=IdeaSmokeTest.field(track,"motion");
      for(int i=0;i<240 && motion.active();i++)motion.step(1.0/120);
      BufferedImage before=paint(painter,content);
      call(session,"frame");
      CoreTest.check(!timer.isRunning(),"settled animation must stop ticking");
      CoreTest.check(caret.getVisualAttributes()!=original,"settling must not restore brighter blinking native caret");
      BufferedImage after=paint(painter,content);
      samePixels(before,after,"settling must not change cursor color or visibility");
      CoreTest.check(hasInk(after),"settled overlay must remain visible");
      for(int i=0;i<3;i++)samePixels(after,paint(painter,content),"idle repaints must not blink or fade");
      CoreTest.check(painter.needsRepaint(),"steady cursor must participate in ordinary repaints after its timer stops");
      caret.moveToOffset(0);
      paint(painter,content); // IDEA can queue a repaint before our invokeLater caret synchronization.
      CoreTest.check(motion.active(),"a repaint before synchronization must not snap away the movement animation");
      call(session,"synchronize");CoreTest.check(timer.isRunning(),"paint-first movement must start the timer");
      for(int i=0;i<240 && motion.active();i++)motion.step(1.0/120);
      call(session,"frame");

      // External theme/Vim changes must be reflected at rest, and preserved on restore.
      var external=new CaretVisualAttributes(Color.RED,CaretVisualAttributes.Weight.NORMAL,CaretVisualAttributes.Shape.BLOCK,1);
      caret.setVisualAttributes(external);
      paint(painter,content);
      for(int i=0;i<240 && motion.active();i++)motion.step(1.0/120);
      call(session,"frame");
      BufferedImage red=paint(painter,content);Motion.Rect r=motion.target();
      int pixel=red.getRGB((int)(r.x()+r.width()/2),(int)(r.y()+r.height()/2));
      CoreTest.check((pixel&0xffffff)==0xff0000 && (pixel>>>24)>0,"idle repaint must use external caret color");
      float fontSize=((EditorImpl)editor).getFontSize2D();
      try {
        ((EditorImpl)editor).setFontSize(fontSize*1.5f);paint(painter,content);
        CoreTest.check(motion.target().height()>r.height(),"idle cursor must follow font zoom without a caret move");
      } finally {((EditorImpl)editor).setFontSize(fontSize);}
      call(session,"reset");
      CoreTest.check(caret.getVisualAttributes()==external,"restore must preserve another plugin's attribute update");
      caret.setVisualAttributes(original);call(session,"synchronize");

      Caret second=editor.getCaretModel().addCaret(new VisualPosition(0,1),false);
      CoreTest.check(second!=null,"second caret fixture");
      var secondOriginal=second.getVisualAttributes();call(session,"synchronize");
      CoreTest.check(second.getVisualAttributes()!=secondOriginal,"secondary idle caret must also suppress native blinking");
      call(session,"reset");
      CoreTest.check(second.getVisualAttributes()==secondOriginal,"restore all carets");
      editor.getCaretModel().removeSecondaryCarets();call(session,"synchronize");

      focusOwner[0]=null;
      FocusListener focus=IdeaSmokeTest.field(session,"focus");focus.focusLost(new FocusEvent(content,FocusEvent.FOCUS_LOST));
      CoreTest.check(caret.getVisualAttributes()==original && !hasInk(paint(painter,content)),"focus loss must release the steady overlay");
      focusOwner[0]=content;focus.focusGained(new FocusEvent(content,FocusEvent.FOCUS_GAINED));call(session,"synchronize");
      CoreTest.check(hasInk(paint(painter,content)),"focus return must show steady cursor without typing");
      InputMethodListener ime=IdeaSmokeTest.field(session,"inputMethod");
      ime.inputMethodTextChanged(new InputMethodEvent(content,InputMethodEvent.INPUT_METHOD_TEXT_CHANGED,new AttributedString("中").getIterator(),0,null,null));
      CoreTest.check(caret.getVisualAttributes()==original && !hasInk(paint(painter,content)),"IME composition must use native caret");
      ime.inputMethodTextChanged(new InputMethodEvent(content,InputMethodEvent.INPUT_METHOD_TEXT_CHANGED,null,0,null,null));
      call(session,"synchronize");CoreTest.check(hasInk(paint(painter,content)),"IME completion restores steady mode");

      state.reduceMotion=true;call(session,"refresh");call(session,"synchronize");
      CoreTest.check(caret.getVisualAttributes()==original && !hasInk(paint(painter,content)),"reduced motion restores native rendering");
      state.reduceMotion=false;state.enabled=false;call(session,"refresh");call(session,"synchronize");
      CoreTest.check(caret.getVisualAttributes()==original && !hasInk(paint(painter,content)),"disabled plugin restores native rendering");
      state.enabled=true;state.steadyCursor=false;call(session,"refresh");call(session,"synchronize");
      CoreTest.check(caret.getVisualAttributes()==original && !hasInk(paint(painter,content)),"opt-out uses native idle caret");
      caret.moveToOffset(1);call(session,"synchronize");
      Map<?,?> legacyTracks=IdeaSmokeTest.field(session,"tracks");
      Motion legacyMotion=IdeaSmokeTest.field(legacyTracks.get(caret),"motion");
      for(int i=0;i<240 && legacyMotion.active();i++)legacyMotion.step(1.0/120);
      call(session,"frame");
      CoreTest.check(caret.getVisualAttributes()==original && !hasInk(paint(painter,content)),"opt-out restores native after animation");
      CoreTest.check(editor.getSettings().isBlinkCaret()==blink,"plugin must never change editor blink preferences");
      state.steadyCursor=true;
      call(session,"reset");
      CoreTest.check(caret.getVisualAttributes()==original,"reset must restore original native caret");
      System.out.println("PASS steady cursor: identical settled pixels, no idle timer, theme/zoom, multi-caret, focus/IME, disable/reduce/opt-out, native restoration");
    } finally {
      state.enabled=true;state.reduceMotion=false;state.steadyCursor=true;
      call(session,"reset");caret.setVisualAttributes(original);
      KeyboardFocusManager.setCurrentKeyboardFocusManager(oldFocus);
      root.getLayeredPane().removeNotify();root.setContentPane(new JPanel());
    }
  }
  private static void checkEffects(Editor editor,Object session) {
    var state=CursorSettings.getInstance().getState();var caret=editor.getCaretModel().getPrimaryCaret();
    String previous=state.vfx;double density=state.particleDensity;boolean steady=state.steadyCursor,typing=state.animateTyping;
    AbstractPainter painter=IdeaSmokeTest.field(session,"painter");
    try {
      state.particleDensity=10;state.steadyCursor=false;
      for(String mode:Vfx.MODES){
        state.vfx=mode;caret.moveToOffset(0);call(session,"refresh");call(session,"synchronize");
        Vfx effects=IdeaSmokeTest.field(session,"effects");CoreTest.check(!effects.active(),"first observation must not emit");
        caret.moveToOffset(4);call(session,"synchronize");
        Map<?,?> tracks=IdeaSmokeTest.field(session,"tracks");Motion motion=IdeaSmokeTest.field(tracks.get(caret),"motion");
        for(int i=0;i<240 && motion.active();i++)motion.step(1.0/120);
        effects.step(.05);call(session,"frame");javax.swing.Timer timer=IdeaSmokeTest.field(session,"timer");
        CoreTest.check(effects.active() && timer.isRunning(),"tail must outlive spring: "+mode);
        CoreTest.check(hasInk(paint(painter,editor.getContentComponent())),"tail must actually paint: "+mode);
        effects.step(2);call(session,"frame");
        CoreTest.check(!timer.isRunning() && !hasInk(paint(painter,editor.getContentComponent())),"expired tail stops timer and clears pixels");
        caret.moveToOffset(0);call(session,"synchronize");CoreTest.check(effects.active(),"another movement restarts effects");
        call(session,"reset");CoreTest.check(!effects.active(),"reset releases particles");
      }
      state.vfx="railgun";state.steadyCursor=true;caret.moveToOffset(0);call(session,"refresh");call(session,"synchronize");
      caret.moveToOffset(4);paint(painter,editor.getContentComponent());
      Vfx effects=IdeaSmokeTest.field(session,"effects");int count=effects.shapes().size();
      call(session,"synchronize");CoreTest.check(count>0 && effects.shapes().size()==count,"paint-before-event must emit exactly once");
      state.reduceMotion=true;call(session,"synchronize");CoreTest.check(!effects.active(),"reduced motion clears active tails");state.reduceMotion=false;
      state.vfx="ripple";state.animateTyping=false;call(session,"refresh");call(session,"synchronize");
      call(session,"reset");var attributes=caret.getVisualAttributes();
      caret.setVisualAttributes(new CaretVisualAttributes(Color.RED,CaretVisualAttributes.Weight.NORMAL,CaretVisualAttributes.Shape.BAR,.1f));
      call(session,"synchronize");
      caret.setVisualAttributes(new CaretVisualAttributes(Color.RED,CaretVisualAttributes.Weight.NORMAL,CaretVisualAttributes.Shape.BLOCK,1));
      call(session,"synchronize");effects=IdeaSmokeTest.field(session,"effects");
      CoreTest.check(effects.active(),"Vim shape change must highlight even with typing animation disabled");
      call(session,"reset");caret.setVisualAttributes(attributes);state.animateTyping=true;
      System.out.println("PASS six VFX: real editor paint, tails outlive spring, idle timer stops, reset/reduced motion, paint-before-event emits once");
    } finally {state.vfx=previous;state.particleDensity=density;state.steadyCursor=steady;state.animateTyping=typing;call(session,"refresh");caret.moveToOffset(0);}
  }
  private static void checkVimColorInheritance(Editor editor,Object session) {
    Caret caret=editor.getCaretModel().getPrimaryCaret();
    var original=caret.getVisualAttributes();var state=CursorSettings.getInstance().getState();
    boolean movingBlock=state.movingBlock;state.movingBlock=false;
    AbstractPainter painter=IdeaSmokeTest.field(session,"painter");
    try {
      for(Color color:new Color[]{null,Color.CYAN}) {
        call(session,"reset");
        caret.setVisualAttributes(new CaretVisualAttributes(color,CaretVisualAttributes.Weight.NORMAL,CaretVisualAttributes.Shape.BLOCK,1));
        call(session,"synchronize");
        for(var shape:new CaretVisualAttributes.Shape[]{CaretVisualAttributes.Shape.BAR,CaretVisualAttributes.Shape.BLOCK,CaretVisualAttributes.Shape.UNDERSCORE}) {
          // IdeaVim 2.34.0 getVisualAttributesForCaret preserves the current color when
          // its per-mode guicursor attributes have no explicit color. Reproduce that boundary.
          var next=new CaretVisualAttributes(caret.getVisualAttributes().getColor(),CaretVisualAttributes.Weight.NORMAL,shape,.25f);
          caret.setVisualAttributes(next);call(session,"synchronize");
          Map<?,?> tracks=IdeaSmokeTest.field(session,"tracks");
          Motion motion=IdeaSmokeTest.field(tracks.get(caret),"motion");
          for(int i=0;i<240 && motion.active();i++)motion.step(1.0/120);
          call(session,"frame");
          CoreTest.check(hasInk(paint(painter,editor.getContentComponent())),"IdeaVim color-preserving mode switch must not make the cursor invisible: "+shape);
          call(session,"reset");
          CoreTest.check(java.util.Objects.equals(caret.getVisualAttributes().getColor(),color),"mode restoration must preserve theme/custom color, not injected transparency");
          CoreTest.check(caret.getVisualAttributes().getShape()==shape,"mode restoration must preserve the latest Vim shape");
          call(session,"synchronize");
        }
      }
      System.out.println("PASS IdeaVim color inheritance: normal/insert/replace shapes remain visible and restore theme/custom colors");
    } finally {call(session,"reset");caret.setVisualAttributes(original);state.movingBlock=movingBlock;}
  }
  private static void layout(Container c) {c.doLayout();for(Component child:c.getComponents())if(child instanceof Container nested)layout(nested);}
  private static BufferedImage paint(AbstractPainter painter,JComponent content) {
    var img=new BufferedImage(640,400,BufferedImage.TYPE_INT_ARGB);
    var g=img.createGraphics();try {painter.executePaint(content,g);} finally {g.dispose();}return img;
  }
  private static boolean hasInk(BufferedImage img) {
    for(int y=0;y<img.getHeight();y++)for(int x=0;x<img.getWidth();x++)if((img.getRGB(x,y)>>>24)!=0)return true;
    return false;
  }
  private static void samePixels(BufferedImage a,BufferedImage b,String message) {
    for(int y=0;y<a.getHeight();y++)for(int x=0;x<a.getWidth();x++)CoreTest.check(a.getRGB(x,y)==b.getRGB(x,y),message);
  }
  static Object call(Object session,String name) {
    try {var m=session.getClass().getDeclaredMethod(name);m.setAccessible(true);return m.invoke(session);}
    catch(ReflectiveOperationException e){throw new AssertionError(e);}
  }
}
