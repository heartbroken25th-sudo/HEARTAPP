package com.heartapp.messaging.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class Country(
    val name: String,
    val iso: String,
    val dialCode: String,
    val flag: String
)

object Countries {
    val all: List<Country> = listOf(
        Country("Uganda", "UG", "+256", "🇺🇬"),
        Country("Kenya", "KE", "+254", "🇰🇪"),
        Country("Tanzania", "TZ", "+255", "🇹🇿"),
        Country("Rwanda", "RW", "+250", "🇷🇼"),
        Country("Nigeria", "NG", "+234", "🇳🇬"),
        Country("Ghana", "GH", "+233", "🇬🇭"),
        Country("South Africa", "ZA", "+27", "🇿🇦"),
        Country("Ethiopia", "ET", "+251", "🇪🇹"),
        Country("Egypt", "EG", "+20", "🇪🇬"),
        Country("Zambia", "ZM", "+260", "🇿🇲"),
        Country("Zimbabwe", "ZW", "+263", "🇿🇼"),
        Country("Mozambique", "MZ", "+258", "🇲🇿"),
        Country("Somalia", "SO", "+252", "🇸🇴"),
        Country("Sudan", "SD", "+249", "🇸🇩"),
        Country("South Sudan", "SS", "+211", "🇸🇸"),
        Country("DR Congo", "CD", "+243", "🇨🇩"),
        Country("United States", "US", "+1", "🇺🇸"),
        Country("Canada", "CA", "+1", "🇨🇦"),
        Country("United Kingdom", "GB", "+44", "🇬🇧"),
        Country("Germany", "DE", "+49", "🇩🇪"),
        Country("France", "FR", "+33", "🇫🇷"),
        Country("Netherlands", "NL", "+31", "🇳🇱"),
        Country("Italy", "IT", "+39", "🇮🇹"),
        Country("Spain", "ES", "+34", "🇪🇸"),
        Country("India", "IN", "+91", "🇮🇳"),
        Country("China", "CN", "+86", "🇨🇳"),
        Country("Japan", "JP", "+81", "🇯🇵"),
        Country("Brazil", "BR", "+55", "🇧🇷"),
        Country("Mexico", "MX", "+52", "🇲🇽"),
        Country("Australia", "AU", "+61", "🇦🇺"),
        Country("United Arab Emirates", "AE", "+971", "🇦🇪"),
        Country("Saudi Arabia", "SA", "+966", "🇸🇦"),
        Country("Turkey", "TR", "+90", "🇹🇷"),
        Country("Pakistan", "PK", "+92", "🇵🇰"),
        Country("Bangladesh", "BD", "+880", "🇧🇩"),
        Country("Indonesia", "ID", "+62", "🇮🇩"),
        Country("Philippines", "PH", "+63", "🇵🇭")
    )

    val default: Country = all.first { it.iso == "UG" }

    fun splitFullPhone(fullPhone: String): Pair<Country, String> {
        val trimmed = fullPhone.trim()
        if (trimmed.isEmpty()) return default to ""

        // Try matching the longest dial codes first (e.g. +256 before +25)
        val sorted = all.sortedByDescending { it.dialCode.length }
        for (country in sorted) {
            if (trimmed.startsWith(country.dialCode)) {
                val remainder = trimmed.removePrefix(country.dialCode).trim()
                return country to remainder
            }
        }
        return default to trimmed
    }
}

private val ObsidianBlack = Color(0xFF000000)
private val SurfaceBlack = Color(0xFF121212)
private val MetallicGold = Color(0xFFFFD700)

@Composable
fun CountryCodeSelector(
    selectedCountry: Country,
    onCountrySelected: (Country) -> Unit,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .height(56.dp)
            .background(SurfaceBlack, androidx.compose.foundation.shape.RoundedCornerShape(4.dp))
            .clickable { showDialog = true }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = "${selectedCountry.flag} ${selectedCountry.dialCode}",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }

    if (showDialog) {
        var query by remember { mutableStateOf("") }
        val filtered = remember(query) {
            if (query.isBlank()) Countries.all
            else Countries.all.filter {
                it.name.contains(query.trim(), ignoreCase = true) ||
                    it.dialCode.contains(query.trim()) ||
                    it.iso.contains(query.trim(), ignoreCase = true)
            }
        }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = SurfaceBlack,
            titleContentColor = Color.White,
            textContentColor = Color.White,
            title = {
                Text("Select country code", color = MetallicGold)
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Search country or code", color = Color(0xFFAAAAAA)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = MetallicGold,
                            unfocusedBorderColor = Color(0xFF333333),
                            cursorColor = MetallicGold
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp)
                    ) {
                        items(filtered) { country ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onCountrySelected(country)
                                        showDialog = false
                                    }
                                    .padding(vertical = 10.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = country.flag,
                                    fontSize = 22.sp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = country.name,
                                    color = Color.White,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = country.dialCode,
                                    color = MetallicGold,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Close", color = MetallicGold)
                }
            }
        )
    }
}
