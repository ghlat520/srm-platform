import { createRouter, createWebHistory } from 'vue-router'
import { getToken } from '@/utils/auth'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { title: '登录', hidden: true }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '首页仪表盘', icon: 'Odometer', affix: true }
      }
    ]
  },
  {
    path: '/system',
    component: () => import('@/layout/index.vue'),
    meta: { title: '系统管理', icon: 'Setting' },
    children: [
      {
        path: 'users',
        name: 'SystemUsers',
        component: () => import('@/views/system/user/index.vue'),
        meta: { title: '用户管理', permission: ['user:view'] }
      },
      {
        path: 'roles',
        name: 'SystemRoles',
        component: () => import('@/views/system/role/index.vue'),
        meta: { title: '角色管理', permission: ['role:view'] }
      },
      {
        path: 'menus',
        name: 'SystemMenus',
        component: () => import('@/views/system/menu/index.vue'),
        meta: { title: '菜单管理', permission: ['menu:view'] }
      },
      {
        path: 'org-units',
        name: 'SystemOrg',
        component: () => import('@/views/system/dept/index.vue'),
        meta: { title: '组织架构', permission: ['org:view'] }
      },
      {
        path: 'dict',
        name: 'SystemDict',
        component: () => import('@/views/system/dict/index.vue'),
        meta: { title: '数据字典', permission: ['dict:view'] }
      },
      {
        path: 'audit-logs',
        name: 'AuditLogs',
        component: () => import('@/views/system/auditlog/index.vue'),
        meta: { title: '操作日志', permission: ['audit:view'] }
      }
    ]
  },
  {
    path: '/supplier',
    component: () => import('@/layout/index.vue'),
    meta: { title: '供应商管理', icon: 'OfficeBuilding' },
    children: [
      {
        path: 'list',
        name: 'SupplierList',
        component: () => import('@/views/supplier/list/index.vue'),
        meta: { title: '供应商列表', permission: ['supplier:view'] }
      },
      {
        path: 'create',
        name: 'SupplierCreate',
        component: () => import('@/views/supplier/register/index.vue'),
        meta: { title: '新增供应商', hidden: true, permission: ['supplier:create'] }
      },
      {
        path: ':id/edit',
        name: 'SupplierEdit',
        component: () => import('@/views/supplier/register/index.vue'),
        meta: { title: '编辑供应商', hidden: true, permission: ['supplier:edit'] }
      },
      {
        path: 'review',
        name: 'SupplierReview',
        component: () => import('@/views/supplier/review/index.vue'),
        meta: { title: '注册审核', permission: ['supplier:approve'] }
      },
      {
        path: 'category',
        name: 'SupplierCategory',
        component: () => import('@/views/supplier/category/index.vue'),
        meta: { title: '分类分级', permission: ['supplier:edit'] }
      },
      {
        path: 'blacklist',
        name: 'SupplierBlacklist',
        component: () => import('@/views/supplier/blacklist/index.vue'),
        meta: { title: '黑名单管理', permission: ['supplier:approve'] }
      }
    ]
  },
  {
    path: '/purchase',
    component: () => import('@/layout/index.vue'),
    meta: { title: '采购订单', icon: 'Document' },
    children: [
      {
        path: 'requisition',
        name: 'Requisition',
        component: () => import('@/views/purchase/requisition/index.vue'),
        meta: { title: '需求提报', permission: ['po:create'] }
      },
      {
        path: 'orders',
        name: 'OrderList',
        component: () => import('@/views/purchase/order/index.vue'),
        meta: { title: '采购订单列表', permission: ['po:view'] }
      },
      {
        path: 'orders/create',
        name: 'OrderCreate',
        component: () => import('@/views/purchase/order/create.vue'),
        meta: { title: '创建采购订单', hidden: true, permission: ['po:create'] }
      },
      {
        path: 'orders/:id',
        name: 'OrderDetail',
        component: () => import('@/views/purchase/order/detail.vue'),
        meta: { title: '订单详情', hidden: true, permission: ['po:view'] }
      }
    ]
  },
  {
    path: '/receiving',
    component: () => import('@/layout/index.vue'),
    meta: { title: '收货质检', icon: 'Box' },
    children: [
      {
        path: 'asn',
        name: 'ASN',
        component: () => import('@/views/receiving/asn/index.vue'),
        meta: { title: '送货通知', permission: ['receiving:view'] }
      },
      {
        path: 'confirm',
        name: 'ReceiptConfirm',
        component: () => import('@/views/receiving/receipt/index.vue'),
        meta: { title: '收货确认', permission: ['receiving:create'] }
      },
      {
        path: 'inspection-templates',
        name: 'InspectionTemplates',
        component: () => import('@/views/receiving/template/index.vue'),
        meta: { title: '质检模板', permission: ['inspection:view'] }
      },
      {
        path: 'inspections',
        name: 'Inspections',
        component: () => import('@/views/receiving/inspection/index.vue'),
        meta: { title: '质检记录', permission: ['inspection:view'] }
      },
      {
        path: 'returns',
        name: 'Returns',
        component: () => import('@/views/receiving/return/index.vue'),
        meta: { title: '退货管理', permission: ['receiving:create'] }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/dashboard'
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

// Navigation guard
router.beforeEach(async (to, from, next) => {
  const token = getToken()

  if (to.path === '/login') {
    if (token) {
      next('/dashboard')
    } else {
      next()
    }
    return
  }

  if (!token) {
    next(`/login?redirect=${to.path}`)
    return
  }

  const userStore = useUserStore()
  if (!userStore.userInfo) {
    try {
      await userStore.fetchProfile()
    } catch {
      userStore.resetState()
      next(`/login?redirect=${to.path}`)
      return
    }
  }

  next()
})

export default router
