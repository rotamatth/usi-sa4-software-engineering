<template>
  <div class="topic-card" :style="{ backgroundImage: `url(${topic.image})` }">
    <div class="content-overlay">
      <h3>{{ topic.title }}</h3>
      <p>{{ topic.description }}</p>

      <div v-if="topic.completion > 0" class="progress-container">
        <svg class="progress-circle" width="80" height="80" viewBox="0 0 100 100">
          <circle class="progress-circle-bg" cx="50" cy="50" r="45" stroke="white" stroke-width="10" fill="none" />
          <circle class="progress-circle-fg" cx="50" cy="50" r="45" stroke="blue" stroke-width="10" fill="none" :stroke-dasharray="circumference" :stroke-dashoffset="dashOffset" />
        </svg>
        <span class="progress-percentage">{{ topic.completion }}%</span>
      </div>

      <button
        v-if="topic.completion === 0"
        class="start-button"
        @click="goToTopic"
      >
        Start
      </button>
      <button
        v-else-if="topic.completion === 100"
        class="review-button"
        @click="goToTopic"
      >
        Review
      </button>
      <button v-else class="continue-button" @click="goToTopic">
        Continue
      </button>
    </div>
  </div>
</template>

<script>
import { defineComponent } from 'vue';
import { useRouter } from 'vue-router';

export default defineComponent({
  name: 'TopicCard',
  props: {
    topic: {
      type: Object,
      required: true,
    },
  },
  setup(props) {
    const router = useRouter();

    const goToTopic = () => {
      router.push(`/topics/${props.topic.id}`);
    };

    return {
      goToTopic,
    };
  },
  computed: {
    circumference() {
      return 2 * Math.PI * 45; // 圆的周长
    },
    dashOffset() {
      return this.circumference * (1 - this.topic.completion / 100); // 计算偏移量
    },
  },
});
</script>

<style scoped>
.topic-card {
  width: 300px;
  height: 400px;
  border-radius: 20px;
  overflow: hidden;
  background-size: cover;
  background-position: center;
  position: relative;
  display: flex;
  align-items: flex-end;
  box-shadow: 0 8px 20px rgba(0, 0, 0, 0.2); /* 修改：增加阴影深度 */
  transition: transform 0.3s ease, box-shadow 0.3s ease; /* 新增：添加过渡效果 */
}

.topic-card:hover {
  transform: translateY(-5px); /* 新增：悬停上浮效果 */
  box-shadow: 0 12px 25px rgba(0, 0, 0, 0.3); /* 修改：悬停时阴影加深 */
}

.content-overlay {
  background: linear-gradient(to top, rgba(0, 0, 0, 0.8), rgba(0, 0, 0, 0.5)); /* 修改：渐变背景 */
  color: white;
  padding: 25px; /* 修改：增加内边距 */
  width: 100%;
  text-align: center;
  backdrop-filter: blur(3px); /* 新增：背景模糊效果 */
}

.content-overlay h3 {
  font-size: 1.5rem; /* 修改：增大标题字号 */
  margin-bottom: 15px; /* 修改：增加底部间距 */
  font-weight: 600; /* 新增：加粗字体 */
}

.content-overlay p {
  margin-bottom: 20px; /* 修改：增加底部间距 */
  line-height: 1.5; /* 新增：增加行高 */
  opacity: 0.9; /* 新增：轻微透明 */
}

.progress-container {
  position: relative;
  width: 80px;
  height: 80px;
  margin: 15px auto; /* 修改：增加外边距 */
  display: flex;          /* 新增：使用flex布局 */
  align-items: center;    /* 新增：垂直居中 */
  justify-content: center; /* 新增：水平居中 */
}

.progress-circle-fg {
  stroke: #4cc9f0; /* 修改：改为更现代的蓝色 */
  stroke-linecap: round; /* 新增：圆角线帽 */
  transition: stroke-dashoffset 0.5s ease-out; /* 修改：延长过渡时间 */
}

.progress-percentage {
  position: absolute;     /* 修改：改为绝对定位 */
  top: 50%;               /* 新增：从顶部50%开始 */
  left: 50%;              /* 新增：从左侧50%开始 */
  transform: translate(-50%, -50%); /* 新增：精确居中 */
  font-size: 16px;
  font-weight: bold;
  color: white;           /* 新增：确保文字颜色 */
  z-index: 2;             /* 新增：确保在圆环上方 */
}

button {
  width: 100%;
  padding: 12px; /* 修改：增加内边距 */
  border: none;
  border-radius: 8px; /* 修改：增大圆角 */
  cursor: pointer;
  font-size: 16px;
  color: white;
  font-weight: 600; /* 新增：加粗字体 */
  transition: all 0.3s ease; /* 新增：添加过渡效果 */
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.2); /* 新增：添加阴影 */
}

button:hover {
  transform: translateY(-2px); /* 新增：悬停上浮效果 */
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.3); /* 新增：悬停阴影加深 */
}

.review-button {
  background-color: #f8961e; /* 修改：更温暖的橙色 */
}

.review-button:hover {
  background-color: #f3722c; /* 新增：悬停颜色 */
}

.continue-button {
  background-color: #43aa8b; /* 修改：更柔和的绿色 */
}

.continue-button:hover {
  background-color: #4d908e; /* 新增：悬停颜色 */
}

.start-button {
  background-color: #f94144; /* 修改：更鲜艳的红色 */
}

.start-button:hover {
  background-color: #d00000; /* 新增：悬停颜色 */
}
</style>