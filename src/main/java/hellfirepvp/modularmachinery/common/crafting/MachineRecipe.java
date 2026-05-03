package hellfirepvp.modularmachinery.common.crafting;

import java.util.ArrayList;
import java.util.List;

public class MachineRecipe {
    private String machineName;
    private String registryName;
    private int tickTime;
    private int priority = 0;
    private boolean loadJEI = true;
    private List<ComponentRequirement> requirements = new ArrayList<ComponentRequirement>();
    private List<String> tooltipList = new ArrayList<String>();

    public MachineRecipe(String machineName, String registryName, int tickTime, List<ComponentRequirement> requirements) {
        this.machineName = machineName;
        this.registryName = registryName;
        this.tickTime = tickTime;
        this.requirements = requirements;
    }

    public String getMachineName() { return machineName; }
    public String getRegistryName() { return registryName; }
    public int getTickTime() { return tickTime; }
    public int getPriority() { return priority; }
    public boolean shouldLoadJEI() { return loadJEI; }
    public List<ComponentRequirement> getRequirements() { return requirements; }
    public List<String> getTooltipList() { return tooltipList; }

    public void setPriority(int priority) { this.priority = priority; }
    public void setLoadJEI(boolean loadJEI) { this.loadJEI = loadJEI; }
    public void addTooltip(String tooltip) { tooltipList.add(tooltip); }

    public boolean canStartCrafting(RecipeCraftingContext context) {
        for (ComponentRequirement req : requirements) {
            if (!req.canStartCrafting(context)) return false;
        }
        return true;
    }

    public void startCrafting(RecipeCraftingContext context) {
        for (ComponentRequirement req : requirements) {
            req.startCrafting(context);
        }
    }

    public boolean doPerTickCrafting(RecipeCraftingContext context) {
        for (ComponentRequirement req : requirements) {
            if (!req.doPerTickCrafting(context)) return false;
        }
        return true;
    }

    public void finishCrafting(RecipeCraftingContext context) {
        for (ComponentRequirement req : requirements) {
            req.finishCrafting(context);
        }
    }

    /**
     * Get all item requirements (for JEI display)
     */
    public List<RequirementItem> getItemRequirements(ComponentRequirement.IOType type) {
        List<RequirementItem> result = new ArrayList<RequirementItem>();
        for (ComponentRequirement req : requirements) {
            if (req instanceof RequirementItem && req.getActionType() == type) {
                result.add((RequirementItem) req);
            }
        }
        return result;
    }

    /**
     * Get all fluid requirements (for JEI display)
     */
    public List<RequirementFluid> getFluidRequirements(ComponentRequirement.IOType type) {
        List<RequirementFluid> result = new ArrayList<RequirementFluid>();
        for (ComponentRequirement req : requirements) {
            if (req instanceof RequirementFluid && req.getActionType() == type) {
                result.add((RequirementFluid) req);
            }
        }
        return result;
    }

    /**
     * Get energy requirements
     */
    public List<RequirementEnergy> getEnergyRequirements(ComponentRequirement.IOType type) {
        List<RequirementEnergy> result = new ArrayList<RequirementEnergy>();
        for (ComponentRequirement req : requirements) {
            if (req instanceof RequirementEnergy && req.getActionType() == type) {
                result.add((RequirementEnergy) req);
            }
        }
        return result;
    }
}
