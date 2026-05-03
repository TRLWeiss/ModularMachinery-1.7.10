package hellfirepvp.modularmachinery.common.multiblock;

import java.util.*;

public class MachineRegistry {
    public static final MachineRegistry instance = new MachineRegistry();

    private Map<String, DynamicMachine> machines = new LinkedHashMap<String, DynamicMachine>();

    public void registerMachine(DynamicMachine machine) {
        machines.put(machine.getRegistryName(), machine);
    }

    public DynamicMachine getMachine(String name) {
        return machines.get(name);
    }

    public Collection<DynamicMachine> getMachines() {
        return machines.values();
    }

    public void registerAllMachines() {
        // Called after loading to finalize registrations
        // In v1, machines are already registered during loading
    }
}
