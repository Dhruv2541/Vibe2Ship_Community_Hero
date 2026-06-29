import { useEffect, useCallback } from 'react';
import { MapContainer, TileLayer, useMapEvents, useMap } from 'react-leaflet';
import MarkerClusterGroup from 'react-leaflet-cluster';
import L from 'leaflet';
import { useApp } from '../../context/AppContext';
import MapMarker from './MapMarker';
import 'leaflet/dist/leaflet.css';
import './MapView.css';

// Fix Leaflet default marker icon paths (common Vite/Webpack issue)
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon-2x.png',
  iconUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-icon.png',
  shadowUrl: 'https://cdnjs.cloudflare.com/ajax/libs/leaflet/1.9.4/images/marker-shadow.png',
});

// Default center: New Delhi, India (or change to your city)
const DEFAULT_CENTER = [28.6139, 77.2090];
const DEFAULT_ZOOM = 13;

function MapClickHandler() {
  const { openReportForm } = useApp();

  useMapEvents({
    click(e) {
      openReportForm({ lat: e.latlng.lat, lng: e.latlng.lng });
    },
  });

  return null;
}

function FitBoundsHandler({ issues }) {
  const map = useMap();

  useEffect(() => {
    if (issues.length > 0) {
      const bounds = L.latLngBounds(
        issues.map((issue) => [issue.latitude, issue.longitude])
      );
      map.fitBounds(bounds, { padding: [50, 50], maxZoom: 15 });
    }
  }, [issues, map]);

  return null;
}

export default function MapView() {
  const { issues, setSelectedIssue } = useApp();

  const handleMarkerClick = useCallback((issue) => {
    setSelectedIssue(issue);
  }, [setSelectedIssue]);

  // Custom cluster icon
  const createClusterCustomIcon = (cluster) => {
    const count = cluster.getChildCount();
    let size = 'small';
    let radius = 36;

    if (count >= 50) {
      size = 'large';
      radius = 52;
    } else if (count >= 10) {
      size = 'medium';
      radius = 44;
    }

    return L.divIcon({
      html: `<div class="cluster-icon cluster-icon--${size}"><span>${count}</span></div>`,
      className: 'custom-cluster',
      iconSize: L.point(radius, radius),
    });
  };

  return (
    <div className="map-container" id="map-container">
      <MapContainer
        center={DEFAULT_CENTER}
        zoom={DEFAULT_ZOOM}
        className="map-leaflet"
        zoomControl={true}
        attributionControl={true}
      >
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OSM</a> | <a href="https://carto.com/">CARTO</a>'
          url="https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png"
        />

        <MapClickHandler />

        {issues.length > 0 && <FitBoundsHandler issues={issues} />}

        <MarkerClusterGroup
          chunkedLoading
          iconCreateFunction={createClusterCustomIcon}
          maxClusterRadius={60}
          spiderfyOnMaxZoom
          showCoverageOnHover={false}
        >
          {issues.map((issue) => (
            <MapMarker
              key={issue.id}
              issue={issue}
              onClick={() => handleMarkerClick(issue)}
            />
          ))}
        </MarkerClusterGroup>
      </MapContainer>

      {/* Click hint overlay */}
      <div className="map-hint animate-fade-in">
        <span>🗺️ Click anywhere on the map to report an issue</span>
      </div>
    </div>
  );
}
