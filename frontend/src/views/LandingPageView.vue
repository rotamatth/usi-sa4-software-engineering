<template>
  <div class="landing-page">
    <canvas id="background-canvas"></canvas>

    <!-- Logo Section -->
    <div class="logo-section">
      <div class="logo-container">
        <div class="logo">
          <img src="../assets/dark-logo.png" alt="Your Logo" class="logo-image" />
        </div>
      </div>
    </div>

    <div class="hero-section">
      <div class="hero-content">
        <h1 class="main-title">
          Your pathway to
          <span class="highlight">Software Engineering</span>
          <div class="grade-badge">A+</div>
        </h1>
        <button class="get-started-btn" @click="handleGetStarted">Get Started</button>
      </div>
    </div>

    <div class="preview-box-container">
      <div class="preview-window">
        <div class="browser-header">
          <div class="browser-dots">
            <span class="dot red"></span>
            <span class="dot yellow"></span>
            <span class="dot green"></span>
          </div>

          <div class="browser-nav">
          <span>Home</span>
          <span>Materials</span>
          <span>Exercises</span>
        </div>


          <div class="browser-profile">
            <div class="profile-icon">
              <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none"
                stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path>
                <circle cx="12" cy="7" r="4"></circle>
              </svg>
            </div>
          </div>
        </div>

        <div class="browser-content">
          <h2 class="content-title">Software Engineering</h2>

          <div class="course-cards">
            <div class="course-card">
              <div class="card-image"></div>
              <div class="card-title">Requirements Engineering</div>
            </div>

            <div class="course-card">
              <div class="card-image"></div>
              <div class="card-title">Software Specifications</div>
            </div>

            <div class="course-card">
              <div class="card-image"></div>
              <div class="card-title">(Black Box) Testing</div>
              <div class="lock-icon">
                <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="24" height="24" fill="#ff4757">
                  <path
                    d="M12,17A2,2 0 0,0 14,15C14,13.89 13.1,13 12,13A2,2 0 0,0 10,15A2,2 0 0,0 12,17M18,8A2,2 0 0,1 20,10V20A2,2 0 0,1 18,22H6A2,2 0 0,1 4,20V10C4,8.89 4.9,8 6,8H7V6A5,5 0 0,1 12,1A5,5 0 0,1 17,6V8H18M12,3A3,3 0 0,0 9,6V8H15V6A3,3 0 0,0 12,3Z" />
                </svg>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- Feature Section -->
    <div class="features-section">
      <h2 class="section-title">Why Choose Our Platform</h2>
      
      <div class="feature-container">
        <div class="feature-item" v-for="(feature, index) in features" :key="index" 
             :class="{ 'feature-item-visible': showFeatures }">
         
          <h3 class="feature-title">{{ feature.title }}</h3>
          <p class="feature-description">{{ feature.description }}</p>
        </div>
      </div>
    </div>

    <!-- Statistics Section -->
    <div class="stats-section">
      <div class="stats-overlay"></div>
      <div class="stats-content">
        <h2 class="section-title">Total Resources</h2>
        <div class="stats-container">
          <div class="stat-item" v-for="(stat, index) in stats" :key="index">
            <div class="stat-number" :ref="`statNumber${index}`">{{ stat.startValue }}</div>
            <div class="stat-label">{{ stat.label }}</div>
          </div>
        </div>
      </div>
    </div>

    <!-- Testimonials Section -->
    <div class="testimonials-section">
      <h2 class="section-title">What Our Students Say</h2>
      <div class="testimonials-container">
        <div class="testimonial-card" v-for="(testimonial, index) in testimonials" :key="index">
          <div class="testimonial-content">
            <div class="quote-icon">❝</div>
            <p class="testimonial-text">{{ testimonial.text }}</p>
            <div class="testimonial-author">
              <div class="author-avatar"></div>
              <div class="author-info">
                <div class="author-name">{{ testimonial.name }}</div>
                <div class="author-role">{{ testimonial.role }}</div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'
import { useUsersStore } from '@/stores/users'

