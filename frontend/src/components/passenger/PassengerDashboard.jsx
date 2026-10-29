import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { useRide } from '../../context/RideContext';
import { useUI } from '../../context/UIContext';
import { authApi, bookingApi, rideApi } from '../../api/client';
import { UrbanMap } from '../map/UrbanMap';
import { BookingFlow } from './BookingFlow';
import { ActiveRideHUD } from './ActiveRideHUD';
import { 
  formatCurrency, 
  formatDistance, 
  getStatusMeta, 
  VEHICLE_DETAILS 
} from '../../utils/formatters';
import { 
  Compass, 
  Clock, 
  User, 
  FileText, 
  RotateCcw, 
  Calendar, 
  Navigation, 
  Edit3, 
  CheckCircle2, 
  Shield, 
  AlertCircle,
  X,
  CreditCard
} from 'lucide-react';

export const PassengerDashboard = () => {
  const { currentUser } = useAuth();
  const { activeRide, setPickup, setDestination, setSelectedVehicleType } = useRide();
  const { addToast } = useUI();

  // Sub-navigation within Passenger Dashboard
  const [activeTab, setActiveTab] = useState(activeRide ? 'active' : 'book'); // 'book' | 'active' | 'bookings' | 'profile'

  // Booking history & profile state
  const [bookings, setBookings] = useState([]);
  const [loadingBookings, setLoadingBookings] = useState(false);
  const [profileData, setProfileData] = useState({
    name: currentUser?.name || '',
    email: currentUser?.email || '',
    phone: currentUser?.phone || '',
  });
  const [savingProfile, setSavingProfile] = useState(false);

  // Switch to active tab if an active ride exists
  useEffect(() => {
    if (activeRide) {
      setActiveTab('active');
    }
  }, [activeRide?.id, activeRide?.status]);

  // Load user bookings
  const fetchBookings = async () => {
    if (!currentUser) return;
    setLoadingBookings(true);
    try {
      const data = await bookingApi.getBookingsByPassenger(currentUser.id);
      setBookings(data || []);
    } catch (err) {
      console.error(err);
    } finally {
      setLoadingBookings(false);
    }
  };

  useEffect(() => {
    if (activeTab === 'bookings') {
      fetchBookings();
    }
  }, [activeTab, currentUser]);

  const handleUpdateProfile = async (e) => {
    e.preventDefault();
    setSavingProfile(true);
    try {
      await authApi.updateUser(currentUser.id, profileData);
      addToast('Profile updated successfully!', 'success');
    } catch (err) {
      addToast(err.message || 'Failed to update profile', 'error');
    } finally {
      setSavingProfile(false);
    }
  };

  const handleCancelBooking = async (bookingId) => {
    try {
      await bookingApi.cancelBooking(bookingId);
      addToast(`Booking #${bookingId} cancelled`, 'info');
      fetchBookings();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const handleRebook = (b) => {
    setPickup(prev => ({ ...prev, address: b.pickupAddress }));
    setDestination(prev => ({ ...prev, address: b.destinationAddress }));
    if (b.vehicleType) setSelectedVehicleType(b.vehicleType);
    setActiveTab('book');
  };

  return (
    <div className="passenger-dashboard-layout">
      {/* Sidebar Navigation & Controls */}
      <aside className="passenger-sidebar glass-panel">
        {/* Navigation Bar */}
        <div className="passenger-nav-tabs">
          <button
            className={`nav-tab-item ${activeTab === 'book' ? 'active' : ''}`}
            onClick={() => setActiveTab('book')}
          >
            <Compass size={15} />
            <span>Book Ride</span>
          </button>

          {activeRide && (
            <button
              className={`nav-tab-item live-pulse ${activeTab === 'active' ? 'active' : ''}`}
              onClick={() => setActiveTab('active')}
            >
              <span className="live-dot" />
              <span>Live Trip</span>
            </button>
          )}

          <button
            className={`nav-tab-item ${activeTab === 'bookings' ? 'active' : ''}`}
            onClick={() => setActiveTab('bookings')}
          >
            <FileText size={15} />
            <span>My Bookings</span>
          </button>

          <button
            className={`nav-tab-item ${activeTab === 'profile' ? 'active' : ''}`}
            onClick={() => setActiveTab('profile')}
          >
            <User size={15} />
            <span>Profile</span>
          </button>
        </div>

        {/* Tab Content Display */}
        <div className="passenger-panel-content">
          {/* 1. BOOK RIDE FLOW */}
          {activeTab === 'book' && <BookingFlow />}

          {/* 2. ACTIVE RIDE HUD */}
          {activeTab === 'active' && (
            activeRide ? <ActiveRideHUD /> : (
              <div className="empty-panel">
                <Compass size={32} className="empty-icon" />
                <h4>No Active Trip</h4>
                <p>Book a ride to start real-time tracking with driver allocation.</p>
                <button className="btn btn-primary-yellow" onClick={() => setActiveTab('book')}>
                  Book a Ride Now
                </button>
              </div>
            )
          )}

          {/* 3. MY BOOKINGS VIEW */}
          {activeTab === 'bookings' && (
            <div className="bookings-view-container">
              <div className="view-header">
                <div>
                  <h3 className="view-title">My Bookings</h3>
                  <p className="view-sub">Records from /bookings/passenger/{currentUser?.id}</p>
                </div>
                <span className="count-pill">{bookings.length} Bookings</span>
              </div>

              {loadingBookings ? (
                <div className="empty-panel">
                  <span className="spinner-dot" />
                  <p>Fetching booking records...</p>
                </div>
              ) : bookings.length === 0 ? (
                <div className="empty-panel">
                  <FileText size={32} className="empty-icon" />
                  <h4>No bookings yet</h4>
                  <p>Your past and upcoming trip bookings will show up here.</p>
                </div>
              ) : (
                <div className="bookings-list">
                  {bookings.map((b) => {
                    const statusMeta = getStatusMeta(b.status);
                    const v = VEHICLE_DETAILS[b.vehicleType] || VEHICLE_DETAILS.CAB;

                    return (
                      <div key={b.id} className="booking-card">
                        <div className="booking-card-top">
                          <div className="v-tag">
                            <span>{v.icon}</span>
                            <span className="v-name">{v.name}</span>
                          </div>

                          <div className="booking-status-tag">
                            <span className={`badge badge-${statusMeta.color}`}>
                              {statusMeta.label}
                            </span>
                          </div>
                        </div>

                        <div className="booking-route">
                          <div className="route-row">
                            <span className="dot green" />
                            <span className="addr-txt">{b.pickupAddress}</span>
                          </div>
                          <div className="route-row">
                            <span className="dot red" />
                            <span className="addr-txt">{b.destinationAddress}</span>
                          </div>
                        </div>

                        <div className="booking-meta-row">
                          <span className="b-meta">
                            <Calendar size={12} />
                            {new Date(b.createdAt).toLocaleDateString('en-IN', {
                              day: 'numeric',
                              month: 'short',
                              hour: '2-digit',
                              minute: '2-digit',
                            })}
                          </span>

                          <div className="b-actions">
                            {b.status === 'BOOKED' && (
                              <button
                                className="cancel-b-btn"
                                onClick={() => handleCancelBooking(b.id)}
                              >
                                Cancel
                              </button>
                            )}
                            <button
                              className="rebook-b-btn"
                              onClick={() => handleRebook(b)}
                              title="Re-book this route"
                            >
                              <RotateCcw size={12} />
                              Re-book
                            </button>
                          </div>
                        </div>
                      </div>
                    );
                  })}
                </div>
              )}
            </div>
          )}

          {/* 4. USER PROFILE VIEW */}
          {activeTab === 'profile' && (
            <div className="profile-view-container">
              <div className="view-header">
                <div>
                  <h3 className="view-title">Passenger Profile</h3>
                  <p className="view-sub">Manage your account details and credentials</p>
                </div>
              </div>

              {/* Profile Card Summary */}
              <div className="profile-hero-card">
                <div className="profile-big-avatar">
                  {profileData.name ? profileData.name.charAt(0).toUpperCase() : 'U'}
                </div>
                <div>
                  <h4 className="p-hero-name">{profileData.name || 'Passenger User'}</h4>
                  <span className="p-hero-role">Rider Account #{currentUser?.id}</span>
                </div>
              </div>

              {/* Edit Form */}
              <form onSubmit={handleUpdateProfile} className="profile-form">
                <div className="input-group">
                  <label className="input-label">Full Name</label>
                  <input
                    type="text"
                    required
                    className="input-field"
                    value={profileData.name}
                    onChange={(e) => setProfileData(prev => ({ ...prev, name: e.target.value }))}
                  />
                </div>

                <div className="input-group">
                  <label className="input-label">Email Address</label>
                  <input
                    type="email"
                    required
                    className="input-field"
                    value={profileData.email}
                    onChange={(e) => setProfileData(prev => ({ ...prev, email: e.target.value }))}
                  />
                </div>

                <div className="input-group">
                  <label className="input-label">Mobile Number</label>
                  <input
                    type="tel"
                    required
                    className="input-field"
                    value={profileData.phone}
                    onChange={(e) => setProfileData(prev => ({ ...prev, phone: e.target.value }))}
                  />
                </div>

                <button
                  type="submit"
                  className="btn btn-primary-yellow btn-block"
                  disabled={savingProfile}
                >
                  <Edit3 size={15} />
                  <span>{savingProfile ? 'Saving Changes...' : 'Save Profile Changes'}</span>
                </button>
              </form>

              {/* Wallet / Payment Card */}
              <div className="profile-wallet-card">
                <div className="wallet-header">
                  <CreditCard size={18} className="text-yellow" />
                  <span className="wallet-title">UrbanRide Wallet</span>
                </div>
                <div className="wallet-balance">₹450.00</div>
                <p className="wallet-desc">Auto-deducted for seamless 1-click ride bookings</p>
              </div>
            </div>
          )}
        </div>
      </aside>

      {/* Map View Canvas */}
      <section className="passenger-map-area">
        <UrbanMap />
      </section>

      <style>{`
        .passenger-dashboard-layout {
          width: 100%;
          height: 100%;
          display: flex;
          position: relative;
        }

        .passenger-sidebar {
          width: 440px;
          height: 100%;
          display: flex;
          flex-direction: column;
          background: rgba(11, 15, 24, 0.95);
          backdrop-filter: blur(20px);
          -webkit-backdrop-filter: blur(20px);
          border-right: 1px solid var(--border-subtle);
          z-index: 100;
          flex-shrink: 0;
        }

        .passenger-nav-tabs {
          display: flex;
          padding: 12px 16px 0;
          background: rgba(14, 19, 30, 0.7);
          border-bottom: 1px solid var(--border-subtle);
          gap: 4px;
        }

        .nav-tab-item {
          flex: 1;
          display: flex;
          align-items: center;
          justify-content: center;
          gap: 6px;
          padding: 10px 8px;
          background: transparent;
          border: none;
          border-bottom: 2px solid transparent;
          color: var(--text-secondary);
          font-family: var(--font-sans);
          font-size: 12.5px;
          font-weight: 600;
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .nav-tab-item:hover {
          color: var(--text-primary);
        }

        .nav-tab-item.active {
          color: var(--accent-rapido);
          border-bottom-color: var(--accent-rapido);
        }

        .nav-tab-item.live-pulse {
          color: var(--accent-ola);
        }

        .nav-tab-item.live-pulse.active {
          border-bottom-color: var(--accent-ola);
        }

        .live-dot {
          width: 8px;
          height: 8px;
          border-radius: 50%;
          background: var(--accent-ola);
          animation: pulse-glow 1.5s infinite;
        }

        .passenger-panel-content {
          flex: 1;
          overflow-y: auto;
          position: relative;
        }

        .passenger-map-area {
          flex: 1;
          height: 100%;
          position: relative;
        }

        .view-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          border-bottom: 1px solid var(--border-subtle);
          padding-bottom: 12px;
          margin-bottom: 16px;
        }

        .view-title {
          font-size: 16px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .view-sub {
          font-size: 11px;
          color: var(--text-muted);
        }

        .count-pill {
          font-size: 11px;
          font-weight: 700;
          color: var(--text-muted);
          background: rgba(255, 255, 255, 0.05);
          padding: 2px 8px;
          border-radius: var(--radius-full);
        }

        .bookings-view-container,
        .profile-view-container {
          padding: 20px;
          display: flex;
          flex-direction: column;
          gap: 14px;
        }

        .bookings-list {
          display: flex;
          flex-direction: column;
          gap: 10px;
        }

        .booking-card {
          padding: 14px;
          background: rgba(18, 24, 38, 0.7);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
          display: flex;
          flex-direction: column;
          gap: 10px;
        }

        .booking-card-top {
          display: flex;
          justify-content: space-between;
          align-items: center;
        }

        .v-tag {
          display: flex;
          align-items: center;
          gap: 6px;
        }

        .v-name {
          font-size: 13px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .booking-route {
          display: flex;
          flex-direction: column;
          gap: 6px;
          background: rgba(11, 15, 24, 0.6);
          padding: 8px 10px;
          border-radius: var(--radius-sm);
        }

        .route-row {
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .addr-txt {
          font-size: 12px;
          color: var(--text-secondary);
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .booking-meta-row {
          display: flex;
          align-items: center;
          justify-content: space-between;
        }

        .b-meta {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 11px;
          color: var(--text-muted);
        }

        .b-actions {
          display: flex;
          gap: 6px;
        }

        .cancel-b-btn {
          background: rgba(239, 68, 68, 0.15);
          color: #f87171;
          border: 1px solid rgba(239, 68, 68, 0.3);
          padding: 3px 8px;
          border-radius: var(--radius-sm);
          font-size: 11px;
          font-weight: 600;
          cursor: pointer;
        }

        .rebook-b-btn {
          display: flex;
          align-items: center;
          gap: 4px;
          background: rgba(249, 208, 15, 0.1);
          color: var(--accent-rapido);
          border: 1px solid rgba(249, 208, 15, 0.25);
          padding: 3px 8px;
          border-radius: var(--radius-sm);
          font-size: 11px;
          font-weight: 600;
          cursor: pointer;
        }

        .profile-hero-card {
          display: flex;
          align-items: center;
          gap: 14px;
          padding: 14px;
          background: var(--bg-tertiary);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-lg);
        }

        .profile-big-avatar {
          width: 52px;
          height: 52px;
          border-radius: 50%;
          background: linear-gradient(135deg, #3b82f6, #8b5cf6);
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 20px;
          font-weight: 800;
          color: #fff;
        }

        .p-hero-name {
          font-size: 16px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .p-hero-role {
          font-size: 11.5px;
          color: var(--accent-rapido);
          font-weight: 600;
        }

        .profile-form {
          display: flex;
          flex-direction: column;
          gap: 12px;
        }

        .profile-wallet-card {
          padding: 16px;
          background: rgba(249, 208, 15, 0.05);
          border: 1px solid rgba(249, 208, 15, 0.25);
          border-radius: var(--radius-lg);
          display: flex;
          flex-direction: column;
          gap: 4px;
        }

        .wallet-header {
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .wallet-title {
          font-size: 12px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .wallet-balance {
          font-family: var(--font-display);
          font-size: 24px;
          font-weight: 800;
          color: var(--accent-rapido);
        }

        .wallet-desc {
          font-size: 11px;
          color: var(--text-muted);
        }

        .empty-panel {
          padding: 60px 20px;
          display: flex;
          flex-direction: column;
          align-items: center;
          text-align: center;
          gap: 12px;
          color: var(--text-secondary);
        }

        .empty-icon {
          color: var(--text-muted);
        }

        @media (max-width: 960px) {
          .passenger-dashboard-layout {
            flex-direction: column-reverse;
          }
          .passenger-sidebar {
            width: 100%;
            height: 55%;
          }
          .passenger-map-area {
            height: 45%;
          }
        }
      `}</style>
    </div>
  );
};
