<template>
  <div class="login-container">
    <div class="login-card">
      <div class="logo">
        <img src="@/assets/whitelogo.png" alt="Logo" />
      </div>

      <h2 class="welcome">Welcome Back!</h2>
      <p class="subtext">Sign in to continue to SEWorld</p>

      <button class="login-button" @click="handleSignIn">
        <span class="icon">🔐</span>
        Sign in with SWITCH Edu-ID
      </button>

      <p class="powered">Powered by Switch edu-ID </p>

      <hr class="divider" />

      <p class="help">Need Help?</p>

      <div class="footer-links">
        <a href="https://eduid.ch/tou">Term of Service</a>
        <span>·</span>
        <a href="https://help.switch.ch/aai/about/privacy/">Privacy Policy</a>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useUsersStore } from '@/stores/users'
const usersStore = useUsersStore()

async function handleSignIn() {
  const user = await usersStore.checkLogin()

  if (user) {
    // if login 
    window.location.href = '/topics'
  } else {
    // if not login
    window.location.href = `${import.meta.env.VITE_BACKEND_BASE_URL}/backend/users/login`
  }
}
</script>


<style scoped>
.login-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
}

.login-card {
  background: white;
  border-radius: 16px;
  padding: 40px;
  width: 100%;
  max-width: 400px;
  text-align: center;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.08);
}

.logo {
  display: flex;
  justify-content: center;
  margin-bottom: 12px;
}

.logo img {
  max-width: 70%;
  height: auto;
}

.welcome {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 8px;
}

.subtext {
  font-size: 14px;
  color: #555;
  margin-bottom: 24px;
}

.login-button {
  background-color: #3b82f6;
  color: white;
  padding: 12px 16px;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: background 0.3s ease;
}

.login-button:hover {
  background-color: #2563eb;
}

.icon {
  font-size: 16px;
}

.powered {
  margin-top: 16px;
  font-size: 12px;
  color: #888;
}

.divider {
  margin: 24px 0 16px;
  border: none;
  border-top: 1px solid #ccc;
}

.help {
  font-size: 14px;
  margin-bottom: 12px;
  color: #444;
}

.footer-links {
  font-size: 13px;
  color: #3b82f6;
  display: flex;
  justify-content: center;
  gap: 10px;
}

.footer-links a {
  color: #3b82f6;
  text-decoration: none;
}

.footer-links a:hover {
  text-decoration: underline;
}

@media (max-width: 480px) {
  .login-container {
    padding: 16px;
  }

  .login-card {
    padding: 24px;
    border-radius: 12px;
  }

  .logo img {
    max-width: 80%;
  }

  .welcome {
    font-size: 18px;
  }

  .subtext {
    font-size: 13px;
    margin-bottom: 20px;
  }

  .login-button {
    padding: 10px 14px;
    font-size: 14px;
  }

  .footer-links {
    font-size: 12px;
    gap: 8px;
  }
}

@media (min-width: 481px) and (max-width: 768px) {
  .login-card {
    max-width: 360px;
    padding: 32px;
  }
}

@media (min-width: 769px) {
  .login-card {
    max-width: 400px;
  }
}
</style>
