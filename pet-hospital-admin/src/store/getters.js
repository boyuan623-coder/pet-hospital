const getters = {

  // app
  sidebar: state => state.app.sidebar,
  device: state => state.app.device,

  // user
  token: state => state.user.token,
  name: state => state.user.name,
  roles: state => state.user.roles,

  // ⭐ 菜单来源
  routes: state => state.permission.routes,
  permission_routes: state => state.permission.routes
}

export default getters
