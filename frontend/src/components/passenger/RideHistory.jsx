import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { useRide } from '../../context/RideContext';
import { rideApi } from '../../api/client';
import { 
  formatCurrency, 
  formatDistance, 
  getStatusMeta, 
  VEHICLE_DETAILS 
} from '../../utils/formatters';
import { 
  History, 
  Clock, 
  Navigation, 
  Calendar, 
  Receipt, 
  RotateCcw,
  CheckCircle,
  XCircle
} from 'lucide-react';

export const RideHistory = () => {
  const { currentUser } = useAuth();
  const { setPickup, setDestination, setSelectedVehicleType } = useRide();
  const [rides, setRides] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchHistory = async () => {
      if (!currentUser) return;
      try {
        const data = await rideApi.getRidesByPassenger(currentUser.id);
        setRides(data || []);
      } catch (err) {
        console.error(err);
      } finally {
        setLoading(false);
      }
    };

    fetchHistory();
  }, [currentUser]);

  const handleRebook = (ride) => {
    setPickup({
      address: ride.pickupAddress,
      lat: ride.pickupLatitude,
      lon: ride.pickupLongitude,
    });
    setDestination({
      address: ride.destinationAddress,
      lat: ride.destinationLatitude,
      lon: ride.destinationLongitude,
    });
    setSelectedVehicleType(ride.vehicleType);
  };

  if (loading) {
    return (
      <div className="history-empty glass-panel">
        <span className="spinner-dot" />
        <p>Loading your ride history...</p>
      </div>
    );
  }

  if (!rides.length) {
    return (
      <div className="history-empty glass-panel">
        <History size={32} className="empty-icon" />
        <h3>No rides yet</h3>
        <p>Book your first ride across Bengaluru with high-speed dispatch.</p>
      </div>
    );
  }

  return (
    <div className="history-container glass-panel">
      <div className="history-header">
        <div className="header-title-row">
          <History size={16} className="text-yellow" />
          <h3 className="history-title">Your Ride History</h3>
        </div>
        <span className="ride-count-pill">{rides.length} trips</span>
      </div>

      <div className="history-list">
        {rides.map((ride) => {
          const statusMeta = getStatusMeta(ride.status);
          const v = VEHICLE_DETAILS[ride.vehicleType] || VEHICLE_DETAILS.CAB;

          return (
            <div key={ride.id} className="history-card">
              <div className="card-top-row">
                <div className="vehicle-tag">
                  <span className="v-icon">
                    {ride.vehicleType === 'BIKE' ? '🏍️' : ride.vehicleType === 'AUTO' ? '🛺' : '🚗'}
                  </span>
                  <span className="v-name">{v.name}</span>
                </div>

                <div className="fare-status-group">
                  <span className="card-fare">
                    {formatCurrency(ride.finalFare || ride.estimatedFare)}
                  </span>
                  <span className={`badge badge-${statusMeta.color}`}>
                    {statusMeta.label}
                  </span>
                </div>
              </div>

              {/* Route */}
              <div className="card-route">
                <div className="route-stop">
                  <span className="dot green" />
                  <span className="stop-text">{ride.pickupAddress}</span>
                </div>
                <div className="route-stop">
                  <span className="dot red" />
                  <span className="stop-text">{ride.destinationAddress}</span>
                </div>
              </div>

              {/* Meta Footer */}
              <div className="card-footer">
                <div className="footer-meta">
                  <span className="meta-item">
                    <Calendar size={12} />
                    {new Date(ride.createdAt).toLocaleDateString('en-IN', {
                      day: 'numeric',
                      month: 'short',
                    })}
                  </span>
                  <span className="meta-item">
                    <Navigation size={12} />
                    {formatDistance(ride.distance)}
                  </span>
                </div>

                <button 
                  className="rebook-btn"
                  onClick={() => handleRebook(ride)}
                  title="Load this route for new booking"
                >
                  <RotateCcw size={12} />
                  <span>Re-book</span>
                </button>
              </div>
            </div>
          );
        })}
      </div>

      <style>{`
        .history-container {
          padding: 18px;
          display: flex;
          flex-direction: column;
          gap: 14px;
          height: 100%;
          overflow-y: auto;
        }

        .history-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          border-bottom: 1px solid var(--border-subtle);
          padding-bottom: 12px;
        }

        .header-title-row {
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .text-yellow {
          color: var(--accent-rapido);
        }

        .history-title {
          font-size: 15px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .ride-count-pill {
          font-size: 11px;
          font-weight: 700;
          color: var(--text-muted);
          background: rgba(255, 255, 255, 0.05);
          padding: 2px 8px;
          border-radius: var(--radius-full);
        }

        .history-list {
          display: flex;
          flex-direction: column;
          gap: 10px;
        }

        .history-card {
          padding: 14px;
          background: rgba(18, 24, 38, 0.65);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
          display: flex;
          flex-direction: column;
          gap: 10px;
          transition: all var(--trans-fast);
        }

        .history-card:hover {
          border-color: var(--border-strong);
          background: rgba(26, 35, 54, 0.85);
        }

        .card-top-row {
          display: flex;
          justify-content: space-between;
          align-items: center;
        }

        .vehicle-tag {
          display: flex;
          align-items: center;
          gap: 6px;
        }

        .v-icon {
          font-size: 16px;
        }

        .v-name {
          font-size: 13px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .fare-status-group {
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .card-fare {
          font-family: var(--font-display);
          font-size: 15px;
          font-weight: 800;
          color: var(--text-primary);
        }

        .card-route {
          display: flex;
          flex-direction: column;
          gap: 6px;
          padding: 8px 10px;
          background: rgba(11, 15, 24, 0.6);
          border-radius: var(--radius-sm);
        }

        .route-stop {
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .dot {
          width: 6px;
          height: 6px;
          border-radius: 50%;
          flex-shrink: 0;
        }

        .dot.green { background: var(--accent-ola); }
        .dot.red { background: var(--accent-danger); }

        .stop-text {
          font-size: 11.5px;
          color: var(--text-secondary);
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .card-footer {
          display: flex;
          align-items: center;
          justify-content: space-between;
        }

        .footer-meta {
          display: flex;
          align-items: center;
          gap: 12px;
        }

        .meta-item {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 11px;
          color: var(--text-muted);
        }

        .rebook-btn {
          display: flex;
          align-items: center;
          gap: 4px;
          background: rgba(249, 208, 15, 0.1);
          color: var(--accent-rapido);
          border: 1px solid rgba(249, 208, 15, 0.25);
          padding: 4px 10px;
          border-radius: var(--radius-sm);
          font-size: 11px;
          font-weight: 600;
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .rebook-btn:hover {
          background: var(--accent-rapido);
          color: #090c12;
        }

        .history-empty {
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          text-align: center;
          padding: 40px 20px;
          gap: 12px;
          color: var(--text-secondary);
        }

        .empty-icon {
          color: var(--text-muted);
        }
      `}</style>
    </div>
  );
};
