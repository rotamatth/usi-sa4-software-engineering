<template>
  <div class="topic-card">
    <div class="topic-header">
      <h3>{{ topic.title }}</h3>
      <span v-if="isStudent" class="completion-status">
        {{ completionPercentage }}% Completed
      </span>
    </div>
    <div class="topic-content">
      <p>{{ topic.description }}</p>
    </div>
    <div class="topic-actions">
      <button v-if="isStudent" @click="viewMaterials">View Materials</button>
      <button v-if="isStudent" @click="viewExercises">View Exercises</button>
      <button v-if="isInstructor" @click="editMaterials">Edit Materials</button>
      <button v-if="isInstructor" @click="addExercise">Add Exercise</button>
    </div>
  </div>
</template>

<script>
export default {
  name: 'TopicCard',
  props: {
    topic: {
      type: Object,
      required: true
    },
    isStudent: {
      type: Boolean,
      default: false
    },
    isInstructor: {
      type: Boolean,
      default: false
    },
    completionPercentage: {
      type: Number,
      default: 0
    }
  },
  methods: {
    viewMaterials() {
      this.$emit('view-materials', this.topic.id);
    },
    viewExercises() {
      this.$emit('view-exercises', this.topic.id);
    },
    editMaterials() {
      this.$emit('edit-materials', this.topic.id);
    },
    addExercise() {
      this.$emit('add-exercise', this.topic.id);
    }
  }
};
</script>

<style scoped>
.topic-card {
  border: 1px solid #ccc;
  border-radius: 8px;
  padding: 16px;
  margin: 16px 0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.topic-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.topic-header h3 {
  margin: 0;
}

.completion-status {
  font-size: 14px;
  color: #666;
}

.topic-content p {
  margin: 0;
  color: #333;
}

.topic-actions {
  margin-top: 16px;
  display: flex;
  gap: 8px;
}

button {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  background-color: #007bff;
  color: white;
  cursor: pointer;
}

button:hover {
  background-color: #0056b3;
}
</style>