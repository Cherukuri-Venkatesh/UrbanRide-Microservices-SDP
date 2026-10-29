// Central API Client supporting both real Spring Boot Microservices and local state sync
import { getStore, saveStore } from './mockData';
import { calculateEstimatedFare, calculateEstimatedDuration } from '../utils/formatters';

const DEFAULT_GATEWAY_URL = 'http://localhost:8000';

let currentGatewayUrl = localStorage.getItem('urbanride_api_url') || DEFAULT_GATEWAY_URL;
let forceMockMode = localStorage.getItem('urbanride_force_mock') === 'true';

export const getApiUrl = () => currentGatewayUrl;
export const setApiUrl = (url) => {
  currentGatewayUrl = url;
  localStorage.setItem('urbanride_api_url', url);
};

export const isForceMock = () => forceMockMode;
export const setForceMock = (val) => {
  forceMockMode = val;
  localStorage.setItem('urbanride_force_mock', val ? 'true' : 'false');
};

const getAuthToken = () => {
  return localStorage.getItem('urbanride_token');
};

export const checkGatewayHealth = async () => {
  if (forceMockMode) return false;
  try {
    const controller = new AbortController();
    const id = setTimeout(() => controller.abort(), 1200);
    const res = await fetch(`${currentGatewayUrl}/actuator/info`, {
      method: 'GET',
      signal: controller.signal,
    });
    clearTimeout(id);
    return res.status < 500;
  } catch (e) {
    return false;
  }
};

// Generic HTTP fetch with token and fallback
async function request(endpoint, options = {}, mockHandler) {
  if (!forceMockMode) {
    const token = getAuthToken();
    const headers = {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...(options.headers || {}),
    };

    try {
      const controller = new AbortController();
      const timeoutId = setTimeout(() => controller.abort(), 4000);
      const res = await fetch(`${currentGatewayUrl}${endpoint}`, {
        ...options,
        headers,
        signal: controller.signal,
      });
      clearTimeout(timeoutId);

      if (res.ok) {
        if (res.status === 204) return null;
        const text = await res.text();
        try {
          return JSON.parse(text);
        } catch {
          return { message: text };
        }
      } else {
        const errJson = await res.json().catch(() => null);
        const errorMsg = errJson?.message || errJson?.error || `Request failed (${res.status})`;
        if (res.status === 401 || res.status === 403) {
          throw new Error(errorMsg);
        }
        if (mockHandler) {
          console.warn(`[UrbanRide API] Server error on ${endpoint}. Using local state sync.`);
          return await mockHandler();
        }
        throw new Error(errorMsg);
      }
    } catch (err) {
      if (mockHandler) {
        console.info(`[UrbanRide API] Gateway offline (${err.message}). Using local state sync.`);
        return await mockHandler();
      }
      throw err;
    }
  }

  if (mockHandler) {
    return await mockHandler();
  }
  throw new Error('Endpoint not implemented in mock mode');
}

/* ==========================================================================
   USER CONTROLLER APIS (/users/**)
   ========================================================================== */

