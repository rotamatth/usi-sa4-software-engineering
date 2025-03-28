<template>
  <div class="login-wrapper">
    <div class="login-card">
      <h2 class="login-title">Login with SWITCH AAI</h2>

      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label for="email">Email</label>
          <input v-model="email" id="email" type="text" placeholder="Enter your email" />
        </div>

        <div class="form-group">
          <label for="password">Password</label>
          <input v-model="password" id="password" type="password" placeholder="Enter your password" />
          <p class="error" v-if="EmptyError">{{ EmptyError }}</p>
        </div>

        <button type="submit" class="login-button">Login</button>
      </form>

      <a href="#" class="forgot-link">Forgot Password?</a>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'

const email = ref('')
const password = ref('')
const EmptyError = ref('')

function handleLogin() {
  EmptyError.value = ''


  if (!email.value) {
    EmptyError.value = 'Please enter your email.'
    return
  }

  if (!password.value) {
    EmptyError.value = 'Please enter your password.'
    return
  }

//   TODO: After the backend is connected, the actual request will be initiated here

}
</script>

<style scoped>
.login-wrapper {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-card {
  width: 100%;
  max-width: 360px;
  background: white;
  padding: 32px;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  text-align: center;
}

.login-title {
  font-size: 22px;
  font-weight: 600;
  margin-bottom: 24px;
}

.form-group {
  text-align: left;
  margin-bottom: 16px;
}

label {
  display: block;
  margin-bottom: 6px;
  font-size: 14px;
  font-weight: 500;
  color: #333;
}

input {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid #ccc;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  transition: border 0.3s ease;
}

input:focus {
  border-color: #3b82f6;
}

.login-button {
  width: 100%;
  padding: 10px;
  background-color: #3b82f6;
  color: white;
  border: none;
  border-radius: 6px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  margin-top: 8px;
  transition: background 0.3s ease;
}

.login-button:hover {
  background-color: #2563eb;
}

.forgot-link {
  display: inline-block;
  margin-top: 16px;
  font-size: 13px;
  color: #3b82f6;
  text-decoration: none;
}

.forgot-link:hover {
  text-decoration: underline;
}

.error {
  font-size: 13px;
  color: #dc2626;
  margin-top: 6px;
}
</style>
