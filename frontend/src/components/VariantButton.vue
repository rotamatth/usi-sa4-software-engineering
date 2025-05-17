<template>
  <div class="variant-button-container">
    <button 
      class="variant-button" 
      @click="showVariants"
      :disabled="!hasAdditionalVariants"
    >
      <span class="variant-count">{{ additionalVariantCount }}</span>
      <span class="variant-text">Variants</span>
    </button>
    
    <div v-if="isVariantsVisible" class="variants-dropdown">
      <div class="variants-header">
        <h3>Variants ({{ additionalVariantCount }})</h3>
        <button class="close-button" @click="hideVariants">×</button>
      </div>
      <div class="variants-list">
        <div 
          v-for="index in additionalVariantsIndices" 
          :key="index"
          class="variant-item"
          :class="{ 'active': index === activeVariantIndex }"
          @click="selectVariant(index)"
        >
          <div class="variant-info">
            <span class="variant-index">Variant {{ index }}</span>
            <span class="variant-text">{{ getVariantPreview(variants[index]) }}</span>
          </div>
          <div class="variant-actions">
            <button 
              class="delete-variant" 
              @click.stop="deleteVariant(index)"
              :disabled="variants.length <= 1"
              title="Delete Variant"
            >
              Delete
            </button>
          </div>
        </div>
      </div>
      <div class="add-variant">
        <button class="add-variant-button" @click="addNewVariant">
          Add New Variant
        </button>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'VariantButton',
  props: {
    questionIndex: {
      type: Number,
      required: true
    },
    variants: {
      type: Array,
      required: true
    },
    activeVariantIndex: {
      type: Number,
      default: 0
    },
    questionType: {
      type: String,
      required: true
    }
  },
  data() {
    return {
      isVariantsVisible: false
    }
  },
  computed: {
    variantCount() {
      return this.variants.length;
    },
    additionalVariantCount() {
      // 不计算题目本身(索引0)，只统计额外变体
      return Math.max(0, this.variants.length - 1);
    },
    hasMultipleVariants() {
      return this.variants.length > 1;
    },
    hasAdditionalVariants() {
      // 只有有额外变体时才启用按钮
      return this.variants.length > 1;
    },
    additionalVariantsIndices() {
      // 返回除了索引0外的所有变体索引
      const indices = [];
      for (let i = 1; i < this.variants.length; i++) {
        indices.push(i);
      }
      return indices;
    }
  },
  methods: {
    showVariants() {
      this.isVariantsVisible = true;
    },
    hideVariants() {
      this.isVariantsVisible = false;
    },
    addNewVariant() {
      this.$emit('add-variant', this.questionIndex);
      this.hideVariants();
    },
    deleteVariant(variantIndex) {
      this.$emit('delete-variant', this.questionIndex, variantIndex);
    },
    selectVariant(variantIndex) {
      this.$emit('select-variant', this.questionIndex, variantIndex);
      this.hideVariants();
    },
    getVariantPreview(variant) {
      // if no variant, return 'Unknown variant'
      if (!variant) return 'Unknown variant';
      
      // if variant has text, return the text
      const maxLength = 40;
      const text = variant.text || '';
      return text.length > maxLength ? text.substring(0, maxLength) + '...' : text;
    }
  }
}
</script>

<style scoped>
.variant-button-container {
  position: relative;
  display: inline-block;
}

.variant-button {
  display: flex;
  align-items: center;
  background-color: #f0f0f0;
  border: 1px solid #ccc;
  border-radius: 4px;
  padding: 4px 8px;
  cursor: pointer;
  font-size: 0.9rem;
  transition: background-color 0.2s;
}

.variant-button:hover:not(:disabled) {
  background-color: #e0e0e0;
}

.variant-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.variant-count {
  background-color: #4a90e2;
  color: white;
  border-radius: 50%;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.8rem;
  margin-right: 5px;
}

.variants-dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  width: 350px;
  max-height: 400px;
  background-color: white;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
  z-index: 1000;
  margin-top: 5px;
}

.variants-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  border-bottom: 1px solid #eee;
}

.variants-header h3 {
  margin: 0;
  font-size: 1rem;
  font-weight: 500;
}

.close-button {
  background: none;
  border: none;
  font-size: 1.2rem;
  cursor: pointer;
  color: #666;
}

.variants-list {
  max-height: 300px;
  overflow-y: auto;
}

.variant-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  border-bottom: 1px solid #eee;
  transition: background-color 0.2s;
}

.variant-item:hover {
  background-color: #f9f9f9;
}

.variant-item.active {
  background-color: #e6f7ff;
}

.variant-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.variant-index {
  font-weight: 500;
  font-size: 0.9rem;
  color: #666;
}

.variant-text {
  font-size: 0.85rem;
  margin-top: 3px;
  color: #333;
}

.variant-actions {
  display: flex;
  gap: 5px;
}

.delete-variant {
  background-color: #ff4d4f;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 3px 6px;
  font-size: 0.75rem;
  cursor: pointer;
  transition: background-color 0.2s;
}

.delete-variant:hover:not(:disabled) {
  background-color: #ff7875;
}

.delete-variant:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.add-variant {
  padding: 10px 12px;
  border-top: 1px solid #eee;
}

.add-variant-button {
  width: 100%;
  background-color: #52c41a;
  color: white;
  border: none;
  border-radius: 4px;
  padding: 6px 0;
  cursor: pointer;
  transition: background-color 0.2s;
}

.add-variant-button:hover {
  background-color: #73d13d;
}
</style> 