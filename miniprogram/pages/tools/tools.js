Page({
  data: {
    tools: [
      { type: 'polish', name: '文案润色', desc: '优化文案表达,提升专业度', icon: '✨' },
      { type: 'expand', name: '内容扩写', desc: '将简短内容扩展为详细文案', icon: '📝' },
      { type: 'simplify', name: '内容精简', desc: '提炼核心内容,删除冗余', icon: '✂️' },
      { type: 'continue', name: '智能续写', desc: '根据已有内容智能续写', icon: '➕' },
      { type: 'imitate', name: '爆款仿写', desc: '分析爆款文案结构生成', icon: '🔥' },
      { type: 'reduce', name: '内容降重', desc: '保持原意降低重复率', icon: '🔄' },
      { type: 'name', name: '智能起名', desc: '为品牌产品生成创意名称', icon: '💡' },
      { type: 'keywords', name: '关键词提取', desc: '提取文案核心关键词', icon: '🔑' }
    ]
  },

  onToolTap(e) {
    const toolType = e.currentTarget.dataset.type
    wx.navigateTo({
      url: `/pages/tool-detail/tool-detail?type=${toolType}`
    })
  }
})
