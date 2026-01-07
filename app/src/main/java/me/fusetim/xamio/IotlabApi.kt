package me.fusetim.xamio

import android.util.JsonReader
import android.util.Log
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.BufferedInputStream
import java.io.InputStream
import java.net.URL


val API_ENDPOINT = URL("http://iotlab.telecomnancy.eu:8080/iotlab/rest/data/1/light1/last");

class IotlabApi(val endpoint: URL) {

    @Serializable
    data class SensorValue(val timestamp: Long, val label : String, val value: Double, val mote: String);

    @Serializable
    data class ResponseData(val data : Array<SensorValue>) {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (javaClass != other?.javaClass) return false

            other as ResponseData

            if (!data.contentEquals(other.data)) return false

            return true
        }

        override fun hashCode(): Int {
            return data.contentHashCode()
        }
    };

    fun getLastData(): ResponseData? {
        val conn = this.endpoint.openConnection() ?: return null;
        try {
            val input = BufferedInputStream(conn.getInputStream())
            val bytes = String(input.readAllBytes());
            val resp = Json.decodeFromString<ResponseData>(bytes);
            Log.println(Log.DEBUG, "iotlab-api", resp.toString());
            return resp;
        } catch (e: Exception) {
            Log.println(Log.ERROR, "iotlab-api", e.toString());
            return null;
        }
    }
}