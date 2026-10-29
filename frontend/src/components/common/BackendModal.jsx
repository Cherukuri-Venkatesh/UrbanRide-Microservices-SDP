import React, { useState } from 'react';
import { useUI } from '../../context/UIContext';
import { 
  Server, 
  CheckCircle2, 
  XCircle, 
  RefreshCw, 
  X, 
  Network, 
  Layers, 
  ExternalLink,
  ShieldAlert
} from 'lucide-react';

export const BackendModal = () => {
  const { 
    showBackendModal, 
    setShowBackendModal, 
    gatewayOnline, 
    checkingGateway, 
    pingGateway,
    apiUrl,
    updateApiUrl,
    forceMock,
    updateForceMock,
    addToast
  } = useUI();

  const [inputUrl, setInputUrl] = useState(apiUrl);
  const [pinging, setPinging] = useState(false);

  if (!showBackendModal) return null;

  const handlePing = async () => {
    setPinging(true);
    const ok = await pingGateway();
    setPinging(false);
    if (ok) {
      addToast('Successfully connected to API Gateway (port 8000)!', 'success');
    } else {
      addToast('Gateway is currently unreachable. Operating in Local Sync mode.', 'info');
    }
  };

  const handleSave = () => {
    updateApiUrl(inputUrl);
    addToast('Updated API Gateway URL', 'success');
    setShowBackendModal(false);
  };

  return (
    <div className="modal-backdrop">
      <div className="modal-card">
        {/* Header */}
        <div className="modal-header">
          <div className="modal-title-group">
            <div className="modal-icon-badge">
              <Server size={18} />
            </div>
            <div>
              <h3 className="modal-title">Microservices Gateway Health</h3>
              <p className="modal-subtitle">UrbanRide Distributed Architecture</p>
            </div>
          </div>
          <button className="modal-close-btn" onClick={() => setShowBackendModal(false)}>
            <X size={18} />
          </button>
        </div>

        {/* Status Banner */}
        <div className={`status-banner ${gatewayOnline ? 'online' : 'demo'}`}>
          <div className="banner-icon">
            {gatewayOnline ? <CheckCircle2 size={24} /> : <Network size={24} />}
          </div>
          <div className="banner-info">
            <h4 className="banner-heading">
              {gatewayOnline ? 'Spring Cloud API Gateway Online' : 'Local Sync (Simulated Microservices)'}
            </h4>
            <p className="banner-desc">
              {gatewayOnline 
                ? 'Frontend is communicating with live Spring Boot services on port 8000.'
                : 'Backend is currently offline or booting. The frontend is operating with in-browser reactive state sync so all features work flawlessly.'}
            </p>
          </div>
          <button 
            className="btn btn-secondary ping-btn" 
            onClick={handlePing}
            disabled={pinging || checkingGateway}
          >
            <RefreshCw size={14} className={pinging || checkingGateway ? 'animate-spin' : ''} />
            Ping
          </button>
        </div>

        {/* Microservices Routing Topology */}
        <div className="routes-section">
          <span className="section-label">Dispatched Microservice Routes</span>
          <div className="routes-list">
            <div className="route-item">
              <div className="route-meta">
                <span className="route-path">/users/** &amp; /bookings/**</span>
                <span className="route-service">UserService</span>
              </div>
              <span className="route-port">Port 8001</span>
            </div>

            <div className="route-item">
              <div className="route-meta">
                <span className="route-path">/ride/**</span>
                <span className="route-service">RideService</span>
              </div>
              <span className="route-port">Port 8002</span>
            </div>

            <div className="route-item">
              <div className="route-meta">
                <span className="route-path">/api/drivers/**</span>
                <span className="route-service">DriverService</span>
              </div>
              <span className="route-port">Port 8003</span>
            </div>

            <div className="route-item">
              <div className="route-meta">
                <span className="route-path">/eureka/**</span>
                <span className="route-service">Eureka Discovery</span>
              </div>
              <span className="route-port">Port 8761</span>
            </div>
          </div>
        </div>

        {/* Configuration Field */}
        <div className="config-section">
          <div className="input-group">
            <label className="input-label">API Gateway Base URL</label>
            <input 
              type="text" 
              className="input-field"
              value={inputUrl}
              onChange={(e) => setInputUrl(e.target.value)}
              placeholder="http://localhost:8000"
            />
          </div>

          <label className="mock-toggle">
            <input 
              type="checkbox" 
              checked={forceMock}
              onChange={(e) => updateForceMock(e.target.checked)}
            />
            <span className="mock-toggle-text">Force In-Memory Mock Mode (Ignore live backend)</span>
          </label>
        </div>

        {/* Actions */}
        <div className="modal-actions">
          <button className="btn btn-secondary" onClick={() => setShowBackendModal(false)}>
            Close
          </button>
          <button className="btn btn-primary-yellow" onClick={handleSave}>
            Save Configuration
          </button>
        </div>
      </div>

      <style>{`
        .modal-backdrop {
          position: fixed;
          inset: 0;
          background: rgba(5, 7, 12, 0.82);
          backdrop-filter: blur(12px);
          -webkit-backdrop-filter: blur(12px);
          display: flex;
          align-items: center;
          justify-content: center;
          z-index: 10000;
          padding: 20px;
        }

        .modal-card {
          width: 100%;
          max-width: 520px;
          background: var(--bg-card);
          border: 1px solid var(--border-strong);
          border-radius: var(--radius-xl);
          box-shadow: var(--shadow-lg);
          overflow: hidden;
          animation: modal-enter 0.25s cubic-bezier(0.16, 1, 0.3, 1);
        }

        .modal-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 20px 24px;
          border-bottom: 1px solid var(--border-subtle);
        }

        .modal-title-group {
          display: flex;
          align-items: center;
          gap: 12px;
        }

        .modal-icon-badge {
          width: 36px;
          height: 36px;
          border-radius: var(--radius-md);
          background: var(--bg-tertiary);
          border: 1px solid var(--border-subtle);
          display: flex;
          align-items: center;
          justify-content: center;
          color: var(--accent-rapido);
        }

        .modal-title {
          font-size: 17px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .modal-subtitle {
          font-size: 12px;
          color: var(--text-muted);
        }

        .modal-close-btn {
          background: transparent;
          border: none;
          color: var(--text-muted);
          cursor: pointer;
          padding: 4px;
          border-radius: var(--radius-sm);
        }

        .modal-close-btn:hover {
          color: var(--text-primary);
        }

        .status-banner {
          margin: 20px 24px 16px;
          padding: 16px;
          border-radius: var(--radius-lg);
          display: flex;
          align-items: center;
          gap: 14px;
        }

        .status-banner.online {
          background: rgba(0, 229, 153, 0.1);
          border: 1px solid rgba(0, 229, 153, 0.3);
          color: var(--accent-ola);
        }

        .status-banner.demo {
          background: rgba(249, 208, 15, 0.1);
          border: 1px solid rgba(249, 208, 15, 0.3);
          color: var(--accent-rapido);
        }

        .banner-icon {
          display: flex;
          align-items: center;
        }

        .banner-info {
          flex: 1;
        }

        .banner-heading {
          font-size: 14px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .banner-desc {
          font-size: 12px;
          color: var(--text-secondary);
          margin-top: 2px;
          line-height: 1.4;
        }

        .ping-btn {
          padding: 8px 14px;
          font-size: 12px;
        }

        .routes-section {
          padding: 0 24px 16px;
        }

        .section-label {
          font-size: 11px;
          font-weight: 700;
          text-transform: uppercase;
          letter-spacing: 0.05em;
          color: var(--text-muted);
          display: block;
          margin-bottom: 8px;
        }

        .routes-list {
          display: flex;
          flex-direction: column;
          gap: 6px;
        }

        .route-item {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 8px 12px;
          background: rgba(255, 255, 255, 0.03);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
          font-size: 13px;
        }

        .route-path {
          font-family: var(--font-mono);
          color: var(--text-primary);
          font-size: 12px;
        }

        .route-service {
          color: var(--text-muted);
          font-size: 11px;
          margin-left: 8px;
        }

        .route-port {
          font-family: var(--font-mono);
          font-size: 11px;
          color: var(--accent-rapido);
          background: rgba(249, 208, 15, 0.1);
          padding: 2px 8px;
          border-radius: var(--radius-sm);
        }

        .config-section {
          padding: 0 24px 20px;
          display: flex;
          flex-direction: column;
          gap: 12px;
        }

        .mock-toggle {
          display: flex;
          align-items: center;
          gap: 10px;
          cursor: pointer;
        }

        .mock-toggle input {
          width: 16px;
          height: 16px;
          accent-color: var(--accent-rapido);
        }

        .mock-toggle-text {
          font-size: 13px;
          color: var(--text-secondary);
        }

        .modal-actions {
          display: flex;
          align-items: center;
          justify-content: flex-end;
          gap: 12px;
          padding: 16px 24px;
          background: rgba(11, 15, 24, 0.6);
          border-top: 1px solid var(--border-subtle);
        }

        @keyframes modal-enter {
          from {
            transform: scale(0.95);
            opacity: 0;
          }
          to {
            transform: scale(1);
            opacity: 1;
          }
        }
      `}</style>
    </div>
  );
};
