const request = require('../../utils/request')

Page({
  data: {
    categories: [],
    activeCategory: null,
    templates: []
  },

  onLoad(options) {
    if (options.categoryId) {
      this.setData({
        activeCategory: parseInt(options.categoryId)
      })
    }
    this.loadCategories()
    this.loadTemplates()
  },

  async loadCategories() {
    const categories = [
      { id: 1, name: '自媒体' },
      { id: 2, name: '电商' },
      { id: 3, name: '办公' },
      { id: 4, name: '生活' },
      { id: 5, name: '职场' },
      { id: 6, name: '探店' }
    ]
    this.setData({ categories })
  },
  async loadTemplates() {
    try {
    const params = {}
      if (this.data.activeCategory) {
        params.categoryId = this.data.activeCategory
      }
      const templates = await request.get('/template/list', params)
      this.setData({ templates })
    } catch (err) {
      console.error(err)
    }
  },

  onCategoryChange(e) {
    const categoryId = e.currentTarget.dataset.id
    this.setData({
      activeCategory: categoryId
    })
    this.loadTemplates()
  },

  onTemplateTap(e) {
    const templateId = e.currentTarget.dataset.id
    wx.navigateTo({
      url: `/pages/generate/generate?templateId=${templateId}`
    })
  }
})
