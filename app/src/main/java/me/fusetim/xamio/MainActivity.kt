package me.fusetim.xamio

import android.app.Service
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
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import me.fusetim.xamio.ui.theme.XAMIOTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            XAMIOTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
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
        "Service status:",
        "Last result:",
        "Last alert:"
    );

    var serviceEnable by rememberSaveable { mutableStateOf(false) }
    val sensorStatus = status.map { SensorStatus(it, "???") };
    sensorStatus[1].value = if (serviceEnable) { "OK" } else { "KO" };

    val actions: List<ServiceAction> = listOf(
        ServiceAction("Start", {serviceEnable = true;}),
        ServiceAction("Stop", {serviceEnable = false;})
    )

    Column(
        modifier
    ) {
        StatusList(sensorStatus)
        Actions(actions)
    }
}

data class SensorStatus(val name: String, var value: String);
data class ServiceAction(val name: String, val onClick: () -> Unit);

@Composable
fun StatusList(statusList: List<SensorStatus>) {
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxWidth()
    ) {
        for (el in statusList) {
            SensorStatusW(el)
        }
    }
}

@Composable
fun SensorStatusW(status: SensorStatus) {
    Row (
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ){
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
                modifier = Modifier.fillMaxWidth(0.5f).padding(horizontal = 8.dp)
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