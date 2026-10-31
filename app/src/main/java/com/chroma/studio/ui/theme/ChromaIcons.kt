package com.chroma.studio.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

object ChromaIcons {
    private var _heartFilled: ImageVector? = null
    private var _thumbsUpFilled: ImageVector? = null
    private var _thumbsDownFilled: ImageVector? = null
    private var _pinFilled: ImageVector? = null
    private var _playFilled: ImageVector? = null
    private var _pauseFilled: ImageVector? = null
    private var _bookmarkFilled: ImageVector? = null
    private var _userFilled: ImageVector? = null
    private var _shieldFilled: ImageVector? = null
    private var _lockFilled: ImageVector? = null
    private var _bellFilled: ImageVector? = null
    private var _paletteFilled: ImageVector? = null
    private var _clockFilled: ImageVector? = null
    private var _archiveFilled: ImageVector? = null
    private var _trashFilled: ImageVector? = null
    private var _globeFilled: ImageVector? = null
    private var _keyFilled: ImageVector? = null
    private var _smartphoneFilled: ImageVector? = null
    private var _eyeFilled: ImageVector? = null
    private var _settingsFilled: ImageVector? = null
    private var _fileTextFilled: ImageVector? = null
    private var _starFilled: ImageVector? = null
    private var _folderFilled: ImageVector? = null
    private var _cameraFilled: ImageVector? = null

