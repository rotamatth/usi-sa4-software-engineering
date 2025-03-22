<template>
  <div class="topic-list">
    <TopicCard
      v-for="topic in topics"
      :key="topic.id"
      :topic="topic"
      :isStudent="isStudent"
      :isInstructor="isInstructor"
      :completionPercentage="getCompletionPercentage(topic.id)"
      @view-materials="handleViewMaterials"
      @view-exercises="handleViewExercises"
      @edit-materials="handleEditMaterials"
      @add-exercise="handleAddExercise"
    />
  </div>
</template>

<script>
import TopicCard from './TopicCard.vue';

export default {
  name: 'TopicList',
  components: {
    TopicCard
  },
  data() {
    return {
      topics: [
        // example topics
        // {
        //   id: 1,
        //   title: 'Requirements Engineering',
        //   description: 'Learn how to gather and analyze requirements for software projects.'
        // },
        // {
        //   id: 2,
        //   title: 'Software Specifications',
        //   description: 'Understand how to create detailed software specifications.'
        // },
        // {
        //   id: 3,
        //   title: 'Black Box Testing',
        //   description: 'Explore techniques for black box testing in software development.'
        // }
      ],
      isStudent: true,
      isInstructor: false,
      completionData: {
        // 1: 50,
        // 2: 75,
        // 3: 25
      }
    };
  },
  mounted() {
    this.fetchTopics();
  },
  methods: {
    async fetchTopics() {
      try {
        const response = await fetch('/api/topics'); // Replace with our API endpoint
        const data = await response.json();
        this.topics = data; // Assign the data fetched from the server to topics
        // If the server returns completion status data, you need to handle completionData
        // For example:
        // data.forEach(topic => {
        //   if (topic.completion) {
        //     this.completionData[topic.id] = topic.completion;
        //   }
        // });
      } catch (error) {
        console.error('Failed to fetch topics:', error);
      }
    },
    getCompletionPercentage(topicId) {
      return this.completionData[topicId] || 0;
    },
    handleViewMaterials(topicId) {
      console.log(`View materials for topic ${topicId}`);
    },
    handleViewExercises(topicId) {
      console.log(`View exercises for topic ${topicId}`);
    },
    handleEditMaterials(topicId) {
      console.log(`Edit materials for topic ${topicId}`);
    },
    handleAddExercise(topicId) {
      console.log(`Add exercise for topic ${topicId}`);
    }
  }
};
</script>

<style scoped>
.topic-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}
</style>