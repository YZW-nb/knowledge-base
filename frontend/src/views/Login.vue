<template>
  <div class="login-container">
    <!-- 背景装饰 -->
    <div class="bg-decoration">
      <div class="circle circle-1"></div>
      <div class="circle circle-2"></div>
      <div class="circle circle-3"></div>
    </div>

    <div class="login-box">
      <!-- 左侧品牌区域 -->
      <div class="brand-section">
        <div class="brand-content">
          <div class="brand-icon">
            <el-icon><School /></el-icon>
          </div>
          <h1>企业知识库问答系统</h1>
          <p>基于 RAG 架构的智能文档问答平台</p>
          <div class="features">
            <div class="feature-item">
              <el-icon><Document /></el-icon>
              <span>文档管理</span>
            </div>
            <div class="feature-item">
              <el-icon><ChatDotRound /></el-icon>
              <span>智能问答</span>
            </div>
            <div class="feature-item">
              <el-icon><Search /></el-icon>
              <span>语义检索</span>
            </div>
          </div>
        </div>
      </div>

      <!-- 右侧登录表单 -->
      <div class="form-section">
        <div class="form-container">
          <h2>欢迎回来</h2>
          <p class="subtitle">请登录您的账号</p>

          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            class="login-form"
            @submit.prevent="handleLogin"
          >
            <el-form-item prop="username">
              <el-input
                v-model="form.username"
                placeholder="请输入用户名"
                size="large"
                prefix-icon="User"
                clearable
              />
            </el-form-item>

            <el-form-item prop="password">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="请输入密码"
                size="large"
                prefix-icon="Lock"
                show-password
                clearable
                @keyup.enter="handleLogin"
              />
            </el-form-item>

            <el-form-item>
              <el-button
                type="primary"
                size="large"
                :loading="loading"
                class="login-btn"
                @click="handleLogin"
              >
                {{ loading ? '登录中...' : '登 录' }}
              </el-button>
            </el-form-item>
          </el-form>

          <div class="form-footer">
            <span>还没有账号？</span>
            <router-link to="/register">立即注册</router-link>
          </div>

          <!-- 演示账号提示 -->
          <div class="demo-tip">
            <el-icon><InfoFilled /></el-icon>
            <span>演示账号: admin / 123456</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { ElMessage } from 'element-plus'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: 'admin',
  password: '123456'
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3-20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少 6 个字符', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    const result = await userStore.loginAction(form)
    loading.value = false
    
    if (result.success) {
      ElMessage.success('登录成功')
      const redirect = route.query.redirect || '/home'
      router.push(redirect)
    } else {
      ElMessage.error(result.message || '登录失败')
    }
  })
}
</script>

<style lang="scss" scoped>
.login-container {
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
      width: 600px;
      height: 600px;
      top: -200px;
      right: -200px;
    }
    
    &.circle-2 {
      width: 400px;
      height: 400px;
      bottom: -100px;
      left: -100px;
    }
    
    &.circle-3 {
      width: 200px;
      height: 200px;
      top: 50%;
      left: 20%;
    }
  }
}

.login-box {
  display: flex;
  width: 900px;
  height: 560px;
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
      margin-bottom: 40px;
    }
    
    .features {
      display: flex;
      gap: 24px;
      justify-content: center;
      
      .feature-item {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 8px;
        
        .el-icon {
          font-size: 28px;
          opacity: 0.8;
        }
        
        span {
          font-size: 12px;
          opacity: 0.7;
        }
      }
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
  
  .form-container {
    width: 100%;
    max-width: 320px;
    
    h2 {
      font-size: 28px;
      font-weight: 600;
      color: #303133;
      margin-bottom: 8px;
    }
    
    .subtitle {
      color: #909399;
      margin-bottom: 32px;
    }
    
    .login-form {
      :deep(.el-form-item) {
        margin-bottom: 24px;
      }
      
      :deep(.el-input__wrapper) {
        padding: 4px 16px;
        border-radius: 8px;
      }
      
      .login-btn {
        width: 100%;
        height: 48px;
        border-radius: 8px;
        font-size: 16px;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border: none;
        
        &:hover {
          background: linear-gradient(135deg, #5a6fd6 0%, #6a4190 100%);
        }
      }
    }
    
    .form-footer {
      text-align: center;
      margin-top: 24px;
      color: #909399;
      
      a {
        color: #667eea;
        margin-left: 4px;
        font-weight: 500;
        
        &:hover {
          text-decoration: underline;
        }
      }
    }
    
    .demo-tip {
      margin-top: 24px;
      padding: 12px 16px;
      background: #f0f9eb;
      border-radius: 8px;
      font-size: 12px;
      color: #67c23a;
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }
}

@media (max-width: 768px) {
  .login-box {
    flex-direction: column;
    width: 100%;
    height: auto;
    border-radius: 0;
  }
  
  .brand-section {
    padding: 40px 20px;
    
    .brand-content {
      h1 {
        font-size: 22px;
      }
      
      .features {
        flex-direction: row;
        gap: 16px;
        
        .feature-item {
          .el-icon {
            font-size: 24px;
          }
        }
      }
    }
  }
  
  .form-section {
    padding: 30px 20px;
  }
}
</style>
