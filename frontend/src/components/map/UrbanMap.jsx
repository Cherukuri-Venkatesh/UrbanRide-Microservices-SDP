import React, { useEffect, useState, useMemo, useRef } from 'react';
import { MapContainer, TileLayer, Marker, Popup, Polyline, useMap } from 'react-leaflet';
import L from 'leaflet';
import { useRide } from '../../context/RideContext';
import { VEHICLE_DETAILS, formatDistance, formatDuration } from '../../utils/formatters';
import { Navigation, Route } from 'lucide-react';

// Auto-Fit Map Bounds Helper
function MapRecenter({ bounds }) {
  const map = useMap();
  useEffect(() => {
    if (bounds && bounds.length > 0) {
      map.fitBounds(bounds, { padding: [60, 60], maxZoom: 15, animate: true });
    }
  }, [bounds, map]);
  return null;
}

export const UrbanMap = () => {
  const { 
    pickup, 
    destination, 
    activeRide, 
    selectedVehicleType,
    simulatedDriverPosition,
    driverLocation,
    osrmRoute,
  } = useRide();

  // OSRM road coordinates & telemetry from RideContext
  const roadCoordinates = osrmRoute?.coordinates || [];
  const routeMeta = osrmRoute || { distanceKm: 0, durationMins: 0, isRealRoad: false };
  const [animRoadPosition, setAnimRoadPosition] = useState(null);
  const animRef = useRef(null);

  // Animate driver along the real OSRM street coordinates when trip is IN_PROGRESS
  useEffect(() => {
    if (activeRide && activeRide.status === 'IN_PROGRESS' && roadCoordinates.length > 1) {
      let index = 0;
      const totalSteps = roadCoordinates.length;

      setAnimRoadPosition(roadCoordinates[0]);

      if (animRef.current) clearInterval(animRef.current);

      // Advance along road coordinates smoothly
      animRef.current = setInterval(() => {
        index += 1;
        if (index >= totalSteps) {
          index = totalSteps - 1;
          clearInterval(animRef.current);
        }
        setAnimRoadPosition(roadCoordinates[index]);
      }, 700);

      return () => {
        if (animRef.current) clearInterval(animRef.current);
      };
    } else if (activeRide && activeRide.status === 'BOOKED' && pickup?.lat) {
      setAnimRoadPosition([pickup.lat + 0.003, pickup.lon + 0.003]);
    } else {
      setAnimRoadPosition(null);
      if (animRef.current) clearInterval(animRef.current);
    }
  }, [activeRide?.status, activeRide?.id, roadCoordinates]);

  // Custom SVG Markers
  const pickupIcon = useMemo(() => {
    return L.divIcon({
      className: 'custom-leaflet-marker',
      html: `
        <div class="map-pin-container pickup-pin">
          <div class="pulse-ring green"></div>
          <div class="pin-badge green-badge">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
              <circle cx="12" cy="12" r="6"/>
            </svg>
          </div>
          <div class="pin-tooltip">Pickup Point</div>
        </div>
      `,
      iconSize: [36, 36],
      iconAnchor: [18, 18],
    });
  }, []);

  const dropIcon = useMemo(() => {
    return L.divIcon({
      className: 'custom-leaflet-marker',
      html: `
        <div class="map-pin-container drop-pin">
          <div class="pulse-ring red"></div>
          <div class="pin-badge red-badge">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor">
              <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z"/>
            </svg>
          </div>
          <div class="pin-tooltip">Destination</div>
        </div>
      `,
      iconSize: [36, 36],
      iconAnchor: [18, 34],
    });
  }, []);

  // Moving Vehicle Icon (Bike, Auto, Cab, Cab Premium)
  const vehicleIcon = useMemo(() => {
    const v = VEHICLE_DETAILS[selectedVehicleType] || VEHICLE_DETAILS.CAB;
    return L.divIcon({
      className: 'custom-leaflet-marker',
      html: `
        <div class="map-vehicle-container">
          <div class="vehicle-ring"></div>
          <div class="vehicle-badge" style="background: ${v.color};">
            ${v.icon}
          </div>
          <div class="driver-tag">Captain</div>
        </div>
      `,
      iconSize: [44, 44],
      iconAnchor: [22, 22],
    });
  }, [selectedVehicleType]);

  // Compute map bounds to auto-fit
  const mapBounds = useMemo(() => {
    const pts = [];
    if (pickup?.lat) pts.push([pickup.lat, pickup.lon]);
    if (destination?.lat) pts.push([destination.lat, destination.lon]);
    if (animRoadPosition) pts.push(animRoadPosition);
    return pts;
  }, [pickup, destination, animRoadPosition]);

  return (
    <div className="urban-map-wrapper">
      <MapContainer
        center={[pickup?.lat || 12.9716, pickup?.lon || 77.5946]}
        zoom={13}
        zoomControl={true}
        scrollWheelZoom={true}
      >
        {/* CartoDB Dark Matter Tiles (OpenStreetMap) */}
        <TileLayer
          attribution='&copy; <a href="https://carto.com/">CARTO</a> &copy; <a href="https://www.openstreetmap.org/copyright">OSM</a>'
          url="https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png"
          maxZoom={19}
        />

        <MapRecenter bounds={mapBounds} />

        {/* Pickup Pin */}
        {pickup?.lat && (
          <Marker position={[pickup.lat, pickup.lon]} icon={pickupIcon}>
            <Popup>
              <strong>Pickup Point</strong>
              <br />
              {pickup.address}
            </Popup>
          </Marker>
        )}

        {/* Destination Pin */}
        {destination?.lat && (
          <Marker position={[destination.lat, destination.lon]} icon={dropIcon}>
            <Popup>
              <strong>Destination</strong>
              <br />
              {destination.address}
            </Popup>
          </Marker>
        )}

        {/* Real OSRM Road Polyline */}
        {roadCoordinates.length > 0 && (
          <>
            {/* Outer Glow Route Stroke */}
            <Polyline
              positions={roadCoordinates}
              pathOptions={{
                color: '#00e599',
                weight: 6,
                opacity: 0.85,
                lineCap: 'round',
                lineJoin: 'round',
              }}
            />
            {/* Inner Animated Dashed Road Stroke */}
            <Polyline
              positions={roadCoordinates}
              pathOptions={{
                color: '#ffffff',
                weight: 2,
                opacity: 0.9,
                dashArray: '8, 14',
              }}
            />
          </>
        )}

        {/* Live Moving Captain Marker along Real Road */}
        {animRoadPosition && (
          <Marker
            position={animRoadPosition}
            icon={vehicleIcon}
          >
            <Popup>
              <strong>Captain On Route</strong>
              <br />
              Vehicle: {selectedVehicleType}
              <br />
              Status: {activeRide ? activeRide.status : 'Available'}
            </Popup>
          </Marker>
        )}
      </MapContainer>

      {/* OSRM Routing Engine Overlay Badge */}
      <div className="osrm-telemetry-badge">
        <div className="osrm-badge-icon">
          <Route size={14} />
        </div>
        <div className="osrm-badge-text">
          <span className="osrm-label">
            {routeMeta.isRealRoad ? 'OSRM Road Network' : 'Route Network'}
          </span>
          <span className="osrm-metrics">
            {formatDistance(routeMeta.distanceKm)} • ~{formatDuration(routeMeta.durationMins)}
          </span>
        </div>
      </div>

      <style>{`
        .urban-map-wrapper {
          width: 100%;
          height: 100%;
          position: relative;
          background: #090c12;
        }

        .osrm-telemetry-badge {
          position: absolute;
          top: 18px;
          right: 18px;
          z-index: 1000;
          display: flex;
          align-items: center;
          gap: 10px;
          padding: 8px 14px;
          background: rgba(14, 19, 30, 0.9);
          backdrop-filter: blur(14px);
          -webkit-backdrop-filter: blur(14px);
          border: 1px solid var(--border-strong);
          border-radius: var(--radius-md);
          box-shadow: 0 8px 24px rgba(0, 0, 0, 0.5);
        }

        .osrm-badge-icon {
          width: 26px;
          height: 26px;
          border-radius: var(--radius-sm);
          background: rgba(0, 229, 153, 0.15);
          color: var(--accent-ola);
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .osrm-badge-text {
          display: flex;
          flex-direction: column;
          line-height: 1.2;
        }

        .osrm-label {
          font-size: 10.5px;
          font-weight: 700;
          text-transform: uppercase;
          letter-spacing: 0.05em;
          color: var(--accent-ola);
        }

        .osrm-metrics {
          font-family: var(--font-display);
          font-size: 12px;
          font-weight: 700;
          color: var(--text-primary);
        }

        .map-pin-container {
          position: relative;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .pulse-ring {
          position: absolute;
          width: 38px;
          height: 38px;
          border-radius: 50%;
          animation: pulse-glow 2s infinite ease-out;
        }

        .pulse-ring.green {
          background: rgba(0, 229, 153, 0.4);
        }

        .pulse-ring.red {
          background: rgba(239, 68, 68, 0.4);
        }

        .pin-badge {
          width: 28px;
          height: 28px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          box-shadow: 0 4px 12px rgba(0,0,0,0.7);
          z-index: 2;
        }

        .green-badge {
          background: var(--accent-ola);
          color: #090c12;
          border: 2px solid #ffffff;
        }

        .red-badge {
          background: var(--accent-danger);
          color: #ffffff;
          border: 2px solid #ffffff;
        }

        .pin-tooltip {
          position: absolute;
          bottom: 34px;
          left: 50%;
          transform: translateX(-50%);
          background: rgba(11, 15, 24, 0.95);
          color: #fff;
          font-size: 10px;
          font-weight: 700;
          padding: 2px 8px;
          border-radius: var(--radius-sm);
          white-space: nowrap;
          border: 1px solid var(--border-subtle);
          box-shadow: 0 4px 10px rgba(0,0,0,0.5);
          pointer-events: none;
        }

        .map-vehicle-container {
          position: relative;
          display: flex;
          align-items: center;
          justify-content: center;
        }

        .vehicle-ring {
          position: absolute;
          width: 44px;
          height: 44px;
          border-radius: 50%;
          background: rgba(249, 208, 15, 0.3);
          animation: pulse-glow 1.5s infinite ease-out;
        }

        .vehicle-badge {
          width: 34px;
          height: 34px;
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 15px;
          box-shadow: 0 4px 14px rgba(0,0,0,0.8);
          z-index: 2;
          border: 2px solid #111722;
          color: #090c12;
        }

        .driver-tag {
          position: absolute;
          top: 36px;
          left: 50%;
          transform: translateX(-50%);
          background: #090c12;
          color: var(--accent-rapido);
          font-size: 9px;
          font-weight: 800;
          padding: 1px 6px;
          border-radius: var(--radius-sm);
          border: 1px solid var(--accent-rapido);
          white-space: nowrap;
          pointer-events: none;
        }
      `}</style>
    </div>
  );
};
