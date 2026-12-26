package ds;

import java.util.HashMap;
import java.util.Map;

public class HashST<Key, Value> {
    private final Map<Key, Value> table = new HashMap<>();

    public void put(Key key, Value value) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null.");
        }
        if (value == null) {
            table.remove(key);
            return;
        }
        table.put(key, value);
    }

    public Value get(Key key) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null.");
        }
        return table.get(key);
    }

    public boolean contains(Key key) {
        if (key == null) {
            throw new IllegalArgumentException("Key cannot be null.");
        }
        return table.containsKey(key);
    }

    public int size() {
        return table.size();
    }

    public boolean isEmpty() {
        return table.isEmpty();
    }
}
