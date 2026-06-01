package com.example.lumo.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object LumoIcons {
    val Google: ImageVector by lazy {
        ImageVector.Builder(
            name = "Google",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color(0xFFEA4335)),
            pathFillType = androidx.compose.ui.graphics.PathFillType.NonZero
        ) {
            moveTo(12f, 5.04f)
            curveTo(14.07f, 5.04f, 15.93f, 5.75f, 17.39f, 7.15f)
            lineTo(21.09f, 3.45f)
            curveTo(18.84f, 1.35f, 15.74f, 0f, 12f, 0f)
            curveTo(7.35f, 0f, 3.32f, 2.67f, 1.34f, 6.56f)
            lineTo(5.53f, 9.8f)
            curveTo(6.55f, 6.94f, 9.03f, 5.04f, 12f, 5.04f)
            close()
        }.path(
            fill = SolidColor(Color(0xFF4285F4))
        ) {
            moveTo(23.49f, 12.27f)
            curveTo(23.49f, 11.41f, 23.41f, 10.59f, 23.27f, 9.8f)
            horizontalLineTo(12f)
            verticalLineTo(14.51f)
            horizontalLineTo(18.45f)
            curveTo(18.17f, 16.03f, 17.32f, 17.31f, 16.03f, 18.17f)
            verticalLineTo(21.23f)
            horizontalLineTo(19.95f)
            curveTo(22.24f, 19.12f, 23.49f, 16.03f, 23.49f, 12.27f)
            close()
        }.path(
            fill = SolidColor(Color(0xFFFBBC05))
        ) {
            moveTo(5.53f, 14.2f)
            curveTo(5.29f, 13.48f, 5.15f, 12.72f, 5.15f, 11.92f)
            curveTo(5.15f, 11.12f, 5.29f, 10.36f, 5.53f, 9.64f)
            lineTo(1.34f, 6.4f)
            curveTo(0.48f, 8.11f, 0f, 10.01f, 0f, 12f)
            curveTo(0f, 13.99f, 0.48f, 15.89f, 1.34f, 17.6f)
            lineTo(5.53f, 14.2f)
            close()
        }.path(
            fill = SolidColor(Color(0xFF34A853))
        ) {
            moveTo(12f, 24f)
            curveTo(15.24f, 24f, 17.96f, 22.92f, 19.95f, 21.07f)
            lineTo(16.03f, 18.01f)
            curveTo(14.94f, 18.74f, 13.59f, 19.18f, 12f, 19.18f)
            curveTo(9.03f, 19.18f, 6.55f, 17.28f, 5.53f, 14.42f)
            lineTo(1.34f, 17.66f)
            curveTo(3.32f, 21.55f, 7.35f, 24f, 12f, 24f)
            close()
        }.build()
    }

    val Facebook: ImageVector by lazy {
        ImageVector.Builder(
            name = "Facebook",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color(0xFF1877F2))
        ) {
            moveTo(24f, 12f)
            curveTo(24f, 5.37f, 18.63f, 0f, 12f, 0f)
            curveTo(5.37f, 0f, 0f, 5.37f, 0f, 12f)
            curveTo(0f, 17.98f, 4.39f, 22.94f, 10.13f, 23.84f)
            verticalLineTo(15.46f)
            horizontalLineTo(7.08f)
            verticalLineTo(12f)
            horizontalLineTo(10.13f)
            verticalLineTo(9.35f)
            curveTo(10.13f, 6.34f, 11.92f, 4.68f, 14.66f, 4.68f)
            curveTo(15.97f, 4.68f, 17.34f, 4.91f, 17.34f, 4.91f)
            verticalLineTo(7.87f)
            horizontalLineTo(15.83f)
            curveTo(14.34f, 7.87f, 13.88f, 8.79f, 13.88f, 9.74f)
            verticalLineTo(12f)
            horizontalLineTo(17.21f)
            lineTo(16.68f, 15.46f)
            horizontalLineTo(13.88f)
            verticalLineTo(23.84f)
            curveTo(19.61f, 22.94f, 24f, 17.98f, 24f, 12f)
            close()
        }.build()
    }

    val Github: ImageVector by lazy {
        ImageVector.Builder(
            name = "Github",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color(0xFFFFFFFF))
        ) {
            moveTo(12f, 0f)
            curveTo(5.37f, 0f, 0f, 5.37f, 0f, 12f)
            curveTo(0f, 17.3f, 3.44f, 21.8f, 8.21f, 23.39f)
            curveTo(8.81f, 23.5f, 9.03f, 23.13f, 9.03f, 22.81f)
            curveTo(9.03f, 22.53f, 9.02f, 21.77f, 9.02f, 20.77f)
            curveTo(5.68f, 21.49f, 4.98f, 19.16f, 4.98f, 19.16f)
            curveTo(4.44f, 17.78f, 3.65f, 17.41f, 3.65f, 17.41f)
            curveTo(2.56f, 16.67f, 3.73f, 16.68f, 3.73f, 16.68f)
            curveTo(4.94f, 16.77f, 5.57f, 17.92f, 5.57f, 17.92f)
            curveTo(6.64f, 19.76f, 8.38f, 19.23f, 9.07f, 18.92f)
            curveTo(9.18f, 18.14f, 9.49f, 17.61f, 9.83f, 17.31f)
            curveTo(7.17f, 17.01f, 4.37f, 15.98f, 4.37f, 11.38f)
            curveTo(4.37f, 10.07f, 4.84f, 9f, 5.61f, 8.16f)
            curveTo(5.48f, 7.86f, 5.07f, 6.64f, 5.72f, 4.99f)
            curveTo(5.72f, 4.99f, 6.73f, 4.67f, 9.02f, 6.22f)
            curveTo(9.98f, 5.95f, 11f, 5.82f, 12f, 5.81f)
            curveTo(13f, 5.82f, 14.02f, 5.95f, 14.98f, 6.22f)
            curveTo(17.27f, 4.67f, 18.28f, 4.99f, 18.28f, 4.99f)
            curveTo(18.93f, 6.64f, 18.52f, 7.86f, 18.39f, 8.16f)
            curveTo(19.16f, 9f, 19.63f, 10.07f, 19.63f, 11.38f)
            curveTo(19.63f, 15.99f, 16.83f, 17.01f, 14.16f, 17.3f)
            curveTo(14.58f, 17.66f, 14.97f, 18.39f, 14.97f, 19.51f)
            curveTo(14.97f, 21.12f, 14.96f, 22.41f, 14.96f, 22.8f)
            curveTo(14.96f, 23.12f, 15.17f, 23.5f, 15.78f, 23.38f)
            curveTo(20.56f, 21.79f, 24f, 17.29f, 24f, 12f)
            curveTo(24f, 5.37f, 18.63f, 0f, 12f, 0f)
            close()
        }.build()
    }

    val Camera: ImageVector by lazy {
        ImageVector.Builder(
            name = "Camera",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color(0xFFFFFFFF))
        ) {
            moveTo(12f, 15f)
            curveTo(13.66f, 15f, 15f, 13.66f, 15f, 12f)
            curveTo(15f, 10.34f, 13.66f, 9f, 12f, 9f)
            curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
            curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
            close()
            moveTo(9f, 2f)
            lineTo(7.17f, 4f)
            horizontalLineTo(4f)
            curveTo(2.9f, 4f, 2f, 4.9f, 2f, 6f)
            verticalLineTo(18f)
            curveTo(2f, 19.1f, 2.9f, 20f, 4f, 20f)
            horizontalLineTo(20f)
            curveTo(21.1f, 20f, 22f, 19.1f, 22f, 18f)
            verticalLineTo(6f)
            curveTo(22f, 4.9f, 21.1f, 4f, 20f, 4f)
            horizontalLineTo(16.83f)
            lineTo(15f, 2f)
            horizontalLineTo(9f)
            close()
            moveTo(12f, 17f)
            curveTo(9.24f, 17f, 7f, 14.76f, 7f, 12f)
            curveTo(7f, 9.24f, 9.24f, 7f, 12f, 7f)
            curveTo(14.76f, 7f, 17f, 9.24f, 17f, 12f)
            curveTo(17f, 14.76f, 14.76f, 17f, 12f, 17f)
            close()
        }.build()
    }

    val Check: ImageVector by lazy {
        ImageVector.Builder(
            name = "Check",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color(0xFFFFFFFF))
        ) {
            moveTo(9f, 16.17f)
            lineTo(4.83f, 12f)
            lineTo(3.41f, 13.41f)
            lineTo(9f, 19f)
            lineTo(21f, 7f)
            lineTo(19.59f, 5.59f)
            lineTo(9f, 16.17f)
            close()
        }.build()
    }

    val License: ImageVector by lazy {
        ImageVector.Builder(
            name = "License",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color(0xFFFFFFFF))
        ) {
            moveTo(20f, 4f)
            horizontalLineTo(4f)
            curveTo(2.89f, 4f, 2.01f, 4.89f, 2.01f, 6f)
            lineTo(2f, 18f)
            curveTo(2f, 19.1f, 2.89f, 20f, 4f, 20f)
            horizontalLineTo(20f)
            curveTo(21.1f, 20f, 22f, 19.1f, 22f, 18f)
            verticalLineTo(6f)
            curveTo(22f, 4.89f, 21.1f, 4f, 20f, 4f)
            close()
            moveTo(20f, 18f)
            horizontalLineTo(4f)
            verticalLineTo(6f)
            horizontalLineTo(20f)
            verticalLineTo(18f)
            close()
            moveTo(6f, 10f)
            horizontalLineTo(10f)
            verticalLineTo(14f)
            horizontalLineTo(6f)
            close()
            moveTo(12f, 9f)
            horizontalLineTo(18f)
            verticalLineTo(11f)
            horizontalLineTo(12f)
            close()
            moveTo(12f, 12f)
            horizontalLineTo(18f)
            verticalLineTo(14f)
            horizontalLineTo(12f)
            close()
        }.build()
    }

    val User: ImageVector by lazy {
        ImageVector.Builder(
            name = "User",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color(0xFFFFFFFF))
        ) {
            moveTo(12f, 12f)
            curveTo(14.21f, 12f, 16f, 10.21f, 16f, 8f)
            curveTo(16f, 5.79f, 14.21f, 4f, 12f, 4f)
            curveTo(9.79f, 4f, 8f, 5.79f, 8f, 8f)
            curveTo(8f, 10.21f, 9.79f, 12f, 12f, 12f)
            close()
            moveTo(12f, 14f)
            curveTo(9.33f, 14f, 4f, 15.33f, 4f, 18f)
            verticalLineTo(20f)
            horizontalLineTo(20f)
            verticalLineTo(18f)
            curveTo(20f, 15.33f, 14.67f, 14f, 12f, 14f)
            close()
        }.build()
    }

    val Eye: ImageVector by lazy {
        ImageVector.Builder(
            name = "Eye",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color(0xFFFFFFFF))
        ) {
            moveTo(12f, 4.5f)
            curveTo(7f, 4.5f, 2.73f, 7.61f, 1f, 12f)
            curveTo(2.73f, 16.39f, 7f, 19.5f, 12f, 19.5f)
            curveTo(17f, 19.5f, 21.27f, 16.39f, 23f, 12f)
            curveTo(21.27f, 7.61f, 17f, 4.5f, 12f, 4.5f)
            close()
            moveTo(12f, 17f)
            curveTo(9.24f, 17f, 7f, 14.76f, 7f, 12f)
            curveTo(7f, 9.24f, 9.24f, 7f, 12f, 7f)
            curveTo(14.76f, 7f, 17f, 9.24f, 17f, 12f)
            curveTo(17f, 14.76f, 14.76f, 17f, 12f, 17f)
            close()
            moveTo(12f, 9f)
            curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
            curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
            curveTo(13.66f, 15f, 15f, 13.66f, 15f, 12f)
            curveTo(15f, 10.34f, 13.66f, 9f, 12f, 9f)
            close()
        }.build()
    }

    val EyeSlash: ImageVector by lazy {
        ImageVector.Builder(
            name = "EyeSlash",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).path(
            fill = SolidColor(Color(0xFFFFFFFF))
        ) {
            moveTo(12f, 7f)
            curveTo(14.76f, 7f, 17f, 9.24f, 17f, 12f)
            curveTo(17f, 13.11f, 16.63f, 14.14f, 16f, 14.97f)
            lineTo(18.97f, 17.94f)
            curveTo(21.05f, 16.4f, 22.42f, 14.34f, 23f, 12f)
            curveTo(21.27f, 7.61f, 17f, 4.5f, 12f, 4.5f)
            curveTo(10.4f, 4.5f, 8.89f, 4.89f, 7.56f, 5.56f)
            lineTo(9.53f, 7.53f)
            curveTo(10.3f, 7.2f, 11.13f, 7f, 12f, 7f)
            close()
            moveTo(2f, 4.27f)
            lineTo(4.28f, 6.55f)
            curveTo(2.93f, 8f, 1.82f, 9.85f, 1f, 12f)
            curveTo(2.73f, 16.39f, 7f, 19.5f, 12f, 19.5f)
            curveTo(13.8f, 19.5f, 15.5f, 19f, 17f, 18.25f)
            lineTo(19.73f, 20.98f)
            lineTo(21f, 19.71f)
            lineTo(3.27f, 3f)
            lineTo(2f, 4.27f)
            close()
            moveTo(12f, 17f)
            curveTo(9.24f, 17f, 7f, 14.76f, 7f, 12f)
            curveTo(7f, 11.1f, 7.24f, 10.25f, 7.66f, 9.53f)
            lineTo(14.47f, 16.34f)
            curveTo(13.75f, 16.76f, 12.9f, 17f, 12f, 17f)
            close()
        }.build()
    }
}
