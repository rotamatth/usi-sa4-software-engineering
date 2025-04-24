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
                                        :fileUrl="`http://localhost:8080/files/${material.fileId}`"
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

                                    <!-- Display the actual link below the button -->
                                    <div class="link-text-container">
                                        <span class="link-text">{{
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

                                    <!-- Display the actual link below the button -->
                                    <div class="link-text-container">
                                        <span class="link-text">{{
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
                    </div>
                </div>
            </div>
        </main>
    </div>
</template>

<script>
import { onMounted, ref, computed } from "vue";
import { useRoute } from "vue-router";
import { marked } from "marked"; // Install marked for Markdown rendering
import PdfViewer from "@/components/PdfViewer.vue";
import * as pdfjsLib from "pdfjs-dist";
import hljs from "highlight.js";
import "highlight.js/styles/github.css"; // Choose a theme
import MarkdownIt from "markdown-it";
import markdownItSub from "markdown-it-sub"; // Subscript
import markdownItSup from "markdown-it-sup"; // Superscript
import markdownItFootnote from "markdown-it-footnote"; // Footnotes
import markdownItDeflist from "markdown-it-deflist"; // Definition lists
import markdownItAbbr from "markdown-it-abbr"; // Abbreviations
import { full as emoji } from "markdown-it-emoji"; // Emojis
import markdownItContainer from "markdown-it-container"; // Custom containers
import markdownItIns from "markdown-it-ins"; // Inserted text
import markdownItMark from "markdown-it-mark"; // Highlighted text
import markdownItAnchor from "markdown-it-anchor";
import wtf from "wtf_wikipedia";

import slugify from "slugify"; // Anchors for headings
const md = new MarkdownIt({
    highlight: function (str, lang) {
        if (lang && hljs.getLanguage(lang)) {
            try {
                return hljs.highlight(str, { language: lang }).value;
            } catch (__) {}
        }

        return ""; // use external default escaping
    },
});

import markdownItMathjax from "markdown-it-mathjax";
import markdownItTable from "markdown-it-multimd-table";
import markdownItTableOfContents from "markdown-it-table-of-contents";

md.use(markdownItSub)
    .use(markdownItSup)
    .use(markdownItFootnote)
    .use(markdownItDeflist)
    .use(markdownItAbbr)
    .use(emoji) // Uncommented to enable emoji support
    // .use(markdownItContainer, "custom") // Example custom container
    .use(markdownItIns)
    .use(markdownItMark)
    .use(markdownItAnchor, {
        level: [1, 2, 3],
        slugify: (s) => slugify(s, { lower: true }),
        permalink: true,
        permalinkClass: "header-anchor",
        permalinkSymbol: "#",
        permalinkBefore: true,
    })
    .use(markdownItMathjax()) // Add MathJax support for math equations
    .use(markdownItTable, {
        multiline: false,
        rowspan: false,
        headerless: false,
        multibody: true,
        aotolabel: true,
    })
    .use(markdownItTableOfContents); // Add support for advanced tables

md.use(markdownItContainer, "custom", {
    validate: function (params) {
        return params.trim().match(/^custom\s+(.*)$/);
    },
    render: function (tokens, idx) {
        if (tokens[idx].nesting === 1) {
            // Opening tag
            return `<div class="custom-container">${tokens[
                idx
            ].info.trim()}</div>\n`;
        } else {
            // Closing tag
            return "</div>\n";
        }
    },
});

md.use(markdownItContainer, "line-block", {
    validate: function (params) {
        return params.trim() === "line-block";
    },
    render: function (tokens, idx) {
        if (tokens[idx].nesting === 1) {
            // Opening tag
            return '<div class="line-block">\n';
        } else {
            // Closing tag
            return "</div>\n";
        }
    },
});

// Set the worker source manually
pdfjsLib.GlobalWorkerOptions.workerSrc = "/pdf.worker.mjs";

export default {
    name: "MaterialDetailView",
    components: {
        PdfViewer,
    },
    setup() {
        const route = useRoute();
        const loading = ref(false);
        const error = ref(null);
        const material = ref(null);
        const wikipediaContent = ref("");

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

        // Render Markdown content
        const renderedMarkdown = computed(() => {
            if (isMarkdownContent.value) {
                return md.render(material.value?.content || "");
            }
            return "";
        });

        // Check if URL can be embedded
        const canEmbedUrl = computed(() => {
            const url = material.value?.url;
            return url && url.startsWith("http");
        });

        // Fetch material details on mount
        onMounted(async () => {
            loading.value = true;
            try {
                const materialId = route.params.materialId;

                // Fetch material details from the backend
                const response = await fetch(
                    `http://localhost:8080/materials/${materialId}`,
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
                        `http://localhost:8080/files/${data.fileId}`,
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
    padding-left: 1%;
    padding-right: 1%; /* Center the viewer */
    overflow-y: auto;
}

.markdown-viewer h1 {
    color: #2c3e50 !important; /* Dark blue for main headings */
    font-size: 2em !important; /* Adjust font size */
    margin-bottom: 10px !important; /* Add spacing below */
    border-bottom: 2px solid #e0e0e0 !important; /* Optional: Add a bottom border */
    padding-bottom: 5px !important;
}

.markdown-viewer h2 {
    color: #34495e !important; /* Slightly lighter blue for subheadings */
    font-size: 1.75em !important; /* Adjust font size */
    margin-bottom: 8px !important;
    border-bottom: 1px solid #e0e0e0 !important; /* Optional: Add a bottom border */
    padding-bottom: 4px !important;
}

.markdown-viewer h3 {
    color: #4a4a4a !important; /* Neutral gray for smaller headings */
    font-size: 1.5em !important; /* Adjust font size */
    margin-bottom: 6px !important;
}

.markdown-viewer p {
    color: #666; /* Gray for paragraphs */
    line-height: 1.8; /* Increase line height for readability */
    margin-bottom: 15px; /* Add spacing between paragraphs */
}

.markdown-viewer a {
    color: #007bff; /* Blue for links */
    text-decoration: none;
    font-weight: bold; /* Make links bold */
}

.markdown-viewer a:hover {
    color: #0056b3; /* Darker blue on hover */
    text-decoration: underline;
}

.markdown-viewer ul {
    color: #444; /* Neutral gray for unordered lists */
    margin-left: 20px; /* Add indentation */
    list-style-type: disc; /* Use bullet points */
}

.markdown-viewer ol {
    color: #444; /* Neutral gray for ordered lists */
    margin-left: 20px; /* Add indentation */
    list-style-type: decimal; /* Use numbers */
}

.markdown-viewer blockquote {
    color: #555; /* Dark gray for blockquotes */
    border-left: 4px solid #ccc; /* Add a left border */
    padding-left: 10px;
    margin-left: 0;
    font-style: italic;
    background-color: #f9f9f9; /* Optional: Light background for blockquotes */
    padding: 10px;
    border-radius: 4px; /* Optional: Rounded corners */
}

.markdown-viewer table {
    border-collapse: collapse;
    width: 100%;
    margin-bottom: 15px; /* Add spacing below the table */
}

.markdown-viewer table th {
    background-color: #f8f9fa; /* Light gray for table headers */
    color: #333; /* Dark text for headers */
    padding: 8px;
    border: 1px solid #ddd;
    text-align: left; /* Align text to the left */
}

.markdown-viewer table td {
    padding: 8px;
    border: 1px solid #ddd;
    color: #555; /* Neutral gray for table cells */
}

.markdown-viewer code {
    color: #e74c3c; /* Red for inline code */
    background-color: #f9f2f4; /* Light pink background for inline code */
    padding: 2px 4px;
    border-radius: 4px;
}

.markdown-viewer pre {
    background-color: #f8f9fa; /* Light gray background */
    padding: 10px;
    border-radius: 8px;
    overflow-x: auto; /* Add horizontal scrolling for long lines */
    font-family: "Courier New", Courier, monospace;
    margin-bottom: 15px; /* Add spacing below code blocks */
}

.markdown-viewer pre code {
    background-color: transparent; /* Remove background for pre > code */
    padding: 0;
}

.markdown-viewer h1 {
    color: #2c3e50; /* Dark blue for headings */
}

.markdown-viewer h2 {
    color: #34495e; /* Slightly lighter blue for subheadings */
}

.markdown-viewer p {
    color: #666; /* Gray for paragraphs */
}

.markdown-viewer a {
    color: #007bff; /* Blue for links */
    text-decoration: none;
}

.markdown-viewer a:hover {
    color: #0056b3; /* Darker blue on hover */
    text-decoration: underline;
}

.markdown-viewer code {
    color: #e74c3c; /* Red for inline code */
    background-color: #f9f2f4; /* Light pink background for inline code */
    padding: 2px 4px;
    border-radius: 4px;
}

.markdown-viewer pre {
    background-color: #f8f9fa; /* Light gray background */
    padding: 10px;
    border-radius: 8px;
    overflow-x: auto; /* Add horizontal scrolling for long lines */
    font-family: "Courier New", Courier, monospace;
}

.markdown-viewer pre code {
    background-color: transparent; /* Remove background for pre > code */
    padding: 0;
}

.markdown-viewer blockquote {
    color: #555; /* Dark gray for blockquotes */
    border-left: 4px solid #ccc;
    padding-left: 10px;
    margin-left: 0;
    font-style: italic;
}

.markdown-viewer table {
    border-collapse: collapse;
    width: 100%;
}

.markdown-viewer table th {
    background-color: #f8f9fa; /* Light gray for table headers */
    color: #333; /* Dark text for headers */
    padding: 8px;
    border: 1px solid #ddd;
}

.markdown-viewer table td {
    padding: 8px;
    border: 1px solid #ddd;
    color: #555; /* Neutral gray for table cells */
}

.markdown-viewer h1[data-v-46f335ed] {
    color: #2c3e50 !important; /* Dark blue for main headings */
}

.markdown-viewer h2[data-v-46f335ed] {
    color: #34495e !important; /* Slightly lighter blue for subheadings */
}

.markdown-viewer h3[data-v-46f335ed] {
    color: #4a4a4a !important; /* Neutral gray for smaller headings */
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
    .content-wrapper {
        padding: 20px;
    }

    .header-section,
    .content-section {
        padding: 20px;
    }

    .page-title {
        font-size: 24px;
    }
}

@media (max-width: 480px) {
    .content-wrapper {
        padding: 15px;
    }

    .header-section,
    .content-section {
        padding: 15px;
    }

    .page-title {
        font-size: 20px;
    }
}
</style>
