// In-Memory Mock Store with LocalStorage Persistence
// Allows testing full end-to-end multi-role flow (Passenger -> Driver -> Admin) seamlessly

const STORAGE_KEY = 'urbanride_mock_store_v1';

const INITIAL_USERS = [
  {
    id: 101,
    name: 'Aarav Sharma',
    email: 'passenger@urbanride.com',
    phone: '+91 98765 43210',
    role: 'PASSENGER',
    createdAt: '2026-09-20T10:00:00',
  },
  {
    id: 201,
    name: 'Rajesh Kumar',
    email: 'driver@urbanride.com',
    phone: '+91 98123 45678',
    role: 'DRIVER',
    createdAt: '2026-09-18T08:30:00',
    rating: 4.92,
    trips: 1420,
    vehicle: {
      id: 501,
      vehicleType: 'BIKE',
      vehicleNumber: 'KA-01-EQ-7788',
      status: 'ACTIVE',
    },
    location: {
      latitude: 12.9716,
      longitude: 77.5946,
      available: true,
    }
  },
  {
    id: 202,
    name: 'Vikram Singh',
    email: 'driver2@urbanride.com',
    phone: '+91 98222 11334',
    role: 'DRIVER',
    createdAt: '2026-09-15T09:15:00',
    rating: 4.88,
    trips: 850,
    vehicle: {
      id: 502,
      vehicleType: 'CAB',
      vehicleNumber: 'KA-05-MB-1234',
      status: 'ACTIVE',
    },
    location: {
      latitude: 12.9750,
      longitude: 77.6050,
      available: true,
    }
  },
  {
    id: 301,
    name: 'Ops Command Central',
    email: 'admin@urbanride.com',
    phone: '+91 80000 90000',
    role: 'ADMIN',
    createdAt: '2026-09-01T00:00:00',
  },
];

const INITIAL_RIDES = [
  {
    id: 1001,
    passengerId: 101,
    driverId: 201,
    pickupAddress: 'Indiranagar 100ft Road, Bengaluru',
    pickupLatitude: 12.9784,
    pickupLongitude: 77.6408,
    destinationAddress: 'Koramangala Sony Signal, Bengaluru',
    destinationLatitude: 12.9352,
    destinationLongitude: 77.6245,
    distance: 5.6,
    estimatedDuration: 18,
    estimatedFare: 64.8,
    finalFare: 64.8,
    vehicleType: 'BIKE',
    status: 'COMPLETED',
    createdAt: '2026-09-24T18:30:00',
    startedAt: '2026-09-24T18:35:00',
    completedAt: '2026-09-24T18:53:00',
  },
  {
    id: 1002,
    passengerId: 101,
    driverId: 202,
    pickupAddress: 'MG Road Metro Station, Bengaluru',
    pickupLatitude: 12.9756,
    pickupLongitude: 77.6066,
    destinationAddress: 'Kempegowda Int. Airport (BLR)',
    destinationLatitude: 13.1986,
    destinationLongitude: 77.7066,
    distance: 34.2,
    estimatedDuration: 55,
    estimatedFare: 665.6,
    finalFare: 665.6,
    vehicleType: 'CAB',
    status: 'COMPLETED',
    createdAt: '2026-09-23T06:15:00',
    startedAt: '2026-09-23T06:20:00',
    completedAt: '2026-09-23T07:15:00',
  }
];

export const getStore = () => {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) return JSON.parse(raw);
  } catch (e) {
    console.error(e);
  }
  const defaultStore = {
    users: INITIAL_USERS,
    rides: INITIAL_RIDES,
    bookings: INITIAL_RIDES.map(r => ({
      id: r.id,
      passengerId: r.passengerId,
      driverId: r.driverId,
      rideId: r.id,
      pickupAddress: r.pickupAddress,
      destinationAddress: r.destinationAddress,
      vehicleType: r.vehicleType,
      status: r.status === 'COMPLETED' ? 'COMPLETED' : 'BOOKED',
      createdAt: r.createdAt,
    })),
    drivers: [
      {
        userId: 201,
        available: true,
        latitude: 12.9716,
        longitude: 77.5946,
        lastLocationUpdate: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
      },
      {
        userId: 202,
        available: true,
        latitude: 12.9750,
        longitude: 77.6050,
        lastLocationUpdate: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
      }
    ],
    vehicles: [
      {
        id: 501,
        userId: 201,
        vehicleType: 'BIKE',
        vehicleNumber: 'KA-01-EQ-7788',
        status: 'ACTIVE',
        createdAt: new Date().toISOString(),
      },
      {
        id: 502,
        userId: 202,
        vehicleType: 'CAB',
        vehicleNumber: 'KA-05-MB-1234',
        status: 'ACTIVE',
        createdAt: new Date().toISOString(),
      }
    ]
  };
  saveStore(defaultStore);
  return defaultStore;
};

export const saveStore = (store) => {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(store));
  } catch (e) {
    console.error(e);
  }
};
