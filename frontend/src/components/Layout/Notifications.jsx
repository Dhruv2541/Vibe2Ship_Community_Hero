import { useApp } from '../../context/AppContext';
import { CheckCircle2, AlertTriangle, Info, X } from 'lucide-react';
import './Notifications.css';

const ICONS = {
  success: CheckCircle2,
  error: AlertTriangle,
  warning: AlertTriangle,
  info: Info,
};

export default function Notifications() {
  const { notifications } = useApp();

  if (notifications.length === 0) return null;

  return (
    <div className="notifications-container" aria-live="polite">
      {notifications.map((notification) => {
        const Icon = ICONS[notification.type] || Info;
        return (
          <div
            key={notification.id}
            className={`notification notification--${notification.type} animate-slide-up`}
          >
            <Icon size={18} />
            <span>{notification.message}</span>
          </div>
        );
      })}
    </div>
  );
}
