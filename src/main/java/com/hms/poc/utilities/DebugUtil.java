package com.hms.poc.utilities;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import java.util.Map;

public class DebugUtil {

    @Autowired
    private static CacheManager cacheManager;

    public static void printCacheContents(String cacheName) {
        Cache cache = cacheManager.getCache(cacheName);
        if (cache != null && cache.getNativeCache() instanceof Map) {
            Map<?, ?> nativeCache = (Map<?, ?>) cache.getNativeCache();
            nativeCache.forEach((key, value) -> {
                System.out.println("Key: " + key + ", Value: " + value);
            });
        }
    }
}
