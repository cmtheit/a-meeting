<template>
  <div class="create-meeting-room">
    <a-card>
      <template #title>
        <span>创建会议室</span>
      </template>

      <a-form
        :model="form"
        :rules="rules"
        :label-col="{ span: 6 }"
        :wrapper-col="{ span: 18 }"
        ref="formRef"
      >
        <a-form-item label="会议室名称" name="name">
          <a-input v-model:value="form.name" placeholder="请输入会议室名称" />
        </a-form-item>

        <a-form-item label="房号" name="location">
          <a-input v-model:value="form.location" placeholder="请输入房号，如：1楼101" />
        </a-form-item>

        <a-form-item label="容纳人数" name="capacity">
          <a-input-number
            v-model:value="form.capacity"
            :min="1"
            :max="1000"
            style="width: 100%"
            placeholder="请输入容纳人数"
          />
        </a-form-item>

        <a-form-item label="面积（㎡）" name="area">
          <a-input-number
            v-model:value="form.area"
            :min="0"
            :max="10000"
            :precision="2"
            style="width: 100%"
            placeholder="请输入面积"
          />
        </a-form-item>

        <a-form-item label="用途" name="purpose">
          <a-input
            v-model:value="form.purpose"
            placeholder="请输入用途，如：会议、培训、活动等"
          />
        </a-form-item>

        <a-form-item label="设备" name="equipment">
          <a-input
            v-model:value="form.equipment"
            placeholder="请输入设备信息，如：投影仪,白板,视频会议"
          />
        </a-form-item>

        <a-form-item label="状态" name="status">
          <a-radio-group v-model:value="form.status">
            <a-radio :value="0">可用</a-radio>
            <a-radio :value="1">维护中</a-radio>
          </a-radio-group>
        </a-form-item>

        <a-form-item :wrapper-col="{ offset: 6, span: 18 }">
          <a-space>
            <a-button type="primary" @click="handleSubmit" :loading="submitting">
              创建
            </a-button>
            <a-button @click="handleReset">重置</a-button>
            <a-button @click="$router.push('/rooms')">返回</a-button>
          </a-space>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { saveRoom } from '@/api/meetingRoom'
import type { MeetingRoom } from '@/types/meetingRoom'
import type { FormInstance } from 'ant-design-vue'

const router = useRouter()
const formRef = ref<FormInstance>()
const submitting = ref(false)

const form = reactive<MeetingRoom>({
  name: '',
  location: '',
  capacity: 1,
  area: undefined,
  purpose: '',
  equipment: '',
  status: 0
})

const rules = {
  name: [{ required: true, message: '请输入会议室名称', trigger: 'blur' }],
  location: [{ required: true, message: '请输入会议室位置', trigger: 'blur' }],
  capacity: [
    { required: true, message: '请输入容纳人数', trigger: 'blur' },
    { type: 'number', min: 1, message: '容纳人数至少为1人', trigger: 'blur' }
  ]
}

const handleSubmit = async () => {
  try {
    await formRef.value?.validate()
    submitting.value = true

    await saveRoom(form)
    message.success('会议室创建成功')
    router.push('/rooms')
  } catch (error: any) {
    if (error.errorFields) {
      // 表单验证错误
      return
    }
    message.error(error.response?.data?.message || '创建失败')
  } finally {
    submitting.value = false
  }
}

const handleReset = () => {
  formRef.value?.resetFields()
  form.name = ''
  form.location = ''
  form.capacity = 1
  form.area = undefined
  form.purpose = ''
  form.equipment = ''
  form.status = 0
}
</script>

<style scoped>
.create-meeting-room {
  max-width: 800px;
  margin: 0 auto;
}
</style>

