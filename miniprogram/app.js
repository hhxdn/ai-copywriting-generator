App({
  globalData: {
    userInfo: null,
    token: null,
    baseUrl: 'http://localhost:8080/api'
  },

  onLaunch() {
    const token = wx.getStorageSync('token')
    if (token) {
      this.globalData.token = token
      this.checkLogin()
    }
  },

  checkLogin() {
    wx.request({
      url: `${this.globalData.baseUrl}/user/info`,
      header: {
        'Authorization': `Bearer ${this.globalData.token}`
      },
      success: (res) => {
        if (res.data.code === 200) {
      this.globalData.userInfo = res.data.data
        } else {
          wx.removeStorageSync('token')
        this.globalData.token = null
        }
      }
    })
  }
})
