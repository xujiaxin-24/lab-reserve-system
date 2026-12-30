<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-input v-model="query.keyword" placeholder="搜索实验室名称/位置" clearable style="width: 220px"
                  @keyup.enter="load" @clear="load" />
        <el-button type="primary" @click="load">查询</el-button>
        <el-button v-if="userStore.hasPermission('lab:manage')" type="success" @click="openCreate">新增实验室</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="labName" label="名称" width="180" />
        <el-table-column prop="location" label="位置" width="160" />
        <el-table-column prop="capacity" label="容纳人数" width="100" />
        <el-table-column prop="description" label="描述" min-width="220" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'danger'" size="small">{{ row.enabled ? '可用' : '停用' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="userStore.hasPermission('lab:manage')" label="操作" width="160" fixed="right">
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

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑实验室' : '新增实验室'" width="480px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="名称" prop="labName">
          <el-input v-model="form.labName" />
        </el-form-item>
        <el-form-item label="位置">
          <el-input v-model="form.location" />
        </el-form-item>
        <el-form-item label="容纳人数" prop="capacity">
          <el-input-number v-model="form.capacity" :min="1" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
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
import { getLabPage, createLab, updateLab, deleteLab } from '../api'

const userStore = useUserStore()
const loading = ref(false)
const list = ref([])
const total = ref(0)

const query = reactive({ page: 1, size: 10, keyword: '' })

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = reactive({ id: null, labName: '', location: '', capacity: 30, description: '' })

const rules = {
  labName: [{ required: true, message: '请输入实验室名称', trigger: 'blur' }],
  capacity: [{ required: true, message: '请输入容纳人数', trigger: 'blur' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getLabPage(query)
    list.value = res.data.list
    total.value = res.data.total
  } finally {
    loading.value = false
  }
}

const openCreate = () => {
  isEdit.value = false
  Object.assign(form, { id: null, labName: '', location: '', capacity: 30, description: '' })
  dialogVisible.value = true
}

const openEdit = (row) => {
  isEdit.value = true
  Object.assign(form, { id: row.id, labName: row.labName, location: row.location, capacity: row.capacity, description: row.description })
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await updateLab(form.id, form)
        ElMessage.success('修改成功')
      } else {
        await createLab(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      load()
    } catch (e) {}
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除实验室「${row.labName}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteLab(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
}
</style>
