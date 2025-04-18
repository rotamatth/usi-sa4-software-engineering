import { fileURLToPath, URL } from "node:url";
import path from "path";

import { defineConfig } from "vite";
import vue from "@vitejs/plugin-vue";
import vueJsx from "@vitejs/plugin-vue-jsx";
import vueDevTools from "vite-plugin-vue-devtools";
import commonjs from "vite-plugin-commonjs";

export default defineConfig({
    plugins: [vue(), vueJsx(), vueDevTools(), commonjs()],
    resolve: {
        alias: {
            "@": path.resolve(__dirname, "./src"),
        },
    },
    server: {
        proxy: {
            "/api": {
                target: "http://localhost:8080",
                changeOrigin: true,
                rewrite: (path) => path.replace(/^\/api/, ""),
            },
            "/login": {
                target: "http://localhost:8080",
                changeOrigin: true,
            },
            "/oauth2": {
                target: "http://localhost:8080",
                changeOrigin: true,
            },
            "/files": {
                target: "http://localhost:8080", // Your backend server
                changeOrigin: true,
            },
            "/proxy": {
                target: "http://localhost:8080", // Your Spring Boot backend
                changeOrigin: true,
                rewrite: (path) => path.replace(/^\/proxy/, "/proxy"), // Keep the path as-is
            },
        },
    },
    define: {
        "process.env": {}, // Define an empty process.env object
    },
});
