<script setup>
import { RouterView, useRoute } from 'vue-router'
import { computed } from 'vue'
import NavigationBar from "@/components/NavigationBar.vue";
import MiscellaneousBar from "@/components/MiscellaneousBar.vue";
import "./assets/main.css";
import 'primeicons/primeicons.css'

const route = useRoute()
const isLandingPage = computed(() => route.path === '/' || route.path === '/login')
</script>

<template>
    <NavigationBar v-if="!isLandingPage" />
    
    <RouterView />
    <MiscellaneousBar/>
</template>

<style scoped>

</style>