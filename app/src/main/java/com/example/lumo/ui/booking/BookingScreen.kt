package com.example.lumo.ui.booking

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.lumo.theme.*
import com.example.lumo.ui.LumoIcons
import com.example.lumo.ui.login.LumoBackground
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

// Data Models
data class CarInfo(
    val id: Int,
    val model: String,
    val color: String,
    val plate: String,
    val rate: String, // String representation e.g. "$300 / h"
    val hourlyPrice: Double, // Price in double for arithmetic operations
    val xOffsetFraction: Float,
    val yOffsetFraction: Float
)

data class CardInfo(
    val id: Int,
    val number: String,
    val name: String,
    val expiry: String,
    val type: String, // "VISA" or "MASTERCARD"
    val gradient: List<Color>
)

enum class LumoTab {
    Inicio,
    Viajes,
    Notificaciones,
    Perfil
}

enum class BookingStep {
    MapSelection,
    Payment,
    AddCard,
    Contactless,
    RideActive
}

data class PastTrip(
    val id: Int,
    val carModel: String,
    val totalAmount: Double,
    val imageResId: Int
)

data class LumoNotification(
    val id: Int,
    val title: String,
    val description: String,
    val isPaymentSuccess: Boolean
)

@Composable
fun BookingScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Tab navigation state
    var currentTab by remember { mutableStateOf(LumoTab.Inicio) }
    var showPaymentSuccessPopup by remember { mutableStateOf(false) }

    val pastTrips = remember {
        mutableStateListOf(
            PastTrip(1, "Nissan ARIYA", 420.0, com.example.lumo.R.drawable.nissan_ariya),
            PastTrip(2, "Nissan ARIYA", 420.0, com.example.lumo.R.drawable.nissan_ariya),
            PastTrip(3, "Nissan ARIYA", 420.0, com.example.lumo.R.drawable.nissan_ariya),
            PastTrip(4, "Nissan ARIYA", 420.0, com.example.lumo.R.drawable.nissan_ariya),
            PastTrip(5, "Nissan ARIYA", 420.0, com.example.lumo.R.drawable.nissan_ariya),
            PastTrip(6, "Nissan ARIYA", 420.0, com.example.lumo.R.drawable.nissan_ariya),
            PastTrip(7, "Nissan ARIYA", 420.0, com.example.lumo.R.drawable.nissan_ariya)
        )
    }

    val notifications = remember {
        mutableStateListOf(
            LumoNotification(1, "Pago Exitoso", "Total: $420", true),
            LumoNotification(2, "Reserva creada con exito", "Tu reserva del Nissan ya está creada", false),
            LumoNotification(3, "Pago Exitoso", "Total: $420", true),
            LumoNotification(4, "Reserva creada con exito", "Tu reserva del Nissan ya está creada", false),
            LumoNotification(5, "Reserva creada con exito", "Tu reserva del Nissan ya está creada", false),
            LumoNotification(6, "Pago Exitoso", "Total: $420", true),
            LumoNotification(7, "Reserva creada con exito", "Tu reserva del Nissan ya está creada", false)
        )
    }

    // Dismiss popup after delay
    LaunchedEffect(showPaymentSuccessPopup) {
        if (showPaymentSuccessPopup) {
            delay(3500)
            showPaymentSuccessPopup = false
        }
    }

    // Current Active Step
    var currentStep by remember { mutableStateOf(BookingStep.MapSelection) }

    // Mock Cars List
    val cars = remember {
        listOf(
            CarInfo(1, "Nissan ARIYA", "Plateado", "G32-B8T", "$300 / h", 300.0, 0.45f, 0.32f),
            CarInfo(2, "Tesla Model 3", "Blanco", "H89-X9Y", "$350 / h", 350.0, 0.3f, 0.48f),
            CarInfo(3, "BYD Seal", "Azul Marino", "A12-C34", "$320 / h", 320.0, 0.72f, 0.34f),
            CarInfo(4, "Kia EV6", "Rojo Metálico", "Z99-W88", "$310 / h", 310.0, 0.78f, 0.48f)
        )
    }

    var selectedCar by remember { mutableStateOf<CarInfo?>(null) }
    var isCarInfoVisible by remember { mutableStateOf(false) }

    // Mock Cards List
    val cards = remember {
        mutableStateListOf(
            CardInfo(
                1,
                "1237 6890 7654 5676",
                "Arina Hawadah",
                "10/24",
                "VISA",
                listOf(Color(0xFF8B5CF6), Color(0xFF3B82F6))
            ),
            CardInfo(
                2,
                "9876 5432 1098 7654",
                "Arina Hawadah",
                "12/28",
                "MASTERCARD",
                listOf(Color(0xFF3B82F6), Color(0xFF06B6D4))
            )
        )
    }

    var selectedCardIndex by remember { mutableStateOf(0) }

    // Help Dialog Overlay on Contactless Screen
    var showHelpOverlay by remember { mutableStateOf(false) }

    // Active Ride Metrics
    var secondsElapsed by remember { mutableStateOf(0) }
    var distanceTraveledKm by remember { mutableStateOf(0.0) }
    var calculatedCost by remember { mutableStateOf(0.0) }

    // Trigger timer only when RideActive step is present
    LaunchedEffect(currentStep) {
        if (currentStep == BookingStep.RideActive) {
            secondsElapsed = 0
            distanceTraveledKm = 0.0
            calculatedCost = 0.0
            while (currentStep == BookingStep.RideActive) {
                delay(1000)
                secondsElapsed += 1
                // Dynamic distance simulator
                distanceTraveledKm = (secondsElapsed * 0.07 * 10).roundToInt() / 10.0
                // Simulation rate: 1 second elapsed = 1 minute of ride.
                // 60 seconds = 60 minutes (1 hour)
                val fractionalHours = secondsElapsed / 60.0
                val pricePerHour = selectedCar?.hourlyPrice ?: 300.0
                calculatedCost = (fractionalHours * pricePerHour * 10).roundToInt() / 10.0
            }
        }
    }

    LumoBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Main Content Area with animated transitions
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (currentTab) {
                    LumoTab.Inicio -> {
                        AnimatedContent(
                            targetState = currentStep,
                            transitionSpec = {
                                fadeIn() togetherWith fadeOut()
                            },
                            label = "BookingStepTransition"
                        ) { step ->
                            when (step) {
                                BookingStep.MapSelection -> {
                                    MapSelectionScreen(
                                        cars = cars,
                                        selectedCar = selectedCar,
                                        isCarInfoVisible = isCarInfoVisible,
                                        onPinClick = { car ->
                                            selectedCar = car
                                            isCarInfoVisible = true
                                        },
                                        onDismissCarInfo = {
                                            isCarInfoVisible = false
                                        },
                                        onReserveClick = {
                                            val carModelName = selectedCar?.model ?: "Nissan ARIYA"
                                            notifications.add(
                                                LumoNotification(
                                                    id = notifications.size + 1,
                                                    title = "Reserva creada con exito",
                                                    description = "Tu reserva del $carModelName ya está creada",
                                                    isPaymentSuccess = false
                                                )
                                            )
                                            currentStep = BookingStep.Contactless
                                        }
                                    )
                                }
                                BookingStep.Payment -> {
                                    PaymentScreen(
                                        car = selectedCar ?: cars[0],
                                        cards = cards,
                                        selectedCardIndex = selectedCardIndex,
                                        calculatedCost = calculatedCost,
                                        onCardSelect = { selectedCardIndex = it },
                                        onAddCardClick = {
                                            currentStep = BookingStep.AddCard
                                        },
                                        onPayClick = {
                                            val carModelName = selectedCar?.model ?: "Nissan ARIYA"
                                            val finalCost = if (calculatedCost > 0.0) calculatedCost else 420.0
                                            notifications.add(
                                                LumoNotification(
                                                    id = notifications.size + 1,
                                                    title = "Pago Exitoso",
                                                    description = "Total: $${finalCost.toInt()}",
                                                    isPaymentSuccess = true
                                                )
                                            )
                                            pastTrips.add(
                                                PastTrip(
                                                    id = pastTrips.size + 1,
                                                    carModel = carModelName,
                                                    totalAmount = finalCost,
                                                    imageResId = com.example.lumo.R.drawable.nissan_ariya
                                                )
                                            )
                                            showPaymentSuccessPopup = true
                                            currentTab = LumoTab.Inicio

                                            selectedCar = null
                                            isCarInfoVisible = false
                                            secondsElapsed = 0
                                            distanceTraveledKm = 0.0
                                            calculatedCost = 0.0
                                            currentStep = BookingStep.MapSelection
                                        },
                                        onBackClick = {
                                            currentStep = BookingStep.MapSelection
                                        }
                                    )
                                }
                                BookingStep.AddCard -> {
                                    AddCardScreen(
                                        onAddCard = { number, name, expiry, type ->
                                            val grad = if (type == "VISA") {
                                                listOf(Color(0xFFEC4899), Color(0xFFF43F5E))
                                            } else {
                                                listOf(Color(0xFF10B981), Color(0xFF059669))
                                            }
                                            cards.add(
                                                CardInfo(
                                                    cards.size + 1,
                                                    number,
                                                    name,
                                                    expiry,
                                                    type,
                                                    grad
                                                )
                                            )
                                            selectedCardIndex = cards.size - 1
                                            currentStep = BookingStep.Payment
                                        },
                                        onBackClick = {
                                            currentStep = BookingStep.Payment
                                        }
                                    )
                                }
                                BookingStep.Contactless -> {
                                    ContactlessScreen(
                                        car = selectedCar ?: cars[0],
                                        onBackClick = {
                                            currentStep = BookingStep.MapSelection
                                        },
                                        onEnterCarClick = {
                                            currentStep = BookingStep.RideActive
                                        },
                                        showHelpOverlay = showHelpOverlay,
                                        onHelpToggle = { showHelpOverlay = it }
                                    )
                                }
                                BookingStep.RideActive -> {
                                    RideActiveScreen(
                                        car = selectedCar ?: cars[0],
                                        secondsElapsed = secondsElapsed,
                                        distanceKm = distanceTraveledKm,
                                        costMxn = calculatedCost,
                                        onTerminateRide = {
                                            val carModelName = selectedCar?.model ?: "Nissan ARIYA"
                                            notifications.add(
                                                LumoNotification(
                                                    id = notifications.size + 1,
                                                    title = "Reserva concluida con éxito",
                                                    description = "Tu reserva del $carModelName ha concluido",
                                                    isPaymentSuccess = false
                                                )
                                            )
                                            currentStep = BookingStep.Payment
                                        }
                                    )
                                }
                            }
                        }
                    }
                    LumoTab.Viajes -> {
                        PastTripsScreen(pastTrips = pastTrips)
                    }
                    LumoTab.Notificaciones -> {
                        NotificationsScreen(notifications = notifications)
                    }
                    LumoTab.Perfil -> {
                        ProfileScreen(
                            onLogout = onNavigateBack,
                            cards = cards
                        )
                    }
                }

                // Floating payment success popup
                if (showPaymentSuccessPopup && currentTab == LumoTab.Inicio && currentStep == BookingStep.MapSelection) {
                    PaymentSuccessPopup(onDismiss = { showPaymentSuccessPopup = false })
                }
            }

            // Bottom Navigation Bar
            val isBottomBarVisible = (currentTab != LumoTab.Inicio) || (currentStep == BookingStep.MapSelection || currentStep == BookingStep.RideActive)
            if (isBottomBarVisible) {
                LumoBottomBar(
                    currentTab = currentTab,
                    onTabSelected = { tab ->
                        currentTab = tab
                    }
                )
            }
        }
    }
}

