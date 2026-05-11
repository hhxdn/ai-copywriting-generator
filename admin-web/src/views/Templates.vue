<template>
  <div>
    <el-card>
      <el-button type="primary" @click="handleAdd">新增模板</el-button>
    </el-card>

    <el-card style="margin-top: 20px">
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="模板标题" />
        <el-table-column prop="categoryName" label="分类" />
        <el-table-column prop="isVip" label="会员专属">
          <template #default="{ row }">
            <el-tag v-if="row.isVip === 1" type="warning">是</el-tag>
        <el-tag v-else>否</el-tag>
          </template>
      </el-table-column>
        <el-table-column prop="useCount" label="使用次数" />
        <el-table-column prop="status" label="状态">
          <template #default="{ row }">
            <el-switch v-model="row.status" :active-value="1" :inactive-value="0" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200">
          <template #default="{ row }">
            <el-button link type="primary" size="small">编辑</el-button>
            <el-button link type="danger" size="small">删除</el-button>
      </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'

const loading = ref(false)
const tableData = ref([])

const fetchData = async () => {
  loading.value = true
  setTimeout(() => {
    tableData.value = [
      { id: 1, title: '小红书种草文案', categoryName: '自媒体', isVip: 0, useCount: 1250, status: 1 },
      { id: 2, title: '商品详情页文案', categoryName: '电商', isVip: 1, useCount: 890, status: 1 }
    ]
    loading.value = false
  }, 500)
}

const handleAdd = () => {
  ElMessage.info('新增模板功能开发中')
}

onMounted(() => {
  fetchData()
})
</script>
