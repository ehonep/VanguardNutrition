package com.vanguard.nutrition.ui.screens.barcode

import android.util.Size
import androidx.camera.core.*
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.vanguard.nutrition.ui.components.MacroChip
import com.vanguard.nutrition.ui.components.PremiumCard
import com.vanguard.nutrition.ui.theme.*

@Composable
fun BarcodeScannerScreen(
    onNavigateBack: () -> Unit = {},
    onFoodFound: (Long) -> Unit = {},
    viewModel: BarcodeScannerViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val accent = LocalAccentColor.current
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    Box(modifier = Modifier.fillMaxSize()) {
        // Camera preview
        if (!state.foodFound) {
            AndroidView(
                factory = { ctx ->
                    val previewView = PreviewView(ctx)
                    val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)

                    cameraProviderFuture.addListener({
                        val cameraProvider = cameraProviderFuture.get()
                        val preview = Preview.Builder().build().also {
                            it.setSurfaceProvider(previewView.surfaceProvider)
                        }

                        val imageAnalysis = ImageAnalysis.Builder()
                            .setTargetResolution(Size(1280, 720))
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()
                            .also { analysis ->
                                analysis.setAnalyzer(ContextCompat.getMainExecutor(ctx)) { imageProxy ->
                                    processBarcode(imageProxy) { barcode ->
                                        viewModel.onBarcodeDetected(barcode)
                                    }
                                }
                            }

                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                CameraSelector.DEFAULT_BACK_CAMERA,
                                preview,
                                imageAnalysis
                            )
                        } catch (e: Exception) {
                            // Camera binding failed
                        }
                    }, ContextCompat.getMainExecutor(ctx))

                    previewView
                },
                modifier = Modifier.fillMaxSize()
            )

            // Scan overlay
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                // Scan frame
                Box(
                    modifier = Modifier
                        .size(250.dp)
                        .border(2.dp, accent, RoundedCornerShape(Radius.L))
                )

                // Instructions
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 120.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "BARCODE SCANNEN",
                        style = MaterialTheme.typography.labelLarge.copy(letterSpacing = 3.sp),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(Spacing.S))
                    Text(
                        text = "Richte die Kamera auf den Barcode\ndes Lebensmittels",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Result overlay
        AnimatedVisibility(
            visible = state.foodFound,
            enter = slideInVertically { it } + fadeIn(),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = DarkColors.SurfaceElevated,
                shape = RoundedCornerShape(topStart = Radius.XXL, topEnd = Radius.XXL)
            ) {
                Column(modifier = Modifier.padding(Spacing.L)) {
                    if (state.foundFood != null) {
                        val food = state.foundFood!!

                        Icon(Icons.Default.CheckCircle, null, tint = NutritionColors.SuccessGreen, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(Spacing.S))
                        Text(food.name, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onBackground)
                        if (food.brand.isNotEmpty()) {
                            Text(food.brand, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(Spacing.M))
                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                            MacroChip("${food.caloriesPer100g.toInt()} kcal", NutritionColors.Calories)
                            MacroChip("P ${food.proteinPer100g.toInt()}g", NutritionColors.Protein)
                            MacroChip("K ${food.carbsPer100g.toInt()}g", NutritionColors.Carbs)
                            MacroChip("F ${food.fatPer100g.toInt()}g", NutritionColors.Fat)
                        }
                        Text("pro 100g", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                        Spacer(modifier = Modifier.height(Spacing.L))

                        Button(
                            onClick = { onFoodFound(food.id) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(Radius.L),
                            colors = ButtonDefaults.buttonColors(containerColor = accent)
                        ) {
                            Text("LOGGEN", color = Color.Black, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                        }
                    } else if (state.notFound) {
                        Icon(Icons.Default.SearchOff, null, tint = NutritionColors.WarningAmber, modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(Spacing.S))
                        Text("Produkt nicht gefunden", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                        Text("Barcode: ${state.lastBarcode}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(Spacing.M))

                        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.S)) {
                            OutlinedButton(
                                onClick = { viewModel.resetScan() },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(Radius.L)
                            ) { Text("Nochmal scannen") }
                            Button(
                                onClick = { /* Navigate to manual add */ },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(Radius.L),
                                colors = ButtonDefaults.buttonColors(containerColor = accent)
                            ) { Text("Manuell hinzufügen", color = Color.Black) }
                        }
                    }
                }
            }
        }

        // Back button
        IconButton(
            onClick = onNavigateBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(Spacing.M)
                .clip(RoundedCornerShape(Radius.Full))
                .background(Color.Black.copy(alpha = 0.5f))
        ) {
            Icon(Icons.Default.ArrowBack, "Zurück", tint = Color.White)
        }
    }
}

@androidx.annotation.OptIn(ExperimentalGetImage::class)
private fun processBarcode(imageProxy: ImageProxy, onBarcodeDetected: (String) -> Unit) {
    val mediaImage = imageProxy.image ?: run { imageProxy.close(); return }
    val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
    val scanner = BarcodeScanning.getClient()

    scanner.process(inputImage)
        .addOnSuccessListener { barcodes ->
            barcodes.firstOrNull()?.let { barcode ->
                barcode.rawValue?.let { value ->
                    if (barcode.format == Barcode.FORMAT_EAN_13 ||
                        barcode.format == Barcode.FORMAT_EAN_8 ||
                        barcode.format == Barcode.FORMAT_UPC_A ||
                        barcode.format == Barcode.FORMAT_UPC_E
                    ) {
                        onBarcodeDetected(value)
                    }
                }
            }
        }
        .addOnCompleteListener { imageProxy.close() }
}
