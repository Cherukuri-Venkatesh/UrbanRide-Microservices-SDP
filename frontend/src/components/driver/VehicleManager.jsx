import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import { useUI } from '../../context/UIContext';
import { driverApi } from '../../api/client';
import { 
  Car, 
  Bike, 
  Plus, 
  CheckCircle2, 
  AlertTriangle, 
  ShieldCheck, 
  Trash2,
  ToggleLeft,
  ToggleRight
} from 'lucide-react';

export const VehicleManager = () => {
  const { currentUser } = useAuth();
  const { addToast } = useUI();
  const [vehicles, setVehicles] = useState([]);
  const [loading, setLoading] = useState(true);
  const [showAddForm, setShowAddForm] = useState(false);

  const [formData, setFormData] = useState({
    vehicleType: 'BIKE',
    vehicleNumber: 'KA-01-EQ-9900',
  });

  const fetchVehicles = async () => {
    if (!currentUser) return;
    try {
      const data = await driverApi.getVehicles(currentUser.id);
      setVehicles(data || []);
    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchVehicles();
  }, [currentUser]);

  const handleAddVehicle = async (e) => {
    e.preventDefault();
    try {
      await driverApi.addVehicle(currentUser.id, formData);
      addToast(`Vehicle ${formData.vehicleNumber} registered successfully!`, 'success');
      setShowAddForm(false);
      fetchVehicles();
    } catch (err) {
      addToast(err.message || 'Failed to add vehicle', 'error');
    }
  };

  const toggleStatus = async (veh) => {
    try {
      if (veh.status === 'ACTIVE') {
        await driverApi.deactivateVehicle(currentUser.id, veh.id);
        addToast(`Vehicle ${veh.vehicleNumber} deactivated`, 'info');
      } else {
        await driverApi.activateVehicle(currentUser.id, veh.id);
        addToast(`Vehicle ${veh.vehicleNumber} activated for dispatch`, 'success');
      }
      fetchVehicles();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  return (
    <div className="vehicle-manager glass-panel">
      <div className="manager-header">
        <div>
          <h3 className="manager-title">Vehicle Fleet &amp; Garage</h3>
          <p className="manager-subtitle">Manage registered vehicles for UrbanRide dispatch</p>
        </div>
        <button 
          className="btn btn-primary-yellow add-veh-btn"
          onClick={() => setShowAddForm(!showAddForm)}
        >
          <Plus size={16} />
          <span>Add Vehicle</span>
        </button>
      </div>

      {/* Add Vehicle Form Modal/Dropdown */}
      {showAddForm && (
        <form onSubmit={handleAddVehicle} className="add-vehicle-form">
          <div className="input-group">
            <label className="input-label">Vehicle Category</label>
            <select
              className="input-field"
              value={formData.vehicleType}
              onChange={(e) => setFormData(prev => ({ ...prev, vehicleType: e.target.value }))}
            >
              <option value="BIKE">Bike (2-Wheeler)</option>
              <option value="AUTO">Auto (3-Wheeler Auto Rickshaw)</option>
              <option value="CAB">Cab (City Compact / Sedan)</option>
              <option value="CAB_PREMIUM">Cab Premium (Executive Sedan / SUV)</option>
            </select>
          </div>

          <div className="input-group">
            <label className="input-label">Registration / Plate Number</label>
            <input
              type="text"
              required
              className="input-field"
              placeholder="e.g. KA-01-EQ-7788"
              value={formData.vehicleNumber}
              onChange={(e) => setFormData(prev => ({ ...prev, vehicleNumber: e.target.value.toUpperCase() }))}
            />
          </div>

          <div className="form-actions">
            <button 
              type="button" 
              className="btn btn-ghost" 
              onClick={() => setShowAddForm(false)}
            >
              Cancel
            </button>
            <button type="submit" className="btn btn-primary-yellow">
              Register Vehicle
            </button>
          </div>
        </form>
      )}

      {/* Vehicle Cards List */}
      <div className="vehicles-list">
        {vehicles.map((veh) => {
          const isActive = veh.status === 'ACTIVE';
          return (
            <div key={veh.id} className={`vehicle-item-card ${isActive ? 'active' : ''}`}>
              <div className="v-icon-badge">
                {veh.vehicleType === 'BIKE' ? <Bike size={20} /> : <Car size={20} />}
              </div>

              <div className="v-meta">
                <span className="v-number">{veh.vehicleNumber}</span>
                <span className="v-type-text">{veh.vehicleType} • Verified by RTO</span>
              </div>

              <button
                className={`status-toggle ${isActive ? 'active' : 'inactive'}`}
                onClick={() => toggleStatus(veh)}
                title="Toggle Active / Inactive status"
              >
                {isActive ? (
                  <>
                    <CheckCircle2 size={14} />
                    <span>ACTIVE</span>
                  </>
                ) : (
                  <>
                    <AlertTriangle size={14} />
                    <span>INACTIVE</span>
                  </>
                )}
              </button>
            </div>
          );
        })}
      </div>

      <style>{`
        .vehicle-manager {
          padding: 18px;
          display: flex;
          flex-direction: column;
          gap: 14px;
        }

        .manager-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          border-bottom: 1px solid var(--border-subtle);
          padding-bottom: 12px;
        }

        .manager-title {
          font-size: 15px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .manager-subtitle {
          font-size: 11.5px;
          color: var(--text-muted);
        }

        .add-veh-btn {
          padding: 6px 12px;
          font-size: 12px;
        }

        .add-vehicle-form {
          padding: 14px;
          background: rgba(18, 24, 38, 0.9);
          border: 1px solid var(--accent-rapido);
          border-radius: var(--radius-md);
          display: flex;
          flex-direction: column;
          gap: 10px;
        }

        .form-actions {
          display: flex;
          justify-content: flex-end;
          gap: 8px;
        }

        .vehicles-list {
          display: flex;
          flex-direction: column;
          gap: 8px;
        }

        .vehicle-item-card {
          display: flex;
          align-items: center;
          gap: 12px;
          padding: 12px 14px;
          background: rgba(18, 24, 38, 0.6);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
          transition: all var(--trans-fast);
        }

        .vehicle-item-card.active {
          border-color: rgba(0, 229, 153, 0.4);
          background: rgba(0, 229, 153, 0.04);
        }

        .v-icon-badge {
          width: 38px;
          height: 38px;
          border-radius: var(--radius-md);
          background: var(--bg-tertiary);
          color: var(--accent-rapido);
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .v-meta {
          flex: 1;
        }

        .v-number {
          font-family: var(--font-mono);
          font-size: 14px;
          font-weight: 700;
          color: var(--text-primary);
          display: block;
        }

        .v-type-text {
          font-size: 11px;
          color: var(--text-muted);
        }

        .status-toggle {
          display: flex;
          align-items: center;
          gap: 6px;
          padding: 4px 10px;
          border-radius: var(--radius-full);
          font-family: var(--font-sans);
          font-size: 11px;
          font-weight: 700;
          cursor: pointer;
          border: none;
          transition: all var(--trans-fast);
        }

        .status-toggle.active {
          background: rgba(0, 229, 153, 0.15);
          color: var(--accent-ola);
          border: 1px solid var(--accent-ola);
        }

        .status-toggle.inactive {
          background: rgba(239, 68, 68, 0.15);
          color: #f87171;
          border: 1px solid rgba(239, 68, 68, 0.3);
        }
      `}</style>
    </div>
  );
};
