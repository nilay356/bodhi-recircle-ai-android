package com.example.myapplication.ui.screens.scanner

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import com.example.myapplication.utils.FeedbackUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.navigation.NavHostController
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.myapplication.data.remote.model.ScanResult
import com.example.myapplication.ui.screens.result.DarkTheme
import coil.compose.AsyncImage
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ScannerScreen(
    navController: NavHostController,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val viewModel: ScannerViewModel = hiltViewModel()

    // Observe navigation event
    val navigationEvent = viewModel.navigationEvent.value

    LaunchedEffect(navigationEvent) {
        navigationEvent?.let { result ->
            FeedbackUtils.successFeedback(context)
            Log.d("NAVIGATION_DEBUG", "Event detected: ${result.itemName}")
            try {
                val gson = com.google.gson.Gson()
                val resultJson = gson.toJson(result)
                val encodedJson = java.net.URLEncoder.encode(resultJson, "UTF-8")
                navController.navigate("result/$encodedJson")
                Log.d("NAVIGATION_DEBUG", "Navigation called successfully")
            } catch (e: Exception) {
                Log.e("NAVIGATION_ERROR", "Navigation failed: ${e.message}", e)
            }
            viewModel.clearNavigationEvent()
        }
    }

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }
    val isProcessing = viewModel.isLoading.value
    val scanResult = viewModel.scanResult.value

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission = granted
    }

    // Gallery picker
    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            capturedImageUri = it
        }
    }

    val previewView = remember { PreviewView(context) }
    val imageCaptureUseCase = remember { mutableStateOf<ImageCapture?>(null) }

    DisposableEffect(previewView, lifecycleOwner) {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            try {
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder()
                    .build()
                    .also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }

                val imageCapture = ImageCapture.Builder()
                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                    .build()

                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(
                    lifecycleOwner,
                    androidx.camera.core.CameraSelector.DEFAULT_BACK_CAMERA,
                    preview,
                    imageCapture
                )
                imageCaptureUseCase.value = imageCapture
            } catch (e: Exception) {
                Log.e("ScannerScreen", "Camera error", e)
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            imageCaptureUseCase.value = null
        }
    }

    fun takePicture() {
        FeedbackUtils.captureHaptic(context)
        val imageCapture = imageCaptureUseCase.value ?: return
        val file = File.createTempFile(
            "IMG_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())}",
            ".jpg",
            context.cacheDir
        )
        val outputOptions = ImageCapture.OutputFileOptions.Builder(file).build()
        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onError(exc: ImageCaptureException) {
                    Log.e("ScannerScreen", "Image capture failed", exc)
                }
                override fun onImageSaved(output: ImageCapture.OutputFileResults) {
                    capturedImageUri = output.savedUri ?: Uri.fromFile(file)
                }
            }
        )
    }

    if (!hasPermission) {
        PermissionDeniedScreenDark {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    } else {
        ScannerContentDark(
            modifier = Modifier.fillMaxSize(),
            previewView = previewView,
            onTakePicture = ::takePicture,
            capturedImageUri = capturedImageUri,
            isProcessing = isProcessing,
            scanResult = scanResult,
            onRetryClicked = { capturedImageUri = null },
            onAnalyzeClicked = {
                capturedImageUri?.let {
                    FeedbackUtils.analyzeHaptic(context)
                    viewModel.analyzeImage(
                        context = context,
                        imageUri = it,
                    )
                }
            },
            onGalleryClicked = {
                galleryLauncher.launch("image/*")
            }
        )
    }
}

