<template>
  <div class="register-container">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
    </div>

    <div class="register-box">
      <!-- 左侧品牌区域 -->
      <div class="brand-section">
        <div class="brand-content">
          <div class="brand-icon">
            <el-icon><UserPlus /></el-icon>
          </div>
          <h1>加入我们</h1>
          <p>创建账号，开始使用企业知识库</p>
        </div>
      </div>

      <!-- 右侧注册表单 -->
      <div class="form-section">
        <div class="form-container">
          <div class="back-link">
            <router-link to="/login">
              <el-icon><ArrowLeft /></el-icon>
              返回登录
            </router-link>
          </div>

          <h2>用户注册</h2>
          <p class="subtitle">填写以下信息完成注册</p>

          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            class="register-form"
            @submit.prevent="handleRegister"
          >
            <el-form-item prop="username">
              <el-input
                v-model="form.username"
                placeholder="请输入用户名（3-20个字符）"
                size="large"
                prefix-icon="User"
                clearable
              />
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="请输入密码（至少6个字符）"
                size="large"
                prefix-icon="Lock"
                show-password
                clearable
              />
            </el-form-item>

            <el-form-item prop="confirmPassword">
              <el-input
                v-model="form.confirmPassword"
                type="password"
                placeholder="请确认密码"
                size="large"
                prefix-icon="Lock"
                show-password
                clearable
              />
            </el-form-item>

            <el-form-item prop="nickname">
              <el-input
                v-model="form.nickname"
                placeholder="请输入昵称（可选）"
                size="large"
                prefix-icon="UserFilled"
                clearable
              />
            </el-form-item>

            <el-form-item prop="email">
              <el-input
                v-model="form.email"
                placeholder="请输入邮箱（可选）"
                size="large"
                prefix-icon="Message"
                clearable
              />
            </el-form-item>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                :loading="loading"
                class="register-btn"
                @click="handleRegister"
              >
                {{ loading ? '注册中...' : '注 册' }}
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  nickname: '',
  email: ''
})

// 自定义验证：确认密码
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3-20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    const result = await userStore.registerAction({
      username: form.username,
      password: form.password,
      nickname: form.nickname,
      email: form.email
    })
    loading.value = false
    
    if (result.success) {
      ElMessage.success('注册成功')
      router.push('/home')
    } else {
      ElMessage.error(result.message || '注册失败')
    }
  })
}
</script>

<style lang="scss" scoped>
.register-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  position: relative;
  overflow: hidden;
}

.bg-decoration {
  position: absolute;
  width: 100%;
  height: 100%;
  
  .circle {
    position: absolute;
    border-radius: 50%;
    background: rgba(255, 255, 255, 0.1);
    
    &.circle-1 {
      width: 500px;
      height: 500px;
      top: -150px;
      left: -150px;
    }
    
    &.circle-2 {
      width: 300px;
      height: 300px;
      bottom: -50px;
      right: -50px;
    }
  }
}

.register-box {
  display: flex;
  width: 900px;
  height: 620px;
  background: #fff;
  border-radius: 20px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  overflow: hidden;
  position: relative;
  z-index: 1;
}

.brand-section {
  flex: 1;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  
  .brand-content {
    text-align: center;
    color: #fff;
    
    .brand-icon {
      width: 80px;
      height: 80px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      border-radius: 20px;
      display: flex;
      align-items: center;
      justify-content: center;
      margin: 0 auto 24px;
      
      .el-icon {
        font-size: 40px;
        color: #fff;
      }
    }
    
    h1 {
      font-size: 28px;
      font-weight: 600;
      margin-bottom: 12px;
    }
    
    p {
      font-size: 14px;
      opacity: 0.7;
    }
  }
}

.form-section {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: #fff;
  overflow-y: auto;
  
  .form-container {
    width: 100%;
    max-width: 320px;
    
    .back-link {
      margin-bottom: 24px;
      
      a {
        display: inline-flex;
        align-items: center;
        gap: 4px;
        color: #909399;
        font-size: 14px;
        
        &:hover {
          color: #667eea;
        }
      }
    }
    
    h2 {
      font-size: 28px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
    }
    
    .subtitle {
      color: #909399;
      margin-bottom: 24px;
    }
    
    .register-form {
      :deep(.el-form-item) {
        margin-bottom: 20px;
      }
      
      :deep(.el-input__wrapper) {
        padding: 4px 16px;
        border-radius: 8px;
      }
      
      .register-btn {
        width: 100%;
        height: 48px;
        border-radius: 8px;
        font-size: 16px;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border: none;
        margin-top: 8px;
        
        &:hover {
          background: linear-gradient(135deg, #5a6fd6 0%, #6a4190 100%);
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .register-box {
    flex-direction: column;
    width: 100%;
    height: auto;
    border-radius: 0;
  }
  
  .brand-section {
    padding: 30px 20px;
    
    .brand-content {
      h1 {
        font-size: 22px;
      }
    }
  }
  
  .form-section {
    padding: 30px 20px;
  }
}
</style>
