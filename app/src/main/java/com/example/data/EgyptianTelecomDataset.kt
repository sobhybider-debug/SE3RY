package com.example.data

import com.example.model.BrandEntry
import com.example.model.GovernoratePriceInfo
import com.example.model.StoreEntry
import com.example.model.TelecomCarrier
import com.example.model.TelecomOffer
import com.example.model.TelecomOfferType

object EgyptianTelecomDataset {

    val baselineTelecomOffers: List<TelecomOffer> = listOf(
        // --- VODAFONE EGYPT ---
        TelecomOffer(
            id = "vf_card_100",
            carrier = TelecomCarrier.VODAFONE,
            type = TelecomOfferType.RECHARGE_CARD,
            titleAr = "كارت شحن فودافون فئة 100 ج.م (شحن رصيد)",
            titleEn = "Vodafone 100 EGP Recharge Card",
            priceEgp = 100.0,
            actualBalanceEgp = 70.0,
            quotaLabel = "قيمة الشحن 100 ج.م ← الرصيد الفعلي 70 ج.م",
            validityLabel = "صلاحية مستمرة للرصيد",
            subscriptionCode = "*858*كود الكارت#",
            termsAr = "يُخصم حوالي 30% ضريبة قيمة مضافة ورسوم تنمية وضرائب دمغة لتصل الصافي إلى 70 ج.م رصيد فعلي، أو استخدم كارت الفكة لوحدات مباشرة.",
            termsEn = "~30% taxes/fees apply on balance recharge yielding 70 EGP net airtime.",
            priceSource = "فودافون مصر الرسمي web.vodafone.com.eg"
        ),
        TelecomOffer(
            id = "vf_card_50",
            carrier = TelecomCarrier.VODAFONE,
            type = TelecomOfferType.RECHARGE_CARD,
            titleAr = "كارت شحن فودافون فئة 50 ج.م",
            titleEn = "Vodafone 50 EGP Recharge Card",
            priceEgp = 50.0,
            actualBalanceEgp = 35.0,
            quotaLabel = "الرصيد الفعلي المتوقع: 35 ج.م",
            validityLabel = "حسب الفئة",
            subscriptionCode = "*858*كود الكارت#",
            termsAr = "الشحن عبر *858*الكود# أو تطبيق Ana Vodafone بدون رسوم إضافية على الدفع الإلكتروني.",
            termsEn = "Recharge via *858*code# or Ana Vodafone app.",
            priceSource = "فودافون مصر الرسمي"
        ),
        TelecomOffer(
            id = "vf_call_flex45",
            carrier = TelecomCarrier.VODAFONE,
            type = TelecomOfferType.CALL_BUNDLE,
            titleAr = "باقة فليكس 45 الشهرية",
            titleEn = "Vodafone Flex 45 Monthly",
            priceEgp = 45.0,
            quotaLabel = "1,300 فليكس (دقائق وميجابايت)",
            validityLabel = "28 يوم",
            subscriptionCode = "*045#",
            termsAr = "السعر الأساسي قبل ضريبة الشحن (~64.3 ج.م شحن). ترحيل الفليكسات المتبقية عند التجديد في الموعد.",
            termsEn = "1,300 Flex for 28 days. Rollover on timely renewal.",
            priceSource = "فودافون مصر الرسمي"
        ),
        TelecomOffer(
            id = "vf_net_extreme45",
            carrier = TelecomCarrier.VODAFONE,
            type = TelecomOfferType.INTERNET_BUNDLE,
            titleAr = "فودافون Extreme Net 45 (شهرية)",
            titleEn = "Vodafone Extreme Net 45 Monthly",
            priceEgp = 45.0,
            quotaLabel = "2.5 جيجابايت أساسية (أو 5GB سوشيال/ستريم)",
            costPerGbEgp = 18.0,
            validityLabel = "28 يوم",
            subscriptionCode = "*2000*45#",
            termsAr = "تكلفة الجيجا الأساسية ~18 ج.م (قبل ضريبة الشحن). تجدد تلقائياً.",
            termsEn = "2.5 GB base quota for 28 days.",
            priceSource = "فودافون مصر الرسمي"
        ),
        TelecomOffer(
            id = "vf_home_dsl140",
            carrier = TelecomCarrier.VODAFONE,
            type = TelecomOfferType.HOME_INTERNET,
            titleAr = "فودافون Home DSL سعة 140 جيجا (30Mbps)",
            titleEn = "Vodafone Home DSL 140GB (30Mbps)",
            priceEgp = 239.4,
            quotaLabel = "140 جيجابايت • سرعة حتى 30 ميجابت",
            costPerGbEgp = 1.71,
            validityLabel = "30 يوم",
            subscriptionCode = "عبر فرع فودافون أو 2828",
            termsAr = "السعر شامل 14% ضريبة القيمة المضافة. يشترط وجود خط أرضي نشط.",
            termsEn = "Includes 14% VAT. Active landline required.",
            priceSource = "فودافون مصر الرسمي"
        ),
        TelecomOffer(
            id = "vf_sim_regular",
            carrier = TelecomCarrier.VODAFONE,
            type = TelecomOfferType.SIM_LINE,
            titleAr = "خط فودافون جديد عادي (كارت/فليكس)",
            titleEn = "New Vodafone Regular SIM Line",
            priceEgp = 155.0,
            quotaLabel = "شريحة 4G + رصيد/باقة ترحيبية",
            validityLabel = "تفعيل فوري بالفرع",
            subscriptionCode = "فروع فودافون المعتمدة",
            termsAr = "المستندات: بطاقة رقم قومي سارية. قد تختلف رسوم الخط المميز حسب الرقم المختار.",
            termsEn = "Requires valid National ID at official Vodafone store.",
            priceSource = "منافذ فودافون مصر"
        ),

        // --- ORANGE EGYPT ---
        TelecomOffer(
            id = "or_card_100",
            carrier = TelecomCarrier.ORANGE,
            type = TelecomOfferType.RECHARGE_CARD,
            titleAr = "كارت شحن أورنج فئة 100 ج.م",
            titleEn = "Orange 100 EGP Recharge Card",
            priceEgp = 100.0,
            actualBalanceEgp = 70.0,
            quotaLabel = "الرصيد الفعلي المتوقع: 70 ج.م",
            validityLabel = "صلاحية مستمرة",
            subscriptionCode = "#102*كود الكارت#",
            termsAr = "يصل 70 ج.م صافي رصيد بعد خصم الضرائب والرسوم الرسمية.",
            termsEn = "70 EGP net balance after statutory taxes.",
            priceSource = "أورنج مصر الرسمي orange.eg"
        ),
        TelecomOffer(
            id = "or_call_freemax45",
            carrier = TelecomCarrier.ORANGE,
            type = TelecomOfferType.CALL_BUNDLE,
            titleAr = "باقة فري ماكس 45 (أورنج)",
            titleEn = "Orange FreeMax 45",
            priceEgp = 45.0,
            quotaLabel = "1,400 وحدة (دقائق وميجابايت)",
            validityLabel = "28 يوم",
            subscriptionCode = "#0#",
            termsAr = "دقيقة لأورنج بـ 1 وحدة وللشبكات الأخرى بـ 5 وحدات. ترحيل المتبقي.",
            termsEn = "1,400 units valid 28 days.",
            priceSource = "أورنج مصر الرسمي"
        ),
        TelecomOffer(
            id = "or_net_go60",
            carrier = TelecomCarrier.ORANGE,
            type = TelecomOfferType.INTERNET_BUNDLE,
            titleAr = "أورنج GO Net 60 الشهرية",
            titleEn = "Orange GO Net 60 Monthly",
            priceEgp = 60.0,
            quotaLabel = "4.5 جيجابايت (وتتضاعف مع عروض My Orange)",
            costPerGbEgp = 13.33,
            validityLabel = "28 يوم",
            subscriptionCode = "#100*4#",
            termsAr = "سعر الجيجا الأساسي ~13.3 ج.م. تحكم كامل عبر تطبيق My Orange.",
            termsEn = "4.5 GB base quota for 28 days.",
            priceSource = "أورنج مصر الرسمي"
        ),
        TelecomOffer(
            id = "or_home_200",
            carrier = TelecomCarrier.ORANGE,
            type = TelecomOfferType.HOME_INTERNET,
            titleAr = "أورنج Home DSL 200GB (سرعة 30Mbps)",
            titleEn = "Orange Home DSL 200GB (30Mbps)",
            priceEgp = 330.6,
            quotaLabel = "200 جيجابايت • سرعة حتى 30 ميجابت",
            costPerGbEgp = 1.65,
            validityLabel = "30 يوم",
            subscriptionCode = "فروع أورنج أو 16333",
            termsAr = "شامل 14% ضريبة القيمة المضافة. قد يتوفر عرض خصم أول 3 شهور للعملاء الجدد.",
            termsEn = "Includes 14% VAT. New subscriber promos may apply.",
            priceSource = "أورنج مصر الرسمي"
        ),
        TelecomOffer(
            id = "or_sim_regular",
            carrier = TelecomCarrier.ORANGE,
            type = TelecomOfferType.SIM_LINE,
            titleAr = "خط أورنج جديد + خط مميز",
            titleEn = "New Orange Regular / Special SIM",
            priceEgp = 155.0,
            quotaLabel = "خط عادي من 155 ج.م • الخط المميز يبدأ من 500 ج.م",
            validityLabel = "تفعيل بالبطاقة",
            subscriptionCode = "فروع أورنج",
            termsAr = "مطلوب بطاقة الرقم القومي سارية وحضور صاحب الخط شخصياً.",
            termsEn = "Valid National ID required in person.",
            priceSource = "أورنج مصر الرسمي"
        ),

        // --- ETISALAT BY E& ---
        TelecomOffer(
            id = "et_card_100",
            carrier = TelecomCarrier.ETISALAT,
            type = TelecomOfferType.RECHARGE_CARD,
            titleAr = "كارت شحن إي آند (اتصالات) فئة 100 ج.م",
            titleEn = "e& Egypt 100 EGP Recharge Card",
            priceEgp = 100.0,
            actualBalanceEgp = 70.0,
            quotaLabel = "الرصيد الفعلي المتوقع: 70 ج.م",
            validityLabel = "صلاحية مستمرة",
            subscriptionCode = "*556*كود الكارت#",
            termsAr = "70 ج.م رصيد صافي بعد الخصم الضريبي، أو شحن كارت مكسات.",
            termsEn = "70 EGP net balance via *556*code#.",
            priceSource = "إي آند مصر etisalat.eg"
        ),
        TelecomOffer(
            id = "et_call_hekaya45",
            carrier = TelecomCarrier.ETISALAT,
            type = TelecomOfferType.CALL_BUNDLE,
            titleAr = "باقة حكاية 45 (إي آند)",
            titleEn = "e& Hekaya 45 Bundle",
            priceEgp = 45.0,
            quotaLabel = "1,400 ميكس لجميع الشبكات والإنترنت",
            validityLabel = "28 يوم",
            subscriptionCode = "*319*45#",
            termsAr = "إمكانية إضافة أرقام مفضلة بسعر مخفض عبر تطبيق My e&.",
            termsEn = "1,400 Mix units valid for 28 days.",
            priceSource = "إي آند مصر الرسمي"
        ),
        TelecomOffer(
            id = "et_net_super50",
            carrier = TelecomCarrier.ETISALAT,
            type = TelecomOfferType.INTERNET_BUNDLE,
            titleAr = "سوبر كونكت 50 الشهرية (إي آند)",
            titleEn = "e& Super Connect 50 Monthly",
            priceEgp = 50.0,
            quotaLabel = "3.5 جيجابايت أساسية (أو 7,000 سوبر ميجابايت)",
            costPerGbEgp = 14.28,
            validityLabel = "28 يوم",
            subscriptionCode = "*566*50#",
            termsAr = "تتحسب الميجابايت على السوشيال بنصف السعر (ضعف السعة).",
            termsEn = "3.5GB base / up to 7,000 Super MB.",
            priceSource = "إي آند مصر الرسمي"
        ),
        TelecomOffer(
            id = "et_home_200",
            carrier = TelecomCarrier.ETISALAT,
            type = TelecomOfferType.HOME_INTERNET,
            titleAr = "اتصالات Home VDSL 200GB",
            titleEn = "e& Home VDSL 200GB",
            priceEgp = 330.6,
            quotaLabel = "200 جيجابايت • سرعة 30 ميجابت",
            costPerGbEgp = 1.65,
            validityLabel = "30 يوم",
            subscriptionCode = "333 أو فروع e&",
            termsAr = "شامل 14% ضريبة القيمة المضافة. إمكانية تقسيط الراوتر على الفاتورة.",
            termsEn = "Includes 14% VAT. Router installment available.",
            priceSource = "إي آند مصر الرسمي"
        ),
        TelecomOffer(
            id = "et_sim_line",
            carrier = TelecomCarrier.ETISALAT,
            type = TelecomOfferType.SIM_LINE,
            titleAr = "خط إي آند (اتصالات) جديد",
            titleEn = "New e& Egypt SIM Line",
            priceEgp = 155.0,
            quotaLabel = "شريحة 4G/5G Ready + باقة أول شهر",
            validityLabel = "تفعيل فوري",
            subscriptionCode = "فروع e&",
            termsAr = "بطاقة رقم قومي سارية وحضور صاحب الخط.",
            termsEn = "Valid National ID required.",
            priceSource = "إي آند مصر الرسمي"
        ),

        // --- WE TELECOM EGYPT ---
        TelecomOffer(
            id = "we_card_100",
            carrier = TelecomCarrier.WE,
            type = TelecomOfferType.RECHARGE_CARD,
            titleAr = "كارت شحن WE فئة 100 ج.م",
            titleEn = "WE 100 EGP Recharge Card",
            priceEgp = 100.0,
            actualBalanceEgp = 70.0,
            quotaLabel = "الرصيد الفعلي المتوقع: 70 ج.م",
            validityLabel = "صلاحية مستمرة",
            subscriptionCode = "*555*كود الكارت#",
            termsAr = "يصل 70 ج.م صافي رصيد بعد خصم الضرائب، والشحن عبر تطبيق My WE متاح.",
            termsEn = "70 EGP net balance via *555*code#.",
            priceSource = "المصرية للاتصالات WE te.eg"
        ),
        TelecomOffer(
            id = "we_call_kix45",
            carrier = TelecomCarrier.WE,
            type = TelecomOfferType.CALL_BUNDLE,
            titleAr = "باقة كيكس 45 الشهرية (WE)",
            titleEn = "WE Kix 45 Monthly Bundle",
            priceEgp = 45.0,
            quotaLabel = "1,600 كيكس (مكالمات + نت)",
            validityLabel = "28 يوم",
            subscriptionCode = "*666*45#",
            termsAr = "أكبر عدد وحدات في فئة 45 جنيه؛ الدقيقة لـ WE بـ 1 كيكس وللشبكات الأخرى بـ 5 كيكس.",
            termsEn = "1,600 Kix for 28 days.",
            priceSource = "المصرية للاتصالات WE"
        ),
        TelecomOffer(
            id = "we_net_nitro40",
            carrier = TelecomCarrier.WE,
            type = TelecomOfferType.INTERNET_BUNDLE,
            titleAr = "باقة WE Nitro Prime 40",
            titleEn = "WE Nitro Prime 40 Monthly",
            priceEgp = 40.0,
            quotaLabel = "4 جيجابايت (مع ميجا إضافية للتطبيقات)",
            costPerGbEgp = 10.0,
            validityLabel = "30 يوم",
            subscriptionCode = "*999*40#",
            termsAr = "تعد من أقل تكلفة للجيجابايت في باقات الموبايل بمصر (~10 ج.م للجيجا الأساسية).",
            termsEn = "4 GB base quota for 30 days (~10 EGP/GB).",
            priceSource = "المصرية للاتصالات WE"
        ),
        TelecomOffer(
            id = "we_net_daily",
            carrier = TelecomCarrier.WE,
            type = TelecomOfferType.INTERNET_BUNDLE,
            titleAr = "باقة WE اليومية 5 جنيه",
            titleEn = "WE Daily 5 EGP Internet",
            priceEgp = 5.0,
            quotaLabel = "350 ميجابايت ليوم واحد",
            costPerGbEgp = 14.3,
            validityLabel = "24 ساعة",
            subscriptionCode = "*999*05#",
            termsAr = "صالحة لمدة يوم واحد، تُجدد تلقائياً ما لم يتم الإلغاء.",
            termsEn = "350MB valid for 24 hours.",
            priceSource = "المصرية للاتصالات WE"
        ),
        TelecomOffer(
            id = "we_home_space140",
            carrier = TelecomCarrier.WE,
            type = TelecomOfferType.HOME_INTERNET,
            titleAr = "WE Space Super 140GB (30Mbps)",
            titleEn = "WE Space Super 140GB (30Mbps)",
            priceEgp = 239.4,
            quotaLabel = "140 جيجابايت • سرعة حتى 30 ميجابت",
            costPerGbEgp = 1.71,
            validityLabel = "30 يوم",
            subscriptionCode = "تطبيق My WE أو 111",
            termsAr = "شامل 14% ضريبة القيمة المضافة. راوتر VDSL مجاني بنظام الأقساط أو الشراء.",
            termsEn = "Includes 14% VAT.",
            priceSource = "المصرية للاتصالات WE"
        ),
        TelecomOffer(
            id = "we_home_space250",
            carrier = TelecomCarrier.WE,
            type = TelecomOfferType.HOME_INTERNET,
            titleAr = "WE Space Super 250GB (30Mbps)",
            titleEn = "WE Space Super 250GB (30Mbps)",
            priceEgp = 410.4,
            quotaLabel = "250 جيجابايت • سرعة حتى 30 ميجابت",
            costPerGbEgp = 1.64,
            validityLabel = "30 يوم",
            subscriptionCode = "تطبيق My WE أو 111",
            termsAr = "شامل 14% ضريبة القيمة المضافة. مناسبة للعائلات والألعاب والعمل عن بُعد.",
            termsEn = "Includes 14% VAT. Ideal for families and remote work.",
            priceSource = "المصرية للاتصالات WE"
        ),
        TelecomOffer(
            id = "we_sim_line",
            carrier = TelecomCarrier.WE,
            type = TelecomOfferType.SIM_LINE,
            titleAr = "خط WE جديد (015)",
            titleEn = "New WE Mobile SIM Line (015)",
            priceEgp = 155.0,
            quotaLabel = "خط 015 + باقة دقائق وإنترنت هدية",
            validityLabel = "تفعيل بالبطاقة في السنترال",
            subscriptionCode = "فروع ومراكز WE",
            termsAr = "إحضار بطاقة رقم قومي سارية. الأرقام المميزة متاحة بأسعار تبدأ من 300 ج.م.",
            termsEn = "National ID required at WE branches.",
            priceSource = "المصرية للاتصالات WE"
        )
    )

