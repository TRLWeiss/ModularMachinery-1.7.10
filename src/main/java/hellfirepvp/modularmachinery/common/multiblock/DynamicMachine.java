package hellfirepvp.modularmachinery.common.multiblock;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DynamicMachine {
    public enum FailureAction { RESET, STILL, DECREASE }

    private String registryName;
    private String localizedName;
    private String prefix = "";
    private int definedColor = 0xFFFFFF;
    private int maxParallelism = 1;
    private boolean parallelizable = false;
    private boolean requiresBlueprint = false;
    private FailureAction failureAction = FailureAction.RESET;
    private boolean hideComponentsWhenFormed = false;
    private TaggedBlockArray pattern;

    // Modifier replacements: position -> list of alternative block names
    private Map<String, List<String>> modifiers = new HashMap<String, List<String>>();

    // Component restrictions: componentType -> (min, max)
    private Map<String, int[]> componentRestrictions = new HashMap<String, int[]>();

    public DynamicMachine(String registryName, String localizedName, TaggedBlockArray pattern) {
        this.registryName = registryName;
        this.localizedName = localizedName;
        this.pattern = pattern;
    }

    // Getters
    public String getRegistryName() { return registryName; }
    public String getLocalizedName() { return localizedName; }
    public String getPrefix() { return prefix; }
    public int getDefinedColor() { return definedColor; }
    public int getMaxParallelism() { return maxParallelism; }
    public boolean isParallelizable() { return parallelizable; }
    public boolean requiresBlueprint() { return requiresBlueprint; }
    public FailureAction getFailureAction() { return failureAction; }
    public boolean hideComponentsWhenFormed() { return hideComponentsWhenFormed; }
    public TaggedBlockArray getPattern() { return pattern; }
    public Map<String, List<String>> getModifiers() { return modifiers; }
    public Map<String, int[]> getComponentRestrictions() { return componentRestrictions; }

    // Setters (for JSON loading and MineTweaker)
    public void setPrefix(String prefix) { this.prefix = prefix; }
    public void setDefinedColor(int color) { this.definedColor = color; }
    public void setMaxParallelism(int max) { this.maxParallelism = max; }
    public void setParallelizable(boolean p) { this.parallelizable = p; }
    public void setRequiresBlueprint(boolean r) { this.requiresBlueprint = r; }
    public void setFailureAction(FailureAction a) { this.failureAction = a; }
    public void setHideComponentsWhenFormed(boolean h) { this.hideComponentsWhenFormed = h; }

    public void addModifier(String position, List<String> alternatives) {
        modifiers.put(position, alternatives);
    }

    public void addComponentRestriction(String type, int min, int max) {
        componentRestrictions.put(type, new int[]{min, max});
    }
}
