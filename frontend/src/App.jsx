import { BrowserRouter, Routes, Route } from 'react-router-dom';
import { AppProvider } from './context/AppContext';
import Sidebar from './components/Layout/Sidebar';
import Notifications from './components/Layout/Notifications';
import MapPage from './pages/MapPage';
import DashboardPage from './pages/DashboardPage';
import './styles/index.css';

export default function App() {
  return (
    <BrowserRouter>
      <AppProvider>
        <div className="app-layout">
          <Sidebar />
          <main className="main-content">
            <Routes>
              <Route path="/" element={<MapPage />} />
              <Route path="/dashboard" element={<DashboardPage />} />
            </Routes>
          </main>
          <Notifications />
        </div>
      </AppProvider>
    </BrowserRouter>
  );
}
