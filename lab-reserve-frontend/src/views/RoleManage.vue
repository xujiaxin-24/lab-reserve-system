<template>
  <div>
    <el-card>
      <div class="toolbar">
        <el-button v-if="userStore.hasPermission('role:manage')" type="success" @click="openCreate">新增角色</el-button>
      </div>

      <el-table :data="list" border stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column prop="roleName" label="角色名" width="160" />
        <el-table-column prop="roleCode" label="角色编码" width="180" />
        <el-table-column prop="description" label="描述" min-width="240" />
        <el-table-column v-if="userStore.hasPermission('role:manage')" label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="openEdit(row)">编辑/分配权限</el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="isEdit ? '编辑角色 / 分配权限' : '新增角色'" width="560px">
      <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="角色名" prop="roleName">
          <el-input v-model="form.roleName" />
        </el-form-item>
        <el-form-item label="角色编码" prop="roleCode">
          <el-input v-model="form.roleCode" :disabled="isEdit" placeholder="如 ROLE_XXX" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="2" />
        </el-form-item>
        <el-form-item label="分配权限">
          <el-checkbox-group v-model="form.permissionIds">
            <div v-for="p in allPermissions" :key="p.id" style="margin: 4px 0">
              <el-checkbox :value="p.id">{{ p.permName }}（{{ p.permCode }}）</el-checkbox>
            </div>
          </el-checkbox-group>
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
import { getRoleList, getRolePermissions, createRole, updateRole, deleteRole, getAllPermissions } from '../api'

const userStore = useUserStore()
const loading = ref(false)
const list = ref([])
const allPermissions = ref([])

const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()
const form = reactive({ id: null, roleName: '', roleCode: '', description: '', permissionIds: [] })

const rules = {
  roleName: [{ required: true, message: '请输入角色名', trigger: 'blur' }],
  roleCode: [{ required: true, message: '请输入角色编码', trigger: 'blur' }]
}

const load = async () => {
  loading.value = true
  try {
    const res = await getRoleList()
    list.value = res.data
  } finally {
    loading.value = false
  }
}

const loadPermissions = async () => {
  const res = await getAllPermissions()
  allPermissions.value = res.data
}

const openCreate = () => {
  isEdit.value = false
  Object.assign(form, { id: null, roleName: '', roleCode: '', description: '', permissionIds: [] })
  dialogVisible.value = true
}

const openEdit = async (row) => {
  isEdit.value = true
  Object.assign(form, { id: row.id, roleName: row.roleName, roleCode: row.roleCode, description: row.description, permissionIds: [] })
  const res = await getRolePermissions(row.id)
  form.permissionIds = res.data.map(p => p.id)
  dialogVisible.value = true
}

const submit = () => {
  formRef.value.validate(async (valid) => {
    if (!valid) return
    try {
      if (isEdit.value) {
        await updateRole(form.id, form)
        ElMessage.success('修改成功')
      } else {
        await createRole(form)
        ElMessage.success('新增成功')
      }
      dialogVisible.value = false
      load()
    } catch (e) {}
  })
}

const handleDelete = (row) => {
  ElMessageBox.confirm(`确定删除角色「${row.roleName}」吗？`, '提示', { type: 'warning' })
    .then(async () => {
      await deleteRole(row.id)
      ElMessage.success('删除成功')
      load()
    })
    .catch(() => {})
}

onMounted(() => {
  load()
  loadPermissions()
})
</script>

<style scoped>
.toolbar {
  margin-bottom: 16px;
}
</style>
