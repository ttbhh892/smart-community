package com.example.SmartCommunity.aspect;

import com.example.SmartCommunity.model.BestNodeInfo;
import com.example.SmartCommunity.service.DispatchService;
import com.example.SmartCommunity.service.VideoService;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import com.example.SmartCommunity.annotation.AutoDispatch;

@Aspect
@Component
public class DispatchAspect {

    @Autowired
    private DispatchService dispatchService;

    @Autowired
    private VideoService videoService;

    @Around("@annotation(com.example.SmartCommunity.annotation.AutoDispatch)")
    public Object injectFlaskUrl(ProceedingJoinPoint joinPoint) throws Throwable {
        BestNodeInfo info= dispatchService.searchVideoUrl();
        //String bestUrl = info.getIp();
        videoService.setFlaskBaseUrl(info.getIp());
        videoService.setGpuUsage(info.getGpuUsage());
        return joinPoint.proceed();
    }
}
