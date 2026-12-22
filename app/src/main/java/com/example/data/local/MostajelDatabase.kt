package com.example.data.local

import android.content.Context
import android.os.Build
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.withTransaction
import com.example.ui.model.ProviderApplicationUi
import com.example.ui.model.ProviderStatus
import com.example.ui.model.ServiceCategoryUi
import java.util.concurrent.atomic.AtomicInteger

@Database(
  entities = [
    ServiceCategoryEntity::class,
    ProviderApplicationEntity::class,
    DisputeEntity::class,
    AuditLogEntity::class,
    PlatformSettingsEntity::class,
    WalletAccountEntity::class,
    WalletTxEntity::class,
    UserAccountEntity::class,
    OrderRatingEntity::class,
    EscrowHoldEntity::class,
  ],
  version = 6,
  exportSchema = false,
)
abstract class MostajelDatabase : RoomDatabase() {
  abstract fun serviceDao(): ServiceDao
  abstract fun providerDao(): ProviderDao
  abstract fun disputeDao(): DisputeDao
  abstract fun auditLogDao(): AuditLogDao
  abstract fun platformSettingsDao(): PlatformSettingsDao
  abstract fun walletDao(): WalletDao
  abstract fun userAccountDao(): UserAccountDao
  abstract fun ratingDao(): RatingDao
  abstract fun escrowHoldDao(): EscrowHoldDao

  suspend fun seedIfEmpty() {
    withTransaction {
      if (serviceDao().count() == 0) {
        serviceDao().insertAll(defaultServices())
      }
      if (providerDao().count() == 0) {
        providerDao().insertAll(defaultProviders())
      }
      if (disputeDao().count() == 0) {
        disputeDao().insertAll(defaultDisputes())
      }
      if (auditLogDao().count() == 0) {
        auditLogDao().insertAll(defaultAuditLogs())
      }
      if (platformSettingsDao().getOnce() == null) {
        platformSettingsDao().upsert(
          PlatformSettingsEntity(
            id = 1,
            commissionPct = 15,
            slaLateCreditPct = 10,
            dispatchWaveSeconds = 60,
            vatPct = 15,
          ),
        )
      }
      if (walletDao().getAccountOnce() == null) {
        walletDao().upsertAccount(
          WalletAccountEntity(
            id = 1,
            balanceSar = 65.0,
            escrowHeldSar = 230.0,
            providerAvailableSar = 1_190.0,
            totalReleasedSar = 1_400.0,
            totalRefundedSar = 45.0,
          ),
        )
      }
      if (walletDao().countTransactions() == 0) {
        walletDao().insertTransactions(defaultWalletTxs())
      }
      if (escrowHoldDao().count() == 0) {
        escrowHoldDao().insertAll(defaultEscrowHolds())
      }
      if (userAccountDao().count() == 0) {
        userAccountDao().insertAll(defaultAccounts())
      }
    }
  }

