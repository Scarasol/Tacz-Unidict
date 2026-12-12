package com.scarasol.tud.api.data;

/**
 * @author Scarasol
 */
public interface SearchableModData extends ModData {

    /**
     * @return the non-blank ID, which must stay stable while this entry is registered
     */
    String getId();
}
