package mx.edu.utez.appgps.data.repository

import android.content.Context
import mx.edu.utez.appgps.data.db.AppDatabase
import mx.edu.utez.appgps.data.db.LocationPoint
import mx.edu.utez.appgps.data.db.Trip


class TripRepository(context: Context) {

    private val tripDao = AppDatabase.getDatabase(context).tripDao()

    // Flujos de datos (para que la UI observe)
    fun getAllPoints() = tripDao.getAllLocationPoints()
    fun getAllCompletedTrips() = tripDao.getAllCompletedTrips()

    // Acciones (suspend fun)
    suspend fun startNewTrip(): Long {
        return tripDao.startNewTrip(Trip())
    }

    suspend fun saveLocationPoint(point: LocationPoint) {
        tripDao.insertLocationPoint(point)
    }

    suspend fun stopTripAndAddPhoto(tripId: Long, photoUrl: String, distance: Double) {
        val trip = tripDao.getTripById(tripId)
        trip?.let {
            it.endTime = System.currentTimeMillis()
            it.photolui= photoUrl
            it.distance = distance
            tripDao.updateTrip(it)
        }
    }

    suspend fun deleteTrip(trip: Trip) {
        tripDao.deleteTrip(trip)
    }
}
