package com.example.lumo.ui.login

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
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

@Composable
fun LumoBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0F1B13),
                        LumoDarkBg,
                        Color(0xFF070B08)
                    )
                )
            )
    ) {
        // Draw the vehicle repeating pattern
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height
            val carWidth = 60.dp.toPx()
            val carHeight = 24.dp.toPx()
            val xSpacing = 110.dp.toPx()
            val ySpacing = 65.dp.toPx()
            
            val strokeColor = Color(0x06FFFFFF) // Very subtle pattern
            
            var y = 0f
            while (y < height) {
                var x = if ((y / ySpacing).toInt() % 2 == 0) 0f else xSpacing / 2f
                while (x < width) {
                    val path = Path().apply {
                        moveTo(x, y + carHeight * 0.7f)
                        lineTo(x + carWidth * 0.15f, y + carHeight * 0.7f)
                        cubicTo(
                            x + carWidth * 0.2f, y + carHeight * 0.7f,
                            x + carWidth * 0.25f, y + carHeight * 0.5f,
                            x + carWidth * 0.35f, y + carHeight * 0.4f
                        )
                        lineTo(x + carWidth * 0.5f, y + carHeight * 0.1f)
                        lineTo(x + carWidth * 0.7f, y + carHeight * 0.1f)
                        lineTo(x + carWidth * 0.85f, y + carHeight * 0.6f)
                        lineTo(x + carWidth * 0.95f, y + carHeight * 0.6f)
                        lineTo(x + carWidth, y + carHeight * 0.7f)
                        lineTo(x + carWidth, y + carHeight * 0.9f)
                        lineTo(x + carWidth * 0.85f, y + carHeight * 0.9f)
                        arcTo(
                            rect = androidx.compose.ui.geometry.Rect(
                                left = x + carWidth * 0.7f,
                                top = y + carHeight * 0.7f,
                                right = x + carWidth * 0.85f,
                                bottom = y + carHeight * 1.1f
                            ),
                            startAngleDegrees = 0f,
                            sweepAngleDegrees = -180f,
                            forceMoveTo = false
                        )
                        lineTo(x + carWidth * 0.3f, y + carHeight * 0.9f)
                        arcTo(
                            rect = androidx.compose.ui.geometry.Rect(
                                left = x + carWidth * 0.15f,
                                top = y + carHeight * 0.7f,
                                right = x + carWidth * 0.3f,
                                bottom = y + carHeight * 1.1f
                            ),
                            startAngleDegrees = 0f,
                            sweepAngleDegrees = -180f,
                            forceMoveTo = false
                        )
                        lineTo(x, y + carHeight * 0.9f)
                        close()
                    }
                    drawPath(
                        path = path,
                        color = strokeColor,
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                    x += xSpacing
                }
                y += ySpacing
            }
        }
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val email by viewModel.email.collectAsStateWithLifecycle()
    val password by viewModel.password.collectAsStateWithLifecycle()
    val rememberMe by viewModel.rememberMe.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    var passwordVisible by remember { mutableStateOf(false) }
    
    LumoBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header / Logo and Toggle Button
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
                    modifier = Modifier.clickable { onNavigateToRegister() }
                ) {
                    Text(
                        text = "¿No tienes una cuenta? ",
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
                            text = "Regístrate",
                            color = LumoWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.weight(0.4f))
            
            // Login Card Form Wrapped in Glassmorphism Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Color(0x3316A34A), // rgba(22, 163, 74, 0.2) translucent green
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
                        text = "Login",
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
                    
                    Spacer(modifier = Modifier.height(28.dp))
                    
                    // Email Field
                    OutlinedTextField(
                        value = email,
                        onValueChange = viewModel::onEmailChanged,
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
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Password Field
                    OutlinedTextField(
                        value = password,
                        onValueChange = viewModel::onPasswordChanged,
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
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Remember Me Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Checkbox(
                            checked = rememberMe,
                            onCheckedChange = viewModel::onRememberMeChanged,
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
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Login Button
                    Button(
                        onClick = { viewModel.login(onLoginSuccess) },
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
                            if (uiState is LoginUiState.Loading) {
                                CircularProgressIndicator(color = LumoWhite, modifier = Modifier.size(24.dp))
                            } else {
                                Text(
                                    text = "Iniciar sesión",
                                    color = LumoWhite,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Forgot Password Link
                    Text(
                        text = "¿Olvidaste la contraseña?",
                        color = LumoWhite.copy(alpha = 0.8f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { /* Handle forgot password */ }
                    )
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Social Divider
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
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    
                    // Social Networks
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
            
            // Error messaging
            if (uiState is LoginUiState.Error) {
                AlertDialog(
                    onDismissRequest = { viewModel.clearError() },
                    title = { Text("Error") },
                    text = { Text((uiState as LoginUiState.Error).message) },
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
}

@Composable
fun SocialButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(54.dp)
            .border(1.dp, LumoWhite.copy(alpha = 0.25f), RoundedCornerShape(27.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color.Unspecified,
            modifier = Modifier.size(24.dp)
        )
    }
}
