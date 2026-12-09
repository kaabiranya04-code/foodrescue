
import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './Login.css'

const associations = [
  {
    charityId: 'CH-0001',
    name: 'Association Amal',
    region: 'Tunis'
  },
  {
    charityId: 'CH-0002',
    name: 'Croissant-Rouge Sfax',
    region: 'Sfax'
  }
]

function Login() {
  const navigate = useNavigate()

  const [role, setRole] = useState('RESTAURANT')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [associationId, setAssociationId] = useState('CH-0001')
  const [loading, setLoading] = useState(false)

  async function handleLogin(event) {
    event.preventDefault()

    if (role === 'ASSOCIATION') {
      const association = associations.find(
        item => item.charityId === associationId
      )

      if (!association) {
        alert('Please select a valid association.')
        return
      }

      sessionStorage.removeItem('restaurant')
      sessionStorage.setItem('association', JSON.stringify(association))
      navigate('/association')
      return
    }

    if (!email.trim() || !password) {
      alert('Please enter your email and password.')
      return
    }

    try {
      setLoading(true)

      const response = await fetch('/api/v1/restaurants')

      if (!response.ok) {
        throw new Error('Could not retrieve restaurants from the server.')
      }

      const restaurants = await response.json()

      const restaurant = restaurants.find(
        item => item.contactEmail?.toLowerCase() === email.trim().toLowerCase()
      )

      if (!restaurant) {
        alert('No restaurant account was found with this email.')
        return
      }

      sessionStorage.removeItem('association')
      sessionStorage.setItem('restaurant', JSON.stringify(restaurant))
      navigate('/restaurant')
    } catch (error) {
      alert(error.message || 'Unable to connect to the server.')
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-page">
      <div className="login-left">
        <a href="/" className="login-logo">
          <span>🍃</span> FoodRescue
        </a>

        <div className="login-message">
          <span className="eyebrow">WELCOME TO FOODRESCUE</span>
          <h1>Small actions.<br />Big impact.</h1>
          <p>
            Together, we can reduce food waste and make
            quality food accessible to those who need it.
          </p>
          <div className="login-decoration">🌱 ♻️ 🍃</div>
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

            {role === 'RESTAURANT' ? (
              <>
                <label htmlFor="email">Email address</label>
                <input
                  id="email"
                  type="email"
                  placeholder="you@example.com"
                  value={email}
                  onChange={event => setEmail(event.target.value)}
                  required
                />

                <label htmlFor="password">Password</label>
                <input
                  id="password"
                  type="password"
                  placeholder="Enter your password"
                  value={password}
                  onChange={event => setPassword(event.target.value)}
                  required
                />
              </>
            ) : (
              <>
                <label htmlFor="association">Select your association</label>
                <select
                  id="association"
                  value={associationId}
                  onChange={event => setAssociationId(event.target.value)}
                >
                  {associations.map(association => (
                    <option key={association.charityId} value={association.charityId}>
                      {association.name} — {association.region}
                    </option>
                  ))}
                </select>

                <p className="login-subtitle">
                  Choose the association whose donations you want to view.
                </p>
              </>
            )}

            <button type="submit" className="login-submit" disabled={loading}>
              {loading ? 'Checking...' : 'Continue →'}
            </button>
          </form>

          {role === 'RESTAURANT' && (
            <p className="signup-text">
              Don't have an account? <a href="/signup">Create one</a>
            </p>
          )}

          <a href="/" className="back-home">← Back to homepage</a>
        </div>
      </div>
    </div>
  )
}

export default Login
