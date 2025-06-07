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
      animationId: null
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

    // Initialize the network
    this.initNetwork();

    // Start animation
    this.animate();
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize);
    window.removeEventListener('mousemove', this.handleMouseMove);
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
  overflow-x: hidden;
  overflow-y: auto;
  padding: 0 5% 60px;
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
  z-index: 5;
  padding-top: 20px;
}

.logo-container {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.logo {
  margin-bottom: -8%;
  transform-origin: center;
  animation: logo-pulse 3s infinite alternate;
}

.logo-image {
  max-width: 500px;
  height: auto;
}

@keyframes logo-pulse {
  0% {
    transform: scale(1);
  }
  100% {
    transform: scale(1.10);
  }
}

.hero-section {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 60px 0 80px;
  position: relative;
  z-index: 2;
  min-height: 60vh;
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
  padding: 20px 60px;
  color: black;
  text-decoration: none;
  font-size: 24px;
  font-weight: bold;
  border-radius: 12px;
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
  border-radius: 16px;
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
  border-radius: 12px;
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
  margin: 40px auto 80px;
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



/* Responsive adjustments */
@media (max-width: 1200px) {
  .landing-page {
    padding: 0 3%;
  }

  .preview-box-container {
    width: 90%;
  }
}

@media (max-width: 768px) {
  .landing-page {
    padding: 0 4% 40px;
  }

  .logo-section {
    padding-top: 10px;
  }

  .logo {
    margin-bottom: -5%;
  }

  .logo-image {
    max-width: 250px;
  }

  .hero-section {
    padding: 30px 0 40px;
    min-height: 50vh;
  }

  .main-title {
    font-size: 36px;
    margin-top: 2%;
    margin-bottom: 30px;
  }

  .highlight {
    font-size: 42px;
  }

  .grade-badge {
    width: 60px;
    height: 60px;
    font-size: 24px;
    right: -30px;
    top: -10px;
  }

  .get-started-btn {
    padding: 16px 40px;
    font-size: 20px;
  }

  .preview-box-container {
    width: 95%;
    margin: 20px auto 40px;
  }

  .browser-content {
    padding: 20px;
  }

  .content-title {
    font-size: 24px;
    margin-bottom: 30px;
  }

  .course-cards {
    flex-direction: column;
    gap: 15px;
  }

  .course-card {
    margin-bottom: 10px;
  }

  .card-image {
    height: 120px;
  }
}

@media (max-width: 480px) {
  .landing-page {
    padding: 0 2% 30px;
  }

  .logo-section {
    padding-top: 5px;
  }

  .logo {
    margin-bottom: -3%;
  }

  .logo-image {
    max-width: 200px;
  }

  .hero-section {
    padding: 20px 0 30px;
    min-height: 45vh;
  }

  .main-title {
    font-size: 28px;
    line-height: 1.3;
    margin-top: 2%;
  }

  .highlight {
    font-size: 32px;
  }

  .grade-badge {
    width: 50px;
    height: 50px;
    font-size: 20px;
    right: -25px;
  }

  .get-started-btn {
    padding: 14px 35px;
    font-size: 18px;
  }

  .preview-box-container {
    width: 98%;
    margin: 15px auto 30px;
  }

  .browser-header {
    padding: 8px 12px;
  }

  .browser-nav {
    gap: 15px;
    font-size: 14px;
  }

  .browser-content {
    padding: 15px;
  }

  .content-title {
    font-size: 20px;
    margin-bottom: 25px;
  }

  .card-image {
    height: 100px;
  }

  .card-title {
    padding: 12px;
    font-size: 14px;
  }
}

</style>