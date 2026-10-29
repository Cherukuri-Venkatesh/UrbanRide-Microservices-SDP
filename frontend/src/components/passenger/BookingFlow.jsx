import React, { useState } from 'react';
import { useRide, HOTSPOT_PRESETS } from '../../context/RideContext';
import { useAuth } from '../../context/AuthContext';
import { useUI } from '../../context/UIContext';
import { 
  VEHICLE_DETAILS, 
  calculateEstimatedFare, 
  calculateEstimatedDuration, 
  formatCurrency, 
  formatDistance, 
  formatDuration 
} from '../../utils/formatters';
import { 
  MapPin, 
  Navigation2, 
  ArrowUpDown, 
  Zap, 
  CreditCard, 
  Sparkles, 
  Clock, 
  Users, 
  ChevronRight, 
  Shield, 
  Tag,
  Route
} from 'lucide-react';

export const BookingFlow = () => {
  const { 
    pickup, 
    setPickup, 
    destination, 
    setDestination, 
    selectedVehicleType, 
    setSelectedVehicleType, 
    calculatedDistance, 
    osrmRoute,
    bookRide, 
    isLoading 
  } = useRide();

  const { currentUser } = useAuth();
  const { setShowAuthModal, setAuthMode } = useUI();
  const [paymentMode, setPaymentMode] = useState('UPI / GPay');

  // Swap pickup & drop
  const handleSwap = () => {
    const temp = { ...pickup };
    setPickup({ ...destination });
    setDestination(temp);
  };

  const handleSelectHotspot = (hotspot, target = 'destination') => {
    const loc = {
      address: `${hotspot.name}, Bengaluru`,
      lat: hotspot.lat,
      lon: hotspot.lon,
    };
    if (target === 'destination') {
      setDestination(loc);
    } else {
      setPickup(loc);
    }
  };

  const estDuration = osrmRoute?.durationMins || calculateEstimatedDuration(calculatedDistance);

  return (
    <div className="booking-panel glass-panel">
      {/* Route Inputs */}
      <div className="route-inputs-card">
        <div className="route-pins-decor">
          <div className="pin-dot pickup-dot" />
          <div className="route-line-connector" />
          <div className="pin-dot drop-dot" />
        </div>

        <div className="route-fields">
          {/* Pickup */}
          <div className="input-group">
            <span className="location-label">Pickup Location</span>
            <input
              type="text"
              className="location-input"
              value={pickup.address}
              onChange={(e) => setPickup(prev => ({ ...prev, address: e.target.value }))}
              placeholder="Enter pickup point"
            />
          </div>

          <div className="route-divider" />

          {/* Destination */}
          <div className="input-group">
            <span className="location-label">Drop Destination</span>
            <input
              type="text"
              className="location-input"
              value={destination.address}
              onChange={(e) => setDestination(prev => ({ ...prev, address: e.target.value }))}
              placeholder="Where to?"
            />
          </div>
        </div>

        <button 
          className="swap-btn" 
          onClick={handleSwap} 
          title="Swap Pickup & Destination"
        >
          <ArrowUpDown size={15} />
        </button>
      </div>

      {/* Popular Hotspots Quick Select */}
      <div className="hotspots-container">
        <span className="hotspot-title">Quick Picks:</span>
        <div className="hotspot-scroll">
          {HOTSPOT_PRESETS.map((spot, idx) => (
            <button
              key={idx}
              className="hotspot-chip"
              onClick={() => handleSelectHotspot(spot, 'destination')}
            >
              <span className="hotspot-tag">{spot.tag}</span>
              <span className="hotspot-name">{spot.name.split(',')[0]}</span>
            </button>
          ))}
        </div>
      </div>

      {/* Route Metrics Preview */}
      <div className="route-metrics-bar">
        <div className="metric-pill">
          <Navigation2 size={13} className="text-accent" />
          <span>{formatDistance(calculatedDistance)}</span>
        </div>
        <div className="metric-pill">
          <Clock size={13} className="text-accent" />
          <span>~{formatDuration(estDuration)}</span>
        </div>
        <div className="metric-pill" title="Road routing powered by Open Source Routing Machine">
          <Route size={13} style={{ color: '#00e599' }} />
          <span style={{ color: '#00e599', fontWeight: 600 }}>{osrmRoute?.isRealRoad ? 'OSRM Road Nav' : 'Calculated Route'}</span>
        </div>
        <div className="metric-pill">
          <Tag size={13} className="text-accent" />
          <span>Standard Fare</span>
        </div>
      </div>

      {/* Vehicle Type Selection Cards (Rapido & Ola style) */}
      <div className="vehicle-selector-section">
        <div className="vehicle-section-header">
          <span className="section-title">Available Rides</span>
          <span className="section-subtitle">Real-time dynamic pricing</span>
        </div>

        <div className="vehicle-cards-list">
          {Object.values(VEHICLE_DETAILS).map((v) => {
            const isSelected = selectedVehicleType === v.type;
            const fare = calculateEstimatedFare(v.type, calculatedDistance);
            const eta = Math.max(2, Math.round(v.etaMultiplier * 1.5));

            return (
              <div
                key={v.type}
                className={`vehicle-card ${isSelected ? 'selected' : ''}`}
                onClick={() => setSelectedVehicleType(v.type)}
              >
                <div className="vehicle-icon-wrap" style={{ borderColor: v.color }}>
                  {v.type === 'BIKE' && <span className="vehicle-emoji">🏍️</span>}
                  {v.type === 'AUTO' && <span className="vehicle-emoji">🛺</span>}
                  {v.type === 'CAB' && <span className="vehicle-emoji">🚗</span>}
                  {v.type === 'CAB_PREMIUM' && <span className="vehicle-emoji">💎</span>}
                </div>

                <div className="vehicle-info">
                  <div className="vehicle-name-row">
                    <span className="vehicle-title">{v.name}</span>
                    <span className="vehicle-badge-pill" style={{ color: v.color }}>
                      {v.badge}
                    </span>
                  </div>
                  <p className="vehicle-desc">{v.tagline}</p>
                  <div className="vehicle-eta-meta">
                    <span className="eta-text">⚡ {eta} mins away</span>
                    <span className="capacity-text">
                      <Users size={11} /> {v.capacity}
                    </span>
                  </div>
                </div>

                <div className="vehicle-fare-wrap">
                  <span className="fare-amount">{formatCurrency(fare)}</span>
                  <span className="fare-sub">₹{v.baseFare} + ₹{v.perKmRate}/km</span>
                </div>
              </div>
            );
          })}
        </div>
      </div>

      {/* Payment Mode & Safety */}
      <div className="booking-footer-options">
        <div className="payment-select-chip">
          <CreditCard size={15} />
          <select 
            value={paymentMode} 
            onChange={(e) => setPaymentMode(e.target.value)}
            className="payment-dropdown"
          >
            <option value="UPI / GPay">UPI (GooglePay / PhonePe)</option>
            <option value="Cash to Captain">Cash on Delivery</option>
            <option value="UrbanRide Wallet">UrbanRide Wallet (₹450.00)</option>
          </select>
        </div>

        <div className="safety-badge">
          <Shield size={14} className="safety-icon" />
          <span>Insured Ride</span>
        </div>
      </div>

      {/* Booking CTA Button */}
      {currentUser ? (
        <button
          className="btn btn-primary-yellow btn-block btn-lg book-action-btn"
          onClick={bookRide}
          disabled={isLoading}
        >
          {isLoading ? (
            <span className="btn-loading">
              <span className="spinner-dot" /> Dispatching Request...
            </span>
          ) : (
            <div className="book-btn-content">
              <span>Book {VEHICLE_DETAILS[selectedVehicleType]?.name}</span>
              <span className="book-btn-fare">
                {formatCurrency(calculateEstimatedFare(selectedVehicleType, calculatedDistance))}
              </span>
            </div>
          )}
        </button>
      ) : (
        <button
          className="btn btn-primary-yellow btn-block btn-lg"
          onClick={() => {
            setAuthMode('login');
            setShowAuthModal(true);
          }}
        >
          Sign In to Confirm Booking
        </button>
      )}

      <style>{`
        .booking-panel {
          padding: 20px;
          display: flex;
          flex-direction: column;
          gap: 16px;
          height: 100%;
          overflow-y: auto;
        }

        .route-inputs-card {
          position: relative;
          display: flex;
          align-items: center;
          padding: 14px 16px;
          background: rgba(14, 19, 30, 0.9);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-lg);
          gap: 12px;
        }

        .route-pins-decor {
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 4px;
        }

        .pin-dot {
          width: 10px;
          height: 10px;
          border-radius: 50%;
        }

        .pickup-dot {
          background: var(--accent-ola);
          box-shadow: 0 0 8px var(--accent-ola-glow);
        }

        .drop-dot {
          background: var(--accent-danger);
          box-shadow: 0 0 8px var(--accent-danger-glow);
        }

        .route-line-connector {
          width: 2px;
          height: 24px;
          background: linear-gradient(to bottom, var(--accent-ola), var(--accent-danger));
          border-radius: 2px;
        }

        .route-fields {
          flex: 1;
          display: flex;
          flex-direction: column;
          gap: 6px;
        }

        .location-label {
          font-size: 10px;
          font-weight: 700;
          text-transform: uppercase;
          letter-spacing: 0.05em;
          color: var(--text-muted);
        }

        .location-input {
          background: transparent;
          border: none;
          color: var(--text-primary);
          font-family: var(--font-sans);
          font-size: 13.5px;
          font-weight: 600;
          outline: none;
          width: 100%;
          text-overflow: ellipsis;
        }

        .location-input::placeholder {
          color: var(--text-muted);
        }

        .route-divider {
          height: 1px;
          background: var(--border-subtle);
          margin: 2px 0;
        }

        .swap-btn {
          width: 32px;
          height: 32px;
          border-radius: 50%;
          background: var(--bg-tertiary);
          border: 1px solid var(--border-subtle);
          color: var(--text-secondary);
          display: flex;
          align-items: center;
          justify-content: center;
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .swap-btn:hover {
          color: var(--accent-rapido);
          border-color: var(--accent-rapido);
          transform: rotate(180deg);
        }

        .hotspots-container {
          display: flex;
          align-items: center;
          gap: 8px;
          overflow-x: auto;
        }

        .hotspot-title {
          font-size: 11px;
          font-weight: 700;
          color: var(--text-muted);
          white-space: nowrap;
        }

        .hotspot-scroll {
          display: flex;
          gap: 6px;
          overflow-x: auto;
          scrollbar-width: none;
        }
        .hotspot-scroll::-webkit-scrollbar {
          display: none;
        }

        .hotspot-chip {
          display: flex;
          align-items: center;
          gap: 6px;
          padding: 4px 10px;
          background: rgba(255, 255, 255, 0.05);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-full);
          color: var(--text-secondary);
          font-size: 11.5px;
          white-space: nowrap;
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .hotspot-chip:hover {
          background: rgba(249, 208, 15, 0.1);
          color: var(--accent-rapido);
          border-color: rgba(249, 208, 15, 0.3);
        }

        .hotspot-tag {
          font-size: 9px;
          font-weight: 700;
          padding: 1px 5px;
          background: rgba(255, 255, 255, 0.08);
          border-radius: var(--radius-sm);
        }

        .route-metrics-bar {
          display: flex;
          gap: 8px;
        }

        .metric-pill {
          display: flex;
          align-items: center;
          gap: 6px;
          padding: 6px 10px;
          background: rgba(18, 24, 38, 0.7);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
          font-size: 12px;
          font-weight: 600;
          color: var(--text-secondary);
        }

        .text-accent {
          color: var(--accent-ola);
        }

        .vehicle-section-header {
          display: flex;
          justify-content: space-between;
          align-items: baseline;
          margin-bottom: 8px;
        }

        .section-title {
          font-size: 13px;
          font-weight: 700;
          text-transform: uppercase;
          letter-spacing: 0.05em;
          color: var(--text-secondary);
        }

        .section-subtitle {
          font-size: 11px;
          color: var(--text-muted);
        }

        .vehicle-cards-list {
          display: flex;
          flex-direction: column;
          gap: 8px;
        }

        .vehicle-card {
          display: flex;
          align-items: center;
          padding: 12px 14px;
          background: rgba(18, 24, 38, 0.7);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-lg);
          gap: 12px;
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .vehicle-card:hover {
          background: rgba(25, 34, 52, 0.85);
          border-color: var(--border-strong);
        }

        .vehicle-card.selected {
          background: rgba(249, 208, 15, 0.08);
          border-color: var(--accent-rapido);
          box-shadow: 0 0 16px var(--accent-rapido-glow);
        }

        .vehicle-icon-wrap {
          width: 44px;
          height: 44px;
          border-radius: var(--radius-md);
          background: var(--bg-tertiary);
          border: 2px solid;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .vehicle-emoji {
          font-size: 22px;
        }

        .vehicle-info {
          flex: 1;
        }

        .vehicle-name-row {
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .vehicle-title {
          font-size: 14px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .vehicle-badge-pill {
          font-size: 9px;
          font-weight: 800;
          letter-spacing: 0.06em;
          padding: 1px 6px;
          border-radius: var(--radius-full);
          background: rgba(255, 255, 255, 0.06);
        }

        .vehicle-desc {
          font-size: 11.5px;
          color: var(--text-muted);
          margin-top: 1px;
        }

        .vehicle-eta-meta {
          display: flex;
          align-items: center;
          gap: 10px;
          margin-top: 4px;
          font-size: 11px;
          color: var(--accent-ola);
          font-weight: 600;
        }

        .capacity-text {
          color: var(--text-muted);
          display: flex;
          align-items: center;
          gap: 3px;
        }

        .vehicle-fare-wrap {
          text-align: right;
        }

        .fare-amount {
          font-family: var(--font-display);
          font-size: 18px;
          font-weight: 800;
          color: var(--text-primary);
          display: block;
        }

        .fare-sub {
          font-size: 10px;
          color: var(--text-muted);
        }

        .booking-footer-options {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 4px 0;
        }

        .payment-select-chip {
          display: flex;
          align-items: center;
          gap: 8px;
          background: var(--bg-tertiary);
          padding: 6px 12px;
          border-radius: var(--radius-md);
          border: 1px solid var(--border-subtle);
          color: var(--text-secondary);
          font-size: 12px;
        }

        .payment-dropdown {
          background: transparent;
          border: none;
          color: var(--text-primary);
          font-family: var(--font-sans);
          font-size: 12px;
          font-weight: 600;
          outline: none;
          cursor: pointer;
        }

        .safety-badge {
          display: flex;
          align-items: center;
          gap: 6px;
          font-size: 11px;
          color: var(--accent-ola);
          font-weight: 600;
        }

        .safety-icon {
          color: var(--accent-ola);
        }

        .book-action-btn {
          margin-top: 4px;
        }

        .book-btn-content {
          display: flex;
          align-items: center;
          justify-content: space-between;
          width: 100%;
        }

        .book-btn-fare {
          background: rgba(9, 12, 18, 0.15);
          padding: 2px 10px;
          border-radius: var(--radius-full);
          font-family: var(--font-display);
          font-weight: 800;
        }
      `}</style>
    </div>
  );
};
