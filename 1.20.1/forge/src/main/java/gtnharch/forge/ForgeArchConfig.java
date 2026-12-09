package gtnharch.forge;

import java.util.Arrays;
import java.util.List;
import net.minecraftforge.common.ForgeConfigSpec;

/** config/gtnh_arch-client.toml */
public final class ForgeArchConfig implements gtnharch.ArchConfig.Source {
   public static final ForgeConfigSpec SPEC;
   public static final ForgeConfigSpec.BooleanValue EMISSION_MAPS;
   public static final ForgeConfigSpec.BooleanValue SHADER_LIGHT;
   public static final ForgeConfigSpec.ConfigValue<String> MATCH_LIGHTS;
   public static final ForgeConfigSpec.IntValue EMISSION_STRENGTH;
   public static final ForgeConfigSpec.ConfigValue<List<? extends String>> EMISSION_SKIP;

   public static final ForgeArchConfig INSTANCE = new ForgeArchConfig();

   private ForgeArchConfig() {
   }

   @Override
   public boolean emissionMaps() {
      return EMISSION_MAPS.get();
   }

   @Override
   public boolean shaderLight() {
      return SHADER_LIGHT.get();
   }

   @Override
   public String matchLights() {
      return MATCH_LIGHTS.get();
   }

   @Override
   public int emissionStrength() {
      return EMISSION_STRENGTH.get();
   }

   @Override
   public List<? extends String> emissionSkip() {
      return EMISSION_SKIP.get();
   }

   static {
      ForgeConfigSpec.Builder b = new ForgeConfigSpec.Builder();
      b.push("shaders");
      EMISSION_MAPS = b.comment(
            "Make a LabPBR emission map (<texture>_s.png) for the textures of light blocks whose mod ships none, so shader",
            "packs that read LabPBR light them in their own colour: as full blocks, cut into shapes, anywhere the texture",
            "is drawn. A texture is used when a light-giving state of a block shows it and no unlit state of that block",
            "does. Maps from a resource pack or the mod itself always win. Needs a resource reload (F3+T)."
         )
         .define("generateEmissionMaps", true);
      EMISSION_STRENGTH = b.comment("Emission written into generated maps for a block of light level 15 (LabPBR: 1 = faint, 254 = full); dimmer blocks get less.").defineInRange("emissionStrength", 200, 1, 254);
      EMISSION_SKIP = b.comment("Namespaces (mod ids) whose blocks and textures get no generated map. Shader packs already know vanilla lights.")
         .defineList("skipNamespaces", List.of("minecraft"), o -> o instanceof String);
      SHADER_LIGHT = b.comment(
            "Shader packs with coloured light (Complementary's Colored Lighting, Solas...) keep one entry per block:",
            "a light of some colour, or not.",
            "true: a glowing shape with a light piece is that light to them, so the pack casts its coloured light.",
            "false: it is no light to them. The light pieces still glow and the shape still lights its surroundings",
            "the ordinary way, in the pack's default light colour."
         )
         .define("lightPiecesAreShaderLights", true);
      MATCH_LIGHTS = b.comment(
            "Shader packs give coloured light only to the blocks on their own list. Full-block lamps a pack does not",
            "list (lit as placed, light 8 or more) can be passed to it as a listed lamp with the closest texture",
            "colour, so they cast about their own colour instead of the pack's default.",
            "same_mod: only as a listed lamp of the same mod (a pack that lists most of a mod's lamps but not all).",
            "any: as any listed lamp, vanilla ones included. off: never. skipNamespaces applies.",
            "Reload the shader pack after changing it."
         )
         // Arrays.asList, not List.of: Forge 47.1 and NeoForge 1.20.1 test a missing value with contains(null), which
         // List.of throws on (crash on the first start with a new config file)
         .defineInList("matchUnlistedLights", "same_mod", Arrays.asList("off", "same_mod", "any"));
      b.pop();
      SPEC = b.build();
   }
}
