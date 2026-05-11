const request = require('../../utils/request')

Page({
  data: {
    inputContent: '',
    style: '活泼',
    wordCount: 300,
    styles: ['正式', '活泼', '专业', '幽默', '煽情'],
    wordCounts: [100, 300, 500, 1000],
    result: '',
    loading: false
  },

  onInputChange(e) {
    this.setData({
      inputContent: e.detail.value
    })
  },

  onStyleChange(e) {
    this.setData({
      style: this.data.styles[e.detail.value]
    })
  },

  onWordCountChange(e) {
    this.setData({
      wordCount: this.data.wordCounts[e.detail.value]
    })
  },

  async onGenerate() {
    if (!this.data.inputContent.trim()) {
      wx.showToast({
        title: '请输入内容',
        icon: 'none'
      })
      return
    }

    this.setData({ loading: true })

    try {
      const result = await request.post('/generation/custom', {
      inputContent: this.data.inputContent,
        style: this.data.style,
        wordCount: this.data.wordCount
    })

      this.setData({
        result,
        loading: false
    })

      wx.showToast({
        title: '生成成功',
        icon: 'success'
      })
    } catch (err) {
      this.setData({ loading: false })
    }
  },

  onCopy() {
    wx.setClipboardData({
      data: this.data.result,
      success: () => {
        wx.showToast({
        title: '已复制',
        icon: 'success'
        })
      }
    })
  }
})
