
import { useState } from 'react'
import './RestaurantDashboard.css'

function RestaurantDashboard() {
  const [showForm, setShowForm] = useState(false)

  const [foodName, setFoodName] = useState('')
  const [quantity, setQuantity] = useState('')
  const [expiryDate, setExpiryDate] = useState('')
  const [description, setDescription] = useState('')

  const [batches, setBatches] = useState([
    {
      id: 1,
      name: 'Fresh Sandwiches',
      quantity: '20 portions',
      date: '2026-12-08',
      status: 'Available'
    },
    {
      id: 2,
      name: 'Bakery Products',
      quantity: '15 portions',
      date: '2026-12-08',
      status: 'Matched'
    },
    {
      id: 3,
      name: 'Vegetable Salads',
      quantity: '10 portions',
      date: '2026-12-07',
      status: 'Collected'
    }
  ])

  function handleSubmit(event) {
    event.preventDefault()

    const newBatch = {
      id: Date.now(),
      name: foodName,
      quantity: `${quantity} portions`,
      date: expiryDate,
      description,
      status: 'Available'
    }

    setBatches([newBatch, ...batches])

    setFoodName('')
    setQuantity('')
    setExpiryDate('')
    setDescription('')
    setShowForm(false)
  }

  return (
    <div className="restaurant-dashboard">
      <aside className="dashboard-sidebar">
        <div className="dashboard-logo">♻ FoodRescue</div>

        <div className="sidebar-menu">
          <a className="sidebar-link active" href="#overview">▦ Overview</a>
          <a className="sidebar-link" href="#batches">🍽 Food batches</a>
          <a className="sidebar-link" href="#donations">♡ Donations</a>
        </div>

        <a className="logout-link" href="/">← Back to homepage</a>
      </aside>

      <main className="dashboard-main">
        <header className="dashboard-header">
          <div>
            <span className="dashboard-greeting">RESTAURANT SPACE</span>
            <h1>Dashboard overview</h1>
            <p>Manage your surplus food and make a difference.</p>
          </div>

          <div className="restaurant-profile">
            <span>🍴</span>
            <div>
              <strong>My Restaurant</strong>
              <small>Restaurant account</small>
            </div>
          </div>
        </header>

        <section className="dashboard-stats" id="overview">
          <article className="stat-card">
            <span className="stat-icon">🍽️</span>
            <p>Total food batches</p>
            <h2>{batches.length}</h2>
            <small>Registered batches</small>
          </article>

          <article className="stat-card">
            <span className="stat-icon">🤝</span>
            <p>Matched donations</p>
            <h2>{batches.filter(batch => batch.status === 'Matched').length}</h2>
            <small>Successfully matched</small>
          </article>

          <article className="stat-card">
            <span className="stat-icon">💚</span>
            <p>Food collected</p>
            <h2>{batches.filter(batch => batch.status === 'Collected').length}</h2>
            <small>Collected batches</small>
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
                placeholder="Example: Fresh sandwiches"
                required
              />

              <label>Quantity (portions)</label>
              <input
                type="number"
                min="1"
                value={quantity}
                onChange={event => setQuantity(event.target.value)}
                placeholder="Example: 20"
                required
              />

              <label>Expiry date / collection deadline</label>
              <input
                type="date"
                value={expiryDate}
                onChange={event => setExpiryDate(event.target.value)}
                required
              />

              <label>Description</label>
              <textarea
                value={description}
                onChange={event => setDescription(event.target.value)}
                placeholder="Describe the food batch..."
              />

              <div className="form-actions">
                <button type="button" onClick={() => setShowForm(false)}>
                  Cancel
                </button>
                <button type="submit">Save food batch</button>
              </div>
            </form>
          )}

          <div className="batches-table">
            <div className="table-header">
              <span>Food batch</span>
              <span>Quantity</span>
              <span>Deadline</span>
              <span>Status</span>
            </div>

            {batches.map(batch => (
              <div className="table-row" key={batch.id}>
                <strong>{batch.name}</strong>
                <span>{batch.quantity}</span>
                <span>{batch.date}</span>
                <span className={`status ${batch.status.toLowerCase()}`}>
                  {batch.status}
                </span>
              </div>
            ))}
          </div>
        </section>
      </main>
    </div>
  )
}

export default RestaurantDashboard
