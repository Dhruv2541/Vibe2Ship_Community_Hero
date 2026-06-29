import { NavLink, useLocation } from 'react-router-dom';
import { useApp } from '../../context/AppContext';
import {
  Map,
  LayoutDashboard,
  PlusCircle,
  Menu,
  X,
  Shield,
  ChevronLeft,
} from 'lucide-react';
import './Sidebar.css';

export default function Sidebar() {
  const { sidebarOpen, setSidebarOpen, openReportForm } = useApp();
  const location = useLocation();

  const navItems = [
    { to: '/', icon: Map, label: 'Map View', id: 'nav-map' },
    { to: '/dashboard', icon: LayoutDashboard, label: 'Impact Dashboard', id: 'nav-dashboard' },
  ];

  return (
    <>
      {/* Mobile toggle */}
      <button
        className="sidebar-mobile-toggle"
        onClick={() => setSidebarOpen(!sidebarOpen)}
        aria-label="Toggle sidebar"
        id="sidebar-toggle"
      >
        {sidebarOpen ? <X size={20} /> : <Menu size={20} />}
      </button>

      {/* Overlay for mobile */}
      {sidebarOpen && (
        <div
          className="sidebar-overlay"
          onClick={() => setSidebarOpen(false)}
        />
      )}

      <aside className={`sidebar ${sidebarOpen ? 'sidebar--open' : 'sidebar--closed'}`}>
        {/* Logo */}
        <div className="sidebar-logo">
          <div className="sidebar-logo-icon">
            <Shield size={28} />
          </div>
          <div className="sidebar-logo-text">
            <h1>Community Hero</h1>
            <span>Hyperlocal Solver</span>
          </div>
          <button
            className="sidebar-collapse-btn"
            onClick={() => setSidebarOpen(false)}
            aria-label="Collapse sidebar"
          >
            <ChevronLeft size={18} />
          </button>
        </div>

        {/* Report Button */}
        <button
          className="sidebar-report-btn btn btn-primary btn-lg"
          onClick={() => openReportForm()}
          id="report-issue-btn"
        >
          <PlusCircle size={20} />
          Report Issue
        </button>

        {/* Navigation */}
        <nav className="sidebar-nav">
          {navItems.map((item) => (
            <NavLink
              key={item.to}
              to={item.to}
              id={item.id}
              className={({ isActive }) =>
                `sidebar-nav-item ${isActive ? 'sidebar-nav-item--active' : ''}`
              }
              onClick={() => {
                if (window.innerWidth < 768) setSidebarOpen(false);
              }}
            >
              <item.icon size={20} />
              <span>{item.label}</span>
              {location.pathname === item.to && (
                <div className="sidebar-nav-indicator" />
              )}
            </NavLink>
          ))}
        </nav>

        {/* Footer */}
        <div className="sidebar-footer">
          <div className="sidebar-footer-badge">
            <span className="sidebar-footer-dot" />
            AI-Powered by Gemini
          </div>
          <p>Built for civic impact 🏙️</p>
        </div>
      </aside>
    </>
  );
}
