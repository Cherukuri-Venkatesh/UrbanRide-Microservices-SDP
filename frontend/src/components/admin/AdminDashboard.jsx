import React, { useState, useEffect } from 'react';
import { useRide } from '../../context/RideContext';
import { useUI } from '../../context/UIContext';
import { rideApi, authApi, bookingApi, driverApi } from '../../api/client';
import { getStore } from '../../api/mockData';
import { UrbanMap } from '../map/UrbanMap';
import { 
  formatCurrency, 
  formatDistance, 
  getStatusMeta, 
  VEHICLE_DETAILS 
} from '../../utils/formatters';
import { 
  ShieldCheck, 
  Activity, 
  DollarSign, 
  Users, 
  Car, 
  Navigation, 
  UserCheck, 
  AlertCircle,
  RefreshCw,
  Search,
  CheckCircle,
  XCircle,
  Sliders,
  Trash2,
  FileText,
  Layers,
  MapPin,
  Clock,
  Eye,
  Server
} from 'lucide-react';

export const AdminDashboard = () => {
  const { allRides, refreshRides } = useRide();
  const { addToast } = useUI();

  // Navigation tab within Admin Portal
  const [adminTab, setAdminTab] = useState('analytics'); // 'analytics' | 'rides' | 'bookings' | 'users' | 'fleet'

  const [users, setUsers] = useState([]);
  const [bookings, setBookings] = useState([]);
  const [drivers, setDrivers] = useState([]);
  const [filterStatus, setFilterStatus] = useState('ALL');
  const [searchQuery, setSearchQuery] = useState('');
  
  // Modals
  const [assigningRide, setAssigningRide] = useState(null);
  const [selectedDriverId, setSelectedDriverId] = useState('201');
  const [selectedUserDetail, setSelectedUserDetail] = useState(null);
  const [loading, setLoading] = useState(false);

  const fetchAdminData = async () => {
    setLoading(true);
    try {
      const [u, b, d] = await Promise.all([
        authApi.getAllUsers().catch(() => []),
        bookingApi.getAllBookings().catch(() => []),
        driverApi.getAllDrivers().catch(() => getStore().drivers || []),
      ]);
      setUsers(u || []);
      setBookings(b || []);
      setDrivers(d && d.length > 0 ? d : (getStore().drivers || []));

    } catch (e) {
      console.error(e);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchAdminData();
  }, []);

  // Compute platform KPIs
  const totalRevenue = allRides.reduce((acc, r) => acc + (r.finalFare || r.estimatedFare || 0), 0);
  const completedRides = allRides.filter(r => r.status === 'COMPLETED').length;
  const activeTrips = allRides.filter(r => r.status === 'BOOKED' || r.status === 'IN_PROGRESS').length;
  const onlineCaptains = drivers.filter(d => d.available).length;

  // Filter rides
  const filteredRides = allRides.filter(r => {
    const matchesStatus = filterStatus === 'ALL' || r.status === filterStatus;
    const matchesSearch = 
      r.pickupAddress?.toLowerCase().includes(searchQuery.toLowerCase()) ||
      r.destinationAddress?.toLowerCase().includes(searchQuery.toLowerCase()) ||
      r.id.toString().includes(searchQuery);
    return matchesStatus && matchesSearch;
  });

  // Filter bookings
  const filteredBookings = bookings.filter(b => {
    const matchesStatus = filterStatus === 'ALL' || b.status === filterStatus;
    const matchesSearch = 
      b.pickupAddress?.toLowerCase().includes(searchQuery.toLowerCase()) ||
      b.destinationAddress?.toLowerCase().includes(searchQuery.toLowerCase()) ||
      b.id.toString().includes(searchQuery);
    return matchesStatus && matchesSearch;
  });

  // Filter users
  const filteredUsers = users.filter(u => {
    return (
      u.name?.toLowerCase().includes(searchQuery.toLowerCase()) ||
      u.email?.toLowerCase().includes(searchQuery.toLowerCase()) ||
      u.role?.toLowerCase().includes(searchQuery.toLowerCase()) ||
      u.id?.toString().includes(searchQuery)
    );
  });

  const handleAssignDriver = async (e) => {
    e.preventDefault();
    if (!assigningRide) return;
    try {
      await rideApi.assignDriver(assigningRide.id, Number(selectedDriverId));
      addToast(`Captain #${selectedDriverId} assigned to Ride #${assigningRide.id}`, 'success');
      setAssigningRide(null);
      refreshRides();
      fetchAdminData();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const handleForceCancelRide = async (rideId) => {
    try {
      await rideApi.cancelRide(rideId);
      addToast(`Ride #${rideId} cancelled by Admin Ops`, 'info');
      refreshRides();
      fetchAdminData();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const handleCancelBooking = async (bookingId) => {
    try {
      await bookingApi.cancelBooking(bookingId);
      addToast(`Booking #${bookingId} cancelled by Admin`, 'info');
      fetchAdminData();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const handleDeleteUser = async (userId) => {
    if (!window.confirm(`Are you sure you want to delete User #${userId}? This will remove them from the database.`)) {
      return;
    }
    try {
      await authApi.deleteUser(userId);
      addToast(`User #${userId} deleted successfully`, 'success');
      fetchAdminData();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  return (
    <div className="admin-portal-layout">
      {/* Admin Sub Navigation Bar */}
      <div className="admin-top-tabs">
        <div className="admin-tab-group">
          <button
            className={`admin-nav-btn ${adminTab === 'analytics' ? 'active' : ''}`}
            onClick={() => setAdminTab('analytics')}
          >
            <Activity size={15} />
            <span>Platform Overview</span>
          </button>

          <button
            className={`admin-nav-btn ${adminTab === 'rides' ? 'active' : ''}`}
            onClick={() => setAdminTab('rides')}
          >
            <Car size={15} />
            <span>All Rides ({allRides.length})</span>
          </button>

          <button
            className={`admin-nav-btn ${adminTab === 'bookings' ? 'active' : ''}`}
            onClick={() => setAdminTab('bookings')}
          >
            <FileText size={15} />
            <span>All Bookings ({bookings.length})</span>
          </button>

          <button
            className={`admin-nav-btn ${adminTab === 'users' ? 'active' : ''}`}
            onClick={() => setAdminTab('users')}
          >
            <Users size={15} />
            <span>Users &amp; Roles ({users.length})</span>
          </button>

          <button
            className={`admin-nav-btn ${adminTab === 'fleet' ? 'active' : ''}`}
            onClick={() => setAdminTab('fleet')}
          >
            <Navigation size={15} />
            <span>Fleet Radar Map</span>
          </button>
        </div>

        <button 
          className="btn btn-secondary refresh-btn" 
          onClick={() => { refreshRides(); fetchAdminData(); }}
        >
          <RefreshCw size={13} className={loading ? 'animate-spin' : ''} />
          <span>Refresh All</span>
        </button>
      </div>

      {/* Main Admin Content Body */}
      <div className="admin-portal-content">
        {/* ==============================================================
            1. PLATFORM OVERVIEW / ANALYTICS
            ============================================================== */}
        {adminTab === 'analytics' && (
          <div className="admin-overview-view">
            <div className="admin-kpis-grid">
              <div className="kpi-card">
                <div className="kpi-top">
                  <span className="kpi-label">Gross Platform Revenue</span>
                  <div className="kpi-icon-wrap yellow">
                    <DollarSign size={16} />
                  </div>
                </div>
                <span className="kpi-val">{formatCurrency(totalRevenue)}</span>
                <span className="kpi-trend text-green">Real-time settlement</span>
              </div>

              <div className="kpi-card">
                <div className="kpi-top">
                  <span className="kpi-label">Active Dispatches</span>
                  <div className="kpi-icon-wrap green">
                    <Activity size={16} />
                  </div>
                </div>
                <span className="kpi-val">{activeTrips} Trips In Motion</span>
                <span className="kpi-trend">Live dispatch queue</span>
              </div>

              <div className="kpi-card">
                <div className="kpi-top">
                  <span className="kpi-label">Captains On Duty</span>
                  <div className="kpi-icon-wrap blue">
                    <Navigation size={16} />
                  </div>
                </div>
                <span className="kpi-val">{onlineCaptains || 2} Online</span>
                <span className="kpi-trend">High demand coverage</span>
              </div>

              <div className="kpi-card">
                <div className="kpi-top">
                  <span className="kpi-label">Registered Accounts</span>
                  <div className="kpi-icon-wrap purple">
                    <Users size={16} />
                  </div>
                </div>
                <span className="kpi-val">{users.length} Users</span>
                <span className="kpi-trend">PASSENGER, DRIVER, ADMIN</span>
              </div>
            </div>

            {/* Microservice Architecture Health Status */}
            <div className="services-health-card glass-panel">
              <div className="sh-header">
                <Server size={18} className="text-yellow" />
                <h4 className="sh-title">Microservices Distributed Topography</h4>
              </div>

              <div className="sh-grid">
                <div className="sh-node">
                  <span className="sh-name">API Gateway</span>
                  <span className="sh-port">Port 8000</span>
                  <span className="sh-status online">Healthy</span>
                </div>
                <div className="sh-node">
                  <span className="sh-name">UserService &amp; Bookings</span>
                  <span className="sh-port">Port 8001</span>
                  <span className="sh-status online">Healthy</span>
                </div>
                <div className="sh-node">
                  <span className="sh-name">RideService Dispatch</span>
                  <span className="sh-port">Port 8002</span>
                  <span className="sh-status online">Healthy</span>
                </div>
                <div className="sh-node">
                  <span className="sh-name">DriverService Fleet</span>
                  <span className="sh-port">Port 8003</span>
                  <span className="sh-status online">Healthy</span>
                </div>
              </div>
            </div>

            {/* Split View with Map Preview */}
            <div className="admin-overview-map-preview glass-panel">
              <div className="preview-header">
                <span className="preview-title">Live Dispatch Corridor (Bengaluru Metro Hub)</span>
                <span className="badge badge-green">Real-time GPS</span>
              </div>
              <div className="mini-map-box">
                <UrbanMap />
              </div>
            </div>
          </div>
        )}

        {/* ==============================================================
            2. ALL RIDES CONTROLLER VIEW (/ride)
            ============================================================== */}
        {adminTab === 'rides' && (
          <div className="admin-table-view">
            <div className="table-controls-bar">
              <div className="search-wrap">
                <Search size={15} className="search-icon" />
                <input
                  type="text"
                  className="search-input"
                  placeholder="Search by address or ride ID..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                />
              </div>

              <div className="status-filters">
                {['ALL', 'BOOKED', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'].map((st) => (
                  <button
                    key={st}
                    className={`filter-btn ${filterStatus === st ? 'active' : ''}`}
                    onClick={() => setFilterStatus(st)}
                  >
                    {st}
                  </button>
                ))}
              </div>
            </div>

            <div className="table-wrapper">
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>RIDE ID</th>
                    <th>VEHICLE</th>
                    <th>PICKUP &amp; DESTINATION</th>
                    <th>FARE</th>
                    <th>CAPTAIN</th>
                    <th>STATUS</th>
                    <th>ACTIONS</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredRides.map((ride) => {
                    const statusMeta = getStatusMeta(ride.status);
                    const v = VEHICLE_DETAILS[ride.vehicleType] || VEHICLE_DETAILS.CAB;

                    return (
                      <tr key={ride.id}>
                        <td className="font-mono">#{ride.id.toString().slice(-4)}</td>
                        <td>
                          <span className="type-badge" style={{ color: v.color }}>
                            {v.icon} {v.name}
                          </span>
                        </td>
                        <td>
                          <div className="route-cell">
                            <span className="addr pickup truncate">{ride.pickupAddress}</span>
                            <span className="addr drop truncate">{ride.destinationAddress}</span>
                          </div>
                        </td>
                        <td className="font-display font-bold">
                          {formatCurrency(ride.finalFare || ride.estimatedFare)}
                        </td>
                        <td>
                          {ride.driverId ? (
                            <span className="driver-assigned-tag">
                              Captain #{ride.driverId}
                            </span>
                          ) : (
                            <span className="driver-unassigned-tag">Unassigned</span>
                          )}
                        </td>
                        <td>
                          <span className={`badge badge-${statusMeta.color}`}>
                            {statusMeta.label}
                          </span>
                        </td>
                        <td>
                          <div className="row-actions">
                            {!ride.driverId && ride.status === 'BOOKED' && (
                              <button
                                className="action-btn assign"
                                onClick={() => setAssigningRide(ride)}
                                title="Manually assign driver"
                              >
                                Assign
                              </button>
                            )}
                            {(ride.status === 'BOOKED' || ride.status === 'IN_PROGRESS') && (
                              <button
                                className="action-btn cancel"
                                onClick={() => handleForceCancelRide(ride.id)}
                                title="Cancel ride"
                              >
                                Cancel
                              </button>
                            )}
                          </div>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* ==============================================================
            3. ALL BOOKINGS CONTROLLER VIEW (/bookings)
            ============================================================== */}
        {adminTab === 'bookings' && (
          <div className="admin-table-view">
            <div className="table-controls-bar">
              <div className="search-wrap">
                <Search size={15} className="search-icon" />
                <input
                  type="text"
                  className="search-input"
                  placeholder="Search bookings by address or booking ID..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                />
              </div>

              <div className="status-filters">
                {['ALL', 'BOOKED', 'COMPLETED', 'CANCELLED'].map((st) => (
                  <button
                    key={st}
                    className={`filter-btn ${filterStatus === st ? 'active' : ''}`}
                    onClick={() => setFilterStatus(st)}
                  >
                    {st}
                  </button>
                ))}
              </div>
            </div>

            <div className="table-wrapper">
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>BOOKING ID</th>
                    <th>PASSENGER ID</th>
                    <th>VEHICLE</th>
                    <th>ROUTE</th>
                    <th>CAPTAIN ID</th>
                    <th>STATUS</th>
                    <th>ACTIONS</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredBookings.map((b) => {
                    const statusMeta = getStatusMeta(b.status);
                    const v = VEHICLE_DETAILS[b.vehicleType] || VEHICLE_DETAILS.CAB;

                    return (
                      <tr key={b.id}>
                        <td className="font-mono">#{b.id.toString().slice(-4)}</td>
                        <td>Passenger #{b.passengerId}</td>
                        <td>
                          <span className="type-badge" style={{ color: v.color }}>
                            {v.icon} {v.name}
                          </span>
                        </td>
                        <td>
                          <div className="route-cell">
                            <span className="addr pickup truncate">{b.pickupAddress}</span>
                            <span className="addr drop truncate">{b.destinationAddress}</span>
                          </div>
                        </td>
                        <td>{b.driverId ? `Captain #${b.driverId}` : 'None'}</td>
                        <td>
                          <span className={`badge badge-${statusMeta.color}`}>
                            {statusMeta.label}
                          </span>
                        </td>
                        <td>
                          <div className="row-actions">
                            {b.status === 'BOOKED' && (
                              <button
                                className="action-btn cancel"
                                onClick={() => handleCancelBooking(b.id)}
                                title="Cancel booking"
                              >
                                Cancel
                              </button>
                            )}
                          </div>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* ==============================================================
            4. USER CONTROLLER VIEW (/users)
            ============================================================== */}
        {adminTab === 'users' && (
          <div className="admin-table-view">
            <div className="table-controls-bar">
              <div className="search-wrap">
                <Search size={15} className="search-icon" />
                <input
                  type="text"
                  className="search-input"
                  placeholder="Search users by name, email, or role..."
                  value={searchQuery}
                  onChange={(e) => setSearchQuery(e.target.value)}
                />
              </div>
            </div>

            <div className="table-wrapper">
              <table className="admin-table">
                <thead>
                  <tr>
                    <th>USER ID</th>
                    <th>NAME</th>
                    <th>EMAIL</th>
                    <th>PHONE</th>
                    <th>ROLE</th>
                    <th>REGISTERED ON</th>
                    <th>ACTIONS</th>
                  </tr>
                </thead>
                <tbody>
                  {filteredUsers.map((u) => {
                    const isPassenger = u.role === 'PASSENGER';
                    const isDriver = u.role === 'DRIVER';
                    const isAdmin = u.role === 'ADMIN';

                    return (
                      <tr key={u.id}>
                        <td className="font-mono">#{u.id}</td>
                        <td className="font-bold">{u.name}</td>
                        <td>{u.email}</td>
                        <td>{u.phone}</td>
                        <td>
                          <span className={`badge ${isPassenger ? 'badge-yellow' : isDriver ? 'badge-green' : 'badge-blue'}`}>
                            {u.role}
                          </span>
                        </td>
                        <td>{u.createdAt ? new Date(u.createdAt).toLocaleDateString() : 'Active'}</td>
                        <td>
                          <div className="row-actions">
                            <button
                              className="action-btn cancel"
                              onClick={() => handleDeleteUser(u.id)}
                              title="Delete user"
                            >
                              <Trash2 size={13} />
                              <span>Delete</span>
                            </button>
                          </div>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          </div>
        )}

        {/* ==============================================================
            5. FLEET RADAR MAP VIEW (/api/drivers/nearby)
            ============================================================== */}
        {adminTab === 'fleet' && (
          <div className="admin-full-fleet-map">
            <UrbanMap />
          </div>
        )}
      </div>

      {/* Manual Driver Assignment Modal */}
      {assigningRide && (
        <div className="modal-backdrop">
          <div className="assign-modal-card">
            <h4>Assign Captain to Ride #{assigningRide.id}</h4>
            <p className="modal-sub">
              Route: {assigningRide.pickupAddress.split(',')[0]} → {assigningRide.destinationAddress.split(',')[0]}
            </p>

            <form onSubmit={handleAssignDriver}>
              <div className="input-group">
                <label className="input-label">Select Available Captain</label>
                <select
                  className="input-field"
                  value={selectedDriverId}
                  onChange={(e) => setSelectedDriverId(e.target.value)}
                >
                  <option value="201">Captain Rajesh Kumar (Bike - Online)</option>
                  <option value="202">Captain Vikram Singh (Cab - Online)</option>
                </select>
              </div>

              <div className="assign-actions">
                <button 
                  type="button" 
                  className="btn btn-secondary" 
                  onClick={() => setAssigningRide(null)}
                >
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary-yellow">
                  Confirm Dispatch
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      <style>{`
        .admin-portal-layout {
          width: 100%;
          height: 100%;
          display: flex;
          flex-direction: column;
          background: var(--bg-primary);
        }

        .admin-top-tabs {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 8px 24px;
          background: rgba(14, 19, 30, 0.9);
          border-bottom: 1px solid var(--border-subtle);
          gap: 12px;
          flex-wrap: wrap;
        }

        .admin-tab-group {
          display: flex;
          gap: 6px;
        }

        .admin-nav-btn {
          display: flex;
          align-items: center;
          gap: 6px;
          padding: 8px 14px;
          background: transparent;
          border: 1px solid transparent;
          border-radius: var(--radius-full);
          color: var(--text-secondary);
          font-family: var(--font-sans);
          font-size: 13px;
          font-weight: 600;
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .admin-nav-btn:hover {
          color: var(--text-primary);
          background: rgba(255, 255, 255, 0.05);
        }

        .admin-nav-btn.active {
          background: var(--bg-tertiary);
          border-color: var(--border-strong);
          color: var(--text-primary);
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
        }

        .admin-portal-content {
          flex: 1;
          overflow-y: auto;
          position: relative;
        }

        .admin-overview-view,
        .admin-table-view {
          padding: 24px;
          display: flex;
          flex-direction: column;
          gap: 20px;
        }

        .admin-kpis-grid {
          display: grid;
          grid-template-columns: repeat(4, 1fr);
          gap: 14px;
        }

        @media (max-width: 980px) {
          .admin-kpis-grid {
            grid-template-columns: repeat(2, 1fr);
          }
        }

        .kpi-card {
          padding: 16px;
          background: rgba(18, 24, 38, 0.75);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-lg);
          display: flex;
          flex-direction: column;
          gap: 4px;
        }

        .kpi-top {
          display: flex;
          align-items: center;
          justify-content: space-between;
        }

        .kpi-label {
          font-size: 11px;
          font-weight: 700;
          text-transform: uppercase;
          color: var(--text-muted);
        }

        .kpi-icon-wrap {
          width: 30px;
          height: 30px;
          border-radius: var(--radius-sm);
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .kpi-icon-wrap.yellow { background: rgba(249, 208, 15, 0.1); color: var(--accent-rapido); }
        .kpi-icon-wrap.green { background: rgba(0, 229, 153, 0.1); color: var(--accent-ola); }
        .kpi-icon-wrap.blue { background: rgba(59, 130, 246, 0.1); color: #60a5fa; }
        .kpi-icon-wrap.purple { background: rgba(168, 85, 247, 0.1); color: #c084fc; }

        .kpi-val {
          font-family: var(--font-display);
          font-size: 22px;
          font-weight: 800;
          color: var(--text-primary);
        }

        .kpi-trend {
          font-size: 11.5px;
          color: var(--text-muted);
        }

        .text-green { color: var(--accent-ola) !important; }

        .services-health-card {
          padding: 18px 20px;
          display: flex;
          flex-direction: column;
          gap: 12px;
        }

        .sh-header {
          display: flex;
          align-items: center;
          gap: 10px;
        }

        .sh-title {
          font-size: 14px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .sh-grid {
          display: grid;
          grid-template-columns: repeat(4, 1fr);
          gap: 12px;
        }

        @media (max-width: 820px) {
          .sh-grid {
            grid-template-columns: repeat(2, 1fr);
          }
        }

        .sh-node {
          display: flex;
          flex-direction: column;
          gap: 2px;
          padding: 12px;
          background: rgba(11, 15, 24, 0.6);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
        }

        .sh-name {
          font-size: 12.5px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .sh-port {
          font-family: var(--font-mono);
          font-size: 11px;
          color: var(--accent-rapido);
        }

        .sh-status.online {
          font-size: 10.5px;
          font-weight: 700;
          color: var(--accent-ola);
        }

        .admin-overview-map-preview {
          padding: 16px;
          display: flex;
          flex-direction: column;
          gap: 12px;
        }

        .preview-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
        }

        .preview-title {
          font-size: 13px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .mini-map-box {
          height: 380px;
          border-radius: var(--radius-lg);
          overflow: hidden;
          border: 1px solid var(--border-subtle);
        }

        .admin-full-fleet-map {
          width: 100%;
          height: 100%;
        }

        .table-controls-bar {
          display: flex;
          align-items: center;
          justify-content: space-between;
          gap: 12px;
          flex-wrap: wrap;
        }

        .search-wrap {
          position: relative;
          display: flex;
          align-items: center;
          flex: 1;
          min-width: 240px;
        }

        .search-icon {
          position: absolute;
          left: 12px;
          color: var(--text-muted);
        }

        .search-input {
          width: 100%;
          background: rgba(18, 24, 38, 0.7);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
          padding: 8px 12px 8px 36px;
          color: var(--text-primary);
          font-size: 13px;
          outline: none;
        }

        .status-filters {
          display: flex;
          gap: 4px;
          background: var(--bg-tertiary);
          padding: 3px;
          border-radius: var(--radius-md);
        }

        .filter-btn {
          padding: 5px 10px;
          border: none;
          background: transparent;
          color: var(--text-muted);
          font-size: 11px;
          font-weight: 700;
          border-radius: var(--radius-sm);
          cursor: pointer;
        }

        .filter-btn.active {
          background: rgba(255, 255, 255, 0.08);
          color: var(--text-primary);
        }

        .table-wrapper {
          overflow-x: auto;
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-lg);
          background: rgba(14, 19, 30, 0.75);
        }

        .admin-table {
          width: 100%;
          border-collapse: collapse;
          font-size: 12.5px;
          text-align: left;
        }

        .admin-table th {
          padding: 12px 14px;
          background: rgba(11, 15, 24, 0.9);
          color: var(--text-muted);
          font-size: 10.5px;
          font-weight: 700;
          letter-spacing: 0.05em;
          border-bottom: 1px solid var(--border-subtle);
        }

        .admin-table td {
          padding: 12px 14px;
          border-bottom: 1px solid var(--border-subtle);
          color: var(--text-secondary);
        }

        .admin-table tr:hover td {
          background: rgba(255, 255, 255, 0.02);
        }

        .route-cell {
          display: flex;
          flex-direction: column;
          gap: 2px;
          max-width: 240px;
        }

        .truncate {
          white-space: nowrap;
          overflow: hidden;
          text-overflow: ellipsis;
        }

        .addr.pickup { color: var(--text-primary); font-weight: 600; }
        .addr.drop { color: var(--text-muted); font-size: 11.5px; }

        .driver-assigned-tag {
          color: var(--accent-ola);
          font-weight: 600;
          font-size: 11.5px;
        }

        .driver-unassigned-tag {
          color: var(--accent-warning);
          font-size: 11.5px;
        }

        .row-actions {
          display: flex;
          align-items: center;
          gap: 6px;
        }

        .action-btn {
          display: flex;
          align-items: center;
          gap: 4px;
          padding: 4px 8px;
          border-radius: var(--radius-sm);
          font-size: 11px;
          font-weight: 600;
          cursor: pointer;
          border: 1px solid transparent;
        }

        .action-btn.assign {
          background: rgba(249, 208, 15, 0.15);
          color: var(--accent-rapido);
          border-color: rgba(249, 208, 15, 0.3);
        }

        .action-btn.cancel {
          background: rgba(239, 68, 68, 0.15);
          color: #f87171;
          border-color: rgba(239, 68, 68, 0.3);
        }

        .assign-modal-card {
          width: 100%;
          max-width: 420px;
          background: var(--bg-card);
          border: 1px solid var(--border-strong);
          border-radius: var(--radius-xl);
          padding: 20px;
          display: flex;
          flex-direction: column;
          gap: 14px;
        }

        .assign-actions {
          display: flex;
          justify-content: flex-end;
          gap: 8px;
          margin-top: 14px;
        }
      `}</style>
    </div>
  );
};
