import Vue from 'vue'
import Router from 'vue-router'
import Layout from '@/layout'

Vue.use(Router)

/**
 * ===============================
 * 公共路由（固定加载）
 * ===============================
 */
export const constantRoutes = [

  {
    path: '/login',
    component: () => import('@/views/login/index'),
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
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index'),
        meta: { title: '首页', icon: 'el-icon-s-home' }
      }
    ]
  }

]

/**
 * ===============================
 * 权限路由（动态加载）
 * ===============================
 */
export const asyncRoutes = [

  /* ================= 管理员 ================= */
  {
    path: '/admin',
    component: Layout,
    redirect: '/admin/statistics',
    alwaysShow: true,
    meta: { title: '系统管理', icon: 'el-icon-setting', roles: ['ADMIN'] },
    children: [
      {
        path: 'statistics',
        name: 'AdminStatistics',
        component: () => import('@/views/admin/statistics/index'),
        meta: { title: '系统统计', icon: 'el-icon-data-analysis' }
      },
      {
        path: 'user',
        name: 'AdminUser',
        component: () => import('@/views/admin/user/index'),
        meta: { title: '用户管理', icon: 'el-icon-user' }
      },
      {
        path: 'pet',
        name: 'AdminPet',
        component: () => import('@/views/admin/pet/index'),
        meta: { title: '宠物管理', icon: 'el-icon-star-on' }
      },
      {
        path: 'drug',
        name: 'AdminDrug',
        component: () => import('@/views/admin/drug/index'),
        meta: { title: '药品管理', icon: 'el-icon-medal' }
      },
      {
        path: 'drug/log/:drugId',
        name: 'AdminDrugLog',
        component: () => import('@/views/admin/drug/log'),
        hidden: true,
        meta: { title: '库存日志', activeMenu: '/admin/drug' }
      },
      {
        path: 'schedule',
        name: 'AdminSchedule',
        component: () => import('@/views/admin/schedule/index'),
        meta: { title: '医生排班', icon: 'el-icon-date' }
      }
    ]
  },

  /* ================= 主人 ================= */
  {
    path: '/owner',
    component: Layout,
    redirect: '/owner/pet',
    alwaysShow: true,
    meta: { title: '宠物主人中心', icon: 'el-icon-s-custom', roles: ['OWNER'] },
    children: [
      {
        path: 'pet',
        name: 'OwnerPet',
        component: () => import('@/views/owner/pet/index'),
        meta: { title: '我的宠物', icon: 'el-icon-star-off' }
      },
      {
        path: 'appointment',
        name: 'OwnerAppointment',
        component: () => import('@/views/owner/appointment/index'),
        meta: { title: '在线预约', icon: 'el-icon-date' }
      },
      {
        path: 'medicalrecord',
        name: 'OwnerMedicalRecord',
        component: () => import('@/views/owner/medicalrecord/index'),
        meta: { title: '我的病例', icon: 'el-icon-document' }
      },
      {
        path: 'followup',
        name: 'OwnerFollowUp',
        component: () => import('@/views/owner/followup/index'),
        meta: { title: '我的回访', icon: 'el-icon-phone-outline' }
      }
    ]
  },

  /* ================= 医生 ================= */
  {
    path: '/doctor',
    component: Layout,
    redirect: '/doctor/appointment',
    alwaysShow: true,
    meta: { title: '医生工作台', icon: 'el-icon-user-solid', roles: ['DOCTOR', 'ADMIN'] },
    children: [
      {
        path: 'appointment',
        name: 'DoctorAppointment',
        component: () => import('@/views/doctor/appointment/index'),
        meta: { title: '预约列表', icon: 'el-icon-tickets' }
      },
      {
        path: 'medicalrecord',
        name: 'DoctorMedicalRecord',
        component: () => import('@/views/doctor/medicalRecord/index'),
        meta: { title: '病例管理', icon: 'el-icon-document-copy' }
      },
      {
        path: 'medicalrecord/history',
        name: 'DoctorMedicalRecordHistory',
        component: () => import('@/views/doctor/medicalRecord/history/index'),
        hidden: true,
        meta: { title: '历史病例', activeMenu: '/doctor/medicalrecord' }
      },
      {
        path: 'medicalrecord/detail',
        name: 'DoctorMedicalRecordDetail',
        component: () => import('@/views/doctor/medicalRecord/detail/index'),
        hidden: true,
        meta: { title: '病例详情', activeMenu: '/doctor/medicalrecord' }
      },
      {
        path: 'followup',
        name: 'DoctorFollowUp',
        component: () => import('@/views/followup/index'),
        meta: { title: '回访管理', icon: 'el-icon-phone-outline' }
      },
      {
        path: 'prescription/create',
        name: 'PrescriptionCreate',
        component: () => import('@/views/doctor/prescription/index'),
        hidden: true,
        meta: { title: '开具处方', activeMenu: '/doctor/medicalrecord' }
      },
      {
        path: 'prescription/detail/:id',
        name: 'PrescriptionDetail',
        component: () => import('@/views/doctor/prescription/detail/index'),
        hidden: true,
        meta: { title: '处方详情', noCache: true }
      },
      {
        path: 'schedule',
        name: 'DoctorSchedule',
        component: () => import('@/views/doctor/schedule/index'),
        meta: { title: '我的排班', icon: 'el-icon-date' }
      }
    ]
  },

  /* ================= 护士 ================= */
  {
    path: '/nurse',
    component: Layout,
    redirect: '/nurse/appointment',
    alwaysShow: true,
    meta: { title: '护士工作台', icon: 'el-icon-s-check', roles: ['NURSE', 'ADMIN'] },
    children: [
      {
        path: 'appointment',
        name: 'NurseAppointment',
        component: () => import('@/views/nurse/appointment/index'),
        meta: { title: '预约管理', icon: 'el-icon-tickets' }
      },
      {
        path: 'appointment/create',
        name: 'NurseAppointmentCreate',
        component: () => import('@/views/nurse/appointment/schedule'),
        hidden: true,
        meta: { title: '创建预约' }
      },
      {
        path: 'hospitalization',
        name: 'NurseHospitalization',
        component: () => import('@/views/nurse/hospitalization/index'),
        meta: { title: '住院管理', icon: 'el-icon-office-building' }
      },
      {
        path: 'drug',
        name: 'NurseDrug',
        component: () => import('@/views/nurse/drug/index'),
        meta: { title: '药品入库', icon: 'el-icon-box' }
      },
      {
        path: 'prescription',
        name: 'NursePrescription',
        component: () => import('@/views/nurse/prescription/index'),
        meta: { title: '发药管理', icon: 'el-icon-first-aid-kit' }
      },
      {
        path: 'invoice',
        name: 'NurseInvoice',
        component: () => import('@/views/nurse/invoice/index'),
        meta: { title: '药品结算', icon: 'el-icon-money' }
      }
    ]
  }
]

/**
 * ===============================
 * Router 实例
 * ===============================
 */
const createRouter = () =>
  new Router({
    mode: 'hash',
    scrollBehavior: () => ({ y: 0 }),
    routes: constantRoutes
  })

const router = createRouter()

/**
 * 动态添加权限路由
 */
export function addAsyncRoutes(routes) {
  routes.forEach(route => {
    router.addRoute(route)
  })

  router.addRoute({
    path: '*',
    redirect: '/404',
    hidden: true
  })
}

/**
 * 重置路由
 */
export function resetRouter() {
  const newRouter = createRouter()
  router.matcher = newRouter.matcher
}

export default router