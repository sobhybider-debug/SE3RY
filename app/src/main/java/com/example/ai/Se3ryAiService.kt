package com.example.ai

import android.util.Log
import com.example.model.AiAlternativeRecommendation
import com.example.model.Product
import com.example.model.TelecomOffer
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "Se3ryAiService"

class Se3ryAiService {

    private val chatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash"
        )
    }

    private val alternativesSchema = Schema.obj(
        properties = mapOf(
            "summaryAr" to Schema.string(description = "Brief Arabic summary comparing alternatives"),
            "summaryEn" to Schema.string(description = "Brief English summary comparing alternatives"),
            "alternatives" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "categoryLabelAr" to Schema.string(description = "One of: بديل أرخص / بديل أفضل بنفس السعر / نفس الإمكانيات بسعر أقل / بديل أقوى بفرق بسيط / شركة منافسة / أفضل قيمة مقابل السعر"),
                        "categoryLabelEn" to Schema.string(description = "English label for the alternative category"),
                        "productId" to Schema.string(description = "Exact ID of the recommended product from the provided catalog"),
                        "productName" to Schema.string(description = "Name of the recommended product"),
                        "priceEgp" to Schema.double(description = "Price in EGP"),
                        "reasonAr" to Schema.string(description = "Specific comparison based on real specs and price"),
                        "reasonEn" to Schema.string(description = "Specific comparison in English")
                    )
                ),
                description = "Up to 6 structured smart alternatives grounded in the catalog"
            )
        )
    )

    private val structuredModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = alternativesSchema
            }
        )
    }

    suspend fun generateSmartAlternatives(
        targetProduct: Product,
        catalog: List<Product>
    ): Pair<String, List<AiAlternativeRecommendation>> {
        val candidates = catalog.filter { it.id != targetProduct.id }
            .sortedBy { kotlin.math.abs(it.currentPriceEgp - targetProduct.currentPriceEgp) }
            .take(18)

        val catalogJson = candidates.joinToString("\n") { p ->
            "- id=${p.id} | nameAr=${p.nameAr} | brand=${p.brand} | category=${p.categoryId} | priceEgp=${p.currentPriceEgp} | rating=${p.rating} | specs=${p.specs.joinToString { "${it.keyEn}:${it.valueEn}" }}"
        }

        val prompt = """
            أنت محرك "بدائل سِعري الذكية" للسوق المصري.
            المستخدم يشاهد المنتج التالي:
            - id=${targetProduct.id}
            - الاسم: ${targetProduct.nameAr} (${targetProduct.nameEn})
            - الفئة: ${targetProduct.categoryId}
            - الماركة: ${targetProduct.brand}
            - السعر: ${targetProduct.currentPriceEgp} جنيه مصري
            - المواصفات: ${targetProduct.specs.joinToString { "${it.keyAr}: ${it.valueAr}" }}

            قائمة المنتجات الحقيقية المتاحة في الكتالوج:
            $catalogJson

            اختر أفضل بدائل حقيقية من القائمة أعلاه فقط (استخدم نفس productId بالضبط ولا تخترع منتجات أو أسعاراً غير موجودة)، وغطِّ بقدر الإمكان:
            1. بديل أرخص من المنتج
            2. بديل أفضل بنفس السعر
            3. نفس الإمكانيات بسعر أقل
            4. بديل أقوى بفرق سعر بسيط
            5. منتج من شركة منافسة
            6. أفضل قيمة مقابل السعر
            اجعل المقارنة دقيقة ومبنية على المواصفات والأسعار الفعلية في الكتالوج فقط.
        """.trimIndent()

        val response = withTimeout(60_000L) {
            structuredModel.generateContent(prompt)
        }
        val rawJson = response.text ?: throw IllegalStateException("Empty AI response")
        val json = JSONObject(rawJson)
        val summaryAr = json.optString("summaryAr", "")
        val arr = json.optJSONArray("alternatives")
        val list = mutableListOf<AiAlternativeRecommendation>()
        if (arr != null) {
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    AiAlternativeRecommendation(
                        categoryLabelAr = obj.optString("categoryLabelAr"),
                        categoryLabelEn = obj.optString("categoryLabelEn"),
                        productId = obj.optString("productId"),
                        productName = obj.optString("productName"),
                        priceEgp = obj.optDouble("priceEgp", 0.0),
                        reasonAr = obj.optString("reasonAr"),
                        reasonEn = obj.optString("reasonEn")
                    )
                )
            }
        }
        return summaryAr to list
    }

    fun askAssistantStream(
        question: String,
        catalog: List<Product>,
        telecomOffers: List<TelecomOffer>,
        isArabic: Boolean
    ): Flow<String> = flow {
        val productContext = catalog.take(22).joinToString("\n") { p ->
            "• ${p.nameAr} (${p.brand}, ${p.categoryId}) - ${p.currentPriceEgp.toInt()} EGP | ${p.specs.take(3).joinToString { "${it.keyAr}: ${it.valueAr}" }} | المصدر: ${p.priceSource}"
        }
        val telecomContext = telecomOffers.take(14).joinToString("\n") { t ->
            "• [${t.carrier.nameAr}] ${t.titleAr} - ${t.priceEgp} EGP | ${t.quotaLabel} | كود: ${t.subscriptionCode}"
        }

        val langInstruction = if (isArabic) {
            "أجب باللغة العربية الواضحة والمنظمة مع الأسعار بالجنيه المصري (ج.م)."
        } else {
            "Answer clearly in English with prices in EGP."
        }

        val prompt = """
            أنت "مساعد سِعري" — المستشار الذكي لمنصة SE3RY لمقارنة الأسعار والخدمات في مصر.
            قواعد صارمة:
            - اعتمد في توصياتك وأسعارك على البيانات الحقيقية المتوفرة أدناه فقط، ولا تخترع أسعاراً أو باقات غير موجودة.
            - إذا سأل المستخدم عن فئة غير متوفرة بالتفصيل، وضّح له عدم توفر سعر مؤكد في الكتالوج الحالي واقترح أقرب خيار متاح.
            - $langInstruction

            بيانات المنتجات الحالية في سِعري:
            $productContext

            بيانات الاتصالات والإنترنت الحالية في سِعري:
            $telecomContext

            سؤال المستخدم:
            $question
        """.trimIndent()

        val acc = StringBuilder()
        withTimeout(60_000L) {
            chatModel.generateContentStream(prompt).collect { chunk ->
                val part = chunk.text.orEmpty()
                if (part.isNotEmpty()) {
                    acc.append(part)
                    emit(acc.toString())
                }
            }
        }
        if (acc.isBlank()) {
            Log.w(TAG, "Assistant returned blank stream")
            throw IllegalStateException("لم يُرجع المساعد استجابة، يُرجى المحاولة مجدداً.")
        }
    }
}
