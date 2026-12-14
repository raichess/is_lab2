<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { authApi } from '../api'

const router = useRouter()
const credentials = reactive({ username: '', password: '' })
const pending = ref(false)
const error = ref('')
const notice = ref('')

async function submit(event) {
  if (pending.value) return

  pending.value = true
  error.value = ''
  notice.value = ''
  try {
    if (event.submitter?.value === 'register') {
      await authApi.register(credentials)
      notice.value = 'Регистрация завершена. Теперь можно войти.'
    } else {
      await authApi.login(credentials)
      await router.replace({ name: 'persons' })
    }
  } catch (e) {
    error.value = e.message
  } finally {
    pending.value = false
  }
}
</script>

<template>
  <section class="card login">
    <h1>Вход</h1>
    <form class="form" @submit.prevent="submit">
      <label>
        Логин
        <input v-model="credentials.username" name="username" autocomplete="username" required />
      </label>
      <label>
        Пароль
        <input v-model="credentials.password" name="password" type="password" autocomplete="current-password" required />
      </label>
      <p v-if="error" class="banner error">{{ error }}</p>
      <p v-if="notice" class="banner" role="status">{{ notice }}</p>
      <div class="actions">
        <button type="submit" value="login" :disabled="pending">Вход</button>
        <button type="submit" value="register" class="secondary" :disabled="pending">Регистрация</button>
      </div>
    </form>
  </section>
</template>

<style scoped>
.login {
  max-width: 520px;
}
</style>
