<script setup>
import { RouterView } from 'vue-router'
import NavigationBar from "@/components/NavigationBar.vue";
import MiscellaneousBar from "@/components/MiscellaneousBar.vue";
</script>

<template>
    <NavigationBar />
    <RouterView />
    <MiscellaneousBar />
</template>

<style scoped>
</style>
