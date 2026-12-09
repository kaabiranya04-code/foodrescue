
import { useEffect, useState } from 'react'
import { useNavigate } from 'react-router-dom'
import './AssociationDashboard.css'

function AssociationDashboard() {
  const navigate = useNavigate()

  const [donations, setDonations] = useState([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState('')

  const association = JSON.parse(
    sessionStorage.getItem('association') || 'null'
  )

  useEffect(() => {
    if (!association) {
      navigate('/login')
      return
    }

    async function loadDashboard() {
      try {
        setLoading(true)
        setError('')

        const [donationsResponse, batchesResponse, restaurantsResponse] =
          await Promise.all([
            fetch('/api/v1/donations'),
            fetch('/api/v1/food-batches'),
            fetch('/api/v1/restaurants')
          ])

        if (
          !donationsResponse.ok ||
          !batchesResponse.ok ||
          !restaurantsResponse.ok
        ) {
          throw new Error('Could not load dashboard data from the server.')
        }

        const allDonations = await donationsResponse.json()
        const batches = await batchesResponse.json()
        const restaurants = await restaurantsResponse.json()

        const batchMap = new Map(
          batches.map(batch => [batch.id, batch])
        )

        const restaurantMap = new Map(
          restaurants.map(restaurant => [restaurant.id, restaurant])
        )

        const assignedDonations = allDonations
          .filter(donation => donation.charityId === association.charityId)
          .map(donation => {
            const batch = batchMap.get(donation.batchId)
            const restaurant = batch
              ? restaurantMap.get(batch.restaurantId)
              : null

            return {
              ...donation,
              food: batch?.foodType || 'Unknown food',
              expiryDate: batch?.expiresAt || null,
              restaurantName: restaurant?.name || 'Unknown restaurant'
            }
          })

        setDonations(assignedDonations)
      } catch (err) {
        setError(err.message || 'Unable to connect to the server.')
      } finally {
        setLoading(false)
      }
    }

    loadDashboard()
  }, [navigate])

  if (!association) {
    return null
  }

  const completedDonations = donations.filter(
    donation => donation.status === 'COMPLETED'
  )

  const totalKgDonated = completedDonations.reduce(
    (total, donation) => total + Number(donation.quantityKg || 0),
    0
  )

  function formatDate(date) {
    if (!date) return 'Not available'

    return new Date(date).toLocaleString()
  }

  function handleLogout() {
    sessionStorage.removeItem('association')
    navigate('/login')
  }

  return (
    <div className="association-dashboard">
      <aside className="association-sidebar">
        <h2>FoodRescue</h2>
        <p className="sidebar-label">ASSOCIATION SPACE</p>

        <nav>
          <a className="active" href="#overview">Dashboard</a>
          <a href="#donations">Assigned Donations</a>
          <a href="#impact">My Impact</a>
          <a href="/">Back to Home</a>
        </nav>

        <div className="sidebar-bottom">
          <p>{association.name}</p>
          <button type="button" onClick={handleLogout}>
            Log out
          </button>
        </div>
      </aside>

      <main className="association-main" id="overview">
        <header className="association-header">
          <div>
            <p className="welcome-text">WELCOME BACK</p>
            <h1>Association Dashboard</h1>
            <p>{association.name} — {association.region}</p>
          </div>
          <div className="association-avatar">A</div>
        </header>

        <section className="association-stats">
          <div className="association-stat-card">
            <p>Assigned Donations</p>
            <h2>{loading ? '...' : donations.length}</h2>
            <span>Donations assigned to your association</span>
          </div>

          <div className="association-stat-card">
            <p>Completed Donations</p>
            <h2>{loading ? '...' : completedDonations.length}</h2>
            <span>Successfully completed donations</span>
          </div>

          <div className="association-stat-card">
            <p>Food Donated</p>
            <h2>{loading ? '...' : `${totalKgDonated} kg`}</h2>
            <span>Total quantity from completed donations</span>
          </div>
        </section>

        <section className="association-donations" id="donations">
          <div className="section-heading">
            <div>
              <h2>Donations Assigned to Your Association</h2>
              <p>Track donations assigned to {association.name}.</p>
            </div>
          </div>

          {loading && (
            <p>Loading donations from the server...</p>
          )}

          {error && (
            <p className="association-error">{error}</p>
          )}

          {!loading && !error && donations.length === 0 && (
            <p>No donations have been assigned to your association yet.</p>
          )}

          {!loading && !error && donations.length > 0 && (
            <div className="donation-table">
              <table>
                <thead>
                  <tr>
                    <th>Restaurant</th>
                    <th>Food</th>
                    <th>Quantity</th>
                    <th>Expiry Date</th>
                    <th>Status</th>
                    <th>Receipt / Details</th>
                  </tr>
                </thead>

                <tbody>
                  {donations.map(donation => {
                    const statusClass = String(donation.status || 'unknown')
                      .toLowerCase()
                      .replaceAll('_', '-')

                    return (
                      <tr key={donation.id}>
                        <td>{donation.restaurantName}</td>
                        <td>{donation.food}</td>
                        <td>{donation.quantityKg} kg</td>
                        <td>{formatDate(donation.expiryDate)}</td>

                        <td>
                          <span className={`donation-status ${statusClass}`}>
                            {donation.status}
                          </span>
                        </td>

                        <td>
                          {donation.receiptNumber ||
                            donation.statusReason ||
                            '—'}
                        </td>
                      </tr>
                    )
                  })}
                </tbody>
              </table>
            </div>
          )}
        </section>

        <section className="association-impact" id="impact">
          <h2>Your Positive Impact</h2>
          <p>
            Every completed donation helps reduce food waste and
            makes food available to people who need it.
          </p>
          <p>
            Your association has received {completedDonations.length}
            {' '}completed donations, representing {totalKgDonated} kg of food.
          </p>
        </section>
      </main>
    </div>
  )
}

export default AssociationDashboard