export const authApi = {
  login: async (email, password) => {
    return request(
      '/users/login',
      {
        method: 'POST',
        body: JSON.stringify({ email, password }),
      },
      async () => {
        const store = getStore();
        const user = store.users.find(u => u.email.toLowerCase() === email.toLowerCase());
        if (!user) {
          throw new Error('Invalid email or password');
        }
        const mockToken = `mock_jwt_${user.id}_${user.role}_${Date.now()}`;
        return { token: mockToken, user };
      }
    );
  },

  register: async (userData) => {
    return request(
      '/users/add',
      {
        method: 'POST',
        body: JSON.stringify(userData),
      },
      async () => {
        const store = getStore();
        if (store.users.some(u => u.email.toLowerCase() === userData.email.toLowerCase())) {
          throw new Error('Email already exists');
        }
        const newUser = {
          id: Date.now(),
          name: userData.name,
          email: userData.email,
          phone: userData.phone,
          role: userData.role || 'PASSENGER',
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString(),
        };
        store.users.push(newUser);
        saveStore(store);
        return newUser;
      }
    );
  },

  getUserById: async (id) => {
    return request(
      `/users/display/${id}`,
      { method: 'GET' },
      async () => {
        const store = getStore();
        const user = store.users.find(u => u.id === Number(id));
        if (!user) throw new Error('User not found');
        return user;
      }
    );
  },

  updateUser: async (id, userData) => {
    return request(
      `/users/update/${id}`,
      {
        method: 'PUT',
        body: JSON.stringify(userData),
      },
      async () => {
        const store = getStore();
        const user = store.users.find(u => u.id === Number(id));
        if (!user) throw new Error('User not found');
        if (userData.name) user.name = userData.name;
        if (userData.email) user.email = userData.email;
        if (userData.phone) user.phone = userData.phone;
        user.updatedAt = new Date().toISOString();
        saveStore(store);
        return user;
      }
    );
  },

  deleteUser: async (id) => {
    return request(
      `/users/delete/${id}`,
      { method: 'DELETE' },
      async () => {
        const store = getStore();
        store.users = store.users.filter(u => u.id !== Number(id));
        saveStore(store);
        return true;
      }
    );
  },

  getAllUsers: async () => {
    return request(
      '/users/displayall',
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.users;
      }
    );
  },

  getAllPassengers: async () => {
    return request(
      '/users/displaypassengers',
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.users.filter(u => u.role === 'PASSENGER');
      }
    );
  },

  getAllDrivers: async () => {
    return request(
      '/users/displaydrivers',
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.users.filter(u => u.role === 'DRIVER');
      }
    );
  },

  getUsersByRole: async (role) => {
    return request(
      `/users/displaybyrole/${role}`,
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.users.filter(u => u.role?.toUpperCase() === role?.toUpperCase());
      }
    );
  },
};

/* ==========================================================================
   BOOKING CONTROLLER APIS (/bookings/**)
   ========================================================================== */

export const bookingApi = {
  createBooking: async (bookingData) => {
    return request(
      '/bookings/add',
      {
        method: 'POST',
        body: JSON.stringify(bookingData),
      },
      async () => {
        const store = getStore();
        const newBooking = {
          id: Date.now(),
          passengerId: bookingData.passengerId,
          driverId: null,
          rideId: null,
          pickupAddress: bookingData.pickupAddress,
          destinationAddress: bookingData.destinationAddress,
          vehicleType: bookingData.vehicleType,
          status: 'BOOKED',
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString(),
        };
        store.bookings.unshift(newBooking);
        saveStore(store);
        return newBooking;
      }
    );
  },

  getBookingById: async (id) => {
    return request(
      `/bookings/display/${id}`,
      { method: 'GET' },
      async () => {
        const store = getStore();
        const b = store.bookings.find(x => x.id === Number(id));
        if (!b) throw new Error('Booking not found');
        return b;
      }
    );
  },

  getBookingsByPassenger: async (passengerId) => {
    return request(
      `/bookings/displaybypassenger/${passengerId}`,
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.bookings.filter(b => b.passengerId === Number(passengerId));
      }
    );
  },

  getAllBookings: async () => {
    return request(
      '/bookings/displayall',
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.bookings;
      }
    );
  },

  updateBookingStatus: async (id, status) => {
    return request(
      `/bookings/updatestatus/${id}`,
      {
        method: 'PUT',
        body: JSON.stringify({ status }),
      },
      async () => {
        const store = getStore();
        const b = store.bookings.find(x => x.id === Number(id));
        if (!b) throw new Error('Booking not found');
        b.status = status;
        b.updatedAt = new Date().toISOString();
        saveStore(store);
        return b;
      }
    );
  },

  cancelBooking: async (id) => {
    return request(
      `/bookings/cancel/${id}`,
      { method: 'PUT' },
      async () => {
        const store = getStore();
        const b = store.bookings.find(x => x.id === Number(id));
        if (!b) throw new Error('Booking not found');
        b.status = 'CANCELLED';
        b.updatedAt = new Date().toISOString();
        saveStore(store);
        return b;
      }
    );
  },

  updateBookingRideDetails: async (id, driverId, rideId) => {
    return request(
      `/bookings/updateridedetails/${id}`,
      {
        method: 'PUT',
        body: JSON.stringify({ driverId, rideId }),
      },
      async () => {
        const store = getStore();
        const b = store.bookings.find(x => x.id === Number(id));
        if (!b) throw new Error('Booking not found');
        b.driverId = driverId;
        b.rideId = rideId;
        b.updatedAt = new Date().toISOString();
        saveStore(store);
        return b;
      }
    );
  },

  getBookingsByLocation: async ({ pickup, destination, query } = {}) => {
    const params = new URLSearchParams();
    if (pickup) params.append('pickup', pickup);
    if (destination) params.append('destination', destination);
    if (query) params.append('query', query);
    const queryString = params.toString() ? `?${params.toString()}` : '';

    return request(
      `/bookings/displaybyaddress${queryString}`,
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.bookings.filter(b => {
          if (query) {
            const q = query.toLowerCase();
            return b.pickupAddress?.toLowerCase().includes(q) || b.destinationAddress?.toLowerCase().includes(q);
          }
          let matches = true;
          if (pickup) matches = matches && b.pickupAddress?.toLowerCase().includes(pickup.toLowerCase());
          if (destination) matches = matches && b.destinationAddress?.toLowerCase().includes(destination.toLowerCase());
          return matches;
        });
      }
    );
  },

  updateBooking: async (id, bookingData) => {
    return request(
      `/bookings/update/${id}`,
      {
        method: 'PUT',
        body: JSON.stringify(bookingData),
      },
      async () => {
        const store = getStore();
        const b = store.bookings.find(x => x.id === Number(id));
        if (!b) throw new Error('Booking not found');
        Object.assign(b, bookingData);
        b.updatedAt = new Date().toISOString();
        saveStore(store);
        return b;
      }
    );
  },

  deleteBooking: async (id) => {
    return request(
      `/bookings/delete/${id}`,
      { method: 'DELETE' },
      async () => {
        const store = getStore();
        store.bookings = store.bookings.filter(x => x.id !== Number(id));
        saveStore(store);
        return true;
      }
    );
  }
};

