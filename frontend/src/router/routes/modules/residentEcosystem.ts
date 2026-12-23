import type { RouteRecordRaw } from 'vue-router';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/resident-ecosystem',
    name: 'resident-ecosystem',
    redirect: '/resident-ecosystem/house-bindings',
    meta: {
      title: '居民生活生态圈管理',
      icon: 'ant-design:home-outlined',
    },
    children: [
      {
        path: 'property-houses',
        name: 'resident-property-houses',
        component: () => import('@/views/resident-ecosystem/property-houses/index.vue'),
        meta: {
          title: '房屋主数据',
          icon: 'ant-design:bank-outlined',
        },
      },
      {
        path: 'house-bindings',
        name: 'resident-house-bindings',
        component: () => import('@/views/resident-ecosystem/house-bindings/index.vue'),
        meta: {
          title: '房屋绑定审核',
          icon: 'ant-design:audit-outlined',
        },
      },
      {
        path: 'households',
        name: 'resident-households',
        component: () => import('@/views/resident-ecosystem/households/index.vue'),
        meta: {
          title: '家庭档案管理',
          icon: 'ant-design:usergroup-add-outlined',
        },
      },
      {
        path: 'family-delegations',
        name: 'resident-family-delegations',
        component: () => import('@/views/resident-ecosystem/family-delegations/index.vue'),
        meta: {
          title: '亲情授权监管',
          icon: 'ant-design:solution-outlined',
        },
      },
      {
        path: 'privacy-consents',
        name: 'resident-privacy-consents',
        component: () => import('@/views/resident-ecosystem/privacy-consents/index.vue'),
        meta: {
          title: '隐私授权记录',
          icon: 'ant-design:safety-certificate-outlined',
        },
      },
      {
        path: 'repair-workflow',
        name: 'resident-repair-workflow',
        component: () => import('@/views/resident-ecosystem/repair-workflow/index.vue'),
        meta: {
          title: '随手拍工单闭环',
          icon: 'ant-design:tool-outlined',
        },
      },
      {
        path: 'mutual-aid',
        name: 'resident-mutual-aid',
        component: () => import('@/views/resident-ecosystem/mutual-aid/index.vue'),
        meta: {
          title: '邻里互助监管',
          icon: 'ant-design:team-outlined',
        },
      },
      {
        path: 'rewards',
        name: 'resident-rewards',
        component: () => import('@/views/resident-ecosystem/rewards/index.vue'),
        meta: {
          title: '积分权益管理',
          icon: 'ant-design:gift-outlined',
        },
      },
      {
        path: 'notifications-audit',
        name: 'resident-notifications-audit',
        component: () => import('@/views/resident-ecosystem/notifications-audit/index.vue'),
        meta: {
          title: '消息与审计',
          icon: 'ant-design:bell-outlined',
        },
      },
    ],
  },
];

export default routes;
