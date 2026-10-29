import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { useRide } from '../../context/RideContext';
import { useUI } from '../../context/UIContext';
import { driverApi, rideApi } from '../../api/client';
import { UrbanMap } from '../map/UrbanMap';
import { VehicleManager } from './VehicleManager';
import { 
  formatCurrency, 
  formatDistance, 
  formatDuration, 
  getStatusMeta, 
  VEHICLE_DETAILS 
} from '../../utils/formatters';
import { 
  Power, 
  TrendingUp, 
  Star, 
  Navigation, 
  CheckCircle, 
  X, 
  ShieldCheck, 
  Phone, 
  KeyRound,
  Wallet,
  Car,
  Bike,
  User,
  History,
  Calendar,
  Layers
} from 'lucide-react';

export const DriverDashboard = () => {
  const { currentUser } = useAuth();
  const { 
    driverLocation, 
    toggleDriverAvailability, 
    incomingRideAlert, 
    acceptRideRequest, 
    rejectRideRequest, 
    activeRide,
    startTrip,
    completeTrip,
    allRides,
    isLoading
  } = useRide();

  const { addToast } = useUI();
  const [driverTab, setDriverTab] = useState('dispatch'); // 'dispatch' | 'garage' | 'earnings' | 'profile'
  const [enteredOtp, setEnteredOtp] = useState('');

  const isOnline = driverLocation.available;

  // Completed trips for this driver
  const myCompletedRides = allRides.filter(
    r => r.driverId === currentUser?.id && r.status === 'COMPLETED'
  );

  const totalDriverEarnings = myCompletedRides.reduce(
    (acc, r) => acc + (r.finalFare || r.estimatedFare || 0), 0
  );

  const handleStartWithOtp = (rideId) => {
    if (enteredOtp && enteredOtp !== '4829') {
      addToast('Invalid OTP entered by rider. Correct demo OTP: 4829', 'error');
      return;
    }
    startTrip(rideId);
  };

  return (
    <div className="driver-dashboard-layout">
      {/* Driver Control Sidebar */}
      <aside className="driver-sidebar glass-panel">
        {/* Navigation Tabs */}
        <div className="driver-nav-tabs">
          <button
            className={`nav-tab-item ${driverTab === 'dispatch' ? 'active' : ''}`}
            onClick={() => setDriverTab('dispatch')}
          >
            <Navigation size={15} />
            <span>Duty &amp; Dispatch</span>
          </button>

          <button
            className={`nav-tab-item ${driverTab === 'garage' ? 'active' : ''}`}
            onClick={() => setDriverTab('garage')}
          >
            <Car size={15} />
            <span>My Garage</span>
          </button>

          <button
            className={`nav-tab-item ${driverTab === 'earnings' ? 'active' : ''}`}
            onClick={() => setDriverTab('earnings')}
          >
            <Wallet size={15} />
            <span>Earnings</span>
          </button>

          <button
            className={`nav-tab-item ${driverTab === 'profile' ? 'active' : ''}`}
            onClick={() => setDriverTab('profile')}
          >
            <User size={15} />
            <span>Profile</span>
          </button>
        </div>

        {/* Tab Content */}
        <div className="driver-panel-content">
          {/* TAB 1: DUTY & DISPATCH */}
          {driverTab === 'dispatch' && (
            <div className="dispatch-tab-content">
              {/* Top Duty Header */}
              <div className="duty-header-card">
                <div className="pilot-meta-row">
                  <div className="pilot-avatar">
                    {currentUser?.name ? currentUser.name.charAt(0) : 'D'}
                  </div>
                  <div>
                    <h3 className="pilot-name">{currentUser?.name || 'Captain Rajesh Kumar'}</h3>
                    <div className="pilot-sub">
                      <span className="star-tag"><Star size={11} fill="#f9d00f" stroke="#f9d00f" /> 4.92</span>
                      <span className="dot-sep">•</span>
                      <span className="pilot-v-tag">KA-01-EQ-7788 (Bike)</span>
                    </div>
                  </div>
                </div>

                <button
                  className={`duty-power-btn ${isOnline ? 'online' : 'offline'}`}
                  onClick={toggleDriverAvailability}
                >
                  <Power size={18} />
                  <span>{isOnline ? 'ONLINE' : 'OFFLINE'}</span>
                </button>
              </div>

              {/* Today's Metrics Strip */}
              <div className="pilot-stats-strip">
                <div className="p-stat">
                  <span className="ps-label">Today's Pay</span>
                  <span className="ps-val">{formatCurrency(totalDriverEarnings + 480)}</span>
                </div>
                <div className="p-stat">
                  <span className="ps-label">Trips</span>
                  <span className="ps-val">{myCompletedRides.length + 3} Done</span>
                </div>
                <div className="p-stat">
                  <span className="ps-label">Acceptance</span>
                  <span className="ps-val text-green">98.2%</span>
                </div>
              </div>

              {/* INCOMING DISPATCH ALERT */}
              {incomingRideAlert && isOnline && !activeRide && (
                <div className="incoming-alert-card">
                  <div className="alert-radar-header">
                    <div className="radar-ping-dot" />
                    <span className="alert-title">NEW RIDE REQUEST DISPATCHED</span>
                    <span className="alert-timer">00:28</span>
                  </div>

                  <div className="alert-fare-row">
                    <div className="alert-fare-box">
                      <span className="fare-tag">ESTIMATED EARNING</span>
                      <span className="fare-num">{formatCurrency(incomingRideAlert.estimatedFare)}</span>
                    </div>
                    <div className="alert-distance-box">
                      <span className="fare-tag">TRIP DISTANCE</span>
                      <span className="dist-num">{formatDistance(incomingRideAlert.distance)}</span>
                    </div>
                  </div>

                  <div className="alert-route-preview">
                    <div className="route-stop">
                      <span className="dot green" />
                      <div>
                        <span className="sub-label">PICKUP</span>
                        <p className="route-desc">{incomingRideAlert.pickupAddress}</p>
                      </div>
                    </div>
                    <div className="route-stop">
                      <span className="dot red" />
                      <div>
                        <span className="sub-label">DROP DESTINATION</span>
                        <p className="route-desc">{incomingRideAlert.destinationAddress}</p>
                      </div>
                    </div>
                  </div>

                  <div className="alert-action-buttons">
                    <button
                      className="btn btn-secondary reject-btn"
                      onClick={() => rejectRideRequest(incomingRideAlert.id)}
                    >
                      <X size={16} />
                      <span>Decline</span>
                    </button>
                    <button
                      className="btn btn-primary-yellow accept-btn"
                      onClick={() => acceptRideRequest(incomingRideAlert.id)}
                      disabled={isLoading}
                    >
                      <CheckCircle size={18} />
                      <span>ACCEPT RIDE</span>
                    </button>
                  </div>
                </div>
              )}

              {/* ACTIVE TRIP EXECUTION */}
              {activeRide && (
                <div className="active-trip-driver-card">
                  <div className="trip-status-banner">
                    <span className="banner-tag">ACTIVE DISPATCH #{activeRide.id}</span>
                    <span className="banner-state">
                      {activeRide.status === 'BOOKED' ? 'Navigate to Passenger Pickup' : 'Trip In Progress'}
                    </span>
                  </div>

                  <div className="passenger-summary-row">
                    <div className="passenger-avatar">AS</div>
                    <div className="passenger-meta">
                      <span className="passenger-name">Rider (Passenger #{activeRide.passengerId})</span>
                      <span className="passenger-rating">★ 4.8 • Confirmed Pickup</span>
                    </div>
                    <button 
                      className="call-passenger-btn"
                      onClick={() => addToast('Simulating call to passenger...', 'info')}
                    >
                      <Phone size={15} />
                    </button>
                  </div>

                  <div className="trip-waypoints">
                    <div className="waypoint-item">
                      <span className="dot green" />
                      <div className="waypoint-info">
                        <span className="wp-type">Pickup Location</span>
                        <span className="wp-addr">{activeRide.pickupAddress}</span>
                      </div>
                    </div>
                    <div className="waypoint-item">
                      <span className="dot red" />
                      <div className="waypoint-info">
                        <span className="wp-type">Destination</span>
                        <span className="wp-addr">{activeRide.destinationAddress}</span>
                      </div>
                    </div>
                  </div>

                  {activeRide.status === 'BOOKED' ? (
                    <div className="driver-start-flow">
                      <div className="otp-verification-box">
                        <KeyRound size={16} className="text-yellow" />
                        <input
                          type="text"
                          maxLength={4}
                          className="otp-driver-input"
                          placeholder="Enter Rider OTP (4829)"
                          value={enteredOtp}
                          onChange={(e) => setEnteredOtp(e.target.value)}
                        />
                      </div>

                      <button
                        className="btn btn-primary-green btn-block btn-lg"
                        onClick={() => handleStartWithOtp(activeRide.id)}
                        disabled={isLoading}
                      >
                        <span>START TRIP</span>
                      </button>
                    </div>
                  ) : (
                    <button
                      className="btn btn-primary-yellow btn-block btn-lg"
                      onClick={() => completeTrip(activeRide.id)}
                      disabled={isLoading}
                    >
                      <span>COMPLETE TRIP &amp; COLLECT {formatCurrency(activeRide.finalFare || activeRide.estimatedFare)}</span>
                    </button>
                  )}
                </div>
              )}

              {/* Online Idle Radar */}
              {isOnline && !activeRide && !incomingRideAlert && (
                <div className="radar-idle-container">
                  <div className="radar-circle-wrap">
                    <div className="radar-ping ping-1" />
                    <div className="radar-ping ping-2" />
                    <div className="radar-center-hub">
                      <Navigation size={22} />
                    </div>
                  </div>
                  <h4 className="radar-status-text">Radar Active: Looking for rides...</h4>
                  <p className="radar-subtext">You are on-duty in Bengaluru Central corridor</p>
                </div>
              )}

              {/* Offline Notice */}
              {!isOnline && !activeRide && (
                <div className="offline-screen">
                  <Power size={36} className="offline-icon" />
                  <h4>You are currently Offline</h4>
                  <p>Tap "ONLINE" above to connect to UrbanRide dispatch and start receiving booking requests.</p>
                </div>
              )}
            </div>
          )}

          {/* TAB 2: MY GARAGE */}
          {driverTab === 'garage' && <VehicleManager />}

          {/* TAB 3: EARNINGS & COMPLETED TRIPS */}
          {driverTab === 'earnings' && (
            <div className="earnings-view-container">
              <div className="view-header">
                <div>
                  <h3 className="view-title">Earnings &amp; Trip Payouts</h3>
                  <p className="view-sub">Direct bank settlements &amp; completed trips</p>
                </div>
              </div>

              <div className="earnings-hero-card">
                <span className="e-label">TOTAL ACCUMULATED EARNINGS</span>
                <span className="e-val">{formatCurrency(totalDriverEarnings + 1480)}</span>
                <div className="e-breakdown">
                  <span>Base Fares: ₹1,240</span>
                  <span>•</span>
                  <span>Distance: ₹680</span>
                  <span>•</span>
                  <span>Tips: ₹120</span>
                </div>
              </div>

              <div className="view-header" style={{ marginTop: '14px' }}>
                <span className="view-title" style={{ fontSize: '14px' }}>Completed Trips</span>
              </div>

              <div className="driver-history-list">
                {myCompletedRides.length === 0 ? (
                  <p className="empty-sub">Completed rides will show up here after trip settlement.</p>
                ) : (
                  myCompletedRides.map(r => (
                    <div key={r.id} className="driver-history-card">
                      <div className="dh-top">
                        <span className="dh-id">Ride #{r.id.toString().slice(-4)}</span>
                        <span className="dh-fare">{formatCurrency(r.finalFare || r.estimatedFare)}</span>
                      </div>
                      <p className="dh-addr">{r.pickupAddress.split(',')[0]} → {r.destinationAddress.split(',')[0]}</p>
                      <span className="dh-meta">{formatDistance(r.distance)} • {formatDuration(r.estimatedDuration)}</span>
                    </div>
                  ))
                )}
              </div>
            </div>
          )}

          {/* TAB 4: PROFILE */}
          {driverTab === 'profile' && (
            <div className="driver-profile-view">
              <div className="view-header">
                <div>
                  <h3 className="view-title">Captain Profile</h3>
                  <p className="view-sub">Driver verification and KYC details</p>
                </div>
              </div>

              <div className="profile-hero-card">
                <div className="profile-big-avatar" style={{ background: 'linear-gradient(135deg, #10b981, #059669)' }}>
                  {currentUser?.name ? currentUser.name.charAt(0) : 'D'}
                </div>
                <div>
                  <h4 className="p-hero-name">{currentUser?.name || 'Rajesh Kumar'}</h4>
                  <span className="p-hero-role">Verified Commercial Captain #{currentUser?.id}</span>
                </div>
              </div>

              <div className="kyc-badge-card">
                <ShieldCheck size={20} className="text-green" />
                <div>
                  <span className="kyc-title">Government KYC Verified</span>
                  <p className="kyc-sub">Commercial driving license &amp; vehicle documents approved</p>
                </div>
              </div>

              <div className="driver-contact-meta">
                <div className="d-meta-row">
                  <span className="d-label">Email:</span>
                  <span className="d-val">{currentUser?.email || 'driver@urbanride.com'}</span>
                </div>
                <div className="d-meta-row">
                  <span className="d-label">Phone:</span>
                  <span className="d-val">{currentUser?.phone || '+91 98123 45678'}</span>
                </div>
                <div className="d-meta-row">
                  <span className="d-label">Role:</span>
                  <span className="d-val">DRIVER</span>
                </div>
              </div>
            </div>
          )}
        </div>
      </aside>

      {/* Map Area */}
      <section className="driver-map-area">
        <UrbanMap />
      </section>

      <style>{`
        .driver-dashboard-layout {
          width: 100%;
          height: 100%;
          display: flex;
          position: relative;
        }

        .driver-sidebar {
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

        .driver-nav-tabs {
          display: flex;
          padding: 12px 16px 0;
          background: rgba(14, 19, 30, 0.7);
          border-bottom: 1px solid var(--border-subtle);
          gap: 4px;
        }

        .driver-panel-content {
          flex: 1;
          overflow-y: auto;
          position: relative;
        }

        .driver-map-area {
          flex: 1;
          height: 100%;
          position: relative;
        }

        .dispatch-tab-content,
        .earnings-view-container,
        .driver-profile-view {
          padding: 20px;
          display: flex;
          flex-direction: column;
          gap: 14px;
        }

        .duty-header-card {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 14px 16px;
          background: rgba(14, 19, 30, 0.9);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-lg);
          gap: 12px;
        }

        .pilot-meta-row {
          display: flex;
          align-items: center;
          gap: 12px;
        }

        .pilot-avatar {
          width: 44px;
          height: 44px;
          border-radius: 50%;
          background: linear-gradient(135deg, var(--accent-ola), #059669);
          color: #090c12;
          font-weight: 800;
          font-size: 16px;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .pilot-name {
          font-size: 14px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .pilot-sub {
          display: flex;
          align-items: center;
          gap: 6px;
          font-size: 11px;
          color: var(--text-muted);
        }

        .star-tag {
          color: var(--accent-rapido);
          font-weight: 700;
          display: flex;
          align-items: center;
          gap: 2px;
        }

        .dot-sep {
          color: var(--text-muted);
        }

        .pilot-v-tag {
          color: var(--text-secondary);
        }

        .duty-power-btn {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 10px 18px;
          border-radius: var(--radius-full);
          font-family: var(--font-sans);
          font-size: 12.5px;
          font-weight: 800;
          cursor: pointer;
          border: none;
          transition: all var(--trans-fast);
        }

        .duty-power-btn.online {
          background: var(--accent-ola);
          color: #090c12;
          box-shadow: 0 4px 14px var(--accent-ola-glow);
        }

        .duty-power-btn.offline {
          background: rgba(239, 68, 68, 0.15);
          color: #f87171;
          border: 1px solid rgba(239, 68, 68, 0.3);
        }

        .pilot-stats-strip {
          display: grid;
          grid-template-columns: repeat(3, 1fr);
          gap: 8px;
        }

        .p-stat {
          padding: 10px;
          background: rgba(18, 24, 38, 0.7);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
          display: flex;
          flex-direction: column;
        }

        .ps-label {
          font-size: 9.5px;
          color: var(--text-muted);
          text-transform: uppercase;
          font-weight: 700;
        }

        .ps-val {
          font-family: var(--font-display);
          font-size: 15px;
          font-weight: 800;
          color: var(--text-primary);
        }

        .incoming-alert-card {
          background: rgba(249, 208, 15, 0.08);
          border: 2px solid var(--accent-rapido);
          border-radius: var(--radius-xl);
          padding: 18px;
          display: flex;
          flex-direction: column;
          gap: 14px;
          box-shadow: 0 0 30px var(--accent-rapido-glow);
          animation: modal-enter 0.25s ease-out;
        }

        .alert-radar-header {
          display: flex;
          align-items: center;
          gap: 10px;
        }

        .radar-ping-dot {
          width: 10px;
          height: 10px;
          border-radius: 50%;
          background: var(--accent-rapido);
          animation: pulse-glow 1s infinite;
        }

        .alert-title {
          font-size: 12px;
          font-weight: 800;
          letter-spacing: 0.06em;
          color: var(--accent-rapido);
          flex: 1;
        }

        .alert-timer {
          font-family: var(--font-mono);
          font-size: 13px;
          font-weight: 700;
          color: var(--text-primary);
          background: rgba(0, 0, 0, 0.4);
          padding: 2px 8px;
          border-radius: var(--radius-sm);
        }

        .alert-fare-row {
          display: flex;
          gap: 12px;
          background: rgba(11, 15, 24, 0.6);
          padding: 12px;
          border-radius: var(--radius-md);
        }

        .alert-fare-box, .alert-distance-box {
          flex: 1;
          display: flex;
          flex-direction: column;
        }

        .fare-tag {
          font-size: 9px;
          font-weight: 700;
          color: var(--text-muted);
        }

        .fare-num {
          font-family: var(--font-display);
          font-size: 20px;
          font-weight: 800;
          color: var(--accent-rapido);
        }

        .dist-num {
          font-family: var(--font-display);
          font-size: 20px;
          font-weight: 800;
          color: var(--text-primary);
        }

        .alert-route-preview {
          display: flex;
          flex-direction: column;
          gap: 8px;
        }

        .sub-label {
          font-size: 9px;
          font-weight: 700;
          color: var(--text-muted);
        }

        .route-desc {
          font-size: 12px;
          color: var(--text-primary);
          font-weight: 500;
        }

        .alert-action-buttons {
          display: flex;
          gap: 10px;
        }

        .reject-btn {
          flex: 1;
        }

        .accept-btn {
          flex: 2;
          font-weight: 800;
          font-size: 15px;
        }

        .active-trip-driver-card {
          background: rgba(18, 24, 38, 0.9);
          border: 1px solid var(--border-strong);
          border-radius: var(--radius-xl);
          padding: 18px;
          display: flex;
          flex-direction: column;
          gap: 14px;
        }

        .trip-status-banner {
          display: flex;
          align-items: center;
          gap: 10px;
          border-bottom: 1px solid var(--border-subtle);
          padding-bottom: 10px;
        }

        .banner-tag {
          font-size: 9px;
          font-weight: 800;
          padding: 2px 8px;
          border-radius: var(--radius-sm);
          background: rgba(0, 229, 153, 0.15);
          color: var(--accent-ola);
        }

        .banner-state {
          font-size: 13px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .passenger-summary-row {
          display: flex;
          align-items: center;
          gap: 12px;
          background: rgba(255, 255, 255, 0.03);
          padding: 10px 12px;
          border-radius: var(--radius-md);
        }

        .passenger-avatar {
          width: 38px;
          height: 38px;
          border-radius: 50%;
          background: #3b82f6;
          color: #fff;
          font-weight: 700;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .passenger-meta {
          flex: 1;
        }

        .passenger-name {
          font-size: 13px;
          font-weight: 700;
          color: var(--text-primary);
          display: block;
        }

        .passenger-rating {
          font-size: 11px;
          color: var(--text-muted);
        }

        .call-passenger-btn {
          width: 34px;
          height: 34px;
          border-radius: 50%;
          background: var(--bg-tertiary);
          border: 1px solid var(--border-subtle);
          color: var(--accent-ola);
          display: flex;
          align-items: center;
          justify-content: center;
          cursor: pointer;
        }

        .trip-waypoints {
          display: flex;
          flex-direction: column;
          gap: 10px;
          padding: 10px 12px;
          background: rgba(11, 15, 24, 0.6);
          border-radius: var(--radius-md);
        }

        .waypoint-item {
          display: flex;
          align-items: flex-start;
          gap: 10px;
        }

        .wp-type {
          font-size: 9px;
          font-weight: 700;
          color: var(--text-muted);
          display: block;
        }

        .wp-addr {
          font-size: 12px;
          color: var(--text-secondary);
        }

        .driver-start-flow {
          display: flex;
          flex-direction: column;
          gap: 10px;
        }

        .otp-verification-box {
          display: flex;
          align-items: center;
          gap: 10px;
          background: rgba(249, 208, 15, 0.08);
          border: 1px solid var(--accent-rapido);
          padding: 8px 14px;
          border-radius: var(--radius-md);
        }

        .otp-driver-input {
          flex: 1;
          background: transparent;
          border: none;
          color: var(--text-primary);
          font-family: var(--font-mono);
          font-size: 14px;
          font-weight: 700;
          outline: none;
        }

        .radar-idle-container {
          padding: 40px 20px;
          display: flex;
          flex-direction: column;
          align-items: center;
          text-align: center;
          gap: 12px;
        }

        .radar-circle-wrap {
          position: relative;
          width: 100px;
          height: 100px;
          display: flex;
          align-items: center;
          justify-content: center;
          margin-bottom: 8px;
        }

        .radar-ping {
          position: absolute;
          border-radius: 50%;
          border: 2px solid var(--accent-ola);
        }

        .ping-1 {
          width: 80px;
          height: 80px;
          animation: pulse-glow 2s infinite;
        }

        .ping-2 {
          width: 100px;
          height: 100px;
          animation: pulse-glow 2s infinite 0.6s;
        }

        .radar-center-hub {
          width: 44px;
          height: 44px;
          border-radius: 50%;
          background: var(--accent-ola);
          color: #090c12;
          display: flex;
          align-items: center;
          justify-content: center;
          box-shadow: 0 0 20px var(--accent-ola-glow);
        }

        .radar-status-text {
          font-size: 15px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .radar-subtext {
          font-size: 12px;
          color: var(--text-muted);
          max-width: 280px;
        }

        .offline-screen {
          padding: 60px 20px;
          display: flex;
          flex-direction: column;
          align-items: center;
          text-align: center;
          gap: 12px;
          color: var(--text-muted);
        }

        .offline-icon {
          color: var(--text-muted);
        }

        .earnings-hero-card {
          padding: 18px;
          background: rgba(0, 229, 153, 0.06);
          border: 1px solid rgba(0, 229, 153, 0.3);
          border-radius: var(--radius-lg);
          display: flex;
          flex-direction: column;
          gap: 6px;
        }

        .e-label {
          font-size: 10px;
          font-weight: 700;
          letter-spacing: 0.06em;
          color: var(--text-muted);
        }

        .e-val {
          font-family: var(--font-display);
          font-size: 26px;
          font-weight: 800;
          color: var(--accent-ola);
        }

        .e-breakdown {
          display: flex;
          gap: 8px;
          font-size: 11px;
          color: var(--text-secondary);
        }

        .driver-history-list {
          display: flex;
          flex-direction: column;
          gap: 8px;
        }

        .driver-history-card {
          padding: 12px;
          background: rgba(18, 24, 38, 0.7);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
          display: flex;
          flex-direction: column;
          gap: 4px;
        }

        .dh-top {
          display: flex;
          justify-content: space-between;
          align-items: center;
        }

        .dh-id {
          font-family: var(--font-mono);
          font-size: 12px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .dh-fare {
          font-family: var(--font-display);
          font-size: 14px;
          font-weight: 800;
          color: var(--accent-ola);
        }

        .dh-addr {
          font-size: 12px;
          color: var(--text-secondary);
        }

        .dh-meta {
          font-size: 11px;
          color: var(--text-muted);
        }

        .kyc-badge-card {
          display: flex;
          align-items: center;
          gap: 12px;
          padding: 12px;
          background: rgba(0, 229, 153, 0.08);
          border: 1px solid rgba(0, 229, 153, 0.25);
          border-radius: var(--radius-md);
        }

        .kyc-title {
          font-size: 13px;
          font-weight: 700;
          color: var(--text-primary);
          display: block;
        }

        .kyc-sub {
          font-size: 11px;
          color: var(--text-muted);
        }

        .driver-contact-meta {
          display: flex;
          flex-direction: column;
          gap: 10px;
          background: var(--bg-tertiary);
          padding: 14px;
          border-radius: var(--radius-md);
          border: 1px solid var(--border-subtle);
        }

        .d-meta-row {
          display: flex;
          justify-content: space-between;
          font-size: 12.5px;
        }

        .d-label {
          color: var(--text-muted);
          font-weight: 600;
        }

        .d-val {
          color: var(--text-primary);
          font-weight: 600;
        }

        @media (max-width: 960px) {
          .driver-dashboard-layout {
            flex-direction: column-reverse;
          }
          .driver-sidebar {
            width: 100%;
            height: 55%;
          }
          .driver-map-area {
            height: 45%;
          }
        }
      `}</style>
    </div>
  );
};
