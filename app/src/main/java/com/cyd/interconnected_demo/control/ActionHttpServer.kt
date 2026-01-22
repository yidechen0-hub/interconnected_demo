package com.cyd.interconnected_demo.control

import fi.iki.elonen.NanoHTTPD
import org.json.JSONObject
import android.content.Context
import android.content.Intent
import android.util.Log

class ActionHttpServer(private val context: Context) : NanoHTTPD(8080) {


    override fun serve(session: IHTTPSession): Response {
        return try {
            val files = HashMap<String, String>()
            session.parseBody(files) // ← 正确触发 body 读取

            val jsonStr = files["postData"] ?: "{}"
            Log.d("HttpServer", "Raw body: '$jsonStr'")

            if (jsonStr.trim() == "{}") {
                return newFixedLengthResponse(
                    Response.Status.BAD_REQUEST,
                    "text/plain",
                    "Empty or missing JSON body"
                )
            }

            val json = JSONObject(jsonStr)
            val action = json.optString("action")

            Log.i("HttpServer","action:$action")

            when (action) {
                "open_calculator" -> {
                    Log.i("HttpServer","in open_calculator")
                    val intent = Intent().apply {
                        setClassName("com.miui.calculator", "com.miui.calculator.cal.CalculatorActivity")
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    if (intent != null) {
                        Log.i("HttpServer","intent != null")
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        try {
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            Log.e("HttpServer", "Failed to start activity", e)
                        }
                    }
                }
                "test" -> {
                    Log.i("HttpServer","test")
                }
            }

            newFixedLengthResponse(
                Response.Status.OK,
                "application/json",
                """{"status":"success","action":"$action"}"""
            )
        } catch (e: Exception) {
            Log.e("HttpServer", "Server error", e)
            newFixedLengthResponse(
                Response.Status.INTERNAL_ERROR,
                "text/plain",
                "Server error: ${e.javaClass.simpleName}: ${e.message}"
            )
        }
    }
}