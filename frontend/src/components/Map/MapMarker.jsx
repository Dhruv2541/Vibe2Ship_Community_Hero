import { Marker, Popup } from 'react-leaflet';
import L from 'leaflet';
import { CATEGORIES, STATUS_CONFIG } from '../../context/AppContext';
import { ArrowBigUp } from 'lucide-react';

/**
 * Custom map marker for a single issue.
 * Shows a colored pin icon + popup with issue details.
 */
export default function MapMarker({ issue, onClick }) {
  const category = CATEGORIES.find((c) => c.value === issue.category) || CATEGORIES[CATEGORIES.length - 1];
  const statusConf = STATUS_CONFIG[issue.status] || STATUS_CONFIG.OPEN;

  // Create custom colored marker icon
  const icon = L.divIcon({
    className: 'custom-marker-wrapper',
    html: `<div class="issue-marker" style="background: ${category.color};">
             <span>${category.icon}</span>
           </div>`,
    iconSize: [32, 40],
    iconAnchor: [16, 40],
    popupAnchor: [0, -42],
  });

  const timeAgo = getTimeAgo(issue.createdAt);

  return (
    <Marker
      position={[issue.latitude, issue.longitude]}
      icon={icon}
      eventHandlers={{ click: onClick }}
    >
      <Popup className="issue-popup-wrapper" maxWidth={300}>
        <div className="issue-popup">
          {/* Thumbnail */}
          {issue.imageUrls && issue.imageUrls.length > 0 && (
            <img
              src={issue.imageUrls[0]}
              alt={issue.title}
              className="issue-popup-thumb"
              loading="lazy"
            />
          )}

          {/* Header */}
          <div className="issue-popup-header">
            <div
              className="issue-popup-cat-icon"
              style={{ background: `${category.color}20` }}
            >
              {category.icon}
            </div>
            <div>
              <h3>{issue.title}</h3>
              <div className="issue-popup-meta">
                <span
                  className="badge"
                  style={{ background: statusConf.bg, color: statusConf.color }}
                >
                  {statusConf.label}
                </span>
                <span>{timeAgo}</span>
              </div>
            </div>
          </div>

          {/* Description */}
          <p className="issue-popup-desc">{issue.description}</p>

          {/* AI Summary */}
          {issue.aiSummary && (
            <p className="issue-popup-desc" style={{ fontStyle: 'italic', opacity: 0.8 }}>
              🤖 {issue.aiSummary}
            </p>
          )}

          {/* Footer */}
          <div className="issue-popup-footer">
            <div className="issue-popup-votes">
              <ArrowBigUp size={16} />
              {issue.upvoteCount} votes
            </div>
            <div className="issue-popup-severity">
              {[1, 2, 3, 4, 5].map((dot) => (
                <div
                  key={dot}
                  className={`severity-dot ${dot <= issue.severity ? 'severity-dot--active' : ''}`}
                />
              ))}
            </div>
          </div>
        </div>
      </Popup>
    </Marker>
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
