<template>
  <div>
    <el-card>
      <el-form :inline="true">
        <el-form-item label="用户昵称">
          <el-input v-model="searchForm.nickname" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="生成类型">
          <el-select v-model="searchForm.generationType" placeholder="请选择" clearable>
          <el-option label="模板生成" :value="1" />
            <el-option label="自定义生成" :value="2" />
            <el-option label="AI工具" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 20px">
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="nickname" label="用户" />
        <el-table-column prop="generationType" label="生成类型">
       <template #default="{ row }">
            <span v-if="row.generationType === 1">模板生成</span>
            <span v-else-if="row.generationType === 2">自定义生成</span>
            <span v-else>AI工具</span>
          </template>
        </el-table-column>
        <el-table-column prop="inputContent" label="输入内容" show-overflow-tooltip />
        <el-table-column prop="wordCount" label="字数" width="80" />
        <el-table-column prop="costTime" label="耗时(ms)" width="100" />
        <el-table-column prop="createTime" label="生成时间" width="180" />
        <el-table-column label="操作" width="100">
        <template #default="{ row }">
            <el-button link type="primary" size="small">查看</el-button>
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
  generationType: null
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
      { id: 1, nickname: '用户1', generationType: 1, inputContent: '推广智能扫地机器人', wordCount: 320, costTime: 2500, createTime: '2026-05-11 10:00:00' },
   { id: 2, nickname: '用户2', generationType: 2, inputContent: '写一篇小红书种草文案', wordCount: 450, costTime: 3200, createTime: '2026-05-11 10:05:00' }
    ]
    pagination.total = 200
    loading.value = false
  }, 500)
}

const handleSearch = () => {
  pagination.page = 1
  fetchData()
}

onMounted(() => {
  fetchData()
})
</script>