export default {
  name: 'LandingPage',
  setup() {
    const router = useRouter()
    const usersStore = useUsersStore()


    const handleGetStarted = async () => {
     const user = await usersStore.checkLogin?.()
     if (!user) {
      router.push('/login')
      return}
      
    const userType = user[0].userType

    
    if (userType === 'TEACHER') {
      router.push('/TeacherTopics')
    } else {
    router.push('/topics')
    }
   }


    return {
      handleGetStarted
    }
  },
  data() {
    return {
      canvas: null,
      ctx: null,
      points: [],
      mouse: {
        x: 0,
        y: 0,
        radius: 100
      },
      animationId: null,
      showFeatures: false,
      features: [
        {
          title: 'Interactive Exercises',
          description: 'Hands-on learning with real-world coding challenges and immediate feedback to reinforce concepts.',
          icon: 'code-icon',
          iconClass: 'text-blue-500'
        },
        {
          title: 'Comprehensive Materials',
          description: 'Access to high-quality learning resources, directly from your teacher!',
          icon: 'book-icon',
          iconClass: 'text-purple-500'
        },
        {
          title: 'Progress Tracking',
          description: 'Detailed statistics and insights on your learning progress to help you identify strengths and areas for improvement.',
          icon: 'chart-icon',
          iconClass: 'text-green-500'
        },

      ],
      stats: [
        { startValue: 0, endValue: 50, label: 'Materials' },
        { startValue: 0, endValue: 10, label: 'Exercises' },
        { startValue: 0, endValue: 3, label: 'Courses' }
      ],
      testimonials: [
        {
          text: 'This platform transformed the way I approach software engineering. Helped me ace the course by grilling all the relevant info into me!!',
          name: 'Akankshya Ingale',
          role: 'Computer Science Student'
        },
        {
          text: 'I found the learning materials incredibly accessible. I like how I did not have to hunt for stuff 10x times a week. Everything is in one place!',
          name: 'Lorem Ipsum',
          role: 'Computer Science Student'
        },
        {
          text: 'The detailed statistics and progress tracking helped me identify areas where I needed to improve. Surely made me more confident!!',
          name: 'Lorem Not Ipsum',
          role: 'Computer Science Student'
        }
      ]
    }
  },
  mounted() {
    // Setup canvas
    this.canvas = document.getElementById('background-canvas');
    this.ctx = this.canvas.getContext('2d');
    this.canvas.width = window.innerWidth;
    this.canvas.height = window.innerHeight;

    // Event listeners
    window.addEventListener('resize', this.handleResize);
    window.addEventListener('mousemove', this.handleMouseMove);
    window.addEventListener('scroll', this.handleScroll);

    // Initialize the network
    this.initNetwork();

    // Start animation
    this.animate();
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize);
    window.removeEventListener('mousemove', this.handleMouseMove);
    window.removeEventListener('scroll', this.handleScroll);
    cancelAnimationFrame(this.animationId);
  },
  methods: {
    initNetwork() {
      this.points = [];

      // Create points
      const numberOfPoints = Math.floor((this.canvas.width * this.canvas.height) / 8000);
      for (let i = 0; i < numberOfPoints; i++) {
        const x = Math.random() * this.canvas.width;
        const y = Math.random() * this.canvas.height;
        const directionX = (Math.random() - 0.5) * 0.7;
        const directionY = (Math.random() - 0.5) * 0.7;
        const size = Math.random() * 2 + 1;

        this.points.push({
          x,
          y,
          directionX,
          directionY,
          size
        });
      }
    },

    animate() {
      this.animationId = requestAnimationFrame(this.animate);
      this.ctx.clearRect(0, 0, this.canvas.width, this.canvas.height);

      for (let i = 0; i < this.points.length; i++) {
        const point = this.points[i];

        // Move points
        point.x += point.directionX;
        point.y += point.directionY;

        // Boundary check and bounce
        if (point.x < 0 || point.x > this.canvas.width) {
          point.directionX = -point.directionX;
        }

        if (point.y < 0 || point.y > this.canvas.height) {
          point.directionY = -point.directionY;
        }

        // Draw point
        this.ctx.beginPath();
        this.ctx.arc(point.x, point.y, point.size, 0, Math.PI * 2);
        this.ctx.fillStyle = '#ececeb';
        this.ctx.fill();

        // Connect points
        for (let j = i + 1; j < this.points.length; j++) {
          const nextPoint = this.points[j];
          const distance = this.getDistance(point, nextPoint);

          if (distance < 120) {
            // Draw line with opacity based on distance
            this.ctx.beginPath();
            this.ctx.strokeStyle = `rgba(255, 255, 247, ${1 - distance / 120})`;
            this.ctx.lineWidth = 0.5;
            this.ctx.moveTo(point.x, point.y);
            this.ctx.lineTo(nextPoint.x, nextPoint.y);
            this.ctx.stroke();
          }
        }

        // Interactive with mouse
        if (this.mouse.x && this.mouse.y) {
          const distance = this.getDistance(point, this.mouse);
          if (distance < this.mouse.radius) {
            const forceDirectionX = point.x - this.mouse.x;
            const forceDirectionY = point.y - this.mouse.y;
            const force = (this.mouse.radius - distance) / this.mouse.radius;

            const directionX = forceDirectionX * force * 0.6;
            const directionY = forceDirectionY * force * 0.6;

            point.x += directionX;
            point.y += directionY;
          }
        }
      }
    },

    getDistance(point1, point2) {
      const dx = point1.x - point2.x;
      const dy = point1.y - point2.y;
      return Math.sqrt(dx * dx + dy * dy);
    },

    handleResize() {
      this.canvas.width = window.innerWidth;
      this.canvas.height = window.innerHeight;
      this.initNetwork();
    },

    handleMouseMove(e) {
      this.mouse.x = e.clientX;
      this.mouse.y = e.clientY;
    },

    handleScroll() {
      // Check if features section is in view
      const featuresSection = document.querySelector('.features-section');
      if (featuresSection) {
        const rect = featuresSection.getBoundingClientRect();
        if (rect.top < window.innerHeight && rect.bottom >= 0) {
          this.showFeatures = true;
          this.animateStats();
        }
      }
    },
    
    animateStats() {
      const statsSection = document.querySelector('.stats-section');
      if (statsSection) {
        const rect = statsSection.getBoundingClientRect();
        if (rect.top < window.innerHeight && rect.bottom >= 0) {
          this.stats.forEach((stat, index) => {
            const element = this.$refs[`statNumber${index}`][0];
            if (element && element.textContent == stat.startValue) {
              this.animateNumber(element, stat.startValue, stat.endValue, 2000);
            }
          });
        }
      }
    },
    
    animateNumber(element, start, end, duration) {
      let startTimestamp = null;
      const step = (timestamp) => {
        if (!startTimestamp) startTimestamp = timestamp;
        const progress = Math.min((timestamp - startTimestamp) / duration, 1);
        const value = Math.floor(progress * (end - start) + start);
        element.textContent = value;
        if (progress < 1) {
          window.requestAnimationFrame(step);
        }
      };
      window.requestAnimationFrame(step);
    }
  },
  components: {
    'code-icon': {
      template: `
        <g>
          <polyline points="16 18 22 12 16 6"></polyline>
          <polyline points="8 6 2 12 8 18"></polyline>
        </g>
      `
    },
    'book-icon': {
      template: `
        <g>
          <path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"></path>
          <path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"></path>
        </g>
      `
    },
    'chart-icon': {
      template: `
        <g>
          <line x1="18" y1="20" x2="18" y2="10"></line>
          <line x1="12" y1="20" x2="12" y2="4"></line>
          <line x1="6" y1="20" x2="6" y2="14"></line>
        </g>
      `
    },
    'map-icon': {
      template: `
        <g>
          <polygon points="1 6 1 22 8 18 16 22 23 18 23 2 16 6 8 2 1 6"></polygon>
          <line x1="8" y1="2" x2="8" y2="18"></line>
          <line x1="16" y1="6" x2="16" y2="22"></line>
        </g>
      `
    }
  }
}
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: Arial, sans-serif;
}

