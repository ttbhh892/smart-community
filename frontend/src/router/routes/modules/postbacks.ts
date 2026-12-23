import type { RouteRecordRaw } from 'vue-router';
import { t } from '@/hooks/useI18n';

const moduleName = 'postbacks';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/postbacks',
    name: moduleName,
    meta: {
      title: t('routes.postbacks.postbacks'),
      icon: 'ant-design:video-camera-outlined',
    },
    component: () => import('@/views/postbacks/index.vue'),
  },
];

export default routes;
