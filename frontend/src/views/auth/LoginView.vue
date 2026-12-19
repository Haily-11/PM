<script setup>
import { ref } from "vue"
import { useRouter } from "vue-router"

import { login } from "../../api/auth/index.js"

const router = useRouter()
const account = ref("")
const password = ref("")
const loading = ref(false)
const errorMessage = ref("")

async function submit() {
  errorMessage.value = ""
  if (!account.value.trim() || !password.value) {
    errorMessage.value = "请输入账号和密码"
    return
  }

  loading.value = true
  try {
    const user = await login(account.value.trim(), password.value)
    if (user.role === "ADMIN") {
      await router.push("/admin/departments")
      return
    }
    await router.push("/")
  } catch (error) {
    errorMessage.value = error.response?.data?.message ?? "登录失败，请稍后重试"
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <main class="login-page">
    <section class="login-panel">
      <div class="brand-block">
        <span class="brand-mark">PM</span>
        <div>
          <p class="eyebrow">PROJECT MANAGEMENT</p>
          <h1>项目管理系统</h1>
        </div>
      </div>

      <p class="intro">统一管理项目资料、成员安排、任务进度和统计信息。</p>

      <form class="login-form" @submit.prevent="submit">
        <label>
          <span>登录账号</span>
          <input
            v-model="account"
            data-test="account"
            autocomplete="username"
            placeholder="请输入账号"
          >
        </label>
        <label>
          <span>登录密码</span>
          <input
            v-model="password"
            data-test="password"
            autocomplete="current-password"
            placeholder="请输入密码"
            type="password"
          >
        </label>

        <p v-if="errorMessage" class="error-message" role="alert">{{ errorMessage }}</p>

        <button data-test="submit" type="button" :disabled="loading" @click="submit">
          {{ loading ? "正在登录..." : "登录系统" }}
        </button>
      </form>

      <p class="demo-tip">演示管理员账号：admin / Admin@123</p>
    </section>
  </main>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 32px;
  background:
    radial-gradient(circle at 12% 18%, rgba(83, 128, 255, 0.22), transparent 34%),
    linear-gradient(135deg, #eef3ff 0%, #f7f9fc 48%, #eaf0fb 100%);
}

.login-panel {
  width: min(430px, 100%);
  padding: 42px;
  border: 1px solid rgba(110, 133, 177, 0.2);
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 24px 70px rgba(49, 72, 115, 0.18);
}

.brand-block {
  display: flex;
  align-items: center;
  gap: 16px;
}

.brand-mark {
  display: grid;
  width: 54px;
  height: 54px;
  place-items: center;
  border-radius: 16px;
  color: white;
  font-weight: 800;
  background: linear-gradient(145deg, #315bcf, #6d8cff);
}

.eyebrow {
  margin: 0 0 4px;
  color: #72809a;
  font-size: 12px;
  letter-spacing: 0.16em;
}

h1 {
  margin: 0;
  color: #17223b;
  font-size: 28px;
}

.intro {
  margin: 24px 0 28px;
  color: #69758d;
  line-height: 1.7;
}

.login-form {
  display: grid;
  gap: 18px;
}

label {
  display: grid;
  gap: 8px;
  color: #34405a;
  font-size: 14px;
  font-weight: 600;
}

input {
  box-sizing: border-box;
  width: 100%;
  padding: 13px 14px;
  border: 1px solid #ced7e8;
  border-radius: 12px;
  outline: none;
  font: inherit;
  transition: border-color 0.2s, box-shadow 0.2s;
}

input:focus {
  border-color: #5275e8;
  box-shadow: 0 0 0 4px rgba(82, 117, 232, 0.12);
}

button {
  padding: 14px;
  border: 0;
  border-radius: 12px;
  color: white;
  font: inherit;
  font-weight: 700;
  cursor: pointer;
  background: linear-gradient(135deg, #315bcf, #6382ef);
}

button:disabled {
  cursor: wait;
  opacity: 0.7;
}

.error-message {
  margin: -4px 0;
  color: #d63b3b;
  font-size: 14px;
}

.demo-tip {
  margin: 24px 0 0;
  color: #8490a5;
  font-size: 13px;
  text-align: center;
}
</style>