@Composable
fun ScannerContentDark(
    modifier: Modifier = Modifier,
    previewView: PreviewView,
    onTakePicture: () -> Unit,
    capturedImageUri: Uri?,
    isProcessing: Boolean,
    scanResult: ScanResult?,
    onRetryClicked: () -> Unit,
    onAnalyzeClicked: () -> Unit,
    onGalleryClicked: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkTheme.Background)
    ) {
        // Camera or Image Preview
        if (capturedImageUri != null) {
            AsyncImage(
                model = capturedImageUri,
                contentDescription = "Captured Image",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
            )
        } else {
            AndroidView(
                factory = { previewView },
                modifier = Modifier.fillMaxSize()
            )

            // Camera overlay
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Text(
                    "Point at the item to scan",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 20.dp)
                )
            }
        }

        // Bottom Buttons
        if (capturedImageUri == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 30.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Camera and Gallery Buttons Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Gallery Button
                        FloatingActionButton(
                            onClick = onGalleryClicked,
                            containerColor = DarkTheme.CardBackground,
                            modifier = Modifier.size(56.dp),
                            shape = CircleShape,
                            elevation = FloatingActionButtonDefaults.elevation(
                                defaultElevation = 8.dp
                            )
                        ) {
                            Icon(
                                Icons.Default.PhotoLibrary,
                                contentDescription = "Gallery",
                                tint = DarkTheme.GreenLight,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        // Camera Button (Main)
                        CaptureButtonDark(
                            onClick = onTakePicture,
                            enabled = !isProcessing
                        )

                        // Placeholder for symmetry
                        Spacer(modifier = Modifier.size(56.dp))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "📸 Tap to capture or choose from gallery",
                        color = DarkTheme.TextSecondary,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Image Preview Actions
        if (capturedImageUri != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 30.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                ImagePreviewAndActionsDark(
                    onRetryClicked = onRetryClicked,
                    onAnalyzeClicked = onAnalyzeClicked,
                    isProcessing = isProcessing
                )
            }
        }

        // Loading State
        if (isProcessing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator(
                        color = DarkTheme.GreenLight,
                        strokeWidth = 4.dp,
                        modifier = Modifier.size(60.dp)
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        "Analyzing image...",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "This may take up to 2 minutes",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun CaptureButtonDark(
    onClick: () -> Unit,
    enabled: Boolean
) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = DarkTheme.GreenPrimary,
        modifier = Modifier.size(90.dp),
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 12.dp,
            pressedElevation = 20.dp
        )
    ) {
        Icon(
            imageVector = Icons.Default.CameraAlt,
            contentDescription = "Capture",
            tint = Color.White,
            modifier = Modifier.size(40.dp)
        )
    }
}

@Composable
fun ImagePreviewAndActionsDark(
    onRetryClicked: () -> Unit,
    onAnalyzeClicked: () -> Unit,
    isProcessing: Boolean
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        // Action Buttons with better styling
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            // Retake Button
            OutlinedButton(
                onClick = onRetryClicked,
                enabled = !isProcessing,
                modifier = Modifier
                    .weight(1f)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, DarkTheme.GreenLight),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = DarkTheme.GreenLight
                )
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Retake",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Analyze Button (Primary)
            Button(
                onClick = onAnalyzeClicked,
                enabled = !isProcessing,
                modifier = Modifier
                    .weight(1.2f)
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkTheme.GreenPrimary
                )
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                        color = Color.White
                    )
                } else {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    if (isProcessing) "Processing..." else "Analyze",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Info Text
        Text(
            "📸 Ensure good lighting for better results",
            color = DarkTheme.TextSecondary,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun PermissionDeniedScreenDark(
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkTheme.Background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon with background
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(DarkTheme.CardBackground),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Block,
                    contentDescription = null,
                    tint = Color(0xFFEF5350),
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                "Camera Permission Required",
                style = MaterialTheme.typography.headlineSmall,
                color = DarkTheme.TextPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                "We need camera access to scan waste items and analyze their environmental impact.",
                textAlign = TextAlign.Center,
                color = DarkTheme.TextSecondary,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onRetry,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkTheme.GreenPrimary
                )
            ) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Grant Permission",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(onClick = onRetry) {
                Text(
                    "Not now",
                    color = DarkTheme.TextSecondary,
                    fontSize = 14.sp
                )
            }
        }
    }
}