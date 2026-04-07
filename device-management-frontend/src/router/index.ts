
import { createRouter, createWebHistory } from 'vue-router';
import { useUserStore } from '@/stores/user';
import { ElMessage } from 'element-plus';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/login'
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue')
    },
    {
      path: '/dashboard',
      name: 'Dashboard',
      component: () => import('@/views/Dashboard.vue'),
      meta: { requiresAuth: true },
      redirect: '/dashboard/overview',
      children: [
        {
          path: 'overview',
          name: 'Overview',
          component: () => import('@/views/dashboard/Overview.vue')
        },
        // 设备管理
        {
          path: 'devices',
          name: 'DeviceList',
          component: () => import('@/views/dashboard/DeviceList.vue')
        },
        {
          path: 'devices/create',
          name: 'DeviceCreate',
          component: () => import('@/views/dashboard/DeviceForm.vue'),
          meta: { requiresAdmin: true }
        },
        {
          path: 'devices/edit/:id',
          name: 'DeviceEdit',
          component: () => import('@/views/dashboard/DeviceForm.vue'),
          meta: { requiresAdmin: true }
        },
        {
          path: 'devices/detail/:id',
          name: 'DeviceDetail',
          component: () => import('@/views/dashboard/DeviceDetail.vue'),
          props: (route) => ({ id: route.params.id })
        },
        // 借用管理
        {
          path: 'borrow/apply',
          name: 'BorrowApply',
          component: () => import('@/views/dashboard/BorrowApply.vue')
        },
        {
          path: 'borrow/records',
          name: 'BorrowRecords',
          component: () => import('@/views/dashboard/BorrowRecords.vue')
        },
        
        // 维修管理
        {
          path: 'maintenance',
          name: 'MaintenanceManagement',
          component: () => import('@/views/dashboard/MaintenanceManagement.vue')
        },
        // 系统管理
        {
          path: 'categories',
          name: 'CategoryManagement',
          component: () => import('@/views/dashboard/CategoryManagement.vue'),
          meta: { requiresAdmin: true }
        },
        {
          path: 'manufacturers',
          name: 'ManufacturerManagement',
          component: () => import('@/views/dashboard/ManufacturerManagement.vue'),
          meta: { requiresAdmin: true }
        },
        {
          path: 'users',
          name: 'UserManagement',
          component: () => import('@/views/dashboard/UserManagement.vue'),
          meta: { requiresAdmin: true }
        },
        // 报表管理
        {
          path: 'reports',
          name: 'ReportManagement',
          component: () => import('@/views/dashboard/ReportManagement.vue'),
          redirect: '/dashboard/reports/borrow',
          children: [
            {
              path: 'borrow',
              name: 'BorrowReport',
              component: () => import('@/views/dashboard/reports/BorrowReport.vue')
            },
            {
              path: 'maintenance',
              name: 'MaintenanceReport',
              component: () => import('@/views/dashboard/reports/MaintenanceReport.vue')
            },
            {
              path: 'device-utilization',
              name: 'DeviceUtilizationReport',
              component: () => import('@/views/dashboard/reports/DeviceUtilizationReport.vue')
            }
          ]
        },
        //系统维护管理
        {
          path: 'system-maintenance',
          name: 'SystemMaintenance',
          component: () => import('@/views/dashboard/SystemMaintenance.vue'),
          meta: { requiresAdmin: true }
        },
        {
          path: 'system-config',
          name: 'SystemConfig',
          component: () => import('@/views/dashboard/SystemConfig.vue'),
          meta: { requiresAdmin: true }
        }
      ]
    },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/dashboard/overview'
    }
  ]
});

// 路由守卫
router.beforeEach((to, from, next) => {
  const userStore = useUserStore();
  
  // 检查是否需要登录
  if (to.meta.requiresAuth && !userStore.isLoggedIn()) {
    next('/login');
    return;
  }

  // 检查是否需要管理员权限
  if (to.meta.requiresAdmin && !userStore.isAdmin()) {
    ElMessage.warning('您没有权限访问此页面');
    next('/dashboard/overview');
    return;
  }

  // 已登录用户访问登录页，重定向到首页
  if (to.path === '/login' && userStore.isLoggedIn()) {
    next('/dashboard/overview');
    return;
  }

  next();
});

export default router;