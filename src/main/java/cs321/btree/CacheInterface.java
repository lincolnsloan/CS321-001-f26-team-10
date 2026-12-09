package cs321.btree;

/**
 * A basic key-value cache contract. Implementations are expected to hold items 
 * whose values implement {@link KeyInterface} so keys can be extracted directly from values.
 *
 * @param <K> the key type used for lookups
 * @param <V> the value type stored in the cache, which must provide its own key
 * @author Gavin Dombrowsky
 */
public interface CacheInterface<K, V extends KeyInterface<K>> {

    /**
     * Looks up an item by key and moves it to the front of the cache if found.
     *
     * @param key the key to search for
     * @return the matching value, or {@code null} if it isn't currently cached
     */
    public V get(K key);

    /**
     * Adds an item to the cache. If the cache is full, the least recently used 
     * entry is kicked out to make room.
     *
     * @param value the item to store
     * @return the evicted item if space had to be cleared, or {@code null} if no eviction occurred
     */
    public V add(V value);

    /**
     * Removes an entry from the cache using its key.
     *
     * @param key the key of the item to delete
     * @return the removed item, or {@code null} if the key wasn't in the cache
     */
    public V remove(K key);

    /**
     * Clears all entries from the cache.
     */
    public void clear();

    /**
     * {@inheritDoc} 
     */
    public String toString();
}