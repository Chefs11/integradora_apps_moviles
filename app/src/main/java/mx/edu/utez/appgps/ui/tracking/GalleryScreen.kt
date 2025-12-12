package mx.edu.utez.appgps.ui.tracking

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import mx.edu.utez.appgps.data.db.Trip
import mx.edu.utez.appgps.viewmodel.GalleryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun GalleryScreen(
    viewModel: GalleryViewModel = viewModel()
) {
    val trips by viewModel.completedTrips.collectAsState()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp)
    ) {
        items(trips) { trip ->
            TripPhotoCard(
                trip = trip,
                onDelete = { viewModel.deleteTrip(trip) } // Pass the delete function
            )
        }
    }
}

@Composable
fun TripPhotoCard(trip: Trip, onDelete: () -> Unit) { // Add onDelete lambda
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Column {
            // AsyncImage (de Coil) carga la imagen desde la URI
            AsyncImage(
                model = trip.photolui?.let { Uri.parse(it) },
                contentDescription = "Foto del viaje ${trip.id}",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp),
                contentScale = ContentScale.Crop
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Viaje #${trip.id}",
                    style = MaterialTheme.typography.titleLarge
                )
                IconButton(onClick = onDelete) { // Delete button
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar viaje")
                }
            }
            Text(
                text = "Distancia: ${trip.distance.toDistanceString()}", // Muestra la distancia
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Text(
                text = "Finalizado: ${trip.endTime?.toFormattedDate()}",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

// Function helper para formatear la fecha
fun Long.toFormattedDate(): String {
    val date = Date(this)
    val format = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return format.format(date)
}

// Function helper para formatear la distancia
fun Double.toDistanceString(): String {
    return if (this < 1000) {
        "%.1f metros".format(this)
    } else {
        "%.2f km".format(this / 1000)
    }
}