  companion object {
    @Volatile
    private var INSTANCE: MostajelDatabase? = null
    @Volatile
    private var instanceAppHash: Int = 0
    private val testGeneration = AtomicInteger(0)

    fun resetForTests() {
      testGeneration.incrementAndGet()
      INSTANCE = null
      instanceAppHash = 0
    }

    fun getInstance(context: Context): MostajelDatabase {
      val appCtx = context.applicationContext
      val appHash = System.identityHashCode(appCtx) xor testGeneration.get()
      val current = INSTANCE
      if (current != null && instanceAppHash == appHash) {
        return current
      }
      return synchronized(this) {
        val doubleChecked = INSTANCE
        if (doubleChecked != null && instanceAppHash == appHash) {
          doubleChecked
        } else {
          val isRobolectric = Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
          val dbName = if (isRobolectric) "mostajel_phase3_test_${appHash}.db" else "mostajel_phase3.db"
          Room.databaseBuilder(
            appCtx,
            MostajelDatabase::class.java,
            dbName,
          )
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()
            .also {
              INSTANCE = it
              instanceAppHash = appHash
            }
        }
      }
    }

    private fun defaultServices(): List<ServiceCategoryEntity> = listOf(
      ServiceCategoryUi("1", "plumbing", "السباكة", "Plumbing", 85, 0, 14, 15, isActive = true),
      ServiceCategoryUi("2", "electricity", "الكهرباء", "Electricity", 95, 0, 12, 15, isActive = true),
      ServiceCategoryUi("3", "towing", "سطحة سيارات", "Car Towing", 140, 6, 16, 12, isActive = true, requiresDropoff = true, requiresPhotos = true),
      ServiceCategoryUi("4", "ac", "تكييف وتبريد", "AC & Cooling", 110, 0, 16, 15, isActive = true),
      ServiceCategoryUi("5", "carpentry", "النجارة", "Carpentry", 100, 0, 18, 15, isActive = true),
      ServiceCategoryUi("6", "cleaning", "تنظيف سريع", "Express Cleaning", 120, 0, 20, 15, isActive = true),
      ServiceCategoryUi("8", "maintenance", "صيانة عامة", "General Maintenance", 90, 0, 15, 15, isActive = true),
      ServiceCategoryUi("9", "painting", "دهان وديكور", "Painting & Decor", 150, 0, 25, 15, isActive = true),
      ServiceCategoryUi("10", "appliances", "صيانة الأجهزة", "Appliance Repair", 120, 0, 20, 15, isActive = true),
      ServiceCategoryUi("11", "solar_heater", "سخانات ومضخات", "Heaters & Pumps", 115, 0, 18, 15, isActive = true),
      ServiceCategoryUi("12", "pest_control", "مكافحة حشرات", "Pest Control", 130, 0, 22, 15, isActive = true),
      ServiceCategoryUi("13", "sanitization", "تعقيم وتنظيف كنب", "Deep Sanitization", 145, 0, 25, 15, isActive = true),
      ServiceCategoryUi("14", "roadside", "بطارية وإطارات", "Battery & Tire", 95, 0, 12, 12, isActive = true),
      ServiceCategoryUi("15", "car_wash", "غسيل سيارات متنقل", "Mobile Car Wash", 65, 0, 15, 15, isActive = true),
      ServiceCategoryUi("16", "locksmith", "أقفال ومفاتيح", "Locksmith & Keys", 110, 0, 12, 15, isActive = true),
      ServiceCategoryUi("17", "cctv_smart", "كاميرات وبيت ذكي", "CCTV & Smart Home", 165, 0, 22, 15, isActive = true),
      ServiceCategoryUi("18", "moving", "نقل وتركيب أثاث", "Moving & Assembly", 180, 0, 28, 15, isActive = true),
      ServiceCategoryUi("19", "gardening", "تنسيق حدائق", "Landscaping", 135, 0, 25, 15, isActive = true),
      ServiceCategoryUi("7", "laundry", "غسيل وكوي", "Laundry", 55, 0, 35, 12, isActive = false, requiresLaundryBag = true),
    ).mapIndexed { index, ui -> ServiceCategoryEntity.fromUi(ui, sortOrder = index + 1) }

    private fun defaultProviders(): List<ProviderApplicationEntity> {
      val baseTime = 1_733_800_000_000L
      return listOf(
        ProviderApplicationUi("p3", "فهد السبيعي", "Fahad Al-Subaie", "فرد", "Individual", "سباكة، صيانة", "Plumbing, Maintenance", listOf("plumbing", "maintenance"), distanceKm = 1.2, estimatedArrivalMins = 8, basePriceSar = 85, isOnline = true, docsCount = 4, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7215, lng = 46.6835, districtAr = "حي السليمانية، الرياض", districtEn = "Al Sulaimaniyah, Riyadh"),
        ProviderApplicationUi("p5", "شركة نبع السباكة", "Nabaa Plumbing Co.", "شركة", "Company", "سباكة", "Plumbing", listOf("plumbing"), distanceKm = 1.4, estimatedArrivalMins = 9, basePriceSar = 95, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7040, lng = 46.6660, districtAr = "حي العليا، الرياض", districtEn = "Al Olaya, Riyadh"),
        ProviderApplicationUi("p6", "ماجد الشهري", "Majed Al-Shehri", "فرد", "Individual", "سباكة", "Plumbing", listOf("plumbing"), distanceKm = 3.1, estimatedArrivalMins = 12, basePriceSar = 80, isOnline = true, docsCount = 4, rating = 4.7, status = ProviderStatus.APPROVED, lat = 24.7380, lng = 46.6610, districtAr = "حي الورود، الرياض", districtEn = "Al Wurud, Riyadh"),
        ProviderApplicationUi("p12", "فريق النخبة للسباكة", "Elite Plumbing Squad", "شركة", "Company", "سباكة، تكييف", "Plumbing, AC", listOf("plumbing", "ac"), distanceKm = 5.2, estimatedArrivalMins = 17, basePriceSar = 92, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7560, lng = 46.6980, districtAr = "حي المروج، الرياض", districtEn = "Al Murooj, Riyadh"),
        ProviderApplicationUi("p7", "أحمد القحطاني", "Ahmed Al-Qahtani", "فرد", "Individual", "كهرباء", "Electricity", listOf("electricity"), distanceKm = 1.0, estimatedArrivalMins = 7, basePriceSar = 95, isOnline = true, docsCount = 4, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7198, lng = 46.6685, districtAr = "حي العليا، الرياض", districtEn = "Al Olaya, Riyadh"),
        ProviderApplicationUi("p8", "مؤسسة وميض للطاقة", "Wameed Power Est.", "شركة", "Company", "كهرباء", "Electricity", listOf("electricity"), distanceKm = 4.6, estimatedArrivalMins = 16, basePriceSar = 105, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7495, lng = 46.6520, districtAr = "حي النخيل، الرياض", districtEn = "Al Nakheel, Riyadh"),
        ProviderApplicationUi("p11", "مؤسسة الرعد للكهرباء", "Al-Raad Electrical Co.", "شركة", "Company", "كهرباء", "Electricity", listOf("electricity"), distanceKm = 7.3, estimatedArrivalMins = 22, basePriceSar = 88, isOnline = true, docsCount = 5, rating = 4.7, status = ProviderStatus.APPROVED, lat = 24.7720, lng = 46.6420, districtAr = "حي الصحافة، الرياض", districtEn = "Al Sahafah, Riyadh"),
        ProviderApplicationUi("p13", "سطحة طريق الملك فهد", "King Fahd Express Towing", "فرد", "Individual", "سطحة سيارات", "Car Towing", listOf("towing"), distanceKm = 0.9, estimatedArrivalMins = 7, basePriceSar = 148, isOnline = true, docsCount = 4, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7060, lng = 46.6790, districtAr = "طريق الملك فهد، الرياض", districtEn = "King Fahd Rd, Riyadh"),
        ProviderApplicationUi("p9", "شركة البرق للسطحات", "Al-Barq Towing Fleet", "شركة", "Company", "سطحة سيارات", "Car Towing", listOf("towing"), distanceKm = 2.1, estimatedArrivalMins = 10, basePriceSar = 140, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7285, lng = 46.6880, districtAr = "حي الورود، الرياض", districtEn = "Al Wurud, Riyadh"),
        ProviderApplicationUi("p10", "سالم المطيري — سطحة", "Salem Al-Mutairi Towing", "فرد", "Individual", "سطحة سيارات", "Car Towing", listOf("towing"), distanceKm = 5.9, estimatedArrivalMins = 19, basePriceSar = 135, isOnline = true, docsCount = 4, rating = 4.6, status = ProviderStatus.APPROVED, lat = 24.7610, lng = 46.6490, districtAr = "حي العقيق — كافد، الرياض", districtEn = "Al Aqiq — KAFD, Riyadh"),
        ProviderApplicationUi("p14", "خبراء التبريد — الرياض", "Riyadh Cooling Experts", "شركة", "Company", "تكييف، أجهزة منزلية", "AC & Cooling, Appliances", listOf("ac", "appliances"), distanceKm = 1.4, estimatedArrivalMins = 9, basePriceSar = 108, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7160, lng = 46.6620, districtAr = "حي العليا، الرياض", districtEn = "Al Olaya, Riyadh"),
        ProviderApplicationUi("p15", "بدر الحربي — فني تكييف", "Badr Al-Harbi AC Tech", "فرد", "Individual", "تكييف، صيانة عامة", "AC, Maintenance", listOf("ac", "maintenance"), distanceKm = 2.6, estimatedArrivalMins = 12, basePriceSar = 100, isOnline = true, docsCount = 4, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7320, lng = 46.6910, districtAr = "حي السليمانية، الرياض", districtEn = "Al Sulaimaniyah, Riyadh"),
        ProviderApplicationUi("p16", "الماهر للنجارة والأثاث", "Al-Maher Carpentry Studio", "شركة", "Company", "نجارة، نقل أثاث", "Carpentry, Moving", listOf("carpentry", "moving"), distanceKm = 2.1, estimatedArrivalMins = 11, basePriceSar = 100, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7240, lng = 46.6580, districtAr = "حي النخيل، الرياض", districtEn = "Al Nakheel, Riyadh"),
        ProviderApplicationUi("p17", "تركي الشمري — نجار ومفاتيح", "Turki Al-Shammari Wood & Keys", "فرد", "Individual", "نجارة، أقفال", "Carpentry, Locksmith", listOf("carpentry", "locksmith"), distanceKm = 1.6, estimatedArrivalMins = 9, basePriceSar = 95, isOnline = true, docsCount = 4, rating = 4.7, status = ProviderStatus.APPROVED, lat = 24.7010, lng = 46.6820, districtAr = "جنوب العليا، الرياض", districtEn = "South Olaya, Riyadh"),
        ProviderApplicationUi("p18", "نسيم النظافة والتعقيم", "Naseem Clean & Sanitize", "شركة", "Company", "تنظيف، تعقيم كنب", "Cleaning, Sanitization", listOf("cleaning", "sanitization"), distanceKm = 1.5, estimatedArrivalMins = 10, basePriceSar = 118, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7260, lng = 46.6710, districtAr = "حي الورود، الرياض", districtEn = "Al Wurud, Riyadh"),
        ProviderApplicationUi("p19", "رعاية المنزل السريعة", "Quick Home Care Team", "شركة", "Company", "تنظيف، مكافحة حشرات، تعقيم", "Cleaning, Pest Control, Sanitization", listOf("cleaning", "pest_control", "sanitization"), distanceKm = 3.7, estimatedArrivalMins = 14, basePriceSar = 125, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7420, lng = 46.6940, districtAr = "حي المروج، الرياض", districtEn = "Al Murooj, Riyadh"),
        ProviderApplicationUi("p20", "لمسة لون للدهانات", "Color Touch Painting", "شركة", "Company", "دهان وديكور، صيانة", "Painting, Maintenance", listOf("painting", "maintenance"), distanceKm = 2.0, estimatedArrivalMins = 11, basePriceSar = 145, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7110, lng = 46.6950, districtAr = "حي السليمانية، الرياض", districtEn = "Al Sulaimaniyah, Riyadh"),
        ProviderApplicationUi("p21", "خالد الغامدي — دهان وديكور", "Khaled Al-Ghamdi Decor", "فرد", "Individual", "دهان، نجارة", "Painting, Carpentry", listOf("painting", "carpentry"), distanceKm = 2.4, estimatedArrivalMins = 12, basePriceSar = 138, isOnline = true, docsCount = 4, rating = 4.7, status = ProviderStatus.APPROVED, lat = 24.7350, lng = 46.6780, districtAr = "حي الملك عبدالله، الرياض", districtEn = "King Abdullah Dist., Riyadh"),
        ProviderApplicationUi("p22", "إتقان لصيانة الأجهزة", "Itqan Appliance Care", "شركة", "Company", "أجهزة منزلية، سخانات", "Appliances, Heaters", listOf("appliances", "solar_heater"), distanceKm = 2.2, estimatedArrivalMins = 11, basePriceSar = 115, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7080, lng = 46.6540, districtAr = "حي الرحمانية، الرياض", districtEn = "Al Rahmaniyah, Riyadh"),
        ProviderApplicationUi("p23", "عمر الزهراني — سخانات", "Omar Al-Zahrani Heaters", "فرد", "Individual", "سخانات، سباكة", "Heaters, Plumbing", listOf("solar_heater", "plumbing"), distanceKm = 2.1, estimatedArrivalMins = 11, basePriceSar = 108, isOnline = true, docsCount = 4, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7295, lng = 46.6640, districtAr = "حي المحمدية، الرياض", districtEn = "Al Mohammadiyyah, Riyadh"),
        ProviderApplicationUi("p24", "درع الوقاية للحشرات", "Shield Pest Control Co.", "شركة", "Company", "مكافحة حشرات، تعقيم", "Pest Control, Sanitization", listOf("pest_control", "sanitization"), distanceKm = 3.6, estimatedArrivalMins = 14, basePriceSar = 128, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7460, lng = 46.6720, districtAr = "حي المروج، الرياض", districtEn = "Al Murooj, Riyadh"),
        ProviderApplicationUi("p25", "إنقاذ الطريق السريع", "Swift Road Battery & Tire", "فرد", "Individual", "بطارية وإطارات، غسيل متنقل", "Battery & Tire, Car Wash", listOf("roadside", "car_wash"), distanceKm = 1.5, estimatedArrivalMins = 9, basePriceSar = 90, isOnline = true, docsCount = 4, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7185, lng = 46.6890, districtAr = "شرق العليا، الرياض", districtEn = "East Olaya, Riyadh"),
        ProviderApplicationUi("p26", "بريق للغسيل والطريق", "Bariq Mobile Wash & Rescue", "شركة", "Company", "غسيل سيارات، بطارية وإطارات", "Car Wash, Battery & Tire", listOf("car_wash", "roadside"), distanceKm = 1.3, estimatedArrivalMins = 8, basePriceSar = 65, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7025, lng = 46.6715, districtAr = "طريق الملك فهد، الرياض", districtEn = "King Fahd Rd, Riyadh"),
        ProviderApplicationUi("p27", "مفتاح الأمان للأقفال", "SafeKey Locksmith Pro", "فرد", "Individual", "أقفال ومفاتيح، كاميرات", "Locksmith, CCTV", listOf("locksmith", "cctv_smart"), distanceKm = 0.9, estimatedArrivalMins = 7, basePriceSar = 105, isOnline = true, docsCount = 4, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7220, lng = 46.6745, districtAr = "وسط العليا، الرياض", districtEn = "Central Olaya, Riyadh"),
        ProviderApplicationUi("p28", "سما للأنظمة الذكية", "Sama Smart CCTV & Tech", "شركة", "Company", "كاميرات وبيت ذكي، كهرباء", "CCTV & Smart Home, Electricity", listOf("cctv_smart", "electricity"), distanceKm = 3.4, estimatedArrivalMins = 13, basePriceSar = 160, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.APPROVED, lat = 24.7390, lng = 46.6570, districtAr = "حي النخيل، الرياض", districtEn = "Al Nakheel, Riyadh"),
        ProviderApplicationUi("p29", "واحة للنقل والحدائق", "Waha Movers & Gardens", "شركة", "Company", "نقل أثاث، تنسيق حدائق، نجارة", "Moving, Landscaping, Carpentry", listOf("moving", "gardening", "carpentry"), distanceKm = 2.6, estimatedArrivalMins = 12, basePriceSar = 140, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7145, lng = 46.6495, districtAr = "حي الرائد، الرياض", districtEn = "Al Raed, Riyadh"),
        ProviderApplicationUi("p30", "أزهار نجد للحدائق", "Najd Flora Landscaping", "فرد", "Individual", "تنسيق حدائق، تنظيف", "Landscaping, Cleaning", listOf("gardening", "cleaning"), distanceKm = 3.9, estimatedArrivalMins = 15, basePriceSar = 130, isOnline = true, docsCount = 4, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.7480, lng = 46.6840, districtAr = "حي الياسمين، الرياض", districtEn = "Al Yasmin, Riyadh"),
        ProviderApplicationUi("p31", "البركة للصيانة الشاملة", "Al-Barakah All-Round Tech", "شركة", "Company", "صيانة عامة، أجهزة، دهان", "Maintenance, Appliances, Painting", listOf("maintenance", "appliances", "painting"), distanceKm = 2.0, estimatedArrivalMins = 10, basePriceSar = 88, isOnline = true, docsCount = 5, rating = 4.8, status = ProviderStatus.APPROVED, lat = 24.6990, lng = 46.6630, districtAr = "حي المعذر، الرياض", districtEn = "Al Mathar, Riyadh"),
        ProviderApplicationUi("p1", "مؤسسة روائع الصيانة", "Rawaie Maintenance Est.", "شركة", "Company", "سباكة، كهرباء", "Plumbing, Electricity", listOf("plumbing", "electricity"), distanceKm = 2.2, estimatedArrivalMins = 11, basePriceSar = 90, isOnline = true, docsCount = 5, rating = 4.9, status = ProviderStatus.UNDER_REVIEW, lat = 24.7310, lng = 46.6850, districtAr = "حي السليمانية، الرياض", districtEn = "Al Sulaimaniyah, Riyadh"),
        ProviderApplicationUi("p2", "سعد الدوسري", "Saad Al-Dosari", "فرد", "Individual", "سطحة سيارات", "Car Towing", listOf("towing"), distanceKm = 2.4, estimatedArrivalMins = 11, basePriceSar = 140, isOnline = true, docsCount = 4, rating = 4.7, status = ProviderStatus.NEEDS_INFO, note = "يرجى إرفاق صورة سارية لرخصة السير", lat = 24.6960, lng = 46.6880, districtAr = "حي المعذر، الرياض", districtEn = "Al Mathar, Riyadh"),
        ProviderApplicationUi("p4", "نواف العنزي", "Nawaf Al-Anazi", "فرد", "Individual", "كهرباء", "Electricity", listOf("electricity"), distanceKm = 3.2, estimatedArrivalMins = 13, basePriceSar = 95, isOnline = false, docsCount = 3, rating = 3.8, status = ProviderStatus.SUSPENDED, lat = 24.7410, lng = 46.6820, districtAr = "حي المرسلات، الرياض", districtEn = "Al Mursalat, Riyadh"),
      ).mapIndexed { index, ui -> ProviderApplicationEntity.fromUi(ui, updatedAtMillis = baseTime + index) }
    }

    private fun defaultDisputes(): List<DisputeEntity> = listOf(
      DisputeEntity("d1", "MSJ-9399", "سلطان الحربي", "شركة السرعة للسطحات", "اختلاف في رسوم المسافة الإضافية", "Disagreement on extra towing distance fee", 45, false),
      DisputeEntity("d2", "MSJ-9312", "نورة الشهري", "فني التوصيل السريع", "تأخر استبدال قاطع الكهرباء", "Delay in breaker replacement", 30, true),
    )

    private fun defaultAuditLogs(): List<AuditLogEntity> {
      val now = System.currentTimeMillis()
      return listOf(
        AuditLogEntity("a1", "سارة (Admin)", "SUPER_ADMIN", "اعتماد مقدم الخدمة فهد السبيعي", "Approved provider Fahad Al-Subaie", "اليوم ٠٩:٣٠ ص", now - 10_000L),
        AuditLogEntity("a2", "فيصل (Ops)", "OPS_REVIEWER", "طلب استكمال رخصة السير لـ سعد الدوسري", "Requested vehicle license from Saad Al-Dosari", "اليوم ٠٩:١٠ ص", now - 20_000L),
        AuditLogEntity("a3", "سارة (Admin)", "FINANCE", "تحديث نسبة ضمان التأخير إلى ١٠٪", "Set SLA late arrival credit to 10%", "أمس ٠٥:٤٥ م", now - 30_000L),
      )
    }

    private fun defaultWalletTxs(): List<WalletTxEntity> {
      val now = System.currentTimeMillis()
      return listOf(
        WalletTxEntity(
          id = "tx_esc_9418",
          titleAr = "حجز ضمان مالي (Escrow) — طلب #MSJ-9418",
          titleEn = "Escrow Hold — Order #MSJ-9418",
          amountSar = "-230",
          isCredit = false,
          dateLabel = "اليوم ١١:٠٥ ص",
          createdAtMillis = now - 5_000L,
          txCategory = "ESCROW_HOLD",
          gateway = "MADA",
          gatewayRef = "MDA-9418F2A1",
          orderCode = "MSJ-9418",
          escrowStatus = "HELD",
        ),
        WalletTxEntity(
          id = "tx1",
          titleAr = "تعويض تأخير ١٠٪ — طلب #MSJ-9410",
          titleEn = "10% Late SLA Credit — #MSJ-9410",
          amountSar = "+21",
          isCredit = true,
          dateLabel = "اليوم ١٠:١٥ ص",
          createdAtMillis = now - 10_000L,
          txCategory = "SLA_CREDIT",
          gateway = "WALLET",
          gatewayRef = "SLA-9410C8B2",
          orderCode = "MSJ-9410",
        ),
        WalletTxEntity(
          id = "tx2",
          titleAr = "شحن رصيد عبر مدى",
          titleEn = "Mada Wallet Top-up",
          amountSar = "+100",
          isCredit = true,
          dateLabel = "أمس ٠٨:٤٠ م",
          createdAtMillis = now - 20_000L,
          txCategory = "TOPUP",
          gateway = "MADA",
          gatewayRef = "MDA-7F4C21E0",
        ),
        WalletTxEntity(
          id = "tx3",
          titleAr = "إفراج ضمان مالي لمزود الخدمة — #MSJ-9388",
          titleEn = "Escrow Released to Provider — #MSJ-9388",
          amountSar = "-56",
          isCredit = false,
          dateLabel = "٨ ديسمبر",
          createdAtMillis = now - 30_000L,
          txCategory = "ESCROW_RELEASE",
          gateway = "APPLE_PAY",
          gatewayRef = "APL-9388D910",
          orderCode = "MSJ-9388",
          escrowStatus = "RELEASED",
        ),
      )
    }

    private fun defaultEscrowHolds(): List<EscrowHoldEntity> {
      val now = System.currentTimeMillis()
      return listOf(
        EscrowHoldEntity(
          id = "esc_9418",
          orderCode = "MSJ-9418",
          serviceNameAr = "تكييف وتبريد",
          serviceNameEn = "AC & Cooling",
          providerName = "خبراء التبريد — الرياض",
          amountSar = 230.0,
          platformFeeSar = 34.5,
          providerNetSar = 195.5,
          paymentMethod = "MADA",
          gatewayRef = "MDA-9418F2A1",
          status = "HELD",
          createdAtMillis = now - 5_000L,
          updatedAtMillis = now - 5_000L,
        ),
        EscrowHoldEntity(
          id = "esc_9388",
          orderCode = "MSJ-9388",
          serviceNameAr = "السباكة",
          serviceNameEn = "Plumbing",
          providerName = "فهد السبيعي",
          amountSar = 180.0,
          platformFeeSar = 27.0,
          providerNetSar = 153.0,
          paymentMethod = "APPLE_PAY",
          gatewayRef = "APL-9388D910",
          status = "RELEASED",
          createdAtMillis = now - 86_400_000L,
          updatedAtMillis = now - 43_200_000L,
          settledAtMillis = now - 43_200_000L,
        ),
      )
    }

    private fun defaultAccounts(): List<UserAccountEntity> {
      val now = System.currentTimeMillis()
      return listOf(
        UserAccountEntity(
          id = "acc_client_default",
          accountType = AccountType.CLIENT.name,
          fullName = "خالد العتيبي",
          phoneE164 = "+966551234567",
          email = "khaled@mostajel.sa",
          city = "Riyadh",
          isOtpVerified = true,
          canBookOrders = true,
          canAcceptJobs = false,
          providerApprovalStatus = "NONE",
          linkedProviderId = null,
          authorizationNotes = "حساب عميل موثق وجاهز للطلب والدفع",
          sessionFingerprint = "msj_cl_96655123",
          isActiveSession = true,
          createdAtMillis = now - 60_000L,
          updatedAtMillis = now - 5_000L,
        ),
        UserAccountEntity(
          id = "acc_provider_default",
          accountType = AccountType.PROVIDER.name,
          fullName = "فهد السبيعي",
          phoneE164 = "+966509876543",
          email = "fahad.tech@mostajel.sa",
          city = "Riyadh",
          isOtpVerified = true,
          canBookOrders = false,
          canAcceptJobs = true,
          providerApprovalStatus = ProviderStatus.APPROVED.name,
          linkedProviderId = "p3",
          authorizationNotes = "معتمد من الإدارة لاستقبال الطلبات",
          sessionFingerprint = "msj_pr_96650987",
          isActiveSession = false,
          createdAtMillis = now - 120_000L,
          updatedAtMillis = now - 10_000L,
        ),
      )
    }
  }
}
