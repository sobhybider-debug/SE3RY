package com.example.data

import com.example.model.PricePoint
import com.example.model.PriceStatus
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductCondition
import com.example.model.SpecEntry
import com.example.model.StoreOffer

object EgyptianMarketDataset {

    val categories: List<ProductCategory> = listOf(
        ProductCategory(
            id = "phones",
            nameAr = "الهواتف المحمولة",
            nameEn = "Mobile Phones",
            subCategoriesAr = listOf("Apple", "Samsung", "Xiaomi & Redmi", "Realme", "OPPO", "Vivo", "Infinix", "Tecno", "Honor", "Huawei", "Motorola"),
            subCategoriesEn = listOf("Apple", "Samsung", "Xiaomi & Redmi", "Realme", "OPPO", "Vivo", "Infinix", "Tecno", "Honor", "Huawei", "Motorola"),
            imageKey = "cat_tech",
            accentHex = 0xFF059669
        ),
        ProductCategory(
            id = "cars",
            nameAr = "السيارات",
            nameEn = "Cars",
            subCategoriesAr = listOf("سيارات جديدة", "سيارات مستعملة", "سيدان اقتصادية", "SUV عائلية"),
            subCategoriesEn = listOf("New Cars", "Used Cars", "Economy Sedan", "Family SUV"),
            imageKey = "cat_cars",
            accentHex = 0xFF1D4ED8
        ),
        ProductCategory(
            id = "mobility",
            nameAr = "الموتوسيكلات والسكوترات",
            nameEn = "Motorcycles & Scooters",
            subCategoriesAr = listOf("سكوترات مدينة", "موتوسيكلات اقتصادية", "سكوترات كهربائية"),
            subCategoriesEn = listOf("City Scooters", "Commuter Bikes", "Electric Scooters"),
            imageKey = "cat_cars",
            accentHex = 0xFF0F766E
        ),
        ProductCategory(
            id = "home",
            nameAr = "الأثاث والمنزل",
            nameEn = "Furniture & Home",
            subCategoriesAr = listOf("غرف نوم", "غرف أطفال", "انتريهات وصالونات", "سفرة ومطابخ", "مراتب", "أجهزة منزلية", "ديكورات وإضاءة"),
            subCategoriesEn = listOf("Bedrooms", "Kids Rooms", "Living Rooms", "Dining & Kitchens", "Mattresses", "Home Appliances", "Lighting & Decor"),
            imageKey = "cat_home",
            accentHex = 0xFFD97706
        ),
        ProductCategory(
            id = "electronics",
            nameAr = "الإلكترونيات",
            nameEn = "Electronics",
            subCategoriesAr = listOf("لابتوبات", "كمبيوتر وشاشات", "تلفزيونات", "ساعات ذكية", "سماعات", "كاميرات", "أجهزة ألعاب", "طابعات"),
            subCategoriesEn = listOf("Laptops", "PC & Monitors", "TVs", "Smartwatches", "Headphones", "Cameras", "Gaming Consoles", "Printers"),
            imageKey = "cat_tech",
            accentHex = 0xFF4F46E5
        ),
        ProductCategory(
            id = "supermarket",
            nameAr = "السوبر ماركت والغذاء",
            nameEn = "Supermarket & Groceries",
            subCategoriesAr = listOf("أرز ومكرونة", "سكر وزيت", "لحوم ودواجن وأسماك", "ألبان وجبن", "مشروبات ومياه", "حلويات ومعلبات", "منظفات"),
            subCategoriesEn = listOf("Rice & Pasta", "Sugar & Oil", "Meat & Poultry", "Dairy & Cheese", "Drinks & Water", "Snacks & Canned", "Cleaning"),
            imageKey = "cat_home",
            accentHex = 0xFF16A34A
        ),
        ProductCategory(
            id = "fashion",
            nameAr = "الملابس والأزياء",
            nameEn = "Fashion & Apparel",
            subCategoriesAr = listOf("ملابس رجالي", "ملابس حريمي", "ملابس أطفال", "أحذية", "شنط وساعات"),
            subCategoriesEn = listOf("Men's Wear", "Women's Wear", "Kids' Wear", "Shoes", "Bags & Watches"),
            imageKey = "cat_home",
            accentHex = 0xFFDB2777
        ),
        ProductCategory(
            id = "health",
            nameAr = "الصحة والجمال",
            nameEn = "Health & Beauty",
            subCategoriesAr = listOf("العناية بالبشرة", "العناية بالشعر", "العطور", "مستحضرات التجميل", "أجهزة طبية منزلية"),
            subCategoriesEn = listOf("Skincare", "Haircare", "Perfumes", "Cosmetics", "Home Medical Devices"),
            imageKey = "cat_home",
            accentHex = 0xFF0891B2
        ),
        ProductCategory(
            id = "tools",
            nameAr = "الأدوات والمعدات",
            nameEn = "Tools & Equipment",
            subCategoriesAr = listOf("العدد الكهربائية", "معدات البناء", "أدوات زراعية", "مستلزمات السيارات", "أدوات رياضية ورحلات"),
            subCategoriesEn = listOf("Power Tools", "Construction", "Agricultural Tools", "Car Care", "Sports & Camping"),
            imageKey = "cat_cars",
            accentHex = 0xFFEA580C
        ),
        ProductCategory(
            id = "services",
            nameAr = "الخدمات",
            nameEn = "Services",
            subCategoriesAr = listOf("إنترنت منزلي", "توصيل وشحن", "اشتراكات رقمية", "خدمات صيانة"),
            subCategoriesEn = listOf("Home Internet", "Delivery", "Digital Subscriptions", "Maintenance"),
            imageKey = "hero",
            accentHex = 0xFF7C3AED
        )
    )

