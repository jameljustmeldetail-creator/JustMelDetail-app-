package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun BookingScreen(
    initialCategory: String = "Automotive Fleet",
    initialService: String = "Tier 1 Basic Wash",
    initialPrice: Double = 80.0,
    onBookConfirmed: (String, String, String, String, Double, String, String, String, String, () -> Unit) -> Unit
) {
    var currentStep by remember { mutableIntStateOf(1) } // Step 1, 2, 3

    // Form state
    var customerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var serviceCategory by remember { mutableStateOf(initialCategory) }
    var serviceName by remember { mutableStateOf(initialService) }
    var price by remember { mutableDoubleStateOf(initialPrice) }
    var vehicleOrRigDetails by remember { mutableStateOf("2024 Ford F-350 Dually / 2-Horse Trailer") }
    var location by remember { mutableStateOf("Aiken Studio Base (743 Silver Bluff Rd)") }
    var selectedDate by remember { mutableStateOf("Tomorrow, 09:00 AM") }
    var selectedTimeSlot by remember { mutableStateOf("Morning Dispatch (09:00 AM - 12:00 PM)") }
    var paymentMethod by remember { mutableStateOf("Credit Card (Secure Stripe)") }
    var showSuccessDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Top Stepper Header
        Surface(
            color = DarkSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "60-Second Booking Wizard",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Step $currentStep of 3",
                        color = PrimaryGold,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Progress Bar
                LinearProgressIndicator(
                    progress = { currentStep / 3f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = PrimaryGold,
                    trackColor = DarkSurfaceVariant
                )
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (currentStep == 1) {
                // STEP 1: Service & Vehicle/Rig Selection
                item {
                    Text(
                        text = "Step 1: Choose Service & Vehicle/Rig",
                        color = PrimaryGold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = DarkSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(text = "Select Detailing Category", color = TextSecondary, fontSize = 12.sp)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CategoryButton(
                                    title = "Automotive Fleet",
                                    selected = serviceCategory == "Automotive Fleet",
                                    modifier = Modifier.weight(1f)
                                ) {
                                    serviceCategory = "Automotive Fleet"
                                    serviceName = "Tier 1 Basic Wash & Vacuum"
                                    price = 80.0
                                }
                                CategoryButton(
                                    title = "Equestrian Trailer",
                                    selected = serviceCategory == "Equestrian Trailer",
                                    modifier = Modifier.weight(1f)
                                ) {
                                    serviceCategory = "Equestrian Trailer"
                                    serviceName = "Wash & Protect (24ft Rig)"
                                    price = 450.0
                                }
                            }

                            OutlinedTextField(
                                value = serviceName,
                                onValueChange = { serviceName = it },
                                label = { Text("Specific Package / Tier") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryGold,
                                    unfocusedBorderColor = BorderColor,
                                    focusedLabelColor = PrimaryGold,
                                    cursorColor = PrimaryGold
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = vehicleOrRigDetails,
                                onValueChange = { vehicleOrRigDetails = it },
                                label = { Text("Vehicle / Trailer Make, Model & Unit # / VIN") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryGold,
                                    unfocusedBorderColor = BorderColor,
                                    focusedLabelColor = PrimaryGold,
                                    cursorColor = PrimaryGold
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = price.toString(),
                                onValueChange = { price = it.toDoubleOrNull() ?: 100.0 },
                                label = { Text("Estimated Total ($ USD)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryCyan,
                                    unfocusedBorderColor = BorderColor,
                                    focusedLabelColor = PrimaryCyan,
                                    cursorColor = PrimaryCyan
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }

            } else if (currentStep == 2) {
                // STEP 2: Date, Time & Dispatch Location Picker
                item {
                    Text(
                        text = "Step 2: Date, Time & Dispatch Location",
                        color = PrimaryGold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = DarkSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, BorderColor)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            OutlinedTextField(
                                value = customerName,
                                onValueChange = { customerName = it },
                                label = { Text("Client / Business / Barn Name *") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryGold,
                                    unfocusedBorderColor = BorderColor,
                                    focusedLabelColor = PrimaryGold,
                                    cursorColor = PrimaryGold
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it },
                                label = { Text("Phone / Text (e.g. 803-514-4731) *") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryGold,
                                    unfocusedBorderColor = BorderColor,
                                    focusedLabelColor = PrimaryGold,
                                    cursorColor = PrimaryGold
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = location,
                                onValueChange = { location = it },
                                label = { Text("Dispatch Location (Aiken Studio or Farm/Barn)") },
                                modifier = Modifier.fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PrimaryCyan,
                                    unfocusedBorderColor = BorderColor,
                                    focusedLabelColor = PrimaryCyan,
                                    cursorColor = PrimaryCyan
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Text(text = "Select Preferred Time Slot", color = TextSecondary, fontSize = 12.sp)

                            val slots = listOf(
                                "Morning Dispatch (09:00 AM - 12:00 PM)",
                                "Afternoon Dispatch (01:00 PM - 04:00 PM)",
                                "Off-Hours / Weekend Priority"
                            )

                            slots.forEach { slot ->
                                val isSelected = selectedTimeSlot == slot
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedTimeSlot = slot },
                                    color = if (isSelected) PrimaryCyan.copy(alpha = 0.2f) else DarkSurfaceVariant,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (isSelected) PrimaryCyan else BorderColor)
                                ) {
                                    Box(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = slot,
                                            color = if (isSelected) PrimaryCyan else TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

            } else {
                // STEP 3: Quick Summary & Confirmation
                item {
                    Text(
                        text = "Step 3: Review Summary & Confirm",
                        color = PrimaryGold,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = DarkSurface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, AccentEmerald.copy(alpha = 0.5f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = serviceCategory, color = PrimaryGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(text = "$$price", color = PrimaryCyan, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            }

                            Divider(color = BorderColor)

                            SummaryRow(label = "Service Package", value = serviceName)
                            SummaryRow(label = "Vehicle / Rig", value = vehicleOrRigDetails)
                            SummaryRow(label = "Client Name", value = customerName.ifBlank { "Not provided" })
                            SummaryRow(label = "Phone", value = phone.ifBlank { "Not provided" })
                            SummaryRow(label = "Location", value = location)
                            SummaryRow(label = "Time Slot", value = selectedTimeSlot)
                            SummaryRow(label = "Payment Terms", value = "Net-30 / Credit Card Pre-auth ($300 limit)")

                            Spacer(modifier = Modifier.height(8.dp))

                            Button(
                                onClick = {
                                    if (customerName.isNotBlank() && phone.isNotBlank()) {
                                        onBookConfirmed(
                                            customerName,
                                            phone,
                                            serviceCategory,
                                            serviceName,
                                            price,
                                            location,
                                            selectedDate,
                                            selectedTimeSlot,
                                            paymentMethod
                                        ) {
                                            showSuccessDialog = true
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = DarkBackground)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Confirm & Book Appointment", color = DarkBackground, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Navigation Buttons (Back / Next)
        Surface(
            color = DarkSurface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (currentStep > 1) {
                    OutlinedButton(
                        onClick = { currentStep-- },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary)
                    ) {
                        Text("Back", fontWeight = FontWeight.Bold)
                    }
                }

                if (currentStep < 3) {
                    Button(
                        onClick = { currentStep++ },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold)
                    ) {
                        Text("Next Step", color = DarkBackground, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            containerColor = DarkSurface,
            title = { Text("Booking Successfully Saved!", color = PrimaryGold, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Your appointment for $serviceName has been booked in under 60 seconds and secured in your local offline Room database vault. Jamel and the JustMelDetail team are ready!",
                    color = TextSecondary,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = { showSuccessDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGold)
                ) {
                    Text("View in Vault", color = DarkBackground, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun CategoryButton(title: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        color = if (selected) PrimaryGold.copy(alpha = 0.2f) else DarkSurfaceVariant,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, if (selected) PrimaryGold else BorderColor)
    ) {
        Box(
            modifier = Modifier.padding(14.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                color = if (selected) PrimaryGold else TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextSecondary, fontSize = 12.sp)
        Text(text = value, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
