import { ref } from 'vue';
import { defineStore } from 'pinia';
import { useLockscreenStore } from './lockscreen';
import { useSSEStore } from './sse';
import type { RouteRecordRaw } from 'vue-router';
import { store } from '@/store';
import Api from '@/api/';
import { resetRouter } from '@/router';
import { generateDynamicRoutes } from '@/utils/permissionUtils.ts';

export const useUserStore = defineStore(
  'user',
  () => {
    const sseStore = useSSEStore();
    const lockscreenStore = useLockscreenStore();
    const token = ref<string>();
    const perms = ref<string[]>([]);
    const menus = ref<RouteRecordRaw[]>([]);
    const userInfo = ref<Partial<API.UserEntity>>({});
    const userType = ref<number>(0);
    const userID = ref<number>();
    const adminID = ref<number>();

    const sortMenus = (menus: RouteRecordRaw[] = []) => {
      return menus
        .filter((n) => {
          const flag = !n.meta?.hideInMenu;
          if (flag && n.children?.length) {
            n.children = sortMenus(n.children);
          }
          return flag;
        })
        .sort((a, b) => ~~Number(a.meta?.orderNo) - ~~Number(b.meta?.orderNo));
    };

    /** 清空登录态(token、userInfo...) */
    const clearLoginStatus = () => {
      token.value = '';
      perms.value = [];
      menus.value = [];
      userInfo.value = {};
      userType.value = 0;
      userID.value = undefined;
      adminID.value = undefined;
      resetRouter();
      setTimeout(() => {
        localStorage.clear();
      });
    };
    /** 登录成功保存token */
    const setToken = (_token: string) => {
      token.value = _token;
    };
    const setUserType = (_userType: number) => {
      userType.value = _userType;
      console.log('userType', userType);
    };
    const setLoginIdentity = (data: API.LoginResponse) => {
      userID.value = data.userID;
      adminID.value = data.adminID;
    };
    /** 登录 */
    const login = async (params: API.LoginDto) => {
      const data =
        params.userType === 1
          ? await Api.auth.authLogin(params)
          : await Api.auth.userLogin({
              userPhone: params.adminPhone,
              password: params.password,
            });
      console.log('登录成功');
      console.log(data);

      if (data.code == 200) {
        setToken(data.token);
        setUserType(data.userType ?? params.userType ?? 0);
        setLoginIdentity(data);
        await afterLogin(data.userType ?? params.userType ?? 0);
        lockscreenStore.setLock(false);
        lockscreenStore.saveLoginPwd(params.password);
      } else {
        return Promise.reject(new Error(data.message));
      }
    };
    /** 登录成功之后, 获取用户信息以及生成权限路由 */
    const afterLogin = async (userType: number) => {
      try {
        // const { accountProfile } = Api.account;
        // const wsStore = useWsStore();
        // const userInfoData = await accountProfile();

        // userInfo.value = userInfoData;
        await fetchPermsAndMenus(userType);
        sseStore.initServerMsgListener();
      } catch (error) {
        return Promise.reject(error);
        // return logout();
      }
    };
    /** 获取权限及菜单 */
    const fetchPermsAndMenus = async (userType: number) => {
      // const { accountPermissions } = Api.account;
      // const wsStore = useWsStore();
      // const [permsData] = await Promise.all([accountPermissions()]);
      // perms.value = permsData;
      const result = generateDynamicRoutes(userType);
      menus.value = sortMenus(result);
    };
    /** 登出 */
    const logout = async () => {
      // await Api.account.accountLogout();
      sseStore.closeEventSource();
      clearLoginStatus();
    };
    /** 注册 */
    const register = async (params: API.RegisterDto) => {
      const data =
        params.userType === 1
          ? await Api.auth.authRegister(params)
          : await Api.auth.userRegister({
              username: params.adminName,
              userPhone: params.adminPhone,
              password: params.password,
            });
      console.log(data);

      if (data.code != 200) {
        return Promise.reject(new Error(data.message));
      }
    };

    return {
      token,
      perms,
      menus,
      userInfo,
      userType,
      userID,
      adminID,
      login,
      afterLogin,
      logout,
      clearLoginStatus,
      fetchPermsAndMenus,
      register,
    };
  },
  {
    persist: {
      pick: ['token', 'userType', 'userID', 'adminID'],
    },
  },
);

// 在组件setup函数外使用
export function useUserStoreWithOut() {
  return useUserStore(store);
}
