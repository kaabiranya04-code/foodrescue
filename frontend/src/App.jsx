
import { BrowserRouter, Routes, Route, Link } from 'react-router-dom'
import Login from './pages/Login'
import RestaurantDashboard from './pages/RestaurantDashboard'
import AssociationDashboard from './pages/AssociationDashboard'
import './App.css'

function Home() {
  return (
    <div className="app">
      <nav className="navbar">
        <div className="logo">
          <span className="logo-icon">♻</span>
          FoodRescue
        </div>

        <div className="nav-links">
          <a href="#home">Home</a>
          <a href="#how-it-works">How it works</a>
          <a href="#about">About us</a>
        </div>

        <div className="nav-actions">
          <Link to="/login" className="login-btn">Log in</Link>
          <Link to="/login" className="primary-btn">Get started</Link>
        </div>
      </nav>

      <main>
        <section className="hero" id="home">
          <div className="hero-content">
            <span className="eyebrow">TOGETHER FOR A BETTER TOMORROW</span>

            <h1>
              Good food deserves
              <span> a second chance.</span>
            </h1>

            <p>
              We connect restaurants with unsold food to associations
              that distribute it to people in need. Less waste,
              more impact, a better future.
            </p>

            <div className="hero-buttons">
              <Link to="/login" className="primary-btn">Donate food ↗</Link>
              <a href="#how-it-works" className="secondary-btn">
                Discover how it works
              </a>
            </div>

            <div className="hero-note">
              <span>✓</span> Making every meal count.
            </div>
          </div>

          <div className="hero-visual">
            <div className="food-card">
              <div className="food-emoji">🥗</div>
              <div className="food-card-info">
                <span>GOOD FOOD, GOOD CAUSE</span>
                <h3>Fresh food. New hope.</h3>
                <p>Rescue food · Share kindness</p>
              </div>
            </div>
            <div className="floating-note">
              <span>🌱</span>
              Every action matters
            </div>
          </div>
        </section>

        <section className="how-section" id="how-it-works">
          <span className="eyebrow">SIMPLE. MEANINGFUL. IMPACTFUL.</span>
          <h2>How FoodRescue works</h2>
          <p className="section-description">
            A simple process that turns surplus food into meaningful help.
          </p>

          <div className="steps">
            <article className="step-card">
              <span className="step-number">01</span>
              <div className="step-icon">🍞</div>
              <h3>Share surplus food</h3>
              <p>Restaurants and bakeries declare their available unsold food.</p>
            </article>

            <article className="step-card">
              <span className="step-number">02</span>
              <div className="step-icon">🤝</div>
              <h3>Find the right match</h3>
              <p>Our platform helps match donations with nearby associations.</p>
            </article>

            <article className="step-card">
              <span className="step-number">03</span>
              <div className="step-icon">💚</div>
              <h3>Make an impact</h3>
              <p>Food reaches people in need while reducing food waste.</p>
            </article>
          </div>
        </section>
      </main>

      <footer id="about">
        <div className="logo">
          <span className="logo-icon">♻</span>
          FoodRescue
        </div>
        <p>Rescuing food. Restoring hope.</p>
      </footer>
    </div>
  )
}

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/login" element={<Login />} />
        <Route path="/restaurant" element={<RestaurantDashboard />} />
        <Route path="/association" element={<AssociationDashboard />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