.landing-page {
  min-height: 100vh;
  background-color: #121212;
  color: white;
  position: relative;
  overflow: hidden;
  padding: 0 5%;
}

#background-canvas {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  pointer-events: none;
}

/* Logo Section */
.logo-section {
  /* padding: 50px 0 20px; */
  z-index: 5;
  margin-top: -2%;
}

.logo-container {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.logo {
  margin-bottom: -11%;
  transform-origin: center;
  animation: logo-pulse 3s infinite alternate;
}

.logo-image {
  max-width: 500px;
  height: auto;
  /* filter: drop-shadow(0 0 10px rgba(0, 255, 213, 0.5)); */
}

@keyframes logo-pulse {
  0% {
    transform: scale(1);
    /* filter: drop-shadow(0 0 10px rgba(0, 255, 213, 0.5)); */
  }
  100% {
    transform: scale(1.10);
    /* filter: drop-shadow(0 0 20px rgba(0, 43, 255, 0.7)); */
  }
}

.hero-section {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 80px 0 40px;
  position: relative;
  z-index: 2;
}

.hero-content {
  text-align: center;
  position: relative;
}

.main-title {
  margin-top: 5%;
  font-size: 64px;
  font-weight: 500;
  line-height: 1.2;
  max-width: 800px;
  margin-bottom: 40px;
}

.highlight {
  display: block;
  font-size: 70px;
  font-weight: 700;
}

.grade-badge {
  position: absolute;
  top: 0;
  right: 10px;
  width: 100px;
  height: 100px;
  background-color: #2ecc71;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 40px;
  font-weight: bold;
  transform: rotate(15deg);
  box-shadow: 0 0 20px rgba(46, 204, 113, 0.5);
}

/* Get Started button styles */
.get-started-btn {
  display: inline-block;
  padding: 15px 40px;
  color: black;
  text-decoration: none;
  font-size: 20px;
  font-weight: bold;
  border-radius: 8px;
  transition: all 0.3s ease;
  margin-top: 20px;
  position: relative;
  border: none;
  z-index: 2;
}

.get-started-btn::before {
  content: '';
  position: absolute;
  top: -3px;
  left: -3px;
  right: -3px;
  bottom: -3px;
  z-index: -1;
  background: linear-gradient(90deg,
      #ff0000, #ff7300, #fffb00, #48ff00,
      #00ffd5, #002bff, #7a00ff, #ff00c8, #ff0000);
  background-size: 200% 200%;
  border-radius: 12px;
  animation: rainbow-border 4s linear infinite;
  box-shadow: 0 0 15px rgba(255, 255, 255, 0.5),
    0 0 8px rgba(255, 0, 0, 0.4),
    0 0 8px rgba(0, 255, 0, 0.4),
    0 0 8px rgba(0, 0, 255, 0.4);
  filter: brightness(1.1);
}

.get-started-btn::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: white;
  border-radius: 8px;
  z-index: -1;
  transition: all 0.3s ease;
}

.get-started-btn:hover {
  color: white;
  transform: translateY(-3px);
}

.get-started-btn:hover::after {
  background-color: #2ecc71;
}

.get-started-btn:active {
  transform: translateY(1px);
}

@keyframes rainbow-border {
  0% {
    background-position: 0% 50%;
  }

  50% {
    background-position: 100% 50%;
  }

  100% {
    background-position: 0% 50%;
  }
}

/* Preview box container - added for rainbow border */
.preview-box-container {
  width: 80%;
  max-width: 900px;
  margin: 0 auto 100px;
  position: relative;
  z-index: 2;
  padding: 3px;
  border-radius: 13px;
  background: linear-gradient(90deg,
      #ff0000, #ff7300, #fffb00, #48ff00,
      #00ffd5, #002bff, #7a00ff, #ff00c8, #ff0000);
  background-size: 200% 200%;
  animation: rainbow-border 4s linear infinite;
  box-shadow: 0 0 15px rgba(255, 255, 255, 0.5),
    0 0 8px rgba(255, 0, 0, 0.4),
    0 0 8px rgba(0, 255, 0, 0.4),
    0 0 8px rgba(0, 0, 255, 0.4);
}

.preview-window {
  width: 100%;
  background-color: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
}

.browser-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 15px;
  background-color: #f8f9fa;
  border-bottom: 1px solid #e9ecef;
}

.browser-dots {
  display: flex;
  gap: 5px;
}

.dot {
  width: 12px;
  height: 12px;
  border-radius: 50%;
}

.red {
  background-color: #ff6b6b;
}

.yellow {
  background-color: #feca57;
}

.green {
  background-color: #1dd1a1;
}

.browser-profile {
  width: 30px;
  height: 30px;
}

.browser-nav {
  display: flex;
  gap: 30px;
  color: #495057;
}


.profile-icon {
  width: 40px;
  height: 40px;
  background-color: #e9ecef;
  border-radius: 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  transform: translateY(-5px);
}

.browser-content {
  padding: 30px;
  color: #212529;
}

.content-title {
  font-size: 32px;
  margin-bottom: 40px;
  text-align: center;
  color: #343a40;
}

.course-cards {
  display: flex;
  justify-content: space-between;
  gap: 20px;
}

.course-card {
  flex: 1;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
  position: relative;
  transition: transform 0.3s ease;
}

.course-card:hover {
  transform: translateY(-10px);
  box-shadow: 0 15px 30px rgba(0, 0, 0, 0.2);
}

.card-image {
  height: 150px;
  background-color: #343a40;
}

.card-title {
  padding: 15px;
  font-weight: bold;
  color: white;
  background-color: rgba(0, 0, 0, 0.7);
  position: absolute;
  bottom: 0;
  width: 100%;
}

.lock-icon {
  position: absolute;
  top: 10px;
  right: 10px;
  background-color: white;
  border-radius: 50%;
  width: 30px;
  height: 30px;
  display: flex;
  justify-content: center;
  align-items: center;
}

/* Features Section */
.features-section {
  margin: 100px 0;
  position: relative;
  z-index: 2;
  padding: 0 20px;
}

.section-title {
  font-size: 42px;
  font-weight: 600;
  text-align: center;
  margin-bottom: 60px;
  position: relative;
}

.section-title:after {
  content: '';
  position: absolute;
  bottom: -15px;
  left: 50%;
  transform: translateX(-50%);
  width: 80px;
  height: 4px;
  background: linear-gradient(90deg, #00ffd5, #002bff);
  border-radius: 2px;
}

.feature-container {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 40px;
  max-width: 1200px;
  margin: 0 auto;
}

.feature-item {
  flex: 1;
  min-width: 250px;
  max-width: 350px;
  background-color: rgba(30, 30, 30, 0.7);
  border-radius: 12px;
  padding: 30px;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.2);
  transition: all 0.5s ease;
  transform: translateY(50px);
  opacity: 0;
  backdrop-filter: blur(5px);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.feature-item-visible {
  transform: translateY(0);
  opacity: 1;
}

.feature-icon {
  display: inline-flex;
  justify-content: center;
  align-items: center;
  width: 70px;
  height: 70px;
  background-color: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  margin-bottom: 20px;
}

.feature-title {
  font-size: 24px;
  margin-bottom: 15px;
  font-weight: 600;
  color: white;
  text-align: center;
}

.feature-description {
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
}

/* Stats Section */
.stats-section {
  position: relative;
  padding: 100px 0;
  background: url('https://images.unsplash.com/photo-1517694712202-14dd9538aa97?ixlib=rb-1.2.1&auto=format&fit=crop&w=1950&q=80') no-repeat center center;
  background-size: cover;
  background-attachment: fixed;
  z-index: 2;
}

.stats-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.7);
  z-index: -1;
}

