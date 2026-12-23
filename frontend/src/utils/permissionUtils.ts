import type { RouteRecordRaw } from 'vue-router';
import routeModules from '@/router/routes/modules';
import { rootRoute } from '@/router/routes';
import router from '@/router';
import { genNamePathForRoutes } from '@/router/helper/routeHelper.tsx';
import { PAGE_NOT_FOUND_NAME } from '@/router/constant';

export const generateDynamicRoutes = (userType: number) => {
  let routes: RouteRecordRaw[] = [...routeModules];
  if (userType === 1) {
    // 管理员不进入居民个人空间，也不使用依赖居民 userID 的智能客服。
    // 如后续需要管理侧 AI，应单独建设面向审核和运营的管理员助手。
    routes = routes.filter((route) => route.name !== 'my-community' && route.name !== 'chat');
  } else {
    // 普通居民只保留居民端功能：聊天、报修提交、我的社区生活。
    routes = routes
      .map((route) => {
        if (route.name === 'repair' && route.children) {
          const filteredRoute = { ...route };
          filteredRoute.children = route.children.filter((child) => child.name === 'repair-enter');
          if (filteredRoute.children.length === 1) {
            filteredRoute.redirect = filteredRoute.children[0].path;
          }
          return filteredRoute;
        }
        return route;
      })
      .filter((route) => {
        return route.name === 'chat' || route.name === 'repair' || route.name === 'my-community';
      });
  }
  // 基础路由（登录、重定向、404）已经是顶层路由，不能再次挂到 Layout。
  // Layout 只注册当前角色可以访问的业务路由。
  genNamePathForRoutes(routes);
  rootRoute.children = routes;
  router.addRoute(rootRoute);
  console.log('routes', router.getRoutes());
  return routes;
};

export const canAccessPath = (path: string) => {
  const resolved = router.resolve(path);
  return resolved.matched.length > 0 && resolved.name !== PAGE_NOT_FOUND_NAME;
};

export const getDefaultRouteByType = (userType: number) => {
  switch (userType) {
    case 1:
      return '/global';
    default:
      return '/my-community';
  }
};
