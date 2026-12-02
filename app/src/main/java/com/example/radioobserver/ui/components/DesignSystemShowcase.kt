package com.example.radioobserver.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.radioobserver.core.radio.model.RadioType
import com.example.radioobserver.ui.theme.DeckNumerals
import com.example.radioobserver.ui.theme.RadioObserverTheme

/**
 * UX-01 PREVIEW DEFINITIONS (source-level, deterministic synthetic data).
 *
 * The project does not depend on `ui-tooling-preview`, and UX-01 is not authorized
 * to add dependencies, so these are plain composables intended to be rendered in
 * Android Studio via a temporary preview wrapper (or inspected in a test activity).
 * They are NOT screenshots and no on-device rendering is claimed. Every sample uses
 * fake labels only: no real SSIDs, MAC/BSSID values, record ids or device data.
 */
@Composable
fun DesignSystemShowcase() {
    RadioObserverTheme(darkTheme = true) {
        Surface(color = MaterialTheme.colorScheme.background) {
            Column(
                modifier = Modifier.padding(Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md),
            ) {
                Text("Control panel", style = MaterialTheme.typography.headlineSmall)
                Text("Observe", style = MaterialTheme.typography.titleMedium)

                // Surface hierarchy
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(Spacing.md), verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        SectionHeader("Session", description = "Time-limited, foreground")
                        StatisticRow("Bluetooth", "Aktif")
                        StatisticRow("Records", "12")
                    }
                }

                // Radio source badges
                ActionRow {
                    RadioSourceBadge(RadioType.BLE)
                    RadioSourceBadge(RadioType.WIFI)
                    StatusPill("Eski", PillKind.STALE)
                }

                // Status banners
                StatusBanner("Ready", PillKind.NEUTRAL, detail = "No session started.")
                StatusBanner("Observing", PillKind.ACTIVE, detail = "Time left: 08:41")
                StatusBanner("Permission required", PillKind.ATTENTION, detail = "Nearby devices permission not granted.")
                StatusBanner("Error", PillKind.ERROR, detail = "The session stopped unexpectedly.")
                StatusBanner("Time expired", PillKind.WARNING, detail = "The session ended at its time limit.")

                // Action hierarchy
                ActionRow {
                    Button(onClick = {}, modifier = Modifier.weight(1f)) { Text("Start") }
                    OutlinedButton(onClick = {}) { Text("Settings") }
                }

                // Statistics
                ActionRow {
                    StatBlock("12", "Records")
                    StatBlock("7", "Bluetooth")
                    StatBlock("5", "Wi-Fi")
                }
                Text("12", style = DeckNumerals.numeric)

                EmptyState("No records match this filter.")
            }
        }
    }
}

/**
 * Preview definitions for the UX-01 completion components. Synthetic Turkish labels only;
 * no device data, no scanning. Rendered only in a preview host (source-level definitions).
 */
@Composable
fun CompactRowPreviewSample() {
    val fresh = ObservationRowMapping.model(
        isBluetooth = true, primaryText = "BLE-4C21", metadata = "Apple · known manufacturer",
        isFresh = true, isCached = false, ageKnown = true, favorite = true, enabled = true,
    )
    val stale = ObservationRowMapping.model(
        isBluetooth = false, primaryText = null, metadata = "Cached result",
        isFresh = true, isCached = true, ageKnown = true, favorite = false, enabled = false,
    )
    RadioObserverTheme {
        Surface {
            Column {
                CompactObservationRow(model = fresh, unknownLabel = "Ad bilinmiyor", onOpen = {}, onToggleFavorite = {})
                CompactObservationRow(model = stale, unknownLabel = "Ad bilinmiyor", onOpen = {})
            }
        }
    }
}

@Composable
fun StateSurfacePreviewSample() {
    RadioObserverTheme {
        Surface {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                StateSurface(model = StateSurfaces.empty("No records in this view."))
                StateSurface(model = StateSurfaces.permissionRequired("Permission is required to scan.", "Grant permission"))
                StateSurface(model = StateSurfaces.error("Read failed.", "Try again"))
                StateSurface(model = StateSurfaces.loading())
            }
        }
    }
}

@Composable
fun ConfirmDialogPreviewSample() {
    RadioObserverTheme {
        ConfirmActionDialog(
            title = "Delete record",
            explanation = "This record will be permanently deleted. This cannot be undone.",
            confirmLabel = "Sil",
            cancelLabel = "Cancel",
            onConfirm = {}, onCancel = {}, onDismissRequest = {},
            destructive = true,
        )
    }
}
