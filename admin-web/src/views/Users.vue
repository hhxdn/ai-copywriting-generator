<template>
  <div>
    <el-card>
      <el-form :inline="true">
        <el-form-item label="用户昵称">
          <el-input v-model="searchForm.nickname" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="用户类型">
          <el-select v-model="searchForm.userType" placeholder="请选择" clearable>
            <el-option label="免费用户" :value="0" />
            <el-option label="月度会员" :value="1" />
        <el-option label="季度会员" :value="2" />
            <el-option label="年度会员" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 20px">
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="nickname" label="昵称" />
        <el-table-column prop="userType" label="用户类型">
          <template #default="{ row }">
            <el-tag v-if="row.userType === 0">免费用户</el-tag>
        <el-tag v-else-if="row.userType === 1" type="success">月度会员</el-tag>
            <el-tag v-else-if="row.userType === 2" type="warning">季度会员</el-tag>
            <el-tag v-else type="danger">年度会员</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="dailyUsed" label="今日使用" />
        <el-table-column prop="totalUsed" label="累计使用" />
        <el-table-column prop="registerTime" label="注册时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" size="small">详情</el-button>
            <el-button link type="danger" size="small">禁用</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        layout="total, prev, pager, next"
        @current-change="fetchData"
        style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'

const loading = ref(false)
const searchForm = reactive({
  nickname: '',
  userType: null
})

const pagination = reactive({
  page: 1,
  size: 20,
  total: 0
})

const tableData = ref([])

const fetchData = async () => {
  loading.value = true
  setTimeout(() => {
    tableData.value = [
      { id: 1, nickname: '用户1', userType: 0, dailyUsed: 3, totalUsed: 45, registerTime: '2026-05-01 10:00:00' },
      { id: 2, nickname: '用户2', userType: 1, dailyUsed: 15, totalUsed: 320, registerTime: '2026-04-15 14:30:00' }
    ]
    pagination.total = 100
    loading.value = false
  }, 500)
}

const handleSearch = () => {
  pagination.page = 1
  fetchData()
}

const handleReset = () => {
  searchForm.nickname = ''
  searchForm.userType = null
  handleSearch()
}

onMounted(() => {
  fetchData()
})
</script>