// 1. SCREEN: MAP SELECTION WITH ANIMATING INFO SHEET
@Composable
fun MapSelectionScreen(
    cars: List<CarInfo>,
    selectedCar: CarInfo?,
    isCarInfoVisible: Boolean,
    onPinClick: (CarInfo) -> Unit,
    onDismissCarInfo: () -> Unit,
    onReserveClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            // LUMO Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "LUMO",
                    color = LumoGreenStart,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
            }

            // Greeting Section
            Text(
                text = "¡Hola María!",
                color = LumoWhite,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tu próximo viaje:",
                color = LumoWhite.copy(alpha = 0.7f),
                fontSize = 16.sp
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Main Map Area Container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFFE5E7EB), shape = RoundedCornerShape(32.dp))
                    .clip(RoundedCornerShape(32.dp))
                    .clickable(
                        onClick = onDismissCarInfo,
                        indication = null,
                        interactionSource = remember { MutableInteractionSource() }
                    )
            ) {
                // Vector / Drawn Custom Interactive Map representation
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val mapWidth = size.width
                    val mapHeight = size.height

                    // Draw stylized background map grid/roads
                    drawRect(color = Color(0xFFF3F4F6))

                    // Draw river (Blue curve)
                    val riverPath = Path().apply {
                        moveTo(0f, mapHeight * 0.45f)
                        cubicTo(
                            mapWidth * 0.3f, mapHeight * 0.35f,
                            mapWidth * 0.5f, mapHeight * 0.1f,
                            mapWidth, mapHeight * 0.08f
                        )
                        lineTo(mapWidth, mapHeight * 0.12f)
                        cubicTo(
                            mapWidth * 0.5f, mapHeight * 0.15f,
                            mapWidth * 0.3f, mapHeight * 0.4f,
                            0f, mapHeight * 0.49f
                        )
                        close()
                    }
                    drawPath(path = riverPath, color = Color(0xFFBFDBFE))

                    // Draw main yellow streets
                    val streetColor = Color(0xFFFDE047)
                    val streetStroke = Stroke(width = 10.dp.toPx())

                    // Road 1
                    drawLine(
                        color = streetColor,
                        start = Offset(0f, mapHeight * 0.5f),
                        end = Offset(mapWidth, mapHeight * 0.25f),
                        strokeWidth = streetStroke.width
                    )
                    // Road 2
                    drawLine(
                        color = streetColor,
                        start = Offset(mapWidth * 0.45f, 0f),
                        end = Offset(mapWidth * 0.45f, mapHeight),
                        strokeWidth = streetStroke.width
                    )
                    // Road 3
                    drawLine(
                        color = streetColor,
                        start = Offset(mapWidth * 0.1f, mapHeight * 0.3f),
                        end = Offset(mapWidth * 0.9f, mapHeight * 0.8f),
                        strokeWidth = streetStroke.width
                    )
                    // Road 4 (Complex loop)
                    drawCircle(
                        color = streetColor,
                        center = Offset(mapWidth * 0.65f, mapHeight * 0.55f),
                        radius = 40.dp.toPx(),
                        style = Stroke(width = 6.dp.toPx())
                    )

                    // Draw User Location Circle (Red dot with precision pulse circle)
                    val userLocation = Offset(mapWidth * 0.53f, mapHeight * 0.42f)
                    drawCircle(
                        color = Color(0x33EF4444),
                        center = userLocation,
                        radius = 35.dp.toPx()
                    )
                    drawCircle(
                        color = Color(0xFFEF4444),
                        center = userLocation,
                        radius = 10.dp.toPx()
                    )
                }

                // Render Pins dynamically at their locations
                cars.forEach { car ->
                    val x = car.xOffsetFraction
                    val y = car.yOffsetFraction
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(
                                x = (x * 280).dp, // Approx scale to container
                                y = (y * 500).dp
                            )
                            .size(36.dp)
                            .clickable { onPinClick(car) }
                    ) {
                        // Drawing custom pin
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val pinPath = Path().apply {
                                moveTo(size.width / 2f, size.height)
                                cubicTo(
                                    0f, size.height * 0.4f,
                                    0f, 0f,
                                    size.width / 2f, 0f
                                )
                                cubicTo(
                                    size.width, 0f,
                                    size.width, size.height * 0.4f,
                                    size.width / 2f, size.height
                                )
                                close()
                            }
                            drawPath(
                                path = pinPath,
                                color = if (selectedCar?.id == car.id) LumoTealEnd else Color(0xFFFCA5A5)
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 4.dp.toPx(),
                                center = Offset(size.width / 2f, size.height * 0.35f)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Animating Car Information panel sliding from bottom
        AnimatedVisibility(
            visible = isCarInfoVisible && selectedCar != null,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(durationMillis = 400, easing = FastOutSlowInEasing)
            ),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing)
            ),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            selectedCar?.let { car ->
                CarDetailsBottomSheet(
                    car = car,
                    onReserveClick = onReserveClick
                )
            }
        }
    }
}

