<template>
    <div class="material-detail-page">
        <main class="main-content">
            <div class="content-wrapper">
                <div class="material-container">
                    <div class="header-section">
                        <h1 class="page-title">
                            <i :class="getResourceIcon(material?.icon)"></i>
                            {{ material?.title }}
                        </h1>
                        <template v-if="isMarkdownContent && material?.fileId">
                            <button class="public-ai-btn" @click="goToPublicAIHistory">
                                see published questions
                            </button>
                        </template>
                        <p class="material-description">
                            {{ material?.description }}
                        </p>
                    </div>

                    <div class="content-section">
                        <div class="material-content">
                            <!-- Loading State -->
                            <div v-if="loading" class="loading-container">
                                <i class="pi pi-spin pi-spinner"></i>
                                <span>Loading content...</span>
                            </div>

                            <!-- Error State -->
                            <div v-else-if="error" class="error-container">
                                <i class="pi pi-exclamation-triangle"></i>
                                <span>{{ error }}</span>
                            </div>

                            <!-- Content Display -->
                            <div v-else class="content-display">
                                <!-- Render PDF -->
                                <div
                                    v-if="isPdfContent && material.fileId"
                                    class="pdf-viewer"
                                >
                                    <PdfViewer
                                        :fileUrl="`${import.meta.env.VITE_BACKEND_BASE_URL}/files/${material.fileId}`"
                                    />
                                </div>

                                <!-- Render Markdown -->
                                <div
                                    v-else-if="isMarkdownContent"
                                    class="markdown-viewer"
                                    v-html="renderedMarkdown"
                                ></div>

                                <div
                                    v-else-if="isWikipediaContent"
                                    class="wikipedia-content"
                                >
                                    <!-- Button to open the link in a new tab -->
                                    <div class="new-link-button-container">
                                        <a
                                            :href="material.url"
                                            target="_blank"
                                            rel="noopener noreferrer"
                                            class="new-styled-link-button"
                                        >
                                            Open Link
                                        </a>
                                    </div>

                                    <!-- Description text -->
                                    <div class="link-description-container">
                                        <p class="link-description-text">
                                            Clicking the button above will open:
                                        </p>
                                    </div>

                                    <!-- Display the URL as plain text -->
                                    <div class="link-text-container">
                                        <span class="plain-text">{{
                                            material.url
                                        }}</span>
                                    </div>

                                    <!-- Divider Line -->
                                    <div class="divider-line"></div>
                                    <div v-html="wikipediaContent"></div>
                                </div>

                                <!-- Render Website Link -->
                                <div
                                    v-else-if="isUrlContent && material.url"
                                    class="external-link-container"
                                >

                                    <!-- Button to open the link in a new tab -->
                                    <div class="new-link-button-container">
                                        <a
                                            :href="material.url"
                                            target="_blank"
                                            rel="noopener noreferrer"
                                            class="new-styled-link-button"
                                        >
                                            Open Link
                                        </a>
                                    </div>

                                    <!-- Description text -->
                                    <div class="link-description-container">
                                        <p class="link-description-text">
                                            Clicking the button above will open:
                                        </p>
                                    </div>

                                    <!-- Display the URL as plain text -->
                                    <div class="link-text-container">
                                        <span class="plain-text">{{
                                            material.url
                                        }}</span>
                                    </div>

                                    <!-- Divider Line -->
                                    <div class="divider-line"></div>

                                    <!-- Embedded iframe -->
                                    <iframe
                                        :src="`/proxy?url=${encodeURIComponent(
                                            material.url
                                        )}`"
                                        class="website-viewer"
                                        frameborder="0"
                                        allowfullscreen
                                    ></iframe>
                                </div>

                                <!-- Render Unsupported Content -->
                                <div v-else class="unsupported-content">
                                    <i class="pi pi-exclamation-circle"></i>
                                    <span>
                                        This content type is not supported for
                                        preview.
                                    </span>
                                </div>
                            </div>
                        </div>
                        
                        <!-- Ask AI Tool -->
                        <AskAITool 
                            v-if="material && material.fileId && !loading && (isMarkdownContent || isPdfContent) && currentUserId"
                            :fileId="material.fileId"
                            :container="isMarkdownContent ? '.markdown-viewer' : '.pdf-viewer'"
                            :userId="currentUserId"
                        />
                    </div>
                </div>
            </div>
        </main>
    </div>
</template>

<script>
import { onMounted, ref, computed, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import { useUsersStore } from "@/stores/users";
import PdfViewer from "@/components/PdfViewer.vue";
import AskAITool from "@/components/AskAITool.vue";
import * as pdfjsLib from "pdfjs-dist";
import hljs from "highlight.js";
import "highlight.js/styles/github-dark.css";
import "highlight.js/styles/github.css";
import "highlight.js/styles/monokai.css";
import "highlight.js/styles/vs.css";
import MarkdownIt from "markdown-it";
import markdownItMathjax3 from "markdown-it-mathjax3";
import markdownItMultimdTable from "markdown-it-multimd-table";
import markdownItFootnote from "markdown-it-footnote";
import markdownItTaskLists from "markdown-it-task-lists";

// Add anchor functionality to headers
const md = MarkdownIt({
    html: true,
    linkify: true,
    typographer: true,
    breaks: true,
    highlight: function (str, lang) {
        if (lang && hljs.getLanguage(lang)) {
            try {
                const highlighted = hljs.highlight(str, {
                    language: lang,
                }).value;
                return `<pre class="code-block"><code class="hljs language-${lang}"><div class="code-header"><button class="theme-toggle" onclick="window.toggleCodeTheme(this)">🎨<span class="theme-dots" data-position="0"><span class="dot"></span><span class="dot"></span><span class="dot"></span><span class="dot"></span></span></button></div>${highlighted}</code></pre>`;
            } catch (__) {}
        }
        return `<pre class="code-block"><code class="hljs"><div class="code-header"><button class="theme-toggle" onclick="window.toggleCodeTheme(this)">🎨<span class="theme-dots" data-position="0"><span class="dot"></span><span class="dot"></span><span class="dot"></span><span class="dot"></span></span></button></div>${md.utils.escapeHtml(
            str
        )}</code></pre>`;
    },
})
    .use(markdownItMultimdTable, {
        multiline: true,
        rowspan: true,
        headerless: true,
        multibody: true,
    })
    .use(markdownItFootnote)
    .use(markdownItTaskLists)
    .use(markdownItMathjax3);

// Add custom header rendering
md.renderer.rules.heading_open = (tokens, idx, options, env, self) => {
    const token = tokens[idx];
    const title = tokens[idx + 1].content;
    const slug = title
        .toLowerCase()
        .replace(/[^\w\s-]/g, "")
        .replace(/\s+/g, "-");

    return `<${token.tag} id="${slug}">
            <a class="heading-anchor" href="#${slug}">
                <span class="anchor-link">#</span>
            </a>`;
};

md.renderer.rules.heading_close = (tokens, idx) => {
    return `</${tokens[idx].tag}>`;
};

// Function to render markdown content
const renderMarkdown = (content) => {
    try {
        return md.render(content);
    } catch (error) {
        console.error("Error rendering markdown:", error);
        return `<div class='markdown-error'>Error rendering markdown: ${error.message}</div>`;
    }
};

// Set the worker source manually
pdfjsLib.GlobalWorkerOptions.workerSrc = "/pdf.worker.mjs";

// Add table theme toggle function to window object
window.toggleTableTheme = (button) => {
    const themes = ["default", "dark", "stripe", "minimal"];
    const tableContainer = button.closest(".table-container");
    const currentTheme = tableContainer.getAttribute("data-theme") || themes[0];
    const nextTheme =
        themes[(themes.indexOf(currentTheme) + 1) % themes.length];
    const dots = button.querySelector(".theme-dots");

    // Update dots
    dots.setAttribute("data-position", themes.indexOf(nextTheme));

    // Update theme
    themes.forEach((theme) => tableContainer.classList.remove(theme));
    tableContainer.classList.add(nextTheme);
    tableContainer.setAttribute("data-theme", nextTheme);
};

// Modify markdown renderer to wrap tables with container and add theme toggle
md.renderer.rules.table_open = (tokens, idx, options, env, self) => {
    return `<div class="table-container default">
              <div class="table-header">
                <button class="theme-toggle" onclick="window.toggleTableTheme(this)">
                    🎨
                    <span class="theme-dots" data-position="0">
                        <span class="dot"></span>
                        <span class="dot"></span>
                        <span class="dot"></span>
                        <span class="dot"></span>
                    </span>
                </button>
              </div>
              <table>`;
};

md.renderer.rules.table_close = () => "</table></div>";

// Add theme cycling function to window object
window.toggleCodeTheme = (button) => {
    const themes = ["github-dark", "github", "monokai", "vs"];
    const codeBlock = button.closest(".code-block");
    const currentTheme = codeBlock.getAttribute("data-theme") || themes[0];
    const nextTheme =
        themes[(themes.indexOf(currentTheme) + 1) % themes.length];
    const dots = button.querySelector(".theme-dots");

    // Update dots
    dots.setAttribute("data-position", themes.indexOf(nextTheme));

    // Remove all theme classes
    themes.forEach((theme) => {
        codeBlock.classList.remove(theme);
        codeBlock.classList.remove(`hljs-${theme}`);
    });

    // Add new theme
    codeBlock.classList.add(nextTheme);
    codeBlock.classList.add(`hljs-${nextTheme}`);
    codeBlock.setAttribute("data-theme", nextTheme);
};

export default {
    name: "MaterialDetailView",
    components: {
        PdfViewer,
        AskAITool,
    },
    setup() {
        const route = useRoute();
        const router = useRouter();
        const usersStore = useUsersStore();
        const loading = ref(false);
        const error = ref(null);
        const material = ref(null);
        const wikipediaContent = ref("");
        const currentUserId = ref(null);

        // Determine the icon based on the material type
        const getResourceIcon = (icon) => {
            const icons = {
                pdf: "pi-file-pdf",
                markdown: "pi-file",
                url: "pi-link",
                default: "pi-file",
            };
            return `pi ${icons[icon] || icons.default}`;
        };

        // Computed properties for content type checks
        const isPdfContent = computed(
            () => material.value?.contentType === "pdf"
        );
        const isMarkdownContent = computed(
            () => material.value?.contentType === "md"
        );
        const isUrlContent = computed(
            () => material.value?.contentType === "url"
        );
        const isWikipediaContent = computed(() => {
            return material.value?.url?.includes("wikipedia.org");
        });
        const getLanguageFromUrl = (url) => {
            const match = url.match(/https?:\/\/([a-z]{2})\.wikipedia\.org/);
            return match ? match[1] : "en"; // Default to "en" if no match
        };

        const fetchWikipediaContent = async (url) => {
            try {
                const language = getLanguageFromUrl(url); // Extract language code
                const pageTitle = url.split("/").pop(); // Extract the page title from the URL
                const apiUrl = `https://${language}.wikipedia.org/api/rest_v1/page/html/${encodeURIComponent(
                    pageTitle
                )}`;

                const response = await fetch(apiUrl);

                if (!response.ok) {
                    throw new Error(
                        `Failed to fetch Wikipedia content: ${response.statusText}`
                    );
                }

                const htmlContent = await response.text();
                wikipediaContent.value = htmlContent; // Render the full HTML content
            } catch (err) {
                error.value = err.message;
                console.error("Error fetching Wikipedia content:", err);
            }
        };

        // Create a ref to store the rendered markdown
        const renderedMarkdown = ref("");

        // Watch for changes in material content and update renderedMarkdown
        watch(
            () => material.value?.content,
            async (newContent) => {
                if (isMarkdownContent.value && newContent) {
                    renderedMarkdown.value = await renderMarkdown(newContent);
                }
            },
            { immediate: true }
        );

        // Check if URL can be embedded
        const canEmbedUrl = computed(() => {
            const url = material.value?.url;
            return url && url.startsWith("http");
        });

        // Fetch current user information
        const fetchCurrentUser = async () => {
            try {
                await usersStore.fetchUsers();
                if (usersStore.users && usersStore.users.length > 0) {
                    currentUserId.value = usersStore.users[0].id;
                    console.log('Current user ID:', currentUserId.value);
                }
            } catch (err) {
                console.error('Error fetching current user:', err);
            }
        };

        // Fetch material details on mount
        onMounted(async () => {
            loading.value = true;
            
            // Fetch current user first
            await fetchCurrentUser();
            
            try {
                const materialId = route.params.materialId;

                // Fetch material details from the backend
                const response = await fetch(
                    `${import.meta.env.VITE_BACKEND_BASE_URL}/materials/${materialId}`,
                    {
                        method: "GET",
                        headers: {
                            "Content-Type": "application/json",
                            Accept: "application/json",
                        },
                        credentials: "include",
                    }
                );

                if (!response.ok) {
                    throw new Error(
                        `Failed to fetch material: ${response.statusText}`
                    );
                }

                const data = await response.json();

                // Check if the material is valid
                if (!data || (!data.fileId && data.contentType !== "url")) {
                    throw new Error("Material not found or unsupported type");
                }

                material.value = data;

                if (isWikipediaContent.value) {
                    await fetchWikipediaContent(data.url);
                }

                // If the material is a Markdown file, fetch its content
                if (data.contentType === "md" && data.fileId) {
                    const markdownResponse = await fetch(
                        `${import.meta.env.VITE_BACKEND_BASE_URL}/files/${data.fileId}`,
                        {
                            method: "GET",
                            headers: {
                                "Content-Type": "application/json",
                                Accept: "application/json",
                            },
                            credentials: "include", // Include cookies for authentication
                        }
                    );

                    if (!markdownResponse.ok) {
                        throw new Error(
                            `Failed to fetch Markdown file: ${markdownResponse.statusText}`
                        );
                    }

                    const markdownContent = await markdownResponse.text();
                    material.value.content = markdownContent; // Store the Markdown content
                }

                console.log("Fetched Material:", material.value);
            } catch (err) {
                error.value = err.message;
                console.error("Error loading material:", err);
            } finally {
                loading.value = false;
            }

            document.querySelectorAll("pre code").forEach((block) => {
                hljs.highlightBlock(block);
            });
        });

        const goToPublicAIHistory = () => {
            if (material.value?.fileId) {
                router.push(`/public-response/${material.value.fileId}`);
            }
        };

        return {
            material,
            loading,
            error,
            getResourceIcon,
            isPdfContent,
            isMarkdownContent,
            isUrlContent,
            renderedMarkdown,
            canEmbedUrl,
            isWikipediaContent,
            wikipediaContent,
            currentUserId,
            goToPublicAIHistory,
        };
    },
};
</script>

<style scoped>
.material-detail-page {
    display: flex;
    flex-direction: column;
    background-color: #f8f9fa;
    background-image: linear-gradient(to bottom right, #f8f9fa, #e9ecef);
    font-family: "Helvetica Neue", Arial, sans-serif;
    overflow: hidden;
    height: 100vh; /* Full viewport height */
}

.main-content {
    flex: 1;
    height: 100%; /* Ensure it fills the parent container */
    overflow: hidden; /* Prevent scrolling and overflow */
    position: relative;
    padding: 0;
}

.content-wrapper {
    max-width: 1200px;
    margin: 0 auto;
    padding: 30px 40px;
    height: calc(100vh - 110px); /* Subtract header/footer height */
    max-height: calc(100vh - 60px); /* Prevent overflow */
    overflow: hidden;
}

.material-container {
    display: flex;
    flex-direction: column;
    background-color: white;
    border-radius: 16px;
    box-shadow: 0 8px 24px rgba(0, 0, 0, 0.06);
    overflow: hidden;
    height: 95%; /* Ensure it fills the parent container */
}

.header-section {
    flex-shrink: 0; /* Prevent the header from shrinking */
    padding: 30px;
    border-bottom: 1px solid #e0e0e0;
}

.content-section {
    flex: 1; /* Allow the content section to grow */
    margin: 0;
    padding: 0;
    display: flex;
    flex-direction: column;
    overflow: hidden; /* Prevent content overflow */
}

.material-content {
    flex: 1; /* Allow it to grow and fill available space */
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    background-color: #f8f9fa;
    border-radius: 8px;
    padding: 0;
    overflow-y: auto; /* Enable vertical scrolling */
    width: 100%;
    height: 100%;
}

.pdf-viewer {
    width: 100%; /* Full width of the parent */
    height: 100%; /* Full height of the parent */
    background: #ffffff;
    font-family: Arial, sans-serif;
    line-height: 1.6;
    overflow-y: hidden; /* Enable scrolling if content overflows */
    box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

.markdown-viewer {
    width: 98%;
    height: 98%;
    padding: 2rem 3rem;
    margin: 0 auto;
    overflow-y: auto;
    font-size: 16px;
    line-height: 1.8;
    color: #2c3e50;
    max-width: 900px; /* Limit maximum width for better readability */
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

/* Headers */
.markdown-viewer h1 {
    font-size: 2.5em;
    margin-top: 1em;
    margin-bottom: 0.5em;
    color: #2c3e50;
    border-bottom: 2px solid #eaecef;
    padding-bottom: 0.3em;
}

.markdown-viewer h2 {
    font-size: 2em;
    margin-top: 1.5em;
    margin-bottom: 0.5em;
    color: #34495e;
    border-bottom: 1px solid #eaecef;
    padding-bottom: 0.3em;
}

.markdown-viewer h3 {
    font-size: 1.5em;
    margin-top: 1.2em;
    margin-bottom: 0.5em;
    color: #3c4858;
}

/* Paragraphs and basic text */
.markdown-viewer p {
    margin: 1em 0;
    line-height: 1.8;
    color: #2c3e50;
}

/* Lists */
.markdown-viewer ul,
.markdown-viewer ol {
    padding-left: 2em;
    margin: 1em 0;
}

.markdown-viewer ul {
    list-style-type: disc;
}

.markdown-viewer ol {
    list-style-type: decimal;
}

.markdown-viewer li {
    margin: 0.5em 0;
    line-height: 1.6;
}

.markdown-viewer li > ul,
.markdown-viewer li > ol {
    margin: 0.5em 0;
}

/* Code blocks */
.markdown-viewer pre {
    background: #2d2d2d; /* Dark background for code blocks */
    color: #f8f8f2; /* Light text color for contrast */
    border-radius: 6px;
    padding: 16px;
    margin: 1.5em 0;
    overflow-x: auto;
    font-family: "SFMono-Regular", Consolas, "Liberation Mono", Menlo, monospace;
    font-size: 0.85em;
    line-height: 1.45;
}

.markdown-viewer code {
    font-family: "SFMono-Regular", Consolas, "Liberation Mono", Menlo, monospace;
    font-size: 0.85em;
    padding: 0.2em 0.4em;
    margin: 0;
    background: rgba(27, 31, 35, 0.05);
    border-radius: 3px;
}

.markdown-viewer pre code {
    background: none;
    padding: 0;
}

/* Blockquotes */
.markdown-viewer blockquote {
    margin: 1em 0;
    padding: 0.5em 1em;
    color: #6a737d;
    border-left: 0.25em solid #dfe2e5;
    background: #f8f9fa;
    border-radius: 0 3px 3px 0;
}

.markdown-viewer blockquote > :first-child {
    margin-top: 0;
}

.markdown-viewer blockquote > :last-child {
    margin-bottom: 0;
}

/* Tables */
.markdown-viewer :deep(table) {
    border: 1px solid #e0e4e8 !important;
    border-collapse: collapse !important;
    width: 100% !important;
    margin: 20px 0 !important;
    background-color: white !important;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05) !important;
    border-radius: 8px !important;
}

.markdown-viewer :deep(td),
.markdown-viewer :deep(th) {
    border: 1px solid #e0e4e8 !important;
    padding: 12px 16px !important;
    text-align: left !important;
}

.markdown-viewer :deep(th) {
    background-color: #f8fafc !important;
    color: #1a202c !important;
    font-weight: 600 !important;
    font-size: 0.95em !important;
    text-transform: uppercase !important;
    letter-spacing: 0.05em !important;
    border-bottom: 2px solid #e0e4e8 !important;
}

.markdown-viewer :deep(tr:nth-child(even)) {
    background-color: #f8fafc !important;
}

.markdown-viewer :deep(tr:hover) {
    background-color: #edf2f7 !important;
}

.markdown-viewer :deep(tr:last-child td) {
    border-bottom: none !important;
}

.markdown-viewer :deep(td) {
    color: #4a5568 !important;
    font-size: 0.95em !important;
}

/* Ensure table wrapper allows horizontal scroll on small screens */
.markdown-viewer .table-wrapper {
    overflow-x: auto;
    margin-bottom: 1em;
}

/* Definition Lists */
.markdown-viewer dl {
    margin: 1em 0;
}

.markdown-viewer dt {
    font-weight: 600;
    margin-top: 1em;
}

.markdown-viewer dd {
    margin-left: 2em;
    margin-bottom: 1em;
}

/* Line Blocks */
.markdown-viewer .line-block {
    margin: 1em 0;
    line-height: 1.5;
    padding-left: 1.5em;
    border-left: 4px solid #eaecef;
}

/* Links */
.markdown-viewer a {
    color: #0366d6;
    text-decoration: none;
}

.markdown-viewer a:hover {
    text-decoration: underline;
}

/* Images */
.markdown-viewer img {
    max-width: 100%;
    height: auto;
    margin: 1em 0;
    display: block;
}

/* Math */
.markdown-viewer .math {
    overflow-x: auto;
    margin: 1em 0;
}

.markdown-viewer .math-inline {
    padding: 0.2em 0.4em;
}

/* Horizontal Rules */
.markdown-viewer hr {
    height: 0.25em;
    padding: 0;
    margin: 24px 0;
    background-color: #e1e4e8;
    border: 0;
}

/* Footnotes */
.markdown-viewer .footnotes {
    margin-top: 2em;
    padding-top: 1em;
    border-top: 1px solid #eaecef;
}

.markdown-viewer .footnotes ol {
    padding-left: 1em;
}

.markdown-viewer .footnotes li {
    font-size: 0.9em;
    color: #6a737d;
}

/* Code highlighting */
.markdown-viewer .hljs {
    display: block;
    overflow-x: auto;
    padding: 1em;
    color: #333;
    background: #f8f9fa;
}

/* Tables - with increased specificity and better inheritance control */
.markdown-viewer > table,
.markdown-viewer table {
    border-collapse: collapse !important;
    border-spacing: 0 !important;
    width: 100% !important;
    margin: 25px 0 !important;
    font-size: 0.9em !important;
    font-family: sans-serif !important;
    min-width: 400px !important;
    background-color: #ffffff !important;
    border: 2px solid #333333 !important;
    table-layout: fixed !important;
    display: table !important;
}

.markdown-viewer table *,
.markdown-viewer > table * {
    border-color: inherit !important;
}

.markdown-viewer table > tbody,
.markdown-viewer > table > tbody {
    display: table-row-group !important;
    border-color: inherit !important;
    vertical-align: inherit !important;
}

.markdown-viewer table > tbody > tr,
.markdown-viewer > table > tbody > tr {
    display: table-row !important;
    vertical-align: inherit !important;
    border: 2px solid #333333 !important;
}

.markdown-viewer table th,
.markdown-viewer table td,
.markdown-viewer > table th,
.markdown-viewer > table td {
    display: table-cell !important;
    padding: 12px 15px !important;
    border: 2px solid #333333 !important;
    vertical-align: middle !important;
}

.external-link a {
    color: #007bff;
    text-decoration: none;
    font-size: 18px;
}

.external-link a:hover {
    text-decoration: underline;
}

.loading-container,
.error-container,
.unsupported-content {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    height: 400px;
    gap: 15px;
    color: #666;
}

.loading-container i,
.error-container i,
.unsupported-content i {
    font-size: 48px;
    color: #0066cc;
}

.error-container i {
    color: #dc3545;
}

.unsupported-content i {
    color: #ffc107;
}

.content-display {
    width: 100%; /* Full width of the parent */
    height: 100%; /* Full height of the parent */
    display: flex; /* Use flexbox for alignment */
    flex-direction: column; /* Stack children vertically */
    overflow: hidden; /* Prevent content overflow */
}

.content-display pre {
    white-space: pre-wrap;
    word-wrap: break-word;
    font-family: "Courier New", Courier, monospace;
    line-height: 1.6;
}

.link-button-container {
    display: flex;
    justify-content: center;
    align-items: center;
    margin-top: 20px;
}

.styled-link-button {
    display: inline-block;
    padding: 20px 40px; /* Increase padding for a larger button */
    font-size: 22px; /* Increase font size */
    font-weight: bold; /* Make the text bold */
    color: #ffffff; /* Ensure text color is always white */
    background-color: #007bff; /* Blue background */
    border: none;
    border-radius: 12px; /* Slightly larger border radius */
    text-decoration: none;
    text-align: center;
    transition: background-color 0.3s ease, transform 0.2s ease;
    box-shadow: 0 6px 10px rgba(0, 0, 0, 0.15); /* Stronger shadow for emphasis */
    white-space: nowrap; /* Prevent text wrapping */
}

.styled-link-button:hover {
    background-color: #0056b3; /* Darker blue on hover */
    transform: translateY(-3px); /* Slightly larger hover effect */
    box-shadow: 0 8px 12px rgba(0, 0, 0, 0.2); /* Stronger shadow on hover */
}

.styled-link-button:active {
    background-color: #004085; /* Even darker blue on click */
    transform: translateY(0);
    box-shadow: 0 6px 10px rgba(0, 0, 0, 0.15);
}

.link-text-container {
    display: flex;
    justify-content: center;
    align-items: center;
    margin-top: 20px;
    margin-bottom: 20px; /* Add spacing below the link text */
}

.link-text {
    font-size: 20px; /* Increase font size for better visibility */
    color: #333; /* Darker color for better contrast */
    word-break: break-word; /* Allow long URLs to break */
    text-decoration: underline;
    cursor: pointer;
}

.link-text:hover {
    color: #007bff; /* Match the button hover color */
    text-decoration: none; /* Remove underline on hover */
}

.new-link-button-container {
    display: flex;
    justify-content: center;
    align-items: center;
    margin-top: 20px;
    margin-bottom: 20px; /* Add spacing below the button */
    color: white;
}

.new-styled-link-button {
    display: inline-block;
    padding: 20px 40px; /* Increase padding for a larger button */
    font-size: 22px; /* Increase font size */
    font-weight: bold; /* Make the text bold */
    color: #ffffff !important; /* Ensure text color is always white */
    background-color: #007bff; /* Blue background */
    border: none;
    border-radius: 12px; /* Slightly larger border radius */
    text-decoration: none;
    text-align: center;
    transition: background-color 0.3s ease, transform 0.2s ease;
    box-shadow: 0 6px 10px rgba(0, 0, 0, 0.15); /* Stronger shadow for emphasis */
    white-space: nowrap; /* Prevent text wrapping */
}

.new-styled-link-button:hover {
    background-color: #0056b3; /* Darker blue on hover */
    transform: translateY(-3px); /* Slightly larger hover effect */
    box-shadow: 0 8px 12px rgba(0, 0, 0, 0.2); /* Stronger shadow on hover */
}

.new-styled-link-button:active {
    background-color: #004085; /* Even darker blue on click */
    transform: translateY(0);
    box-shadow: 0 6px 10px rgba(0, 0, 0, 0.15);
}

.new-link-text-container {
    margin-top: 20px; /* Add spacing above the container */
    text-align: center; /* Center-align the content */
    padding: 10px 20px; /* Add padding for better spacing */
    background-color: #f8f9fa; /* Light background for contrast */
    border-radius: 8px; /* Rounded corners for a modern look */
    box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1); /* Subtle shadow for emphasis */
}

.link-description {
    font-size: 18px; /* Slightly larger font size */
    color: #555; /* Neutral color for the description */
    margin-bottom: 10px; /* Add spacing below the description */
    font-weight: 500; /* Slightly bold for emphasis */
}

.new-link-text {
    font-size: 20px; /* Larger font size for better readability */
    color: #007bff; /* Blue color for the link */
    text-decoration: none; /* Remove underline by default */
    word-break: break-word; /* Allow long URLs to break */
    font-weight: bold; /* Make the link text bold */
}

.new-link-text:hover {
    color: #0056b3; /* Darker blue on hover */
    text-decoration: underline; /* Add underline on hover */
}

.external-link-container {
    width: 100%; /* Full width of the parent */
    height: 100%; /* Full height of the parent */
    display: flex;
    flex-direction: column; /* Stack children vertically */
    overflow: hidden; /* Prevent content overflow outside the container */
}

.website-viewer {
    width: 100%; /* Full width of the container */
    height: 100%; /* Full height of the container */
    border: none; /* Remove the default border */
    flex-grow: 1; /* Ensure the iframe fills the remaining space */
    overflow: auto; /* Enable scrolling inside the iframe */
}

.divider-line {
    width: 100%; /* Full width of the container */
    height: 1px; /* Thin line */
    background-color: #e0e0e0; /* Light gray color */
    margin: 20px 0; /* Add spacing above and below the line */
}

.wikipedia-content {
    padding: 20px;
    background-color: #ffffff;
    border-radius: 8px;
    box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
    line-height: 1.8;
    font-family: Arial, sans-serif;
    color: #333;
    overflow-y: auto;
}

.wikipedia-content h1,
.wikipedia-content h2,
.wikipedia-content h3 {
    color: #2c3e50;
    margin-top: 20px;
    margin-bottom: 10px;
    border-bottom: 1px solid #e0e0e0;
    padding-bottom: 5px;
}

.wikipedia-content h1 {
    font-size: 2em;
}

.wikipedia-content h2 {
    font-size: 1.75em;
}

.wikipedia-content h3 {
    font-size: 1.5em;
}

.wikipedia-content p {
    margin-bottom: 15px;
    color: #555;
}

.wikipedia-content a {
    color: #007bff;
    text-decoration: none;
}

.wikipedia-content a:hover {
    text-decoration: underline;
}

.wikipedia-content ul,
.wikipedia-content ol {
    margin-left: 20px;
    margin-bottom: 15px;
}

.wikipedia-content ul {
    list-style-type: disc;
}

.wikipedia-content ol {
    list-style-type: decimal;
}

.wikipedia-content table {
    width: 100%;
    border-collapse: collapse;
    margin-bottom: 20px;
}

.wikipedia-content table th,
.wikipedia-content table td {
    border: 1px solid #ddd;
    padding: 10px;
    text-align: left;
}

.wikipedia-content table th {
    background-color: #f8f9fa;
    font-weight: bold;
}

.wikipedia-content img {
    max-width: 100%;
    height: auto;
    display: block;
    margin: 10px 0;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.wikipedia-content blockquote {
    margin: 20px 0;
    padding: 10px 20px;
    background-color: #f9f9f9;
    border-left: 4px solid #ccc;
    font-style: italic;
    color: #555;
}

.wikipedia-content code {
    background-color: #f8f9fa;
    padding: 2px 4px;
    border-radius: 4px;
    font-family: "Courier New", Courier, monospace;
    color: #e74c3c;
}

.wikipedia-content pre {
    background-color: #f8f9fa;
    padding: 10px;
    border-radius: 8px;
    overflow-x: auto;
    font-family: "Courier New", Courier, monospace;
    margin-bottom: 20px;
}

.wikipedia-content caption {
    caption-side: bottom;
    text-align: center;
    font-size: 0.9em;
    color: #666;
    margin-top: 5px;
}

.wikipedia-content .infobox {
    width: 100%; /* Full width for smaller screens */
    max-width: 300px; /* Limit the width for larger screens */
    margin: 20px auto; /* Center the infobox */
    background-color: #f8f9fa; /* Light background for contrast */
    border: 1px solid #ddd; /* Subtle border */
    border-radius: 8px; /* Rounded corners */
    box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1); /* Subtle shadow */
    font-family: Arial, sans-serif;
    font-size: 14px;
    color: #333;
    overflow: hidden; /* Prevent overflow */
}

.wikipedia-content .infobox th {
    background-color: #007bff; /* Blue background for headers */
    color: #ffffff; /* White text for headers */
    font-weight: bold;
    text-align: left;
    padding: 10px;
    border-bottom: 1px solid #ddd; /* Add a border below the header */
}

.wikipedia-content .infobox td {
    padding: 10px;
    border-bottom: 1px solid #ddd; /* Add a border below each cell */
    vertical-align: top; /* Align text to the top */
}

.wikipedia-content .infobox tr:last-child td {
    border-bottom: none; /* Remove border for the last row */
}

.wikipedia-content .infobox caption {
    caption-side: top;
    font-size: 16px;
    font-weight: bold;
    color: #333;
    margin-bottom: 10px;
    text-align: center;
}

.wikipedia-content .infobox img {
    max-width: 100%; /* Ensure images fit within the infobox */
    height: auto;
    display: block;
    margin: 10px auto; /* Center the image */
    border-radius: 4px; /* Optional: Add rounded corners */
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1); /* Subtle shadow */
}

.wikipedia-content .infobox a {
    color: #007bff; /* Blue links */
    text-decoration: none;
}

.wikipedia-content .infobox a:hover {
    text-decoration: underline; /* Underline on hover */
}

@media (max-width: 768px) {
  .header-section {
    padding: 20px;
  }

  .markdown-viewer, .wikipedia-content {
    padding: 1.5rem; /* reduce padding for smaller screens */
    font-size: 15px; /* reduce font size for smaller screens */
  }

  .page-title {
    font-size: 1.5rem; /* reduce title font size */
    flex-direction: column; /* stack title and button vertically */
    align-items: flex-start;
  }

  .public-ai-btn {
    margin: 10px 0 0 0; /* adjust button margin */
    width: 100%;
  }
}

@media (max-width: 480px) {
  .content-wrapper {
    padding: 10px;
  }

  .header-section {
    padding: 15px;
  }

  .markdown-viewer {
    padding: 1rem;
    font-size: 14px; /* smaller font size for smaller screens */
  }

  /* code blocks and tables should scroll horizontally on small screens */
  pre, .table-container {
    overflow-x: auto;
    -webkit-overflow-scrolling: touch; /* smoothes out scrolling on iOS */
  }

  /* link button and description text should be smaller */
  .new-styled-link-button {
    padding: 15px 20px;
    font-size: 18px;
    width: 100%;
  }

  .link-description-text, .plain-text {
    font-size: 14px;
    padding: 0 10px;
  }
}

@media (max-width: 768px) {
  .pdf-viewer, .website-viewer {
    height: 60vh; /* limit height to avoid overflow */
    width: 100%;
  }

  /* remove fixed height for iframe and use aspect ratio instead */
  .external-link-container iframe {
    height: auto;
    min-height: 300px;
    aspect-ratio: 16/9; /* maintain aspect ratio */
  }
}

/* Update code block styling */
.markdown-viewer :deep(.code-block) {
    margin: 1.5em 0;
    padding: 1em;
    background: #282c34 !important;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.markdown-viewer :deep(.code-block code) {
    background: none !important;
    color: #abb2bf !important;
    padding: 0 !important;
    font-family: "Fira Code", "SFMono-Regular", Consolas, "Liberation Mono",
        Menlo, monospace !important;
    font-size: 0.9em !important;
    line-height: 1.5 !important;
}

/* Math equations styling */
.markdown-viewer :deep(.math-inline) {
    padding: 0 0.2em;
}

.markdown-viewer :deep(.math-display) {
    margin: 1em 0;
    overflow-x: auto;
    padding: 0.5em 0;
}

/* Header anchor links */
.markdown-viewer :deep(.heading-anchor) {
    color: inherit;
    text-decoration: none;
    display: inline-flex;
    align-items: center;
    gap: 8px;
    user-select: none;
    -webkit-user-select: none;
    -moz-user-select: none;
}

.markdown-viewer :deep(.anchor-link) {
    opacity: 0;
    color: #007bff;
    font-size: 0.8em;
    padding: 0 4px;
    transition: opacity 0.2s;
    position: absolute;
    transform: translateX(-100%);
    padding-right: 4px;
    user-select: none;
    -webkit-user-select: none;
    -moz-user-select: none;
}

.markdown-viewer :deep(h1:hover .anchor-link),
.markdown-viewer :deep(h2:hover .anchor-link),
.markdown-viewer :deep(h3:hover .anchor-link),
.markdown-viewer :deep(h4:hover .anchor-link),
.markdown-viewer :deep(h5:hover .anchor-link),
.markdown-viewer :deep(h6:hover .anchor-link) {
    opacity: 1;
}

.markdown-viewer :deep(h1),
.markdown-viewer :deep(h2),
.markdown-viewer :deep(h3),
.markdown-viewer :deep(h4),
.markdown-viewer :deep(h5),
.markdown-viewer :deep(h6) {
    position: relative;
    user-select: text;
    -webkit-user-select: text;
    -moz-user-select: text;
}

/* Highlight styles */
:deep(.highlight) {
    cursor: pointer;
    border-radius: 2px;
    transition: all 0.2s;
    display: inline;
    user-select: text;
    -webkit-user-select: text;
    -moz-user-select: text;
}

:deep(.highlight:hover) {
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

:deep(.highlight-yellow) {
    background-color: rgba(255, 255, 0, 0.3);
}

:deep(.highlight) * {
    user-select: text;
    -webkit-user-select: text;
    -moz-user-select: text;
}

/* Theme-specific styles */
.markdown-viewer :deep(.code-block.github-dark) {
    background: #1e1e1e !important;
}

.markdown-viewer :deep(.code-block.github) {
    background: #ffffff !important;
}

.markdown-viewer :deep(.code-block.monokai) {
    background: #272822 !important;
}

.markdown-viewer :deep(.code-block.vs) {
    background: #ffffff !important;
}

/* Code blocks */
.markdown-viewer :deep(.code-block) {
    margin: 1.5em 0;
    padding: 1em;
    background: #282c34 !important;
    border-radius: 8px;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
    position: relative;
}

.markdown-viewer :deep(.code-block code) {
    background: none !important;
    color: #abb2bf !important;
    padding: 0 !important;
    font-family: "Fira Code", "SFMono-Regular", Consolas, "Liberation Mono",
        Menlo, monospace !important;
    font-size: 0.9em !important;
    line-height: 1.5 !important;
    width: 100%;
    display: block;
}

.markdown-viewer :deep(.hljs) {
    background: #282c34 !important;
    color: #abb2bf !important;
    padding: 0 !important;
    white-space: pre;
    overflow-x: auto;
}

.markdown-viewer :deep(.hljs-keyword),
.markdown-viewer :deep(.hljs-operator) {
    color: #c678dd !important;
}

.markdown-viewer :deep(.hljs-function) {
    color: #61afef !important;
}

.markdown-viewer :deep(.hljs-string) {
    color: #98c379 !important;
}

.markdown-viewer :deep(.hljs-number) {
    color: #d19a66 !important;
}

.markdown-viewer :deep(.hljs-comment) {
    color: #5c6370 !important;
    font-style: italic !important;
}

.markdown-viewer :deep(.hljs-class) {
    color: #e5c07b !important;
}

.markdown-viewer :deep(.hljs-built_in) {
    color: #e06c75 !important;
}

/* Table themes and controls */
.markdown-viewer :deep(.table-container) {
    position: relative;
    margin: 1.5em 0;
    border-radius: 8px;
    overflow: hidden;
    transition: all 0.3s ease;
}

.markdown-viewer :deep(.table-header) {
    position: absolute;
    top: 0;
    right: 0;
    padding: 8px;
    opacity: 0;
    transition: opacity 0.2s ease;
    z-index: 1;
}

.markdown-viewer :deep(.table-container:hover .table-header) {
    opacity: 1;
}

/* Default theme */
.markdown-viewer :deep(.table-container.default) {
    background: white !important;
    border: 1px solid #e0e4e8 !important;
}

.markdown-viewer :deep(.table-container.default) th {
    background: #f8fafc !important;
    color: #1a202c !important;
    border-bottom: 2px solid #e0e4e8 !important;
}

.markdown-viewer :deep(.table-container.default) td {
    border: 1px solid #e0e4e8 !important;
    background: white !important;
    color: #4a5568 !important;
}

/* Dark theme */
.markdown-viewer :deep(.table-container.dark) {
    background: #1a202c !important;
    border: 1px solid #2d3748 !important;
}

.markdown-viewer :deep(.table-container.dark) th {
    background: #2d3748 !important;
    color: #fff !important;
    border-bottom: 2px solid #4a5568 !important;
}

.markdown-viewer :deep(.table-container.dark) td {
    border: 1px solid #2d3748 !important;
    color: #fff !important;
    background: #1a202c !important;
}

/* Stripe theme */
.markdown-viewer :deep(.table-container.stripe) {
    background: white !important;
    box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1) !important;
    border: none !important;
}

.markdown-viewer :deep(.table-container.stripe) th {
    background: #007bff !important;
    color: white !important;
    border: none !important;
}

.markdown-viewer :deep(.table-container.stripe) td {
    border: none !important;
    border-bottom: 1px solid #f0f0f0 !important;
    background: white !important;
    color: #4a5568 !important;
}

.markdown-viewer :deep(.table-container.stripe) tr:nth-child(even) td {
    background: #f8fafc !important;
}

/* Minimal theme */
.markdown-viewer :deep(.table-container.minimal) {
    background: transparent !important;
    border: none !important;
}

.markdown-viewer :deep(.table-container.minimal) th {
    background: transparent !important;
    border: none !important;
    border-bottom: 2px solid #000 !important;
    color: #000 !important;
}

.markdown-viewer :deep(.table-container.minimal) td {
    background: transparent !important;
    border: none !important;
    border-bottom: 1px solid #edf2f7 !important;
    color: #4a5568 !important;
}

.markdown-viewer :deep(.table-container table) {
    margin: 0 !important;
    width: 100% !important;
    border-collapse: collapse !important;
}

.markdown-viewer :deep(.table-container .theme-toggle) {
    background: rgba(0, 0, 0, 0.1);
    border: none;
    border-radius: 4px;
    padding: 4px 8px;
    cursor: pointer;
    font-size: 16px;
    transition: all 0.2s ease;
}

.markdown-viewer :deep(.table-container.dark .theme-toggle) {
    background: rgba(255, 255, 255, 0.1);
    color: white;
}

/* Theme toggle button dots */
.markdown-viewer :deep(.theme-dots) {
    display: flex;
    gap: 3px;
    margin-top: 2px;
    justify-content: center;
}

.markdown-viewer :deep(.dot) {
    width: 4px;
    height: 4px;
    background: rgba(255, 255, 255, 0.3);
    border-radius: 50%;
    transition: all 0.3s ease;
}

.markdown-viewer :deep(.theme-dots[data-position="0"]) .dot:nth-child(1),
.markdown-viewer :deep(.theme-dots[data-position="1"]) .dot:nth-child(2),
.markdown-viewer :deep(.theme-dots[data-position="2"]) .dot:nth-child(3),
.markdown-viewer :deep(.theme-dots[data-position="3"]) .dot:nth-child(4) {
    background: white;
    transform: scale(1.2);
}

.markdown-viewer :deep(.theme-toggle) {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 2px;
}

/* Theme-specific styles for code blocks */
.markdown-viewer :deep(.code-block.github-dark) {
    background: #1e1e1e !important;
}

.markdown-viewer :deep(.code-block.github-dark) code {
    color: #d4d4d4 !important;
}

.markdown-viewer :deep(.code-block.github) {
    background: #ffffff !important;
}

.markdown-viewer :deep(.code-block.github) code {
    color: #24292e !important;
}

.markdown-viewer :deep(.code-block.monokai) {
    background: #272822 !important;
}

.markdown-viewer :deep(.code-block.monokai) code {
    color: #f8f8f2 !important;
}

.markdown-viewer :deep(.code-block.vs) {
    background: #ffffff !important;
}

.markdown-viewer :deep(.code-block.vs) code {
    color: #000000 !important;
}

/* Ensure theme toggle is visible on light themes */
.markdown-viewer :deep(.code-block.github) .theme-toggle,
.markdown-viewer :deep(.code-block.vs) .theme-toggle {
    color: #1a1a1a !important;
}

.markdown-viewer :deep(.code-block.github) .dot,
.markdown-viewer :deep(.code-block.vs) .dot {
    background: rgba(0, 0, 0, 0.3) !important;
}

.markdown-viewer
    :deep(.code-block.github)
    .theme-dots[data-position="1"]
    .dot:nth-child(2),
.markdown-viewer
    :deep(.code-block.vs)
    .theme-dots[data-position="3"]
    .dot:nth-child(4) {
    background: #000 !important;
}

/* Fix light theme syntax highlighting */
.markdown-viewer :deep(.code-block.github) code,
.markdown-viewer :deep(.code-block.vs) code {
    color: #24292e !important;
}

.markdown-viewer :deep(.code-block.github) .hljs-keyword,
.markdown-viewer :deep(.code-block.vs) .hljs-keyword {
    color: #d73a49 !important;
}

.markdown-viewer :deep(.code-block.github) .hljs-string,
.markdown-viewer :deep(.code-block.vs) .hljs-string {
    color: #032f62 !important;
}

.markdown-viewer :deep(.code-block.github) .hljs-function,
.markdown-viewer :deep(.code-block.vs) .hljs-function {
    color: #6f42c1 !important;
}

.markdown-viewer :deep(.code-block.github) .hljs-comment,
.markdown-viewer :deep(.code-block.vs) .hljs-comment {
    color: #6a737d !important;
}

.markdown-viewer :deep(.code-block.github) .hljs-number,
.markdown-viewer :deep(.code-block.vs) .hljs-number {
    color: #005cc5 !important;
}

.markdown-viewer :deep(.code-block.github) .hljs-class,
.markdown-viewer :deep(.code-block.vs) .hljs-class {
    color: #6f42c1 !important;
}

.markdown-viewer :deep(.code-block.github) .hljs-built_in,
.markdown-viewer :deep(.code-block.vs) .hljs-built_in {
    color: #005cc5 !important;
}

/* Task list styles */
.markdown-viewer :deep(.task-list-item) {
    list-style-type: none;
    padding-left: 0;
    margin-left: -1.5em;
}

.markdown-viewer :deep(.task-list-item input[type="checkbox"]) {
    margin-right: 0.5em;
}

/* Footnote styles */
.markdown-viewer :deep(.footnote-ref) {
    font-size: 0.8em;
    vertical-align: super;
    margin: 0 0.2em;
    color: #0366d6;
}

.markdown-viewer :deep(.footnote-backref) {
    text-decoration: none;
    color: #0366d6;
}

.markdown-viewer :deep(.footnotes-sep) {
    margin: 2em 0 1em;
    border-top: 1px solid #eaecef;
}

.markdown-viewer :deep(.footnotes) {
    font-size: 0.9em;
    color: #6a737d;
}

.link-description-container {
    text-align: center;
    margin-bottom: 15px;
}

.link-description-text {
    color: #666;
    font-size: 16px;
    font-weight: 500;
    margin: 0;
    padding: 0 20px;
}

.plain-text {
    font-size: 16px;
    color: #666;
    word-break: break-word;
    font-family: monospace;
}

/* Highlight styles */
:deep(.highlight) {
  cursor: pointer;
  border-radius: 2px;
  transition: all 0.2s;
}

:deep(.highlight:hover) {
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

:deep(.highlight-yellow) {
  background-color: rgba(255, 255, 0, 0.3);
}

.public-ai-btn {
    padding: 8px 18px;
    background: #007bff;
    color: #fff;
    border: none;
    border-radius: 6px;
    font-size: 15px;
    font-weight: 600;
    cursor: pointer;
    transition: background 0.2s;
}
.public-ai-btn:hover {
    background: #0056b3;
}
</style>
