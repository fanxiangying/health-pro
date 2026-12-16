//引入Vue
import Vue from 'vue'
//引入路由
import VueRouter from 'vue-router'
import AgePieChart from '@/components/AgePieChart.vue';


/*route:单个路由信息
routes:多个路由信息(路由数组)
router:路由器
*/

//注册(使用)
Vue.use(VueRouter)

//配置路由数组
const routes = [
  {
    path: '/',
    redirect: '/login'
  },
  {
    path: '/home',
    component: () => import('@/pages/Home.vue')
  },
  {
    path: "/login",
    component: () => import("@/pages/LoginView.vue")
  }, {
    path: "/enroll",
    component: () => import("@/pages/EnrollView.vue")
  }, {
    path: '/profile',
    component: () => import('@/pages/Profile.vue')
  }, {
    path: "/main", component: () => import("@/pages/MainView.vue"),
    children: [
      { path: "user", component: () => import("@/pages/UserView.vue") },
      { path: "admin", component: () => import("@/pages/AdminView.vue") },
      { path: "item", component: () => import("@/pages/ItemView.vue") },
      { path: "project", component: () => import("@/pages/ProjectView.vue") },
      { path: "dept", component: () => import("@/pages/DeptView.vue") },
      { path: "stat", component: () => import("@/pages/OperationStatistics.vue") }
    ]
  },
  {
    path: '/order/create',
    component: () => import('@/pages/OrderCreate.vue')
  },
  {
    path: '/order/list',
    component: () => import('@/pages/OrderList.vue')
  },
  { path: "/pay", component: () => import("@/pages/AlipayView.vue") },
  { path: "/doctor/check", component: () => import("@/pages/DoctorView.vue") }
]

//创建路由器
const router = new VueRouter({
  routes
})

router.beforeEach((to, from, next) => {
  const admin = JSON.parse(localStorage.getItem('admin') || 'null')
  const user = JSON.parse(localStorage.getItem('user') || 'null')

  const whiteList = ['/login', '/enroll']
  if (whiteList.includes(to.path)) {
    return next()
  }

  // 后台路由：必须管理员
  if (to.path.startsWith('/main')) {
    if (admin) return next()
    Vue.prototype.$message.warning('请先登录')
    return next('/login')
  }
  // 前台路由：必须用户
  // 这里把你前台相关页面都纳入（按你现有路由：/home /profile /order /pay /doctor 等）
  const userRoutes = ['/home', '/profile', '/order', '/pay', '/doctor']
  if (userRoutes.some(prefix => to.path.startsWith(prefix))) {
    if (user) return next()
    Vue.prototype.$message.warning('请先登录')
    return next('/login')
  }
  // 其它页面：只要任意登录态存在就放行
  if (admin || user) return next()
  Vue.prototype.$message.warning('请先登录')
  return next('/login')
})


//暴露
export default router
