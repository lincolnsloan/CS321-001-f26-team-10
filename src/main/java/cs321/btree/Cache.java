package cs321.btree;

import java.util.LinkedList;
import java.util.Iterator;

/**
 * A generic Cache class implemented using a Java LinkedList.
 *
 * @param <K> the type of keys used to index values
 * @param <V> the type of mapped values, which must extend {@code KeyInterface<K>}
 *
 * @author Gavin Dombrowsky
 */
public class Cache<K, V extends KeyInterface<K>> implements CacheInterface<K, V> {

    private final int capacity;
    private final LinkedList<V> cacheList;
    private int totalReferences;
    private int cacheHits;

    /**
     * Constructs a Cache object with the specified maximum capacity.
     *
     * @param capacity the maximum number of items the cache can hold
     */
    public Cache(int capacity) {
        this.capacity = capacity;
        this.cacheList = new LinkedList<>();
        this.totalReferences = 0;
        this.cacheHits = 0;
    }

    /**
     * Searches the cache for an object matching the given key.
     * Increments total reference count. If found, moves the object to
     * the front of the cache and increments hit count.
     *
     * @param key the key to search for
     * @return the matching object if present in cache, or null if a cache miss
     */
    @Override
    public V get(K key) {
        totalReferences++;
        Iterator<V> iterator = cacheList.iterator();
        while (iterator.hasNext()) {
            V current = iterator.next();
            if (current.getKey().equals(key)) {
                cacheHits++;
                // Move-to-front: the most recently used item stays at the front.
                iterator.remove();
                cacheList.addFirst(current);
                return current;
            }
        }
        return null;
    }

    /**
     * Adds an object to the front of the cache. If the cache exceeds
     * its capacity, the last item is removed and returned.
     *
     * @param value the object to add to the cache
     * @return the evicted object if capacity was exceeded, or null otherwise
     */
    @Override
    public V add(V value) {
        cacheList.addFirst(value);
        if (cacheList.size() > capacity) {
            // Evict the last item, which is the least recently used.
            return cacheList.removeLast();
        }
        return null;
    }

    /**
     * Searches the cache for an object matching the given key and removes it.
     *
     * @param key the key of the object to remove
     * @return the removed object if present, or null if not found
     */
    @Override
    public V remove(K key) {
        Iterator<V> iterator = cacheList.iterator();
        while (iterator.hasNext()) {
            V current = iterator.next();
            if (current.getKey().equals(key)) {
                iterator.remove();
                return current;
            }
        }
        return null;
    }

    /**
     * Removes all entries from the cache.
     */
    @Override
    public void clear() {
        cacheList.clear();
    }

    /**
     * Returns a formatted summary String containing stats on cache size,
     * total references, total cache hits, and the hit percentage ratio.
     *
     * @return formatted statistics string
     */
    @Override
    public String toString() {
        double hitPercent = totalReferences == 0 ? 0.0 : ((double) cacheHits / totalReferences) * 100.0;
        return String.format(
            "Cache with %d entries has been created\n" +
            "Total number of references:        %d\n" +
            "Total number of cache hits:        %d\n" +
            "Cache hit percent:                 %.2f%%",
            capacity, totalReferences, cacheHits, hitPercent
        );
    }
}