    val brandsDirectory: List<BrandEntry> = listOf(
        BrandEntry("b_samsung", "Samsung", "كوريا الجنوبية", "هواتف، تلفزيونات، أجهزة منزلية", "وكيل سامسونج مصر 12-24 شهر"),
        BrandEntry("b_apple", "Apple", "الولايات المتحدة", "آيفون، ماك بوك، ساعات ذكية", "ضمان Tradeline / Switch Plus المعتمد"),
        BrandEntry("b_xiaomi", "Xiaomi & Redmi", "الصين", "هواتف، ساعات، أجهزة ذكية", "ضمان الصافي / راية 12 شهر"),
        BrandEntry("b_realme", "Realme", "الصين", "هواتف ذكية وسماعات", "ضمان ريلمي الرسمي في مصر 12 شهر"),
        BrandEntry("b_oppo", "OPPO", "الصين", "هواتف ذكية", "ضمان أوبو مصر ومراكز خدمة معتمدة"),
        BrandEntry("b_nissan", "Nissan", "اليابان", "سيارات سيدان وSUV", "نيسان موتور إيجيبت 3 سنوات / 100 ألف كم"),
        BrandEntry("b_mg", "MG", "بريطانيا/الصين", "سيارات", "المنصور للسيارات 6 سنوات / 150 ألف كم"),
        BrandEntry("b_lg", "LG", "كوريا الجنوبية", "تلفزيونات، غسالات، ثلاجات", "ضمان LG مصر 2-10 سنوات حسب الجهاز")
    )

