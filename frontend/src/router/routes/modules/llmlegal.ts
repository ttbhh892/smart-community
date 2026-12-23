import type { RouteRecordRaw } from 'vue-router';
import { t } from '@/hooks/useI18n';

const moduleName = 'llmlegal';

const routes: Array<RouteRecordRaw> = [
  {
    path: '/llmlegal',
    name: moduleName,
    meta: {
      title: t('routes.llmlegal.llmlegal'),
      icon: 'ant-design:book-outlined',
    },
    component: () => import('@/views/llmlegal/index.vue'),
  },
];

export default routes;
