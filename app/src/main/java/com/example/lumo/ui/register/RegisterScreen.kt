package com.example.lumo.ui.register

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.result.launch
import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.lumo.theme.*
import com.example.lumo.ui.LumoIcons
import com.example.lumo.ui.login.LumoBackground
import com.example.lumo.ui.login.SocialButton
import kotlinx.coroutines.delay

@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onNavigateToLogin: () -> Unit,
    onRegistrationSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val email by viewModel.email.collectAsStateWithLifecycle()
    val password by viewModel.password.collectAsStateWithLifecycle()
    val confirmPassword by viewModel.confirmPassword.collectAsStateWithLifecycle()
    val rememberMe by viewModel.rememberMe.collectAsStateWithLifecycle()
    val currentStep by viewModel.currentStep.collectAsStateWithLifecycle()
    val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()
    
    val licenseBitmap by viewModel.licenseBitmap.collectAsStateWithLifecycle()
    val faceBitmap by viewModel.faceBitmap.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current

    // Camera Launcher for capturing actual photos
    val licenseCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.captureLicense(bitmap)
        }
    }

    val licensePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            licenseCameraLauncher.launch()
        } else {
            viewModel.setErrorMessage("Se requiere permiso de cámara para validar su licencia.")
        }
    }

    val faceCameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            viewModel.captureFace(bitmap)
        }
    }

    val facePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            faceCameraLauncher.launch()
        } else {
            viewModel.setErrorMessage("Se requiere permiso de cámara para validar su rostro.")
        }
    }

    val checkAndLaunchLicenseCamera = {
        val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CAMERA
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            licenseCameraLauncher.launch()
        } else {
            licensePermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    val checkAndLaunchFaceCamera = {
        val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.CAMERA
        ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        if (hasPermission) {
            faceCameraLauncher.launch()
        } else {
            facePermissionLauncher.launch(android.Manifest.permission.CAMERA)
        }
    }

    LumoBackground(modifier = modifier) {
        AnimatedContent(
            targetState = currentStep,
            transitionSpec = {
                fadeIn() togetherWith fadeOut()
            },
            label = "StepTransition"
        ) { step ->
            when (step) {
                RegisterStep.Form -> {
                    RegisterFormStep(
                        email = email,
                        password = password,
                        confirmPassword = confirmPassword,
                        rememberMe = rememberMe,
                        onEmailChanged = viewModel::onEmailChanged,
                        onPasswordChanged = viewModel::onPasswordChanged,
                        onConfirmPasswordChanged = viewModel::onConfirmPasswordChanged,
                        onRememberMeChanged = viewModel::onRememberMeChanged,
                        onSubmit = viewModel::submitForm,
                        onNavigateToLogin = onNavigateToLogin
                    )
                }
                RegisterStep.LicenseCapture -> {
                    LicenseCaptureStep(
                        capturedBitmap = licenseBitmap,
                        onCapture = { checkAndLaunchLicenseCamera() },
                        onCancel = viewModel::cancelRegistration
                    )
                }
                RegisterStep.LicenseLoading -> {
                    ValidationLoadingStep(
                        message = "Espere un momento. Estamos validando su licencia de conducir.",
                        onCancel = viewModel::cancelRegistration
                    )
                }
                RegisterStep.LicenseValid -> {
                    LaunchedEffect(Unit) {
                        delay(2000)
                        viewModel.proceedToFaceCapture()
                    }
                    ValidationSuccessStep(
                        stepTitle = "Validación de licencia",
                        message = "Licencia de conducir validada\nContinuando al siguiente paso...",
                        onCancel = viewModel::cancelRegistration
                    )
                }
                RegisterStep.FaceCapture -> {
                    FaceCaptureStep(
                        capturedBitmap = faceBitmap,
                        onCapture = { checkAndLaunchFaceCamera() },
                        onCancel = viewModel::cancelRegistration
                    )
                }
                RegisterStep.FaceLoading -> {
                    ValidationLoadingStep(
                        message = "Espere un momento. Estamos validando el rostro.",
                        onCancel = viewModel::cancelRegistration
                    )
                }
                RegisterStep.FaceValid -> {
                    LaunchedEffect(Unit) {
                        delay(2000)
                        viewModel.proceedToPaymentCapture()
                    }
                    ValidationSuccessStep(
                        stepTitle = "Validación de rostro",
                        message = "Rostro validado\nContinuando al siguiente paso...",
                        onCancel = viewModel::cancelRegistration
                    )
                }
                RegisterStep.PaymentCapture -> {
                    RegisterPaymentCaptureStep(
                        onAddCard = { viewModel.proceedToSummaryFromPayment() },
                        onCancel = viewModel::cancelRegistration
                    )
                }
                RegisterStep.Summary -> {
                    SummaryStep(
                        email = email,
                        faceBitmap = faceBitmap,
                        onSubmit = { viewModel.submitRegistration(onRegistrationSuccess) },
                        onCancel = viewModel::cancelRegistration
                    )
                }
                RegisterStep.Success -> {
                    LaunchedEffect(Unit) {
                        delay(2500)
                        onRegistrationSuccess()
                    }
                    ValidationSuccessStep(
                        stepTitle = "Registro exitoso",
                        message = "Cuenta registrada\nRedirigiendo...",
                        onCancel = viewModel::cancelRegistration
                    )
                }
            }
        }

        errorMessage?.let { error ->
            AlertDialog(
                onDismissRequest = { viewModel.clearError() },
                title = { Text("Error") },
                text = { Text(error) },
                confirmButton = {
                    TextButton(onClick = { viewModel.clearError() }) {
                        Text("OK", color = LumoGreenStart)
                    }
                },
                containerColor = LumoDarkGray,
                titleContentColor = LumoWhite,
                textContentColor = LumoWhite
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterFormStep(
    email: String,
    password: String,
    confirmPassword: String,
    rememberMe: Boolean,
    onEmailChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onConfirmPasswordChanged: (String) -> Unit,
    onRememberMeChanged: (Boolean) -> Unit,
    onSubmit: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LUMO",
                color = LumoGreenStart,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.clickable { onNavigateToLogin() }
            ) {
                Text(
                    text = "¿Ya tienes una cuenta? ",
                    color = LumoWhite.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )
                Box(
                    modifier = Modifier
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(LumoGreenStart, LumoTealEnd)
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Inicia Sesión",
                        color = LumoWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(0.4f))

        // Glassmorphic Card container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color(0x3316A34A), // rgba(22, 163, 74, 0.2)
                    shape = RoundedCornerShape(24.dp)
                )
                .border(1.dp, LumoWhite.copy(alpha = 0.25f), RoundedCornerShape(24.dp))
                .padding(28.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "Registrarse",
                    color = LumoWhite,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "¡Feliz de que estés de vuelta!",
                    color = LumoWhite.copy(alpha = 0.8f),
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(24.dp))

                OutlinedTextField(
                    value = email,
                    onValueChange = onEmailChanged,
                    label = { Text("Correo", color = LumoWhite.copy(alpha = 0.6f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LumoGreenStart,
                        unfocusedBorderColor = LumoWhite.copy(alpha = 0.4f),
                        focusedContainerColor = Color(0x1A000000),
                        unfocusedContainerColor = Color(0x0D000000),
                        focusedLabelColor = LumoGreenStart,
                        unfocusedLabelColor = LumoWhite.copy(alpha = 0.6f),
                        focusedTextColor = LumoWhite,
                        unfocusedTextColor = LumoWhite
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = onPasswordChanged,
                    label = { Text("Contraseña", color = LumoWhite.copy(alpha = 0.6f)) },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) LumoIcons.Eye else LumoIcons.EyeSlash,
                                contentDescription = "Toggle password visibility",
                                tint = LumoWhite.copy(alpha = 0.7f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LumoGreenStart,
                        unfocusedBorderColor = LumoWhite.copy(alpha = 0.4f),
                        focusedContainerColor = Color(0x1A000000),
                        unfocusedContainerColor = Color(0x0D000000),
                        focusedLabelColor = LumoGreenStart,
                        unfocusedLabelColor = LumoWhite.copy(alpha = 0.6f),
                        focusedTextColor = LumoWhite,
                        unfocusedTextColor = LumoWhite
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = onConfirmPasswordChanged,
                    label = { Text("Confirmar contraseña", color = LumoWhite.copy(alpha = 0.6f)) },
                    singleLine = true,
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                            Icon(
                                imageVector = if (confirmPasswordVisible) LumoIcons.Eye else LumoIcons.EyeSlash,
                                contentDescription = "Toggle password visibility",
                                tint = LumoWhite.copy(alpha = 0.7f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LumoGreenStart,
                        unfocusedBorderColor = LumoWhite.copy(alpha = 0.4f),
                        focusedContainerColor = Color(0x1A000000),
                        unfocusedContainerColor = Color(0x0D000000),
                        focusedLabelColor = LumoGreenStart,
                        unfocusedLabelColor = LumoWhite.copy(alpha = 0.6f),
                        focusedTextColor = LumoWhite,
                        unfocusedTextColor = LumoWhite
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = rememberMe,
                        onCheckedChange = onRememberMeChanged,
                        colors = CheckboxDefaults.colors(
                            checkedColor = LumoGreenStart,
                            uncheckedColor = LumoWhite.copy(alpha = 0.4f),
                            checkmarkColor = LumoWhite
                        )
                    )
                    Text(
                        text = "Recordarme",
                        color = LumoWhite.copy(alpha = 0.8f),
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = onSubmit,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(LumoGreenStart, LumoTealEnd)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Continuar",
                            color = LumoWhite,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Divider(modifier = Modifier.weight(1f), color = LumoWhite.copy(alpha = 0.25f))
                    Text(
                        text = "o",
                        color = LumoWhite.copy(alpha = 0.7f),
                        modifier = Modifier.padding(horizontal = 16.dp),
                        fontSize = 14.sp
                    )
                    Divider(modifier = Modifier.weight(1f), color = LumoWhite.copy(alpha = 0.25f))
                }

                Spacer(modifier = Modifier.height(18.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SocialButton(icon = LumoIcons.Google, onClick = {})
                    Spacer(modifier = Modifier.width(20.dp))
                    SocialButton(icon = LumoIcons.Facebook, onClick = {})
                    Spacer(modifier = Modifier.width(20.dp))
                    SocialButton(icon = LumoIcons.Github, onClick = {})
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
    }
}

@Composable
fun LicenseCaptureStep(
    capturedBitmap: Bitmap?,
    onCapture: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Tómale una foto a tu licencia de conducir vigente",
            color = LumoWhite,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 32.dp)
                .background(Color(0xFF131915), shape = RoundedCornerShape(24.dp))
                .border(1.dp, LumoWhite.copy(alpha = 0.1f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (capturedBitmap != null) {
                // Show the actual captured picture!
                Image(
                    bitmap = capturedBitmap.asImageBitmap(),
                    contentDescription = "Captured license photo",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(24.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .width(280.dp)
                        .height(180.dp)
                        .background(Color(0xFF2E3D34), shape = RoundedCornerShape(16.dp))
                        .border(2.dp, LumoWhite.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("ESTADO DE VERACRUZ", color = LumoWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("LICENCIA DE CONDUCIR", color = LumoTealAccent, fontSize = 8.sp)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("No. 2804917530", color = LumoWhite, fontSize = 9.sp)
                            Text("MARIA FERNANDA\nRUIZ LOPEZ", color = LumoWhite, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text("VIGENCIA: 18/10/2026", color = LumoWhite, fontSize = 8.sp)
                        }
                        Box(
                            modifier = Modifier
                                .size(70.dp)
                                .background(Color(0x33000000), shape = RoundedCornerShape(8.dp))
                                .border(1.dp, LumoWhite.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = LumoIcons.User,
                                contentDescription = null,
                                tint = LumoWhite.copy(alpha = 0.4f),
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                }
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val bracketWidth = 310.dp.toPx()
                val bracketHeight = 210.dp.toPx()
                val left = (size.width - bracketWidth) / 2f
                val top = (size.height - bracketHeight) / 2f
                
                drawRoundRect(
                    color = LumoTealEnd,
                    topLeft = Offset(left, top),
                    size = Size(bracketWidth, bracketHeight),
                    cornerRadius = CornerRadius(20.dp.toPx()),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(LumoGreenStart, LumoTealEnd)
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onCapture() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = LumoIcons.Camera,
                    contentDescription = "Open Camera",
                    tint = LumoWhite,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Cancelar",
                color = LumoWhite.copy(alpha = 0.8f),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable { onCancel() }
                    .padding(8.dp)
            )
        }
    }
}

@Composable
fun ValidationLoadingStep(
    message: String,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CircularProgressIndicator(
                color = LumoGreenStart,
                strokeWidth = 6.dp,
                modifier = Modifier.size(100.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = message,
                color = LumoWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }

        Text(
            text = "Cancelar",
            color = LumoWhite.copy(alpha = 0.8f),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clickable { onCancel() }
                .padding(8.dp)
        )
    }
}

@Composable
fun ValidationSuccessStep(
    stepTitle: String,
    message: String,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stepTitle,
            color = LumoTealAccent,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(LumoGreenStart, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = LumoIcons.Check,
                    contentDescription = "Success check",
                    tint = LumoWhite,
                    modifier = Modifier.size(48.dp)
                )
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text(
                text = message,
                color = LumoWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }

        Text(
            text = "Cancelar",
            color = LumoWhite.copy(alpha = 0.8f),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clickable { onCancel() }
                .padding(8.dp)
        )
    }
}

@Composable
fun FaceCaptureStep(
    capturedBitmap: Bitmap?,
    onCapture: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Centra tu rostro en el óvalo y no te muevas",
            color = LumoWhite,
            fontSize = 20.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(vertical = 32.dp)
                .background(Color(0xFF131915), shape = RoundedCornerShape(24.dp))
                .border(1.dp, LumoWhite.copy(alpha = 0.1f), RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (capturedBitmap != null) {
                // Show the actual captured face photo!
                Image(
                    bitmap = capturedBitmap.asImageBitmap(),
                    contentDescription = "Captured face photo",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(24.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = LumoIcons.User,
                        contentDescription = null,
                        tint = LumoWhite.copy(alpha = 0.3f),
                        modifier = Modifier.size(110.dp)
                    )
                }
            }

            Canvas(modifier = Modifier.fillMaxSize()) {
                val ovalWidth = 220.dp.toPx()
                val ovalHeight = 280.dp.toPx()
                val left = (size.width - ovalWidth) / 2f
                val top = (size.height - ovalHeight) / 2f
                
                drawOval(
                    color = LumoTealEnd,
                    topLeft = Offset(left, top),
                    size = Size(ovalWidth, ovalHeight),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
                    )
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(bottom = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(LumoGreenStart, LumoTealEnd)
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onCapture() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = LumoIcons.Camera,
                    contentDescription = "Open camera for face",
                    tint = LumoWhite,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Cancelar",
                color = LumoWhite.copy(alpha = 0.8f),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable { onCancel() }
                    .padding(8.dp)
            )
        }
    }
}

@Composable
fun SummaryStep(
    email: String,
    faceBitmap: Bitmap?,
    onSubmit: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Resumen",
            color = LumoTealAccent,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .background(Color(0xFF2E3D34), CircleShape)
                    .border(2.dp, LumoTealEnd, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (faceBitmap != null) {
                    Image(
                        bitmap = faceBitmap.asImageBitmap(),
                        contentDescription = "Face thumbnail",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = LumoIcons.User,
                        contentDescription = null,
                        tint = LumoWhite.copy(alpha = 0.5f),
                        modifier = Modifier.size(70.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Correo: $email",
                color = LumoWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            Column(
                modifier = Modifier.padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ChecklistItem(text = "Licencia de conducir validada")
                ChecklistItem(text = "Rostro validado")
                ChecklistItem(text = "Método de pago validado")
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onSubmit,
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(LumoGreenStart, LumoTealEnd)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Registrarse",
                        color = LumoWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Cancelar",
                color = LumoWhite.copy(alpha = 0.8f),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clickable { onCancel() }
                    .padding(8.dp)
            )
        }
    }
}

@Composable
fun ChecklistItem(text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .background(LumoGreenStart, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = LumoIcons.Check,
                contentDescription = "checked",
                tint = LumoWhite,
                modifier = Modifier.size(14.dp)
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = text,
            color = LumoWhite.copy(alpha = 0.9f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterPaymentCaptureStep(
    onAddCard: () -> Unit,
    onCancel: () -> Unit
) {
    var selectedCardType by remember { mutableStateOf("VISA") }
    var holderName by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var expiryDate by remember { mutableStateOf("") }
    var cvvCode by remember { mutableStateOf("") }

    var cardNumberError by remember { mutableStateOf(false) }
    var expiryDateError by remember { mutableStateOf(false) }
    var cvvCodeError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // LUMO Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = "LUMO",
                color = LumoGreenStart,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Title
        Text(
            text = "Agregar Tarjeta",
            color = LumoWhite,
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )

        Spacer(modifier = Modifier.height(18.dp))

        // Card Brand selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // VISA card
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(40.dp)
                    .background(
                        if (selectedCardType == "VISA") Color.White else Color(0xFF1F2937),
                        RoundedCornerShape(8.dp)
                    )
                    .border(
                        width = if (selectedCardType == "VISA") 2.dp else 1.dp,
                        color = if (selectedCardType == "VISA") LumoGreenStart else Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { selectedCardType = "VISA" }
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "VISA",
                    color = if (selectedCardType == "VISA") Color(0xFF1A1F71) else LumoWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }

            // Mastercard card
            Box(
                modifier = Modifier
                    .width(70.dp)
                    .height(40.dp)
                    .background(
                        if (selectedCardType == "MASTERCARD") Color.White else Color(0xFF1F2937),
                        RoundedCornerShape(8.dp)
                    )
                    .border(
                        width = if (selectedCardType == "MASTERCARD") 2.dp else 1.dp,
                        color = if (selectedCardType == "MASTERCARD") LumoGreenStart else Color.White.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .clickable { selectedCardType = "MASTERCARD" }
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Mastercard",
                    color = if (selectedCardType == "MASTERCARD") LumoWhite else LumoWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Escanear Tarjeta Row (Simulado)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    holderName = "María Fernanda Ruiz"
                    cardNumber = "4556 2300 8912 6744"
                    expiryDate = "09/30"
                    cvvCode = "998"
                    cardNumberError = false
                    expiryDateError = false
                    cvvCodeError = false
                }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = LumoIcons.Camera,
                contentDescription = null,
                tint = LumoTealAccent,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Escanear Tarjeta (Simulado)",
                color = LumoTealAccent,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // TextFields
        OutlinedTextField(
            value = holderName,
            onValueChange = { input ->
                if (input.all { it.isLetter() || it == ' ' || "áéíóúÁÉÍÓÚñÑüÜ".contains(it) }) {
                    holderName = input
                }
            },
            label = { Text("Nombre Del Titular", color = LumoWhite.copy(alpha = 0.6f)) },
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LumoGreenStart,
                unfocusedBorderColor = LumoWhite.copy(alpha = 0.4f),
                focusedContainerColor = Color(0x1A000000),
                unfocusedContainerColor = Color(0x0D000000),
                focusedLabelColor = LumoGreenStart,
                unfocusedLabelColor = LumoWhite.copy(alpha = 0.6f),
                focusedTextColor = LumoWhite,
                unfocusedTextColor = LumoWhite
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = cardNumber,
            onValueChange = { input ->
                val clean = input.filter { it.isDigit() }
                if (clean.length <= 16) {
                    cardNumber = clean.chunked(4).joinToString(" ")
                    cardNumberError = clean.length < 16
                }
            },
            label = { Text("Número De La Tarjeta", color = LumoWhite.copy(alpha = 0.6f)) },
            singleLine = true,
            isError = cardNumberError,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LumoGreenStart,
                unfocusedBorderColor = LumoWhite.copy(alpha = 0.4f),
                focusedContainerColor = Color(0x1A000000),
                unfocusedContainerColor = Color(0x0D000000),
                focusedLabelColor = LumoGreenStart,
                unfocusedLabelColor = LumoWhite.copy(alpha = 0.6f),
                focusedTextColor = LumoWhite,
                unfocusedTextColor = LumoWhite,
                errorBorderColor = LumoError
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )
        if (cardNumberError) {
            Text("Ingresa los 16 dígitos de la tarjeta.", color = LumoError, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = expiryDate,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        if (digits.length <= 4) {
                            if (digits.length >= 3) {
                                val month = digits.substring(0, 2).toIntOrNull() ?: 1
                                val validMonth = month in 1..12
                                expiryDate = "${digits.substring(0, 2)}/${digits.substring(2)}"
                                expiryDateError = !validMonth || digits.length < 4
                            } else {
                                expiryDate = digits
                                expiryDateError = false
                            }
                        }
                    },
                    label = { Text("Fecha De Expiración", color = LumoWhite.copy(alpha = 0.6f)) },
                    placeholder = { Text("MM/YY", color = LumoWhite.copy(alpha = 0.3f)) },
                    singleLine = true,
                    isError = expiryDateError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LumoGreenStart,
                        unfocusedBorderColor = LumoWhite.copy(alpha = 0.4f),
                        focusedContainerColor = Color(0x1A000000),
                        unfocusedContainerColor = Color(0x0D000000),
                        focusedLabelColor = LumoGreenStart,
                        unfocusedLabelColor = LumoWhite.copy(alpha = 0.6f),
                        focusedTextColor = LumoWhite,
                        unfocusedTextColor = LumoWhite,
                        errorBorderColor = LumoError
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                if (expiryDateError) {
                    Text("Mes inválido (01-12).", color = LumoError, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = cvvCode,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        if (digits.length <= 3) {
                            cvvCode = digits
                            cvvCodeError = digits.length < 3
                        }
                    },
                    label = { Text("Código De Seguridad", color = LumoWhite.copy(alpha = 0.6f)) },
                    placeholder = { Text("CVV", color = LumoWhite.copy(alpha = 0.3f)) },
                    singleLine = true,
                    isError = cvvCodeError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LumoGreenStart,
                        unfocusedBorderColor = LumoWhite.copy(alpha = 0.4f),
                        focusedContainerColor = Color(0x1A000000),
                        unfocusedContainerColor = Color(0x0D000000),
                        focusedLabelColor = LumoGreenStart,
                        unfocusedLabelColor = LumoWhite.copy(alpha = 0.6f),
                        focusedTextColor = LumoWhite,
                        unfocusedTextColor = LumoWhite,
                        errorBorderColor = LumoError
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
                if (cvvCodeError) {
                    Text("Ingresa los 3 dígitos del CVV.", color = LumoError, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Agregar Button
        val isValid = holderName.isNotBlank() && 
                      cardNumber.replace(" ", "").length == 16 && 
                      expiryDate.replace("/", "").length == 4 && 
                      !expiryDateError &&
                      cvvCode.length == 3
                      
        Button(
            onClick = {
                if (isValid) {
                    onAddCard()
                }
            },
            enabled = isValid,
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent
            ),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(54.dp),
            shape = RoundedCornerShape(24.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = if (isValid) {
                                listOf(LumoGreenStart, LumoTealEnd)
                            } else {
                                listOf(Color(0xFF374151), Color(0xFF1F2937))
                            }
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Agregar",
                    color = if (isValid) LumoWhite else LumoGray,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Cancelar Button
        Text(
            text = "Cancelar",
            color = LumoWhite.copy(alpha = 0.8f),
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier
                .clickable { onCancel() }
                .padding(8.dp)
        )
    }
}
