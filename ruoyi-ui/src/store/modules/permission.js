import auth from '@/plugins/auth'
import router, { constantRoutes, dynamicRoutes } from '@/router'
import { getRouters } from '@/api/menu'
import Layout from '@/layout/index'
import ParentView from '@/components/ParentView'
import InnerLink from '@/layout/components/InnerLink'

const permission = {
  state: {
    routes: [],
    addRoutes: [],
    defaultRoutes: [],
    topbarRouters: [],
    sidebarRouters: []
  },
  mutations: {
    SET_ROUTES: (state, routes) => {
      state.addRoutes = routes
      state.routes = constantRoutes.concat(routes)
    },
    SET_DEFAULT_ROUTES: (state, routes) => {
      state.defaultRoutes = constantRoutes.concat(routes)
    },
    SET_TOPBAR_ROUTES: (state, routes) => {
      state.topbarRouters = routes
    },
    SET_SIDEBAR_ROUTERS: (state, routes) => {
      state.sidebarRouters = routes
    },
  },
  actions: {
    // 生成路由
    GenerateRoutes({ commit }) {
      return new Promise((resolve, reject) => {
        // 向后端请求路由数据
        getRouters().then(res => {
          try {
            let sdata = JSON.parse(JSON.stringify(res.data))
            let rdata = JSON.parse(JSON.stringify(res.data))
            
            // 过滤菜单 - 只保留任务相关
            sdata = filterTaskMenus(sdata)
            rdata = filterTaskMenus(rdata)
            
            const sidebarRoutes = filterAsyncRouter(sdata)
            const rewriteRoutes = filterAsyncRouter(rdata, false, true)
            const asyncRoutes = filterDynamicRoutes(dynamicRoutes)
            
            rewriteRoutes.push({ path: '*', redirect: '/404', hidden: true })
            router.addRoutes(asyncRoutes)
            commit('SET_ROUTES', rewriteRoutes)
            commit('SET_SIDEBAR_ROUTERS', constantRoutes.concat(sidebarRoutes))
            commit('SET_DEFAULT_ROUTES', sidebarRoutes)
            commit('SET_TOPBAR_ROUTERS', sidebarRoutes)
            resolve(rewriteRoutes)
          } catch (e) {
            console.error('路由处理出错:', e)
            reject(e)
          }
        }).catch(error => {
          console.error('获取路由失败:', error)
          reject(error)
        })
      })
    }
  }
}

// 只保留任务管理菜单 - 严格过滤
function filterTaskMenus(routes) {
  if (!routes || !Array.isArray(routes)) return []
  
  // 保留的菜单关键词
  const allowedPaths = ['task', 'checkin', 'index', 'user', 'mobile']
  
  return routes.filter(route => {
    const path = (route.path || '').toLowerCase()
    const component = (route.component || '').toLowerCase()
    const name = (route.name || '').toLowerCase()
    
    // 检查是否包含允许的关键词
    const isAllowed = allowedPaths.some(keyword => 
      path.includes(keyword) || 
      component.includes(keyword) || 
      name.includes(keyword)
    )
    
    // 排除系统管理、监控、工具等
    const isExcluded = 
      path.includes('system') || 
      path.includes('monitor') || 
      path.includes('tool') ||
      path.includes('gen') ||
      component.includes('system') ||
      component.includes('monitor') ||
      component.includes('tool') ||
      name.includes('系统') ||
      name.includes('监控') ||
      name.includes('工具')
    
    if (isAllowed && !isExcluded) {
      // 递归过滤子菜单
      if (route.children && route.children.length > 0) {
        route.children = filterTaskMenus(route.children)
      }
      return true
    }
    
    return false
  })
}

// 遍历后台传来的路由字符串，转换为组件对象
function filterAsyncRouter(asyncRouterMap, lastRouter = false, type = false) {
  if (!asyncRouterMap) return []
  
  return asyncRouterMap.filter(route => {
    if (type && route.children) {
      route.children = filterChildren(route.children)
    }
    if (route.component) {
      // Layout ParentView 组件特殊处理
      if (route.component === 'Layout') {
        route.component = Layout
      } else if (route.component === 'ParentView') {
        route.component = ParentView
      } else if (route.component === 'InnerLink') {
        route.component = InnerLink
      } else {
        route.component = loadView(route.component)
      }
    }
    if (route.children != null && route.children && route.children.length) {
      route.children = filterAsyncRouter(route.children, route, type)
    } else {
      delete route['children']
      delete route['redirect']
    }
    return true
  })
}

function filterChildren(childrenMap, lastRouter = false) {
  var children = []
  if (!childrenMap) return children
  childrenMap.forEach(el => {
    el.path = lastRouter ? lastRouter.path + '/' + el.path : el.path
    if (el.children && el.children.length && el.component === 'ParentView') {
      children = children.concat(filterChildren(el.children, el))
    } else {
      children.push(el)
    }
  })
  return children
}

// 动态路由遍历，验证是否具备权限
export function filterDynamicRoutes(routes) {
  const res = []
  if (!routes) return res
  routes.forEach(route => {
    if (route.permissions) {
      if (auth.hasPermiOr(route.permissions)) {
        res.push(route)
      }
    } else if (route.roles) {
      if (auth.hasRoleOr(route.roles)) {
        res.push(route)
      }
    }
  })
  return res
}

export const loadView = (view) => {
  if (process.env.NODE_ENV === 'development') {
    return (resolve) => require([`@/views/${view}`], resolve)
  } else {
    // 使用 import 实现生产环境的路由懒加载
    return () => import(`@/views/${view}`)
  }
}

export default permission
