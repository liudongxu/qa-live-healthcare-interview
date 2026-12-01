<template>
  <div class="patient-login">
    <div class="login-card">
      <div class="login-header">
        <h1>患者登录</h1>
        <p>使用用户名和密码登录，开始在线问诊</p>
      </div>

      <a-tabs v-model:activeKey="mode" centered>
        <a-tab-pane key="login" tab="登录">
          <a-form
            :model="loginForm"
            :rules="loginRules"
            layout="vertical"
            @finish="onLogin"
          >
            <a-form-item label="用户名" name="username">
              <a-input v-model:value="loginForm.username" size="large" placeholder="请输入用户名">
                <template #prefix><UserOutlined /></template>
              </a-input>
            </a-form-item>
            <a-form-item label="密码" name="password">
              <a-input-password v-model:value="loginForm.password" size="large" placeholder="请输入密码">
                <template #prefix><LockOutlined /></template>
              </a-input-password>
            </a-form-item>
            <a-button type="primary" html-type="submit" size="large" block :loading="loading">
              登录
            </a-button>
          </a-form>
        </a-tab-pane>

        <a-tab-pane key="register" tab="注册">
          <a-form
            :model="registerForm"
            :rules="registerRules"
            layout="vertical"
            @finish="onRegister"
          >
            <a-form-item label="用户名" name="username">
              <a-input v-model:value="registerForm.username" size="large" placeholder="3-30 位字母、数字或下划线">
                <template #prefix><UserOutlined /></template>
              </a-input>
            </a-form-item>
            <a-form-item label="姓名" name="displayName">
              <a-input v-model:value="registerForm.displayName" size="large" placeholder="请输入姓名">
                <template #prefix><SafetyCertificateOutlined /></template>
              </a-input>
            </a-form-item>
            <a-form-item label="密码" name="password">
              <a-input-password v-model:value="registerForm.password" size="large" placeholder="至少 6 位密码">
                <template #prefix><LockOutlined /></template>
              </a-input-password>
            </a-form-item>
            <a-form-item label="生日（选填）" name="birthday">
              <a-input v-model:value="registerForm.birthday" size="large" placeholder="YYYY-MM-DD" />
            </a-form-item>
            <a-button type="primary" html-type="submit" size="large" block :loading="loading">
              注册并登录
            </a-button>
          </a-form>
        </a-tab-pane>
      </a-tabs>

      <a-alert
        message="演示账号"
        description="用户名: patient_demo，密码: 123456"
        type="info"
        show-icon
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { message } from 'ant-design-vue';
import { UserOutlined, LockOutlined, SafetyCertificateOutlined } from '@ant-design/icons-vue';
import { store } from '../store';

const router = useRouter();
const route = useRoute();
const mode = ref<'login' | 'register'>('login');
const loading = ref(false);

const loginForm = reactive({ username: '', password: '' });
const registerForm = reactive({
  username: '',
  displayName: '',
  password: '',
  birthday: '',
});

const loginRules = {
  username: [{ required: true, message: '请输入用户名' }],
  password: [{ required: true, message: '请输入密码' }],
};

const registerRules = {
  username: [
    { required: true, message: '请输入用户名' },
    { pattern: /^[A-Za-z0-9_]{3,30}$/, message: '用户名需为 3-30 位字母、数字或下划线' },
  ],
  displayName: [{ required: true, message: '请输入姓名' }],
  password: [{ required: true, min: 6, message: '密码长度不能少于 6 位' }],
};

const redirectPath = () => {
  const redirect = route.query.redirect;
  return typeof redirect === 'string' && redirect.startsWith('/') ? redirect : '/consultation';
};

const onLogin = async () => {
  loading.value = true;
  try {
    await store.loginPatient(loginForm.username.trim(), loginForm.password);
    message.success('登录成功');
    router.push(redirectPath());
  } catch (error) {
    message.error((error as Error).message);
  } finally {
    loading.value = false;
  }
};

const onRegister = async () => {
  loading.value = true;
  try {
    await store.registerPatient({
      username: registerForm.username.trim(),
      displayName: registerForm.displayName.trim(),
      password: registerForm.password,
      birthday: registerForm.birthday.trim() || undefined,
    });
    message.success('注册成功，已自动登录');
    router.push(redirectPath());
  } catch (error) {
    message.error((error as Error).message);
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.patient-login {
  min-height: calc(100vh - 64px);
  padding: 64px 24px 48px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-card {
  width: 100%;
  max-width: 520px;
  background: #fff;
  border-radius: 16px;
  padding: 40px;
  box-shadow: 0 12px 32px rgba(0, 0, 0, 0.16);
}

.login-header {
  text-align: center;
  margin-bottom: 24px;
}

.login-header h1 {
  font-size: 30px;
  color: #333;
  margin-bottom: 8px;
}

.login-header p {
  color: #666;
  font-size: 15px;
}

@media (max-width: 576px) {
  .login-card {
    padding: 24px 20px;
  }
}
</style>
