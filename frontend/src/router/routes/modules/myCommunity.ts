import type { RouteRecordRaw } from 'vue-router';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/my-community',
    name: 'my-community',
    redirect: '/my-community/house-bindings',
    meta: {
      title: '我的社区生活',
      icon: 'ant-design:home-outlined',
    },
    children: [
      {
        path: 'house-bindings',
        name: 'my-community-house-bindings',
        component: () => import('@/views/my-community/my-house-bindings/index.vue'),
        meta: {
          title: '我的房屋',
          icon: 'ant-design:home-outlined',
        },
      },
      {
        path: 'households',
        name: 'my-community-households',
        component: () => import('@/views/resident-ecosystem/households/index.vue'),
        meta: {
          title: '我的家庭',
          icon: 'ant-design:usergroup-add-outlined',
        },
      },
      {
        path: 'family-delegations',
        name: 'my-community-family-delegations',
        component: () => import('@/views/resident-ecosystem/family-delegations/index.vue'),
        meta: {
          title: '亲情授权',
          icon: 'ant-design:solution-outlined',
        },
      },
      {
        path: 'family-care',
        name: 'my-community-family-care',
        component: () => import('@/views/my-community/family-care/index.vue'),
        meta: {
          title: '亲情代办',
          icon: 'ant-design:swap-outlined',
        },
      },
      {
        path: 'privacy-consents',
        name: 'my-community-privacy-consents',
        component: () => import('@/views/resident-ecosystem/privacy-consents/index.vue'),
        meta: {
          title: '隐私授权',
          icon: 'ant-design:safety-certificate-outlined',
        },
      },
      {
        path: 'mutual-aid',
        name: 'my-community-mutual-aid',
        component: () => import('@/views/resident-ecosystem/mutual-aid/index.vue'),
        meta: {
          title: '邻里互助',
          icon: 'ant-design:team-outlined',
        },
      },
      {
        path: 'rewards',
        name: 'my-community-rewards',
        component: () => import('@/views/my-community/my-rewards/index.vue'),
        meta: {
          title: '我的积分权益',
          icon: 'ant-design:gift-outlined',
        },
      },
      {
        path: 'notifications',
        name: 'my-community-notifications',
        component: () => import('@/views/my-community/my-notifications/index.vue'),
        meta: {
          title: '我的消息',
          icon: 'ant-design:bell-outlined',
        },
      },
    ],
  },
];

export default routes;
