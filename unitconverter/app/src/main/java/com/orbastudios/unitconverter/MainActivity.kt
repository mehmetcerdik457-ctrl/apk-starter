package com.orbastudios.unitconverter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) { UnitConverterScreen() }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UnitConverterScreen() {
    val defaultTr = Locale.getDefault().language == "tr"
    var isTurkish by remember { mutableStateOf(defaultTr) }
    var selectedCategory by remember { mutableStateOf(UnitCategory.LENGTH) }
    val categoryUnits = remember(selectedCategory) { ConversionEngine.unitsFor(selectedCategory) }
    var fromUnit by remember(selectedCategory) { mutableStateOf(categoryUnits.first()) }
    var toUnit by remember(selectedCategory) { mutableStateOf(categoryUnits.getOrElse(1) { categoryUnits.first() }) }
    var inputText by remember { mutableStateOf("1") }
    val resultText = remember(inputText, fromUnit, toUnit, isTurkish) {
        val parsed = ConversionEngine.parseDisplayInput(inputText)
        if (parsed == null) {
            if (isTurkish) "Geçerli bir sayı girin" else "Enter a valid number"
        } else {
            try { ConversionEngine.convert(parsed, fromUnit, toUnit).toPlainString() }
            catch (_: Exception) { if (isTurkish) "Hesaplama hatası" else "Calculation error" }
        }
    }
    Scaffold(topBar = {
        TopAppBar(title = { Text(if (isTurkish) "ORBA Birim Dönüştürücü" else "ORBA Unit Converter", fontWeight = FontWeight.Bold) },
            actions = { TextButton(onClick = { isTurkish = !isTurkish }) { Text(if (isTurkish) "EN" else "TR") } })
    }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(UnitCategory.entries) { cat ->
                    FilterChip(selected = cat == selectedCategory, onClick = { selectedCategory = cat },
                        label = { Text(categoryLabel(cat, isTurkish)) })
                }
            }
            OutlinedTextField(value = inputText, onValueChange = { if (it.length <= 24) inputText = it },
                modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                label = { Text(if (isTurkish) "Değer" else "Value") })
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                UnitSelector(if (isTurkish) "Kaynak Birim" else "From", categoryUnits, fromUnit, isTurkish, { fromUnit = it }, Modifier.weight(1f))
                FilledTonalButton(onClick = { val tmp = fromUnit; fromUnit = toUnit; toUnit = tmp }) { Text("⇄") }
                UnitSelector(if (isTurkish) "Hedef Birim" else "To", categoryUnits, toUnit, isTurkish, { toUnit = it }, Modifier.weight(1f))
            }
            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(if (isTurkish) "Sonuç (${toUnit.symbol})" else "Result (${toUnit.symbol})", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(resultText, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun UnitSelector(label: String, units: List<UnitItem>, selected: UnitItem, isTurkish: Boolean, onSelect: (UnitItem) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }, modifier = modifier) {
        OutlinedTextField(value = "${if (isTurkish) selected.nameTr else selected.nameEn} (${selected.symbol})",
            onValueChange = {}, readOnly = true, singleLine = true, label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth())
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            units.forEach { item ->
                DropdownMenuItem(text = { Text("${if (isTurkish) item.nameTr else item.nameEn} (${item.symbol})") },
                    onClick = { onSelect(item); expanded = false })
            }
        }
    }
}
private fun categoryLabel(category: UnitCategory, isTurkish: Boolean): String = when(category) {
    UnitCategory.LENGTH -> if(isTurkish) "Uzunluk" else "Length"
    UnitCategory.WEIGHT -> if(isTurkish) "Ağırlık" else "Weight"
    UnitCategory.TEMPERATURE -> if(isTurkish) "Sıcaklık" else "Temperature"
    UnitCategory.DATA_STORAGE -> if(isTurkish) "Veri" else "Data"
    UnitCategory.AREA -> if(isTurkish) "Alan" else "Area"
    UnitCategory.SPEED -> if(isTurkish) "Hız" else "Speed"
}