    val baselineProducts: List<Product> = listOf(
        // --- PHONES ---
        Product(
            id = "phone_samsung_a55",
            nameAr = "سامسونج جالاكسي A55 5G (256 جيجا / 8 رام)",
            nameEn = "Samsung Galaxy A55 5G (256GB / 8GB)",
            brand = "Samsung",
            categoryId = "phones",
            subCategory = "Samsung",
            condition = ProductCondition.NEW,
            currentPriceEgp = 18499.0,
            previousPriceEgp = 20500.0,
            rating = 4.7,
            reviewCount = 0,
            viewCount = 14820,
            salesRank = 1,
            releaseYear = "2024",
            warranty = "ضمان الوكيل الرسمي في مصر 12 شهر",
            availability = "متوفر في مصر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Amazon.eg / B.TECH المرجعي",
            lastUpdatedLabel = "نوفمبر 2026",
            featuredDeal = true,
            worthBuying = true,
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "Processor", "Exynos 1480 (4nm)", "Exynos 1480 (4nm)", 8.3),
                SpecEntry("الرامات والتخزين", "RAM & Storage", "8 جيجا / 256 جيجا", "8GB / 256GB", 8.0),
                SpecEntry("الشاشة", "Display", "6.6 بوصة Super AMOLED 120Hz", "6.6\" Super AMOLED 120Hz", 8.8),
                SpecEntry("الكاميرا", "Camera", "50 ميجابكسل OIS + 12 + 5", "50MP OIS + 12MP + 5MP", 8.5),
                SpecEntry("البطارية والشحن", "Battery", "5000 مللي أمبير • شحن 25 واط", "5000mAh • 25W", 8.0),
                SpecEntry("النظام والشبكات", "OS & Network", "Android 14/15 • 5G • eSIM", "Android 14/15 • 5G • eSIM", 9.0)
            ),
            prosAr = listOf("خامات زجاج وإطار ألومنيوم ومقاومة ماء IP67", "شاشة AMOLED ساطعة 120Hz", "دعم تحديثات أندرويد 4 سنوات"),
            consAr = listOf("لا يوجد شاحن داخل العلبة", "سرعة الشحن 25 واط أبطأ من المنافسين"),
            storeOffers = listOf(
                StoreOffer("Amazon Egypt", 18499.0, 0.0, "متوفر", "ضمان محلي", "استرجاع 14 يوم", "https://www.amazon.eg", "القاهرة والجيزة"),
                StoreOffer("Dream 2000", 18750.0, 60.0, "متوفر", "ضمان الوكيل", "استبدال 14 يوم", "https://www.dream2000.com", "كل المحافظات"),
                StoreOffer("B.TECH", 19200.0, 75.0, "متوفر + تقسيط", "ضمان الوكيل", "استرجاع 14 يوم", "https://btech.com", "كل المحافظات")
            ),
            priceHistory = listOf(
                PricePoint("أغسطس", 20900.0),
                PricePoint("سبتمبر", 20500.0),
                PricePoint("أكتوبر", 19400.0),
                PricePoint("نوفمبر", 18499.0)
            )
        ),
        Product(
            id = "phone_xiaomi_redmi_note_13_pro",
            nameAr = "شاومي ريدمي نوت 13 برو (256 جيجا / 8 رام)",
            nameEn = "Xiaomi Redmi Note 13 Pro (256GB / 8GB)",
            brand = "Xiaomi",
            categoryId = "phones",
            subCategory = "Xiaomi & Redmi",
            condition = ProductCondition.NEW,
            currentPriceEgp = 13999.0,
            previousPriceEgp = 15400.0,
            rating = 4.6,
            reviewCount = 0,
            viewCount = 18340,
            salesRank = 2,
            releaseYear = "2024",
            warranty = "ضمان الصافي / الوكيل الرسمي 12 شهر",
            availability = "متوفر بكثرة",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "2B Egypt / Noon Egypt المرجعي",
            lastUpdatedLabel = "نوفمبر 2026",
            featuredDeal = true,
            worthBuying = true,
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "Processor", "Helio G99-Ultra / SD 7s Gen 2", "Helio G99-Ultra", 7.8),
                SpecEntry("الرامات والتخزين", "RAM & Storage", "8 جيجا / 256 جيجا", "8GB / 256GB", 8.0),
                SpecEntry("الشاشة", "Display", "6.67 بوصة AMOLED 120Hz", "6.67\" AMOLED 120Hz", 8.7),
                SpecEntry("الكاميرا", "Camera", "200 ميجابكسل OIS", "200MP OIS", 8.4),
                SpecEntry("البطارية والشحن", "Battery", "5000 مللي أمبير • شحن 67 واط", "5000mAh • 67W", 9.0),
                SpecEntry("النظام والشبكات", "OS & Network", "HyperOS • NFC • IR", "HyperOS • NFC • IR", 8.2)
            ),
            prosAr = listOf("شاحن 67 واط سريع مرفق بالعلبة", "كاميرا رئيسية 200 ميجابكسل بمثبت بصري", "قيمة ممتازة مقابل السعر"),
            consAr = listOf("أداء الألعاب الثقيلة متوسط في نسخة 4G", "كاميرا الوايد أنجل 8MP متواضعة"),
            storeOffers = listOf(
                StoreOffer("2B Egypt", 13999.0, 50.0, "متوفر", "ضمان محلي", "14 يوم", "https://www.2b.com.eg", "القاهرة والإسكندرية"),
                StoreOffer("Noon Egypt", 14250.0, 0.0, "متوفر", "ضمان محلي", "15 يوم", "https://www.noon.com/egypt-en", "كل المحافظات"),
                StoreOffer("B.TECH", 14600.0, 75.0, "متوفر", "ضمان الوكيل", "14 يوم", "https://btech.com", "كل المحافظات")
            ),
            priceHistory = listOf(
                PricePoint("أغسطس", 15900.0),
                PricePoint("سبتمبر", 15400.0),
                PricePoint("أكتوبر", 14500.0),
                PricePoint("نوفمبر", 13999.0)
            )
        ),
        Product(
            id = "phone_samsung_a15",
            nameAr = "سامسونج جالاكسي A15 (128 جيجا / 6 رام)",
            nameEn = "Samsung Galaxy A15 (128GB / 6GB)",
            brand = "Samsung",
            categoryId = "phones",
            subCategory = "Samsung",
            condition = ProductCondition.NEW,
            currentPriceEgp = 7850.0,
            previousPriceEgp = 8600.0,
            rating = 4.5,
            reviewCount = 0,
            viewCount = 22100,
            salesRank = 1,
            releaseYear = "2024",
            warranty = "ضمان محلي مصر",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Amazon.eg / Dream 2000",
            lastUpdatedLabel = "نوفمبر 2026",
            featuredDeal = true,
            worthBuying = true,
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "Processor", "MediaTek Helio G99 (6nm)", "Helio G99 (6nm)", 7.5),
                SpecEntry("الرامات والتخزين", "RAM & Storage", "6 جيجا / 128 جيجا", "6GB / 128GB", 7.0),
                SpecEntry("الشاشة", "Display", "6.5 بوصة Super AMOLED 90Hz", "6.5\" Super AMOLED 90Hz", 8.2),
                SpecEntry("الكاميرا", "Camera", "50 ميجابكسل + 5 + 2", "50MP + 5 + 2", 7.2),
                SpecEntry("البطارية والشحن", "Battery", "5000 مللي أمبير • 25 واط", "5000mAh • 25W", 8.1),
                SpecEntry("النظام والشبكات", "OS & Network", "Android 14 • One UI 6", "Android 14 • One UI 6", 8.3)
            ),
            prosAr = listOf("أفضل شاشة AMOLED تحت 8000 جنيه", "معالج Helio G99 مستقر في الفئة الاقتصادية", "سعر اقتصادي منافس جداً"),
            consAr = listOf("تصميم النوتش الأمامي قديم", "لا يتضمن رأس شاحن في العلبة"),
            storeOffers = listOf(
                StoreOffer("Amazon Egypt", 7850.0, 0.0, "متوفر", "ضمان محلي", "14 يوم", "https://www.amazon.eg", "كل المحافظات"),
                StoreOffer("Dream 2000", 7990.0, 50.0, "متوفر", "ضمان محلي", "14 يوم", "https://www.dream2000.com", "كل المحافظات")
            ),
            priceHistory = listOf(
                PricePoint("أغسطس", 8900.0),
                PricePoint("سبتمبر", 8600.0),
                PricePoint("أكتوبر", 8150.0),
                PricePoint("نوفمبر", 7850.0)
            )
        ),
        Product(
            id = "phone_infinix_note_40",
            nameAr = "إنفينيكس نوت 40 (256 جيجا / 8 رام)",
            nameEn = "Infinix Note 40 (256GB / 8GB)",
            brand = "Infinix",
            categoryId = "phones",
            subCategory = "Infinix",
            condition = ProductCondition.NEW,
            currentPriceEgp = 10450.0,
            previousPriceEgp = 11300.0,
            rating = 4.4,
            reviewCount = 0,
            viewCount = 9600,
            salesRank = 5,
            releaseYear = "2024",
            warranty = "ضمان كارل كير مصر 12 شهر",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "2B Egypt / Noon Egypt",
            lastUpdatedLabel = "نوفمبر 2026",
            featuredDeal = false,
            worthBuying = true,
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "Processor", "Helio G99 Ultimate", "Helio G99 Ultimate", 7.6),
                SpecEntry("الرامات والتخزين", "RAM & Storage", "8 جيجا / 256 جيجا", "8GB / 256GB", 8.0),
                SpecEntry("الشاشة", "Display", "6.78 بوصة AMOLED 120Hz", "6.78\" AMOLED 120Hz", 8.6),
                SpecEntry("الكاميرا", "Camera", "108 ميجابكسل", "108MP", 7.8),
                SpecEntry("البطارية والشحن", "Battery", "5000 مللي أمبير • 45W + شحن لاسلكي", "5000mAh • 45W + MagCharge", 8.9),
                SpecEntry("النظام والشبكات", "OS & Network", "XOS 14 • Android 14", "XOS 14 • Android 14", 7.6)
            ),
            prosAr = listOf("يدعم الشحن اللاسلكي المغناطيسي بسعر اقتصادي", "شاشة كبيرة بحواف نحيفة جداً", "سماعات ستيريو JBL"),
            consAr = listOf("لا يدعم مدخل سماعات 3.5mm", "تحديثات النظام أقل من سامسونج"),
            storeOffers = listOf(
                StoreOffer("Noon Egypt", 10450.0, 0.0, "متوفر", "ضمان محلي", "15 يوم", "https://www.noon.com/egypt-en"),
                StoreOffer("2B Egypt", 10699.0, 50.0, "متوفر", "ضمان الوكيل", "14 يوم", "https://www.2b.com.eg")
            ),
            priceHistory = listOf(
                PricePoint("سبتمبر", 11300.0),
                PricePoint("أكتوبر", 10900.0),
                PricePoint("نوفمبر", 10450.0)
            )
        ),
        Product(
            id = "phone_realme_12_pro_plus",
            nameAr = "ريلمي 12 برو بلس 5G (512 جيجا / 12 رام)",
            nameEn = "Realme 12 Pro+ 5G (512GB / 12GB)",
            brand = "Realme",
            categoryId = "phones",
            subCategory = "Realme",
            condition = ProductCondition.NEW,
            currentPriceEgp = 19950.0,
            previousPriceEgp = 22400.0,
            rating = 4.8,
            reviewCount = 0,
            viewCount = 13200,
            salesRank = 4,
            releaseYear = "2024",
            warranty = "ضمان ريلمي الرسمي مصر",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Dream 2000 / Amazon.eg",
            lastUpdatedLabel = "نوفمبر 2026",
            featuredDeal = true,
            worthBuying = true,
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "Processor", "Snapdragon 7s Gen 2 (4nm)", "Snapdragon 7s Gen 2", 8.2),
                SpecEntry("الرامات والتخزين", "RAM & Storage", "12 جيجا / 512 جيجا", "12GB / 512GB", 9.2),
                SpecEntry("الشاشة", "Display", "6.7 بوصة Curved AMOLED 120Hz", "6.7\" Curved AMOLED 120Hz", 8.9),
                SpecEntry("الكاميرا", "Camera", "50MP + 64MP Periscope 3x Zoom", "50MP + 64MP 3x Periscope", 9.3),
                SpecEntry("البطارية والشحن", "Battery", "5000 مللي أمبير • شحن 67 واط", "5000mAh • 67W", 8.9),
                SpecEntry("النظام والشبكات", "OS & Network", "Android 14 • Realme UI 5", "Android 14 • 5G", 8.3)
            ),
            prosAr = listOf("كاميرا تيليفوتو بيريسكوب حقيقية 3x ممتازة للبورتريه", "مساحة 512 جيجا و12 رام", "تصميم جلد نباتي فخم"),
            consAr = listOf("لا يدعم كارت ميموري", "الشاشة المنحنية تحتاج اسكرينة مخصصة"),
            storeOffers = listOf(
                StoreOffer("Dream 2000", 19950.0, 50.0, "متوفر", "ضمان الوكيل", "14 يوم", "https://www.dream2000.com"),
                StoreOffer("Amazon Egypt", 20400.0, 0.0, "متوفر", "ضمان محلي", "14 يوم", "https://www.amazon.eg")
            ),
            priceHistory = listOf(
                PricePoint("سبتمبر", 22400.0),
                PricePoint("أكتوبر", 21000.0),
                PricePoint("نوفمبر", 19950.0)
            )
        ),
        Product(
            id = "phone_iphone_16_pro",
            nameAr = "آيفون 16 برو (256 جيجا) ضمان رسمي",
            nameEn = "Apple iPhone 16 Pro (256GB)",
            brand = "Apple",
            categoryId = "phones",
            subCategory = "Apple",
            condition = ProductCondition.NEW,
            currentPriceEgp = 69500.0,
            previousPriceEgp = 74000.0,
            rating = 4.9,
            reviewCount = 0,
            viewCount = 26400,
            salesRank = 3,
            releaseYear = "2024",
            warranty = "ضمان تريدلاين / أبل الدولي في مصر",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Tradeline / Amazon.eg المرجعي",
            lastUpdatedLabel = "نوفمبر 2026",
            isNewArrival = true,
            worthBuying = true,
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "Processor", "Apple A18 Pro (3nm)", "Apple A18 Pro (3nm)", 9.9),
                SpecEntry("الرامات والتخزين", "RAM & Storage", "8 جيجا / 256 جيجا", "8GB / 256GB", 8.5),
                SpecEntry("الشاشة", "Display", "6.3 بوصة LTPO OLED 120Hz", "6.3\" ProMotion OLED 120Hz", 9.6),
                SpecEntry("الكاميرا", "Camera", "48MP + 48MP + 12MP 5x Zoom", "48MP Triple + 5x Zoom", 9.8),
                SpecEntry("البطارية والشحن", "Battery", "3582 مللي أمبير • USB-C + MagSafe", "3582mAh • MagSafe", 8.2),
                SpecEntry("النظام والشبكات", "OS & Network", "iOS 18 • 5G • Titanium", "iOS 18 • 5G", 9.7)
            ),
            prosAr = listOf("أقوى معالج وتصوير فيديو ProRes 4K 120fps", "هيكل تيتانيوم خفيف ومتين", "احتفاظ عالي بقيمة إعادة البيع في مصر"),
            consAr = listOf("سعر مرتفع جداً مقارنة بالسوق", "سرعة الشحن السلكي محدودة"),
            storeOffers = listOf(
                StoreOffer("Amazon Egypt", 69500.0, 0.0, "متوفر", "ضمان محلي", "14 يوم", "https://www.amazon.eg"),
                StoreOffer("Tradeline Egypt", 71900.0, 0.0, "متوفر", "وكيل أبل المعتمد", "14 يوم", "https://www.tradeline.com")
            ),
            priceHistory = listOf(
                PricePoint("أكتوبر", 74000.0),
                PricePoint("نوفمبر", 69500.0)
            )
        ),
        Product(
            id = "phone_oppo_reno_12",
            nameAr = "أوبو رينو 12 5G (256 جيجا / 12 رام)",
            nameEn = "OPPO Reno 12 5G (256GB / 12GB)",
            brand = "OPPO",
            categoryId = "phones",
            subCategory = "OPPO",
            condition = ProductCondition.NEW,
            currentPriceEgp = 18990.0,
            previousPriceEgp = null,
            rating = 4.6,
            reviewCount = 0,
            viewCount = 8900,
            salesRank = 7,
            releaseYear = "2024",
            warranty = "ضمان أوبو مصر 12 شهر",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "B.TECH / 2B Egypt",
            lastUpdatedLabel = "نوفمبر 2026",
            isNewArrival = true,
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "Processor", "Dimensity 7300-Energy (4nm)", "Dimensity 7300-Energy", 8.1),
                SpecEntry("الرامات والتخزين", "RAM & Storage", "12 جيجا / 256 جيجا", "12GB / 256GB", 8.8),
                SpecEntry("الشاشة", "Display", "6.7 بوصة AMOLED 120Hz", "6.7\" AMOLED 120Hz", 8.8),
                SpecEntry("الكاميرا", "Camera", "50MP OIS + 8MP + 2MP", "50MP OIS", 8.3),
                SpecEntry("البطارية والشحن", "Battery", "5000 مللي أمبير • شحن 80 واط", "5000mAh • 80W", 9.3),
                SpecEntry("النظام والشبكات", "OS & Network", "ColorOS 14 • AI Features", "ColorOS 14 • 5G", 8.4)
            ),
            prosAr = listOf("شحن خارق 80 واط في 45 دقيقة", "متانة عالية ضد الصدمات", "ميزات ذكاء اصطناعي للصور"),
            consAr = listOf("سعر أعلى قليلاً من المنافسين بنفس المعالج"),
            storeOffers = listOf(
                StoreOffer("2B Egypt", 18990.0, 50.0, "متوفر", "ضمان أوبو مصر", "14 يوم", "https://www.2b.com.eg"),
                StoreOffer("B.TECH", 19350.0, 75.0, "متوفر", "ضمان أوبو مصر", "14 يوم", "https://btech.com")
            ),
            priceHistory = listOf(PricePoint("نوفمبر", 18990.0))
        ),
        Product(
            id = "phone_honor_200",
            nameAr = "هونر 200 5G (256 جيجا / 12 رام)",
            nameEn = "Honor 200 5G (256GB / 12GB)",
            brand = "Honor",
            categoryId = "phones",
            subCategory = "Honor",
            condition = ProductCondition.NEW,
            currentPriceEgp = 20900.0,
            previousPriceEgp = 22000.0,
            rating = 4.7,
            reviewCount = 0,
            viewCount = 7400,
            salesRank = 8,
            releaseYear = "2024",
            warranty = "ضمان هونر الرسمي مصر",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Dream 2000 / Noon",
            lastUpdatedLabel = "نوفمبر 2026",
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "Processor", "Snapdragon 7 Gen 3", "Snapdragon 7 Gen 3", 8.6),
                SpecEntry("الرامات والتخزين", "RAM & Storage", "12 جيجا / 256 جيجا", "12GB / 256GB", 8.8),
                SpecEntry("الشاشة", "Display", "6.7 بوصة OLED 120Hz", "6.7\" OLED 120Hz", 9.0),
                SpecEntry("الكاميرا", "Camera", "50MP + 50MP Telephoto 2.5x", "50MP + 50MP 2.5x", 9.1),
                SpecEntry("البطارية والشحن", "Battery", "5200 مللي أمبير Silicon-Carbon • 100W", "5200mAh • 100W", 9.5)
            ),
            prosAr = listOf("بطارية سيليكون كربون 5200 مع شحن 100 واط", "كاميرا بورتريه Harcourt احترافية"),
            consAr = listOf("لا يوجد معيار رسمي قوي لمقاومة الماء"),
            storeOffers = listOf(
                StoreOffer("Dream 2000", 20900.0, 50.0, "متوفر", "ضمان الوكيل", "14 يوم", "https://www.dream2000.com")
            ),
            priceHistory = listOf(PricePoint("أكتوبر", 22000.0), PricePoint("نوفمبر", 20900.0))
        ),
        Product(
            id = "phone_vivo_tecno_moto",
            nameAr = "فيفو V30 5G (256 جيجا / 12 رام)",
            nameEn = "Vivo V30 5G (256GB / 12GB)",
            brand = "Vivo",
            categoryId = "phones",
            subCategory = "Vivo",
            condition = ProductCondition.NEW,
            currentPriceEgp = 19400.0,
            rating = 4.6,
            reviewCount = 0,
            viewCount = 6200,
            salesRank = 9,
            releaseYear = "2024",
            warranty = "ضمان فيفو مصر",
            availability = "متوفر",
            priceStatus = PriceStatus.NEEDS_REVIEW,
            priceSource = "تحقق من المتاجر المعتمدة",
            lastUpdatedLabel = "أكتوبر 2026",
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "Processor", "Snapdragon 7 Gen 3", "Snapdragon 7 Gen 3", 8.6),
                SpecEntry("الرامات والتخزين", "RAM & Storage", "12 جيجا / 256 جيجا", "12GB / 256GB", 8.8),
                SpecEntry("الكاميرا", "Camera", "50MP Aura Light + 50MP", "50MP Aura Light", 8.7),
                SpecEntry("البطارية والشحن", "Battery", "5000 مللي أمبير • 80 واط", "5000mAh • 80W", 9.1)
            ),
            prosAr = listOf("إضاءة Aura Light مميزة للتصوير الليلي", "نحيف جداً وخفيف"),
            consAr = listOf("سماعة أحادية ليست ستيريو"),
            storeOffers = listOf(
                StoreOffer("Noon Egypt", 19400.0, 0.0, "مراجعة التوفر", "ضمان محلي", "15 يوم", "https://www.noon.com/egypt-en")
            ),
            priceHistory = listOf(PricePoint("أكتوبر", 19400.0))
        ),
        Product(
            id = "phone_tecno_camon_30",
            nameAr = "تكنو كامون 30 (256 جيجا / 8 رام)",
            nameEn = "Tecno Camon 30 (256GB / 8GB)",
            brand = "Tecno",
            categoryId = "phones",
            subCategory = "Tecno",
            condition = ProductCondition.NEW,
            currentPriceEgp = 9850.0,
            previousPriceEgp = 10500.0,
            rating = 4.4,
            reviewCount = 0,
            viewCount = 5800,
            salesRank = 10,
            releaseYear = "2024",
            warranty = "ضمان كارل كير",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Amazon.eg",
            lastUpdatedLabel = "نوفمبر 2026",
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "Processor", "Helio G99 Ultimate", "Helio G99 Ultimate", 7.6),
                SpecEntry("الشاشة", "Display", "6.78 بوصة AMOLED 120Hz", "6.78\" AMOLED 120Hz", 8.5),
                SpecEntry("البطارية والشحن", "Battery", "5000 مللي أمبير • شحن 70 واط", "5000mAh • 70W", 9.0)
            ),
            prosAr = listOf("شحن سريع 70 واط تحت 10 آلاف جنيه", "سيلفي 50 ميجابكسل"),
            consAr = listOf("الواجهة تحتاج بعض الضبط للإشعارات"),
            storeOffers = listOf(
                StoreOffer("Amazon Egypt", 9850.0, 0.0, "متوفر", "ضمان محلي", "14 يوم", "https://www.amazon.eg")
            ),
            priceHistory = listOf(PricePoint("أكتوبر", 10500.0), PricePoint("نوفمبر", 9850.0))
        ),
        Product(
            id = "phone_huawei_pura70",
            nameAr = "هواوي بورا 70 (256 جيجا / 12 رام)",
            nameEn = "Huawei Pura 70 (256GB / 12GB)",
            brand = "Huawei",
            categoryId = "phones",
            subCategory = "Huawei",
            condition = ProductCondition.NEW,
            currentPriceEgp = 34500.0,
            rating = 4.5,
            reviewCount = 0,
            viewCount = 4100,
            salesRank = 15,
            releaseYear = "2024",
            warranty = "ضمان هواوي مصر",
            availability = "متوفر بكمية محدودة",
            priceStatus = PriceStatus.NEEDS_REVIEW,
            priceSource = "متجر هواوي مصر المرجعي",
            lastUpdatedLabel = "نوفمبر 2026",
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "Processor", "Kirin 9000S1", "Kirin 9000S1", 8.2),
                SpecEntry("الكاميرا", "Camera", "50MP فتحة متغيرة + Periscope 5x", "50MP Variable + 5x", 9.4),
                SpecEntry("البطارية والشحن", "Battery", "4900mAh • 66W + 50W لاسلكي", "4900mAh • 66W/50W", 8.9)
            ),
            prosAr = listOf("كاميرا احترافية بفتحة عدسة متغيرة", "خامات ممتازة"),
            consAr = listOf("لا يدعم خدمات جوجل بشكل أصلي"),
            storeOffers = listOf(
                StoreOffer("Huawei Store Egypt", 34500.0, 0.0, "تحقق من التوفر", "ضمان هواوي", "14 يوم", "https://consumer.huawei.com/eg")
            ),
            priceHistory = listOf(PricePoint("نوفمبر", 34500.0))
        ),
        Product(
            id = "phone_motorola_edge50",
            nameAr = "موتورولا إيدج 50 فيوجن (256 جيجا)",
            nameEn = "Motorola Edge 50 Fusion (256GB)",
            brand = "Motorola",
            categoryId = "phones",
            subCategory = "Motorola",
            condition = ProductCondition.NEW,
            currentPriceEgp = 16500.0,
            rating = 4.5,
            reviewCount = 0,
            viewCount = 3900,
            salesRank = 16,
            releaseYear = "2024",
            warranty = "ضمان محلي",
            availability = "متوفر لدى موزعين محددين",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Amazon.eg",
            lastUpdatedLabel = "نوفمبر 2026",
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "Processor", "Snapdragon 7s Gen 2", "Snapdragon 7s Gen 2", 8.2),
                SpecEntry("الشاشة", "Display", "6.7 بوصة pOLED 144Hz", "6.7\" pOLED 144Hz", 9.1),
                SpecEntry("البطارية والشحن", "Battery", "5000 مللي أمبير • 68 واط", "5000mAh • 68W", 9.0)
            ),
            prosAr = listOf("أندرويد خام سلس جداً", "مقاومة ماء IP68 وشاشة 144Hz"),
            consAr = listOf("انتشار قطع الغيار أقل في مصر"),
            storeOffers = listOf(
                StoreOffer("Amazon Egypt", 16500.0, 0.0, "متوفر", "ضمان محلي", "14 يوم", "https://www.amazon.eg")
            ),
            priceHistory = listOf(PricePoint("نوفمبر", 16500.0))
        ),

        // --- CARS ---
        Product(
            id = "car_nissan_sunny_2025",
            nameAr = "نيسان صني 2025 (أوتوماتيك الفئة الثانية)",
            nameEn = "Nissan Sunny 2025 (A/T Base/Mid)",
            brand = "Nissan",
            categoryId = "cars",
            subCategory = "سيارات جديدة",
            condition = ProductCondition.NEW,
            currentPriceEgp = 745000.0,
            previousPriceEgp = 765000.0,
            rating = 4.4,
            reviewCount = 0,
            viewCount = 31200,
            salesRank = 1,
            releaseYear = "2025",
            warranty = "ضمان نيسان إيجيبت 3 سنوات أو 100 ألف كم",
            availability = "متوفرة لدى الوكيل والموزعين",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "تسعير الوكيل الرسمي / ContactCars",
            lastUpdatedLabel = "نوفمبر 2026",
            worthBuying = true,
            imageKey = "cat_cars",
            specs = listOf(
                SpecEntry("المحرك", "Engine", "1500 سي سي • 4 سلندر", "1500cc • 4-Cyl", 7.4),
                SpecEntry("عدد الأحصنة", "Horsepower", "108 حصان • 134 نيوتن متر", "108 HP", 7.2),
                SpecEntry("ناقل الحركة", "Transmission", "أوتوماتيك 4 سرعات", "4-Speed Automatic", 7.0),
                SpecEntry("استهلاك الوقود", "Fuel Economy", "6.9 لتر / 100 كم", "6.9 L / 100km", 8.2),
                SpecEntry("الأمان", "Safety", "2 إيرباج + ABS + EBD + BA", "2 Airbags + ABS + EBD", 7.3),
                SpecEntry("تقدير الصيانة الدورية", "Maintenance Est.", "صيانة 10 آلاف كم ~ 3,200 ج.م • قطع غيار متوفرة جداً", "10k service ~3,200 EGP", 9.5)
            ),
            prosAr = listOf("أرخص سيارة سيدان جديدة أوتوماتيك اعتمادية في مصر", "انتشار ضخم لقطع الغيار وسهولة إعادة البيع", "تكييف ممتاز وصالون خلفي واسع"),
            consAr = listOf("تجهيزات الأمان والثبات الإلكتروني ESP غير متوفرة في الفئات الأولى", "العزل الصوتي متوسط على السرعات العالية"),
            storeOffers = listOf(
                StoreOffer("نيسان إيجيبت (السعر الرسمي)", 745000.0, 0.0, "تسليم وكيل", "3 سنوات / 100 ألف كم", "وفق عقد الحجز", "https://www.nissan.com.eg", "كل المحافظات"),
                StoreOffer("ContactCars معارض معتمدة", 755000.0, 0.0, "استلام فوري", "ضمان الوكيل", "معاينة قبل الاستلام", "https://www.contactcars.com", "القاهرة والجيزة")
            ),
            priceHistory = listOf(
                PricePoint("أغسطس", 775000.0),
                PricePoint("سبتمبر", 765000.0),
                PricePoint("نوفمبر", 745000.0)
            )
        ),
        Product(
            id = "car_mg5_2025",
            nameAr = "إم جي 5 موديل 2025 (الفئة الكاملة Luxury)",
            nameEn = "MG 5 2025 (Luxury Trim)",
            brand = "MG",
            categoryId = "cars",
            subCategory = "سيارات جديدة",
            condition = ProductCondition.NEW,
            currentPriceEgp = 950000.0,
            previousPriceEgp = 1000000.0,
            rating = 4.6,
            reviewCount = 0,
            viewCount = 19800,
            salesRank = 2,
            releaseYear = "2025",
            warranty = "ضمان المنصور 6 سنوات أو 150 ألف كم",
            availability = "متوفرة",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "المنصور للسيارات / Hatla2ee",
            lastUpdatedLabel = "نوفمبر 2026",
            featuredDeal = true,
            worthBuying = true,
            imageKey = "cat_cars",
            specs = listOf(
                SpecEntry("المحرك", "Engine", "1500 سي سي", "1500cc", 7.8),
                SpecEntry("عدد الأحصنة", "Horsepower", "120 حصان • 150 نيوتن متر", "120 HP", 7.9),
                SpecEntry("ناقل الحركة", "Transmission", "CVT أوتوماتيك", "CVT Automatic", 7.8),
                SpecEntry("استهلاك الوقود", "Fuel Economy", "5.8 لتر / 100 كم", "5.8 L / 100km", 8.8),
                SpecEntry("الأمان", "Safety", "6 إيرباج + ESP + كاميرا 360", "6 Airbags + ESP + 360 Cam", 9.0),
                SpecEntry("تقدير الصيانة الدورية", "Maintenance Est.", "صيانة 10 آلاف كم ~ 4,800 ج.م", "10k service ~4,800 EGP", 8.1)
            ),
            prosAr = listOf("تجهيزات أمان كاملة 6 إيرباج وكاميرا 360 درجة", "استهلاك بنزين اقتصادي جداً", "فتحة سقف وكراسي جلد كهرباء"),
            consAr = listOf("ناقل CVT يحتاج التزام بمواعيد الصيانة", "تسارع هادئ عند التحميل الكامل"),
            storeOffers = listOf(
                StoreOffer("المنصور للسيارات (الوكيل)", 950000.0, 0.0, "متوفر", "6 سنوات / 150 ألف كم", "وفق سياسة الوكيل", "https://www.hatla2ee.com"),
                StoreOffer("ContactCars موزعين", 965000.0, 0.0, "استلام فوري", "ضمان الوكيل", "معاينة", "https://www.contactcars.com")
            ),
            priceHistory = listOf(
                PricePoint("سبتمبر", 1000000.0),
                PricePoint("أكتوبر", 980000.0),
                PricePoint("نوفمبر", 950000.0)
            )
        ),
        Product(
            id = "car_elantra_cn7_used",
            nameAr = "هيونداي إلنترا CN7 موديل 2022 (مستعملة بحالة ممتازة)",
            nameEn = "Hyundai Elantra CN7 2022 (Used)",
            brand = "Hyundai",
            categoryId = "cars",
            subCategory = "سيارات مستعملة",
            condition = ProductCondition.USED,
            currentPriceEgp = 1090000.0,
            previousPriceEgp = 1150000.0,
            rating = 4.7,
            reviewCount = 0,
            viewCount = 15400,
            salesRank = 3,
            releaseYear = "2022",
            warranty = "فحص مركز معتمد مطلوب قبل الشراء",
            availability = "متوسط سوق المستعمل في مصر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "متوسط سوق المستعمل - Hatla2ee / ContactCars",
            lastUpdatedLabel = "نوفمبر 2026",
            imageKey = "cat_cars",
            specs = listOf(
                SpecEntry("المحرك", "Engine", "1600 سي سي", "1600cc", 8.4),
                SpecEntry("عدد الأحصنة", "Horsepower", "127.5 حصان", "127.5 HP", 8.3),
                SpecEntry("ناقل الحركة", "Transmission", "أوتوماتيك 6 سرعات تقليدي", "6-Speed AT", 9.0),
                SpecEntry("استهلاك الوقود", "Fuel Economy", "6.6 لتر / 100 كم", "6.6 L / 100km", 8.3),
                SpecEntry("تقدير الصيانة الدورية", "Maintenance Est.", "صيانة 10 آلاف كم ~ 4,500 ج.م • قطع غيار غبور منتشرة", "10k service ~4,500 EGP", 8.7)
            ),
            prosAr = listOf("ناقل حركة أوتوماتيك 6 سرعات اعتمادي جداً", "تصميم عصري وقيمة إعادة بيع قوية"),
            consAr = listOf("تحتاج فحص فابريكا شامل قبل التفاوض", "خلوص أرضي منخفض قليلاً مع المطبات"),
            storeOffers = listOf(
                StoreOffer("Hatla2ee سوق المستعمل", 1090000.0, 0.0, "متوسط السوق", "فحص فني مستقل", "شراء مباشر", "https://eg.hatla2ee.com"),
                StoreOffer("Dubizzle Egypt سيارات", 1120000.0, 0.0, "متوسط السوق", "فحص فني", "تفاوض مباشر", "https://www.dubizzle.com.eg")
            ),
            priceHistory = listOf(PricePoint("سبتمبر", 1150000.0), PricePoint("نوفمبر", 1090000.0))
        ),

        // --- MOTORCYCLES & SCOOTERS ---
        Product(
            id = "moto_sym_symphony_sr200",
            nameAr = "سكوتر SYM سيمفوني SR 200 حقن إلكتروني",
            nameEn = "SYM Symphony SR 200 EFI Scooter",
            brand = "SYM",
            categoryId = "mobility",
            subCategory = "سكوترات مدينة",
            condition = ProductCondition.NEW,
            currentPriceEgp = 94500.0,
            previousPriceEgp = 98000.0,
            rating = 4.7,
            reviewCount = 0,
            viewCount = 8700,
            salesRank = 1,
            releaseYear = "2025",
            warranty = "ضمان الوكيل في مصر",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "موزعي SYM المعتمدين في مصر",
            lastUpdatedLabel = "نوفمبر 2026",
            worthBuying = true,
            imageKey = "cat_cars",
            specs = listOf(
                SpecEntry("سعة المحرك", "Engine CC", "169 سي سي EFI", "169cc EFI", 8.5),
                SpecEntry("استهلاك البنزين", "Fuel Consumption", "2.8 لتر / 100 كم", "2.8 L / 100km", 9.0),
                SpecEntry("السرعة القصوى", "Top Speed", "110 كم/ساعة", "110 km/h", 8.2),
                SpecEntry("قطع الغيار", "Spare Parts", "متوفرة بكثرة في القاهرة والمحافظات", "Widely available", 9.2)
            ),
            prosAr = listOf("عجلات كبيرة 16 بوصة مناسبة لشوارع مصر", "اقتصادي جداً في البنزين (حقن إلكتروني)"),
            consAr = listOf("مساحة التخزين تحت الكرسي متوسطة"),
            storeOffers = listOf(
                StoreOffer("موزعي SYM مصر", 94500.0, 500.0, "متوفر", "ضمان الوكيل", "وفق المعرض", "https://www.dubizzle.com.eg")
            ),
            priceHistory = listOf(PricePoint("سبتمبر", 98000.0), PricePoint("نوفمبر", 94500.0))
        ),

        // --- ELECTRONICS ---
        Product(
            id = "elec_lenovo_ideapad_slim3",
            nameAr = "لابتوب لينوفو IdeaPad Slim 3 (Core i5-13420H / 16GB / 512GB)",
            nameEn = "Lenovo IdeaPad Slim 3 (i5-13420H / 16GB / 512GB)",
            brand = "Lenovo",
            categoryId = "electronics",
            subCategory = "لابتوبات",
            condition = ProductCondition.NEW,
            currentPriceEgp = 24999.0,
            previousPriceEgp = 27500.0,
            rating = 4.6,
            reviewCount = 0,
            viewCount = 11400,
            salesRank = 1,
            releaseYear = "2024",
            warranty = "ضمان لينوفو مصر سنتان",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "2B Egypt / Amazon.eg",
            lastUpdatedLabel = "نوفمبر 2026",
            featuredDeal = true,
            worthBuying = true,
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "CPU", "Intel Core i5-13420H (8 Cores)", "Core i5-13420H", 8.7),
                SpecEntry("الرامات والتخزين", "RAM & SSD", "16 جيجا DDR5 / 512GB NVMe", "16GB DDR5 / 512GB SSD", 8.8),
                SpecEntry("الشاشة", "Display", "15.6 بوصة FHD", "15.6\" FHD", 7.8),
                SpecEntry("الاستخدام الأنسب", "Best For", "الدراسة والبرمجة والأعمال", "Study & Coding", 9.0)
            ),
            prosAr = listOf("معالج جيل 13 فئة H قوي جداً للدراسة والبرمجة", "رام 16 جيجا سريعة وسعر ممتاز"),
            consAr = listOf("ألوان الشاشة TN/IPS قياسية وليست للتصميم الاحترافي"),
            storeOffers = listOf(
                StoreOffer("2B Egypt", 24999.0, 60.0, "متوفر", "سنتان ضمان", "14 يوم", "https://www.2b.com.eg"),
                StoreOffer("Amazon Egypt", 25490.0, 0.0, "متوفر", "ضمان محلي", "14 يوم", "https://www.amazon.eg")
            ),
            priceHistory = listOf(PricePoint("سبتمبر", 27500.0), PricePoint("أكتوبر", 26200.0), PricePoint("نوفمبر", 24999.0))
        ),
        Product(
            id = "elec_macbook_air_m3",
            nameAr = "أبل ماك بوك إير M3 (شاشة 13.6 / 16 جيجا / 256 جيجا)",
            nameEn = "Apple MacBook Air M3 13.6\" (16GB / 256GB)",
            brand = "Apple",
            categoryId = "electronics",
            subCategory = "لابتوبات",
            condition = ProductCondition.NEW,
            currentPriceEgp = 56900.0,
            previousPriceEgp = 61000.0,
            rating = 4.9,
            reviewCount = 0,
            viewCount = 9800,
            salesRank = 2,
            releaseYear = "2024",
            warranty = "ضمان أبل الرسمي",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Amazon.eg / Tradeline",
            lastUpdatedLabel = "نوفمبر 2026",
            worthBuying = true,
            imageKey = "cat_tech",
            specs = listOf(
                SpecEntry("المعالج", "CPU", "Apple M3 (8-Core CPU / 8-Core GPU)", "Apple M3", 9.6),
                SpecEntry("الرامات والتخزين", "RAM & SSD", "16 جيجا موحدة / 256GB SSD", "16GB / 256GB", 8.8),
                SpecEntry("الشاشة", "Display", "13.6 بوصة Liquid Retina", "13.6\" Liquid Retina", 9.5),
                SpecEntry("البطارية", "Battery", "حتى 18 ساعة عمل", "Up to 18 hours", 9.8)
            ),
            prosAr = listOf("بطارية تدوم يومين عمل تقريباً", "هدوء تام بدون مراوح وأداء فائق"),
            consAr = listOf("سعر مرتفع ومساحة 256GB تحتاج تخزين خارجي للمشاريع الكبيرة"),
            storeOffers = listOf(
                StoreOffer("Amazon Egypt", 56900.0, 0.0, "متوفر", "ضمان دولي/محلي", "14 يوم", "https://www.amazon.eg")
            ),
            priceHistory = listOf(PricePoint("أكتوبر", 61000.0), PricePoint("نوفمبر", 56900.0))
        ),

        // --- FURNITURE & HOME ---
        Product(
            id = "home_lg_oled_55",
            nameAr = "تلفزيون إل جي 55 بوصة 4K ذكي NanoCell / UHD",
            nameEn = "LG 55-inch 4K Smart TV (UT80)",
            brand = "LG",
            categoryId = "home",
            subCategory = "أجهزة منزلية",
            condition = ProductCondition.NEW,
            currentPriceEgp = 25999.0,
            previousPriceEgp = 28500.0,
            rating = 4.6,
            reviewCount = 0,
            viewCount = 10500,
            salesRank = 1,
            releaseYear = "2024",
            warranty = "ضمان إل جي مصر سنتان",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "B.TECH / Carrefour Egypt",
            lastUpdatedLabel = "نوفمبر 2026",
            featuredDeal = true,
            worthBuying = true,
            imageKey = "cat_home",
            specs = listOf(
                SpecEntry("المقاس والدقة", "Size & Res", "55 بوصة 4K UHD", "55\" 4K UHD", 8.8),
                SpecEntry("النظام الذكي", "Smart OS", "webOS + ريموت ماجيك", "webOS + Magic Remote", 9.1),
                SpecEntry("الصوت والمنافذ", "Ports", "3x HDMI + 2x USB + Wi-Fi", "3x HDMI + 2x USB", 8.5)
            ),
            prosAr = listOf("نظام webOS سريع والريموت الماجيك سهل الاستخدام", "ضمان وصيانة إل جي المنتشرة في مصر"),
            consAr = listOf("معدل التحديث 60Hz فقط وليس 120Hz للألعاب"),
            storeOffers = listOf(
                StoreOffer("Carrefour Egypt", 25999.0, 150.0, "متوفر", "ضمان إل جي", "14 يوم", "https://www.carrefouregypt.com"),
                StoreOffer("B.TECH", 26499.0, 150.0, "متوفر + تقسيط", "ضمان إل جي", "14 يوم", "https://btech.com")
            ),
            priceHistory = listOf(PricePoint("أكتوبر", 28500.0), PricePoint("نوفمبر", 25999.0))
        ),
        Product(
            id = "home_bedroom_damietta",
            nameAr = "غرفة نوم مودرن كاملة خشب زان (سرير + دولاب + 2 كومود + تسريحة)",
            nameEn = "Modern Solid Beech Bedroom Set (Damietta)",
            brand = "Homzmart",
            categoryId = "home",
            subCategory = "غرف نوم",
            condition = ProductCondition.NEW,
            currentPriceEgp = 44500.0,
            previousPriceEgp = 49000.0,
            rating = 4.5,
            reviewCount = 0,
            viewCount = 6700,
            salesRank = 3,
            releaseYear = "2025",
            warranty = "ضمان المصنع ضد عيوب الصناعة 24 شهر",
            availability = "متوفرة بالطلب (7-14 يوم)",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Homzmart Egypt",
            lastUpdatedLabel = "نوفمبر 2026",
            imageKey = "cat_home",
            specs = listOf(
                SpecEntry("الخامة الأساسية", "Material", "خشب زان أحمر + كونتر جود وود", "Beech Wood + Counter", 8.8),
                SpecEntry("المقاسات", "Dimensions", "سرير 160×200 سم • دولاب 240 سم", "Bed 160x200 • Wardrobe 240cm", 8.5),
                SpecEntry("الدهان", "Finish", "دوكو فرن مطفي", "Matte Oven Duco", 8.6)
            ),
            prosAr = listOf("تصنيع دمياطي بخامات كونتر وزان متينة", "سعر شامل التوصيل والتركيب في القاهرة الكبرى"),
            consAr = listOf("مدة التصنيع تستغرق من أسبوع لأسبوعين"),
            storeOffers = listOf(
                StoreOffer("Homzmart Egypt", 44500.0, 450.0, "تصنيع حسب الطلب", "ضمان سنتين", "استرجاع عند وجود عيب", "https://homzmart.com")
            ),
            priceHistory = listOf(PricePoint("أكتوبر", 49000.0), PricePoint("نوفمبر", 44500.0))
        ),

        // --- SUPERMARKET & GROCERIES (With Fair Unit Price EGP/Kg or EGP/L!) ---
        Product(
            id = "food_rice_eldoha_5kg",
            nameAr = "أرز مصري الضحى فاخر (شكارة 5 كيلو)",
            nameEn = "El Doha Egyptian Rice (5 KG Bag)",
            brand = "الضحى",
            categoryId = "supermarket",
            subCategory = "أرز ومكرونة",
            condition = ProductCondition.NEW,
            currentPriceEgp = 185.0,
            previousPriceEgp = 198.0,
            unitSize = "5 كجم",
            unitPriceEgp = 37.0,
            rating = 4.8,
            reviewCount = 0,
            viewCount = 16500,
            salesRank = 1,
            releaseYear = "2026",
            warranty = "صلاحية سارية",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Carrefour Egypt / Kazyon",
            lastUpdatedLabel = "نوفمبر 2026",
            worthBuying = true,
            imageKey = "cat_home",
            specs = listOf(
                SpecEntry("الوزن الصافي", "Net Weight", "5 كيلوجرام", "5 KG", 9.0),
                SpecEntry("سعر الوحدة العادل", "Unit Price", "37.00 جنيه / كيلو", "37.00 EGP / KG", 9.2),
                SpecEntry("نسبة الكسر", "Quality", "درجة أولى منقى إلكترونياً", "Grade A", 9.0)
            ),
            prosAr = listOf("العبوة 5 كجم توفر ~4 جنيه في الكيلو مقارنة بعبوة 1 كجم", "نظيف ولا يحتاج تنقية"),
            consAr = listOf("أغلى قليلاً من الأرز السائب"),
            storeOffers = listOf(
                StoreOffer("Carrefour Egypt", 185.0, 25.0, "متوفر", "منتج غذائي", "استبدال حسب الفاتورة", "https://www.carrefouregypt.com"),
                StoreOffer("Amazon Egypt", 192.0, 0.0, "متوفر", "منتج غذائي", "غير قابل للاسترجاع بعد الفتح", "https://www.amazon.eg")
            ),
            priceHistory = listOf(PricePoint("أكتوبر", 198.0), PricePoint("نوفمبر", 185.0))
        ),
        Product(
            id = "food_oil_afia_2200ml",
            nameAr = "زيت ذرة عافية نقي (عبوة 2.2 لتر)",
            nameEn = "Afia Pure Corn Oil (2.2 Liters)",
            brand = "عافية",
            categoryId = "supermarket",
            subCategory = "سكر وزيت",
            condition = ProductCondition.NEW,
            currentPriceEgp = 235.0,
            previousPriceEgp = 250.0,
            unitSize = "2.2 لتر",
            unitPriceEgp = 106.8,
            rating = 4.7,
            reviewCount = 0,
            viewCount = 12400,
            salesRank = 2,
            releaseYear = "2026",
            warranty = "صلاحية سارية",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Carrefour Egypt",
            lastUpdatedLabel = "نوفمبر 2026",
            featuredDeal = true,
            imageKey = "cat_home",
            specs = listOf(
                SpecEntry("الحجم", "Volume", "2.2 لتر", "2.2 L", 9.0),
                SpecEntry("سعر اللتر العادل", "Price per Liter", "106.80 جنيه / لتر", "106.80 EGP / L", 8.8)
            ),
            prosAr = listOf("حجم اقتصادي للعائلة بسعر لتر أقل من الزجاجة الصغيرة"),
            consAr = listOf("سعر زيت الذرة أعلى من الخليط"),
            storeOffers = listOf(
                StoreOffer("Carrefour Egypt", 235.0, 25.0, "متوفر", "غذائي", "وفق السياسة", "https://www.carrefouregypt.com")
            ),
            priceHistory = listOf(PricePoint("أكتوبر", 250.0), PricePoint("نوفمبر", 235.0))
        ),

        // --- FASHION, HEALTH, TOOLS, SERVICES ---
        Product(
            id = "fashion_nike_rev7",
            nameAr = "حذاء جري نايك ريفولوشن 7 رجالي",
            nameEn = "Nike Revolution 7 Running Shoes",
            brand = "Nike",
            categoryId = "fashion",
            subCategory = "أحذية",
            condition = ProductCondition.NEW,
            currentPriceEgp = 3499.0,
            previousPriceEgp = 3950.0,
            rating = 4.6,
            reviewCount = 0,
            viewCount = 5400,
            salesRank = 4,
            releaseYear = "2025",
            warranty = "ضمان الأصالة من الوكيل",
            availability = "متوفر بمقاسات متعددة",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Amazon.eg / Noon Egypt",
            lastUpdatedLabel = "نوفمبر 2026",
            imageKey = "cat_home",
            specs = listOf(
                SpecEntry("الخامة", "Material", "نسيج شبكي جيد التهوية + نعل فوم مريح", "Mesh + Foam Sole", 8.6)
            ),
            prosAr = listOf("خفيف الوزن ومناسب للمشي اليومي والجري"),
            consAr = listOf("بعض المقاسات تنفد سريعاً في العروض"),
            storeOffers = listOf(
                StoreOffer("Amazon Egypt", 3499.0, 0.0, "متوفر", "أصلي", "14 يوم", "https://www.amazon.eg")
            ),
            priceHistory = listOf(PricePoint("أكتوبر", 3950.0), PricePoint("نوفمبر", 3499.0))
        ),
        Product(
            id = "health_omron_m3",
            nameAr = "جهاز قياس ضغط الدم أومرون M3 كومفورت",
            nameEn = "Omron M3 Comfort Blood Pressure Monitor",
            brand = "Omron",
            categoryId = "health",
            subCategory = "أجهزة طبية منزلية",
            condition = ProductCondition.NEW,
            currentPriceEgp = 3150.0,
            rating = 4.9,
            reviewCount = 0,
            viewCount = 6100,
            salesRank = 2,
            releaseYear = "2025",
            warranty = "ضمان الوكيل الطبي 3 سنوات",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Amazon.eg / صيدليات كبرى",
            lastUpdatedLabel = "نوفمبر 2026",
            worthBuying = true,
            imageKey = "cat_home",
            specs = listOf(
                SpecEntry("الدقة", "Accuracy", "سوار Intelli Wrap لقياس دقيق 360 درجة", "Intelli Wrap Cuff", 9.6),
                SpecEntry("الذاكرة", "Memory", "60 قراءة لمستخدمين اثنين", "2x60 Readings", 9.0)
            ),
            prosAr = listOf("أدق جهاز ضغط منزلي معتمد طبياً في مصر", "سهل الاستخدام لكبار السن"),
            consAr = listOf("أغلى من الأجهزة التجارية غير المعتمدة"),
            storeOffers = listOf(
                StoreOffer("Amazon Egypt", 3150.0, 0.0, "متوفر", "ضمان الوكيل", "14 يوم", "https://www.amazon.eg")
            ),
            priceHistory = listOf(PricePoint("نوفمبر", 3150.0))
        ),
        Product(
            id = "tools_bosch_gsb13re",
            nameAr = "شنيور دقاق بوش GSB 13 RE بقدرة 600 واط",
            nameEn = "Bosch GSB 13 RE Impact Drill 600W",
            brand = "Bosch",
            categoryId = "tools",
            subCategory = "العدد الكهربائية",
            condition = ProductCondition.NEW,
            currentPriceEgp = 3650.0,
            previousPriceEgp = 3990.0,
            rating = 4.8,
            reviewCount = 0,
            viewCount = 4300,
            salesRank = 1,
            releaseYear = "2025",
            warranty = "ضمان بوش مصر الرسمي سنة",
            availability = "متوفر",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "Amazon.eg / B.TECH",
            lastUpdatedLabel = "نوفمبر 2026",
            worthBuying = true,
            imageKey = "cat_cars",
            specs = listOf(
                SpecEntry("القدرة", "Power", "600 واط", "600W", 9.0),
                SpecEntry("الظرف", "Chuck", "13 مم معدن", "13mm Keyed/Keyless", 8.8)
            ),
            prosAr = listOf("اعتمادية عالية في الخرسانة والخشب والمعادن", "صيانة وقطع غيار متوفرة"),
            consAr = listOf("لا يأتي بحقيبة بنط في النسخة القياسية"),
            storeOffers = listOf(
                StoreOffer("Amazon Egypt", 3650.0, 0.0, "متوفر", "ضمان بوش", "14 يوم", "https://www.amazon.eg")
            ),
            priceHistory = listOf(PricePoint("نوفمبر", 3650.0))
        ),
        Product(
            id = "service_we_space_super",
            nameAr = "اشتراك الإنترنت المنزلي WE Space Super 140GB",
            nameEn = "WE Space Super 140GB Home Internet",
            brand = "WE",
            categoryId = "services",
            subCategory = "إنترنت منزلي",
            condition = ProductCondition.NEW,
            currentPriceEgp = 239.4, // 210 + 14% VAT
            rating = 4.3,
            reviewCount = 0,
            viewCount = 19500,
            salesRank = 1,
            releaseYear = "2026",
            warranty = "خدمة شهرية رسمية",
            availability = "متاحة بجميع السنترالات",
            priceStatus = PriceStatus.UPDATED,
            priceSource = "الموقع الرسمي te.eg (شامل 14% ضريبة)",
            lastUpdatedLabel = "نوفمبر 2026",
            worthBuying = true,
            imageKey = "hero",
            specs = listOf(
                SpecEntry("السرعة", "Speed", "حتى 30 ميجابت/ثانية", "Up to 30 Mbps", 8.0),
                SpecEntry("السعة", "Quota", "140 جيجابايت", "140 GB", 7.8),
                SpecEntry("السعر شامل الضريبة", "Price incl. VAT", "239.40 جنيه (210 + 14% ضريبة)", "239.40 EGP incl. VAT", 8.5)
            ),
            prosAr = listOf("أوسع تغطية أرضي VDSL في مصر", "استقرار جيد مع راوتر VDSL"),
            consAr = listOf("تقل السرعة إلى 256kbps بعد انتهاء الجيجابايت"),
            storeOffers = listOf(
                StoreOffer("المصرية للاتصالات WE (شامل الضريبة)", 239.4, 0.0, "متاح", "عقد خدمة", "شهري", "https://te.eg")
            ),
            priceHistory = listOf(PricePoint("نوفمبر", 239.4))
        )
    )
}
