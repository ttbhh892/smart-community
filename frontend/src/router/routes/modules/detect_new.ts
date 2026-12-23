import type { RouteRecordRaw } from 'vue-router';
import { t } from '@/hooks/useI18n';

const moduleName = 'detect_new';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/detect_new',
    name: moduleName,
    meta: {
      title: t('routes.detect_new.detect_new'),
      icon: 'ant-design:video-camera-outlined',
    },
    component: () => import('@/views/detect_new/index.vue'),
  },
];

export default routes;
