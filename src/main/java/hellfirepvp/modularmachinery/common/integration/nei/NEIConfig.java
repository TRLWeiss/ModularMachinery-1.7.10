package hellfirepvp.modularmachinery.common.integration.nei;

import codechicken.nei.api.API;
import codechicken.nei.api.IConfigureNEI;
import hellfirepvp.modularmachinery.ModularMachinery;

public class NEIConfig implements IConfigureNEI {

    @Override
    public void loadConfig() {
        API.registerRecipeHandler(new NEIRecipeHandler());
        API.registerUsageHandler(new NEIRecipeHandler());
        ModularMachinery.logger.info("NEI integration loaded");
    }

    @Override
    public String getName() {
        return "Modular Machinery NEI";
    }

    @Override
    public String getVersion() {
        return "1.0.0";
    }
}
