package dev.isxander.debugify.test;

import dev.isxander.debugify.api.DebugifyApi;

import java.util.Map;
import java.util.Set;

public class DebugifyApiTest implements DebugifyApi {
    @Override
    public String[] getDisabledFixes() {
        return new String[] { "MC-14923" };
    }

    @Override
    public Map<String, Set<String>> getProvidedDisabledFixes() {
        return Map.of("not-an-installed-mod", Set.of("MC-7569"));
    }
}
