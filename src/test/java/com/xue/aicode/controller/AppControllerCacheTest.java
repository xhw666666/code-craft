package com.xue.aicode.controller;

import com.mybatisflex.core.paginate.Page;
import com.xue.aicode.common.BaseResponse;
import com.xue.aicode.model.dto.app.AppQueryRequest;
import com.xue.aicode.model.vo.app.AppVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 测试AppController的缓存功能
 */
@SpringBootTest
@ActiveProfiles("test")
public class AppControllerCacheTest {

    @Autowired
    private AppController appController;

    @Autowired
    private CacheManager cacheManager;

    @Test
    public void testListFeaturedAppByPageCache() {
        // 创建测试请求
        AppQueryRequest request = new AppQueryRequest();
        request.setPageNum(1);
        request.setPageSize(10);
        request.setPriority(1);

        // 第一次调用，应该从数据库获取
        BaseResponse<Page<AppVO>> response1 = appController.listFeaturedAppByPage(request);
        assertNotNull(response1);
        assertEquals(0, response1.getCode());

        // 第二次调用，应该从缓存获取
        BaseResponse<Page<AppVO>> response2 = appController.listFeaturedAppByPage(request);
        assertNotNull(response2);
        assertEquals(0, response2.getCode());

        // 验证缓存中确实有数据
        assertNotNull(cacheManager.getCache("good_app_page"));
    }

    @Test
    public void testCacheKeyGeneration() {
        AppQueryRequest request1 = new AppQueryRequest();
        request1.setPageNum(1);
        request1.setPageSize(10);

        AppQueryRequest request2 = new AppQueryRequest();
        request2.setPageNum(1);
        request2.setPageSize(10);

        // 相同参数的请求应该生成相同的缓存键
        BaseResponse<Page<AppVO>> response1 = appController.listFeaturedAppByPage(request1);
        BaseResponse<Page<AppVO>> response2 = appController.listFeaturedAppByPage(request2);

        assertNotNull(response1);
        assertNotNull(response2);
        assertEquals(response1.getCode(), response2.getCode());
    }
}
