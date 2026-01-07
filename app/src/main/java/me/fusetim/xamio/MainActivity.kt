package me.fusetim.xamio

import android.app.Service
import android.content.Context
import android.content.Context.MODE_PRIVATE
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.impl.WorkManagerImpl
import kotlinx.coroutines.launch
import me.fusetim.xamio.ui.theme.XAMIOTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            XAMIOTheme {
                val snackbarHostState = remember { SnackbarHostState() };
                val lifecycleOwner = LocalLifecycleOwner.current
                LaunchedEffect(lifecycleOwner) {
                    lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        SensorEvents.latestSensorData.collect { message ->
                            snackbarHostState.showSnackbar(
                                "NEW DATA ${message.toString()}",
                                duration = SnackbarDuration.Indefinite,
                                withDismissAction = true,
                            )
                        }
                    }
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = {
                        SnackbarHost(snackbarHostState)
                    }
                ) { innerPadding ->
                    ServiceView(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun ServiceView(
    modifier: Modifier
) {
    val status: List<String> = listOf(
        "Service status:", "Last result:", "Last alert:"
    );
    val context = LocalContext.current;

    var serviceEnable by rememberSaveable { mutableStateOf(false) }
    val sensorStatus = status.map { SensorStatus(it, "???") };
    sensorStatus[1].value = if (serviceEnable) {
        "OK"
    } else {
        "KO"
    };

    val actions: List<ServiceAction> = listOf(
        ServiceAction("Start", { serviceEnable = true; }),
        ServiceAction("Stop", { serviceEnable = false; }),
        ServiceAction("Refresh", {
            // Expedite Check
            val req = OneTimeWorkRequestBuilder<RefreshApiDataWorker>()
                .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                .build();
            WorkManager
                .getInstance(context)
                .enqueue(req);
        })
    )

    Column(
        modifier
    ) {
        StatusList(sensorStatus)
        Actions(actions)
        StartOnBoot()
    }
}

data class SensorStatus(val name: String, var value: String);
data class ServiceAction(val name: String, val onClick: () -> Unit);

@Composable
fun StartOnBoot() {
    val context = LocalContext.current;
    var startOnBoot by rememberSaveable{
        // Load the context from SharedPreferences
        val prefs = context.getSharedPreferences("prefs", MODE_PRIVATE);
        mutableStateOf(prefs.getBoolean("start_on_boot", false))
    }

    fun onChange(value: Boolean) {
        val prefs = context.getSharedPreferences("prefs", MODE_PRIVATE);
        prefs.edit().putBoolean("start_on_boot", value).commit();
        startOnBoot = value;
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.toggleable(
            value = startOnBoot,
            onValueChange = { onChange(it) },
            role = Role.Checkbox,
        )
    ) {
        Checkbox(
            checked = startOnBoot,
            onCheckedChange = null,
        )
        Text("Start on boot")
    }
}


@Composable
fun StatusList(statusList: List<SensorStatus>) {
    Column(
        horizontalAlignment = Alignment.Start, modifier = Modifier.fillMaxWidth()
    ) {
        for (el in statusList) {
            SensorStatusW(el)
        }
    }
}

@Composable
fun SensorStatusW(status: SensorStatus) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = status.name,
        )
        Text(
            text = status.value
        )
    }
}

@Composable
fun Actions(actionList: List<ServiceAction>) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        maxItemsInEachRow = 2,
    ) {
        for (act in actionList) {
            Button(
                onClick = act.onClick,
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .padding(horizontal = 8.dp)
            ) {
                Text(text = act.name)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ActionsPreview() {
    val actionNames: Array<String> = arrayOf("Nile", "Amazon", "Yangtze")
    val actions = actionNames.map { ServiceAction(it, {}) }
    XAMIOTheme {
        Actions(actionList = actions)
    }
}

@Preview(showBackground = true)
@Composable
fun SensorStatusWPreview() {
    val sensorStatus = SensorStatus("Service status", "???");
    XAMIOTheme {
        SensorStatusW(sensorStatus)
    }
}

@Preview(showBackground = true)
@Composable
fun StatusListPreview() {
    val sensor1 = SensorStatus("Service status", "???");
    val sensor2 = SensorStatus("Last result:", "???");
    val sensor3 = SensorStatus("Last alert:", "???");
    val sensors = listOf(sensor1, sensor2, sensor3);
    XAMIOTheme {
        StatusList(sensors)
    }
}

@Preview(showBackground = true)
@Composable
fun StartOnBootPreview() {
    XAMIOTheme {
        StartOnBoot()
    }
}