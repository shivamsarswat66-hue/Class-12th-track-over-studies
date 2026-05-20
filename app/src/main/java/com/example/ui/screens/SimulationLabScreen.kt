package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import kotlinx.coroutines.launch
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.StudyViewModel
import kotlin.math.*

@Composable
fun SimulationLabScreen(
    viewModel: StudyViewModel,
    modifier: Modifier = Modifier
) {
    var viewingLab by remember { mutableStateOf<String?>(null) } // "Physics Circuit", "Physics Optics", "Chemistry Orbitals"
    
    val savedSims by viewModel.simSavesState.collectAsState(initial = emptyList())
    
    // AI simulation generator state
    var showAiGenerator by remember { mutableStateOf(false) }
    var userSimPrompt by remember { mutableStateOf("Design an optics lab with a virtual convex lens focal length 20cm and u at 40cm") }
    var generatedSimScenarioText by remember { mutableStateOf("") }
    var isGeneratingSim by remember { mutableStateOf(false) }
    
    val coroutineScope = rememberCoroutineScope()

    // Dynamic sliders bound for Optics Ray Tracer which can be restored from offline saved configs
    var uState = remember { mutableFloatStateOf(-45f) }
    var fState = remember { mutableFloatStateOf(25f) }
    
    // Dynamic slider bound for Circuit Simulator
    var voltageState = remember { mutableFloatStateOf(12f) }
    var resistanceState = remember { mutableFloatStateOf(15f) }
    
    // Dynamic state boundary for Chemistry Bohr Atom
    var protonsState = remember { mutableFloatStateOf(6f) }
    var quantumNState = remember { mutableFloatStateOf(3f) }

    var showNewSimDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { 
                    if (viewingLab != null) {
                        viewingLab = null 
                    } else {
                        showNewSimDialog = true
                    }
                },
                icon = { Text("➕") },
                text = { Text("New Simulation") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { paddingVals ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingVals)
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState())
        ) {
        if (viewingLab == null) {
            // Lab Selection title
            Text(
                text = "🔬 Virtual Reality Simulation Desk",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            )
            Text(
                text = "Discover interactive physics and chemistry scenarios.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text("PHYSICS SIMULATIONS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(bottom = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier.weight(1f).height(120.dp).clickable { viewingLab = "Physics Optics" },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp).fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🔍", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Ray Optics & Lens", fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
                Card(
                    modifier = Modifier.weight(1f).height(120.dp).clickable { viewingLab = "Physics Circuit" },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp).fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⚡", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Current Electricity", fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("CHEMISTRY SIMULATIONS", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary, modifier = Modifier.padding(bottom = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Card(
                    modifier = Modifier.weight(1f).height(120.dp).clickable { viewingLab = "Chemistry Orbitals" },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(modifier = Modifier.padding(12.dp).fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⚛️", fontSize = 28.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Bohr Quantum Model", fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
            }

            if (savedSims.isNotEmpty()) {
                Spacer(modifier = Modifier.height(30.dp))
                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                Spacer(modifier = Modifier.height(12.dp))
                Text("💾 SAVED OFFLINE EXPERIMENTS (TAP TO QUICK LOAD)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    savedSims.forEach { save ->
                        ElevatedCard(
                            onClick = {
                                viewingLab = save.simType
                                if (save.simType == "Physics Optics") {
                                    val uV = save.parametersJson.substringBefore(",").substringAfter("u=").toFloatOrNull() ?: -45f
                                    val fV = save.parametersJson.substringAfter(",").substringAfter("f=").toFloatOrNull() ?: 25f
                                    uState.floatValue = uV
                                    fState.floatValue = fV
                                } else if (save.simType == "Physics Circuit") {
                                    val vVal = save.parametersJson.substringBefore(",").substringAfter("V=").toFloatOrNull() ?: 12f
                                    val rVal = save.parametersJson.substringAfter(",").substringAfter("R=").toFloatOrNull() ?: 15f
                                    voltageState.floatValue = vVal
                                    resistanceState.floatValue = rVal
                                } else if (save.simType == "Chemistry Orbitals") {
                                    val pVal = save.parametersJson.substringBefore(",").substringAfter("Z=").toFloatOrNull() ?: 6f
                                    val qVal = save.parametersJson.substringAfter(",").substringAfter("N=").toFloatOrNull() ?: 3f
                                    protonsState.floatValue = pVal
                                    quantumNState.floatValue = qVal
                                }
                            },
                            modifier = Modifier.height(65.dp).weight(1f),
                            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                        ) {
                            Box(modifier = Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(save.saveName, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1, color = MaterialTheme.colorScheme.onSecondaryContainer)
                                    Text(save.simType.substringAfter(" "), fontSize = 9.sp, color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f))
                                }
                            }
                        }
                    }
                }
            }

        } else {
            // Detailed Lab View Header
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(onClick = { viewingLab = null }) {
                    Text("◀", fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                }
                Text(
                    text = viewingLab ?: "",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Interactive AI Simulation Generator
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { showAiGenerator = !showAiGenerator },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("🤖 AI Generative Simulation Analyzer", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.secondary)
                            Text("Describe a scenario; AI will extract parameters.", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSecondaryContainer)
                        }
                        Text(if (showAiGenerator) "Hide" else "Expand", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }

                    if (showAiGenerator) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = userSimPrompt,
                            onValueChange = { userSimPrompt = it },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = MaterialTheme.typography.bodySmall,
                            shape = RoundedCornerShape(10.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        
                        if (isGeneratingSim) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp).align(Alignment.CenterHorizontally))
                        } else {
                            Button(
                                onClick = {
                                    coroutineScope.launch {
                                        isGeneratingSim = true
                                        val finalPrompt = """
                                            You are a high fidelity physics & chemistry virtual simulation engine analyzer.
                                            The student requested:
                                            "$userSimPrompt"
                                            
                                            Formulate:
                                            1. A premium academic explanation of this physical setup in 3 sentences (real-life scenarios).
                                            2. Identify precise parameter values for Lens (Object u, Focal length f), circuits (Voltage V, Resistance R) or Atoms (Protons Z, Orbit N) suggested in this setup.
                                            
                                            Format:
                                            [SETUP_START]
                                            u: <value>
                                            f: <value>
                                            v: <value_if_electricity>
                                            r: <value_if_electricity>
                                            Z: <protons>
                                            N: <orbit_quantum>
                                            Explanation: <The text>
                                            [SETUP_END]
                                        """.trimIndent()
                                        
                                        val response = com.example.api.GeminiService.generateStudyAdvice(finalPrompt, "Virtual simulation layout")
                                        generatedSimScenarioText = response.substringAfter("Explanation:").substringBefore("[SETUP_END]").trim()
                                        
                                        // Auto-update sliders dynamically from AI results
                                        val uValue = response.substringAfter("u:").substringBefore("\n").trim().toFloatOrNull()
                                        val fValue = response.substringAfter("f:").substringBefore("\n").trim().toFloatOrNull()
                                        val voltVal = response.substringAfter("v:").substringBefore("\n").trim().toFloatOrNull()
                                        val resVal = response.substringAfter("r:").substringBefore("\n").trim().toFloatOrNull()
                                        val pVal = response.substringAfter("Z:").substringBefore("\n").trim().toFloatOrNull()
                                        val qVal = response.substringAfter("N:").substringBefore("\n").trim().toFloatOrNull()
                                        
                                        if (uValue != null) uState.floatValue = max(-80f, min(-10f, uValue))
                                        if (fValue != null) fState.floatValue = max(15f, min(45f, fValue))
                                        if (voltVal != null) voltageState.floatValue = max(1f, min(32f, voltVal))
                                        if (resVal != null) resistanceState.floatValue = max(1f, min(50f, resVal))
                                        if (pVal != null) protonsState.floatValue = max(1f, min(12f, pVal))
                                        if (qVal != null) quantumNState.floatValue = max(1f, min(5f, qVal))
                                        
                                        isGeneratingSim = false
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("⚡ Generate Parameters", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (generatedSimScenarioText.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.White.copy(alpha = 0.5f))
                                    .padding(8.dp)
                            ) {
                                Column {
                                    Text("🎓 Real-Life AI Scenario:", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                    Text(generatedSimScenarioText, fontSize = 11.sp, lineHeight = 14.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Display Active Lab Simulator with reactive boundaries
            when (viewingLab) {
                "Physics Circuit" -> CircuitLabSimulator(viewModel, voltageState, resistanceState)
                "Physics Optics" -> OpticsRayTracerSimulator(viewModel, uState, fState)
                "Chemistry Orbitals" -> ChemistryAtomicSimulator(viewModel, protonsState, quantumNState)
            }
        }
    }
    
    if (showNewSimDialog) {
        AlertDialog(
            onDismissRequest = { showNewSimDialog = false },
            title = { Text("Select Virtual Simulation", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { viewingLab = "Physics Optics"; showNewSimDialog = false },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                    ) { Text("🔍 Ray Optics & Lens Refraction", fontSize = 13.sp) }
                    Button(
                        onClick = { viewingLab = "Physics Circuit"; showNewSimDialog = false },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer)
                    ) { Text("⚡ Current Electricity & Circuits", fontSize = 13.sp) }
                    Button(
                        onClick = { viewingLab = "Chemistry Orbitals"; showNewSimDialog = false },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                    ) { Text("⚛️ Bohr Quantum Atomic Model", fontSize = 13.sp) }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNewSimDialog = false }) { Text("Cancel") }
            }
        )
    }

    } // Closes Scaffold content
} // Closes SimulationLabScreen

// ==========================================
// 1. OPTICS RAY TRACER LAB SIMULATOR
// ==========================================
@Composable
fun OpticsRayTracerSimulator(
    viewModel: StudyViewModel,
    uState: MutableFloatState,
    fState: MutableFloatState
) {
    // Sliders: Object Distance u (-10 to -80 cm), Focal length f (15 to 45 cm)
    var u by uState
    var f by fState

    // Lens calculations: 1/v - 1/u = 1/f => 1/v = 1/f + 1/u => v = (f * u) / (f + u)
    val v = remember(u, f) {
        val denom = f + u
        if (abs(denom) < 0.1f) {
            if (denom >= 0) 9999f else -9999f
        } else {
            (f * u) / denom
        }
    }

    val magnif = remember(u, v) {
        if (abs(u) < 0.1f) 1f else v / u
    }

    val imgType = remember(v) {
        when {
            v == 9999f || v == -9999f -> "At Infinity"
            v > 0 -> "Real & Inverted"
            else -> "Virtual & Erect"
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                "👓 Ray Optics: Convex Lens Bench",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Real-time Canvas Renderer (height 260dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF0F172A)) // Dark Cosmic theme
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("optics_canvas")
                ) {
                    val width = size.width
                    val height = size.height

                    val cx = width / 2f
                    val cy = height / 2f

                    // Scale: 1 cm = 3 pixels roughly
                    val scale = 3.5f

                    val optCenter = Offset(cx, cy)

                    // Draw Principal Axis line
                    drawLine(
                        color = Color.DarkGray,
                        start = Offset(0f, cy),
                        end = Offset(width, cy),
                        strokeWidth = 2.dp.toPx()
                    )

                    // Draw double convex Lens silhouette
                    val lensWidth = 24.dp.toPx()
                    val lensPath = Path().apply {
                        moveTo(cx, cy - 90.dp.toPx())
                        quadraticTo(cx + lensWidth, cy, cx, cy + 90.dp.toPx())
                        quadraticTo(cx - lensWidth, cy, cx, cy - 90.dp.toPx())
                    }
                    drawPath(path = lensPath, color = Color(0xFF00E5FF).copy(alpha = 0.35f))
                    drawPath(path = lensPath, color = Color(0xFF00E5FF), style = Stroke(width = 2.dp.toPx()))

                    // Mark Focal Points F1 & F2, 2F1 & 2F2
                    val fPx = f * scale
                    val points = listOf(
                        Pair(cx - fPx, "F₁"),
                        Pair(cx + fPx, "F₂"),
                        Pair(cx - 2 * fPx, "2F₁"),
                        Pair(cx + 2 * fPx, "2F₂")
                    )
                    points.forEach { (px, label) ->
                        drawCircle(color = Color.White, radius = 3.dp.toPx(), center = Offset(px, cy))
                    }

                    // Object Vector
                    val objHeight = 45.dp.toPx()
                    val objX = cx + (u * scale)
                    val objTip = Offset(objX, cy - objHeight)

                    // Draw Object Arrow (Yellow)
                    if (objX in 0f..width) {
                        drawLine(
                            color = Color(0xFFFFEB3B),
                            start = Offset(objX, cy),
                            end = objTip,
                            strokeWidth = 4.dp.toPx()
                        )
                        // Arrow head
                        val p1 = Path().apply {
                            moveTo(objTip.x, objTip.y)
                            lineTo(objTip.x - 6.dp.toPx(), objTip.y + 10.dp.toPx())
                            lineTo(objTip.x + 6.dp.toPx(), objTip.y + 10.dp.toPx())
                            close()
                        }
                        drawPath(p1, color = Color(0xFFFFEB3B))
                    }

                    // RAY TRACING LINES
                    // Ray 1: Parallel to axis, refracts through F2 (right focal point)
                    val lensIntersection1 = Offset(cx, cy - objHeight)
                    val rightF2 = Offset(cx + fPx, cy)
                    val ray1Dir = (rightF2 - lensIntersection1)

                    drawLine(
                        color = Color(0xFFFF5252), // Red Ray 1
                        start = objTip,
                        end = lensIntersection1,
                        strokeWidth = 1.5.dp.toPx()
                    )

                    // Refracted ray 1 extended out
                    drawLine(
                        color = Color(0xFFFF5252),
                        start = lensIntersection1,
                        end = lensIntersection1 + ray1Dir * 4f,
                        strokeWidth = 1.5.dp.toPx()
                    )

                    // Ray 2: Passing straight through optical center
                    val ray2Dir = (optCenter - objTip).normalize()
                    drawLine(
                        color = Color(0xFF4CAF50), // Green Ray 2
                        start = objTip,
                        end = objTip + ray2Dir * (width * 1.5f),
                        strokeWidth = 1.5.dp.toPx()
                    )

                    // Image calculation vector drawing
                    val imgX = cx + (v * scale)
                    val imgHeight = objHeight * magnif

                    // If image is within bounds, draw Image Arrow (cyan/blue)
                    if (abs(v) < 1000f && imgX in 0f..width) {
                        val imgTip = Offset(imgX, cy + imgHeight)
                        val isVirtual = v < 0

                        drawLine(
                            color = if (isVirtual) Color(0xFF00E5FF) else Color(0xFF00C853),
                            start = Offset(imgX, cy),
                            end = imgTip,
                            strokeWidth = 3.5.dp.toPx(),
                            pathEffect = if (isVirtual) PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f) else null
                        )

                        // Draw Image arrow head
                        val hY = if (imgHeight >= 0) imgTip.y - 8.dp.toPx() else imgTip.y + 8.dp.toPx()
                        val p2 = Path().apply {
                            moveTo(imgTip.x, imgTip.y)
                            lineTo(imgTip.x - 5.dp.toPx(), hY)
                            lineTo(imgTip.x + 5.dp.toPx(), hY)
                            close()
                        }
                        drawPath(p2, color = if (isVirtual) Color(0xFF00E5FF) else Color(0xFF00C853))

                        // Draw virtual ray extensions (back-tracing dotted lines) back to virtual image tip representation
                        if (isVirtual) {
                            // Parallel refracted ray trace back
                            drawLine(
                                color = Color(0xFFFF5252),
                                start = lensIntersection1,
                                end = imgTip,
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                            )
                            // Optical center refracted ray trace back
                            drawLine(
                                color = Color(0xFF4CAF50),
                                start = optCenter,
                                end = imgTip,
                                strokeWidth = 1.dp.toPx(),
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Parameters and calculations table
            Text("Simulation Physics Data:", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Object Distance (u): ${u.toInt()} cm", fontSize = 13.sp)
                Text("Focal Length (f): ${f.toInt()} cm", fontSize = 13.sp)
            }

            // Calculations Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(8.dp)
            ) {
                Column {
                    Text(
                        FormulaText(v, magnif, imgType),
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Interactive sliders
            Text("Adjust Object Position (u):", fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Slider(
                value = u,
                onValueChange = { u = it },
                valueRange = -85f..-12f,
                modifier = Modifier.testTag("optics_u_slider")
            )

            Text("Adjust Focal Length (f):", fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Slider(
                value = f,
                onValueChange = { f = it },
                valueRange = 15f..45f,
                modifier = Modifier.testTag("optics_f_slider")
            )

            Button(
                onClick = {
                    viewModel.saveSimulationState(
                        "Optics Ray Tracer",
                        "Double Convex (u=${u.toInt()}, f=${f.toInt()})",
                        "{\"u\":$u,\"f\":$f,\"v\":$v,\"magnification\":$magnif}"
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("save_optics_sim"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("💾 Save Configuration to Notebook LM Offline Docs", fontSize = 12.sp)
            }
        }
    }
}

// Vector Helper extension
private fun Offset.normalize(): Offset {
    val length = sqrt(x * x + y * y)
    return if (length < 0.0001f) Offset(1f, 0f) else Offset(x / length, y / length)
}

private fun FormulaText(v: Float, m: Float, type: String): String {
    val vStr = if (abs(v) > 5000f) "Infinity" else "${String.format("%.2f", v)} cm"
    return "LENS FORMULA: 1/v - 1/u = 1/f\n" +
            "  -> Image Distance (v) = $vStr\n" +
            "  -> Linear Magnification (m) = ${String.format("%.2f", m)}\n" +
            "  -> Image Type: $type"
}


// ==========================================
// 2. PHYSICS CIRCUIT LAB SIMULATOR
// ==========================================
@Composable
fun CircuitLabSimulator(
    viewModel: StudyViewModel,
    voltageState: MutableFloatState,
    resistanceState: MutableFloatState
) {
    var v by voltageState
    var r by resistanceState
    var isSwitchClosed by remember { mutableStateOf(true) }

    val current = if (isSwitchClosed) v / r else 0f
    val power = current * v

    // Infinite animation float for moving electrons loops
    val infiniteTransition = rememberInfiniteTransition()
    val electronPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                "⚡ Circuit Lab: Voltage & Current Simulator",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Circuit Board Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF1E293B))
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("circuit_canvas")
                ) {
                    val w = size.width
                    val h = size.height

                    // Draw wires (outer loop rectangle, padding 40dp)
                    val pX = 50.dp.toPx()
                    val pY = 40.dp.toPx()

                    val circuitRect = Path().apply {
                        moveTo(pX, pY)
                        lineTo(w - pX, pY)
                        lineTo(w - pX, h - pY)
                        lineTo(pX, h - pY)
                        close()
                    }
                    drawPath(circuitRect, color = Color.Gray, style = Stroke(width = 3.dp.toPx()))

                    // 1. Draw Battery symbol on Left wire
                    val midY = h / 2f
                    // Parallel plates
                    drawLine(Color(0xFFFBC02D), Offset(pX - 15.dp.toPx(), midY - 10.dp.toPx()), Offset(pX + 15.dp.toPx(), midY - 10.dp.toPx()), strokeWidth = 5.dp.toPx())
                    drawLine(Color(0xFFFBC02D), Offset(pX - 8.dp.toPx(), midY), Offset(pX + 8.dp.toPx(), midY), strokeWidth = 3.dp.toPx())
                    drawLine(Color(0xFFFBC02D), Offset(pX - 15.dp.toPx(), midY + 10.dp.toPx()), Offset(pX + 15.dp.toPx(), midY + 10.dp.toPx()), strokeWidth = 5.dp.toPx())
                    // Cover wire paths
                    drawRect(Color(0xFF1E293B), Offset(pX - 4.dp.toPx(), midY - 16.dp.toPx()), Size(8.dp.toPx(), 32.dp.toPx()))
                    drawLine(Color.Gray, Offset(pX, pY), Offset(pX, midY - 10.dp.toPx()), strokeWidth = 3.dp.toPx())
                    drawLine(Color.Gray, Offset(pX, h - pY), Offset(pX, midY + 10.dp.toPx()), strokeWidth = 3.dp.toPx())

                    // 2. Draw Resistor on Top wire (Zigzag)
                    val midX = w / 2f
                    val rxW = 40.dp.toPx()
                    val rxStart = midX - rxW
                    // Blank top wire slot
                    drawRect(Color(0xFF1E293B), Offset(rxStart, pY - 8.dp.toPx()), Size(rxW * 2f, 16.dp.toPx()))
                    val resistorPath = Path().apply {
                        moveTo(rxStart, pY)
                        lineTo(rxStart + 5.dp.toPx(), pY - 10.dp.toPx())
                        lineTo(rxStart + 15.dp.toPx(), pY + 10.dp.toPx())
                        lineTo(rxStart + 25.dp.toPx(), pY - 10.dp.toPx())
                        lineTo(rxStart + 35.dp.toPx(), pY + 10.dp.toPx())
                        lineTo(rxStart + 45.dp.toPx(), pY - 10.dp.toPx())
                        lineTo(rxStart + 55.dp.toPx(), pY + 10.dp.toPx())
                        lineTo(rxStart + 65.dp.toPx(), pY - 10.dp.toPx())
                        lineTo(rxStart + 75.dp.toPx(), pY + 10.dp.toPx())
                        lineTo(rxStart + 80.dp.toPx(), pY)
                    }
                    drawPath(resistorPath, color = Color(0xFFE91E63), style = Stroke(width = 3.dp.toPx()))

                    // 3. Draw Ammeter on Right wire (Circle with green LED reading)
                    val rightX = w - pX
                    drawCircle(Color(0xFF0F172A), radius = 24.dp.toPx(), center = Offset(rightX, midY))
                    drawCircle(Color.White, radius = 24.dp.toPx(), center = Offset(rightX, midY), style = Stroke(width = 2.dp.toPx()))

                    // 4. Draw Switch on Bottom wire
                    val swStart = midX - 25.dp.toPx()
                    val swEnd = midX + 25.dp.toPx()
                    drawRect(Color(0xFF1E293B), Offset(swStart - 5.dp.toPx(), h - pY - 10.dp.toPx()), Size(60.dp.toPx(), 20.dp.toPx()))
                    drawCircle(Color.LightGray, radius = 4.dp.toPx(), center = Offset(swStart, h - pY))
                    drawCircle(Color.LightGray, radius = 4.dp.toPx(), center = Offset(swEnd, h - pY))

                    if (isSwitchClosed) {
                        drawLine(Color.White, Offset(swStart, h - pY), Offset(swEnd, h - pY), strokeWidth = 3.dp.toPx())
                    } else {
                        drawLine(Color.White, Offset(swStart, h - pY), Offset(swEnd - 10.dp.toPx(), h - pY - 20.dp.toPx()), strokeWidth = 3.dp.toPx())
                    }

                    // 5. Draw flowing glowing electron particles (Circles) if switch closed
                    if (isSwitchClosed && current > 0f) {
                        val flowSpeed = current * 2.5f // Speed adjusts by current
                        val flowOffset = (electronPhase * flowSpeed) % 1000f

                        // Map continuous offset representing paths around circuit loop
                        // Circuit perim = 2 * (WidthRect + HeightRect)
                        val rW = w - 2 * pX
                        val rH = h - 2 * pY
                        val perimeter = 2 * (rW + rH)

                        for (i in 0..12) {
                            val dotPos = (flowOffset * (perimeter / 1000f) + i * (perimeter / 13f)) % perimeter
                            val dotCo = getLoopCoordinates(dotPos, rW, rH, pX, pY)
                            drawCircle(Color(0xFF00E5FF), radius = 4.dp.toPx(), center = dotCo)
                            drawCircle(Color.White, radius = 2.dp.toPx(), center = dotCo)
                        }
                    }
                }

                // Retro LCD Display text ammeter overlay
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = 60.dp, y = (-20).dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.Black)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        "${String.format("%.2f", current)} A",
                        color = Color(0xFF00FF00),
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Voltage identifier overlay
                Text(
                    "${v.toInt()} V",
                    modifier = Modifier.align(Alignment.CenterStart).offset(x = 10.dp),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )

                // Resistor identifier overlay
                Text(
                    "${r.toInt()} Ω",
                    modifier = Modifier.align(Alignment.TopCenter).offset(y = 12.dp),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Switch operation trigger
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Toggle Connection Switch:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Switch(
                    checked = isSwitchClosed,
                    onCheckedChange = { isSwitchClosed = it },
                    modifier = Modifier.testTag("circuit_switch_toggle")
                )
            }

            // Calculations formula
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(8.dp)
            ) {
                Column {
                    Text(
                        "OHM'S LAW: I = V / R\n" +
                                "  -> Applied Voltage: ${v.toInt()} V\n" +
                                "  -> Connected Load (R): ${r.toInt()} Ohms\n" +
                                "  -> Consumed Power (P = I²R): ${String.format("%.2f", power)} Watts",
                        fontSize = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Drag sliders
            Text("Adjust Voltage (V): ${v.toInt()} V", fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Slider(
                value = v,
                onValueChange = { v = it },
                valueRange = 1f..32f,
                modifier = Modifier.testTag("circuit_v_slider")
            )

            Text("Adjust Resistor (R): ${r.toInt()} Ω", fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Slider(
                value = r,
                onValueChange = { r = it },
                valueRange = 1f..50f,
                modifier = Modifier.testTag("circuit_r_slider")
            )

            Button(
                onClick = {
                    viewModel.saveSimulationState(
                        "Circuit Board",
                        "Ohm's Law (V=${v.toInt()}, R=${r.toInt()})",
                        "{\"v\":$v,\"r\":$r,\"current\":$current,\"power\":$power}"
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("save_circuit_sim"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("💾 Save Circuit to Notebook LM Offline Docs", fontSize = 12.sp)
            }
        }
    }
}

// Maps path length down into X & Y coordinates around wire loop rectangle
private fun getLoopCoordinates(dotPos: Float, rw: Float, rh: Float, px: Float, py: Float): Offset {
    // Stage 1: Left to right (Top edge)
    if (dotPos < rw) {
        return Offset(px + dotPos, py)
    }
    // Stage 2: Top to bottom (Right edge)
    val pos2 = dotPos - rw
    if (pos2 < rh) {
        return Offset(px + rw, py + pos2)
    }
    // Stage 3: Right to left (Bottom edge)
    val pos3 = pos2 - rh
    if (pos3 < rw) {
        return Offset(px + rw - pos3, py + rh)
    }
    // Stage 4: Bottom to top (Left edge)
    val pos4 = pos3 - rw
    return Offset(px, py + rh - pos4)
}


// ==========================================
// 3. CHEMISTRY ATOMIC / BOHR ORBITAL SIMULATOR
// ==========================================
@Composable
fun ChemistryAtomicSimulator(
    viewModel: StudyViewModel,
    protonsState: MutableFloatState,
    quantumNState: MutableFloatState
) {
    // 3D Swipe Angles
    var longitude by remember { mutableFloatStateOf(0f) }
    var latitude by remember { mutableFloatStateOf(0f) }

    var speedMultiplier by remember { mutableFloatStateOf(1f) }
    var atomicZFloat by protonsState
    var atomicZ by remember(atomicZFloat) { mutableStateOf(atomicZFloat.toInt()) }

    val infiniteTransition = rememberInfiniteTransition()
    val orbitPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                "⚛️ Chemistry: Pseudo-3D Bohr Atomic Model",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "SWIPE DRAG inside the orbits to rotate and inspect orbital subshells!",
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Swipeable 3D Rotating Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF090D16))
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            longitude += dragAmount.x * 0.015f
                            latitude += dragAmount.y * 0.015f
                        }
                    }
            ) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("atoms_3d_canvas")
                ) {
                    val w = size.width
                    val h = size.height

                    val cx = w / 2f
                    val cy = h / 2f

                    // Draw Nucleus (Central glowing ball)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFFFF5252), Color(0xFFFF9800), Color.Transparent),
                            center = Offset(cx, cy),
                            radius = 28.dp.toPx()
                        ),
                        radius = 28.dp.toPx(),
                        center = Offset(cx, cy)
                    )

                    // Draw Orbit paths and electrons
                    // Three shells tilted by slant angles
                    val shellsCount = when {
                        atomicZ <= 2 -> 1
                        atomicZ <= 10 -> 2
                        else -> 3
                    }

                    for (shellIdx in 1..shellsCount) {
                        val maxR = (30 + shellIdx * 35).dp.toPx()

                        // Multi-electron placement configured by atomic Z value
                        val electronCount = when (shellIdx) {
                            1 -> min(atomicZ, 2)
                            2 -> min(max(0, atomicZ - 2), 8)
                            else -> min(max(0, atomicZ - 10), 8)
                        }

                        // Orbit incline angles
                        val tiltLng = shellIdx * (PI.toFloat() / 4.4f)
                        val tiltLat = shellIdx * (PI.toFloat() / 5f)

                        // Orbit path points connecting 3D rotation projection
                        val orbitPath = Path()
                        val steps = 72
                        for (step in 0..steps) {
                            val phiVal = (step * 2 * PI.toFloat()) / steps

                            // Coordinates inside local orbit plane
                            val x0 = maxR * cos(phiVal)
                            val y0 = maxR * sin(phiVal) * 0.4f // Flatten to show eccentricity

                            // Simple pseudo-3D rotation equations by longitude & latitude swipe offsets
                            val rotX = x0 * cos(longitude + tiltLng) - y0 * sin(longitude + tiltLng)
                            val yProj = x0 * sin(longitude + tiltLng) + y0 * cos(longitude + tiltLng)
                            val rotY = yProj * cos(latitude + tiltLat)

                            val screenPos = Offset(cx + rotX, cy + rotY)
                            if (step == 0) {
                                orbitPath.moveTo(screenPos.x, screenPos.y)
                            } else {
                                orbitPath.lineTo(screenPos.x, screenPos.y)
                            }
                        }
                        // Render Shell trace path line
                        drawPath(orbitPath, color = Color(0xFF673AB7).copy(alpha = 0.45f), style = Stroke(width = 1.dp.toPx()))

                        // Render orbiting electrons on shell
                        for (eIdx in 1..electronCount) {
                            val basePhase = (eIdx * (2 * PI.toFloat() / electronCount))
                            val actualPhase = basePhase + (orbitPhase * speedMultiplier)

                            val xE = maxR * cos(actualPhase)
                            val yE = maxR * sin(actualPhase) * 0.4f

                            val rotEX = xE * cos(longitude + tiltLng) - yE * sin(longitude + tiltLng)
                            val yEProj = xE * sin(longitude + tiltLng) + yE * cos(longitude + tiltLng)
                            val rotEY = yEProj * cos(latitude + tiltLat)

                            val ePos = Offset(cx + rotEX, cy + rotEY)

                            // Halo behind electron
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(Color(0xFF00E5FF), Color.Transparent),
                                    center = ePos,
                                    radius = 12.dp.toPx()
                                ),
                                radius = 12.dp.toPx(),
                                center = ePos
                            )
                            drawCircle(Color(0xFFE0F7FA), radius = 4.dp.toPx(), center = ePos)
                        }
                    }
                }

                // Title label for Atom
                Text(
                    text = getElementDescription(atomicZ),
                    modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Settings sliders
            Text("Adjust Atomic Number (Z - Shell Size): ${atomicZ}", fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Slider(
                value = atomicZFloat,
                onValueChange = { 
                    atomicZFloat = it
                    atomicZ = it.toInt()
                },
                valueRange = 1f..18f,
                steps = 17,
                modifier = Modifier.testTag("chemical_z_slider")
            )

            Text("Adjust Orbital Electron velocity:", fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Slider(
                value = speedMultiplier,
                onValueChange = { speedMultiplier = it },
                valueRange = 0.2f..4.0f,
                modifier = Modifier.testTag("colloid_speed_slider")
            )

            Button(
                onClick = {
                    viewModel.saveSimulationState(
                        "3D Atomic Orbits",
                        "Element Setup (Z=${atomicZ})",
                        "{\"Z\":$atomicZ,\"speedMultiplier\":$speedMultiplier}"
                    )
                },
                modifier = Modifier.fillMaxWidth().testTag("save_colloid_sim"),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("💾 Save Atomic Simulation Config to Desk", fontSize = 12.sp)
            }
        }
    }
}

private fun getElementDescription(z: Int): String {
    val name = when (z) {
        1 -> "HYDROGEN (1H)"
        2 -> "HELIUM (2He)"
        3 -> "LITHIUM (3Li)"
        4 -> "BERYLLIUM (4Be)"
        5 -> "BORON (5B)"
        6 -> "CARBON (6C)"
        7 -> "NITROGEN (7N)"
        8 -> "OXYGEN (8O)"
        9 -> "FLUORINE (9F)"
        10 -> "NEON (10Ne)"
        11 -> "SODIUM (11Na)"
        12 -> "MAGNESIUM (12Mg)"
        13 -> "ALUMINUM (13Al)"
        14 -> "SILICON (14Si)"
        15 -> "PHOSPHORUS (15P)"
        16 -> "SULFUR (16S)"
        17 -> "CHLORINE (17Cl)"
        18 -> "ARGON (18Ar)"
        else -> "ATOM"
    }
    return "$name\nElectrons count: $z\nShell model"
}
