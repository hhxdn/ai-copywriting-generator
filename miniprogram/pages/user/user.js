const request = require('../../utils/request')
const app = getApp()

Page({
  data: {
    userInfo: null,
    quota: {
      availableCount: 0,
      dailyLimit: 5,
      dailyUsed: 0,
      adCountToday: 0
    },
    isVip: false
  },

  onShow() {
    if (app.globalData.token) {
      this.loadUserInfo()
      this.loadQuota()
    }
  },

  async onLogin() {
    try {
      const res = await wx.login()
      const loginRes = await request.post('/auth/login', {
        code: res.code
      })

      app.globalData.token = loginRes.token
      app.globalData.userInfo = loginRes.user
      wx.setStorageSync('token', loginRes.token)

      this.setData({
        userInfo: loginRes.user
      })

      wx.showToast({
        title: '登录成功',
        icon: 'success'
      })

      this.loadQuota()
    } catch (err) {
      console.error(err)
    }
  },

  async loadUserInfo() {
    try {
      const userInfo = await request.get('/user/info')
      this.setData({
    userInfo,
        isVip: userInfo.userType > 0
      })
    } catch (err) {
      console.error(err)
    }
  },

  async loadQuota() {
    try {
      const quota = await request.get('/user/quota')
      this.setData({ quota })
    } catch (err) {
      console.error(err)
    }
  },

  async onWatchAd() {
    try {
      await request.post('/user/ad-reward')
   wx.showToast({
        title: '获得3次生成次数',
        icon: 'success'
      })
      this.loadQuota()
    } catch (err) {
      console.error(err)
    }
  },

  onOpenVip() {
    wx.showToast({
      title: '会员功能开发中',
      icon: 'none'
    })
  },

  onLogout() {
    wx.showModal({
      title: '提示',
      content: '确定要退出登录吗?',
   success: (res) => {
        if (res.confirm) {
        app.globalData.token = null
          app.globalData.userInfo = null
     wx.removeStorageSync('token')
          this.setData({
            userInfo: null,
            quota: {
              availableCount: 0,
              dailyLimit: 5,
              dailyUsed: 0,
              adCountToday: 0
            }
        })
          wx.showToast({
            title: '已退出登录',
            icon: 'success'
          })
        }
      }
    })
  }
})
