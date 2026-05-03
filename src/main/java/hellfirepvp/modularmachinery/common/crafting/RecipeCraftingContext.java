package hellfirepvp.modularmachinery.common.crafting;

import hellfirepvp.modularmachinery.common.tiles.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class RecipeCraftingContext {
    private List<TileItemBus> inputItemBuses = new ArrayList<TileItemBus>();
    private List<TileItemBus> outputItemBuses = new ArrayList<TileItemBus>();
    private List<TileFluidBus> inputFluidBuses = new ArrayList<TileFluidBus>();
    private List<TileFluidBus> outputFluidBuses = new ArrayList<TileFluidBus>();
    private List<TileEnergyBus> inputEnergyBuses = new ArrayList<TileEnergyBus>();
    private Random random = new Random();

    public RecipeCraftingContext(List<TileItemBus> itemBuses, List<TileFluidBus> fluidBuses, List<TileEnergyBus> energyBuses) {
        for (TileItemBus bus : itemBuses) {
            if (bus.isOutput()) outputItemBuses.add(bus);
            else inputItemBuses.add(bus);
        }
        for (TileFluidBus bus : fluidBuses) {
            if (bus.isOutput()) outputFluidBuses.add(bus);
            else inputFluidBuses.add(bus);
        }
        for (TileEnergyBus bus : energyBuses) {
            if (!bus.isOutput()) inputEnergyBuses.add(bus);
        }
    }

    public List<TileItemBus> getInputItemBuses() { return inputItemBuses; }
    public List<TileItemBus> getOutputItemBuses() { return outputItemBuses; }
    public List<TileFluidBus> getInputFluidBuses() { return inputFluidBuses; }
    public List<TileFluidBus> getOutputFluidBuses() { return outputFluidBuses; }
    public List<TileEnergyBus> getInputEnergyBuses() { return inputEnergyBuses; }
    public Random getRandom() { return random; }
}
