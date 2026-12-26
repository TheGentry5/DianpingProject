package com.dp.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.dp.dto.Result;
import com.dp.entity.ShopType;
import com.dp.mapper.ShopTypeMapper;
import com.dp.service.IShopTypeService;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;

import static com.dp.utils.RedisConstants.CACHE_SHOP_TYPE_KEY;
import static com.dp.utils.RedisConstants.CACHE_SHOP_TYPE_TTL;

import java.util.List;
import java.util.concurrent.TimeUnit;

import javax.annotation.Resource;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 */
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {

    @Resource 
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public Result queryTypeList() {
        // 1.从redis中查询商铺类型缓存
        String typeListJson = stringRedisTemplate.opsForValue().get(CACHE_SHOP_TYPE_KEY);

        // 2.判断是否存在
        if (StrUtil.isNotBlank(typeListJson)) {
            // 3.存在，直接返回
           List<ShopType> typeList = JSONUtil.toList(typeListJson, ShopType.class);
           return Result.ok(typeList);
        }

        // 4.不存在，查询数据库
        List<ShopType> typeList = query().orderByAsc("sort").list();

        // 5. 写入redis并设置过期时间
        stringRedisTemplate.opsForValue().set(CACHE_SHOP_TYPE_KEY, JSONUtil.toJsonStr(typeList), CACHE_SHOP_TYPE_TTL, TimeUnit.MINUTES);

        // 6.返回
        return Result.ok(typeList);
    }

}
