import type { RouteRecordRaw } from 'vue-router';
import { t } from '@/hooks/useI18n';

const moduleName = 'anomalies';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/anomalies',
    name: moduleName,
    meta: {
      title: t('routes.anomalies.anomalies'),
      icon: 'ant-design:video-camera-outlined',
    },
    component: () => import('@/views/anomalies/index.vue'),
  },
];

export default routes;
