import React from 'react';
import { useUI } from '../../context/UIContext';
import { CheckCircle2, AlertCircle, Info, X } from 'lucide-react';

export const ToastContainer = () => {
  const { toasts, removeToast } = useUI();

  if (!toasts.length) return null;

  return (
    <div className="toast-container">
      {toasts.map(toast => {
        const isSuccess = toast.type === 'success';
        const isError = toast.type === 'error';

        return (
          <div key={toast.id} className={`toast-card ${toast.type}`}>
            <div className="toast-icon">
              {isSuccess && <CheckCircle2 size={18} className="text-success" />}
              {isError && <AlertCircle size={18} className="text-error" />}
              {!isSuccess && !isError && <Info size={18} className="text-info" />}
            </div>
            <div className="toast-content">{toast.message}</div>
            <button className="toast-close" onClick={() => removeToast(toast.id)}>
              <X size={14} />
            </button>
          </div>
        );
      })}

      <style>{`
        .toast-container {
          position: fixed;
          bottom: 24px;
          right: 24px;
          z-index: 9999;
          display: flex;
          flex-direction: column;
          gap: 10px;
          max-width: 400px;
          pointer-events: none;
        }

        .toast-card {
          pointer-events: auto;
          display: flex;
          align-items: center;
          gap: 12px;
          padding: 12px 16px;
          background: rgba(18, 24, 38, 0.94);
          backdrop-filter: blur(20px);
          border-radius: var(--radius-md);
          border: 1px solid var(--border-strong);
          box-shadow: 0 12px 32px rgba(0, 0, 0, 0.6);
          color: var(--text-primary);
          font-size: 13.5px;
          animation: slide-up 0.25s cubic-bezier(0.16, 1, 0.3, 1);
        }

        .toast-card.success {
          border-left: 4px solid var(--accent-ola);
        }

        .toast-card.error {
          border-left: 4px solid var(--accent-danger);
        }

        .toast-card.info {
          border-left: 4px solid var(--accent-rapido);
        }

        .text-success { color: var(--accent-ola); }
        .text-error { color: var(--accent-danger); }
        .text-info { color: var(--accent-rapido); }

        .toast-content {
          flex: 1;
          line-height: 1.4;
          font-weight: 500;
        }

        .toast-close {
          background: transparent;
          border: none;
          color: var(--text-muted);
          cursor: pointer;
          display: flex;
          align-items: center;
          padding: 4px;
        }

        .toast-close:hover {
          color: var(--text-primary);
        }

        @keyframes slide-up {
          from {
            transform: translateY(16px);
            opacity: 0;
          }
          to {
            transform: translateY(0);
            opacity: 1;
          }
        }
      `}</style>
    </div>
  );
};