/* ==========================================================================
   RIDE CONTROLLER APIS (/ride/**)
   ========================================================================== */

export const rideApi = {
  createRide: async (rideData) => {
    return request(
      '/ride/add',
      {
        method: 'POST',
        body: JSON.stringify(rideData),
      },
      async () => {
        const store = getStore();
        const distance = rideData.distance || 6.4;
        const estFare = calculateEstimatedFare(rideData.vehicleType, distance);
        const estDuration = calculateEstimatedDuration(distance);

        const newRide = {
          id: Date.now(),
          passengerId: rideData.passengerId || 101,
          driverId: null,
          pickupAddress: rideData.pickupAddress,
          pickupLatitude: rideData.pickupLatitude,
          pickupLongitude: rideData.pickupLongitude,
          destinationAddress: rideData.destinationAddress,
          destinationLatitude: rideData.destinationLatitude,
          destinationLongitude: rideData.destinationLongitude,
          distance: distance,
          estimatedDuration: estDuration,
          estimatedFare: estFare,
          finalFare: null,
          vehicleType: rideData.vehicleType,
          status: 'BOOKED',
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString(),
          startedAt: null,
          completedAt: null,
        };

        store.rides.unshift(newRide);

        // Also create synchronized booking entry
        store.bookings.unshift({
          id: newRide.id,
          passengerId: newRide.passengerId,
          driverId: null,
          rideId: newRide.id,
          pickupAddress: newRide.pickupAddress,
          destinationAddress: newRide.destinationAddress,
          vehicleType: newRide.vehicleType,
          status: 'BOOKED',
          createdAt: newRide.createdAt,
          updatedAt: newRide.updatedAt,
        });

        saveStore(store);
        return newRide;
      }
    );
  },

  getRideById: async (id) => {
    return request(
      `/ride/display/${id}`,
      { method: 'GET' },
      async () => {
        const store = getStore();
        const ride = store.rides.find(r => r.id === Number(id));
        if (!ride) throw new Error('Ride not found');
        return ride;
      }
    );
  },

  getRidesByPassenger: async (passengerId) => {
    return request(
      `/ride/displaybypassenger/${passengerId}`,
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.rides.filter(r => r.passengerId === Number(passengerId));
      }
    );
  },

  getAllRides: async () => {
    return request(
      '/ride/displayall',
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.rides;
      }
    );
  },

  assignDriver: async (rideId, driverId) => {
    return request(
      `/ride/assigndriver/${rideId}?driverId=${driverId}`,
      {
        method: 'PUT',
        body: JSON.stringify({ driverId }),
      },
      async () => {
        const store = getStore();
        const ride = store.rides.find(r => r.id === Number(rideId));
        if (!ride) throw new Error('Ride not found');
        ride.driverId = Number(driverId);
        ride.updatedAt = new Date().toISOString();

        // Sync booking
        const booking = store.bookings.find(b => b.rideId === Number(rideId) || b.id === Number(rideId));
        if (booking) {
          booking.driverId = Number(driverId);
          booking.updatedAt = new Date().toISOString();
        }

        saveStore(store);
        return ride;
      }
    );
  },

  updateRideStatus: async (rideId, status) => {
    return request(
      `/ride/updatestatus/${rideId}`,
      {
        method: 'PUT',
        body: JSON.stringify({ status }),
      },
      async () => {
        const store = getStore();
        const ride = store.rides.find(r => r.id === Number(rideId));
        if (!ride) throw new Error('Ride not found');
        ride.status = status;
        if (status === 'IN_PROGRESS' && !ride.startedAt) {
          ride.startedAt = new Date().toISOString();
        }
        ride.updatedAt = new Date().toISOString();

        const booking = store.bookings.find(b => b.rideId === Number(rideId) || b.id === Number(rideId));
        if (booking) {
          booking.status = status;
          booking.updatedAt = new Date().toISOString();
        }

        saveStore(store);
        return ride;
      }
    );
  },

  cancelRide: async (rideId) => {
    return request(
      `/ride/cancel/${rideId}`,
      { method: 'PUT' },
      async () => {
        const store = getStore();
        const ride = store.rides.find(r => r.id === Number(rideId));
        if (!ride) throw new Error('Ride not found');
        ride.status = 'CANCELLED';
        ride.updatedAt = new Date().toISOString();

        const booking = store.bookings.find(b => b.rideId === Number(rideId) || b.id === Number(rideId));
        if (booking) {
          booking.status = 'CANCELLED';
          booking.updatedAt = new Date().toISOString();
        }

        saveStore(store);
        return ride;
      }
    );
  },

  completeRide: async (rideId) => {
    return request(
      `/ride/complete/${rideId}`,
      { method: 'PUT' },
      async () => {
        const store = getStore();
        const ride = store.rides.find(r => r.id === Number(rideId));
        if (!ride) throw new Error('Ride not found');
        ride.status = 'COMPLETED';
        ride.completedAt = new Date().toISOString();
        ride.finalFare = ride.estimatedFare;
        ride.updatedAt = new Date().toISOString();

        const booking = store.bookings.find(b => b.rideId === Number(rideId) || b.id === Number(rideId));
        if (booking) {
          booking.status = 'COMPLETED';
          booking.updatedAt = new Date().toISOString();
        }

        saveStore(store);
        return ride;
      }
    );
  },

  updateRide: async (rideId, rideData) => {
    return request(
      `/ride/update/${rideId}`,
      {
        method: 'PUT',
        body: JSON.stringify(rideData),
      },
      async () => {
        const store = getStore();
        const ride = store.rides.find(r => r.id === Number(rideId));
        if (!ride) throw new Error('Ride not found');
        Object.assign(ride, rideData);
        ride.updatedAt = new Date().toISOString();
        saveStore(store);
        return ride;
      }
    );
  },

  deleteRide: async (rideId) => {
    return request(
      `/ride/delete/${rideId}`,
      { method: 'DELETE' },
      async () => {
        const store = getStore();
        store.rides = store.rides.filter(r => r.id !== Number(rideId));
        saveStore(store);
        return true;
      }
    );
  },

  getRidesByLocation: async ({ pickup, destination, query } = {}) => {
    const params = new URLSearchParams();
    if (pickup) params.append('pickup', pickup);
    if (destination) params.append('destination', destination);
    if (query) params.append('query', query);
    const queryString = params.toString() ? `?${params.toString()}` : '';

    return request(
      `/ride/displaybyaddress${queryString}`,
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.rides.filter(r => {
          if (query) {
            const q = query.toLowerCase();
            return r.pickupAddress?.toLowerCase().includes(q) || r.destinationAddress?.toLowerCase().includes(q);
          }
          let matches = true;
          if (pickup) matches = matches && r.pickupAddress?.toLowerCase().includes(pickup.toLowerCase());
          if (destination) matches = matches && r.destinationAddress?.toLowerCase().includes(destination.toLowerCase());
          return matches;
        });
      }
    );
  },

  getRidesByDriver: async (driverId) => {
    return request(
      `/ride/displaybydriver/${driverId}`,
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.rides.filter(r => r.driverId === Number(driverId));
      }
    );
  }
};