    val storesDirectory: List<StoreEntry> = listOf(
        StoreEntry("s_amazon", "Amazon Egypt", "منصة تسوق شاملة", "شحن مجاني للطلبات فوق 350 ج.م أو Prime", "استرجاع مجاني خلال 14 يوم", "https://www.amazon.eg"),
        StoreEntry("s_noon", "Noon Egypt", "منصة تسوق شاملة", "شحن سريع 24-48 ساعة بالقاهرة والمحافظات", "استرجاع خلال 15 يوم", "https://www.noon.com/egypt-en"),
        StoreEntry("s_btech", "B.TECH", "أجهزة كهربائية وموبايلات + تقسيط", "توصيل وتركيب الأجهزة الكبرى", "استرجاع 14 يوم طبقاً لجهاز حماية المستهلك", "https://btech.com"),
        StoreEntry("s_2b", "2B Egypt", "لابتوبات وموبايلات وإلكترونيات", "شحن لجميع المحافظات 40-70 ج.م", "استبدال أو استرجاع خلال 14 يوم", "https://www.2b.com.eg"),
        StoreEntry("s_dream2000", "Dream 2000", "موبايلات وإكسسوارات", "شحن سريع وفروع منتشرة", "ضمان الوكيل المعتمد + 14 يوم", "https://www.dream2000.com"),
        StoreEntry("s_carrefour", "Carrefour Egypt", "سوبر ماركت وأجهزة منزلية", "توصيل في نفس اليوم للمواد الغذائية", "استرجاع بالفاتورة خلال 14 يوم", "https://www.carrefouregypt.com"),
        StoreEntry("s_homzmart", "Homzmart", "أثاث وديكورات منزلية", "شحن وتركيب أثاث لجميع المحافظات", "معاينة عند الاستلام", "https://homzmart.com"),
        StoreEntry("s_contactcars", "ContactCars / Hatla2ee", "سيارات جديدة ومستعملة", "خدمات فحص وتمويل سيارات", "تفاوض ومعاينة مباشرة", "https://www.contactcars.com")
    )

    val governorates: List<GovernoratePriceInfo> = listOf(
        GovernoratePriceInfo("القاهرة", "Cairo", 0, "1 - 2 يوم", "أعلى وفرة للمخزون وأقل مصاريف شحن واستلام مباشر من الفروع."),
        GovernoratePriceInfo("الجيزة", "Giza", 25, "1 - 2 يوم", "نفس تسعير القاهرة مع تغطية فورية لمعظم المتاجر."),
        GovernoratePriceInfo("الإسكندرية", "Alexandria", 45, "2 - 3 أيام", "وفرة عالية في فروع الموبايلات والأجهزة؛ شحن سريع من المخازن."),
        GovernoratePriceInfo("المنصورة والدلتا", "Mansoura & Delta", 65, "2 - 4 أيام", "أسعار متطابقة في المتاجر الكبرى + مصاريف شحن للأجهزة الثقيلة."),
        GovernoratePriceInfo("أسيوط والصعيد", "Assiut & Upper Egypt", 95, "3 - 5 أيام", "ينصح بالطلب من متاجر بشحن ثابت مثل Amazon أو B.TECH لتفادي فرق النقل.")
    )
}
