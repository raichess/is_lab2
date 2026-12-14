<script setup>
import { ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { authApi } from './api'

const route = useRoute()
const router = useRouter()
const loggingOut = ref(false)
const logoutError = ref('')

async function logout() {
  loggingOut.value = true
  logoutError.value = ''
  try {
    await authApi.logout()
    await router.replace({ name: 'login' })
  } catch (e) {
    if (e.status !== 403) logoutError.value = e.message
  } finally {
    loggingOut.value = false
  }
}
</script>

<template>
  <header v-if="route.matched.length && route.name !== 'login'" class="menu">
    <nav class="main-nav">
      <RouterLink :to="{ name: 'persons' }">Список</RouterLink>
      <RouterLink to="/create">Создать</RouterLink>
      <RouterLink to="/person">Найти </RouterLink>
      <RouterLink to="/edit">Изменить</RouterLink>
      <RouterLink to="/delete">Удалить</RouterLink>
      <RouterLink to="/references">Координаты и локации</RouterLink>
      <RouterLink to="/special">Специальные операции</RouterLink>
      <RouterLink to="/import-history">История импорта</RouterLink>
      <button type="button" class="secondary" :disabled="loggingOut" @click="logout">Выйти</button>
    </nav>
  </header>
  <main>
    <p v-if="logoutError && route.name !== 'login'" class="banner error">{{ logoutError }}</p>
    <RouterView />
  </main>
</template>