/* ==========================================================================
   DRIVER CONTROLLER APIS (/api/drivers/**)
   ========================================================================== */

export const driverApi = {
  createDriver: async (userId = null) => {
    const endpoint = userId ? `/api/drivers/add?userId=${userId}` : '/api/drivers/add';
    return request(
      endpoint,
      { method: 'POST' },
      async () => {
        return { message: 'Driver created successfully' };
      }
    );
  },

  getAllDrivers: async () => {
    return request(
      '/api/drivers/displayall',
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.drivers;
      }
    );
  },

  deleteDriver: async (id) => {
    return request(
      `/api/drivers/delete/${id}`,
      { method: 'DELETE' },
      async () => {
        const store = getStore();
        store.drivers = store.drivers.filter(d => d.userId !== Number(id));
        saveStore(store);
        return true;
      }
    );
  },

  getDriverById: async (id) => {
    return request(
      `/api/drivers/display/${id}`,
      { method: 'GET' },
      async () => {
        const store = getStore();
        let driver = store.drivers.find(d => d.userId === Number(id));
        if (!driver) {
          driver = {
            userId: Number(id),
            available: true,
            latitude: 12.9716,
            longitude: 77.5946,
            lastLocationUpdate: new Date().toISOString(),
            updatedAt: new Date().toISOString(),
          };
          store.drivers.push(driver);
          saveStore(store);
        }
        return driver;
      }
    );
  },

  updateDriver: async (id, data) => {
    return request(
      `/api/drivers/update/${id}`,
      {
        method: 'PUT',
        body: JSON.stringify(data),
      },
      async () => {
        const store = getStore();
        let driver = store.drivers.find(d => d.userId === Number(id));
        if (driver) {
          Object.assign(driver, data);
          driver.updatedAt = new Date().toISOString();
          saveStore(store);
          return driver;
        }
        throw new Error('Driver not found');
      }
    );
  },

  updateAvailability: async (id, available) => {
    return request(
      `/api/drivers/updateavailability/${id}`,
      {
        method: 'PUT',
        body: JSON.stringify({ available }),
      },
      async () => {
        const store = getStore();
        const driver = store.drivers.find(d => d.userId === Number(id));
        if (driver) {
          driver.available = available;
          driver.updatedAt = new Date().toISOString();
          saveStore(store);
          return driver;
        }
        throw new Error('Driver not found');
      }
    );
  },

  updateLocation: async (id, latitude, longitude) => {
    return request(
      `/api/drivers/updatelocation/${id}`,
      {
        method: 'PUT',
        body: JSON.stringify({ latitude, longitude }),
      },
      async () => {
        const store = getStore();
        const driver = store.drivers.find(d => d.userId === Number(id));
        if (driver) {
          driver.latitude = latitude;
          driver.longitude = longitude;
          driver.lastLocationUpdate = new Date().toISOString();
          saveStore(store);
          return driver;
        }
        throw new Error('Driver not found');
      }
    );
  },

  getNearbyDrivers: async (lat, lon, radius = 10.0) => {
    return request(
      `/api/drivers/nearby?lat=${lat}&lon=${lon}&radius=${radius}`,
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.drivers.filter(d => d.available);
      }
    );
  },

  getVehicles: async (driverId) => {
    return request(
      `/api/drivers/${driverId}/vehicles/displayall`,
      { method: 'GET' },
      async () => {
        const store = getStore();
        return store.vehicles.filter(v => v.userId === Number(driverId));
      }
    );
  },

  getVehicleById: async (driverId, vehicleId) => {
    return request(
      `/api/drivers/${driverId}/vehicles/display/${vehicleId}`,
      { method: 'GET' },
      async () => {
        const store = getStore();
        const v = store.vehicles.find(x => x.id === Number(vehicleId) && x.userId === Number(driverId));
        if (!v) throw new Error('Vehicle not found');
        return v;
      }
    );
  },

  addVehicle: async (driverId, vehicleData) => {
    return request(
      `/api/drivers/${driverId}/vehicles/add`,
      {
        method: 'POST',
        body: JSON.stringify(vehicleData),
      },
      async () => {
        const store = getStore();
        const newVehicle = {
          id: Date.now(),
          userId: Number(driverId),
          vehicleType: vehicleData.vehicleType,
          vehicleNumber: vehicleData.vehicleNumber,
          status: 'ACTIVE',
          createdAt: new Date().toISOString(),
          updatedAt: new Date().toISOString(),
        };
        store.vehicles.push(newVehicle);
        saveStore(store);
        return newVehicle;
      }
    );
  },

  updateVehicle: async (driverId, vehicleId, vehicleData) => {
    return request(
      `/api/drivers/${driverId}/vehicles/update/${vehicleId}`,
      {
        method: 'PUT',
        body: JSON.stringify(vehicleData),
      },
      async () => {
        const store = getStore();
        const v = store.vehicles.find(x => x.id === Number(vehicleId));
        if (!v) throw new Error('Vehicle not found');
        if (vehicleData.vehicleNumber) v.vehicleNumber = vehicleData.vehicleNumber;
        if (vehicleData.vehicleType) v.vehicleType = vehicleData.vehicleType;
        v.updatedAt = new Date().toISOString();
        saveStore(store);
        return v;
      }
    );
  },

  activateVehicle: async (driverId, vehicleId) => {
    return request(
      `/api/drivers/${driverId}/vehicles/activate/${vehicleId}`,
      { method: 'PUT' },
      async () => {
        const store = getStore();
        const v = store.vehicles.find(veh => veh.id === Number(vehicleId));
        if (v) v.status = 'ACTIVE';
        saveStore(store);
        return v;
      }
    );
  },

  deactivateVehicle: async (driverId, vehicleId) => {
    return request(
      `/api/drivers/${driverId}/vehicles/deactivate/${vehicleId}`,
      { method: 'PUT' },
      async () => {
        const store = getStore();
        const v = store.vehicles.find(veh => veh.id === Number(vehicleId));
        if (v) v.status = 'INACTIVE';
        saveStore(store);
        return v;
      }
    );
  },

  deleteVehicle: async (driverId, vehicleId) => {
    return request(
      `/api/drivers/${driverId}/vehicles/delete/${vehicleId}`,
      { method: 'DELETE' },
      async () => {
        const store = getStore();
        store.vehicles = store.vehicles.filter(v => v.id !== Number(vehicleId));
        saveStore(store);
        return true;
      }
    );
  },


  acceptRide: async (driverId, rideId) => {
    return request(
      `/api/drivers/accept/${driverId}?rideId=${rideId}`,
      { method: 'PUT' },
      async () => {
        const store = getStore();
        const ride = store.rides.find(r => r.id === Number(rideId));
        if (ride) {
          ride.driverId = Number(driverId);
          ride.updatedAt = new Date().toISOString();
        }
        const b = store.bookings.find(x => x.rideId === Number(rideId) || x.id === Number(rideId));
        if (b) {
          b.driverId = Number(driverId);
          b.updatedAt = new Date().toISOString();
        }
        saveStore(store);
        return { userId: driverId, available: false };
      }
    );
  },

  rejectRide: async (driverId, rideId) => {
    return request(
      `/api/drivers/reject/${driverId}?rideId=${rideId}`,
      { method: 'PUT' },
      async () => {
        return { userId: driverId, available: true };
      }
    );
  }
};
