<script setup>
import { onMounted, ref } from "vue"
import { useRouter } from "vue-router"

import { login } from "../../api/auth/index.js"

const REMEMBER_KEY = "pm.login.account"

const router = useRouter()

const mode = ref("password")
const account = ref("")
const password = ref("")
const email = ref("")
const code = ref("")
const remember = ref(true)
const showPassword = ref(false)
const loading = ref(false)
const errorMessage = ref("")
const infoMessage = ref("")

function submit() {
  if (mode.value !== "password") {
    infoMessage.value = "验证码登录需要后端提供发信与校验接口（/api/auth/code），当前版本请使用账号密码登录。"
    return
  }

  errorMessage.value = ""
  infoMessage.value = ""
  if (!account.value.trim() || !password.value) {
    errorMessage.value = "请输入账号和密码"
    return
  }

  loading.value = true
  login(account.value.trim(), password.value)
    .then(user => {
      if (remember.value) {
        window.localStorage.setItem(REMEMBER_KEY, account.value.trim())
      } else {
        window.localStorage.removeItem(REMEMBER_KEY)
      }
      return user.role === "ADMIN" ? router.push("/admin/departments") : router.push("/")
    })
    .catch(error => {
      errorMessage.value = error.response?.data?.message ?? "登录失败，请稍后重试"
    })
    .finally(() => {
      loading.value = false
    })
}

function switchMode(next) {
  if (mode.value === next) {
    return
  }
  mode.value = next
  errorMessage.value = ""
  infoMessage.value = ""
}

function requestCode() {
  errorMessage.value = ""
  if (!email.value.trim()) {
    errorMessage.value = "请先填写邮箱或账号"
    return
  }
  infoMessage.value = "验证码服务尚未接入：后端还没有 /api/auth/code 接口，暂时无法发送验证码。"
}

function forgotPassword() {
  errorMessage.value = ""
  infoMessage.value = "密码由管理员重置：请联系管理员在「用户管理」中为你重置密码。"
}

function goRegister() {
  router.push("/register")
}

onMounted(() => {
  const saved = window.localStorage.getItem(REMEMBER_KEY)
  if (saved) {
    account.value = saved
    remember.value = true
  }
})
</script>

