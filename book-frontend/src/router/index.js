import Vue from 'vue'
import Router from 'vue-router'

Vue.use(Router)

/* Layout */
import Layout from '@/layout'
export const constantRoutes = [
  {
    path: '/login',
    component: () => import('@/views/login/index'),
    hidden: true
  },

  {
    path: '/register',
    component: () => import('@/views/register/index'),
    hidden: true
  },

  {
    path: '/404',
    component: () => import('@/views/404'),
    hidden: true
  },

  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [{
      path: 'dashboard',
      name: 'Dashboard',
      component: () => import('@/views/dashboard/index'),
      meta: { title: '首页', icon: 'el-icon-s-grid' }
    }]
  }
]

/**
 * asyncRoutes
 * the routes that need to be dynamically loaded based on user roles
 */
export const asyncRoutes = [

  {
    path: '/other',
    name: 'Other',
    component: Layout,
    redirect: '/other/password',
    alwaysShow: true,
    meta: {
      title: '其他管理',
      icon: 'el-icon-setting'
    },
    children: [
      {
        path: 'password',
        name: 'Password',
        component: () => import('@/views/password/index'),
        meta: {
          title: '密码更改',
          icon: 'el-icon-unlock',
          roles: ['admin', 'risk', 'credit'],
          noCache: true
        }
      }
    ]
  },

  {
    path: '/system',
    name: 'System',
    component: Layout,
    redirect: '/system/user',
    alwaysShow: true,
    meta: {
      title: '系统管理',
      icon: 'el-icon-s-tools',
      roles: ['admin']
    },
    children: [
      {
        path: 'user',
        name: 'SysUser',
        component: () => import('@/views/system/user/index'),
        meta: {
          title: '用户管理',
          icon: 'el-icon-user',
          roles: ['admin'],
          noCache: true
        }
      },
      {
        path: 'role',
        name: 'SysRole',
        component: () => import('@/views/system/role/index'),
        meta: {
          title: '角色管理',
          icon: 'el-icon-s-custom',
          roles: ['admin'],
          noCache: true
        }
      },
      {
        path: 'config',
        name: 'SysConfig',
        component: () => import('@/views/system/config/index'),
        meta: {
          title: '参数配置',
          icon: 'el-icon-s-tools',
          roles: ['admin'],
          noCache: true
        }
      },
      {
        path: 'log',
        name: 'SysLog',
        component: () => import('@/views/system/log/index'),
        meta: {
          title: '操作日志',
          icon: 'el-icon-document-copy',
          roles: ['admin'],
          noCache: true
        }
      }
    ]
  },

  {
    path: '/risk',
    name: 'Risk',
    component: Layout,
    redirect: '/risk/review/list',
    alwaysShow: true,
    meta: {
      title: '风控管理',
      icon: 'el-icon-shield',
      roles: ['risk', 'admin']
    },
    children: [
      {
        path: 'review/list',
        name: 'RiskReviewList',
        component: () => import('@/views/risk/review/list'),
        meta: {
          title: '风控审核',
          icon: 'el-icon-check',
          roles: ['risk', 'admin'],
          noCache: true
        }
      },
      {
        path: 'review/detail/:id',
        name: 'RiskReviewDetail',
        component: () => import('@/views/risk/review/detail'),
        meta: {
          title: '审核详情',
          icon: 'el-icon-document',
          roles: ['risk', 'admin'],
          noCache: true
        },
        hidden: true
      },
      {
        path: 'ledger/list',
        name: 'RiskLedgerList',
        component: () => import('@/views/risk/ledger/list'),
        meta: {
          title: '风控台账',
          icon: 'el-icon-s-data',
          roles: ['risk', 'admin'],
          noCache: true
        }
      },
      {
        path: 'alert/list',
        name: 'RiskAlertList',
        component: () => import('@/views/risk/alert/list'),
        meta: {
          title: '预警处置',
          icon: 'el-icon-bell',
          roles: ['risk', 'admin'],
          noCache: true
        }
      },
      {
        path: 'alert/detail/:id',
        name: 'RiskAlertDetail',
        component: () => import('@/views/risk/alert/detail'),
        meta: {
          title: '预警详情',
          icon: 'el-icon-document',
          roles: ['risk', 'admin'],
          noCache: true
        },
        hidden: true
      },
      {
        path: 'writeoff/list',
        name: 'RiskWriteoffList',
        component: () => import('@/views/risk/writeoff/list'),
        meta: {
          title: '核销审批',
          icon: 'el-icon-delete',
          roles: ['risk', 'admin'],
          noCache: true
        }
      },
      {
        path: 'reassess',
        name: 'RiskReassess',
        component: () => import('@/views/risk/reassess/index'),
        meta: {
          title: '二次评估',
          icon: 'el-icon-refresh',
          roles: ['risk', 'admin'],
          noCache: true
        }
      }
    ]
  },

  {
    path: '/credit',
    name: 'Credit',
    component: Layout,
    redirect: '/credit/order/list',
    alwaysShow: true,
    meta: {
      title: '信贷业务',
      icon: 'el-icon-wallet',
      roles: ['credit', 'admin']
    },
    children: [
      {
        path: 'order/create',
        name: 'CreditOrderCreate',
        component: () => import('@/views/credit/order/create'),
        meta: {
          title: '贷前新增',
          icon: 'el-icon-plus',
          roles: ['credit', 'admin'],
          noCache: true
        }
      },
      {
        path: 'order/list',
        name: 'CreditOrderList',
        component: () => import('@/views/credit/order/list'),
        meta: {
          title: '贷中管理',
          icon: 'el-icon-menu',
          roles: ['credit', 'admin'],
          noCache: true
        }
      },
      {
        path: 'order/post',
        name: 'CreditOrderPost',
        component: () => import('@/views/credit/order/post'),
        meta: {
          title: '贷后管理',
          icon: 'el-icon-document-checked',
          roles: ['credit', 'admin'],
          noCache: true
        }
      },
      {
        path: 'order/detail/:id',
        name: 'CreditOrderDetail',
        component: () => import('@/views/credit/order/detail'),
        meta: {
          title: '订单详情',
          icon: 'el-icon-document',
          roles: ['credit', 'admin'],
          noCache: true
        },
        hidden: true
      },
      {
        path: 'material/upload',
        name: 'CreditMaterialUpload',
        component: () => import('@/views/credit/material/upload'),
        meta: {
          title: '材料上传',
          icon: 'el-icon-upload',
          roles: ['credit', 'admin'],
          noCache: true
        }
      }
    ]
  },

  {
    path: '/report',
    name: 'Report',
    component: Layout,
    redirect: '/report/business',
    alwaysShow: true,
    meta: {
      title: '数据报表',
      icon: 'el-icon-pie-chart',
      roles: ['admin', 'risk', 'credit']
    },
    children: [
      {
        path: 'business',
        name: 'BusinessReport',
        component: () => import('@/views/report/business'),
        meta: {
          title: '业务报表',
          icon: 'el-icon-bar-chart',
          roles: ['admin', 'credit'],
          noCache: true
        }
      },
      {
        path: 'risk',
        name: 'RiskReport',
        component: () => import('@/views/report/risk'),
        meta: {
          title: '风控报表',
          icon: 'el-icon-safety',
          roles: ['admin', 'risk'],
          noCache: true
        }
      },
      {
        path: 'screen',
        name: 'DashboardScreen',
        component: () => import('@/views/report/screen'),
        meta: {
          title: '可视化大屏',
          icon: 'el-icon-monitor',
          roles: ['admin'],
          noCache: true
        }
      }
    ]
  },

  { path: '*', redirect: '/404', hidden: true }
]

const createRouter = () => new Router({
  scrollBehavior: () => ({ y: 0 }),
  routes: constantRoutes
})

const router = createRouter()

export function resetRouter() {
  const newRouter = createRouter()
  router.matcher = newRouter.matcher
}

export default router
