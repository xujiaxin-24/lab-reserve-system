<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-select v-model="query.status" placeholder="按状态筛选" clearable style="width: 160px" @change="load">
          <el-option label="待审批" value="PENDING" />
          <el-option label="已通过" value="APPROVED" />
          <el-option label="已驳回" value="REJECTED" />
          <el-option label="已完成" value="COMPLETED" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索预约主题" clearable style="width: 200px"
                  @keyup.enter="load" @clear="load" />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button v-if="userStore.hasPermission('reservation:create')" type="success" @click="openCreate">提交预约</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="title" label="主题" width="180" />
        <el-table-column label="实验室" width="160">
          <template #default="{ row }">{{ labName(row.labId) }}</template>
        </el-table-column>
        <el-table-column label="时间" width="200">
          <template #default="{ row }">
            {{ formatTime(row.startTime) }} ~ {{ formatTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="approveComment" label="审批意见" min-width="140" />
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <template v-if="userStore.hasPermission('reservation:approve')">
              <el-button v-if="row.status === 'PENDING'" size="small" type="success" @click="approve(row, 'APPROVED')">通过</el-button>
              <el-button v-if="row.status === 'PENDING'" size="small" type="danger" @click="approve(row, 'REJECTED')">驳回</el-button>
              <el-button v-if="row.status === 'APPROVED'" size="small" type="primary" @click="approve(row, 'COMPLETED')">完成</el-button>
            </template>
            <el-button v-if="userStore.hasPermission('reservation:delete')" size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
                     :total="total" :page-sizes="[5, 10, 20]" layout="total, sizes, prev, pager, next"
                     style="margin-top: 16px; justify-content: flex-end" @change="load" />
    </el-card>

    <!-- 提交预约 -->
    <el-dialog v-model="dialogVisible" title="提交预约" width="520px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="实验室" prop="labId">
          <el-select v-model="form.labId" style="width: 100%">
            <el-option v-for="l in labList" :key="l.id" :label="l.labName" :value="l.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="主题" prop="title">
          <el-input v-model="form.title" placeholder="预约事由/主题" />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker v-model="form.startTime" type="datetime" placeholder="选择开始时间"
                          value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker v-model="form.endTime" type="datetime" placeholder="选择结束时间"
                          value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
        </el-form-item>
        <el-form-item label="关联设备">
          <el-select v-model="form.deviceIds" multiple placeholder="选择设备（可选）" style="width: 100%">
            <el-option v-for="d in deviceList" :key="d.id" :label="d.deviceName" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="用途说明">
          <el-input v-model="form.purpose" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'
import { getReservationPage, createReservation, approveReservation, deleteReservation, getAllLabs, getDevicePage } from '../api'

const userStore = useUserStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const labList = ref([])
const deviceList = ref([])

const query = reactive({ page: 1, size: 10, status: '', keyword: '' })

const dialogVisible = ref(false)
const formRef = ref()
const form = reactive({ labId: null, title: '', startTime: '', endTime: '', purpose: '', deviceIds: [] })

const rules = {
  labId: [{ required: true, message: '请选择实验室', trigger: 'change' }],
  title: [{ required: true, message: '请输入主题', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

const statusText = (s) => ({ PENDING: '待审批', APPROVED: '已通过', REJECTED: '已驳回', COMPLETED: '已完成' }[s] || s)
const statusType = (s) => ({ PENDING: 'warning', APPROVED: 'success', REJECTED: 'danger', COMPLETED: 'info' }[s] || 'info')
const labName = (id) => labList.value.find(l => l.id === id)?.labName || id
const formatTime = (t) => t ? t.replace('T', ' ').slice(0, 16) : ''

const load = async () => {
  loading.value = true
  try {
    const res = await getReservationPage(query)
    list.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const loadLabs = async () => {
  const res = await getAllLabs()
  labList.value = res.data
}

const loadDevices = async () => {
  const res = await getDevicePage({ page: 1, size: 100 })
  deviceList.value = res.data.list
}

const openCreate = () => {
  Object.assign(form, { labId: null, title: '', startTime: '', endTime: '', purpose: '', deviceIds: [] })
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      await createReservation(form)
      ElMessage.success('预约提交成功')
      dialogVisible.value = false
      load()
    } catch (e) {}
  })
}

const approve = (row, action) => {
  const actionText = { APPROVED: '通过', REJECTED: '驳回', COMPLETED: '完成' }[action]
  ElMessageBox.prompt(`请输入${actionText}意见（可选）`, `${actionText}预约「${row.title}」`, {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '审批意见'
  }).then(async ({ value }) => {
    await approveReservation(row.id, { action, comment: value })
    ElMessage.success(`${actionText}成功`)
    load()
  }).catch(() => {})
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除预约「${row.title}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteReservation(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

onMounted(() => {
  load()
  loadLabs()
  loadDevices()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
</style>
