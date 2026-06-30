import router from './router'
import store from './store'
import { getToken } from '@/utils/auth'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

NProgress.configure({ showSpinner: false })

const whiteList = ['/login']

router.beforeEach(async(to, from, next) => {
  NProgress.start()

  const hasToken = getToken()

  if (hasToken) {
    if (to.path === '/login') {
      next({ path: '/' })
      NProgress.done()
      return
    }

    const hasRoles = store.getters.roles && store.getters.roles.length > 0
    const hasAddRoutes =
      store.state.permission.addRoutes &&
      store.state.permission.addRoutes.length > 0

    if (hasRoles && hasAddRoutes) {
      next()
    } else {
      try {
        const res = await store.dispatch('user/getInfo')

        const accessRoutes = await store.dispatch(
          'permission/generateRoutes',
          res.roles
        )

        router.addRoutes(accessRoutes)
        router.addRoutes([{ path: '*', redirect: '/404', hidden: true }])

        next({ ...to, replace: true })
      } catch (error) {
        await store.dispatch('user/resetToken')
        next('/login')
        NProgress.done()
      }
    }
  } else {
    if (whiteList.includes(to.path)) {
      next()
    } else {
      next('/login')
      NProgress.done()
    }
  }
})

router.afterEach(() => {
  NProgress.done()
})