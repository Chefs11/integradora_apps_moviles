package mx.edu.utez.appgps.ui.tracking

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import mx.edu.utez.appgps.viewmodel.MapViewModel

@Composable
fun MapScreen(
    viewModel: MapViewModel = viewModel()
) {
    val allPoints by viewModel.allTripPoints.collectAsState()

    // Coordenadas de la UTEZ
    val utezCoordinates = LatLng(18.8513, -99.20107)

    // Estado para controlar la posición y animación de la cámara del mapa
    val cameraPositionState = rememberCameraPositionState {
        // La cámara se inicializa en la UTEZ con un zoom cercano
        position = CameraPosition.fromLatLngZoom(utezCoordinates, 17f)
    }

    // Este efecto se ejecuta si no hay puntos y centra el mapa en la UTEZ
    LaunchedEffect(allPoints) {
        if (allPoints.isEmpty()) {
            cameraPositionState.animate(
                com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(utezCoordinates, 17f)
            )
        } else {
            allPoints.lastOrNull()?.let { lastPoint ->
                val lastLatLng = LatLng(lastPoint.latitude, lastPoint.longitude)
                // Anima la cámara suavemente a la última ubicación conocida
                cameraPositionState.animate(
                    com.google.android.gms.maps.CameraUpdateFactory.newLatLngZoom(lastLatLng, 17f),
                    durationMs = 1500
                )
            }
        }
    }

    // El componente principal de Google Maps para Compose
    GoogleMap(
        modifier = Modifier.fillMaxSize(),
        cameraPositionState = cameraPositionState
    ) {
        // Agrupamos los puntos por su ID de viaje
        val pointsByTrip = allPoints.groupBy { it.tripId }

        // Dibujamos una Polyline para cada grupo de puntos (cada viaje)
        pointsByTrip.forEach { (_, points) ->
            if (points.size >= 2) {
                val tripCoordinates = points.map { point ->
                    LatLng(point.latitude, point.longitude)
                }
                Polyline(
                    points = tripCoordinates,
                    color = Color.Black, // La línea seguirá siendo negra
                    width = 12f
                )
            }
        }
    }
}