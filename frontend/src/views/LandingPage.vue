<template>
  <div class="landing-page">

    <nav class="top-nav">
      <div class="nav-links">
        <a href="#" class="nav-link">Home</a>
        <a href="#" class="nav-link">Signup</a>
        <a href="#" class="nav-link">Login</a>
        <a href="#" class="nav-link">Contact us</a>
      </div>
    </nav>
    
    <div class="hero-section">
      <div class="hero-content">
        <h1 class="main-title">
          Your pathway to
          <span class="highlight">Software Engineering</span>
          <div class="grade-badge">A+</div>
        </h1>
      </div>
    </div>
    
    <div class="preview-window">
      <div class="browser-header">
        <div class="browser-dots">
          <span class="dot red"></span>
          <span class="dot yellow"></span>
          <span class="dot green"></span>
        </div>
        <div class="browser-nav">
          <span>Home</span>
          <span>Courses</span>
          <span>Favourites</span>
          <span>Quizzes</span>
        </div>
        <div class="browser-profile">
          <div class="profile-icon">
            <svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"></path> 
            <circle cx="12" cy="7" r="4"></circle>
      </svg>
          </div>
        </div>
      </div>
      
      <div class="browser-content">
        <h2 class="content-title">Software Engineering Skills</h2>
        
        <div class="course-cards">
          <div class="course-card">
            <div class="card-image"></div>
            <div class="card-title">Programming Fundamentals</div>
          </div>
          
          <div class="course-card">
            <div class="card-image"></div>
            <div class="card-title">Web Basics</div>
          </div>
          
          <div class="course-card">
            <div class="card-image"></div>
            <div class="card-title">DDD Approach</div>
            <div class="lock-icon">
              <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" width="24" height="24" fill="#ff4757">
                <path d="M12,17A2,2 0 0,0 14,15C14,13.89 13.1,13 12,13A2,2 0 0,0 10,15A2,2 0 0,0 12,17M18,8A2,2 0 0,1 20,10V20A2,2 0 0,1 18,22H6A2,2 0 0,1 4,20V10C4,8.89 4.9,8 6,8H7V6A5,5 0 0,1 12,1A5,5 0 0,1 17,6V8H18M12,3A3,3 0 0,0 9,6V8H15V6A3,3 0 0,0 12,3Z" />
              </svg>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div class="curve-background"></div>
  </div>
</template>

<script>
export default {
  name: 'LandingPage'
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

.top-nav {
  display: flex;
  justify-content: center;
  padding: 20px 0;
}

.nav-links {
  display: flex;
  gap: 40px;
}

.nav-link {
  color: white;
  text-decoration: none;
  font-size: 18px;
  opacity: 0.8;
  transition: opacity 0.3s;
}

.nav-link:hover {
  opacity: 1;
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
  font-size: 64px;
  font-weight: 500;
  line-height: 1.2;
  max-width: 800px;
}

.highlight {
  display: block;
  font-size: 80px;
  font-weight: 700;
}

.grade-badge {
  position: absolute;
  top: 0;
  right: -80px;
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

.preview-window {
  width: 80%;
  max-width: 900px;
  margin: 0 auto;
  background-color: white;
  border-radius: 10px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
  position: relative;
  z-index: 2;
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

.red { background-color: #ff6b6b; }
.yellow { background-color: #feca57; }
.green { background-color: #1dd1a1; }

.browser-nav {
  display: flex;
  gap: 30px;
  color: #495057;
}

.browser-profile {
  width: 30px;
  height: 30px;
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

.curve-background {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 50%;
  background-color: #1e1e1e;
  border-radius: 50% 50% 0 0;
  z-index: 1;
}

</style>