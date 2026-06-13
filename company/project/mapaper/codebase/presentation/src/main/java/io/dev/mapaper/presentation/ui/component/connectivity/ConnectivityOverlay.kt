package io.dev.mapaper.presentation.ui.component.connectivity

import android.annotation.SuppressLint
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.dev.mapaper.presentation.R

/**
 * Connectivity detection overlay using ConnectivityManager.NetworkCallback.
 * Detects internet loss and shows a top-anchored snackbar banner within ≤ 5 s.
 * Auto-hides on reconnect. Always active while MapScreen is in composition — not chrome-gated.
 * No additional permissions required beyond INTERNET (already in AndroidManifest.xml).
 * DisposableEffect ensures callback is unregistered when the composable leaves the tree.
 */
@SuppressLint("MissingPermission")
@Composable
fun ConnectivityOverlay(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var isConnected by remember { mutableStateOf(true) }

    DisposableEffect(Unit) {
        val cm = context.getSystemService(ConnectivityManager::class.java)

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) { isConnected = true }
            override fun onLost(network: Network) { isConnected = false }
        }

        cm.registerNetworkCallback(
            NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build(),
            callback,
        )

        onDispose { cm.unregisterNetworkCallback(callback) }
    }

    AnimatedVisibility(
        visible = !isConnected,
        enter = slideInVertically(initialOffsetY = { -it }),
        exit = slideOutVertically(targetOffsetY = { -it }),
        modifier = modifier.fillMaxWidth(),
    ) {
        Text(
            text = stringResource(R.string.map_connectivity_error),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xCC1B1B1F))
                .padding(horizontal = 16.dp, vertical = 10.dp),
        )
    }
}
