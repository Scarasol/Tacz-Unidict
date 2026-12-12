package com.scarasol.tud.util.data;

import com.scarasol.tud.api.data.SearchableModData;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author Scarasol
 */
public class SearchableDataRegister<T extends SearchableModData> extends DataRegister<T> {

    private final Map<String, T> dataIndex = new HashMap<>();

    public SearchableDataRegister(int index, boolean fifo) {
        super(index, fifo);
    }

    @Override
    public synchronized void register(T value) {
        String id = Objects.requireNonNull(value.getId(), "Data ID");
        if (id.isBlank()) {
            throw new IllegalArgumentException("Data ID must not be blank");
        }
        T previous = dataIndex.get(id);
        if (previous != null) {
            removeMatching(entry -> entry == previous);
        }
        super.register(value);
        dataIndex.put(id, value);
    }

    @Override
    public synchronized Iterator<T> iterator() {
        List<T> snapshot = new ArrayList<>(dataIndex.size());
        super.iterator().forEachRemaining(snapshot::add);
        return Collections.unmodifiableList(snapshot).iterator();
    }

    public synchronized boolean contains(T value) {
        return dataIndex.containsKey(value.getId());
    }

    public synchronized T getValueById(String id) {
        return dataIndex.get(id);
    }


    @Override
    public synchronized void clear() {
        super.clear();
        dataIndex.clear();
    }

}
