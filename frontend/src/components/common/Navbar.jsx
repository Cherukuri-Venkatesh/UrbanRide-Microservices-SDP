import React from 'react';
import { useAuth } from '../../context/AuthContext';
import { useUI } from '../../context/UIContext';
import { 
  Zap, 
  ShieldCheck, 
  Activity, 
  User, 
  LogOut, 
  Sliders, 
  Car, 
  Bike,
  ChevronDown,
  Compass
} from 'lucide-react';

export const Navbar = () => {
  const { currentUser, isPassenger, isDriver, isAdmin, switchDemoRole, logout } = useAuth();
  const { gatewayOnline, checkingGateway, setShowBackendModal, setShowAuthModal, setAuthMode } = useUI();

  return (
    <header className="navbar-container">
      {/* Brand Identity & Active Portal Title */}
      <div className="brand-group">
        <div className="brand-logo-icon">
          <Zap size={22} className="logo-bolt" />
        </div>
        <div className="brand-text">
          <span className="brand-title">Urban<span className="brand-accent">Ride</span></span>
          <span className="brand-tagline">
            {isPassenger ? 'Passenger Dashboard' : isDriver ? 'Captain Dashboard' : isAdmin ? 'Admin Operations Command' : 'Mobility Gateway'}
          </span>
        </div>
      </div>

      {/* Role Navigation Switcher (Direct Dashboard Navigator) */}
      {currentUser && (
        <div className="role-switcher-container">
          <span className="switcher-label">Navigate Dashboard:</span>
          <button
            className={`role-tab ${isPassenger ? 'active passenger' : ''}`}
            onClick={() => switchDemoRole('PASSENGER')}
            title="Navigate to Passenger Dashboard"
          >
            <User size={14} />
            <span>Passenger</span>
          </button>

          <button
            className={`role-tab ${isDriver ? 'active driver' : ''}`}
            onClick={() => switchDemoRole('DRIVER')}
            title="Navigate to Driver Dashboard"
          >
            <Bike size={14} />
            <span>Driver</span>
          </button>

          <button
            className={`role-tab ${isAdmin ? 'active admin' : ''}`}
            onClick={() => switchDemoRole('ADMIN')}
            title="Navigate to Admin Dashboard"
          >
            <ShieldCheck size={14} />
            <span>Admin</span>
          </button>
        </div>
      )}

      {/* Backend Status & Profile Actions */}
      <div className="nav-actions">
        {/* Gateway Health Indicator */}
        <button 
          className={`gateway-pill ${gatewayOnline ? 'online' : 'demo'}`}
          onClick={() => setShowBackendModal(true)}
          title="Click to check or configure API Gateway endpoints (Port 8000)"
        >
          <span className={`status-dot ${checkingGateway ? 'checking' : ''}`} />
          <span className="gateway-label">
            {checkingGateway ? 'Checking...' : gatewayOnline ? 'Gateway: 8000' : 'Local Sync'}
          </span>
          <Sliders size={13} className="gateway-settings-icon" />
        </button>

        {/* User Profile or Login */}
        {currentUser ? (
          <div className="profile-badge-group">
            <div className="profile-chip">
              <div className="avatar-circle">
                {currentUser.name ? currentUser.name.charAt(0).toUpperCase() : 'U'}
              </div>
              <div className="profile-meta">
                <span className="user-name">{currentUser.name || 'User'}</span>
                <span className="user-role-label">{currentUser.role}</span>
              </div>
            </div>
            <button
              className="logout-btn"
              onClick={logout}
              title="Logout session"
            >
              <LogOut size={16} />
            </button>
          </div>
        ) : (
          <div className="auth-btn-group">
            <button
              className="btn btn-ghost"
              onClick={() => {
                setAuthMode('login');
                setShowAuthModal(true);
              }}
            >
              Log In
            </button>
            <button
              className="btn btn-primary-yellow"
              onClick={() => {
                setAuthMode('register');
                setShowAuthModal(true);
              }}
            >
              Sign Up
            </button>
          </div>
        )}
      </div>

      <style>{`
        .navbar-container {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 12px 24px;
          background: rgba(11, 15, 24, 0.92);
          backdrop-filter: blur(20px);
          -webkit-backdrop-filter: blur(20px);
          border-bottom: 1px solid var(--border-subtle);
          position: sticky;
          top: 0;
          z-index: 1000;
          gap: 16px;
        }

        .brand-group {
          display: flex;
          align-items: center;
          gap: 12px;
        }

        .brand-logo-icon {
          width: 38px;
          height: 38px;
          border-radius: var(--radius-md);
          background: linear-gradient(135deg, var(--accent-rapido) 0%, #ff8800 100%);
          display: flex;
          align-items: center;
          justify-content: center;
          color: #090c12;
          box-shadow: 0 4px 14px var(--accent-rapido-glow);
        }

        .logo-bolt {
          fill: #090c12;
        }

        .brand-title {
          font-family: var(--font-display);
          font-weight: 800;
          font-size: 20px;
          color: var(--text-primary);
          display: block;
          line-height: 1.1;
          letter-spacing: -0.03em;
        }

        .brand-accent {
          color: var(--accent-rapido);
        }

        .brand-tagline {
          font-size: 11px;
          font-weight: 700;
          letter-spacing: 0.05em;
          text-transform: uppercase;
          color: var(--accent-ola);
          display: block;
        }

        .role-switcher-container {
          display: flex;
          align-items: center;
          background: rgba(18, 24, 38, 0.7);
          padding: 4px 8px;
          border-radius: var(--radius-full);
          border: 1px solid var(--border-subtle);
          gap: 6px;
        }

        .switcher-label {
          font-size: 11px;
          font-weight: 700;
          color: var(--text-muted);
          margin-right: 4px;
        }

        .role-tab {
          display: flex;
          align-items: center;
          gap: 6px;
          padding: 6px 14px;
          border-radius: var(--radius-full);
          background: transparent;
          border: none;
          color: var(--text-secondary);
          font-family: var(--font-sans);
          font-size: 12.5px;
          font-weight: 600;
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .role-tab:hover {
          color: var(--text-primary);
        }

        .role-tab.active.passenger {
          background: var(--accent-rapido);
          color: #090c12;
          box-shadow: 0 2px 10px var(--accent-rapido-glow);
        }

        .role-tab.active.driver {
          background: var(--accent-ola);
          color: #090c12;
          box-shadow: 0 2px 10px var(--accent-ola-glow);
        }

        .role-tab.active.admin {
          background: var(--accent-uber);
          color: #ffffff;
          box-shadow: 0 2px 10px rgba(59, 130, 246, 0.35);
        }

        .nav-actions {
          display: flex;
          align-items: center;
          gap: 12px;
        }

        .gateway-pill {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 6px 12px;
          border-radius: var(--radius-full);
          background: var(--bg-tertiary);
          border: 1px solid var(--border-subtle);
          color: var(--text-secondary);
          font-size: 12px;
          font-weight: 600;
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .gateway-pill:hover {
          border-color: var(--border-strong);
          background: rgba(255, 255, 255, 0.08);
        }

        .gateway-pill.online .status-dot {
          background: var(--accent-ola);
          box-shadow: 0 0 8px var(--accent-ola);
        }

        .gateway-pill.demo .status-dot {
          background: var(--accent-warning);
          box-shadow: 0 0 8px var(--accent-warning);
        }

        .status-dot {
          width: 8px;
          height: 8px;
          border-radius: 50%;
        }

        .status-dot.checking {
          animation: pulse-glow 1s infinite;
        }

        .gateway-settings-icon {
          opacity: 0.6;
        }

        .profile-badge-group {
          display: flex;
          align-items: center;
          gap: 8px;
        }

        .profile-chip {
          display: flex;
          align-items: center;
          gap: 8px;
          padding: 4px 10px 4px 4px;
          background: rgba(255, 255, 255, 0.05);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-full);
        }

        .avatar-circle {
          width: 28px;
          height: 28px;
          border-radius: 50%;
          background: linear-gradient(135deg, #3b82f6, #8b5cf6);
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 12px;
          font-weight: 700;
          color: #fff;
        }

        .profile-meta {
          display: flex;
          flex-direction: column;
          line-height: 1.1;
        }

        .user-name {
          font-size: 13px;
          font-weight: 600;
          color: var(--text-primary);
        }

        .user-role-label {
          font-size: 10px;
          color: var(--accent-rapido);
          font-weight: 700;
        }

        .logout-btn {
          width: 34px;
          height: 34px;
          border-radius: var(--radius-md);
          background: var(--bg-tertiary);
          border: 1px solid var(--border-subtle);
          color: var(--text-secondary);
          display: flex;
          align-items: center;
          justify-content: center;
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .logout-btn:hover {
          color: var(--accent-danger);
          border-color: rgba(239, 68, 68, 0.4);
        }

        @media (max-width: 900px) {
          .navbar-container {
            padding: 10px 14px;
            flex-wrap: wrap;
          }
          .role-switcher-container {
            order: 3;
            width: 100%;
            justify-content: space-around;
          }
          .switcher-label {
            display: none;
          }
        }
      `}</style>
    </header>
  );
};
