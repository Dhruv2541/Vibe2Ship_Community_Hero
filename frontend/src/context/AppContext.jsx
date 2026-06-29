import { createContext, useContext, useState, useCallback } from 'react';

const AppContext = createContext(null);

const CATEGORIES = [
  { value: 'POTHOLE', label: 'Pothole', icon: '🕳️', color: '#ef4444' },
  { value: 'STREETLIGHT', label: 'Streetlight', icon: '💡', color: '#fbbf24' },
  { value: 'ILLEGAL_DUMPING', label: 'Illegal Dumping', icon: '🗑️', color: '#22c55e' },
  { value: 'WATER_LEAK', label: 'Water Leak', icon: '💧', color: '#3b82f6' },
  { value: 'ROAD_DAMAGE', label: 'Road Damage', icon: '🛣️', color: '#f97316' },
  { value: 'GRAFFITI', label: 'Graffiti', icon: '🎨', color: '#a855f7' },
  { value: 'BROKEN_SIDEWALK', label: 'Broken Sidewalk', icon: '🚶', color: '#64748b' },
  { value: 'TRAFFIC_SIGNAL', label: 'Traffic Signal', icon: '🚦', color: '#e11d48' },
  { value: 'FALLEN_TREE', label: 'Fallen Tree', icon: '🌳', color: '#16a34a' },
  { value: 'DRAINAGE', label: 'Drainage', icon: '🌊', color: '#0891b2' },
  { value: 'NOISE_COMPLAINT', label: 'Noise Complaint', icon: '🔊', color: '#d946ef' },
  { value: 'STRAY_ANIMAL', label: 'Stray Animal', icon: '🐕', color: '#78716c' },
  { value: 'OTHER', label: 'Other', icon: '📋', color: '#94a3b8' },
];

const STATUS_CONFIG = {
  OPEN: { label: 'Open', color: '#60a5fa', bg: 'rgba(59,130,246,0.15)' },
  VERIFIED: { label: 'Verified', color: '#34d399', bg: 'rgba(16,185,129,0.15)' },
  IN_PROGRESS: { label: 'In Progress', color: '#fbbf24', bg: 'rgba(245,158,11,0.15)' },
  RESOLVED: { label: 'Resolved', color: '#10b981', bg: 'rgba(16,185,129,0.2)' },
  CLOSED: { label: 'Closed', color: '#94a3b8', bg: 'rgba(100,116,139,0.15)' },
};

export function AppProvider({ children }) {
  const [issues, setIssues] = useState([]);
  const [selectedIssue, setSelectedIssue] = useState(null);
  const [isReportFormOpen, setIsReportFormOpen] = useState(false);
  const [reportLocation, setReportLocation] = useState(null);
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const [notifications, setNotifications] = useState([]);

  const addNotification = useCallback((message, type = 'info') => {
    const id = Date.now();
    setNotifications((prev) => [...prev, { id, message, type }]);
    setTimeout(() => {
      setNotifications((prev) => prev.filter((n) => n.id !== id));
    }, 4000);
  }, []);

  const openReportForm = useCallback((latLng = null) => {
    setReportLocation(latLng);
    setIsReportFormOpen(true);
  }, []);

  const closeReportForm = useCallback(() => {
    setIsReportFormOpen(false);
    setReportLocation(null);
  }, []);

  const value = {
    issues,
    setIssues,
    selectedIssue,
    setSelectedIssue,
    isReportFormOpen,
    openReportForm,
    closeReportForm,
    reportLocation,
    sidebarOpen,
    setSidebarOpen,
    notifications,
    addNotification,
    CATEGORIES,
    STATUS_CONFIG,
  };

  return <AppContext.Provider value={value}>{children}</AppContext.Provider>;
}

export function useApp() {
  const context = useContext(AppContext);
  if (!context) throw new Error('useApp must be used within AppProvider');
  return context;
}

export { CATEGORIES, STATUS_CONFIG };
