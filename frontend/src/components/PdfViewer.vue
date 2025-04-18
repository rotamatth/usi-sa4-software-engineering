<!-- filepath: src/components/PdfViewer.vue -->
<template>
    <iframe
        :src="`/pdfjs/web/viewer.html?file=${encodeURIComponent(
            proxiedFileUrl
        )}`"
        width="100%"
        height="100%"
        style="border: none"
    ></iframe>
</template>

<script>
export default {
    props: {
        fileUrl: {
            type: String,
            required: true,
        },
    },
    computed: {
        proxiedFileUrl() {
            // Use an absolute URL that matches the viewer's origin
            return `${window.location.origin}/files/${this.fileUrl
                .split("/")
                .pop()}`;
        },
    },
    mounted() {
        console.log(
            "Iframe source URL:",
            `/web/viewer.html?file=${encodeURIComponent(this.proxiedFileUrl)}`
        );
    },
};
</script>

<style scoped>
iframe {
    width: 100%;
    height: 100%;
    border: none;
}
</style>
