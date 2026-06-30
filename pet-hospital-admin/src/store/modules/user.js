import { login, getUserInfo } from '@/api/auth'
import { getToken, setToken, removeToken } from '@/utils/auth'
import { resetRouter } from '@/router'

const getDefaultState = () => ({
  token: getToken(),
  name: '',
  roles: []
})

const state = getDefaultState()

const mutations = {
  RESET_STATE(state) {
    Object.assign(state, getDefaultState())
  },
  SET_TOKEN(state, token) {
    state.token = token
  },
  SET_NAME(state, name) {
    state.name = name
  },
  SET_ROLES(state, roles) {
    state.roles = roles
  }
}

const actions = {
  async login({ commit }, userInfo) {
    const res = await login(userInfo)
    const token = res.token
    setToken(token)
    commit('SET_TOKEN', token)
  },

  async getInfo({ commit }) {
    const res = await getUserInfo()
    const roles = (res.roles || []).map(r => String(r).toUpperCase())

    commit('SET_NAME', res.name)
    commit('SET_ROLES', roles)

    return {
      ...res,
      roles
    }
  },

  async logout({ commit, dispatch }) {
    removeToken()
    resetRouter()
    await dispatch('permission/resetRoutes', null, { root: true })
    commit('RESET_STATE')
  },

  async resetToken({ commit, dispatch }) {
    removeToken()
    resetRouter()
    await dispatch('permission/resetRoutes', null, { root: true })
    commit('RESET_STATE')
  }
}

export default {
  namespaced: true,
  state,
  mutations,
  actions
}