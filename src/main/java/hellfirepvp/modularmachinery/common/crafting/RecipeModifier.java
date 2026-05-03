package hellfirepvp.modularmachinery.common.crafting;

/**
 * A recipe modifier that can change the behavior of a recipe requirement.
 * Modifiers can be applied by catalysts, upgrades, or machine definitions.
 */
public class RecipeModifier {
    public enum Operation { ADD, MULTIPLY }
    public enum Target { DURATION, ENERGY, CHANCE }

    private Target target;
    private ComponentRequirement.IOType ioType;
    private Operation operation;
    private float value;
    private boolean affectsChanced = false;

    public RecipeModifier(Target target, ComponentRequirement.IOType ioType, Operation operation, float value) {
        this.target = target;
        this.ioType = ioType;
        this.operation = operation;
        this.value = value;
    }

    public Target getTarget() { return target; }
    public ComponentRequirement.IOType getIoType() { return ioType; }
    public Operation getOperation() { return operation; }
    public float getValue() { return value; }
    public boolean affectsChanced() { return affectsChanced; }
    public void setAffectsChanced(boolean affects) { this.affectsChanced = affects; }

    /**
     * Apply this modifier to a base value.
     */
    public float apply(float base) {
        switch (operation) {
            case ADD: return base + value;
            case MULTIPLY: return base * value;
            default: return base;
        }
    }
}
