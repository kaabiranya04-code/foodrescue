
import { useState } from 'react'
import './AssociationDashboard.css'

function AssociationDashboard() {

  const [donations, setDonations] = useState([
    {
      id: 1,
      restaurant: 'Green Restaurant',
      food: 'Fresh Sandwiches',
      quantity: 20,
      date: '2026-12-08',
      status: 'Available'
    },
    {
      id: 2,
      restaurant: 'The Bakery',
      food: 'Bakery Products',
      quantity: 15,
      date: '2026-12-08',
      status: 'Reserved'
    },
    {
      id: 3,
      restaurant: 'Healthy Food',
      food: 'Vegetable Salads',
      quantity: 10,
      date: '2026-12-07',
      status: 'Collected'
    }
  ])

  // Reserve a donation
  const handleReserve = (id) => {
    setDonations((previousDonations) =>
      previousDonations.map((donation) =>
        donation.id === id && donation.status === 'Available'
          ? { ...donation, status: 'Reserved' }
          : donation
      )
    )
  }

  // Calculate dashboard statistics automatically
  const availableCount = donations.filter(
    donation => donation.status === 'Available'
  ).length

  const collectedCount = donations.filter(
    donation => donation.status === 'Collected'
  ).length

  const mealsDistributed = donations
    .filter(donation => donation.status === 'Collected')
    .reduce((total, donation) => total + donation.quantity, 0)

  return (
    <div className="association-dashboard">

      <aside className="association-sidebar">
        <h2>FoodRescue</h2>
        <p className="sidebar-label">ASSOCIATION SPACE</p>

        <nav>
          <a className="active" href="#overview">Dashboard</a>
          <a href="#donations">Available Donations</a>
          <a href="#impact">My Impact</a>
          <a href="/">Back to Home</a>
        </nav>

        <div className="sidebar-bottom">
          <p>Association Account</p>
          <a href="/login">Log out</a>
        </div>
      </aside>

      <main className="association-main" id="overview">

        <header className="association-header">
          <div>
            <p className="welcome-text">WELCOME BACK</p>
            <h1>Association Dashboard</h1>
            <p>Discover donations and help your community.</p>
          </div>
          <div className="association-avatar">A</div>
        </header>

        {/* Dynamic Statistics */}
        <section className="association-stats">

          <div className="association-stat-card">
            <p>Available Donations</p>
            <h2>{availableCount}</h2>
            <span>Ready to be collected</span>
          </div>

          <div className="association-stat-card">
            <p>Collected Donations</p>
            <h2>{collectedCount}</h2>
            <span>Total collections</span>
          </div>

          <div className="association-stat-card">
            <p>Meals Distributed</p>
            <h2>{mealsDistributed}</h2>
            <span>Helping people in need</span>
          </div>

        </section>

        <section className="association-donations" id="donations">

          <div className="section-heading">
            <div>
              <h2>Available Donations</h2>
              <p>Explore donations from nearby restaurants.</p>
            </div>
          </div>

          <div className="donation-table">
            <table>
              <thead>
                <tr>
                  <th>Restaurant</th>
                  <th>Food</th>
                  <th>Quantity</th>
                  <th>Expiry Date</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>

              <tbody>
                {donations.map((donation) => (
                  <tr key={donation.id}>
                    <td>{donation.restaurant}</td>
                    <td>{donation.food}</td>
                    <td>{donation.quantity} portions</td>
                    <td>{donation.date}</td>

                    <td>
                      <span className={`donation-status ${donation.status.toLowerCase()}`}>
                        {donation.status}
                      </span>
                    </td>

                    <td>
                      <button
                        className="view-donation-btn"
                        disabled={donation.status !== 'Available'}
                        onClick={() => handleReserve(donation.id)}
                      >
                        {donation.status === 'Available' ? 'Reserve' : donation.status}
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </section>

        <section className="association-impact" id="impact">
          <h2>Your Positive Impact</h2>
          <p>
            Every donation makes a difference. Thank you for helping reduce
            food waste and support people in need.
          </p>
        </section>

      </main>
    </div>
  )
}

export default AssociationDashboard
