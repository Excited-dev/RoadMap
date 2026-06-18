package com.roadmap.client.keybind;

import com.roadmap.RoadMapMod;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class KeyBindings {
  private static final KeyMapping.Category CATEGORY = KeyMapping.Category.register(
      Identifier.fromNamespaceAndPath(RoadMapMod.MOD_ID, "keybinds"));

  public static KeyMapping toggleMinimap;
  public static KeyMapping zoomIn;
  public static KeyMapping zoomOut;

  public static void register() {
    toggleMinimap = KeyMappingHelper.registerKeyMapping(
        new KeyMapping("key.roadmap.toggle_minimap", GLFW.GLFW_KEY_M, CATEGORY));
    zoomIn = KeyMappingHelper.registerKeyMapping(
        new KeyMapping("key.roadmap.zoom_in", GLFW.GLFW_KEY_EQUAL, CATEGORY));
    zoomOut = KeyMappingHelper.registerKeyMapping(
        new KeyMapping("key.roadmap.zoom_out", GLFW.GLFW_KEY_MINUS, CATEGORY));
  }
}