    val HeartFilled: ImageVector
        get() {
            if (_heartFilled != null) return _heartFilled!!
            _heartFilled = ImageVector.Builder(
                name = "HeartFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    fill = SolidColor(Color.Black),
                    pathFillType = PathFillType.NonZero
                ) {
                    moveTo(12.0f, 21.35f)
                    lineTo(10.55f, 20.03f)
                    curveTo(5.4f, 15.36f, 2.0f, 12.28f, 2.0f, 8.5f)
                    curveTo(2.0f, 5.42f, 4.42f, 3.0f, 7.5f, 3.0f)
                    curveTo(9.24f, 3.0f, 10.91f, 3.81f, 12.0f, 5.09f)
                    curveTo(13.09f, 3.81f, 14.76f, 3.0f, 16.5f, 3.0f)
                    curveTo(19.58f, 3.0f, 22.0f, 5.42f, 22.0f, 8.5f)
                    curveTo(22.0f, 12.28f, 18.6f, 15.36f, 13.45f, 20.04f)
                    lineTo(12.0f, 21.35f)
                    close()
                }
            }.build()
            return _heartFilled!!
        }

    val PlayFilled: ImageVector
        get() {
            if (_playFilled != null) return _playFilled!!
            _playFilled = ImageVector.Builder(
                name = "PlayFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    fill = SolidColor(Color.Black),
                    pathFillType = PathFillType.NonZero
                ) {
                    // Smooth rounded Apple-style solid play triangle
                    moveTo(6.5f, 4.2f)
                    curveTo(5.6f, 3.65f, 4.5f, 4.3f, 4.5f, 5.35f)
                    verticalLineTo(18.65f)
                    curveTo(4.5f, 19.7f, 5.6f, 20.35f, 6.5f, 19.8f)
                    lineTo(19.2f, 13.15f)
                    curveTo(20.1f, 12.65f, 20.1f, 11.35f, 19.2f, 10.85f)
                    lineTo(6.5f, 4.2f)
                    close()
                }
            }.build()
            return _playFilled!!
        }

    val PauseFilled: ImageVector
        get() {
            if (_pauseFilled != null) return _pauseFilled!!
            _pauseFilled = ImageVector.Builder(
                name = "PauseFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(
                    fill = SolidColor(Color.Black),
                    pathFillType = PathFillType.NonZero
                ) {
                    // Left rounded solid bar
                    moveTo(6.5f, 4f)
                    horizontalLineTo(9.5f)
                    curveTo(10.33f, 4f, 11f, 4.67f, 11f, 5.5f)
                    verticalLineTo(18.5f)
                    curveTo(11f, 19.33f, 10.33f, 20f, 9.5f, 20f)
                    horizontalLineTo(6.5f)
                    curveTo(5.67f, 20f, 5f, 19.33f, 5f, 18.5f)
                    verticalLineTo(5.5f)
                    curveTo(5f, 4.67f, 5.67f, 4f, 6.5f, 4f)
                    close()
                    // Right rounded solid bar
                    moveTo(14.5f, 4f)
                    horizontalLineTo(17.5f)
                    curveTo(18.33f, 4f, 19f, 4.67f, 19f, 5.5f)
                    verticalLineTo(18.5f)
                    curveTo(19f, 19.33f, 18.33f, 20f, 17.5f, 20f)
                    horizontalLineTo(14.5f)
                    curveTo(13.67f, 20f, 13f, 19.33f, 13f, 18.5f)
                    verticalLineTo(5.5f)
                    curveTo(13f, 4.67f, 13.67f, 4f, 14.5f, 4f)
                    close()
                }
            }.build()
            return _pauseFilled!!
        }

    val BookmarkFilled: ImageVector
        get() {
            if (_bookmarkFilled != null) return _bookmarkFilled!!
            _bookmarkFilled = ImageVector.Builder(
                name = "BookmarkFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(17f, 3f)
                    horizontalLineTo(7f)
                    curveTo(5.9f, 3f, 5f, 3.9f, 5f, 5f)
                    verticalLineTo(21f)
                    lineTo(12f, 18f)
                    lineTo(19f, 21f)
                    verticalLineTo(5f)
                    curveTo(19f, 3.9f, 18.1f, 3f, 17f, 3f)
                    close()
                }
            }.build()
            return _bookmarkFilled!!
        }

    val ThumbsUpFilled: ImageVector
        get() {
            if (_thumbsUpFilled != null) return _thumbsUpFilled!!
            _thumbsUpFilled = ImageVector.Builder(
                name = "ThumbsUpFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(1f, 21f)
                    horizontalLineTo(5f)
                    verticalLineTo(9f)
                    horizontalLineTo(1f)
                    verticalLineTo(21f)
                    close()
                    moveTo(23f, 10f)
                    curveTo(23f, 8.9f, 22.1f, 8f, 21f, 8f)
                    horizontalLineTo(14.69f)
                    lineTo(15.64f, 3.43f)
                    lineTo(15.67f, 3.11f)
                    curveTo(15.67f, 2.7f, 15.5f, 2.32f, 15.23f, 2.05f)
                    lineTo(14.17f, 1f)
                    lineTo(7.59f, 7.59f)
                    curveTo(7.22f, 7.95f, 7f, 8.45f, 7f, 9f)
                    verticalLineTo(19f)
                    curveTo(7f, 20.1f, 7.9f, 21f, 9f, 21f)
                    horizontalLineTo(18f)
                    curveTo(18.83f, 21f, 19.54f, 20.5f, 19.84f, 19.78f)
                    lineTo(22.86f, 12.73f)
                    curveTo(22.95f, 12.5f, 23f, 12.26f, 23f, 12f)
                    verticalLineTo(10f)
                    close()
                }
            }.build()
            return _thumbsUpFilled!!
        }

    val ThumbsDownFilled: ImageVector
        get() {
            if (_thumbsDownFilled != null) return _thumbsDownFilled!!
            _thumbsDownFilled = ImageVector.Builder(
                name = "ThumbsDownFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(22f, 3f)
                    horizontalLineTo(18f)
                    verticalLineTo(15f)
                    horizontalLineTo(22f)
                    verticalLineTo(3f)
                    close()
                    moveTo(1f, 14f)
                    curveTo(1f, 15.1f, 1.9f, 16f, 3f, 16f)
                    horizontalLineTo(9.31f)
                    lineTo(8.36f, 20.57f)
                    lineTo(8.33f, 20.89f)
                    curveTo(8.33f, 21.3f, 8.5f, 21.68f, 8.77f, 21.95f)
                    lineTo(9.83f, 23f)
                    lineTo(16.41f, 16.41f)
                    curveTo(16.78f, 16.05f, 17f, 15.55f, 17f, 15f)
                    verticalLineTo(5f)
                    curveTo(17f, 3.9f, 16.1f, 3f, 15f, 3f)
                    horizontalLineTo(6f)
                    curveTo(5.17f, 3f, 4.46f, 3.5f, 4.16f, 4.22f)
                    lineTo(1.14f, 11.27f)
                    curveTo(1.05f, 11.5f, 1f, 11.74f, 1f, 12f)
                    verticalLineTo(14f)
                    close()
                }
            }.build()
            return _thumbsDownFilled!!
        }

    val PinFilled: ImageVector
        get() {
            if (_pinFilled != null) return _pinFilled!!
            _pinFilled = ImageVector.Builder(
                name = "PinFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(16f, 12f)
                    verticalLineTo(4f)
                    horizontalLineTo(17f)
                    verticalLineTo(2f)
                    horizontalLineTo(7f)
                    verticalLineTo(4f)
                    horizontalLineTo(8f)
                    verticalLineTo(12f)
                    lineTo(5.5f, 14f)
                    verticalLineTo(16f)
                    horizontalLineTo(11.2f)
                    verticalLineTo(22f)
                    lineTo(12f, 23f)
                    lineTo(12.8f, 22f)
                    verticalLineTo(16f)
                    horizontalLineTo(18.5f)
                    verticalLineTo(14f)
                    lineTo(16f, 12f)
                    close()
                }
            }.build()
            return _pinFilled!!
        }

    val UserFilled: ImageVector
        get() {
            if (_userFilled != null) return _userFilled!!
            _userFilled = ImageVector.Builder(
                name = "UserFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, 12f)
                    curveTo(14.76f, 12f, 17f, 9.76f, 17f, 7f)
                    curveTo(17f, 4.24f, 14.76f, 2f, 12f, 2f)
                    curveTo(9.24f, 2f, 7f, 4.24f, 7f, 7f)
                    curveTo(7f, 9.76f, 9.24f, 12f, 12f, 12f)
                    close()
                    moveTo(12f, 14.5f)
                    curveTo(6.99f, 14.5f, 3f, 17.36f, 3f, 20.5f)
                    curveTo(3f, 21.33f, 3.67f, 22f, 4.5f, 22f)
                    horizontalLineTo(19.5f)
                    curveTo(20.33f, 22f, 21f, 21.33f, 21f, 20.5f)
                    curveTo(21f, 17.36f, 17.01f, 14.5f, 12f, 14.5f)
                    close()
                }
            }.build()
            return _userFilled!!
        }

    val ShieldFilled: ImageVector
        get() {
            if (_shieldFilled != null) return _shieldFilled!!
            _shieldFilled = ImageVector.Builder(
                name = "ShieldFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, 2f)
                    lineTo(4f, 5.5f)
                    verticalLineTo(11.5f)
                    curveTo(4f, 16.8f, 7.4f, 21.6f, 12f, 23f)
                    curveTo(16.6f, 21.6f, 20f, 16.8f, 20f, 11.5f)
                    verticalLineTo(5.5f)
                    lineTo(12f, 2f)
                    close()
                }
            }.build()
            return _shieldFilled!!
        }

    val LockFilled: ImageVector
        get() {
            if (_lockFilled != null) return _lockFilled!!
            _lockFilled = ImageVector.Builder(
                name = "LockFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                    moveTo(18f, 9f)
                    horizontalLineTo(17f)
                    verticalLineTo(7f)
                    curveTo(17f, 4.24f, 14.76f, 2f, 12f, 2f)
                    curveTo(9.24f, 2f, 7f, 4.24f, 7f, 7f)
                    verticalLineTo(9f)
                    horizontalLineTo(6f)
                    curveTo(4.9f, 9f, 4f, 9.9f, 4f, 11f)
                    verticalLineTo(20f)
                    curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
                    horizontalLineTo(18f)
                    curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
                    verticalLineTo(11f)
                    curveTo(20f, 9.9f, 19.1f, 9f, 18f, 9f)
                    close()
                    moveTo(9f, 7f)
                    curveTo(9f, 5.34f, 10.34f, 4f, 12f, 4f)
                    curveTo(13.66f, 4f, 15f, 5.34f, 15f, 7f)
                    verticalLineTo(9f)
                    horizontalLineTo(9f)
                    verticalLineTo(7f)
                    close()
                    moveTo(12f, 17f)
                    curveTo(11.17f, 17f, 10.5f, 16.33f, 10.5f, 15.5f)
                    curveTo(10.5f, 14.67f, 11.17f, 14f, 12f, 14f)
                    curveTo(12.83f, 14f, 13.5f, 14.67f, 13.5f, 15.5f)
                    curveTo(13.5f, 16.33f, 12.83f, 17f, 12f, 17f)
                    close()
                }
            }.build()
            return _lockFilled!!
        }

    val BellFilled: ImageVector
        get() {
            if (_bellFilled != null) return _bellFilled!!
            _bellFilled = ImageVector.Builder(
                name = "BellFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, 22f)
                    curveTo(13.1f, 22f, 14f, 21.1f, 14f, 20f)
                    horizontalLineTo(10f)
                    curveTo(10f, 21.1f, 10.9f, 22f, 12f, 22f)
                    close()
                    moveTo(18f, 16f)
                    verticalLineTo(11f)
                    curveTo(18f, 7.93f, 16.36f, 5.36f, 13.5f, 4.68f)
                    verticalLineTo(4f)
                    curveTo(13.5f, 3.17f, 12.83f, 2.5f, 12f, 2.5f)
                    curveTo(11.17f, 2.5f, 10.5f, 3.17f, 10.5f, 4f)
                    verticalLineTo(4.68f)
                    curveTo(7.63f, 5.36f, 6f, 7.92f, 6f, 11f)
                    verticalLineTo(16f)
                    lineTo(4f, 18f)
                    verticalLineTo(19f)
                    horizontalLineTo(20f)
                    verticalLineTo(18f)
                    lineTo(18f, 16f)
                    close()
                }
            }.build()
            return _bellFilled!!
        }

    val PaletteFilled: ImageVector
        get() {
            if (_paletteFilled != null) return _paletteFilled!!
            _paletteFilled = ImageVector.Builder(
                name = "PaletteFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                    moveTo(12f, 2f)
                    curveTo(6.48f, 2f, 2f, 6.03f, 2f, 11f)
                    curveTo(2f, 15.97f, 6.48f, 20f, 12f, 20f)
                    curveTo(12.83f, 20f, 13.5f, 19.33f, 13.5f, 18.5f)
                    curveTo(13.5f, 18.11f, 13.35f, 17.76f, 13.11f, 17.49f)
                    curveTo(12.88f, 17.23f, 12.73f, 16.88f, 12.73f, 16.5f)
                    curveTo(12.73f, 15.67f, 13.4f, 15f, 14.23f, 15f)
                    horizontalLineTo(16f)
                    curveTo(19.31f, 15f, 22f, 12.31f, 22f, 9f)
                    curveTo(22f, 5.13f, 17.52f, 2f, 12f, 2f)
                    close()
                    moveTo(6.5f, 11.5f)
                    curveTo(5.67f, 11.5f, 5f, 10.83f, 5f, 10f)
                    curveTo(5f, 9.17f, 5.67f, 8.5f, 6.5f, 8.5f)
                    curveTo(7.33f, 8.5f, 8f, 9.17f, 8f, 10f)
                    curveTo(8f, 10.83f, 7.33f, 11.5f, 6.5f, 11.5f)
                    close()
                    moveTo(9.5f, 7.5f)
                    curveTo(8.67f, 7.5f, 8f, 6.83f, 8f, 6f)
                    curveTo(8f, 5.17f, 8.67f, 4.5f, 9.5f, 4.5f)
                    curveTo(10.33f, 4.5f, 11f, 5.17f, 11f, 6f)
                    curveTo(11f, 6.83f, 10.33f, 7.5f, 9.5f, 7.5f)
                    close()
                    moveTo(14.5f, 7.5f)
                    curveTo(13.67f, 7.5f, 13f, 6.83f, 13f, 6f)
                    curveTo(13f, 5.17f, 13.67f, 4.5f, 14.5f, 4.5f)
                    curveTo(15.33f, 4.5f, 16f, 5.17f, 16f, 6f)
                    curveTo(16f, 6.83f, 15.33f, 7.5f, 14.5f, 7.5f)
                    close()
                    moveTo(17.5f, 11.5f)
                    curveTo(16.67f, 11.5f, 16f, 10.83f, 16f, 10f)
                    curveTo(16f, 9.17f, 16.67f, 8.5f, 17.5f, 8.5f)
                    curveTo(18.33f, 8.5f, 19f, 9.17f, 19f, 10f)
                    curveTo(19f, 10.83f, 18.33f, 11.5f, 17.5f, 11.5f)
                    close()
                }
            }.build()
            return _paletteFilled!!
        }

    val ClockFilled: ImageVector
        get() {
            if (_clockFilled != null) return _clockFilled!!
            _clockFilled = ImageVector.Builder(
                name = "ClockFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                    moveTo(12f, 2f)
                    curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                    curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                    curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                    curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                    close()
                    moveTo(13f, 7f)
                    horizontalLineTo(11f)
                    verticalLineTo(12.41f)
                    lineTo(14.79f, 16.2f)
                    lineTo(16.2f, 14.79f)
                    lineTo(13f, 11.59f)
                    verticalLineTo(7f)
                    close()
                }
            }.build()
            return _clockFilled!!
        }

    val ArchiveFilled: ImageVector
        get() {
            if (_archiveFilled != null) return _archiveFilled!!
            _archiveFilled = ImageVector.Builder(
                name = "ArchiveFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                    moveTo(3f, 3f)
                    horizontalLineTo(21f)
                    curveTo(21.55f, 3f, 22f, 3.45f, 22f, 4f)
                    verticalLineTo(7f)
                    curveTo(22f, 7.55f, 21.55f, 8f, 21f, 8f)
                    horizontalLineTo(3f)
                    curveTo(2.45f, 8f, 2f, 7.55f, 2f, 7f)
                    verticalLineTo(4f)
                    curveTo(2f, 3.45f, 2.45f, 3f, 3f, 3f)
                    close()
                    moveTo(4f, 9f)
                    horizontalLineTo(20f)
                    verticalLineTo(19f)
                    curveTo(20f, 20.1f, 19.1f, 21f, 18f, 21f)
                    horizontalLineTo(6f)
                    curveTo(4.9f, 21f, 4f, 20.1f, 4f, 19f)
                    verticalLineTo(9f)
                    close()
                    moveTo(9.5f, 12f)
                    horizontalLineTo(14.5f)
                    verticalLineTo(14f)
                    horizontalLineTo(9.5f)
                    verticalLineTo(12f)
                    close()
                }
            }.build()
            return _archiveFilled!!
        }

    val TrashFilled: ImageVector
        get() {
            if (_trashFilled != null) return _trashFilled!!
            _trashFilled = ImageVector.Builder(
                name = "TrashFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(6f, 19f)
                    curveTo(6f, 20.1f, 6.9f, 21f, 8f, 21f)
                    horizontalLineTo(16f)
                    curveTo(17.1f, 21f, 18f, 20.1f, 18f, 19f)
                    verticalLineTo(7f)
                    horizontalLineTo(6f)
                    verticalLineTo(19f)
                    close()
                    moveTo(19f, 4f)
                    horizontalLineTo(15.5f)
                    lineTo(14.5f, 3f)
                    horizontalLineTo(9.5f)
                    lineTo(8.5f, 4f)
                    horizontalLineTo(5f)
                    verticalLineTo(6f)
                    horizontalLineTo(19f)
                    verticalLineTo(4f)
                    close()
                }
            }.build()
            return _trashFilled!!
        }

    val GlobeFilled: ImageVector
        get() {
            if (_globeFilled != null) return _globeFilled!!
            _globeFilled = ImageVector.Builder(
                name = "GlobeFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                    moveTo(12f, 2f)
                    curveTo(6.48f, 2f, 2f, 6.48f, 2f, 12f)
                    curveTo(2f, 17.52f, 6.48f, 22f, 12f, 22f)
                    curveTo(17.52f, 22f, 22f, 17.52f, 22f, 12f)
                    curveTo(22f, 6.48f, 17.52f, 2f, 12f, 2f)
                    close()
                    moveTo(11f, 19.93f)
                    curveTo(7.05f, 19.44f, 4f, 16.08f, 4f, 12f)
                    curveTo(4f, 11.38f, 4.08f, 10.79f, 4.21f, 10.21f)
                    lineTo(9f, 15f)
                    verticalLineTo(16f)
                    curveTo(9f, 17.1f, 9.9f, 18f, 11f, 18f)
                    verticalLineTo(19.93f)
                    close()
                    moveTo(17.9f, 17.39f)
                    curveTo(17.64f, 16.58f, 16.9f, 16f, 16f, 16f)
                    horizontalLineTo(15f)
                    verticalLineTo(13f)
                    curveTo(15f, 12.45f, 14.55f, 12f, 14f, 12f)
                    horizontalLineTo(8f)
                    verticalLineTo(10f)
                    horizontalLineTo(10f)
                    curveTo(10.55f, 10f, 11f, 9.55f, 11f, 9f)
                    verticalLineTo(7f)
                    horizontalLineTo(13f)
                    curveTo(14.1f, 7f, 15f, 6.1f, 15f, 5f)
                    verticalLineTo(4.59f)
                    curveTo(17.93f, 5.78f, 20f, 8.65f, 20f, 12f)
                    curveTo(20f, 14.08f, 19.2f, 15.97f, 17.9f, 17.39f)
                    close()
                }
            }.build()
            return _globeFilled!!
        }

    val KeyFilled: ImageVector
        get() {
            if (_keyFilled != null) return _keyFilled!!
            _keyFilled = ImageVector.Builder(
                name = "KeyFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                    moveTo(12.65f, 10f)
                    curveTo(11.83f, 7.67f, 9.61f, 6f, 7f, 6f)
                    curveTo(3.69f, 6f, 1f, 8.69f, 1f, 12f)
                    curveTo(1f, 15.31f, 3.69f, 18f, 7f, 18f)
                    curveTo(9.61f, 18f, 11.83f, 16.33f, 12.65f, 14f)
                    horizontalLineTo(17f)
                    verticalLineTo(18f)
                    horizontalLineTo(21f)
                    verticalLineTo(14f)
                    horizontalLineTo(23f)
                    verticalLineTo(10f)
                    horizontalLineTo(12.65f)
                    close()
                    moveTo(7f, 14f)
                    curveTo(5.9f, 14f, 5f, 13.1f, 5f, 12f)
                    curveTo(5f, 10.9f, 5.9f, 10f, 7f, 10f)
                    curveTo(8.1f, 10f, 9f, 10.9f, 9f, 12f)
                    curveTo(9f, 13.1f, 8.1f, 14f, 7f, 14f)
                    close()
                }
            }.build()
            return _keyFilled!!
        }

    val SmartphoneFilled: ImageVector
        get() {
            if (_smartphoneFilled != null) return _smartphoneFilled!!
            _smartphoneFilled = ImageVector.Builder(
                name = "SmartphoneFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                    moveTo(17f, 1.01f)
                    lineTo(7f, 1f)
                    curveTo(5.9f, 1f, 5f, 1.9f, 5f, 3f)
                    verticalLineTo(21f)
                    curveTo(5f, 22.1f, 5.9f, 23f, 7f, 23f)
                    horizontalLineTo(17f)
                    curveTo(18.1f, 23f, 19f, 22.1f, 19f, 21f)
                    verticalLineTo(3f)
                    curveTo(19f, 1.9f, 18.1f, 1.01f, 17f, 1.01f)
                    close()
                    moveTo(14f, 20f)
                    horizontalLineTo(10f)
                    verticalLineTo(19f)
                    horizontalLineTo(14f)
                    verticalLineTo(20f)
                    close()
                }
            }.build()
            return _smartphoneFilled!!
        }

    val EyeFilled: ImageVector
        get() {
            if (_eyeFilled != null) return _eyeFilled!!
            _eyeFilled = ImageVector.Builder(
                name = "EyeFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                    moveTo(12f, 4.5f)
                    curveTo(7f, 4.5f, 2.73f, 7.61f, 1f, 12f)
                    curveTo(2.73f, 16.39f, 7f, 19.5f, 12f, 19.5f)
                    curveTo(17f, 19.5f, 21.27f, 16.39f, 23f, 12f)
                    curveTo(21.27f, 7.61f, 17f, 4.5f, 12f, 4.5f)
                    close()
                    moveTo(12f, 16f)
                    curveTo(9.79f, 16f, 8f, 14.21f, 8f, 12f)
                    curveTo(8f, 9.79f, 9.79f, 8f, 12f, 8f)
                    curveTo(14.21f, 8f, 16f, 9.79f, 16f, 12f)
                    curveTo(16f, 14.21f, 14.21f, 16f, 12f, 16f)
                    close()
                }
            }.build()
            return _eyeFilled!!
        }

    val SettingsFilled: ImageVector
        get() {
            if (_settingsFilled != null) return _settingsFilled!!
            _settingsFilled = ImageVector.Builder(
                name = "SettingsFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                    moveTo(19.14f, 12.94f)
                    curveTo(19.18f, 12.64f, 19.2f, 12.33f, 19.2f, 12f)
                    curveTo(19.2f, 11.68f, 19.18f, 11.36f, 19.13f, 11.06f)
                    lineTo(21.16f, 9.48f)
                    curveTo(21.34f, 9.34f, 21.39f, 9.07f, 21.28f, 8.87f)
                    lineTo(19.36f, 5.55f)
                    curveTo(19.24f, 5.33f, 18.99f, 5.26f, 18.77f, 5.33f)
                    lineTo(16.38f, 6.29f)
                    curveTo(15.88f, 5.91f, 15.35f, 5.59f, 14.76f, 5.35f)
                    lineTo(14.4f, 2.81f)
                    curveTo(14.36f, 2.57f, 14.16f, 2.4f, 13.92f, 2.4f)
                    horizontalLineTo(10.08f)
                    curveTo(9.84f, 2.4f, 9.65f, 2.57f, 9.61f, 2.81f)
                    lineTo(9.25f, 5.35f)
                    curveTo(8.66f, 5.59f, 8.12f, 5.92f, 7.63f, 6.29f)
                    lineTo(5.24f, 5.33f)
                    curveTo(5.02f, 5.25f, 4.77f, 5.33f, 4.65f, 5.55f)
                    lineTo(2.74f, 8.87f)
                    curveTo(2.62f, 9.08f, 2.66f, 9.34f, 2.86f, 9.48f)
                    lineTo(4.89f, 11.06f)
                    curveTo(4.84f, 11.36f, 4.8f, 11.69f, 4.8f, 12f)
                    curveTo(4.8f, 12.31f, 4.82f, 12.64f, 4.87f, 12.94f)
                    lineTo(2.84f, 14.52f)
                    curveTo(2.66f, 14.66f, 2.61f, 14.93f, 2.72f, 15.13f)
                    lineTo(4.64f, 18.45f)
                    curveTo(4.76f, 18.67f, 5.01f, 18.74f, 5.23f, 18.67f)
                    lineTo(7.62f, 17.71f)
                    curveTo(8.12f, 18.09f, 8.65f, 18.41f, 9.24f, 18.65f)
                    lineTo(9.6f, 21.19f)
                    curveTo(9.65f, 21.43f, 9.84f, 21.6f, 10.08f, 21.6f)
                    horizontalLineTo(13.92f)
                    curveTo(14.16f, 21.6f, 14.36f, 21.43f, 14.39f, 21.19f)
                    lineTo(14.75f, 18.65f)
                    curveTo(15.34f, 18.41f, 15.88f, 18.09f, 16.37f, 17.71f)
                    lineTo(18.76f, 18.67f)
                    curveTo(18.98f, 18.75f, 19.23f, 18.67f, 19.35f, 18.45f)
                    lineTo(21.27f, 15.13f)
                    curveTo(21.39f, 14.91f, 21.34f, 14.66f, 21.15f, 14.52f)
                    lineTo(19.14f, 12.94f)
                    close()
                    moveTo(12f, 15.6f)
                    curveTo(10.02f, 15.6f, 8.4f, 13.98f, 8.4f, 12f)
                    curveTo(8.4f, 10.02f, 10.02f, 8.4f, 12f, 8.4f)
                    curveTo(13.98f, 8.4f, 15.6f, 10.02f, 15.6f, 12f)
                    curveTo(15.6f, 13.98f, 13.98f, 15.6f, 12f, 15.6f)
                    close()
                }
            }.build()
            return _settingsFilled!!
        }

    val FileTextFilled: ImageVector
        get() {
            if (_fileTextFilled != null) return _fileTextFilled!!
            _fileTextFilled = ImageVector.Builder(
                name = "FileTextFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
                    moveTo(14f, 2f)
                    horizontalLineTo(6f)
                    curveTo(4.9f, 2f, 4f, 2.9f, 4f, 4f)
                    verticalLineTo(20f)
                    curveTo(4f, 21.1f, 4.9f, 22f, 6f, 22f)
                    horizontalLineTo(18f)
                    curveTo(19.1f, 22f, 20f, 21.1f, 20f, 20f)
                    verticalLineTo(8f)
                    lineTo(14f, 2f)
                    close()
                    moveTo(16f, 18f)
                    horizontalLineTo(8f)
                    verticalLineTo(16f)
                    horizontalLineTo(16f)
                    verticalLineTo(18f)
                    close()
                    moveTo(16f, 14f)
                    horizontalLineTo(8f)
                    verticalLineTo(12f)
                    horizontalLineTo(16f)
                    verticalLineTo(14f)
                    close()
                    moveTo(13f, 9f)
                    verticalLineTo(3.5f)
                    lineTo(18.5f, 9f)
                    horizontalLineTo(13f)
                    close()
                }
            }.build()
            return _fileTextFilled!!
        }

    val StarFilled: ImageVector
        get() {
            if (_starFilled != null) return _starFilled!!
            _starFilled = ImageVector.Builder(
                name = "StarFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(12f, 17.27f)
                    lineTo(18.18f, 21f)
                    lineTo(16.54f, 13.97f)
                    lineTo(22f, 9.24f)
                    lineTo(14.81f, 8.63f)
                    lineTo(12f, 2f)
                    lineTo(9.19f, 8.63f)
                    lineTo(2f, 9.24f)
                    lineTo(7.46f, 13.97f)
                    lineTo(5.82f, 21f)
                    lineTo(12f, 17.27f)
                    close()
                }
            }.build()
            return _starFilled!!
        }

    val FolderFilled: ImageVector
        get() {
            if (_folderFilled != null) return _folderFilled!!
            _folderFilled = ImageVector.Builder(
                name = "FolderFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black)) {
                    moveTo(10f, 4f)
                    horizontalLineTo(4f)
                    curveTo(2.9f, 4f, 2.01f, 4.9f, 2.01f, 6f)
                    lineTo(2f, 18f)
                    curveTo(2f, 19.1f, 2.9f, 20f, 4f, 20f)
                    horizontalLineTo(20f)
                    curveTo(21.1f, 20f, 22f, 19.1f, 22f, 18f)
                    verticalLineTo(8f)
                    curveTo(22f, 6.9f, 21.1f, 6f, 20f, 6f)
                    horizontalLineTo(12f)
                    lineTo(10f, 4f)
                    close()
                }
            }.build()
            return _folderFilled!!
        }

    val CameraFilled: ImageVector
        get() {
            if (_cameraFilled != null) return _cameraFilled!!
            _cameraFilled = ImageVector.Builder(
                name = "CameraFilled",
                defaultWidth = 24.dp,
                defaultHeight = 24.dp,
                viewportWidth = 24f,
                viewportHeight = 24f
            ).apply {
                path(fill = SolidColor(Color.Black), pathFillType = PathFillType.EvenOdd) {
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
                }
            }.build()
            return _cameraFilled!!
        }

    /**
     * Maps any Lucide outline icon to its corresponding Solid Filled icon for Settings screens.
     */
    fun toSolidSettingsIcon(icon: ImageVector): ImageVector {
        val name = icon.name.lowercase()
        return when {
            name.contains("user") || name.contains("person") || name.contains("contact") -> UserFilled
            name.contains("shield") -> ShieldFilled
            name.contains("lock") -> LockFilled
            name.contains("bell") || name.contains("notification") -> BellFilled
            name.contains("palette") || name.contains("brush") || name.contains("moon") || name.contains("sun") || name.contains("sparkles") -> PaletteFilled
            name.contains("clock") || name.contains("history") || name.contains("activity") -> ClockFilled
            name.contains("archive") -> ArchiveFilled
            name.contains("trash") || name.contains("delete") -> TrashFilled
            name.contains("globe") || name.contains("earth") || name.contains("language") -> GlobeFilled
            name.contains("key") -> KeyFilled
            name.contains("smartphone") || name.contains("phone") || name.contains("device") -> SmartphoneFilled
            name.contains("eye") -> EyeFilled
            name.contains("file") || name.contains("book") || name.contains("scroll") -> FileTextFilled
            name.contains("star") -> StarFilled
            name.contains("heart") -> HeartFilled
            name.contains("bookmark") -> BookmarkFilled
            name.contains("folder") -> FolderFilled
            name.contains("camera") || name.contains("image") -> CameraFilled
            name.contains("play") || name.contains("video") -> PlayFilled
            name.contains("pin") -> PinFilled
            else -> SettingsFilled
        }
    }
}
