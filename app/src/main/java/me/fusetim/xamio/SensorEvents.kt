package me.fusetim.xamio

import kotlinx.coroutines.flow.MutableSharedFlow

object SensorEvents {
    val latestSensorData = MutableSharedFlow<IotlabApi.ResponseData>();
}
