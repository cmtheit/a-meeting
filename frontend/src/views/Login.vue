<template>
  <div class="login-container">
    <a-card class="login-card" :bordered="false">
      <template #title>
        <div class="card-title">
          <h2>会议预约系统</h2>
          <p>登录</p>
        </div>
      </template>

      <a-form
        :model="form"
        :rules="rules"
        @finish="handleLogin"
        :label-col="{ span: 0 }"
        :wrapper-col="{ span: 24 }"
      >
        <a-form-item name="username">
          <a-input
            v-model:value="form.username"
            size="large"
            placeholder="请输入用户名"
            :prefix-hoverable="false"
          >
            <template #prefix>
              <UserOutlined />
            </template>
          </a-input>
        </a-form-item>

        <a-form-item name="password">
          <a-input-password
            v-model:value="form.password"
            size="large"
            placeholder="请输入密码"
            :prefix-hoverable="false"
          >
            <template #prefix>
              <LockOutlined />
            </template>
          </a-input-password>
        </a-form-item>

        <a-form-item>
          <a-button type="primary" html-type="submit" size="large" block :loading="loading">
            登录
          </a-button>
        </a-form-item>

        <a-form-item>
          <div class="login-footer">
            <span>还没有账号？</span>
            <a @click="$router.push('/register')">立即注册</a>
          </div>
        </a-form-item>
      </a-form>
    </a-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { message } from 'ant-design-vue'
import { UserOutlined, LockOutlined } from '@ant-design/icons-vue'
import { login } from '@/api/user'
import { setToken, setUser } from '@/utils/auth'
import type { LoginForm } from '@/types/user'

const router = useRouter()
const loading = ref(false)

const form = reactive<LoginForm>({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  loading.value = true
  try {
    const res = await login(form)
    if (res.data.token) {
      setToken(res.data.token)
    }
    setUser(res.data.user)
    // 触发自定义事件，通知 App.vue 更新用户信息
    window.dispatchEvent(new Event('userInfoUpdated'))
    message.success('登录成功')
    router.push('/meeting')
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.login-card {
  width: 400px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.card-title {
  text-align: center;
}

.card-title h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  color: #1890ff;
}

.card-title p {
  margin: 0;
  color: #8c8c8c;
  font-size: 14px;
}

.login-footer {
  text-align: center;
  width: 100%;
}

.login-footer a {
  color: #1890ff;
  cursor: pointer;
}

.login-footer a:hover {
  text-decoration: underline;
}
</style>

