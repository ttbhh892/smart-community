import type { RouteRecordRaw } from 'vue-router';
import { t } from '@/hooks/useI18n';

const moduleName = 'dic';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/dic',
    name: moduleName,
    meta: {
      title: t('routes.dic.dic'),
      icon: 'ant-design:video-camera-outlined',
    },
    component: () => import('@/views/dic/index.vue'),
  },
];

export default routes;
