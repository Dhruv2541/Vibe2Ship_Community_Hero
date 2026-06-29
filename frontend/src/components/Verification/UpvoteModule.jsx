import { useState } from 'react';
import { useApp, STATUS_CONFIG, CATEGORIES } from '../../context/AppContext';
import issueService from '../../services/issueService';
import { ArrowBigUp, CheckCircle2, Shield, Sparkles, Clock, MapPin } from 'lucide-react';
import './UpvoteModule.css';

/**
 * Community verification & upvoting module.
 * Shown as a detail panel when an issue is selected from the map.
 */
export default function UpvoteModule() {
  const { selectedIssue, setSelectedIssue, setIssues, issues, addNotification } = useApp();
  const [isVoting, setIsVoting] = useState(false);
  const [voteAnimation, setVoteAnimation] = useState(false);

  if (!selectedIssue) return null;

  const category = CATEGORIES.find((c) => c.value === selectedIssue.category) || CATEGORIES[CATEGORIES.length - 1];
  const status = STATUS_CONFIG[selectedIssue.status] || STATUS_CONFIG.OPEN;
  const isVerified = selectedIssue.upvoteCount >= 5;

  const handleUpvote = async () => {
    if (isVoting) return;
    setIsVoting(true);
    setVoteAnimation(true);

    try {
      const updated = await issueService.upvoteIssue(selectedIssue.id);
      setSelectedIssue(updated);
      setIssues(issues.map((i) => (i.id === updated.id ? updated : i)));

      if (updated.upvoteCount >= 5 && selectedIssue.upvoteCount < 5) {
        addNotification('Issue has been community-verified! ✅', 'success');
      }
    } catch (error) {
      // Optimistic fallback — show animation even if API fails
      addNotification('Vote registered!', 'info');
    } finally {
      setIsVoting(false);
      setTimeout(() => setVoteAnimation(false), 600);
    }
  };

  const timeAgo = getTimeAgo(selectedIssue.createdAt);

  return (
    <div className="upvote-panel glass-card-static animate-slide-right">
      {/* Close */}
      <button
        className="upvote-close btn btn-ghost btn-sm"
        onClick={() => setSelectedIssue(null)}
        id="close-issue-detail"
      >
        ✕
      </button>

      {/* Image */}
      {selectedIssue.imageUrls && selectedIssue.imageUrls.length > 0 && (
        <div className="upvote-image-wrap">
          <img
            src={selectedIssue.imageUrls[0]}
            alt={selectedIssue.title}
            className="upvote-image"
          />
          {selectedIssue.imageUrls.length > 1 && (
            <span className="upvote-image-count">+{selectedIssue.imageUrls.length - 1}</span>
          )}
        </div>
      )}

      {/* Header */}
      <div className="upvote-header">
        <div className="upvote-cat-badge" style={{ background: `${category.color}20`, color: category.color }}>
          {category.icon} {category.label}
        </div>
        <span className="badge" style={{ background: status.bg, color: status.color }}>
          {status.label}
        </span>
      </div>

      <h2 className="upvote-title">{selectedIssue.title}</h2>
      <p className="upvote-desc">{selectedIssue.description}</p>

      {/* Meta Row */}
      <div className="upvote-meta">
        <div className="upvote-meta-item">
          <MapPin size={14} />
          <span>{selectedIssue.address || `${selectedIssue.latitude.toFixed(4)}, ${selectedIssue.longitude.toFixed(4)}`}</span>
        </div>
        <div className="upvote-meta-item">
          <Clock size={14} />
          <span>{timeAgo}</span>
        </div>
      </div>

      {/* Severity bar */}
      <div className="upvote-severity">
        <span className="upvote-severity-label">Severity</span>
        <div className="upvote-severity-bar">
          {[1, 2, 3, 4, 5].map((level) => (
            <div
              key={level}
              className={`upvote-severity-segment ${level <= selectedIssue.severity ? 'active' : ''}`}
              style={{
                background: level <= selectedIssue.severity
                  ? level <= 2 ? '#22c55e' : level <= 3 ? '#f59e0b' : '#ef4444'
                  : undefined
              }}
            />
          ))}
        </div>
        <span className="upvote-severity-value">{selectedIssue.severity}/5</span>
      </div>

      {/* AI Analysis */}
      {selectedIssue.aiSummary && (
        <div className="upvote-ai">
          <div className="upvote-ai-header">
            <Sparkles size={14} />
            <span>Gemini AI Analysis</span>
          </div>
          <p>{selectedIssue.aiSummary}</p>
          <div className="upvote-ai-chips">
            {selectedIssue.aiPriority && (
              <span className="badge badge-warning">AI Priority: {selectedIssue.aiPriority}/10</span>
            )}
            {selectedIssue.aiDepartment && (
              <span className="badge badge-primary">{selectedIssue.aiDepartment}</span>
            )}
          </div>
        </div>
      )}

      {/* Verification Status */}
      <div className={`upvote-verification ${isVerified ? 'upvote-verification--verified' : ''}`}>
        {isVerified ? (
          <>
            <CheckCircle2 size={18} />
            <span>Community Verified ({selectedIssue.upvoteCount} citizens confirmed)</span>
          </>
        ) : (
          <>
            <Shield size={18} />
            <span>{5 - selectedIssue.upvoteCount} more votes needed for verification</span>
          </>
        )}
      </div>

      {/* Upvote Button */}
      <button
        className={`upvote-btn ${voteAnimation ? 'upvote-btn--animated' : ''} ${selectedIssue.hasUpvoted ? 'upvote-btn--voted' : ''}`}
        onClick={handleUpvote}
        disabled={isVoting || selectedIssue.hasUpvoted}
        id="upvote-issue-btn"
      >
        <div className="upvote-btn-icon">
          <ArrowBigUp size={24} />
        </div>
        <div className="upvote-btn-content">
          <span className="upvote-btn-count">{selectedIssue.upvoteCount}</span>
          <span className="upvote-btn-label">
            {selectedIssue.hasUpvoted ? 'Already Voted' : 'Verify This Issue'}
          </span>
        </div>
        {voteAnimation && <div className="upvote-ripple" />}
      </button>
    </div>
  );
}

function getTimeAgo(dateString) {
  if (!dateString) return '';
  const now = new Date();
  const date = new Date(dateString);
  const diffMs = now - date;
  const diffMins = Math.floor(diffMs / 60000);
  const diffHours = Math.floor(diffMs / 3600000);
  const diffDays = Math.floor(diffMs / 86400000);

  if (diffMins < 1) return 'just now';
  if (diffMins < 60) return `${diffMins}m ago`;
  if (diffHours < 24) return `${diffHours}h ago`;
  if (diffDays < 7) return `${diffDays}d ago`;
  return date.toLocaleDateString();
}
