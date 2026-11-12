import api from './client'

const data = (res) => res.data

// ---- Browsing (public) ----
export const getCities = () => api.get('/cities').then(data)
export const getMovies = (cityId) =>
  api.get('/movies', { params: cityId ? { cityId } : {} }).then(data)
export const getShows = (movieId, cityId, date) =>
  api.get('/shows', { params: { movieId, cityId, date } }).then(data)
export const getSeatMap = (showId) => api.get(`/shows/${showId}/seats`).then(data)
export const getTheaters = (cityId) => api.get('/theaters', { params: { cityId } }).then(data)
export const getScreens = (theaterId) => api.get(`/theaters/${theaterId}/screens`).then(data)

// ---- Bookings (logged in) ----
export const holdSeats = (showId, seatIds) =>
  api.post('/bookings/hold', { showId, seatIds }).then(data)
export const getBooking = (ref) => api.get(`/bookings/${ref}`).then(data)
export const cancelBooking = (ref) => api.delete(`/bookings/${ref}`)
export const getMyBookings = () => api.get('/bookings/my').then(data)

// ---- Payments (Phase 5 backend) ----
export const createOrder = (bookingRef) =>
  api.post('/payments/create-order', { bookingRef }).then(data)
export const verifyPayment = (body) => api.post('/payments/verify', body).then(data)

// ---- Admin ----
export const adminAddMovie = (body) => api.post('/admin/movies', body).then(data)
export const adminAddTheater = (body) => api.post('/admin/theaters', body).then(data)
export const adminAddScreen = (body) => api.post('/admin/screens', body).then(data)
export const adminAddShow = (body) => api.post('/admin/shows', body).then(data)

// Turn any error into a sentence a user can act on
export function errorMessage(e, fallback = 'Something went wrong. Please try again.') {
  if (e?.response?.data?.error) return e.response.data.error
  if (e?.response) return fallback
  if (e?.isAxiosError) return 'Can’t reach the server. Check that the backend is running.'
  return e?.message || fallback
}
