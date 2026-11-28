package com.utn.sisve.ui.setup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.utn.sisve.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetupScreen(
    onSetupComplete: () -> Unit,
    viewModel: SetupViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var showError by remember { mutableStateOf(false) }
    var scannerError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(uiState.isAlreadyConfigured) {
        if (uiState.isAlreadyConfigured) onSetupComplete()
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stringResource(R.string.app_name),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.setup_title),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(48.dp))

            OutlinedTextField(
                value = uiState.ambulanceId,
                onValueChange = {
                    showError = false
                    scannerError = null
                    viewModel.onAmbulanceIdChange(it)
                },
                label = { Text(stringResource(R.string.setup_ambulance_id)) },
                placeholder = { Text(stringResource(R.string.setup_ambulance_id_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Next
                ),
                isError = showError && uiState.ambulanceId.isBlank()
            )

            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = uiState.licensePlate,
                onValueChange = {
                    showError = false
                    scannerError = null
                    viewModel.onLicensePlateChange(it)
                },
                label = { Text(stringResource(R.string.setup_license_plate)) },
                placeholder = { Text(stringResource(R.string.setup_license_plate_hint)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Characters,
                    imeAction = ImeAction.Done
                ),
                isError = showError && uiState.licensePlate.isBlank()
            )

            if (showError) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.setup_required_fields),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            (scannerError ?: uiState.qrError)?.let { err ->
                Spacer(Modifier.height(8.dp))
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    if (viewModel.saveAndContinue()) onSetupComplete()
                    else showError = true
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Text(stringResource(R.string.setup_continue), fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(16.dp))

            // Escaneo real con cámara mediante Google Code Scanner
            OutlinedButton(
                onClick = {
                    scannerError = null
                    QrScannerHelper.scanQrCode(
                        context = context,
                        onSuccess = { scannedJson ->
                            viewModel.applyQrCode(scannedJson)
                        },
                        onError = { errorMessage ->
                            scannerError = errorMessage
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth().height(56.dp)
            ) {
                Icon(Icons.Default.QrCodeScanner, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.setup_scan_qr))
            }

        }
    }
}
