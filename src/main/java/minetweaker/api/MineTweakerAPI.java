package minetweaker.api;

import java.util.List;
import java.util.ArrayList;

public class MineTweakerAPI {
    private static final List<Class<?>> registeredClasses = new ArrayList<Class<?>>();

    public static void registerClass(Class<?> cls) {
        registeredClasses.add(cls);
    }

    public static void apply(IAction action) {
        action.apply();
    }

    public static List<Class<?>> getRegisteredClasses() {
        return registeredClasses;
    }
}
