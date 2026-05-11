const request = require('../../utils/request')
Page({
  data: {
    activeTab: 0,
    records: [],
    page: 1,
    size: 20
  },

  onLoad() {
    this.loadRecords()
  },

  onTabChange(e) {
    const index = e.currentTarget.dataset.index
  this.setData({
      activeTab: index,
      page: 1,
      records: []
    })
    this.loadRecords()
  },

  async loadRecords() {
    try {
      const url = this.data.activeTab === 0 ? '/record/list' : '/record/favorite'
      const res = await request.get(url, {
        page: this.data.page,
        size: this.data.size
      })

      const records = res.records.map(item => ({
        ...item,
        typeText: this.getTypeText(item.generationType),
      createTime: this.formatTime(item.createTime)
      }))

   this.setData({
        records: this.data.page === 1 ? records : [...this.data.records, ...records]
      })
    } catch (err) {
      console.error(err)
    }
  },

  getTypeText(type) {
    const map = {
      1: '模板生成',
      2: '自定义生成',
      3: 'AI工具'
    }
    return map[type] || '未知'
  },

  formatTime(time) {
    return time.replace('T', ' ').substring(0, 16)
  },

  onCopy(e) {
    const content = e.currentTarget.dataset.content
    wx.setClipboardData({
      data: content,
      success: () => {
     wx.showToast({
          title: '已复制',
          icon: 'success'
        })
      }
    })
  },

  async onToggleFavorite(e) {
    const id = e.currentTarget.dataset.id
    try {
      await request.post(`/record/${id}/favorite`)
      this.setData({
        page: 1,
        records: []
      })
      this.loadRecords()
  } catch (err) {
      console.error(err)
    }
  },

  onReachBottom() {
    this.setData({
      page: this.data.page + 1
    })
    this.loadRecords()
  }
})
