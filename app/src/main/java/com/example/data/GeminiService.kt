package com.example.data

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private const val GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"

    suspend fun askDhammaAssistant(question: String): String = withContext(Dispatchers.IO) {
        val apiKey = try {
            val keyField = BuildConfig::class.java.getField("GEMINI_API_KEY")
            keyField.get(null) as? String ?: ""
        } catch (e: Exception) {
            ""
        }

        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext getLocalWisdomResponse(question)
        }

        try {
            val systemInstruction = """
                คุณคือผู้ช่วยตอบคำถามธรรมะประจำแอพ "โพธิกิจสภา" (สภาเพื่อพาคนไปนิพพาน) สถาปนาโดยพ่อครูสมณะโพธิรักษ์
                กรุณาตอบคำถามด้วยภาษาไทยที่สุภาพ นอบน้อม กระชับ อ้างอิงหลักคำสอน "โลกุตรธรรม" สัปปุริสธรรม ๗ กิจกรรมบุญนิยม ๑๑ ด้าน การตื่นรู้ตัว (ชาคริยา) และศีลนำสู่นิพพาน
            """.trimIndent()

            val jsonBody = JSONObject().apply {
                put("contents", JSONArray().apply {
                    put(JSONObject().apply {
                        put("role", "user")
                        put("parts", JSONArray().apply {
                            put(JSONObject().put("text", "$systemInstruction\n\nคำถาม: $question"))
                        })
                    })
                })
            }

            val request = Request.Builder()
                .url("$GEMINI_URL?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val responseText = response.body?.string() ?: ""

            if (response.isSuccessful && responseText.isNotBlank()) {
                val json = JSONObject(responseText)
                val candidates = json.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val firstCandidate = candidates.getJSONObject(0)
                    val content = firstCandidate.optJSONObject("content")
                    val parts = content?.optJSONArray("parts")
                    if (parts != null && parts.length() > 0) {
                        return@withContext parts.getJSONObject(0).optString("text", getLocalWisdomResponse(question))
                    }
                }
            }
            Log.e("GeminiService", "API call unsuccesful or empty: ${response.code} $responseText")
            getLocalWisdomResponse(question)
        } catch (e: Exception) {
            Log.e("GeminiService", "Error calling Gemini API", e)
            getLocalWisdomResponse(question)
        }
    }

    private fun getLocalWisdomResponse(question: String): String {
        val q = question.lowercase()
        return when {
            q.contains("สภา") || q.contains("โพธิกิจสภา") ->
                "โพธิกิจสภา หมายถึง สภาเพื่อพาคนไปนิพพาน (๔ มี.ค. ๖๓) โดยมีพุทธสุภาษิตว่า 'สัพเพสัง สังฆภูตานัง สามัคคีวุฒิสาธิกา' คนรวมตัวกันอยู่เป็นหมู่สามัคคี กิจกรรมย่อมเจริญสัมฤทธิผล สภามิใช่แค่ที่ประชุม แต่เป็นศูนย์รวมปัญญาในการระดมหัวคิดตามสัปปุริสธรรม ๗ เพื่อมุ่งสู่นิพพาน"

            q.contains("โลกุตระ") || q.contains("โลกุตรธรรม") ->
                "โลกุตรธรรม คือ ธรรมะอันพ้นไปจากโลก กิเลส ตัณหา อุปาทาน พ่อครูสมณะโพธิรักษ์มาทำหน้าที่สถาปนาโลกุตรธรรมลงสู่สังคมไทย เพื่อให้ผู้มีดวงตาเห็นธรรมได้ปฏิบัติและบรรลุผลจริง ไม่เป็นเพียงแค่ความรู้ที่แห้งแล้ง"

            q.contains("บุญนิยม") || q.contains("๑๑ ด้าน") ->
                "กิจกรรมบุญนิยม ๑๑ ด้าน ได้แก่ ๑.การเมือง ๒.การปกครอง ๓.การเงิน ๔.สื่อสาร ๕.พาณิชย์ ๖.กสิกรรม ๗.อุตสาหกรรม ๘.ปวิดา (การบริบาล) ๙.สาธารณสุข ๑๐.ศาสนาวัฒนธรรม ๑๑.การศึกษา โดยมุ่งเน้นการเสียสละ การพึ่งตนเอง และการสร้างสังคมแห่งมิตรดีสหายดี"

            q.contains("นิพพาน") || q.contains("สุญญตา") ->
                "พ่อครูสอนว่า 'นิพพาน' ไม่ใช่ความว่างเปล่าเปล่าดาย แต่เป็นความว่างจากกิเลส-ตัณหา-อุปาทาน ที่ทรงไว้ซึ่ง 'ความเสียสละ' อย่างเด่นชัดในโลก เป็นสุญญตาที่เป็นวงโคจรแห่งความเกื้อกูลและสามัคคีธรรม"

            q.contains("ศีล") || q.contains("สิเลนะ") ->
                "ศีลนำสู่นิพพาน ดังบทคาถา 'สิเลนะ สุคติง ยันติ, สิเลนะ โภคสัมปทา, สิเลนะ นิพพุติง ยันติ, ตัสมา สีลัง วิโสธเยฯ' ศีลเป็นพื้นฐานสำคัญที่สุดที่ทำให้บุคคลเข้าถึงสุคติ โภคทรัพย์แห่งจิตใจ และความดับเย็นแห่งนิพพาน"

            q.contains("ชาคริยา") || q.contains("ตื่นรู้") ->
                "ชาคริยา คือ การเพียรตื่นรู้ตัว ระลึกถึงสารสัจจะของมนุษย์อยู่เสมอ เมื่อรู้สูตรธรรมะแล้ว ต้องนำมาปฏิบัติจริงในชีวิตประจำวันเพื่อไม่ให้เป็นคน 'รู้แล้วแห้ง'"

            else ->
                "คำสอน 'โพธิกิจสภา' เน้นย้ำให้เราเพียรตื่นรู้ตัว (ชาคริยา) มีมิตรดีสหายดี เร่งปฏิบัติจริงเพื่อบรรลุอริยคุณสูงสุด พึ่งพาตนเองด้วยการรักษาศีล ละกิเลส และสร้างประโยชน์แก่ส่วนรวมในวิถีบุญนิยม"
        }
    }
}
