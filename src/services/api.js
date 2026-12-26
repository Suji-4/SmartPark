
import axios from "axios";

const api = axios.create({
  baseURL: "http://localhost:8080",
  headers: {
    "Content-Type": "application/json",
  },
});

// Automatically attach JWT to protected API requests
api.interceptors.request.use((config) => {
  const token = sessionStorage.getItem("token");

  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }

  return config;
});

// Authentication API
export const authAPI = {
  login: (credentials) => api.post("/api/auth/login", credentials),
  register: (data) => api.post("/api/auth/register", data),
};

// Payment API
export const paymentAPI = {
  makePayment: (data) => api.post("/api/payments/mock", data),
  getPayment: (paymentId) => api.get(`/api/payments/${paymentId}`),
  getReceipt: (paymentId) => api.get(`/api/payments/${paymentId}/receipt`),
};

// QR API
export const qrAPI = {
  generate: (bookingId) => api.post("/api/qr/generate", { bookingId }),
  validate: (qrToken) => api.post("/api/qr/validate", { qrToken }),
};

// Parking session API
export const sessionAPI = {
  entry: (qrToken) => api.post("/api/sessions/entry", { qrToken }),
  exit: (bookingId) => api.post("/api/sessions/exit", { bookingId }),
  getSession: (bookingId) => api.get(`/api/sessions/${bookingId}`),
};


export const bookingAPI = {
  getBooking: (bookingId) => api.get(`/api/bookings/${bookingId}`),

  getBookingByReference: (reference) =>
    api.get(`/api/bookings/reference/${reference}`),
};

export default api;
