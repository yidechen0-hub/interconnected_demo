package com.cyd.interconnected_demo.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.cyd.interconnected_demo.control.ControlService
import java.net.NetworkInterface
import android.widget.TextView
import android.widget.Toast
import com.cyd.interconnected_demo.R
import okhttp3.OkHttpClient
import okhttp3.Request
import android.widget.EditText
import android.widget.Button
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.Inet4Address

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 启动控制服务
        startService(Intent(this, ControlService::class.java))

        // 显示本机 IP（方便 A 设备输入）
        val ip = getLocalIpAddress()
        findViewById<TextView>(R.id.tvIp).text = "我的IP: $ip"


        findViewById<Button>(R.id.btnSend).setOnClickListener {
            val ip = findViewById<EditText>(R.id.etIp).text.toString().trim()
            if (ip.isEmpty()) {
                Toast.makeText(this, "请输入B设备的IP", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            sendCommand(ip, "open_calculator")
        }
    }

    private fun getLocalIpAddress(): String {
        try {
            val en = NetworkInterface.getNetworkInterfaces()
            while (en.hasMoreElements()) {
                val intf = en.nextElement()
                // 跳过非活跃或 loopback 接口
                if (!intf.isUp || intf.isLoopback) continue

                val enumIpAddr = intf.inetAddresses
                while (enumIpAddr.hasMoreElements()) {
                    val inetAddress = enumIpAddr.nextElement()
                    // 只取 IPv4，且非 loopback
                    if (!inetAddress.isLoopbackAddress && inetAddress is Inet4Address) {
                        return inetAddress.hostAddress
                    }
                }
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
        return "127.0.0.1" // fallback
    }

    private fun sendCommand(ip: String, action: String) {
        val client = OkHttpClient()
        val json = """{"action":"$action"}"""
        val requestBody = json.toRequestBody("application/json; charset=utf-8".toMediaType())
        val request = Request.Builder()
            .url("http://$ip:8080")
            .post(requestBody)
            .build()

        Thread {
            try {
                val response = client.newCall(request).execute()
                runOnUiThread {
                    Toast.makeText(this, if (response.isSuccessful) "指令已发送" else "失败: ${response.code}", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                runOnUiThread {
                    Toast.makeText(this, "连接失败: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }.start()
    }
}