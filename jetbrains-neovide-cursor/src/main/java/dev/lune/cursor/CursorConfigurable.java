package dev.lune.cursor;

import com.intellij.openapi.options.Configurable;
import javax.swing.*;
import java.awt.*;

public final class CursorConfigurable implements Configurable {
  private JPanel panel;
  private JCheckBox enabled,typing,reduce,block,steady;
  private JSpinner duration,shortDuration,trail;
  private final java.util.Map<String,JCheckBox> effects=new java.util.LinkedHashMap<>();
  private JSpinner opacity,lifetime,highlight,density,speed,phase,curl,limit;
  @Override public String getDisplayName() {return "Lune Glide";}
  @Override public JComponent createComponent() {
    panel=new JPanel(new GridBagLayout());
    enabled=new JCheckBox("Enable Lune Glide cursor animation / 启用光标动画");
    typing=new JCheckBox("Animate typing and short moves / 输入时启用短动画");
    reduce=new JCheckBox("Reduce motion (use native cursor) / 减少动态效果");
    block=new JCheckBox("Use a block for animation / 动画使用方块光标");
    steady=new JCheckBox("Steady cursor (no blinking or fading) / 恒定外观，不闪烁");
    duration=new JSpinner(new SpinnerNumberModel(.15,0,1,.01));
    shortDuration=new JSpinner(new SpinnerNumberModel(.04,0,1,.01));
    trail=new JSpinner(new SpinnerNumberModel(1.0,0,1,.05));
    int row=0;
    for(JComponent c:new JComponent[]{enabled,steady,typing,reduce,block})add(c,row++,0,2);
    add(new JLabel("Animation length (seconds) / 动画时长"),row,0,1);add(duration,row++,1,1);
    add(new JLabel("Short movement (seconds) / 短移动时长"),row,0,1);add(shortDuration,row++,1,1);
    add(new JLabel("Trail size (0–1) / 拖尾强度"),row,0,1);add(trail,row++,1,1);
    JPanel modes=new JPanel(new GridLayout(2,3));
    String[] labels={"Railgun / 螺旋","Torpedo / 鱼雷","Pixiedust / 星尘","Sonic Boom / 冲击波","Ripple / 涟漪","Wireframe / 线框"};
    for(int i=0;i<Vfx.MODES.size();i++){var check=new JCheckBox(labels[i]);effects.put(Vfx.MODES.get(i),check);modes.add(check);}
    add(new JLabel("Effects (combine freely) / 特效（可组合）"),row++,0,2);add(modes,row++,0,2);
    opacity=spinner(200,0,255,5);lifetime=spinner(.5,.05,2,.05);highlight=spinner(.2,0,2,.05);
    density=spinner(.7,0,100,.1);speed=spinner(10,0,200,1);phase=spinner(1.5,0,20,.1);curl=spinner(1,0,20,.1);limit=spinner(256,0,256,16);
    String[] names={"Effect opacity (0–255) / 特效透明度","Particle lifetime (s) / 粒子寿命","Highlight lifetime (s, 0 = off) / 高亮寿命", "Particle density / 粒子密度","Particle speed / 粒子速度","Railgun phase / 螺旋相位","Particle curl / 旋转强度","Particles per editor / 每个编辑器粒子上限"};
    JSpinner[] values={opacity,lifetime,highlight,density,speed,phase,curl,limit};
    for(int i=0;i<values.length;i++){add(new JLabel(names[i]),row,0,1);add(values[i],row++,1,1);}
    add(new JLabel("Steady mode keeps the same cursor appearance at rest; no animation runs while idle."),row++,0,2);
    add(new JLabel("恒定模式保持颜色和透明度；取消后恢复原生闪烁。减少动态效果使用原生光标。"),row++,0,2);
    GridBagConstraints filler=new GridBagConstraints();filler.gridy=row;filler.weighty=1;panel.add(new JPanel(),filler);
    reset();JScrollPane scroll=new JScrollPane(panel);scroll.setBorder(null);return scroll;
  }
  private void add(JComponent component,int row,int col,int span) {
    GridBagConstraints c=new GridBagConstraints();c.gridx=col;c.gridy=row;c.gridwidth=span;
    c.anchor=GridBagConstraints.WEST;c.insets=new Insets(6,6,6,12);c.weightx=col==0?1:0;
    panel.add(component,c);
  }
  private JSpinner spinner(double value,double min,double max,double step){return new JSpinner(new SpinnerNumberModel(value,min,max,step));}
  private String selectedEffects(){return String.join(",",effects.entrySet().stream().filter(e->e.getValue().isSelected()).map(java.util.Map.Entry::getKey).toList());}
  private double number(JSpinner s) {return ((Number)s.getValue()).doubleValue();}
  @Override public boolean isModified() {
    if(panel==null)return false;var s=CursorSettings.getInstance().getState();
    return enabled.isSelected()!=s.enabled || typing.isSelected()!=s.animateTyping || reduce.isSelected()!=s.reduceMotion
      || block.isSelected()!=s.movingBlock || steady.isSelected()!=s.steadyCursor || number(duration)!=s.animationLength
      || number(shortDuration)!=s.shortAnimationLength || number(trail)!=s.trailSize
      || !selectedEffects().equals(s.vfx) || number(opacity)!=s.vfxOpacity || number(lifetime)!=s.particleLifetime
      || number(highlight)!=s.highlightLifetime || number(density)!=s.particleDensity || number(speed)!=s.particleSpeed
      || number(phase)!=s.particlePhase || number(curl)!=s.particleCurl || (int)number(limit)!=s.particleCount;
  }
  @Override public void apply() {
    var s=CursorSettings.getInstance().getState();s.enabled=enabled.isSelected();s.animateTyping=typing.isSelected();
    s.reduceMotion=reduce.isSelected();s.movingBlock=block.isSelected();s.steadyCursor=steady.isSelected();s.animationLength=number(duration);
    s.shortAnimationLength=number(shortDuration);s.trailSize=number(trail);
    s.vfx=selectedEffects();s.vfxOpacity=number(opacity);s.particleLifetime=number(lifetime);s.highlightLifetime=number(highlight);
    s.particleDensity=number(density);s.particleSpeed=number(speed);s.particlePhase=number(phase);s.particleCurl=number(curl);s.particleCount=(int)number(limit);
    CursorService.getInstance().refresh();
  }
  @Override public void reset() {
    if(panel==null)return;var s=CursorSettings.getInstance().getState();
    enabled.setSelected(s.enabled);typing.setSelected(s.animateTyping);reduce.setSelected(s.reduceMotion);
    var selected=java.util.List.of(s.vfx.split(","));effects.forEach((mode,check)->check.setSelected(selected.contains(mode)));
    opacity.setValue(s.vfxOpacity);lifetime.setValue(s.particleLifetime);highlight.setValue(s.highlightLifetime);density.setValue(s.particleDensity);
    speed.setValue(s.particleSpeed);phase.setValue(s.particlePhase);curl.setValue(s.particleCurl);limit.setValue((double)s.particleCount);
    block.setSelected(s.movingBlock);steady.setSelected(s.steadyCursor);duration.setValue(s.animationLength);shortDuration.setValue(s.shortAnimationLength);trail.setValue(s.trailSize);
  }
  @Override public void disposeUIResources() {panel=null;enabled=typing=reduce=block=steady=null;duration=shortDuration=trail=opacity=lifetime=highlight=density=speed=phase=curl=limit=null;effects.clear();}
}
