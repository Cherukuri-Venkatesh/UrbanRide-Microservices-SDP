import React, { useState } from 'react';
import { useUI } from '../../context/UIContext';
import { formatCurrency } from '../../utils/formatters';
import { 
  Star, 
  X, 
  Heart, 
  ThumbsUp, 
  Sparkles, 
  Check, 
  Coffee 
} from 'lucide-react';

const COMPLIMENT_TAGS = [
  'Polite Captain',
  'Clean Vehicle',
  'Smooth Driving',
  'On-Time Arrival',
  'Safety First',
  'Great Navigation',
];

const TIP_OPTIONS = [0, 10, 20, 50, 100];

export const RideRatingModal = () => {
  const { ratingModalRide, setRatingModalRide, addToast } = useUI();
  const [rating, setRating] = useState(5);
  const [selectedCompliments, setSelectedCompliments] = useState(['Polite Captain', 'Smooth Driving']);
  const [tip, setTip] = useState(20);
  const [feedbackText, setFeedbackText] = useState('');

  if (!ratingModalRide) return null;

  const toggleCompliment = (tag) => {
    setSelectedCompliments(prev => 
      prev.includes(tag) ? prev.filter(t => t !== tag) : [...prev, tag]
    );
  };

  const handleSubmit = () => {
    addToast(`Thank you! Rating submitted with ${formatCurrency(tip)} tip for Captain Rajesh.`, 'success');
    setRatingModalRide(null);
  };

  return (
    <div className="modal-backdrop">
      <div className="rating-card">
        {/* Close Button */}
        <button className="rating-close" onClick={() => setRatingModalRide(null)}>
          <X size={18} />
        </button>

        {/* Celebration Header */}
        <div className="rating-header">
          <div className="rating-badge-icon">
            <Sparkles size={24} />
          </div>
          <h3 className="rating-title">How was your trip?</h3>
          <p className="rating-subtitle">
            You arrived at {ratingModalRide.destinationAddress?.split(',')[0]} • Fare: {formatCurrency(ratingModalRide.finalFare || ratingModalRide.estimatedFare)}
          </p>
        </div>

        {/* Captain Profile Pin */}
        <div className="rating-captain-row">
          <div className="captain-avatar">RK</div>
          <div className="captain-meta">
            <span className="captain-name">Captain Rajesh Kumar</span>
            <span className="captain-vehicle">KA-01-EQ-7788 • Bike</span>
          </div>
        </div>

        {/* 5-Star Selector */}
        <div className="stars-row">
          {[1, 2, 3, 4, 5].map((starNum) => (
            <button
              key={starNum}
              type="button"
              className={`star-btn ${starNum <= rating ? 'active' : ''}`}
              onClick={() => setRating(starNum)}
            >
              <Star 
                size={32} 
                fill={starNum <= rating ? '#f9d00f' : 'transparent'} 
                stroke={starNum <= rating ? '#f9d00f' : '#64748b'} 
              />
            </button>
          ))}
        </div>

        {/* Compliment Chips */}
        <div className="compliments-section">
          <span className="section-label">Give Compliments</span>
          <div className="compliments-grid">
            {COMPLIMENT_TAGS.map((tag) => {
              const isSelected = selectedCompliments.includes(tag);
              return (
                <button
                  key={tag}
                  type="button"
                  className={`compliment-chip ${isSelected ? 'selected' : ''}`}
                  onClick={() => toggleCompliment(tag)}
                >
                  {isSelected && <Check size={12} />}
                  <span>{tag}</span>
                </button>
              );
            })}
          </div>
        </div>

        {/* Tipping Selector */}
        <div className="tip-section">
          <div className="tip-header">
            <span className="section-label">Add a Tip for Captain</span>
            <span className="tip-note">100% goes to driver</span>
          </div>
          <div className="tip-options-row">
            {TIP_OPTIONS.map((amt) => (
              <button
                key={amt}
                type="button"
                className={`tip-btn ${tip === amt ? 'selected' : ''}`}
                onClick={() => setTip(amt)}
              >
                {amt === 0 ? 'No Tip' : `+₹${amt}`}
              </button>
            ))}
          </div>
        </div>

        {/* Submit Action */}
        <button
          className="btn btn-primary-yellow btn-block btn-lg"
          onClick={handleSubmit}
        >
          <span>Done &amp; Pay {formatCurrency((ratingModalRide.finalFare || ratingModalRide.estimatedFare) + tip)}</span>
        </button>
      </div>

      <style>{`
        .rating-card {
          width: 100%;
          max-width: 440px;
          background: var(--bg-card);
          border: 1px solid var(--border-strong);
          border-radius: var(--radius-xl);
          box-shadow: var(--shadow-lg);
          padding: 24px;
          position: relative;
          display: flex;
          flex-direction: column;
          gap: 16px;
          animation: modal-enter 0.25s cubic-bezier(0.16, 1, 0.3, 1);
        }

        .rating-close {
          position: absolute;
          top: 18px;
          right: 18px;
          background: transparent;
          border: none;
          color: var(--text-muted);
          cursor: pointer;
        }

        .rating-close:hover {
          color: var(--text-primary);
        }

        .rating-header {
          text-align: center;
          display: flex;
          flex-direction: column;
          align-items: center;
          gap: 4px;
        }

        .rating-badge-icon {
          width: 50px;
          height: 50px;
          border-radius: 50%;
          background: rgba(249, 208, 15, 0.15);
          color: var(--accent-rapido);
          border: 1px solid var(--accent-rapido);
          display: flex;
          align-items: center;
          justify-content: center;
          margin-bottom: 4px;
        }

        .rating-title {
          font-size: 20px;
          font-weight: 800;
          color: var(--text-primary);
        }

        .rating-subtitle {
          font-size: 12px;
          color: var(--text-muted);
        }

        .rating-captain-row {
          display: flex;
          align-items: center;
          gap: 12px;
          padding: 10px 14px;
          background: var(--bg-tertiary);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
        }

        .captain-avatar {
          width: 38px;
          height: 38px;
          border-radius: 50%;
          background: #10b981;
          color: #fff;
          font-weight: 700;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 13px;
        }

        .captain-meta {
          display: flex;
          flex-direction: column;
          line-height: 1.2;
        }

        .captain-name {
          font-size: 13px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .captain-vehicle {
          font-size: 11px;
          color: var(--text-muted);
        }

        .stars-row {
          display: flex;
          justify-content: center;
          gap: 10px;
          padding: 8px 0;
        }

        .star-btn {
          background: transparent;
          border: none;
          cursor: pointer;
          transition: transform var(--trans-fast);
        }

        .star-btn:hover {
          transform: scale(1.2);
        }

        .compliments-section {
          display: flex;
          flex-direction: column;
          gap: 8px;
        }

        .compliments-grid {
          display: flex;
          flex-wrap: wrap;
          gap: 6px;
        }

        .compliment-chip {
          display: flex;
          align-items: center;
          gap: 6px;
          padding: 5px 12px;
          background: var(--bg-tertiary);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-full);
          font-size: 12px;
          color: var(--text-secondary);
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .compliment-chip:hover {
          color: var(--text-primary);
          border-color: var(--border-strong);
        }

        .compliment-chip.selected {
          background: rgba(0, 229, 153, 0.12);
          border-color: var(--accent-ola);
          color: var(--accent-ola);
          font-weight: 600;
        }

        .tip-section {
          display: flex;
          flex-direction: column;
          gap: 8px;
        }

        .tip-header {
          display: flex;
          justify-content: space-between;
          align-items: baseline;
        }

        .tip-note {
          font-size: 10.5px;
          color: var(--accent-ola);
        }

        .tip-options-row {
          display: flex;
          gap: 8px;
        }

        .tip-btn {
          flex: 1;
          padding: 8px;
          background: var(--bg-tertiary);
          border: 1px solid var(--border-subtle);
          border-radius: var(--radius-md);
          color: var(--text-secondary);
          font-family: var(--font-sans);
          font-size: 12px;
          font-weight: 600;
          cursor: pointer;
          transition: all var(--trans-fast);
        }

        .tip-btn:hover {
          color: var(--text-primary);
        }

        .tip-btn.selected {
          background: rgba(249, 208, 15, 0.15);
          border-color: var(--accent-rapido);
          color: var(--accent-rapido);
          font-weight: 700;
        }
      `}</style>
    </div>
  );
};
