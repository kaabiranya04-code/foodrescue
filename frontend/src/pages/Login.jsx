
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './Login.css'

function Login() {
  const navigate = useNavigate()

  const [role, setRole] = useState('RESTAURANT')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')

  function handleLogin(event) {
    event.preventDefault()

    if (!email || !password) {
      alert('Please enter your email and password.')
      return
    }

    if (role === 'RESTAURANT') {
      navigate('/restaurant')
    } else {
      navigate('/association')
    }
  }

  return (
    <div className="login-page">
      <div className="login-left">
        <a href="/" className="login-logo">
          <span>♻</span> FoodRescue
        </a>

        <div className="login-message">
          <span className="eyebrow">WELCOME TO FOODRESCUE</span>
          <h1>Small actions.<br />Big impact.</h1>
          <p>
            Together, we can reduce food waste and make
            quality food accessible to those who need it.
          </p>
          <div className="login-decoration">🌱</div>
        </div>

        <p className="login-footer">Rescuing food. Restoring hope.</p>
      </div>

      <div className="login-right">
        <div className="login-form-container">
          <span className="eyebrow">WELCOME BACK</span>
          <h2>Sign in to your account</h2>
          <p className="login-subtitle">
            Enter your details to continue.
          </p>

          <form onSubmit={handleLogin}>
            <label>I am a</label>

            <div className="role-selection">
              <button
                type="button"
                className={role === 'RESTAURANT' ? 'role-option active' : 'role-option'}
                onClick={() => setRole('RESTAURANT')}
              >
                <span>🍽️</span>
                Restaurant
              </button>

              <button
                type="button"
                className={role === 'ASSOCIATION' ? 'role-option active' : 'role-option'}
                onClick={() => setRole('ASSOCIATION')}
              >
                <span>🤝</span>
                Association
              </button>
            </div>

            <label htmlFor="email">Email address</label>
            <input
              id="email"
              type="email"
              placeholder="you@example.com"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              required
            />

            <label htmlFor="password">Password</label>
            <input
              id="password"
              type="password"
              placeholder="Enter your password"
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              required
            />

            <button type="submit" className="login-submit">
              Sign in →
            </button>
          </form>

          <p className="signup-text">
            Don't have an account? <a href="/signup">Create one</a>
          </p>

          <a href="/" className="back-home">← Back to homepage</a>
        </div>
      </div>
    </div>
  )
}

export default Login
