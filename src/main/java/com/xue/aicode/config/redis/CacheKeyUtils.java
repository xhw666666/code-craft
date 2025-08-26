package com.xue.aicode.config.redis;

import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;

/**
 * 缓存 key 生成工具类
 *
 * @author yupi
 */
public class CacheKeyUtils {

    /**
     * 根据对象生成缓存key (JSON + MD5)
     *
     * @param obj 要生成key的对象
     * @return MD5哈希后的缓存key
     */
    public static String generateKey(Object obj) {
        if (obj == null) {
            return DigestUtil.md5Hex("null");
        }
        // 先转JSON，再MD5
        String jsonStr = JSONUtil.toJsonStr(obj);
        return DigestUtil.md5Hex(jsonStr);
    }

    /**
     * 为BaseResponse类型的方法生成安全的缓存key
     *
     * @param obj 要生成key的对象
     * @return 安全的缓存key
     */
    public static String generateSafeKey(Object obj) {
        if (obj == null) {
            return "safe_null";
        }
        // 使用更简单的键生成策略，避免复杂的JSON序列化
        String className = obj.getClass().getSimpleName();
        String hashCode = String.valueOf(obj.hashCode());
        return "safe_" + className + "_" + hashCode;
    }
}
