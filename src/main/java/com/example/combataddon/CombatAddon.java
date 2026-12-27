package com.example.combataddon;

import com.example.combataddon.modules.CombatAura;
import com.example.combataddon.modules.TargetFollow;
import meteordevelopment.meteorclient.addons.MeteorAddon;
import meteordevelopment.meteorclient.systems.modules.Category;
import meteordevelopment.meteorclient.systems.modules.Modules;

public class CombatAddon extends MeteorAddon {
    public static final Category CATEGORY = new Category("Combat Addon");

    @Override
    public void onInitialize() {
        Modules.get().add(new CombatAura());
        Modules.get().add(new TargetFollow());
    }

    @Override
    public void onRegisterCategories() {
        Modules.registerCategory(CATEGORY);
    }

    @Override
    public String getPackage() {
        return "com.example.combataddon";
    }
}
