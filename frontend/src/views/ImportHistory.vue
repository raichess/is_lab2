<script setup>
import { onMounted, ref } from 'vue'
import { importHistoryApi } from '../api'

const history = ref(null)
const error = ref('')

onMounted(async () => {
  try {
    history.value = await importHistoryApi.list()
  } catch (e) {
    error.value = e.message
  }
})
</script>

<template>
  <h1>История импорта</h1>
  <p v-if="error" class="banner error">{{ error }}</p>

  <div v-else class="table-wrap">
    <table>
      <thead>
      <tr>
        <th scope="col">ID операции</th>
        <th scope="col">Статус</th>
        <th scope="col">Пользователь</th>
        <th scope="col">Количество добавленных объектов</th>
      </tr>
      </thead>
      <tbody>
      <tr v-if="history === null">
        <td colspan="4" class="empty">Загрузка…</td>
      </tr>
      <tr v-else-if="history.length === 0">
        <td colspan="4" class="empty">Нет операций импорта</td>
      </tr>
      <tr v-for="entry in history" :key="entry.id">
        <td>{{ entry.id }}</td>
        <td>{{ entry.status }}</td>
        <td>{{ entry.username }}</td>
        <td>{{ entry.count ?? '—' }}</td>
      </tr>
      </tbody>
    </table>
  </div>
</template>
