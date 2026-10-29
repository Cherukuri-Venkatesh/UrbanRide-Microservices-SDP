import React from 'react';
import { useRide } from '../../context/RideContext';
import { useUI } from '../../context/UIContext';
import { 
  formatCurrency, 
  formatDistance, 
  formatDuration, 
  VEHICLE_DETAILS 
} from '../../utils/formatters';
import { 
  Phone, 
  MessageSquare, 
  ShieldAlert, 
  Star, 
  MapPin, 
  Navigation, 
  X, 
  Clock, 
  KeyRound,
  CheckCircle,
  Share2
} from 'lucide-react';

export const ActiveRideHUD = () => {
  const { activeRide, cancelActiveRide, isLoading } = useRide();
  const { addToast } = useUI();

  if (!activeRide) return null;

  const isBooked = activeRide.status === 'BOOKED';
  const isInProgress = activeRide.status === 'IN_PROGRESS';
  const vehicle = VEHICLE_DETAILS[activeRide.vehicleType] || VEHICLE_DETAILS.CAB;

  // Driver details (mock or assigned)
  const driverName = activeRide.driverId ? 'Rajesh Kumar (Pilot)' : 'Assigning Captain...';
  const driverPlate = activeRide.driverId ? 'KA-01-EQ-7788' : 'Searching...';
  const driverRating = 4.92;
  const startOtp = '4829'; // 4-digit ride verification OTP like Ola/Rapido

  const handleShare = () => {
    navigator.clipboard?.writeText(window.location.href);
    addToast('Live trip tracking link copied to clipboard!', 'success');
  };

  const handleEmergencySOS = () => {
    addToast('🚨 EMERGENCY ALERT ACTIVATED: Notifying UrbanRide Safety Response Center & local authorities.', 'error', 6000);
  };

  return (
    <div className="active-ride-hud glass-panel-elevated">
      {/* Top Status Header */}
      <div className="hud-header">
        <div className="status-indicator-group">
          <span className={`status-pulse ${isBooked ? 'yellow' : 'green'}`} />
          <div>
            <h3 className="hud-status-title">
              {isBooked ? (activeRide.driverId ? 'Captain is on the way' : 'Connecting Captain...') : 'Trip In Progress'}
            </h3>
            <p className="hud-status-sub">
              {isBooked 
                ? (activeRide.driverId ? 'Arriving at pickup in 3 mins' : 'Broadcasting dispatch ping') 
                : `Heading to ${activeRide.destinationAddress.split(',')[0]}`}
            </p>
          </div>
        </div>

        {/* OTP Badge (Rapido / Ola hallmark) */}
        {isBooked && (
          <div className="otp-pill" title="Share with captain before boarding">
            <KeyRound size={13} className="otp-icon" />
            <div className="otp-text-wrap">
              <span className="otp-label">START OTP</span>
              <span className="otp-code">{startOtp}</span>
            </div>
          </div>
        )}
      </div>

      {/* Driver & Vehicle Identity Card */}
      <div className="driver-identity-card">
        <div className="driver-avatar-wrap">
          <div className="avatar-img">RK</div>
          <span className="driver-rating-badge">
            <Star size={10} fill="#f9d00f" stroke="#f9d00f" />
            {driverRating}
          </span>
        </div>

        <div className="driver-info-meta">
          <h4 className="driver-name">{driverName}</h4>
          <p className="vehicle-plate">{driverPlate} • {vehicle.name}</p>
          <span className="trip-count-tag">1,420+ rides completed</span>
        </div>

        {/* Driver Contact Buttons */}
        <div className="contact-actions">
          <button 
            className="contact-btn call"
            onClick={() => addToast('Simulating call to Captain Rajesh (+91 98123 45678)...', 'info')}
            title="Call Captain"
          >
            <Phone size={16} />
          </button>
          <button 
            className="contact-btn chat"
            onClick={() => addToast('Simulating in-app safety chat with Captain...', 'info')}
            title="Chat with Captain"
          >
            <MessageSquare size={16} />
          </button>
        </div>
      </div>

      {/* Ride Route Summary */}
      <div className="trip-route-summary">
        <div className="summary-point">
          <div className="point-dot pickup" />
          <div className="point-text">
            <span className="point-label">PICKUP</span>
            <span className="point-val">{activeRide.pickupAddress}</span>
          </div>
        </div>

        <div className="summary-point">
          <div className="point-dot drop" />
          <div className="point-text">
            <span className="point-label">DESTINATION</span>
            <span className="point-val">{activeRide.destinationAddress}</span>
          </div>
        </div>
      </div>

      {/* Metric Highlights */}
      <div className="hud-metrics-row">
        <div className="metric-box">
          <span className="m-label">Distance</span>
          <span className="m-val">{formatDistance(activeRide.distance)}</span>
        </div>
        <div className="metric-box">
          <span className="m-label">Est. Duration</span>
          <span className="m-val">{formatDuration(activeRide.estimatedDuration)}</span>
        </div>
        <div className="metric-box highlight">
          <span className="m-label">Total Fare</span>
          <span className="m-val">{formatCurrency(activeRide.estimatedFare)}</span>
        </div>
      </div>

      {/* Action Footer */}
      <div className="hud-actions">
        <button className="btn btn-secondary share-btn" onClick={handleShare}>
          <Share2 size={15} />
          <span>Share Trip</span>
        </button>

        <button className="btn btn-danger sos-btn" onClick={handleEmergencySOS}>
          <ShieldAlert size={15} />
          <span>Emergency SOS</span>
        </button>

        {isBooked && (
          <button 
            className="btn btn-ghost cancel-btn" 
            onClick={cancelActiveRide}
            disabled={isLoading}
          >
            <X size={15} />
            <span>Cancel Ride</span>
          </button>
        )}
      </div>

      <style>{`
        .active-ride-hud {
          padding: 20px;
          display: flex;
          flex-direction: column;
          gap: 16px;
          animation: slide-up 0.3s cubic-bezier(0.16, 1, 0.3, 1);
        }

        .hud-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          border-bottom: 1px solid var(--border-subtle);
          padding-bottom: 14px;
        }

        .status-indicator-group {
          display: flex;
          align-items: center;
          gap: 12px;
        }

        .status-pulse {
          width: 12px;
          height: 12px;
          border-radius: 50%;
        }

        .status-pulse.yellow {
          background: var(--accent-rapido);
          box-shadow: 0 0 12px var(--accent-rapido);
          animation: pulse-glow 1.5s infinite;
        }

        .status-pulse.green {
          background: var(--accent-ola);
          box-shadow: 0 0 12px var(--accent-ola);
          animation: pulse-glow 1.5s infinite;
        }

        .hud-status-title {
          font-size: 15px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .hud-status-sub {
          font-size: 11.5px;
          color: var(--text-muted);
        }

        .otp-pill {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 6px 12px;
          background: rgba(249, 208, 15, 0.12);
          border: 1px solid var(--accent-rapido);
          border-radius: var(--radius-md);
        }

        .otp-icon {
          color: var(--accent-rapido);
        }

        .otp-text-wrap {
          display: flex;
          flex-direction: column;
          line-height: 1.1;
        }

        .otp-label {
          font-size: 9px;
          font-weight: 800;
          letter-spacing: 0.08em;
          color: var(--accent-rapido);
        }

        .otp-code {
          font-family: var(--font-mono);
          font-size: 16px;
          font-weight: 800;
          color: var(--text-primary);
          letter-spacing: 0.1em;
        }

        .driver-identity-card {
          display: flex;
          align-items: center;
          gap: 14px;
          padding: 12px 14px;
          background: rgba(14, 19, 30, 0.85);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-lg);
        }

        .driver-avatar-wrap {
          position: relative;
        }

        .avatar-img {
          width: 48px;
          height: 48px;
          border-radius: 50%;
          background: linear-gradient(135deg, #10b981, #059669);
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 15px;
          font-weight: 700;
          color: #fff;
          border: 2px solid #fff;
        }

        .driver-rating-badge {
          position: absolute;
          bottom: -4px;
          left: 50%;
          transform: translateX(-50%);
          display: flex;
          align-items: center;
          gap: 2px;
          padding: 1px 6px;
          background: #090c12;
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-full);
          font-size: 10px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .driver-info-meta {
          flex: 1;
        }

        .driver-name {
          font-size: 14px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .vehicle-plate {
          font-family: var(--font-mono);
          font-size: 12px;
          color: var(--accent-rapido);
          margin-top: 1px;
        }

        .trip-count-tag {
          font-size: 10.5px;
          color: var(--text-muted);
        }

        .contact-actions {
          display: flex;
          gap: 8px;
        }

        .contact-btn {
          width: 36px;
          height: 36px;
          border-radius: 50%;
          border: 1px solid var(--border-subtle);
          background: var(--bg-tertiary);
          color: var(--text-primary);
          display: flex;
          align-items: center;
          justify-content: center;
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .contact-btn.call:hover {
          background: var(--accent-ola);
          color: #090c12;
        }

        .contact-btn.chat:hover {
          background: var(--accent-rapido);
          color: #090c12;
        }

        .trip-route-summary {
          display: flex;
          flex-direction: column;
          gap: 10px;
          padding: 12px 14px;
          background: rgba(18, 24, 38, 0.6);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
        }

        .summary-point {
          display: flex;
          align-items: flex-start;
          gap: 10px;
        }

        .point-dot {
          width: 10px;
          height: 10px;
          border-radius: 50%;
          margin-top: 4px;
        }

        .point-dot.pickup {
          background: var(--accent-ola);
        }

        .point-dot.drop {
          background: var(--accent-danger);
        }

        .point-text {
          display: flex;
          flex-direction: column;
          line-height: 1.2;
        }

        .point-label {
          font-size: 9px;
          font-weight: 700;
          color: var(--text-muted);
          letter-spacing: 0.05em;
        }

        .point-val {
          font-size: 12.5px;
          font-weight: 600;
          color: var(--text-secondary);
        }

        .hud-metrics-row {
          display: flex;
          gap: 8px;
        }

        .metric-box {
          flex: 1;
          display: flex;
          flex-direction: column;
          align-items: center;
          padding: 8px;
          background: var(--bg-tertiary);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
        }

        .metric-box.highlight {
          border-color: var(--accent-rapido);
          background: rgba(249, 208, 15, 0.06);
        }

        .m-label {
          font-size: 10px;
          font-weight: 600;
          color: var(--text-muted);
        }

        .m-val {
          font-size: 14px;
          font-weight: 700;
          color: var(--text-primary);
          margin-top: 2px;
        }

        .metric-box.highlight .m-val {
          color: var(--accent-rapido);
          font-family: var(--font-display);
          font-size: 16px;
        }

        .hud-actions {
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .share-btn {
          flex: 1;
        }

        .sos-btn {
          flex: 1;
        }

        .cancel-btn {
          padding: 10px 14px;
        }
      `}</style>
    </div>
  );
};
