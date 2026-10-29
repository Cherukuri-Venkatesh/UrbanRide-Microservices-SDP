import React, { createContext, useContext, useState, useEffect, useRef } from 'react';
import { rideApi, driverApi } from '../api/client';
import { getStore, saveStore } from '../api/mockData';
import { getOsrmRoute } from '../api/osrmService';
import { useAuth } from './AuthContext';
import { useUI } from './UIContext';
import { playSound } from '../utils/sound';

const RideContext = createContext();

// Default coordinates centered around Bengaluru Urban Hub
export const DEFAULT_LOCATIONS = {
  pickup: {
    address: 'Indiranagar 100ft Road, Bengaluru',
    lat: 12.9784,
    lon: 77.6408,
  },
  destination: {
    address: 'Koramangala 5th Block, Bengaluru',
    lat: 12.9352,
    lon: 77.6245,
  }
};

export const HOTSPOT_PRESETS = [
  { name: 'Koramangala 5th Block', lat: 12.9352, lon: 77.6245, tag: 'Nightlife' },
  { name: 'Indiranagar 100ft Road', lat: 12.9784, lon: 77.6408, tag: 'Shopping' },
  { name: 'Kempegowda Int. Airport (BLR)', lat: 13.1986, lon: 77.7066, tag: 'Airport' },
  { name: 'MG Road Metro Station', lat: 12.9756, lon: 77.6066, tag: 'Transit' },
  { name: 'Manyata Tech Park', lat: 13.0475, lon: 77.6225, tag: 'Tech Hub' },
  { name: 'Electronic City Phase 1', lat: 12.8399, lon: 77.6770, tag: 'Tech Hub' },
];

