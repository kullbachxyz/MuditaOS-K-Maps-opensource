package net.osmand.plus.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings

/**
 * Der globale Standortschalter.
 *
 * Auf MuditaOS K ist das „Teilen des Standorts" mit einer festen Liste von Systemapps.
 * Eine normale App steht dort nicht drin — für die eigene Berechtigung führt dieser
 * Weg also ins Leere, siehe [openAppSettings].
 */
fun Context.openLocationSettings() {
    val locationSettingsIntent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
    this.startActivity(locationSettingsIntent)
}

/**
 * Die Detailseite dieser App in den Systemeinstellungen — der einzige Weg zurück,
 * wenn der Nutzer die Berechtigung dauerhaft abgelehnt hat und `requestPermissions`
 * deshalb keinen Dialog mehr zeigt.
 */
fun Context.openAppSettings() {
    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        .setData(Uri.fromParts("package", packageName, null))
    this.startActivity(intent)
}
