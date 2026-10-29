// Vehicle metadata and helper functions matching UrbanRide backend schema

export const VEHICLE_DETAILS = {
  BIKE: {
    type: 'BIKE',
    name: 'Bike',
    category: '2-Wheeler',
    tagline: 'Fastest commute through city traffic',
    capacity: 1,
    baseFare: 20.0,
    perKmRate: 8.0,
    etaMultiplier: 2.0,
    badge: 'QUICKEST',
    color: '#f9d00f',
    icon: '🏍️',
  },
  AUTO: {
    type: 'AUTO',
    name: 'Auto',
    category: '3-Wheeler',
    tagline: 'Reliable doorstep city travel',
    capacity: 3,
    baseFare: 30.0,
    perKmRate: 12.0,
    etaMultiplier: 2.4,
    badge: 'POPULAR',
    color: '#00e599',
    icon: '🛺',
  },
  CAB: {
    type: 'CAB',
    name: 'Cab',
    category: 'City Compact',
    tagline: 'Comfortable air-conditioned ride',
    capacity: 4,
    baseFare: 50.0,
    perKmRate: 18.0,
    etaMultiplier: 2.8,
    badge: 'COMFORT',
    color: '#3b82f6',
    icon: '🚗',
  },
  CAB_PREMIUM: {
    type: 'CAB_PREMIUM',
    name: 'Cab Premium',
    category: 'Executive Sedan / SUV',
    tagline: 'Spacious ride with top-rated drivers',
    capacity: 6,
    baseFare: 70.0,
    perKmRate: 25.0,
    etaMultiplier: 3.0,
    badge: 'PREMIUM',
    color: '#a855f7',
    icon: '💎',
  },
};

export const calculateEstimatedFare = (vehicleType, distanceKm) => {
  const v = VEHICLE_DETAILS[vehicleType] || VEHICLE_DETAILS.CAB;
  const fare = v.baseFare + (distanceKm * v.perKmRate);
  return Math.round(fare * 100) / 100;
};

export const calculateEstimatedDuration = (distanceKm) => {
  const minutes = Math.round(distanceKm * 2.5) + 3;
  return Math.max(5, minutes);
};

export const formatCurrency = (amount) => {
  if (amount == null || isNaN(amount)) return '₹0';
  return `₹${Number(amount).toFixed(0)}`;
};

export const formatDistance = (km) => {
  if (km == null || isNaN(km)) return '0 km';
  return `${Number(km).toFixed(1)} km`;
};

export const formatDuration = (mins) => {
  if (!mins) return '5 mins';
  if (mins < 60) return `${mins} mins`;
  const hrs = Math.floor(mins / 60);
  const remMins = mins % 60;
  return remMins > 0 ? `${hrs}h ${remMins}m` : `${hrs}h`;
};

export const getStatusMeta = (status) => {
  switch (status) {
    case 'BOOKED':
      return { label: 'Booked', color: 'yellow', desc: 'Driver dispatched' };
    case 'IN_PROGRESS':
      return { label: 'In Progress', color: 'green', desc: 'Heading to destination' };
    case 'COMPLETED':
      return { label: 'Completed', color: 'blue', desc: 'Trip completed successfully' };
    case 'CANCELLED':
      return { label: 'Cancelled', color: 'red', desc: 'Booking was cancelled' };
    default:
      return { label: status || 'Pending', color: 'gray', desc: '' };
  }
};
