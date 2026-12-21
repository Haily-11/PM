<script setup>
import { computed, ref } from "vue"
import { useRouter } from "vue-router"

const router = useRouter()

const email = ref("")
const code = ref("")
const displayName = ref("")
const password = ref("")
const confirmPassword = ref("")
const department = ref("")
const agreed = ref(true)
const errorMessage = ref("")
const infoMessage = ref("")

const strength = computed(() => {
  const value = password.value
  if (!value) {
    return { level: 0, text: "" }
  }
  let score = 0
  if (value.length >= 8) score += 1
  if (/[a-zA-Z]/.test(value) && /\d/.test(value)) score += 1
  if (/[^a-zA-Z0-9]/.test(value) || value.length >= 12) score += 1
  return { level: Math.max(score, 1), text: ["", "弱", "中", "强"][Math.max(score, 1)] }
})

function submit() {
  errorMessage.value = ""
  infoMessage.value = ""

  if (!/^\S+@\S+\.\S+$/.test(email.value.trim())) {
    errorMessage.value = "请输入有效的邮箱地址"
    return
  }
  if (!/^\d{6}$/.test(code.value.trim())) {
    errorMessage.value = "请输入 6 位数字验证码"
    return
  }
  if (!displayName.value.trim()) {
    errorMessage.value = "请输入真实姓名"
    return
  }
  if (password.value.length < 8 || !/[a-zA-Z]/.test(password.value) || !/\d/.test(password.value)) {
    errorMessage.value = "密码至少 8 位，且同时包含字母和数字"
    return
  }
  if (password.value !== confirmPassword.value) {
    errorMessage.value = "两次输入的密码不一致"
    return
  }
  if (!agreed.value) {
    errorMessage.value = "请先阅读并同意服务条款与隐私政策"
    return
  }

  infoMessage.value = "注册通道尚未开放：当前账号由管理员在「用户管理」中创建，请联系管理员开通。"
}

function requestCode() {
  errorMessage.value = ""
  if (!/^\S+@\S+\.\S+$/.test(email.value.trim())) {
    errorMessage.value = "请先填写有效的邮箱地址"
    return
  }
  infoMessage.value = "验证码服务尚未接入：后端还没有 /api/auth/code 接口，暂时无法发送验证码。"
}

function showPolicy() {
  errorMessage.value = ""
  infoMessage.value = "服务条款与隐私政策页面尚未提供，注册后信息仅用于项目协作。"
}

function goLogin() {
  router.push("/login")
}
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
          <div class="mini-foot"><b>5</b> 位成员协作中</div>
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
        注册遇到问题？联系管理员
      </div>

      <form class="auth-card is-tall" @submit.prevent="submit">
        <h1>创建账号</h1>
        <p class="sub">使用学校或企业邮箱注册，提交后由管理员审核开通</p>

        <div class="auth-field" style="margin-top:18px">
          <label for="reg-email">邮箱</label>
          <div class="auth-input">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><rect x="3" y="5.5" width="18" height="13" rx="2.5" /><path d="m4 7.5 8 5.5 8-5.5" /></svg>
            <input id="reg-email" v-model="email" autocomplete="email" placeholder="chenke@whut.edu.cn">
          </div>
        </div>

        <div class="auth-field" style="margin-top:12px">
          <label for="reg-code">邮箱验证码</label>
          <div class="auth-input">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M12 3.5 18.5 6v5c0 4-2.7 7.2-6.5 8.8C8.2 18.2 5.5 15 5.5 11V6L12 3.5z" /><path d="m9.2 11.7 2 2 3.6-3.9" /></svg>
            <input id="reg-code" v-model="code" maxlength="6" placeholder="6 位数字验证码">
            <button class="affix text" type="button" @click="requestCode">获取验证码</button>
          </div>
        </div>

        <div class="auth-field" style="margin-top:12px">
          <label for="reg-name">姓名</label>
          <div class="auth-input">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="8.5" r="3.6" /><path d="M5 20c0-3.6 3.1-5.6 7-5.6s7 2 7 5.6" /></svg>
            <input id="reg-name" v-model="displayName" placeholder="请输入真实姓名，用于成员展示">
          </div>
        </div>

        <div class="auth-field" style="margin-top:12px">
          <div class="auth-label-row">
            <label for="reg-password">设置密码</label>
            <span>至少 8 位，含字母与数字</span>
          </div>
          <div class="auth-input">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><rect x="4" y="10.5" width="16" height="10" rx="2.5" /><path d="M8 10.5V7.5a4 4 0 0 1 8 0v3" /></svg>
            <input id="reg-password" v-model="password" type="password" autocomplete="new-password" placeholder="请设置登录密码">
          </div>
          <div class="auth-strength" aria-hidden="true">
            <i v-for="index in 3" :key="index" :class="{ 'is-on': strength.level >= index }"></i>
            <span>{{ strength.text ? `强度：${strength.text}` : "强度" }}</span>
          </div>
        </div>

        <div class="auth-field" style="margin-top:12px">
          <label for="reg-confirm">确认密码</label>
          <div class="auth-input">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><rect x="4" y="10.5" width="16" height="10" rx="2.5" /><path d="M8 10.5V7.5a4 4 0 0 1 8 0v3" /><path d="m10 15.5 1.5 1.5 3-3" /></svg>
            <input id="reg-confirm" v-model="confirmPassword" type="password" autocomplete="new-password" placeholder="请再次输入密码">
          </div>
        </div>

        <div class="auth-field" style="margin-top:12px">
          <label for="reg-department">所属部门</label>
          <div class="auth-input is-select">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"><path d="M3 21h18" /><path d="M5 21V7l7-4 7 4v14" /><path d="M10 21v-4h4v4" /></svg>
            <select id="reg-department" v-model="department">
              <option value="">由管理员分配</option>
              <option value="研发部">研发部</option>
              <option value="数据平台部">数据平台部</option>
              <option value="市场部">市场部</option>
              <option value="财务部">财务部</option>
            </select>
            <svg class="chev" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m6 9 6 6 6-6" /></svg>
          </div>
        </div>

        <div class="auth-agree">
          <label class="auth-check">
            <input v-model="agreed" type="checkbox">
            <span class="box">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3.4" stroke-linecap="round" stroke-linejoin="round"><path d="m5 13 4 4L19 7" /></svg>
            </span>
          </label>
          <div>
            我已阅读并同意<button type="button" @click="showPolicy">《服务条款》</button>与<button type="button" @click="showPolicy">《隐私政策》</button>，注册信息仅用于项目协作
          </div>
        </div>

        <p v-if="errorMessage" class="auth-alert" role="alert">{{ errorMessage }}</p>
        <p v-if="infoMessage" class="auth-info">{{ infoMessage }}</p>

        <button class="auth-submit" type="submit">创建账号</button>

        <div class="auth-switch">
          已有账号？<button type="button" @click="goLogin">去登录</button>
        </div>
      </form>
    </section>
  </main>
</template>

<style src="./auth.css"></style>
