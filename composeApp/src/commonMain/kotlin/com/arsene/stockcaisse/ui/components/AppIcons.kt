package com.arsene.stockcaisse.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

/**
 * Self-contained Material 24x24 vector icons in commonMain.
 * Eliminates the 45 MB material-icons-extended JAR to keep CI builds fast,
 * memory-safe, and produce smaller Android APK & Windows EXE binaries.
 */
object AppIcons {
    private fun vec(name: String, pathData: String): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        addPath(
            pathData = PathParser().parsePathString(pathData).toNodes(),
            fill = SolidColor(Color.Black)
        )
    }.build()

    val Add: ImageVector by lazy {
        vec("Add", "M19,13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z")
    }

    val AddBox: ImageVector by lazy {
        vec("AddBox", "M19,3H5C3.89,3 3,3.9 3,5v14c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2V5C21,3.9 20.1,3 19,3z M17,13h-4v4h-2v-4H7v-2h4V7h2v4h4V13z")
    }

    val AddShoppingCart: ImageVector by lazy {
        vec("AddShoppingCart", "M11,9h2V6h3V4h-3V1h-2v3H8v2h3v3z M7,18c-1.1,0 -1.99,0.9 -1.99,2S5.9,22 7,22s2,-0.9 2,-2 -0.9,-2 -2,-2z M17,18c-1.1,0 -1.99,0.9 -1.99,2s0.89,2 1.99,2 2,-0.9 2,-2 -0.9,-2 -2,-2z M7.17,14.75l0.03,-0.12 0.9,-1.63h7.45c0.75,0 1.41,-0.41 1.75,-1.03l3.86,-7.01L19.42,4h-0.01l-1.1,2 -2.76,5H8.53l-0.13,-0.27L6.16,6l-0.95,-2 -0.94,-2H1v2h2l3.6,7.59 -1.35,2.45c-0.16,0.28 -0.25,0.61 -0.25,0.96 0,1.1 0.9,2 2,2h12v-2H7.42c-0.13,0 -0.25,-0.11 -0.25,-0.25z")
    }

    val Assessment: ImageVector by lazy {
        vec("Assessment", "M19,3H5C3.9,3 3,3.9 3,5v14c0,1.1 0.9,2 2,2h14c1.1,0 2,-0.9 2,-2V5C21,3.9 20.1,3 19,3z M9,17H7v-7h2v7z M13,17h-2V7h2v10z M17,17h-2v-4h2v4z")
    }

    val Badge: ImageVector by lazy {
        vec("Badge", "M20,7h-5V4c0,-1.1 -0.9,-2 -2,-2h-2C9.9,2 9,2.9 9,4v3H4C2.9,7 2,7.9 2,9v11c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V9C22,7.9 21.1,7 20,7z M9,12c0.83,0 1.5,0.67 1.5,1.5S9.83,15 9,15s-1.5,-0.67 -1.5,-1.5S8.17,12 9,12z M12,18H6v-0.43c0,-0.6 0.36,-1.15 0.92,-1.39C7.56,15.9 8.26,15.75 9,15.75s1.44,0.15 2.08,0.43c0.55,0.24 0.92,0.78 0.92,1.39V18z M13,9h-2V4h2V9z M18,16.5h-4V15h4V16.5z M18,13.5h-4V12h4V13.5z")
    }

    val CalendarToday: ImageVector by lazy {
        vec("CalendarToday", "M20,3h-1V1h-2v2H7V1H5v2H4C2.9,3 2,3.9 2,5v16c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V5C22,3.9 21.1,3 20,3z M20,21H4V8h16V21z")
    }

    val Check: ImageVector by lazy {
        vec("Check", "M9,16.17L4.83,12l-1.42,1.41L9,19 21,7l-1.41,-1.41z")
    }

    val CheckCircle: ImageVector by lazy {
        vec("CheckCircle", "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2z M10,17l-5,-5 1.41,-1.41L10,14.17l7.59,-7.59L19,8l-9,9z")
    }

    val ChevronLeft: ImageVector by lazy {
        vec("ChevronLeft", "M15.41,7.41L14,6l-6,6 6,6 1.41,-1.41L10.83,12z")
    }

    val ChevronRight: ImageVector by lazy {
        vec("ChevronRight", "M10,6L8.59,7.41 13.17,12l-4.58,4.59L10,18l6,-6z")
    }

    val Close: ImageVector by lazy {
        vec("Close", "M19,6.41L17.59,5 12,10.59 6.41,5 5,6.41 10.59,12 5,17.59 6.41,19 12,13.41 17.59,19 19,17.59 13.41,12z")
    }

    val CloudOff: ImageVector by lazy {
        vec("CloudOff", "M19.35,10.04C18.67,6.59 15.64,4 12,4c-1.48,0 -2.85,0.43 -4.01,1.17l1.46,1.46C10.21,6.23 11.08,6 12,6c3.04,0 5.5,2.46 5.5,5.5v0.5H19c1.66,0 3,1.34 3,3 0,1.13 -0.64,2.11 -1.56,2.62l1.45,1.45C23.16,18.16 24,16.68 24,15c0,-2.64 -2.05,-4.78 -4.65,-4.96z M3,5.27l2.75,2.74C2.56,8.15 0,10.77 0,14c0,3.31 2.69,6 6,6h11.73l2,2L21,20.73 4.27,4 3,5.27z M7.73,10l8,8H6c-2.21,0 -4,-1.79 -4,-4s1.79,-4 4,-4h1.73z")
    }

    val Dashboard: ImageVector by lazy {
        vec("Dashboard", "M3,13h8V3H3v10z M3,21h8v-6H3v6z M13,21h8V11h-8v10z M13,3v6h8V3h-8z")
    }

    val Delete: ImageVector by lazy {
        vec("Delete", "M6,19c0,1.1 0.9,2 2,2h8c1.1,0 2,-0.9 2,-2V7H6v12z M19,4h-3.5l-1,-1h-5l-1,1H5v2h14V4z")
    }

    val Download: ImageVector by lazy {
        vec("Download", "M5,20h14v-2H5v2z M19,9h-4V3H9v6H5l7,7 7,-7z")
    }

    val Edit: ImageVector by lazy {
        vec("Edit", "M3,17.25V21h3.75L17.81,9.94l-3.75,-3.75L3,17.25z M20.71,7.04c0.39,-0.39 0.39,-1.02 0,-1.41l-2.34,-2.34c-0.39,-0.39 -1.02,-0.39 -1.41,0l-1.83,1.83 3.75,3.75 1.83,-1.83z")
    }

    val Email: ImageVector by lazy {
        vec("Email", "M20,4H4C2.9,4 2.01,4.9 2.01,6L2,18c0,1.1 0.9,2 2,2h16c1.1,0 2,-0.9 2,-2V6C22,4.9 21.1,4 20,4z M20,8l-8,5 -8,-5V6l8,5 8,-5V8z")
    }

    val FilterList: ImageVector by lazy {
        vec("FilterList", "M10,18h4v-2h-4v2z M3,6v2h18V6H3z M6,13h12v-2H6v2z")
    }

    val GridView: ImageVector by lazy {
        vec("GridView", "M3,3v8h8V3H3z M9,9H5V5h4v4z M3,13v8h8v-8H3z M9,19H5v-4h4v4z M13,3v8h8V3h-8z M19,9h-4V5h4v4z M13,13v8h8v-8h-8z M19,19h-4v-4h4v4z")
    }

    val History: ImageVector by lazy {
        vec("History", "M13,3c-4.97,0 -9,4.03 -9,9H1l3.89,3.89 0.07,0.14L9,12H6c0,-3.87 3.13,-7 7,-7s7,3.13 7,7 -3.13,7 -7,7c-1.93,0 -3.68,-0.79 -4.94,-2.06l-1.42,1.42C8.27,19.99 10.51,21 13,21c4.97,0 9,-4.03 9,-9s-4.03,-9 -9,-9z M12,8v5l4.28,2.54 0.72,-1.21 -3.5,-2.08V8H12z")
    }

    val Info: ImageVector by lazy {
        vec("Info", "M12,2C6.48,2 2,6.48 2,12s4.48,10 10,10 10,-4.48 10,-10S17.52,2 12,2z M13,17h-2v-6h2v6z M13,9h-2V7h2v2z")
    }

    val Phone: ImageVector by lazy {
        vec("Phone", "M6.62,10.79c1.44,2.83 3.76,5.14 6.59,6.59l2.2,-2.2c0.27,-0.27 0.67,-0.36 1.02,-0.24 1.12,0.37 2.33,0.57 3.57,0.57 0.55,0 1,0.45 1,1V20c0,0.55 -0.45,1 -1,1 -9.39,0 -17,-7.61 -17,-17 0,-0.55 0.45,-1 1,-1h3.5c0.55,0 1,0.45 1,1 0,1.25 0.2,2.45 0.57,3.57 0.11,0.35 0.03,0.74 -0.25,1.02l-2.2,2.2z")
    }

    val PictureAsPdf: ImageVector by lazy {
        vec("PictureAsPdf", "M20,2H8C6.9,2 6,2.9 6,4v12c0,1.1 0.9,2 2,2h12c1.1,0 2,-0.9 2,-2V4C22,2.9 21.1,2 20,2z M11.5,9.5c0,0.83 -0.67,1.5 -1.5,1.5H9v2H7.5V7H10c0.83,0 1.5,0.67 1.5,1.5V9.5z M16.5,11.5c0,0.83 -0.67,1.5 -1.5,1.5h-2.5V7H15c0.83,0 1.5,0.67 1.5,1.5V11.5z M20.5,8.5H19v1h1.5V11H19v2h-1.5V7h3V8.5z M9,9.5h1v-1H9V9.5z M4,6H2v14c0,1.1 0.9,2 2,2h14v-2H4V6z M14,11.5h1v-3h-1V11.5z")
    }

    val RestartAlt: ImageVector by lazy {
        vec("RestartAlt", "M12,5V2L8,6l4,4V7c3.31,0 6,2.69 6,6 0,2.97 -2.17,5.43 -5,5.91v2.02c3.95,-0.49 7,-3.85 7,-7.93C20,8.58 16.42,5 12,5z M6,13c0,-1.65 0.67,-3.15 1.76,-4.24L6.34,7.34C4.9,8.79 4,10.79 4,13c0,4.08 3.05,7.44 7,7.93v-2.02C8.17,18.43 6,15.97 6,13z")
    }

    val Restore: ImageVector by lazy {
        vec("Restore", "M13,3c-4.97,0 -9,4.03 -9,9H1l3.89,3.89 0.07,0.14L9,12H6c0,-3.87 3.13,-7 7,-7s7,3.13 7,7 -3.13,7 -7,7c-1.93,0 -3.68,-0.79 -4.94,-2.06l-1.42,1.42C8.27,19.99 10.51,21 13,21c4.97,0 9,-4.03 9,-9s-4.03,-9 -9,-9z M12,8v5l4.28,2.54 0.72,-1.21 -3.5,-2.08V8H12z")
    }

    val Save: ImageVector by lazy {
        vec("Save", "M17,3H5C3.89,3 3,3.9 3,5v14c0,1.1 0.89,2 2,2h14c1.1,0 2,-0.9 2,-2V7L17,3z M12,19c-1.66,0 -3,-1.34 -3,-3s1.34,-3 3,-3 3,1.34 3,3 -1.34,3 -3,3z M15,9H5V5h10V9z")
    }

    val School: ImageVector by lazy {
        vec("School", "M5,13.18v4L12,21l7,-3.82v-4L12,17L5,13.18z M12,3L1,9l11,6 9,-4.91V17h2V9L12,3z")
    }

    val Search: ImageVector by lazy {
        vec("Search", "M15.5,14h-0.79l-0.28,-0.27C15.41,12.59 16,11.11 16,9.5 16,5.91 13.09,3 9.5,3S3,5.91 3,9.5 5.91,16 9.5,16c1.61,0 3.09,-0.59 4.23,-1.57l0.27,0.28v0.79l5,4.99L20.49,19l-4.99,-5z M9.5,14C7.01,14 5,11.99 5,9.5S7.01,5 9.5,5 14,7.01 14,9.5 11.99,14 9.5,14z")
    }

    val Share: ImageVector by lazy {
        vec("Share", "M18,16.08c-0.76,0 -1.44,0.3 -1.96,0.77L8.91,12.7c0.05,-0.23 0.09,-0.46 0.09,-0.7s-0.04,-0.47 -0.09,-0.7l7.05,-4.11c0.54,0.5 1.25,0.81 2.04,0.81 1.66,0 3,-1.34 3,-3s-1.34,-3 -3,-3 -3,1.34 -3,3c0,0.24 0.04,0.47 0.09,0.7L8.04,9.81C7.5,9.31 6.79,9 6,9c-1.66,0 -3,1.34 -3,3s1.34,3 3,3c0.79,0 1.5,-0.31 2.04,-0.81l7.12,4.16c-0.05,0.21 -0.08,0.43 -0.08,0.65 0,1.61 1.31,2.92 2.92,2.92 1.61,0 2.92,-1.31 2.92,-2.92s-1.31,-2.92 -2.92,-2.92z")
    }

    val ShoppingCart: ImageVector by lazy {
        vec("ShoppingCart", "M7,18c-1.1,0 -1.99,0.9 -1.99,2S5.9,22 7,22s2,-0.9 2,-2 -0.9,-2 -2,-2z M1,2v2h2l3.6,7.59 -1.35,2.45c-0.16,0.28 -0.25,0.61 -0.25,0.96 0,1.1 0.9,2 2,2h12v-2H7.42c-0.14,0 -0.25,-0.11 -0.25,-0.25l0.03,-0.12 0.9,-1.63h7.45c0.75,0 1.41,-0.41 1.75,-1.03l3.58,-6.49c0.08,-0.14 0.12,-0.31 0.12,-0.48 0,-0.55 -0.45,-1 -1,-1H5.21l-0.94,-2H1z M17,18c-1.1,0 -1.99,0.9 -1.99,2s0.89,2 1.99,2 2,-0.9 2,-2 -0.9,-2 -2,-2z")
    }

    val Sort: ImageVector by lazy {
        vec("Sort", "M3,18h6v-2H3v2z M3,6v2h18V6H3z M3,13h12v-2H3v2z")
    }

    val TableChart: ImageVector by lazy {
        vec("TableChart", "M10,10.02h5V21h-5V10.02z M17,21h3c1.1,0 2,-0.9 2,-2v-9h-5V21z M20,3H5C3.9,3 3,3.9 3,5v3h19V5C22,3.9 21.1,3 20,3z M3,19c0,1.1 0.9,2 2,2h3V10H3V19z")
    }

    val TableRows: ImageVector by lazy {
        vec("TableRows", "M21,8H3V4h18V8z M21,10H3v4h18V10z M21,16H3v4h18V16z")
    }

    val Upload: ImageVector by lazy {
        vec("Upload", "M5,20h14v-2H5v2z M9,16h6v-6h4l-7,-7 -7,7h4v6z")
    }

    val VerifiedUser: ImageVector by lazy {
        vec("VerifiedUser", "M12,1L3,5v6c0,5.55 3.84,10.74 9,12 5.16,-1.26 9,-6.45 9,-12V5L12,1z M10,17l-4,-4 1.41,-1.41L10,14.17l6.59,-6.59L18,9L10,17z")
    }

    val Warning: ImageVector by lazy {
        vec("Warning", "M1,21h22L12,2 1,21z M13,18h-2v-2h2v2z M13,14h-2v-4h2v4z")
    }
}
