package dev.lune.cursor;

import com.intellij.ide.plugins.DynamicPluginListener;
import com.intellij.ide.plugins.IdeaPluginDescriptor;

public final class PluginLifecycle implements DynamicPluginListener {
  @Override public void pluginLoaded(IdeaPluginDescriptor descriptor) {
    if("dev.lune.neovide-cursor".equals(descriptor.getPluginId().getIdString()))CursorService.getInstance();
  }
}
