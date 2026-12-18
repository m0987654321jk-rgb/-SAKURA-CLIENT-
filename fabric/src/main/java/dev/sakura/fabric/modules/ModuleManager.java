package dev.sakura.fabric.modules;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<ClientModule> MODULES = new ArrayList<>();
    private ModuleManager() {}

    public static void register(ClientModule module) {
        MODULES.add(module);
    }

    public static List<ClientModule> all() {
        return List.copyOf(MODULES);
    }

    public static List<ClientModule> inCategory(String category) {
        return MODULES.stream()
                .filter(m -> m.category().equals(category))
                .toList();
    }

    public static List<ClientModule> search(String query, String category) {
        String q = query == null ? "" : query.toLowerCase();
        return MODULES.stream()
                .filter(m -> category.equals("All") || m.category().equals(category))
                .filter(m -> m.name().toLowerCase().contains(q)
                        || m.description().toLowerCase().contains(q))
                .toList();
    }
}
