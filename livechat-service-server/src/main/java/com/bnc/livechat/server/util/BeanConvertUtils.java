package com.bnc.livechat.server.util;

import com.google.common.collect.Lists;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cglib.beans.BeanCopier;

import java.text.MessageFormat;
import java.util.List;

/**
 * 属性复制工具类
 * @author zhanghao
 * @version 1.0
 * @since 2021/8/19 20:02
 */
public class BeanConvertUtils {

    private static Logger logger = LoggerFactory.getLogger(BeanConvertUtils.class);


    public final static <T, R> List<T> listConvert(List<R> resourceObj, Class<T> targetClass) {
        if(resourceObj!=null&&!resourceObj.isEmpty()){
            List<T> tList= Lists.newArrayList();
            for (R r : resourceObj) {
                T t = baseConvert(r, targetClass);
                tList.add(t);
            }
            return tList;
        }
        return resourceObj==null?null:Lists.newArrayList();
    }

    public final static  <T, R> T  baseConvert(R resourceObj,   Class<T> targetClazz){
        if ( resourceObj==null){
            return null;
        }
        BeanCopier beanCopier = BeanCopier.create(resourceObj.getClass(), targetClazz, false);
        T targetObject=null;
        try {
            targetObject = targetClazz.newInstance();
        } catch (Exception e) {
            logger.error(e.getMessage());
        }
        if(targetObject==null){
            throw new RuntimeException(MessageFormat.format("构造{0}失败，BeanCopier无法完成",targetClazz));
        }
        beanCopier.copy(resourceObj,targetObject,null);
        return targetObject;
    }


}