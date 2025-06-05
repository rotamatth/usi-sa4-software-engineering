<template>
  <div class="variant-button-container">
    <button 
      class="variant-button" 
      @click="showVariants"
      :disabled="variants.length <= 0"
    >
      <span class="variant-count">{{ variants.length - 1 }}</span>
      <span class="variant-text">Variants</span>
    </button>
    
    <div v-if="isVariantsVisible" class="variants-dropdown">
      <div class="variants-header">
        <h3>Variants ({{ variants.length }})</h3>
        <button class="close-button" @click="hideVariants">×</button>
      </div>
      <div class="variants-list">
        <div 
          v-for="(variant, index) in variants" 
          :key="index"
          class="variant-item"
          :class="{
            'active': index === activeVariantIndex,
            'original': index === 0 && activeVariantIndex === 0
          }"
          @click="selectVariant(index)"
        >
          <div class="variant-info">
            <span class="variant-index">{{ index === 0 ? 'Original' : `Variant ${index}` }}</span>
            <span class="variant-text">{{ getVariantPreview(variants[index]) }}</span>
          </div>
          <div class="variant-actions">
            <button 
              v-if="index !== 0"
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
    hasMultipleVariants() {
      return this.variants.length > 1;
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
      this.hideVariants(); // Close dropdown when delete is triggered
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
  background-color: #f8f9fa;
  border: 1px solid #dee2e6;
  border-radius: 6px;
  padding: 8px 12px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 500;
  transition: all 0.2s ease;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);

  @media (max-width: 768px) {
    padding: 10px 14px;
    font-size: 1rem;
    border-radius: 8px;
    min-height: 44px;
  }
}

.variant-button:hover:not(:disabled) {
  background-color: #e9ecef;
  border-color: #adb5bd;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.15);
}

.variant-button:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  background-color: #f8f9fa;
}

.variant-count {
  background: linear-gradient(135deg, #4a90e2 0%, #357abd 100%);
  color: white;
  border-radius: 50%;
  width: 22px;
  height: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 0.8rem;
  font-weight: 600;
  margin-right: 8px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.2);

  @media (max-width: 768px) {
    width: 24px;
    height: 24px;
    font-size: 0.85rem;
  }
}

.variants-dropdown {
  position: absolute;
  top: 100%;
  right: 0;
  width: 380px;
  max-height: 450px;
  background-color: white;
  border: 1px solid #e1e5e9;
  border-radius: 12px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  z-index: 10000;
  margin-top: 8px;
  overflow: hidden;
  animation: dropdown-appear 0.2s ease-out;

  @media (max-width: 768px) {
    width: 320px;
    right: -20px;
    border-radius: 8px;
    box-shadow: 0 6px 20px rgba(0, 0, 0, 0.15);
  }
}

@keyframes dropdown-appear {
  from {
    opacity: 0;
    transform: translateY(-8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.variants-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);
  border-bottom: 1px solid #e1e5e9;

  @media (max-width: 768px) {
    padding: 14px 16px;
  }
}

.variants-header h3 {
  margin: 0;
  font-size: 1.1rem;
  font-weight: 600;
  color: #2c3e50;

  @media (max-width: 768px) {
    font-size: 1rem;
  }
}

.close-button {
  background: none;
  border: none;
  font-size: 1.4rem;
  cursor: pointer;
  color: #6c757d;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s ease;

  @media (max-width: 768px) {
    width: 32px;
    height: 32px;
    font-size: 1.5rem;
  }
}

.close-button:hover {
  background-color: rgba(108, 117, 125, 0.1);
  color: #495057;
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
  border-left: 3px solid #1890ff;
}

.variant-item.original {
  background-color: #f0f8ff;
}

.variant-item.original .variant-index {
  color: #1890ff;
  font-weight: bold;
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
  border-radius: 6px;
  padding: 8px 12px;
  font-size: 0.85rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 1px 3px rgba(255, 77, 79, 0.3);

  @media (max-width: 768px) {
    padding: 10px 16px;
    font-size: 0.9rem;
    border-radius: 8px;
    min-height: 40px;
    min-width: 80px;
  }
}

.delete-variant:hover:not(:disabled) {
  background-color: #ff7875;
  box-shadow: 0 2px 6px rgba(255, 77, 79, 0.4);
  transform: translateY(-1px);
}

.delete-variant:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

.add-variant {
  padding: 16px 20px;
  border-top: 1px solid #e1e5e9;
  background: linear-gradient(135deg, #f8f9fa 0%, #e9ecef 100%);

  @media (max-width: 768px) {
    padding: 14px 16px;
  }
}

.add-variant-button {
  width: 100%;
  background: linear-gradient(135deg, #52c41a 0%, #389e0d 100%);
  color: white;
  border: none;
  border-radius: 8px;
  padding: 12px 16px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s ease;
  box-shadow: 0 2px 6px rgba(82, 196, 26, 0.3);
  text-transform: uppercase;
  letter-spacing: 0.5px;

  @media (max-width: 768px) {
    padding: 14px 20px;
    font-size: 1.1rem;
    border-radius: 10px;
    min-height: 48px;
  }
}

.add-variant-button:hover {
  background: linear-gradient(135deg, #73d13d 0%, #52c41a 100%);
  box-shadow: 0 4px 12px rgba(82, 196, 26, 0.4);
  transform: translateY(-2px);
}

.add-variant-button:active {
  transform: translateY(0);
  box-shadow: 0 2px 6px rgba(82, 196, 26, 0.3);
}
</style> 