.stats-content {
  position: relative;
  z-index: 3;
}

.stats-container {
  display: flex;
  flex-wrap: wrap;
  justify-content: space-around;
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.stat-item {
  flex: 1;
  min-width: 200px;
  text-align: center;
  padding: 20px;
}

.stat-number {
  font-size: 60px;
  font-weight: 700;
  margin-bottom: 10px;
  background: linear-gradient(90deg, #00ffd5, #002bff);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

.stat-label {
  font-size: 18px;
  color: white;
  text-transform: uppercase;
  letter-spacing: 1px;
}

/* Testimonials Section */
.testimonials-section {
  margin: 100px 0;
  position: relative;
  z-index: 2;
  padding: 0 20px;
}

.testimonials-container {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 30px;
  max-width: 1200px;
  margin: 0 auto;
}

.testimonial-card {
  flex: 1;
  min-width: 300px;
  max-width: 400px;
  border-radius: 12px;
  overflow: hidden;
  transition: transform 0.3s ease;
}

.testimonial-card:hover {
  transform: translateY(-10px);
}

.testimonial-content {
  background-color: rgba(30, 30, 30, 0.7);
  padding: 30px;
  border-radius: 12px;
  position: relative;
  backdrop-filter: blur(5px);
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.quote-icon {
  font-size: 40px;
  color: rgba(255, 255, 255, 0.2);
  position: absolute;
  top: 10px;
  left: 10px;
}

.testimonial-text {
  color: rgba(255, 255, 255, 0.9);
  font-size: 16px;
  line-height: 1.6;
  margin-bottom: 20px;
  position: relative;
  z-index: 1;
}

.testimonial-author {
  display: flex;
  align-items: center;
}

.author-avatar {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  background-color: #2ecc71;
  margin-right: 15px;
}

  .author-name {
  font-weight: 600;
  color: white;
}

.author-role {
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
}

/* Responsive adjustments */
@media (max-width: 768px) {
  .logo-image {
    max-width: 180px;
  }
  
  .logo-text {
    font-size: 28px;
  }

  .main-title {
    font-size: 48px;
  }
  
  .highlight {
    font-size: 54px;
  }
  
  .grade-badge {
    width: 80px;
    height: 80px;
    font-size: 32px;
    right: -40px;
  }
  
  .feature-container {
    flex-direction: column;
    align-items: center;
  }
  
  .feature-item {
    max-width: 100%;
  }
  
  .stats-container {
    flex-direction: column;
  }
  
  .stat-item {
    margin-bottom: 30px;
  }
}

</style>