export const RideProvider = ({ children }) => {
  const { currentUser, isPassenger, isDriver, isAdmin } = useAuth();
  const { addToast, setRatingModalRide } = useUI();

  // Location & Planning State
  const [pickup, setPickup] = useState(DEFAULT_LOCATIONS.pickup);
  const [destination, setDestination] = useState(DEFAULT_LOCATIONS.destination);
  const [selectedVehicleType, setSelectedVehicleType] = useState('BIKE'); // 'BIKE' | 'AUTO' | 'CAB' | 'CAB_PREMIUM'
  
  // OSRM Live Road Routing Telemetry
  const [osrmRoute, setOsrmRoute] = useState({
    coordinates: [],
    distanceKm: 6.8,
    durationMins: 18,
    isRealRoad: true,
  });

  // Rides State
  const [activeRide, setActiveRide] = useState(null);
  const [allRides, setAllRides] = useState([]);
  const [isLoading, setIsLoading] = useState(false);
  const [incomingRideAlert, setIncomingRideAlert] = useState(null); // For Driver role
  
  // Driver Live Telemetry
  const [driverLocation, setDriverLocation] = useState({
    lat: 12.9716,
    lon: 77.5946,
    available: true,
  });

  // Simulated moving driver along route for live tracking
  const [simulatedDriverPosition, setSimulatedDriverPosition] = useState(null);
  const animIntervalRef = useRef(null);

  // Sync OSRM real road route on pickup/destination changes
  useEffect(() => {
    let isCancelled = false;
    async function fetchOsrm() {
      if (pickup?.lat && destination?.lat) {
        const routeData = await getOsrmRoute(pickup, destination);
        if (!isCancelled && routeData) {
          setOsrmRoute(routeData);
        }
      }
    }
    fetchOsrm();
    return () => {
      isCancelled = true;
    };
  }, [pickup?.lat, pickup?.lon, destination?.lat, destination?.lon]);

  // Sync / refresh rides periodically or on action
  const refreshRides = async () => {
    try {
      const store = getStore();
      setAllRides([...store.rides]);

      if (isPassenger && currentUser) {
        // Find latest active ride for this passenger
        const currentActive = store.rides.find(
          r => r.passengerId === currentUser.id && (r.status === 'BOOKED' || r.status === 'IN_PROGRESS')
        );
        setActiveRide(currentActive || null);
      } else if (isDriver && currentUser) {
        // Find active assigned ride
        const assigned = store.rides.find(
          r => r.driverId === currentUser.id && (r.status === 'BOOKED' || r.status === 'IN_PROGRESS')
        );
        setActiveRide(assigned || null);

        // If driver is available and no assigned ride, look for an unassigned BOOKED ride to alert
        if (!assigned && driverLocation.available) {
          const pendingRide = store.rides.find(r => r.status === 'BOOKED' && !r.driverId);
          if (pendingRide && (!incomingRideAlert || incomingRideAlert.id !== pendingRide.id)) {
            setIncomingRideAlert(pendingRide);
            playSound('ride_requested');
          } else if (!pendingRide) {
            setIncomingRideAlert(null);
          }
        } else {
          setIncomingRideAlert(null);
        }
      } else {
        // Admin sees all
        setActiveRide(null);
      }
    } catch (err) {
      console.error(err);
    }
  };

  useEffect(() => {
    refreshRides();
    const interval = setInterval(refreshRides, 2500);
    return () => clearInterval(interval);
  }, [currentUser, driverLocation.available]);

  // Handle Driver Position Animation along pickup -> destination
  useEffect(() => {
    if (activeRide && activeRide.status === 'IN_PROGRESS') {
      // Animate from pickup towards destination
      let progress = 0;
      const startLat = activeRide.pickupLatitude;
      const startLon = activeRide.pickupLongitude;
      const endLat = activeRide.destinationLatitude;
      const endLon = activeRide.destinationLongitude;

      setSimulatedDriverPosition({ lat: startLat, lon: startLon });

      if (animIntervalRef.current) clearInterval(animIntervalRef.current);

      animIntervalRef.current = setInterval(() => {
        progress += 0.04;
        if (progress >= 1) {
          progress = 1;
          clearInterval(animIntervalRef.current);
        }
        const curLat = startLat + (endLat - startLat) * progress;
        const curLon = startLon + (endLon - startLon) * progress;
        setSimulatedDriverPosition({ lat: curLat, lon: curLon });
      }, 1000);

      return () => {
        if (animIntervalRef.current) clearInterval(animIntervalRef.current);
      };
    } else if (activeRide && activeRide.status === 'BOOKED') {
      // Driver moving towards pickup location
      const pLat = activeRide.pickupLatitude;
      const pLon = activeRide.pickupLongitude;
      setSimulatedDriverPosition({
        lat: pLat + 0.005,
        lon: pLon + 0.005,
      });
    } else {
      setSimulatedDriverPosition(null);
      if (animIntervalRef.current) clearInterval(animIntervalRef.current);
    }
  }, [activeRide?.id, activeRide?.status]);

  // Calculate distance between pickup & drop using OSRM with Haversine fallback
  const getCalculatedDistance = () => {
    if (osrmRoute?.distanceKm && osrmRoute.distanceKm > 0) {
      return osrmRoute.distanceKm;
    }
    const lat1 = pickup.lat;
    const lon1 = pickup.lon;
    const lat2 = destination.lat;
    const lon2 = destination.lon;

    const R = 6371;
    const dLat = (lat2 - lat1) * Math.PI / 180;
    const dLon = (lon2 - lon1) * Math.PI / 180;
    const a =
      Math.sin(dLat / 2) * Math.sin(dLat / 2) +
      Math.cos(lat1 * Math.PI / 180) * Math.cos(lat2 * Math.PI / 180) *
      Math.sin(dLon / 2) * Math.sin(dLon / 2);
    const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
    const d = R * c;
    return Math.max(1.2, Math.round(d * 10) / 10);
  };

  // Passenger actions
  const bookRide = async () => {
    if (!currentUser) {
      addToast('Please login to book a ride', 'error');
      return;
    }

    setIsLoading(true);
    try {
      const distance = getCalculatedDistance();
      const payload = {
        passengerId: currentUser.id,
        pickupAddress: pickup.address,
        pickupLatitude: pickup.lat,
        pickupLongitude: pickup.lon,
        destinationAddress: destination.address,
        destinationLatitude: destination.lat,
        destinationLongitude: destination.lon,
        vehicleType: selectedVehicleType,
        distance,
      };

      const res = await rideApi.createRide(payload);
      setActiveRide(res);
      playSound('ride_requested');
      addToast(`Booking confirmed for ${selectedVehicleType}! Searching for nearest captain...`, 'success');
      
      // Auto-assign mock driver after 3.5 seconds if in demo mode to delight user
      setTimeout(() => {
        const store = getStore();
        const r = store.rides.find(x => x.id === res.id);
        if (r && !r.driverId && r.status === 'BOOKED') {
          // Assign driver 201 (Rajesh)
          r.driverId = 201;
          saveStore(store);
          refreshRides();
          playSound('ride_accepted');
          addToast('Captain Rajesh Kumar accepted your ride! ETA: 3 mins', 'success');
        }
      }, 3500);

      refreshRides();
    } catch (err) {
      addToast(err.message || 'Failed to book ride', 'error');
    } finally {
      setIsLoading(false);
    }
  };

  const cancelActiveRide = async () => {
    if (!activeRide) return;
    setIsLoading(true);
    try {
      await rideApi.cancelRide(activeRide.id);
      addToast('Ride cancelled successfully', 'info');
      setActiveRide(null);
      refreshRides();
    } catch (err) {
      addToast(err.message || 'Failed to cancel ride', 'error');
    } finally {
      setIsLoading(false);
    }
  };

  // Driver actions
  const toggleDriverAvailability = async () => {
    if (!currentUser) return;
    try {
      const newAvail = !driverLocation.available;
      await driverApi.updateAvailability(currentUser.id, newAvail);
      setDriverLocation(prev => ({ ...prev, available: newAvail }));
      addToast(newAvail ? 'You are now ONLINE. Ready for dispatch!' : 'You are now OFFLINE', 'info');
      refreshRides();
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const acceptRideRequest = async (rideId) => {
    if (!currentUser) return;
    setIsLoading(true);
    try {
      await driverApi.acceptRide(currentUser.id, rideId);
      await rideApi.assignDriver(rideId, currentUser.id);
      setIncomingRideAlert(null);
      playSound('ride_accepted');
      addToast('Ride accepted! Navigate to passenger pickup point', 'success');
      refreshRides();
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setIsLoading(false);
    }
  };

  const rejectRideRequest = async (rideId) => {
    if (!currentUser) return;
    try {
      await driverApi.rejectRide(currentUser.id, rideId);
      setIncomingRideAlert(null);
      addToast('Ride rejected', 'info');
    } catch (err) {
      addToast(err.message, 'error');
    }
  };

  const startTrip = async (rideId) => {
    setIsLoading(true);
    try {
      await rideApi.updateRideStatus(rideId, 'IN_PROGRESS');
      playSound('driver_arrived');
      addToast('Trip started! Driving towards destination', 'success');
      refreshRides();
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setIsLoading(false);
    }
  };

  const completeTrip = async (rideId) => {
    setIsLoading(true);
    try {
      const completed = await rideApi.completeRide(rideId);
      playSound('ride_completed');
      addToast('Trip completed! Fare collected', 'success');
      setRatingModalRide(completed);
      refreshRides();
    } catch (err) {
      addToast(err.message, 'error');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <RideContext.Provider
      value={{
        pickup,
        setPickup,
        destination,
        setDestination,
        selectedVehicleType,
        setSelectedVehicleType,
        calculatedDistance: getCalculatedDistance(),
        osrmRoute,
        activeRide,
        allRides,
        isLoading,
        bookRide,
        cancelActiveRide,
        driverLocation,
        toggleDriverAvailability,
        incomingRideAlert,
        acceptRideRequest,
        rejectRideRequest,
        startTrip,
        completeTrip,
        refreshRides,
        simulatedDriverPosition,
      }}
    >
      {children}
    </RideContext.Provider>
  );
};

export const useRide = () => useContext(RideContext);
