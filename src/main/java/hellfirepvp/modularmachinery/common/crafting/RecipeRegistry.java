package hellfirepvp.modularmachinery.common.crafting;

import java.util.*;

public class RecipeRegistry {
    public static final RecipeRegistry instance = new RecipeRegistry();

    private Map<String, List<MachineRecipe>> recipesByMachine = new LinkedHashMap<String, List<MachineRecipe>>();

    public void registerRecipe(MachineRecipe recipe) {
        String machine = recipe.getMachineName();
        if (!recipesByMachine.containsKey(machine)) {
            recipesByMachine.put(machine, new ArrayList<MachineRecipe>());
        }
        recipesByMachine.get(machine).add(recipe);
    }

    public void removeRecipe(String registryName) {
        for (List<MachineRecipe> recipes : recipesByMachine.values()) {
            Iterator<MachineRecipe> it = recipes.iterator();
            while (it.hasNext()) {
                if (it.next().getRegistryName().equals(registryName)) {
                    it.remove();
                    return;
                }
            }
        }
    }

    public List<MachineRecipe> getRecipesFor(String machineName) {
        List<MachineRecipe> recipes = recipesByMachine.get(machineName);
        return recipes != null ? recipes : Collections.<MachineRecipe>emptyList();
    }

    public Collection<List<MachineRecipe>> getAllRecipes() {
        return recipesByMachine.values();
    }

    public Map<String, List<MachineRecipe>> getAllRecipesAsMap() {
        return recipesByMachine;
    }
}
