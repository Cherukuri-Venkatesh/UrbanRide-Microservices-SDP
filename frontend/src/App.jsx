import React from 'react';
import { AuthProvider, useAuth } from './context/AuthContext';
import { UIProvider, useUI } from './context/UIContext';
import { RideProvider } from './context/RideContext';
import { Navbar } from './components/common/Navbar';
import { ToastContainer } from './components/common/Toast';
import { BackendModal } from './components/common/BackendModal';
import { AuthModal } from './components/common/AuthModal';
import { RideRatingModal } from './components/passenger/RideRatingModal';
import { PassengerDashboard } from './components/passenger/PassengerDashboard';
import { DriverDashboard } from './components/driver/DriverDashboard';
import { AdminDashboard } from './components/admin/AdminDashboard';
import { 
  User, 
  Bike, 
  ShieldCheck, 
  ArrowRight, 
  Zap, 
  Compass, 
  Car,
  Activity
} from 'lucide-react';

function AppContent() {
  const { currentUser, isPassenger, isDriver, isAdmin, switchDemoRole } = useAuth();
  const { setShowAuthModal, setAuthMode } = useUI();

  return (
    <div className="urbanride-app">
      {/* Top Navigation */}
      <Navbar />

      {/* Main Viewport: Routes directly to dedicated dashboard based on role */}
      <main className="main-viewport">
        {currentUser ? (
          <>
            {isPassenger && <PassengerDashboard />}
            {isDriver && <DriverDashboard />}
            {isAdmin && <AdminDashboard />}
          </>
        ) : (
          /* ROLE-BASED PORTAL GATEWAY LANDING */
          <div className="role-gateway-landing">
            <div className="gateway-hero">
              <div className="gateway-badge">
                <Zap size={14} className="text-yellow" />
                <span>Microservices Architecture • Port 8000</span>
              </div>
              <h1 className="gateway-headline">
                Urban<span className="text-yellow">Ride</span> Orchestration System
              </h1>
              <p className="gateway-subhead">
                Select your role to access your dedicated operational dashboard. Each dashboard connects to its respective microservice controllers.
              </p>
            </div>

            {/* 3 Dedicated Role Cards */}
            <div className="role-selection-grid">
              {/* Passenger Card */}
              <div 
                className="role-launch-card passenger"
                onClick={() => switchDemoRole('PASSENGER')}
              >
                <div className="role-card-top">
                  <div className="role-icon-box yellow">
                    <User size={24} />
                  </div>
                  <span className="role-badge">USER SERVICE (8001)</span>
                </div>
                <h3 className="role-card-title">Passenger Portal</h3>
                <p className="role-card-desc">
                  Book rides with instant fare quotes across Bike, Auto, Cab, and Cab Premium. Real-time GPS tracking and booking history.
                </p>
                <div className="role-card-cta yellow">
                  <span>Enter Passenger Dashboard</span>
                  <ArrowRight size={16} />
                </div>
              </div>

              {/* Driver Card */}
              <div 
                className="role-launch-card driver"
                onClick={() => switchDemoRole('DRIVER')}
              >
                <div className="role-card-top">
                  <div className="role-icon-box green">
                    <Bike size={24} />
                  </div>
                  <span className="role-badge">DRIVER SERVICE (8003)</span>
                </div>
                <h3 className="role-card-title">Driver Partner Portal</h3>
                <p className="role-card-desc">
                  Manage duty availability, accept/reject dispatches, view vehicle garage fleet, and execute trips with OTP verification.
                </p>
                <div className="role-card-cta green">
                  <span>Enter Driver Dashboard</span>
                  <ArrowRight size={16} />
                </div>
              </div>

              {/* Admin Card */}
              <div 
                className="role-launch-card admin"
                onClick={() => switchDemoRole('ADMIN')}
              >
                <div className="role-card-top">
                  <div className="role-icon-box blue">
                    <ShieldCheck size={24} />
                  </div>
                  <span className="role-badge">RIDE &amp; FLEET (8002)</span>
                </div>
                <h3 className="role-card-title">Admin Operations Hub</h3>
                <p className="role-card-desc">
                  Fleet command telemetry, manual ride-to-driver dispatch assignments, booking registry, and user role management.
                </p>
                <div className="role-card-cta blue">
                  <span>Enter Admin Dashboard</span>
                  <ArrowRight size={16} />
                </div>
              </div>
            </div>

            {/* Custom Sign In / Sign Up Trigger */}
            <div className="gateway-auth-row">
              <span className="auth-hint">Already have custom credentials?</span>
              <button 
                className="btn btn-secondary"
                onClick={() => {
                  setAuthMode('login');
                  setShowAuthModal(true);
                }}
              >
                Sign In with Credentials
              </button>
            </div>
          </div>
        )}
      </main>

      {/* Global Modals & Overlays */}
      <BackendModal />
      <AuthModal />
      <RideRatingModal />
      <ToastContainer />

      <style>{`
        .urbanride-app {
          width: 100vw;
          height: 100vh;
          display: flex;
          flex-direction: column;
          background: var(--bg-primary);
          overflow: hidden;
        }

        .main-viewport {
          flex: 1;
          position: relative;
          display: flex;
          overflow: hidden;
        }

        .role-gateway-landing {
          width: 100%;
          height: 100%;
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          padding: 40px 24px;
          overflow-y: auto;
          gap: 32px;
          background: radial-gradient(circle at 50% 20%, rgba(249, 208, 15, 0.04) 0%, transparent 60%);
        }

        .gateway-hero {
          text-align: center;
          max-width: 680px;
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 12px;
        }

        .gateway-badge {
          display: inline-flex;
          align-items: center;
          gap: 6px;
          padding: 4px 12px;
          background: rgba(249, 208, 15, 0.1);
          border: 1px solid rgba(249, 208, 15, 0.3);
          border-radius: var(--radius-full);
          font-size: 11.5px;
          font-weight: 700;
          color: var(--accent-rapido);
          text-transform: uppercase;
        }

        .gateway-headline {
          font-size: 38px;
          font-weight: 900;
          letter-spacing: -0.03em;
          color: var(--text-primary);
          line-height: 1.15;
        }

        .gateway-subhead {
          font-size: 15px;
          color: var(--text-secondary);
          line-height: 1.6;
        }

        .text-yellow {
          color: var(--accent-rapido);
        }

        .role-selection-grid {
          display: grid;
          grid-template-columns: repeat(3, 1fr);
          gap: 20px;
          width: 100%;
          max-width: 1080px;
        }

        @media (max-width: 860px) {
          .role-selection-grid {
            grid-template-columns: 1fr;
          }
        }

        .role-launch-card {
          background: rgba(18, 24, 38, 0.75);
          backdrop-filter: blur(16px);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-xl);
          padding: 24px;
          display: flex;
          flex-direction: column;
          gap: 14px;
          cursor: pointer;
          transition: all var(--trans-smooth);
        }

        .role-launch-card:hover {
          transform: translateY(-4px);
          border-color: var(--border-strong);
          background: rgba(26, 35, 54, 0.9);
          box-shadow: var(--shadow-lg);
        }

        .role-launch-card.passenger:hover {
          border-color: var(--accent-rapido);
          box-shadow: 0 12px 30px var(--accent-rapido-glow);
        }

        .role-launch-card.driver:hover {
          border-color: var(--accent-ola);
          box-shadow: 0 12px 30px var(--accent-ola-glow);
        }

        .role-launch-card.admin:hover {
          border-color: var(--accent-uber);
          box-shadow: 0 12px 30px rgba(59, 130, 246, 0.3);
        }

        .role-card-top {
          display: flex;
          align-items: center;
          justify-content: space-between;
        }

        .role-icon-box {
          width: 48px;
          height: 48px;
          border-radius: var(--radius-md);
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .role-icon-box.yellow { background: rgba(249, 208, 15, 0.15); color: var(--accent-rapido); }
        .role-icon-box.green { background: rgba(0, 229, 153, 0.15); color: var(--accent-ola); }
        .role-icon-box.blue { background: rgba(59, 130, 246, 0.15); color: #60a5fa; }

        .role-badge {
          font-family: var(--font-mono);
          font-size: 10px;
          font-weight: 700;
          color: var(--text-muted);
          background: rgba(255, 255, 255, 0.05);
          padding: 3px 8px;
          border-radius: var(--radius-sm);
        }

        .role-card-title {
          font-size: 19px;
          font-weight: 800;
          color: var(--text-primary);
        }

        .role-card-desc {
          font-size: 13px;
          color: var(--text-secondary);
          line-height: 1.5;
          flex: 1;
        }

        .role-card-cta {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding-top: 12px;
          border-top: 1px solid var(--border-subtle);
          font-size: 13px;
          font-weight: 700;
        }

        .role-card-cta.yellow { color: var(--accent-rapido); }
        .role-card-cta.green { color: var(--accent-ola); }
        .role-card-cta.blue { color: #60a5fa; }

        .gateway-auth-row {
          display: flex;
          align-items: center;
          gap: 14px;
        }

        .auth-hint {
          font-size: 13px;
          color: var(--text-muted);
        }
      `}</style>
    </div>
  );
}

export default function App() {
  return (
    <UIProvider>
      <AuthProvider>
        <RideProvider>
          <AppContent />
        </RideProvider>
      </AuthProvider>
    </UIProvider>
  );
}
