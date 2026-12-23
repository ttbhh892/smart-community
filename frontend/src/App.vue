<template>
  <ProConfigProvider>
    <router-view :key="key" #="{ Component }">
      <component :is="Component" />
    </router-view>
  </ProConfigProvider>
</template>

<script setup>
  import { computed } from 'vue';
  import { useRoute } from 'vue-router';
  // 路由中添加key解决切换路由时页面不展示内容，刷新后才展示内容问题
  const route = useRoute();
  const key = computed(() => {
    return route.path + Math.random();
  });
</script>

<style>
  .global-beian-footer {
    position: fixed;
    z-index: 9999;
    bottom: 5px;
    left: 0;
    width: 100%;
    color: rgb(0 0 0 / 45%);
    font-size: 12px;
    text-align: center;
    pointer-events: none;
  }

  .global-beian-footer a {
    color: inherit;
    text-decoration: none;
    pointer-events: auto;
  }

  .global-beian-footer a:hover {
    color: rgb(0 0 0 / 85%);
  }
</style>
