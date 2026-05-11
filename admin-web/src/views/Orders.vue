<template>
  <div>
    <el-card>
      <el-form :inline="true">
        <el-form-item label="订单号">
          <el-input v-model="searchForm.orderNo" placeholder="请输入" clearable />
        </el-form-item>
        <el-form-item label="订单状态">
          <el-select v-model="searchForm.status" placeholder="请选择" clearable>
            <el-option label="待支付" :value="0" />
            <el-option label="已支付" :value="1" />
            <el-option label="已取消" :value="2" />
            <el-option label="已退款" :value="3" />
          </el-select>
        </el-form-item>
     <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card style="margin-top: 20px">
      <el-table :data="tableData" v-loading="loading">
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="nickname" label="用户" />
        <el-table-column prop="planType" label="套餐类型">
          <template #default="{ row }">
            <span v-if="row.planType === 1">月度会员</span>
       <span v-else-if="row.planType === 2">季度会员</span>
            <span v-else>年度会员</span>
        </template>
        </el-table-column>
        <el-table-column prop="payAmount" label="实付金额" />
      <el-table-column prop="status" label="状态">
          <template #default="{ row }">
         <el-tag v-if="row.status === 0" type="info">待支付</el-tag>
            <el-tag v-else-if="row.status === 1" type="success">已支付</el-tag>
            <el-tag v-else-if="row.status === 2" type="warning">已取消</el-tag>
            <el-tag v-else type="danger">已退款</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" />
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" size="small">详情</el-button>
            <el-button v-if="row.status === 1" link type="danger" size="small">退款</el-button>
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
  orderNo: '',
  status: null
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
      { orderNo: 'VIP202605110001', nickname: '用户1', planType: 1, payAmount: 29.9, status: 1, createTime: '2026-05-11 10:00:00' },
      { orderNo: 'VIP202605110002', nickname: '用户2', planType: 3, payAmount: 198, status: 1, createTime: '2026-05-11 11:30:00' }
    ]
    pagination.total = 50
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
