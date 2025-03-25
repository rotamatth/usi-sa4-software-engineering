
<template>
  <div class="info-card">
    <div class="info-title">{{ title }}</div>
    <div class="info-value">{{ value }}</div>
    <div class="info-subtitle" v-if="subtitle">{{ subtitle }}</div>
  </div>
</template>

<script setup>
defineProps({
  title: String,
  value: String,
  subtitle: String
})
</script>

<style scoped>
.info-card {
  flex: 1;
  background: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  text-align: center;
}

.info-title {
  font-size: 16px;
  color: #555;
}

.info-value {
  font-size: 24px;
  font-weight: bold;
  margin: 8px 0;
}

.info-subtitle {
  font-size: 12px;
  color: #999;
}
</style>