<template>
  <main class="auth-page">
    <aside class="auth-aside">
      <div class="auth-brand">
        <span class="auth-mark">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M13 2 4.5 13.5H11L10 22l8.5-11.5H12L13 2z" />
          </svg>
        </span>
        <div>
          <div class="auth-brand-name">项目管理系统</div>
          <div class="auth-brand-sub">PROJECT MANAGEMENT</div>
        </div>
      </div>

      <div class="auth-hero">
        <h2>把每个项目<br>稳稳推进到<em>交付</em></h2>
        <p>立项、阶段、任务、成员分工一站管理，进度按权重自动汇总，风险一眼可见。</p>
        <div class="auth-feats">
          <div class="auth-feat">
            <i><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"><path d="m5 13 4 4L19 7" /></svg></i>
            任务权重自动汇总为项目进度
          </div>
          <div class="auth-feat">
            <i><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"><path d="m5 13 4 4L19 7" /></svg></i>
            阶段延误自动标记并提醒负责人
          </div>
          <div class="auth-feat">
            <i><svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"><path d="m5 13 4 4L19 7" /></svg></i>
            按部门与角色隔离数据查看范围
          </div>
        </div>
      </div>

      <div class="auth-scene" aria-hidden="true">
        <svg class="deco" viewBox="0 0 536 404" fill="none" preserveAspectRatio="none">
          <path d="M10 150C80 90 170 96 240 140c58 36 130 20 190-32" stroke="rgba(255,255,255,0.32)" stroke-width="1.4" stroke-dasharray="5 6" />
          <circle cx="12" cy="150" r="4" fill="rgba(255,255,255,0.55)" />
          <circle cx="430" cy="108" r="4" fill="rgba(255,255,255,0.55)" />
          <circle cx="300" cy="176" r="3" fill="rgba(255,255,255,0.45)" />
          <circle cx="452" cy="320" r="58" fill="rgba(255,255,255,0.10)" />
          <circle cx="250" cy="300" r="44" fill="rgba(255,255,255,0.08)" />
          <circle cx="330" cy="70" r="40" fill="rgba(255,255,255,0.06)" />
        </svg>

        <div class="auth-float auth-card-mini">
          <div class="mini-label">项目成员</div>
          <div class="auth-avatars">
            <div class="auth-avatar" style="background:#DFF3FF;color:#2E7CAE">张</div>
            <div class="auth-avatar" style="background:#FFE3DA;color:#C0503A">李</div>
            <div class="auth-avatar" style="background:#FFF3D6;color:#9A7218">王</div>
            <div class="auth-avatar" style="background:#EDE9FB;color:#6B5BB5">赵</div>
            <div class="auth-avatar" style="background:#E4F8F0;color:#1F9070">+2</div>
          </div>
          <div class="mini-foot"><b>12</b> 项任务进行中</div>
        </div>

        <div class="auth-float auth-card-progress">
          <div class="mini-label">项目整体进度</div>
          <div class="value">68<small>%</small></div>
          <div class="auth-track"><i style="width:68%"></i></div>
          <div class="meta"><span>已启动 3 个阶段</span><span>本周 +6%</span></div>
        </div>

        <div class="auth-float auth-card-stages">
          <div class="head"><span>阶段进度</span><span>按权重</span></div>
          <div class="auth-stage-row">
            <span>需求分析</span><span class="bar"><i style="width:100%;background:#2fb87a"></i></span><em>100%</em>
          </div>
          <div class="auth-stage-row">
            <span>开发实施</span><span class="bar"><i style="width:62%;background:#5a7bf5"></i></span><em>62%</em>
          </div>
          <div class="auth-stage-row">
            <span>测试验收</span><span class="bar"><i style="width:30%;background:#f0a92a"></i></span><em>30%</em>
          </div>
        </div>

        <div class="auth-float auth-card-week">
          <span class="icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9 12.5 11.5 15 15.5 10" /><circle cx="12" cy="12" r="9" /></svg>
          </span>
          <div>
            <div class="t1">本周完成</div>
            <div class="t2">8 项任务<span class="tag">逾期 1</span></div>
          </div>
        </div>

        <div class="auth-chip"><i></i>数据实时同步</div>
      </div>

      <div class="auth-foot">© 2026 项目管理系统 · 数据库综合实验</div>
    </aside>

    <section class="auth-main">
      <div class="auth-help">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="12" cy="12" r="9" /><path d="M9.5 9.5a2.6 2.6 0 1 1 3.4 2.5c-.6.2-.9.7-.9 1.3v.4" /><path d="M12 17h.01" /></svg>
        登录遇到问题？联系管理员
      </div>

      <form class="auth-card" @submit.prevent="submit">
        <h1>欢迎回来</h1>
        <p class="sub">登录后继续管理你的项目与团队进度</p>

        <div class="auth-tabs" role="tablist">
          <button
            class="auth-tab"
            :class="{ 'is-on': mode === 'password' }"
            type="button"
            role="tab"
            @click="switchMode('password')"
          >
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><rect x="4" y="10.5" width="16" height="10" rx="2.5" /><path d="M8 10.5V7.5a4 4 0 0 1 8 0v3" /></svg>
            密码登录
          </button>
          <button
            class="auth-tab"
            :class="{ 'is-on': mode === 'code' }"
            type="button"
            role="tab"
            @click="switchMode('code')"
          >
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="5.5" width="18" height="13" rx="2.5" /><path d="m4 7.5 8 5.5 8-5.5" /></svg>
            验证码登录
            <span class="badge">待开放</span>
          </button>
        </div>

        <template v-if="mode === 'password'">
          <div class="auth-field">
            <label for="login-account">账号</label>
            <div class="auth-input">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="8.5" r="3.6" /><path d="M5 20c0-3.6 3.1-5.6 7-5.6s7 2 7 5.6" /></svg>
              <input
                id="login-account"
                v-model="account"
                data-test="account"
                autocomplete="username"
                placeholder="请输入登录账号"
                @keyup.enter="submit"
              >
            </div>
          </div>

          <div class="auth-field">
            <label for="login-password">密码</label>
            <div class="auth-input">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><rect x="4" y="10.5" width="16" height="10" rx="2.5" /><path d="M8 10.5V7.5a4 4 0 0 1 8 0v3" /></svg>
              <input
                id="login-password"
                v-model="password"
                data-test="password"
                :type="showPassword ? 'text' : 'password'"
                autocomplete="current-password"
                placeholder="请输入登录密码"
                @keyup.enter="submit"
              >
              <button class="affix" type="button" aria-label="切换密码显示" @click="showPassword = !showPassword">
                <svg v-if="!showPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M2.5 12s3.6-6 9.5-6 9.5 6 9.5 6-3.6 6-9.5 6-9.5-6-9.5-6z" /><circle cx="12" cy="12" r="2.6" /></svg>
                <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M3 3l18 18" /><path d="M10.6 6.3A9.7 9.7 0 0 1 12 6c5.9 0 9.5 6 9.5 6a17 17 0 0 1-2.4 3.2" /><path d="M6.4 8.1A16.6 16.6 0 0 0 2.5 12s3.6 6 9.5 6a9.4 9.4 0 0 0 3.3-.6" /><path d="M9.9 9.9a3 3 0 0 0 4.2 4.2" /></svg>
              </button>
            </div>
          </div>

          <div class="auth-row">
            <label class="auth-check">
              <input v-model="remember" type="checkbox">
              <span class="box">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3.4" stroke-linecap="round" stroke-linejoin="round"><path d="m5 13 4 4L19 7" /></svg>
              </span>
              记住账号
            </label>
            <button class="auth-link" type="button" @click="forgotPassword">忘记密码？</button>
          </div>
        </template>

        <template v-else>
          <div class="auth-field">
            <label for="login-email">邮箱 / 账号</label>
            <div class="auth-input">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="5.5" width="18" height="13" rx="2.5" /><path d="m4 7.5 8 5.5 8-5.5" /></svg>
              <input
                id="login-email"
                v-model="email"
                autocomplete="username"
                placeholder="请输入邮箱或账号"
              >
            </div>
          </div>

          <div class="auth-field">
            <label for="login-code">邮箱验证码</label>
            <div class="auth-input">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3.5 18.5 6v5c0 4-2.7 7.2-6.5 8.8C8.2 18.2 5.5 15 5.5 11V6L12 3.5z" /><path d="m9.2 11.7 2 2 3.6-3.9" /></svg>
              <input
                id="login-code"
                v-model="code"
                placeholder="请输入 6 位验证码"
                @keyup.enter="submit"
              >
              <button class="affix text" type="button" @click="requestCode">获取验证码</button>
            </div>
          </div>
        </template>

        <p v-if="errorMessage" class="auth-alert" role="alert">{{ errorMessage }}</p>
        <p v-if="infoMessage" class="auth-info">{{ infoMessage }}</p>

        <button class="auth-submit" :disabled="loading" data-test="submit" type="button" @click="submit">
          {{ loading ? "正在登录…" : "登 录" }}
        </button>

        <div class="auth-hint">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3l7 3v5.5c0 4.4-3 7.7-7 9.5-4-1.8-7-5.1-7-9.5V6l7-3z" /></svg>
          密码加密传输，登录状态 30 分钟内有效
        </div>

        <div class="auth-switch">
          还没有账号？<button type="button" @click="goRegister">立即注册</button>
        </div>
      </form>
    </section>
  </main>
</template>

<style src="./auth.css"></style>
