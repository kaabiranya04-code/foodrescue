
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './RestaurantDashboard.css'

function RestaurantDashboard() {
  const navigate = useNavigate()

  const [restaurant, setRestaurant] = useState(null)
  const [batches, setBatches] = useState([])
  const [donations, setDonations] = useState([])
  const [showForm, setShowForm] = useState(false)
  const [loading, setLoading] = useState(true)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  const [foodName, setFoodName] = useState('')
  const [quantity, setQuantity] = useState('')
  const [expiryDate, setExpiryDate] = useState('')

  useEffect(() => {
    const storedRestaurant = sessionStorage.getItem('restaurant')

    if (!storedRestaurant) {
      navigate('/login')
      return
    }

    const account = JSON.parse(storedRestaurant)
    setRestaurant(account)
    loadDashboard(account)
  }, [])

  async function loadDashboard(account) {
    try {
      setLoading(true)
      setError('')

      const [batchResponse, donationResponse] = await Promise.all([
        fetch('/api/v1/food-batches'),
        fetch('/api/v1/donations')
      ])

      if (!batchResponse.ok || !donationResponse.ok) {
        throw new Error('Could not load dashboard data.')
      }

      const allBatches = await batchResponse.json()
      const allDonations = await donationResponse.json()

      const restaurantBatches = allBatches.filter(
        batch => batch.restaurantId === account.id
      )

      const batchIds = restaurantBatches.map(batch => batch.id)

      const restaurantDonations = allDonations.filter(
        donation => batchIds.includes(donation.batchId)
      )

      setBatches(restaurantBatches)
      setDonations(restaurantDonations)
    } catch (err) {
      setError(err.message)
    } finally {
      setLoading(false)
    }
  }

  async function handleSubmit(event) {
    event.preventDefault()

    if (!expiryDate || new Date(expiryDate) <= new Date()) {
      alert('Please choose a future expiry date and time.')
      return
    }

    try {
      setSaving(true)
      setError('')

      const response = await fetch('/api/v1/food-batches', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({
          restaurantId: restaurant.id,
          foodType: foodName.trim(),
          quantityKg: Number(quantity),
          expiresAt: new Date(expiryDate).toISOString()
        })
      })

      if (!response.ok) {
        const message = await response.text()
        throw new Error(message || 'Could not create food batch.')
      }

      setFoodName('')
      setQuantity('')
      setExpiryDate('')
      setShowForm(false)

      await loadDashboard(restaurant)
      alert('Food batch created successfully!')
    } catch (err) {
      setError(err.message)
    } finally {
      setSaving(false)
    }
  }

  async function handleDonate(batchId) {
    if (!window.confirm('Do you want to submit this food batch as a donation?')) {
      return
    }

    try {
      setError('')

      const response = await fetch('/api/v1/donations', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json'
        },
        body: JSON.stringify({ batchId })
      })

      if (!response.ok) {
        const message = await response.text()
        throw new Error(message || 'Could not submit donation.')
      }

      const result = await response.json()

      await loadDashboard(restaurant)

      if (result.status === 'COMPLETED') {
        alert('Donation completed successfully! Receipt: ' + result.receiptNumber)
      } else if (result.status === 'FAILED') {
        alert('Donation could not be completed: ' + result.statusReason)
      } else {
        alert('Donation submitted. Status: ' + result.status)
      }
    } catch (err) {
      setError(err.message)
    }
  }

  function getDonation(batchId) {
    return donations.find(donation => donation.batchId === batchId)
  }

  function getStatus(batch) {
    const donation = getDonation(batch.id)

    if (donation) {
      return donation.status
    }

    return batch.status
  }

  function formatStatus(status) {
    if (!status) return 'Unknown'

    return status
      .toLowerCase()
      .replaceAll('_', ' ')
      .replace(/\b\w/g, letter => letter.toUpperCase())
  }

  function formatDate(date) {
    return new Date(date).toLocaleString()
  }

  const completedDonations = donations.filter(
    donation => donation.status === 'COMPLETED'
  )

  const totalKgSaved = completedDonations.reduce(
    (total, donation) => total + donation.quantityKg,
    0
  )

  if (loading) {
    return <div className="dashboard-main">Loading your dashboard...</div>
  }

  return (
    <div className="restaurant-dashboard">
      <aside className="dashboard-sidebar">
        <div className="dashboard-logo">FoodRescue</div>

        <div className="sidebar-menu">
          <a className="sidebar-link active" href="#overview">Overview</a>
          <a className="sidebar-link" href="#batches">Food batches</a>
          <a className="sidebar-link" href="#donations">Donations</a>
        </div>

        <button
          className="logout-link"
          onClick={() => {
            sessionStorage.removeItem('restaurant')
            navigate('/')
          }}
        >
          ← Log out
        </button>
      </aside>

      <main className="dashboard-main">
        <header className="dashboard-header">
          <div>
            <span className="dashboard-greeting">RESTAURANT SPACE</span>
            <h1>Dashboard overview</h1>
            <p>Manage your surplus food and make a difference.</p>
          </div>

          <div className="restaurant-profile">
            <span>🍽️</span>
            <div>
              <strong>{restaurant?.name}</strong>
              <small>{restaurant?.contactEmail}</small>
            </div>
          </div>
        </header>

        {error && (
          <p style={{ color: '#b42318', marginBottom: '20px' }}>
            {error}
          </p>
        )}

        <section className="dashboard-stats" id="overview">
          <article className="stat-card">
            <span className="stat-icon">🍱</span>
            <p>Total food batches</p>
            <h2>{batches.length}</h2>
            <small>Registered batches</small>
          </article>

          <article className="stat-card">
            <span className="stat-icon">🤝</span>
            <p>Completed donations</p>
            <h2>{completedDonations.length}</h2>
            <small>Successfully donated</small>
          </article>

          <article className="stat-card">
            <span className="stat-icon">🌱</span>
            <p>Food saved</p>
            <h2>{totalKgSaved.toFixed(2)} kg</h2>
            <small>From completed donations</small>
          </article>
        </section>

        <section className="batches-section" id="batches">
          <div className="section-heading">
            <div>
              <h2>Food batches</h2>
              <p>Manage your available surplus food.</p>
            </div>

            <button
              className="add-batch-button"
              onClick={() => setShowForm(!showForm)}
            >
              + Add food batch
            </button>
          </div>

          {showForm && (
            <form className="batch-form" onSubmit={handleSubmit}>
              <h3>Declare a new food batch</h3>

              <label>Food name</label>
              <input
                value={foodName}
                onChange={event => setFoodName(event.target.value)}
                placeholder="Example: legumes"
                required
              />

              <label>Quantity (kg)</label>
              <input
                type="number"
                min="0.01"
                step="0.01"
                value={quantity}
                onChange={event => setQuantity(event.target.value)}
                placeholder="Example: 12"
                required
              />

              <label>Expiry date and time</label>
              <input
                type="datetime-local"
                value={expiryDate}
                onChange={event => setExpiryDate(event.target.value)}
                required
              />

              <div className="form-actions">
                <button
                  type="button"
                  onClick={() => setShowForm(false)}
                >
                  Cancel
                </button>

                <button type="submit" disabled={saving}>
                  {saving ? 'Saving...' : 'Save food batch'}
                </button>
              </div>
            </form>
          )}

          <div className="batches-table">
            <div className="table-header">
              <span>Food batch</span>
              <span>Quantity</span>
              <span>Deadline</span>
              <span>Status / Action</span>
            </div>

            {batches.length === 0 ? (
              <p style={{ padding: '20px' }}>No food batches registered yet.</p>
            ) : (
              batches.map(batch => {
                const status = getStatus(batch)
                const donation = getDonation(batch.id)

                return (
                  <div className="table-row" key={batch.id}>
                    <strong>{batch.foodType}</strong>
                    <span>{batch.quantityKg} kg</span>
                    <span>{formatDate(batch.expiresAt)}</span>

                    <div>
                      <span className={`status ${status.toLowerCase()}`}>
                        {formatStatus(status)}
                      </span>

                      {status === 'AVAILABLE' && !donation && (
                        <button
                          className="donate-button"
                          onClick={() => handleDonate(batch.id)}
                        >
                          Donate
                        </button>
                      )}

                      {donation?.receiptNumber && (
                        <small style={{ display: 'block', marginTop: '6px' }}>
                          {donation.receiptNumber}
                        </small>
                      )}
                    </div>
                  </div>
                )
              })
            )}
          </div>
        </section>

        <section className="batches-section" id="donations" style={{ marginTop: '25px' }}>
          <div className="section-heading">
            <div>
              <h2>Donation history</h2>
              <p>Track the results of your submitted donations.</p>
            </div>
          </div>

          {donations.length === 0 ? (
            <p>No donations submitted yet.</p>
          ) : (
            donations.map(donation => (
              <div className="table-row" key={donation.id}>
                <strong>{batches.find(batch => batch.id === donation.batchId)?.foodType || 'Food batch'}</strong>
                <span>{donation.quantityKg} kg</span>
                <span>{formatStatus(donation.status)}</span>
                <span>{donation.receiptNumber || donation.statusReason || 'Pending'}</span>
              </div>
            ))
          )}
        </section>
      </main>
    </div>
  )
}

export default RestaurantDashboard
