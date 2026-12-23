import outsideLayout from './outsideLayout';
import basic from './basic';
import type { RouteRecordRaw } from 'vue-router';

export const rootRoute: RouteRecordRaw = {
  path: '/',
  name: 'Layout',
  // 首次打开应用时先进入登录路由。已登录用户会由路由守卫根据角色
  // 跳转到管理员或居民首页，避免动态路由尚未注册时误入 404。
  redirect: '/login',
  component: () => import('@/layout/index.vue'),
  meta: {
    title: '根路由',
  },
  children: [],
};

export const basicRoutes: Array<RouteRecordRaw> = [
  rootRoute,
  // Layout之外的路由
  ...outsideLayout,
  // 基础路由
  ...basic,
];
