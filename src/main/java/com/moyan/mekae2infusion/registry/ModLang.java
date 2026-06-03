package com.moyan.mekae2infusion.registry;

import mekanism.api.text.ILangEntry;

public enum ModLang implements ILangEntry {
    DESCRIPTION_INFUSION_CONVERTER("description", "infusion_converter");

    private final String key;

    ModLang(String type, String path) {
        this.key = type + ".mekae2infusion." + path;
    }

    @Override
    public String getTranslationKey() {
        return key;
    }
}
