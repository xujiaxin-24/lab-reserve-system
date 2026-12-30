<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-select v-model="query.labId" placeholder="按实验室筛选" clearable style="width: 200px" @change="load">
          <el-option v-for="l in labList" :key="l.id" :label="l.labName" :value="l.id" />
        </el-select>
        <el-input v-model="query.keyword" placeholder="搜索设备名称/编号" clearable style="width: 220px"
                  @keyup.enter="load" @clear="load" />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button v-if="userStore.hasPermission('device:manage')" type="success" @click="openCreate">新增设备</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="deviceName" label="设备名称" width="180" />
        <el-table-column prop="deviceNo" label="设备编号" width="140" />
        <el-table-column label="所属实验室" width="180">
          <template #default="{ row }">
            {{ labName(row.labId) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ statusText(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="userStore.hasPermission('device:manage')" label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination v-model:current-page="query.page" v-model:page-size="query.size"
                     :total="total" :page-sizes="[5, 10, 20]" layout="total, sizes, prev, pager, next"
                     style="margin-top: 16px; justify-content: flex-end" @change="load" />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑设备' : '新增设备'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="form.deviceName" />
        </el-form-item>
        <el-form-item label="设备编号">
          <el-input v-model="form.deviceNo" />
        </el-form-item>
        <el-form-item label="所属实验室" prop="labId">
          <el-select v-model="form.labId" style="width: 100%">
            <el-option v-for="l in labList" :key="l.id" :label="l.labName" :value="l.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="form.status" style="width: 100%">
            <el-option label="空闲" value="IDLE" />
            <el-option label="使用中" value="IN_USE" />
            <el-option label="维修中" value="MAINTENANCE" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../store/user'
import { getDevicePage, createDevice, updateDevice, deleteDevice, getAllLabs } from '../api'

const userStore = useUserStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)
const labList = ref([])

const query = reactive({ page: 1, size: 10, labId: null, keyword: '' })

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = reactive({ id: null, deviceName: '', deviceNo: '', labId: null, status: 'IDLE' })

const rules = {
  deviceName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  labId: [{ required: true, message: '请选择所属实验室', trigger: 'change' }]
}

const statusText = (s) => ({ IDLE: '空闲', IN_USE: '使用中', MAINTENANCE: '维修中' }[s] || s)
const statusType = (s) => ({ IDLE: 'success', IN_USE: 'warning', MAINTENANCE: 'danger' }[s] || 'info')
const labName = (id) => labList.value.find(l => l.id === id)?.labName || id

const load = async () => {
  loading.value = true
  try {
    const res = await getDevicePage(query)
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

const openCreate = () => {
  isEdit.value = false
  Object.assign(form, { id: null, deviceName: '', deviceNo: '', labId: null, status: 'IDLE' })
  dialogVisible.value = true
}

const openEdit = (row) => {
  isEdit.value = true
  Object.assign(form, { id: row.id, deviceName: row.deviceName, deviceNo: row.deviceNo, labId: row.labId, status: row.status })
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await updateDevice(form.id, form)
        ElMessage.success('修改成功')
      } else {
        await createDevice(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      load()
    } catch (e) {}
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除设备「${row.deviceName}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteDevice(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

onMounted(() => {
  load()
  loadLabs()
})
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
</style>
