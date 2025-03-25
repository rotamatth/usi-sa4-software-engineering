<template>
  <div class="progress-section">
    <h2 class="progress-title">Progress</h2>
    <div class="progress-circle">
      <svg viewBox="0 0 36 36">
        <path d="M18 2.0845
            a 15.9155 15.9155 0 0 1 0 31.831
            a 15.9155 15.9155 0 0 1 0 -31.831"
            fill="none"
            stroke="#e9ecef"
            stroke-width="2"
            stroke-dasharray="100, 100"/>
        <path d="M18 2.0845
            a 15.9155 15.9155 0 0 1 0 31.831
            a 15.9155 15.9155 0 0 1 0 -31.831"
            fill="none"
            stroke="#74b9ff"
            stroke-width="2"
            stroke-dasharray="74, 100"/>
      </svg>
      <div class="progress-text">74%</div>
    </div>
    
    <div class="progress-item" v-for="(item, index) in progressItems" :key="index">
      <div class="progress-label">
        <span>{{ item.name }}</span>
        <span>{{ item.percentage }}%</span>
      </div>
      <div class="progress-bar">
        <div 
          class="progress-fill" 
          :class="{ partial: item.percentage < 100 }" 
          :style="{ width: item.percentage + '%' }">
        </div>
      </div>
    </div>
    
    <div class="stars-achieved">
      <h3>Stars Achieved</h3>
      <div class="stars-row">
        <div 
          v-for="i in 6" 
          :key="`row1-star-${i}`" 
          class="star" 
          :class="{ 'star-empty': i > 5 }">★</div>
      </div>
      <div class="stars-row">
        <div 
          v-for="i in 3" 
          :key="`row2-star-${i}`" 
          class="star star-empty">★</div>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ProgressSection',
  data() {
    return {
      progressItems: [
        { name: 'Introduction', percentage: 100 },
        { name: 'Java', percentage: 100 },
        { name: 'React', percentage: 25 }
      ]
    }
  }
}
</script>

<style scoped>
.progress-section {
  background-color: #f1f3f5;
  border-radius: 10px;
  padding: 20px;
  width: 300px;
  float: right;
  margin-top: -300px;
}
.progress-title {
  font-size: 24px;
  color: #343a40;
  margin-bottom: 20px;
}
.progress-circle {
  width: 120px;
  height: 120px;
  margin: 0 auto 20px;
  position: relative;
}
.progress-circle svg {
  width: 100%;
  height: 100%;
}
.progress-circle .progress-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 24px;
  font-weight: bold;
  color: #343a40;
}
.progress-bar {
  height: 10px;
  background-color: #e9ecef;
  border-radius: 5px;
  margin-bottom: 10px;
  overflow: hidden;
}
.progress-fill {
  height: 100%;
  background-color: #4cd964;
  border-radius: 5px;
}
.progress-fill.partial {
  background-color: #ffcc00;
}
.progress-item {
  margin-bottom: 15px;
}
.progress-label {
  display: flex;
  justify-content: space-between;
  margin-bottom: 5px;
}
.stars-achieved {
  margin-top: 20px;
}
.stars-row {
  display: flex;
  justify-content: center;
  margin-bottom: 5px;
}
.star {
  color: #ffcc00;
  font-size: 24px;
  margin: 0 2px;
}
.star-empty {
  color: #e9ecef;
}
</style>