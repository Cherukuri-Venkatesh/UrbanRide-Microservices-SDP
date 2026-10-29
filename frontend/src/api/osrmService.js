// OSRM (Open Source Routing Machine) Service
// Provides real turn-by-turn road network routing based on OpenStreetMap
// 100% Free, zero billing, zero API keys required

const OSRM_PUBLIC_URL = 'https://router.project-osrm.org/route/v1/driving';

// In-memory cache for fast repeat lookups
const routeCache = new Map();

/**
 * Fetch real driving route between two points using OSRM
 * @param {Object} start - { lat, lon }
 * @param {Object} end - { lat, lon }
 * @returns {Promise<{ coordinates: Array<[number, number]>, distanceKm: number, durationMins: number, isRealRoad: boolean }>}
 */
export async function getOsrmRoute(start, end) {
  if (!start?.lat || !start?.lon || !end?.lat || !end?.lon) {
    return { coordinates: [], distanceKm: 0, durationMins: 0, isRealRoad: false };
  }

  const cacheKey = `${start.lat.toFixed(4)},${start.lon.toFixed(4)}->${end.lat.toFixed(4)},${end.lon.toFixed(4)}`;
  if (routeCache.has(cacheKey)) {
    return routeCache.get(cacheKey);
  }

  try {
    const controller = new AbortController();
    const timeoutId = setTimeout(() => controller.abort(), 4000);

    // OSRM expects coordinates in {longitude},{latitude} format
    const url = `${OSRM_PUBLIC_URL}/${start.lon},${start.lat};${end.lon},${end.lat}?overview=full&geometries=geojson`;
    const response = await fetch(url, { signal: controller.signal });
    clearTimeout(timeoutId);

    if (!response.ok) {
      throw new Error(`OSRM responded with status ${response.status}`);
    }

    const data = await response.json();

    if (data.code === 'Ok' && data.routes && data.routes.length > 0) {
      const primaryRoute = data.routes[0];
      
      // OSRM GeoJSON geometry is [longitude, latitude].
      // Leaflet requires [latitude, longitude], so we invert each point:
      const leafletCoords = primaryRoute.geometry.coordinates.map(([lon, lat]) => [lat, lon]);
      const distanceKm = Math.round((primaryRoute.distance / 1000) * 10) / 10;
      const durationMins = Math.max(4, Math.round(primaryRoute.duration / 60));

      const result = {
        coordinates: leafletCoords,
        distanceKm,
        durationMins,
        isRealRoad: true,
      };

      routeCache.set(cacheKey, result);
      return result;
    }
  } catch (error) {
    console.warn('[OSRM Routing] Network or server error, falling back to curved path:', error.message);
  }

  // Graceful Fallback: Generate realistic curved midpoint
  const midLat = (start.lat + end.lat) / 2 + 0.003;
  const midLon = (start.lon + end.lon) / 2 - 0.003;
  
  // Calculate approximate Haversine distance
  const R = 6371;
  const dLat = (end.lat - start.lat) * Math.PI / 180;
  const dLon = (end.lon - start.lon) * Math.PI / 180;
  const a =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos(start.lat * Math.PI / 180) * Math.cos(end.lat * Math.PI / 180) *
    Math.sin(dLon / 2) * Math.sin(dLon / 2);
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
  const fallbackDist = Math.max(1.5, Math.round(R * c * 10) / 10);

  return {
    coordinates: [
      [start.lat, start.lon],
      [midLat, midLon],
      [end.lat, end.lon]
    ],
    distanceKm: fallbackDist,
    durationMins: Math.max(5, Math.round(fallbackDist * 2.5) + 3),
    isRealRoad: false,
  };
}
