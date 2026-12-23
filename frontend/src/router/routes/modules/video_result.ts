const moduleName = 'video_result';

export default [
  {
    path: '/video-result',
    name: moduleName,
    component: () => import('@/views/video-result/index.vue'),
    meta: {
      title: '视频检索结果',
      icon: 'video',
      ignoreCache: true,
      hideInMenu: true,
    },
  },
];
