const request = require('../../utils/request')

Page({
  data: {
    categories: [],
    hotTemplates: [],
    quota: {
      availableCount: 0,
      dailyLimit: 5,
      dailyUsed: 0
    }
  },

  onLoad() {
    this.loadData()
  },

  onShow() {
    this.loadQuota()
  },

  async loadData() {
    try {
      const categories = [
        { id: 1, name: '自媒体', icon: '📱' },
        { id: 2, name: '电商', icon: '🛒' },
        { id: 3, name: '办公', icon: '💼' },
        { id: 4, name: '生活', icon: '🏠' },
      { id: 5, name: '职场', icon: '👔' },
        { id: 6, name: '探店', icon: '🍔' }
      ]
      this.setData({ categories })

      const templates = await request.get('/template/list')
      this.setData({
        hotTemplates: templates.slice(0, 6)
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

  onCategoryTap(e) {
  const categoryId = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/templates/templates?categoryId=${categoryId}`
    })
  },

  onTemplateTap(e) {
    const templateId = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/generate/generate?templateId=${templateId}`
    })
  },

  onCustomGenerate() {
    wx.navigateTo({
      url: '/pages/generate/generate'
    })
  }
})