@Composable
fun CarDetailsBottomSheet(
    car: CarInfo,
    onReserveClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xF2161A18), // Sleek premium dark-green tinted gray to match Lumo bg perfectly
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            )
            .border(
                width = 1.dp,
                color = LumoGreenStart.copy(alpha = 0.25f), // Matching brand green accent border
                shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
            )
            .padding(horizontal = 24.dp, vertical = 26.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Drag handle decoration
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(4.dp)
                    .background(Color.White.copy(alpha = 0.3f), RoundedCornerShape(2.dp))
            )
            Spacer(modifier = Modifier.height(18.dp))

            // Real Car Image Mockup
            Image(
                painter = painterResource(id = com.example.lumo.R.drawable.nissan_ariya),
                contentDescription = car.model,
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .height(130.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Car Specifications Styled like Prototipo
            Text(
                text = "Modelo:",
                color = LumoGray,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )
            Text(
                text = car.model,
                color = LumoWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Color:",
                color = LumoGray,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )
            Text(
                text = car.color,
                color = LumoWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Placas:",
                color = LumoGray,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )
            Text(
                text = car.plate,
                color = LumoWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tarifa:",
                color = LumoGray,
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal
            )
            Text(
                text = car.rate,
                color = LumoWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Reservar Button styled to match mockup
            Button(
                onClick = onReserveClick,
                contentPadding = PaddingValues(0.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(54.dp),
                shape = RoundedCornerShape(14.dp)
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
                        text = "Reservar",
                        color = LumoWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// 2. SCREEN: PAYMENT METHOD & BOOKING SUMMARY
@Composable
fun PaymentScreen(
    car: CarInfo,
    cards: List<CardInfo>,
    selectedCardIndex: Int,
    calculatedCost: Double,
    onCardSelect: (Int) -> Unit,
    onAddCardClick: () -> Unit,
    onPayClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val listState = rememberLazyListState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // Top Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Resumen del Pago",
                color = LumoWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Cancelar",
                color = LumoTealAccent,
                modifier = Modifier.clickable { onBackClick() },
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Cards Carousel (Horizontal Scroll View)
        Text(
            text = "Selecciona un método de pago:",
            color = LumoWhite,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        Box(modifier = Modifier.fillMaxWidth()) {
            LazyRow(
                state = listState,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(end = 40.dp)
            ) {
                itemsIndexed(cards) { index, card ->
                    CreditCardItem(
                        card = card,
                        isSelected = index == selectedCardIndex,
                        onSelect = { onCardSelect(index) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Add Payment Method Button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onAddCardClick() }
                .padding(vertical = 8.dp)
        ) {
            Text(
                text = "Agregar método de pago ",
                color = LumoWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(LumoGreenStart, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = LumoWhite,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Summary Card Frame
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1B231E), shape = RoundedCornerShape(24.dp))
                .border(1.dp, LumoWhite.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Tiny Car Graphic (Real Image)
                Image(
                    painter = painterResource(id = com.example.lumo.R.drawable.nissan_ariya),
                    contentDescription = car.model,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Summary Text
                SummaryRow(label = "Modelo:", value = car.model)
                Spacer(modifier = Modifier.height(8.dp))
                SummaryRow(label = "Color:", value = car.color)
                Spacer(modifier = Modifier.height(8.dp))
                SummaryRow(label = "Placas:", value = car.plate)
                Spacer(modifier = Modifier.height(8.dp))
                SummaryRow(label = "Tarifa base:", value = car.rate)
                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = LumoWhite.copy(alpha = 0.1f))
                Spacer(modifier = Modifier.height(12.dp))

                // Total calculated payment due
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total a Pagar:",
                        color = LumoWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$$calculatedCost MXN",
                        color = LumoGreenStart,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Pagar Button
                Button(
                    onClick = onPayClick,
                    contentPadding = PaddingValues(0.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp)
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
                            text = "Pagar y Finalizar",
                            color = LumoWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CreditCardItem(
    card: CardInfo,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    Box(
        modifier = Modifier
            .width(280.dp)
            .height(170.dp)
            .background(
                brush = Brush.horizontalGradient(colors = card.gradient),
                shape = RoundedCornerShape(20.dp)
            )
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) LumoGreenStart else LumoWhite.copy(alpha = 0.2f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onSelect() }
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Lumo Pay",
                    color = LumoWhite.copy(alpha = 0.8f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = card.type,
                    color = LumoWhite,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // Card chip and signal icon representation
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp, 24.dp)
                        .background(Color(0xFFFBBF24), RoundedCornerShape(4.dp))
                )
                // Wireless signal icon
                Canvas(modifier = Modifier.size(16.dp)) {
                    drawArc(
                        color = Color.White,
                        startAngle = -45f,
                        sweepAngle = 90f,
                        useCenter = false,
                        style = Stroke(width = 2.dp.toPx())
                    )
                }
            }

            // Card Number
            Text(
                text = card.number,
                color = LumoWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            // Card Holder Info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Name",
                        color = LumoWhite.copy(alpha = 0.6f),
                        fontSize = 10.sp
                    )
                    Text(
                        text = card.name,
                        color = LumoWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Expired Date",
                        color = LumoWhite.copy(alpha = 0.6f),
                        fontSize = 10.sp
                    )
                    Text(
                        text = card.expiry,
                        color = LumoWhite,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            color = LumoGray,
            fontSize = 15.sp
        )
        Text(
            text = value,
            color = LumoWhite,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// 3. SCREEN: ADD NEW CREDIT CARD
@Composable
fun AddCardScreen(
    onAddCard: (String, String, String, String) -> Unit,
    onBackClick: () -> Unit
) {
    var cardName by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCvv by remember { mutableStateOf("") }
    var cardType by remember { mutableStateOf("VISA") } // Default

    // Error messages for validation feedback
    var cardNumberError by remember { mutableStateOf(false) }
    var cardExpiryError by remember { mutableStateOf(false) }
    var cardCvvError by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.Start
    ) {
        // Back Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Agregar Tarjeta",
                color = LumoWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Cancelar",
                color = LumoTealAccent,
                modifier = Modifier.clickable { onBackClick() },
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Visa / Mastercard toggle preview
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (cardType == "VISA") Color(0x3310B981) else Color(0xFF1F2937),
                        RoundedCornerShape(12.dp)
                    )
                    .border(
                        1.dp,
                        if (cardType == "VISA") LumoGreenStart else Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { cardType = "VISA" }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("VISA", color = LumoWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(
                        if (cardType == "MASTERCARD") Color(0x3310B981) else Color(0xFF1F2937),
                        RoundedCornerShape(12.dp)
                    )
                    .border(
                        1.dp,
                        if (cardType == "MASTERCARD") LumoGreenStart else Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
                    .clickable { cardType = "MASTERCARD" }
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Mastercard", color = LumoWhite, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Simula Escanear Tarjeta
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clickable {
                    // Pre-fill fields with mock scan
                    cardName = "María Fernanda Ruiz"
                    cardNumber = "4556 2300 8912 6744"
                    cardExpiry = "09/30"
                    cardCvv = "998"
                    cardNumberError = false
                    cardExpiryError = false
                    cardCvvError = false
                }
                .padding(vertical = 8.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Info,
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

        Spacer(modifier = Modifier.height(24.dp))

        // Cardholder Name Input (Letters, spaces, and accented letters only)
        Text("Nombre Del Titular", color = LumoWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = cardName,
            onValueChange = { input ->
                // Regex matches spaces, basic A-Z, a-z and Spanish accented vowels/ñ
                if (input.all { it.isLetter() || it == ' ' || "áéíóúÁÉÍÓÚñÑüÜ".contains(it) }) {
                    cardName = input
                }
            },
            placeholder = { Text("Nombre", color = LumoGray.copy(alpha = 0.6f)) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = LumoWhite,
                unfocusedTextColor = LumoWhite,
                focusedBorderColor = LumoGreenStart,
                unfocusedBorderColor = LumoWhite.copy(alpha = 0.3f),
                focusedContainerColor = Color(0x1A000000),
                unfocusedContainerColor = Color(0x0D000000)
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Card Number Input (Digits and Spaces only)
        Text("Número De La Tarjeta", color = LumoWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = cardNumber,
            onValueChange = { input ->
                // Clean input: only digits
                val clean = input.filter { it.isDigit() }
                if (clean.length <= 16) {
                    // Group in 4s with spaces
                    cardNumber = clean.chunked(4).joinToString(" ")
                    cardNumberError = clean.length < 16
                }
            },
            placeholder = { Text("XXXX XXXX XXXX XXXX", color = LumoGray.copy(alpha = 0.6f)) },
            isError = cardNumberError,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = LumoWhite,
                unfocusedTextColor = LumoWhite,
                focusedBorderColor = LumoGreenStart,
                unfocusedBorderColor = LumoWhite.copy(alpha = 0.3f),
                focusedContainerColor = Color(0x1A000000),
                unfocusedContainerColor = Color(0x0D000000),
                errorBorderColor = LumoError
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )
        if (cardNumberError) {
            Text("Ingresa los 16 dígitos de la tarjeta.", color = LumoError, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Expiry & CVV Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Fecha De Expiración", color = LumoWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = cardExpiry,
                    onValueChange = { input ->
                        // Clean input: digits only
                        val digits = input.filter { it.isDigit() }
                        if (digits.length <= 4) {
                            if (digits.length >= 3) {
                                // Insert slash MM/YY
                                val month = digits.substring(0, 2).toIntOrNull() ?: 1
                                val validMonth = month in 1..12
                                cardExpiry = "${digits.substring(0, 2)}/${digits.substring(2)}"
                                cardExpiryError = !validMonth
                            } else {
                                cardExpiry = digits
                                cardExpiryError = false
                            }
                        }
                    },
                    placeholder = { Text("MM/YY", color = LumoGray.copy(alpha = 0.6f)) },
                    isError = cardExpiryError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = LumoWhite,
                        unfocusedTextColor = LumoWhite,
                        focusedBorderColor = LumoGreenStart,
                        unfocusedBorderColor = LumoWhite.copy(alpha = 0.3f),
                        focusedContainerColor = Color(0x1A000000),
                        unfocusedContainerColor = Color(0x0D000000),
                        errorBorderColor = LumoError
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (cardExpiryError) {
                    Text("Mes inválido (01-12).", color = LumoError, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text("Código De Seguridad", color = LumoWhite, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = cardCvv,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }
                        if (digits.length <= 4) {
                            cardCvv = digits
                            cardCvvError = digits.length < 3
                        }
                    },
                    placeholder = { Text("CVV", color = LumoGray.copy(alpha = 0.6f)) },
                    isError = cardCvvError,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = LumoWhite,
                        unfocusedTextColor = LumoWhite,
                        focusedBorderColor = LumoGreenStart,
                        unfocusedBorderColor = LumoWhite.copy(alpha = 0.3f),
                        focusedContainerColor = Color(0x1A000000),
                        unfocusedContainerColor = Color(0x0D000000),
                        errorBorderColor = LumoError
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                if (cardCvvError) {
                    Text("CVV debe ser de 3 o 4 dígitos.", color = LumoError, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(36.dp))

        // Agregar Button
        Button(
            onClick = {
                val digitsCard = cardNumber.filter { it.isDigit() }
                val digitsCvv = cardCvv.filter { it.isDigit() }
                
                // Expiry validation check
                var isExpiryValid = false
                if (cardExpiry.length == 5 && cardExpiry.contains("/")) {
                    val parts = cardExpiry.split("/")
                    val month = parts[0].toIntOrNull() ?: 0
                    if (month in 1..12) {
                        isExpiryValid = true
                    }
                }

                cardNumberError = digitsCard.length < 16
                cardCvvError = digitsCvv.length < 3
                cardExpiryError = !isExpiryValid

                if (cardName.isNotBlank() && !cardNumberError && !cardExpiryError && !cardCvvError) {
                    onAddCard(cardNumber, cardName, cardExpiry, cardType)
                }
            },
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
                    text = "Agregar",
                    color = LumoWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

// 4. SCREEN: CONTACTLESS UNLOCK & ACTIVE KEY
@Composable
fun ContactlessScreen(
    car: CarInfo,
    onBackClick: () -> Unit,
    onEnterCarClick: () -> Unit,
    showHelpOverlay: Boolean,
    onHelpToggle: (Boolean) -> Unit
) {
    // Hardware accelerated smooth pulsing waves
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulseProgress"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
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

                // Help Button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { onHelpToggle(true) }
                ) {
                    Text(text = "Ayuda ", color = LumoWhite, fontSize = 16.sp)
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .background(LumoGreenStart, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("i", color = LumoWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Map and Info Panel
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1B231E), RoundedCornerShape(28.dp))
                    .border(1.dp, LumoWhite.copy(alpha = 0.15f), RoundedCornerShape(28.dp))
                    .padding(16.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Mini Map (Showing single reserved car location)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .background(Color(0xFFE5E7EB), RoundedCornerShape(20.dp))
                            .clip(RoundedCornerShape(20.dp))
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(Color(0xFFF3F4F6))

                            // Draw a simple road grid
                            drawLine(Color(0xFFFDE047), Offset(0f, size.height * 0.6f), Offset(size.width, size.height * 0.4f), 8.dp.toPx())
                            drawLine(Color(0xFFFDE047), Offset(size.width * 0.5f, 0f), Offset(size.width * 0.5f, size.height), 8.dp.toPx())

                            // User Point
                            drawCircle(color = Color(0x33EF4444), radius = 20.dp.toPx(), center = Offset(size.width * 0.4f, size.height * 0.55f))
                            drawCircle(color = Color(0xFFEF4444), radius = 6.dp.toPx(), center = Offset(size.width * 0.4f, size.height * 0.55f))

                            // Reserved Car Point
                            drawCircle(color = Color(0xFF06B6D4), radius = 10.dp.toPx(), center = Offset(size.width * 0.65f, size.height * 0.45f))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Car Details Summary
                    SummaryRow(label = "Modelo:", value = car.model)
                    Spacer(modifier = Modifier.height(6.dp))
                    SummaryRow(label = "Color:", value = car.color)
                    Spacer(modifier = Modifier.height(6.dp))
                    SummaryRow(label = "Placas:", value = car.plate)
                }
            }

            Spacer(modifier = Modifier.weight(0.2f))

            // Pulsing Contactless Key Action Area (High Premium Animations)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(200.dp)
            ) {
                // Hardware accelerated smooth concentric ripples
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val maxRadius = size.minDimension / 2f
                    val minRadius = 55.dp.toPx() // Starts right outside the 110.dp button radius
                    
                    for (i in 0 until 3) {
                        val progress = (pulseProgress + i / 3f) % 1f
                        val radius = minRadius + progress * (maxRadius - minRadius)
                        val alpha = (1f - progress) * 0.7f
                        
                        // Subtle inner glowing ring fill
                        drawCircle(
                            color = LumoGreenStart.copy(alpha = alpha * 0.15f),
                            radius = radius
                        )
                        // Sharp ring stroke outline
                        drawCircle(
                            color = LumoGreenStart.copy(alpha = alpha),
                            radius = radius,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                // Main Circular Button
                Box(
                    modifier = Modifier
                        .size(110.dp)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(LumoGreenStart, LumoTealEnd)
                            ),
                            shape = CircleShape
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                        .clickable { onEnterCarClick() },
                    contentAlignment = Alignment.Center
                ) {
                    // Stylized contactless wave icon, centered and with rounded caps
                    Canvas(modifier = Modifier.size(46.dp)) {
                        val w = size.width
                        val h = size.height
                        val strokeWidth = 3.5.dp.toPx()
                        
                        // Common center for the concentric wave arcs to the left of the canvas
                        val arcCenter = Offset(-w * 0.15f, h * 0.5f)
                        val radii = listOf(w * 0.38f, w * 0.58f, w * 0.78f, w * 0.98f)
                        
                        radii.forEach { radius ->
                            drawArc(
                                color = Color.White,
                                startAngle = -45f,
                                sweepAngle = 90f,
                                useCenter = false,
                                topLeft = Offset(arcCenter.x - radius, arcCenter.y - radius),
                                size = Size(radius * 2f, radius * 2f),
                                style = Stroke(width = strokeWidth, cap = androidx.compose.ui.graphics.StrokeCap.Round)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Aproxime",
                color = LumoWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Ya estoy en el coche Button
            Button(
                onClick = onEnterCarClick,
                colors = ButtonDefaults.buttonColors(containerColor = LumoGreenStart),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(50.dp)
            ) {
                Text(
                    text = "Ya estoy en el coche / Ya lo encontré",
                    color = LumoWhite,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.weight(0.4f))

            // Driver Door Handle Guide Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x2610B981), RoundedCornerShape(20.dp))
                    .border(1.dp, LumoGreenStart.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    .padding(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(LumoWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("?", color = LumoDarkBg, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Acerque el dispositivo a la manija de la puerta del conductor",
                        color = LumoWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Cancelar reserva",
                color = LumoGray,
                modifier = Modifier
                    .clickable { onBackClick() }
                    .padding(8.dp),
                fontSize = 15.sp
            )
        }

        // Overlay Ayuda (Modal sobrepuesto al darle click al boton de ayuda)
        if (showHelpOverlay) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.8f))
                    .clickable { onHelpToggle(false) },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .background(Color(0xFF1F2937), RoundedCornerShape(24.dp))
                        .border(1.dp, LumoWhite.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                        .padding(24.dp)
                        .clickable(enabled = false) {} // Prevent click-through
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "Ayuda de Reserva",
                            color = LumoWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        HelpOptionItem(text = "No abre el coche") {
                            onHelpToggle(false)
                        }
                        Divider(color = LumoWhite.copy(alpha = 0.1f))
                        HelpOptionItem(text = "No puedo encontrar el coche") {
                            onHelpToggle(false)
                        }
                        Divider(color = LumoWhite.copy(alpha = 0.1f))
                        HelpOptionItem(text = "Problema con la llave digital") {
                            onHelpToggle(false)
                        }
                        Divider(color = LumoWhite.copy(alpha = 0.1f))
                        HelpOptionItem(text = "Llamar a Soporte Técnico (24/7)") {
                            onHelpToggle(false)
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { onHelpToggle(false) },
                            colors = ButtonDefaults.buttonColors(containerColor = LumoGreenStart),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cerrar", color = LumoWhite)
                        }
                    }
                }
            }
        }
    }
}

// 5. SCREEN: ACTIVE RIDE TIMER & CAR LOCK CONTROLS
@Composable
fun RideActiveScreen(
    car: CarInfo,
    secondsElapsed: Int,
    distanceKm: Double,
    costMxn: Double,
    onTerminateRide: () -> Unit
) {
    var isCarLocked by remember { mutableStateOf(true) }
    var showCloseDialog by remember { mutableStateOf(false) }

    // Format active elapsed timer (MM:SS)
    val minutes = secondsElapsed / 60
    val seconds = secondsElapsed % 60
    val formattedTime = String.format("%02d:%02d", minutes, seconds)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // LUMO branding title
            Text(
                text = "LUMO",
                color = LumoGreenStart,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.padding(top = 10.dp)
            )

            // Content Section
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Viaje en curso",
                    color = LumoWhite,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                
                Text(
                    text = "Tiempo de uso:",
                    color = LumoGray,
                    fontSize = 16.sp
                )
                Text(
                    text = formattedTime,
                    color = LumoWhite,
                    fontSize = 54.sp,
                    fontWeight = FontWeight.Light,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Has recorrido:",
                    color = LumoGray,
                    fontSize = 16.sp
                )
                Text(
                    text = "$distanceKm km",
                    color = LumoWhite,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Tarifa de uso:",
                    color = LumoGray,
                    fontSize = 16.sp
                )
                Text(
                    text = "$costMxn MXN",
                    color = LumoGreenStart,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black
                )
            }

            // Door control operations
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Button(
                        onClick = { isCarLocked = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isCarLocked) LumoGreenStart else Color(0xFF1F2937)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    ) {
                        Text("Abrir auto", color = LumoWhite, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { isCarLocked = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isCarLocked) LumoGreenStart else Color(0xFF1F2937)
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                    ) {
                        Text("Cerrar auto", color = LumoWhite, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Terminar viaje Button
                Button(
                    onClick = { showCloseDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = LumoError),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .height(54.dp)
                ) {
                    Text(
                        text = "Terminar viaje",
                        color = LumoWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Dialog warning overlay
        if (showCloseDialog) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.85f))
                    .clickable { showCloseDialog = false },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .background(Color(0xFF1F2937), RoundedCornerShape(24.dp))
                        .border(1.dp, LumoWhite.copy(alpha = 0.2f), RoundedCornerShape(24.dp))
                        .padding(24.dp)
                        .clickable(enabled = false) {}
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "¡Está seguro que desea terminar su viaje?",
                            color = LumoWhite,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "El auto se cerrará y no podrá entrar de nuevo. Asegúrese de sacar todas sus pertenencias.",
                            color = LumoGray,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { showCloseDialog = false },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF374151)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Cancelar", color = LumoWhite)
                            }

                            Button(
                                onClick = {
                                    showCloseDialog = false
                                    onTerminateRide()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LumoGreenStart),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text("Aceptar", color = LumoWhite, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HelpOptionItem(text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = text, color = LumoWhite.copy(alpha = 0.9f), fontSize = 15.sp)
        Icon(
            imageVector = Icons.Default.KeyboardArrowRight,
            contentDescription = null,
            tint = LumoGreenStart
        )
    }
}

// 6. COMPONENT: BOTTOM BAR GRAPHIC
@Composable
fun LumoBottomBar(
    currentTab: LumoTab,
    onTabSelected: (LumoTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF090D0A))
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomNavigationItem(
            label = "Inicio",
            icon = Icons.Default.Home,
            isSelected = currentTab == LumoTab.Inicio,
            onClick = { onTabSelected(LumoTab.Inicio) }
        )
        BottomNavigationItem(
            label = "Viajes",
            icon = Icons.Default.DirectionsCar,
            isSelected = currentTab == LumoTab.Viajes,
            onClick = { onTabSelected(LumoTab.Viajes) }
        )
        BottomNavigationItem(
            label = "Notificaciones",
            icon = Icons.Default.Notifications,
            isSelected = currentTab == LumoTab.Notificaciones,
            onClick = { onTabSelected(LumoTab.Notificaciones) }
        )
        BottomNavigationItem(
            label = "Perfil",
            icon = Icons.Default.Person,
            isSelected = currentTab == LumoTab.Perfil,
            onClick = { onTabSelected(LumoTab.Perfil) }
        )
    }
}

@Composable
fun BottomNavigationItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) LumoGreenStart else LumoGray,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            color = if (isSelected) LumoGreenStart else LumoGray,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun PastTripsScreen(pastTrips: List<PastTrip>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        // LUMO Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LUMO",
                color = LumoGreenStart,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }

        // Title
        Text(
            text = "Viajes pasados",
            color = LumoWhite,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Scrollable list of past trips
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            pastTrips.reversed().forEach { trip ->
                PastTripItem(trip = trip)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun PastTripItem(trip: PastTrip) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFF111613),
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(LumoGreenStart, LumoTealEnd)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = trip.imageResId),
                contentDescription = trip.carModel,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = trip.carModel,
                    color = LumoWhite,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Total: $${trip.totalAmount.toInt()}",
                    color = LumoWhite.copy(alpha = 0.9f),
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun NotificationsScreen(notifications: List<LumoNotification>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        // LUMO Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LUMO",
                color = LumoGreenStart,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }

        // Title
        Text(
            text = "Notificaciones",
            color = LumoWhite,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))

        // Scrollable list of notifications
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            notifications.reversed().forEach { notification ->
                NotificationItem(notification = notification)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
fun NotificationItem(notification: LumoNotification) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFF111613),
                shape = RoundedCornerShape(16.dp)
            )
            .border(
                width = 1.5.dp,
                brush = Brush.horizontalGradient(
                    colors = listOf(LumoGreenStart, LumoTealEnd)
                ),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color.Transparent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = null,
                    tint = LumoGreenStart,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = notification.title,
                    color = LumoWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = notification.description,
                    color = LumoWhite.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    cards: androidx.compose.runtime.snapshots.SnapshotStateList<CardInfo>
) {
    var isAddingCard by remember { mutableStateOf(false) }

    var cardHolder by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var cardExpiry by remember { mutableStateOf("") }
    var cardCvv by remember { mutableStateOf("") }
    var cardType by remember { mutableStateOf("VISA") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // LUMO Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LUMO",
                color = LumoGreenStart,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
        }

        if (isAddingCard) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Agregar Tarjeta",
                color = LumoWhite,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Start
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Card Brand selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .height(40.dp)
                        .background(
                            if (cardType == "VISA") Color.White else Color(0xFF1F2937),
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = if (cardType == "VISA") 2.dp else 1.dp,
                            color = if (cardType == "VISA") LumoGreenStart else Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { cardType = "VISA" }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "VISA",
                        color = if (cardType == "VISA") Color(0xFF1A1F71) else LumoWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .width(70.dp)
                        .height(40.dp)
                        .background(
                            if (cardType == "MASTERCARD") Color.White else Color(0xFF1F2937),
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = if (cardType == "MASTERCARD") 2.dp else 1.dp,
                            color = if (cardType == "MASTERCARD") LumoGreenStart else Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { cardType = "MASTERCARD" }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "MC",
                        color = if (cardType == "MASTERCARD") Color(0xFFEB001B) else LumoWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Simula Escanear Tarjeta
            var cardNumberError by remember { mutableStateOf(false) }
            var cardExpiryError by remember { mutableStateOf(false) }
            var cardCvvError by remember { mutableStateOf(false) }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        cardHolder = "María Fernanda Ruiz"
                        cardNumber = "4556 2300 8912 6744"
                        cardExpiry = "09/30"
                        cardCvv = "998"
                        cardNumberError = false
                        cardExpiryError = false
                        cardCvvError = false
                    }
                    .padding(vertical = 8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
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

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = cardHolder,
                onValueChange = { input ->
                    if (input.all { it.isLetter() || it == ' ' || "áéíóúÁÉÍÓÚñÑüÜ".contains(it) }) {
                        cardHolder = input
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

            Spacer(modifier = Modifier.height(12.dp))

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

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = cardExpiry,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }
                            if (digits.length <= 4) {
                                if (digits.length >= 3) {
                                    val month = digits.substring(0, 2).toIntOrNull() ?: 1
                                    val validMonth = month in 1..12
                                    cardExpiry = "${digits.substring(0, 2)}/${digits.substring(2)}"
                                    cardExpiryError = !validMonth || digits.length < 4
                                } else {
                                    cardExpiry = digits
                                    cardExpiryError = false
                                }
                            }
                        },
                        label = { Text("Fecha De Expiración", color = LumoWhite.copy(alpha = 0.6f)) },
                        placeholder = { Text("MM/YY", color = LumoWhite.copy(alpha = 0.3f)) },
                        singleLine = true,
                        isError = cardExpiryError,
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
                    if (cardExpiryError) {
                        Text("Mes inválido (01-12).", color = LumoError, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = cardCvv,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }
                            if (digits.length <= 3) {
                                cardCvv = digits
                                cardCvvError = digits.length < 3
                            }
                        },
                        label = { Text("Código De Seguridad", color = LumoWhite.copy(alpha = 0.6f)) },
                        placeholder = { Text("CVV", color = LumoWhite.copy(alpha = 0.3f)) },
                        singleLine = true,
                        isError = cardCvvError,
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
                    if (cardCvvError) {
                        Text("Ingresa los 3 dígitos del CVV.", color = LumoError, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            val isValid = cardHolder.isNotBlank() &&
                          cardNumber.replace(" ", "").length == 16 &&
                          cardExpiry.replace("/", "").length == 4 &&
                          !cardExpiryError &&
                          cardCvv.length == 3

            Button(
                onClick = {
                    if (isValid) {
                        val grad = if (cardType == "VISA") {
                            listOf(Color(0xFF8B5CF6), Color(0xFF3B82F6))
                        } else {
                            listOf(Color(0xFF10B981), Color(0xFF059669))
                        }
                        cards.add(
                            CardInfo(
                                id = cards.size + 1,
                                number = cardNumber,
                                name = cardHolder,
                                expiry = cardExpiry,
                                type = cardType,
                                gradient = grad
                            )
                        )
                        cardHolder = ""
                        cardNumber = ""
                        cardExpiry = ""
                        cardCvv = ""
                        isAddingCard = false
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
                    .height(50.dp),
                shape = RoundedCornerShape(12.dp)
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
                        text = "Guardar Tarjeta",
                        color = LumoWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { isAddingCard = false },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF374151)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(50.dp)
            ) {
                Text("Cancelar", color = LumoWhite)
            }

            Spacer(modifier = Modifier.height(20.dp))
        } else {
            Spacer(modifier = Modifier.height(30.dp))

            // Profile Pic Placeholder
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color(0xFF1F2937), CircleShape)
                    .border(2.dp, LumoGreenStart, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = LumoWhite,
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "María",
                color = LumoWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "maria@example.com",
                color = LumoGray,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Wallet Title
            Text(
                text = "Mi cartera",
                color = LumoWhite,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                textAlign = TextAlign.Start
            )

            // Wallet list
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                cards.forEach { card ->
                    val last4 = card.number.replace(" ", "").takeLast(4)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF131915), RoundedCornerShape(12.dp))
                            .border(1.dp, LumoWhite.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp, 30.dp)
                                    .background(
                                        brush = Brush.horizontalGradient(colors = card.gradient),
                                        shape = RoundedCornerShape(4.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = card.type,
                                    color = LumoWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "•••• $last4",
                                color = LumoWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        // Remove button
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Remove card",
                            tint = LumoError,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable { cards.remove(card) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Add payment method row button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isAddingCard = true }
                    .padding(vertical = 8.dp)
            ) {
                Text(
                    text = "Agregar método de pago ",
                    color = LumoWhite,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .background(LumoGreenStart, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = LumoWhite,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Styled logout button
            Button(
                onClick = onLogout,
                colors = ButtonDefaults.buttonColors(containerColor = LumoDarkGray),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(50.dp)
            ) {
                Text("Cerrar Sesión", color = LumoError, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun PaymentSuccessPopup(onDismiss: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 16.dp, end = 16.dp),
        contentAlignment = Alignment.TopEnd
    ) {
        Row(
            modifier = Modifier
                .background(
                    color = Color(0xF2090D0A),
                    shape = RoundedCornerShape(24.dp)
                )
                .border(
                    width = 1.dp,
                    color = Color.White.copy(alpha = 0.2f),
                    shape = RoundedCornerShape(24.dp)
                )
                .clickable { onDismiss() }
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(LumoGreenStart, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "✓",
                    color = LumoWhite,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "¡Pago Exitoso!",
                color = LumoWhite,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Preview
@Composable
fun BookingScreenPreview() {
    LumoTheme {
        BookingScreen(onNavigateBack = {})
    }
}
