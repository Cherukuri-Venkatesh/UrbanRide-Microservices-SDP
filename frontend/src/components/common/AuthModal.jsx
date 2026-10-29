import React, { useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import { useUI } from '../../context/UIContext';
import { 
  User, 
  Lock, 
  Mail, 
  Phone, 
  X, 
  Zap, 
  ArrowRight, 
  CheckCircle2,
  Bike,
  ShieldCheck
} from 'lucide-react';

export const AuthModal = () => {
  const { showAuthModal, setShowAuthModal, authMode, setAuthMode, addToast } = useUI();
  const { login, register, loading } = useAuth();

  const [formData, setFormData] = useState({
    name: '',
    email: '',
    phone: '',
    password: '',
    role: 'PASSENGER', // 'PASSENGER' | 'DRIVER' | 'ADMIN'
  });

  if (!showAuthModal) return null;

  const isLogin = authMode === 'login';

  const handleChange = (e) => {
    setFormData(prev => ({ ...prev, [e.target.name]: e.target.value }));
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    try {
      if (isLogin) {
        await login(formData.email, formData.password);
        addToast('Welcome back! Logged in successfully.', 'success');
      } else {
        await register(formData);
        addToast(`Registered successfully as ${formData.role}!`, 'success');
      }
      setShowAuthModal(false);
    } catch (err) {
      addToast(err.message || 'Authentication failed', 'error');
    }
  };

  // Quick fill demo credentials
  const fillPreset = (role) => {
    if (role === 'PASSENGER') {
      setFormData({
        name: 'Aarav Sharma',
        email: 'passenger@urbanride.com',
        phone: '+91 98765 43210',
        password: 'password123',
        role: 'PASSENGER',
      });
    } else if (role === 'DRIVER') {
      setFormData({
        name: 'Rajesh Kumar',
        email: 'driver@urbanride.com',
        phone: '+91 98123 45678',
        password: 'password123',
        role: 'DRIVER',
      });
    } else if (role === 'ADMIN') {
      setFormData({
        name: 'Central Dispatch Admin',
        email: 'admin@urbanride.com',
        phone: '+91 80000 90000',
        password: 'password123',
        role: 'ADMIN',
      });
    }
  };

  return (
    <div className="modal-backdrop">
      <div className="auth-card">
        {/* Header */}
        <div className="auth-header">
          <div className="auth-brand">
            <div className="auth-logo-badge">
              <Zap size={18} />
            </div>
            <div>
              <h3 className="auth-title">
                {isLogin ? 'Welcome Back' : 'Create UrbanRide Account'}
              </h3>
              <p className="auth-subtitle">
                {isLogin ? 'Sign in to access your ride & dispatch portal' : 'Join India\'s fastest urban mobility network'}
              </p>
            </div>
          </div>
          <button className="modal-close-btn" onClick={() => setShowAuthModal(false)}>
            <X size={18} />
          </button>
        </div>

        {/* Tab Switcher */}
        <div className="auth-tabs">
          <button
            className={`auth-tab ${isLogin ? 'active' : ''}`}
            onClick={() => setAuthMode('login')}
          >
            Sign In
          </button>
          <button
            className={`auth-tab ${!isLogin ? 'active' : ''}`}
            onClick={() => setAuthMode('register')}
          >
            Create Account
          </button>
        </div>

        {/* Form */}
        <form onSubmit={handleSubmit} className="auth-form">
          {!isLogin && (
            <>
              {/* Role Picker */}
              <div className="input-group">
                <label className="input-label">Select Your Role</label>
                <div className="role-options">
                  <label className={`role-option-card ${formData.role === 'PASSENGER' ? 'selected' : ''}`}>
                    <input 
                      type="radio" 
                      name="role" 
                      value="PASSENGER" 
                      checked={formData.role === 'PASSENGER'} 
                      onChange={handleChange}
                    />
                    <User size={16} />
                    <span>Passenger</span>
                  </label>

                  <label className={`role-option-card ${formData.role === 'DRIVER' ? 'selected' : ''}`}>
                    <input 
                      type="radio" 
                      name="role" 
                      value="DRIVER" 
                      checked={formData.role === 'DRIVER'} 
                      onChange={handleChange}
                    />
                    <Bike size={16} />
                    <span>Driver Captain</span>
                  </label>

                  <label className={`role-option-card ${formData.role === 'ADMIN' ? 'selected' : ''}`}>
                    <input 
                      type="radio" 
                      name="role" 
                      value="ADMIN" 
                      checked={formData.role === 'ADMIN'} 
                      onChange={handleChange}
                    />
                    <ShieldCheck size={16} />
                    <span>Admin</span>
                  </label>
                </div>
              </div>

              {/* Name */}
              <div className="input-group">
                <label className="input-label">Full Name</label>
                <div className="input-with-icon">
                  <User size={16} className="input-icon" />
                  <input
                    type="text"
                    name="name"
                    required
                    className="input-field"
                    placeholder="e.g. Aarav Sharma"
                    value={formData.name}
                    onChange={handleChange}
                  />
                </div>
              </div>

              {/* Phone */}
              <div className="input-group">
                <label className="input-label">Mobile Number</label>
                <div className="input-with-icon">
                  <Phone size={16} className="input-icon" />
                  <input
                    type="tel"
                    name="phone"
                    required
                    className="input-field"
                    placeholder="e.g. +91 98765 43210"
                    value={formData.phone}
                    onChange={handleChange}
                  />
                </div>
              </div>
            </>
          )}

          {/* Email */}
          <div className="input-group">
            <label className="input-label">Email Address</label>
            <div className="input-with-icon">
              <Mail size={16} className="input-icon" />
              <input
                type="email"
                name="email"
                required
                className="input-field"
                placeholder="name@example.com"
                value={formData.email}
                onChange={handleChange}
              />
            </div>
          </div>

          {/* Password */}
          <div className="input-group">
            <label className="input-label">Password</label>
            <div className="input-with-icon">
              <Lock size={16} className="input-icon" />
              <input
                type="password"
                name="password"
                required
                className="input-field"
                placeholder="••••••••"
                value={formData.password}
                onChange={handleChange}
              />
            </div>
          </div>

          {/* Submit */}
          <button
            type="submit"
            className="btn btn-primary-yellow btn-block btn-lg"
            disabled={loading}
          >
            <span>{isLogin ? 'Sign In to UrbanRide' : 'Complete Registration'}</span>
            <ArrowRight size={18} />
          </button>
        </form>

        {/* Demo Fast Fills */}
        <div className="demo-fill-footer">
          <span className="demo-fill-title">Quick Demo Login Presets:</span>
          <div className="demo-chips">
            <button 
              type="button" 
              className="demo-chip"
              onClick={() => fillPreset('PASSENGER')}
            >
              Passenger
            </button>
            <button 
              type="button" 
              className="demo-chip"
              onClick={() => fillPreset('DRIVER')}
            >
              Driver
            </button>
            <button 
              type="button" 
              className="demo-chip"
              onClick={() => fillPreset('ADMIN')}
            >
              Admin
            </button>
          </div>
        </div>
      </div>

      <style>{`
        .modal-backdrop {
          position: fixed;
          inset: 0;
          background: rgba(5, 7, 12, 0.85);
          backdrop-filter: blur(14px);
          -webkit-backdrop-filter: blur(14px);
          display: flex;
          align-items: center;
          justify-content: center;
          z-index: 10000;
          padding: 20px;
        }

        .auth-card {
          width: 100%;
          max-width: 460px;
          background: var(--bg-card);
          border: 1px solid var(--border-strong);
          border-radius: var(--radius-xl);
          box-shadow: var(--shadow-lg);
          overflow: hidden;
          animation: modal-enter 0.25s cubic-bezier(0.16, 1, 0.3, 1);
        }

        .auth-header {
          display: flex;
          align-items: center;
          justify-content: space-between;
          padding: 20px 24px 16px;
        }

        .auth-brand {
          display: flex;
          align-items: center;
          gap: 12px;
        }

        .auth-logo-badge {
          width: 36px;
          height: 36px;
          border-radius: var(--radius-md);
          background: var(--accent-rapido);
          color: #090c12;
          display: flex;
          align-items: center;
          justify-content: center;
          box-shadow: 0 4px 12px var(--accent-rapido-glow);
        }

        .auth-title {
          font-size: 17px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .auth-subtitle {
          font-size: 12px;
          color: var(--text-muted);
        }

        .auth-tabs {
          display: flex;
          margin: 0 24px 16px;
          background: var(--bg-tertiary);
          padding: 4px;
          border-radius: var(--radius-md);
          border: 1px solid var(--border-subtle);
        }

        .auth-tab {
          flex: 1;
          padding: 8px;
          background: transparent;
          border: none;
          color: var(--text-secondary);
          font-family: var(--font-sans);
          font-size: 13px;
          font-weight: 600;
          border-radius: var(--radius-sm);
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .auth-tab.active {
          background: rgba(255, 255, 255, 0.08);
          color: var(--text-primary);
          box-shadow: 0 2px 6px rgba(0,0,0,0.2);
        }

        .auth-form {
          padding: 0 24px 20px;
          display: flex;
          flex-direction: column;
          gap: 14px;
        }

        .role-options {
          display: flex;
          gap: 8px;
        }

        .role-option-card {
          flex: 1;
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 4px;
          padding: 10px 6px;
          background: var(--bg-tertiary);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
          cursor: pointer;
          font-size: 11px;
          font-weight: 600;
          color: var(--text-secondary);
          transition: all var(--trans-fast);
        }

        .role-option-card input {
          display: none;
        }

        .role-option-card.selected {
          border-color: var(--accent-rapido);
          background: rgba(249, 208, 15, 0.12);
          color: var(--accent-rapido);
        }

        .input-with-icon {
          position: relative;
          display: flex;
          align-items: center;
        }

        .input-icon {
          position: absolute;
          left: 14px;
          color: var(--text-muted);
          pointer-events: none;
        }

        .input-with-icon .input-field {
          padding-left: 42px;
        }

        .demo-fill-footer {
          padding: 12px 24px;
          background: rgba(11, 15, 24, 0.6);
          border-top: 1px solid var(--border-subtle);
          display: flex;
          align-items: center;
          justify-content: space-between;
          flex-wrap: wrap;
          gap: 8px;
        }

        .demo-fill-title {
          font-size: 11px;
          color: var(--text-muted);
          font-weight: 600;
        }

        .demo-chips {
          display: flex;
          gap: 6px;
        }

        .demo-chip {
          padding: 3px 10px;
          background: rgba(255, 255, 255, 0.06);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-full);
          color: var(--text-secondary);
          font-size: 11px;
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .demo-chip:hover {
          color: var(--accent-rapido);
          border-color: var(--accent-rapido);
        }
      `}</style>
    </div>
  );
};
