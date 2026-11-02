package dev.lune.cursor;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.Storage;

@com.intellij.openapi.components.State(name="NeovideCursor", storages=@Storage("neovide-cursor.xml"))
public final class CursorSettings implements PersistentStateComponent<CursorSettings.State> {
  public static final class State {
    public boolean enabled=true;
    public boolean animateTyping=true;
    public boolean reduceMotion=false;
    public boolean movingBlock=false;
    public boolean steadyCursor=true;
    public double animationLength=.15;
    public double shortAnimationLength=.04;
    public double trailSize=1;
    public String vfx="";
    public double vfxOpacity=200, particleLifetime=.5, highlightLifetime=.2;
    public double particleDensity=.7, particleSpeed=10, particlePhase=1.5, particleCurl=1;
    public int particleCount=256;
    public Vfx.Settings effects(){return new Vfx.Settings(vfx,vfxOpacity,particleLifetime,highlightLifetime,particleDensity,particleSpeed,particlePhase,particleCurl,particleCount);}
    public MotionSettings motion() { return new MotionSettings(animationLength,shortAnimationLength,trailSize,animateTyping); }
  }
  private State state=new State();
  public static CursorSettings getInstance() {return ApplicationManager.getApplication().getService(CursorSettings.class);}
  @Override public State getState() {return state;}
  @Override public void loadState(State value) {
    MotionSettings m=value.motion();value.animationLength=m.duration();value.shortAnimationLength=m.shortDuration();value.trailSize=m.trail();
    var f=value.effects();value.vfx=f.modes();value.vfxOpacity=f.opacity();value.particleLifetime=f.lifetime();
    value.highlightLifetime=f.highlightLifetime();value.particleDensity=f.density();value.particleSpeed=f.speed();
    value.particlePhase=f.phase();value.particleCurl=f.curl();value.particleCount=f.limit();
    state=value;
  }
}
