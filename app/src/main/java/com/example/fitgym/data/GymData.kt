package com.example.fitgym.data

import com.example.fitgym.R
import com.example.fitgym.util.targetRepsOf

object GymData {

    const val DEFAULT_PLAN_ID = "ppl"
    const val ALL_MUSCLES = "all"

    val plans = listOf(
        Plan(
            id = "full",
            nameAr = "جسم كامل",
            nameEn = "Full Body",
            daysPerWeek = 3,
            level = "مبتدئ",
            description = "كل عضلات الجسم في جلسة واحدة، ٣ أيام في الأسبوع. الأنسب للبداية وبناء قاعدة قوة.",
            split = "صدر · ظهر · رجل · كتف · ذراع",
            days = listOf(
                PlanDay("اليوم ١", "جسم كامل أ", listOf(1, 20, 7, 9, 11, 13)),
                PlanDay("اليوم ٢", "جسم كامل ب", listOf(2, 5, 8, 31, 12, 14)),
                PlanDay("اليوم ٣", "جسم كامل ج", listOf(18, 6, 26, 10, 37, 43))
            )
        ),
        Plan(
            id = "ppl",
            nameAr = "بوش بول ليج",
            nameEn = "Push Pull Legs",
            daysPerWeek = 6,
            level = "متوسط",
            description = "دفع وسحب ورجلين، كل عضلة مرتين أسبوعيًا. الخطة المختارة افتراضيًا في تمرين اليوم.",
            split = "دفع · سحب · رجل — يتكرر مرتين",
            days = listOf(
                PlanDay("يوم الدفع", "صدر وكتف وترايسبس", listOf(1, 2, 3, 9, 10, 12)),
                PlanDay("يوم السحب", "ظهر وكتف خلفي وبايسبس", listOf(6, 5, 4, 33, 11, 38)),
                PlanDay("يوم الرجل", "رجل وكور", listOf(7, 8, 26, 28, 29, 13))
            )
        ),
        Plan(
            id = "arnold",
            nameAr = "أرنولد سبليت",
            nameEn = "Arnold Split",
            daysPerWeek = 6,
            level = "متقدم",
            description = "نظام أرنولد الشهير: صدر وظهر معًا، وكتف وذراع معًا، ورجل لوحدها.",
            split = "صدر+ظهر · كتف+ذراع · رجل",
            days = listOf(
                PlanDay("صدر + ظهر", "صدر وظهر", listOf(1, 18, 6, 5, 17, 20)),
                PlanDay("كتف + ذراع", "كتف وبايسبس وترايسبس", listOf(31, 9, 10, 11, 40, 38)),
                PlanDay("يوم الرجل", "رجل وكور", listOf(7, 25, 8, 27, 29, 43))
            )
        ),
        Plan(
            id = "bro",
            nameAr = "كل عضلة يوم",
            nameEn = "Bro Split",
            daysPerWeek = 5,
            level = "متوسط",
            description = "يوم كامل لكل عضلة، تركيز وحجم تدريبي عالي لكل جلسة.",
            split = "صدر · ظهر · كتف · ذراع · رجل",
            days = listOf(
                PlanDay("يوم الصدر", "صدر", listOf(1, 18, 2, 17, 19)),
                PlanDay("يوم الظهر", "ظهر", listOf(6, 22, 5, 20, 4)),
                PlanDay("يوم الكتف", "كتف", listOf(31, 9, 10, 33, 35)),
                PlanDay("يوم الذراع", "بايسبس وترايسبس", listOf(11, 37, 38, 40, 12)),
                PlanDay("يوم الرجل", "رجل", listOf(7, 8, 26, 27, 28, 29))
            )
        ),
        Plan(
            id = "ul",
            nameAr = "علوي / سفلي",
            nameEn = "Upper Lower",
            daysPerWeek = 4,
            level = "مبتدئ +",
            description = "يوم للجزء العلوي ويوم للسفلي، توازن ممتاز بين التكرار والراحة.",
            split = "علوي · سفلي · علوي · سفلي",
            days = listOf(
                PlanDay("علوي ١", "صدر وظهر وكتف وذراع", listOf(1, 5, 9, 11, 12)),
                PlanDay("سفلي ١", "رجل وكور", listOf(7, 26, 8, 28, 29, 13)),
                PlanDay("علوي ٢", "صدر وظهر وكتف وذراع", listOf(2, 20, 31, 37, 40)),
                PlanDay("سفلي ٢", "رجل وكور", listOf(30, 25, 27, 28, 29, 43))
            )
        )
    )

    val muscles = listOf(
        Muscle(id = "chest", name = "صدر", note = "ضغط وتفتيح", icon = R.drawable.ic_muscle_chest),
        Muscle(id = "back", name = "ظهر", note = "سحب وتجديف", icon = R.drawable.ic_muscle_back),
        Muscle(id = "legs", name = "رجل", note = "سكوات وضغط", icon = R.drawable.ic_muscle_legs),
        Muscle(id = "shoulders", name = "كتف", note = "ضغط ورفرفة", icon = R.drawable.ic_muscle_shoulders),
        Muscle(id = "arms", name = "ذراع", note = "بايسبس وترايسبس", icon = R.drawable.ic_muscle_arms),
        Muscle(id = "core", name = "كور", note = "بطن وثبات", icon = R.drawable.ic_muscle_core)
    )

    val exercises = listOf(
        Exercise(
            id = 1, name = "ضغط بار مستوي", nameEn = "Barbell Bench Press", muscleId = "chest",
            setCount = 3, reps = "10-12", equipment = "بار", level = "مبتدئ", featured = true,
            steps = listOf(
                "نام على البنش ومسك البار أوسع من كتفك بشوية",
                "نزّل البار ببطء لحد نص صدرك وكوعك بزاوية ٤٥ درجة",
                "ادفع لفوق بقوة وانت بتطلع نفَسَك",
                "كرر ومتقفلش كوعك على الآخر"
            ),
            mistakes = listOf("رفع ضهرك عن البنش", "نزول البار على رقبتك", "سرعة زيادة في النزول"),
            tip = "خليك دايمًا معاك زميل يراقبك (Spotter) في الأوزان التقيلة."
        ),
        Exercise(
            id = 2, name = "ضغط دمبل مائل", nameEn = "Incline Dumbbell Press", muscleId = "chest",
            setCount = 3, reps = "10-12", equipment = "دمبل", level = "مبتدئ", featured = true,
            steps = listOf(
                "ظبط البنش على زاوية ٣٠ درجة",
                "ارفع الدمبل لفوق مستوى صدرك العلوي",
                "نزّل ببطء لحد ما تحس بتمدّد في الصدر العلوي",
                "ادفع لفوق واعصر صدرك"
            ),
            mistakes = listOf("زاوية بنش عالية زيادة فتروح للكتف", "خبط الدمبلين في بعض فوق"),
            tip = "ابدأ بوزن خفيف لحد ما تثبّت الحركة."
        ),
        Exercise(
            id = 3, name = "تفتيح صدر", nameEn = "Chest Fly", muscleId = "chest",
            setCount = 3, reps = "12-15", equipment = "دمبل / كابل", level = "مبتدئ", featured = false,
            steps = listOf(
                "نام على البنش وارفع الدمبل فوق صدرك",
                "افتح دراعك لتحت بقوس واسع وكوعك مثني شوية",
                "ارجع لفوق واعصر صدرك في الآخر",
                "حافظ على نفس ثنية الكوع طول الحركة"
            ),
            mistakes = listOf("ثني الكوع زيادة فتتحول لضغط", "نزول أعمق من مستوى الكتف"),
            tip = "الوزن الخفيف بأداء صح أحسن من تقيل بأداء غلط."
        ),
        Exercise(
            id = 4, name = "سحب أرضي", nameEn = "Seated Cable Row", muscleId = "back",
            setCount = 3, reps = "12-15", equipment = "كابل", level = "مبتدئ", featured = true,
            steps = listOf(
                "اقعد وضهرك مفرود ومسك مقبض الكابل",
                "اسحب لحد بطنك وكوعك ورا جسمك",
                "اعصر لوحين كتفك مع بعض ثانية",
                "ارجع ببطء لحد التمدّد الكامل"
            ),
            mistakes = listOf("تمايل الجسم قدام وورا", "سحب بالذراع بدل الضهر"),
            tip = "تخيّل إنك بتسحب بكوعك مش بإيدك."
        ),
        Exercise(
            id = 5, name = "تجديف بار", nameEn = "Barbell Row", muscleId = "back",
            setCount = 3, reps = "10-12", equipment = "بار", level = "متوسط", featured = false,
            steps = listOf(
                "انحني لقدام بزاوية ٤٥ وضهرك مفرود",
                "اسحب البار لحد أسفل بطنك",
                "اعصر ضهرك فوق ثانية",
                "نزّل البار ببطء"
            ),
            mistakes = listOf("تقويس الضهر", "الوقوف أثناء السحب"),
            tip = "لو ضهرك السفلي تعب، خفّف الوزن فورًا."
        ),
        Exercise(
            id = 6, name = "عقلة", nameEn = "Pull-Up", muscleId = "back",
            setCount = 3, reps = "أكبر عدد", equipment = "وزن الجسم", level = "متقدم", featured = false,
            steps = listOf(
                "اتعلّق في البار بمسكة أوسع من الكتف",
                "اسحب جسمك لحد ما دقنك تعدّي البار",
                "نزّل ببطء لحد فرد الدراع",
                "حافظ على جسمك ثابت من غير مرجحة"
            ),
            mistakes = listOf("المرجحة بالرجل", "نزول نص المسافة بس"),
            tip = "لو لسه صعبة، ابدأ بمساعدة أستك مقاومة."
        ),
        Exercise(
            id = 7, name = "سكوات", nameEn = "Barbell Squat", muscleId = "legs",
            setCount = 4, reps = "8-10", equipment = "بار", level = "متوسط", featured = true,
            steps = listOf(
                "حط البار على ضهرك العلوي مش رقبتك",
                "انزل وركك لتحت ورا كأنك بتقعد على كرسي",
                "انزل لحد ما فخدك يوازي الأرض",
                "اطلع وادفع من كعبك"
            ),
            mistakes = listOf("ركبك تدخل لجوه", "كعبك يترفع عن الأرض", "تقويس الضهر"),
            tip = "اتعلّم الحركة بوزن الجسم الأول قبل البار."
        ),
        Exercise(
            id = 8, name = "ضغط رجل", nameEn = "Leg Press", muscleId = "legs",
            setCount = 3, reps = "12-15", equipment = "جهاز", level = "مبتدئ", featured = false,
            steps = listOf(
                "اقعد وحط رجلك على المنصة بعرض الكتف",
                "نزّل الوزن لحد ما ركبك تبقى ٩٠ درجة",
                "ادفع لفوق من غير ما تقفل ركبك",
                "كرر بإيقاع ثابت"
            ),
            mistakes = listOf("قفل الركبة على الآخر فوق", "نزول عميق يرفع وركك عن الكرسي"),
            tip = "متقفلش ركبك أبدًا تحت وزن تقيل."
        ),
        Exercise(
            id = 9, name = "ضغط كتف دمبل", nameEn = "Dumbbell Shoulder Press", muscleId = "shoulders",
            setCount = 3, reps = "10-12", equipment = "دمبل", level = "مبتدئ", featured = false,
            steps = listOf(
                "اقعد وضهرك مسنود والدمبل عند مستوى كتفك",
                "ادفع لفوق لحد ما دراعك يتفرد تقريبًا",
                "نزّل ببطء لحد مستوى ودنك",
                "كرر وجسمك ثابت"
            ),
            mistakes = listOf("تقويس الضهر السفلي", "استخدام دفع الرجل"),
            tip = "شدّ بطنك طول الحركة لحماية ضهرك."
        ),
        Exercise(
            id = 10, name = "رفرفة جانبي", nameEn = "Lateral Raise", muscleId = "shoulders",
            setCount = 3, reps = "12-15", equipment = "دمبل", level = "مبتدئ", featured = false,
            steps = listOf(
                "قف والدمبل جنب جسمك",
                "ارفع دراعك للجنب لحد مستوى الكتف",
                "نزّل ببطء وانت متحكم",
                "خلي كوعك مثني ثنية بسيطة"
            ),
            mistakes = listOf("رفع أعلى من الكتف", "مرجحة الجسم"),
            tip = "الحركة دي وزنها خفيف دايمًا، الأداء أهم."
        ),
        Exercise(
            id = 11, name = "بايسبس بار", nameEn = "Barbell Curl", muscleId = "arms",
            setCount = 3, reps = "10-12", equipment = "بار", level = "مبتدئ", featured = false,
            steps = listOf(
                "قف ومسك البار بعرض الكتف",
                "ارفع البار بثني الكوع بس",
                "اعصر البايسبس فوق ثانية",
                "نزّل ببطء لحد الفرد الكامل"
            ),
            mistakes = listOf("مرجحة الجسم والضهر", "تحريك الكوع لقدام"),
            tip = "ثبّت كوعك جنب جسمك طول الحركة."
        ),
        Exercise(
            id = 12, name = "ترايسبس بالكابل", nameEn = "Cable Triceps Pushdown", muscleId = "arms",
            setCount = 3, reps = "12-15", equipment = "كابل", level = "مبتدئ", featured = true,
            steps = listOf(
                "قف قدام الكابل ومسك الحبل",
                "ادفع لتحت بثني وفرد الكوع بس",
                "افتح الحبل في الآخر واعصر الترايسبس",
                "ارجع ببطء لحد ٩٠ درجة"
            ),
            mistakes = listOf("تحريك الكوع من مكانه", "انحناء الجسم لقدام زيادة"),
            tip = "خلي كتفك ثابت ومتحركش غير ساعدك."
        ),
        Exercise(
            id = 13, name = "البلانك", nameEn = "Plank", muscleId = "core",
            setCount = 3, reps = "45 ثانية", equipment = "وزن الجسم", level = "مبتدئ", featured = true,
            steps = listOf(
                "اتسند على سواعدك وصوابع رجلك",
                "خلي جسمك خط مستقيم من راسك لكعبك",
                "شدّ بطنك ومؤخرتك طول الوقت",
                "اتنفس طبيعي واثبت"
            ),
            mistakes = listOf("رفع الورك لفوق", "نزول الضهر السفلي لتحت"),
            tip = "ابدأ بـ ٢٠ ثانية وزوّد ٥ ثواني كل أسبوع."
        ),
        Exercise(
            id = 14, name = "كرانش", nameEn = "Crunch", muscleId = "core",
            setCount = 3, reps = "15-20", equipment = "وزن الجسم", level = "مبتدئ", featured = false,
            steps = listOf(
                "نام على ضهرك وركبك مثنية",
                "ارفع كتفك عن الأرض بشدّ بطنك",
                "انزل ببطء من غير ما ترتاح تحت",
                "طلّع نفَسَك وانت طالع"
            ),
            mistakes = listOf("شدّ الرقبة بالإيد", "الطلوع بالضهر كله زي الـ Sit-up"),
            tip = "حط إيدك على صدرك بدل ورا راسك."
        ),
        // ---- FitGym v2: expanded exercise library (48 exercises, 8 per muscle) ----
        Exercise(
            id = 15, name = "ضغط صدر بالجهاز", nameEn = "Machine Chest Press", muscleId = "chest",
            setCount = 3, reps = "10-12", equipment = "جهاز", level = "مبتدئ", featured = false,
            steps = listOf("ظبط الكرسي بحيث المقابض عند مستوى نص صدرك", "ادفع لقدام لحد ما دراعك يتفرد تقريبًا", "ارجع ببطء لحد ما تحس بتمدّد خفيف في صدرك"),
            mistakes = listOf("رفع الكتف ناحية الودن", "قفل الكوع بقوة في آخر الحركة"),
            tip = "الجهاز ممتاز لتعليم مسار الحركة بأمان في البداية."
        ),
        Exercise(
            id = 16, name = "ضغط دمبل مستوي", nameEn = "Dumbbell Bench Press", muscleId = "chest",
            setCount = 3, reps = "10-12", equipment = "دمبل", level = "مبتدئ", featured = false,
            steps = listOf("نام على البنش والدمبل فوق صدرك", "نزّل الدمبل جنب صدرك وكوعك بزاوية ٤٥ درجة", "ادفع لفوق واعصر صدرك من غير خبط الدمبلين"),
            mistakes = listOf("نزول أعمق من مستوى الصدر", "عدم ثبات المعصم"),
            tip = "خلي معصمك مستقيم فوق كوعك طول الحركة."
        ),
        Exercise(
            id = 17, name = "تفتيح بالكابل", nameEn = "Cable Fly", muscleId = "chest",
            setCount = 3, reps = "12-15", equipment = "كابل", level = "متوسط", featured = false,
            steps = listOf("قف بين الكابلين وخطوة صغيرة لقدام", "اجمع إيدك قدام صدرك بقوس واسع", "ارجع ببطء وحافظ على ثنية كوع ثابتة"),
            mistakes = listOf("تحويل الحركة لضغط بثني الكوع زيادة", "تقويس الضهر"),
            tip = "ركّز على عصر الصدر في آخر كل عدّة."
        ),
        Exercise(
            id = 18, name = "ضغط علوي بالبار", nameEn = "Incline Barbell Press", muscleId = "chest",
            setCount = 4, reps = "8-10", equipment = "بار", level = "متوسط", featured = true,
            steps = listOf("ظبط البنش على ٣٠ درجة ومسك البار أوسع من الكتف", "نزّل البار لأعلى صدرك بتحكم", "ادفع لفوق بقوة وانت بتطلع نفَسَك"),
            mistakes = listOf("زاوية بنش عالية فتشتغل الكتف أكتر", "نزول البار على الرقبة"),
            tip = "استخدم Spotter أو قضبان أمان في الأوزان التقيلة."
        ),
        Exercise(
            id = 19, name = "غطس على المتوازي", nameEn = "Parallel Bar Dips", muscleId = "chest",
            setCount = 3, reps = "8-12", equipment = "وزن الجسم", level = "متقدم", featured = false,
            steps = listOf("اتعلّق على المتوازي وميل جسمك لقدام شوية", "انزل لحد ما كتفك يقرب من مستوى كوعك", "ادفع لفوق واعصر صدرك"),
            mistakes = listOf("النزول العميق زيادة عن اللزوم", "المرجحة بالرجل"),
            tip = "لو حسيت بألم في الكتف وقّف وقلل العمق."
        ),
        Exercise(
            id = 20, name = "سحب علوي واسع", nameEn = "Lat Pulldown", muscleId = "back",
            setCount = 3, reps = "10-12", equipment = "كابل", level = "مبتدئ", featured = true,
            steps = listOf("اقعد وثبّت فخدك تحت الوسادة ومسك البار واسع", "اسحب البار لأعلى صدرك وكوعك لتحت", "ارجع ببطء لحد تمدّد الضهر الكامل"),
            mistakes = listOf("السحب ورا الرقبة", "الميل لورا زيادة أثناء السحب"),
            tip = "ابدأ الحركة بتنزيل لوحين الكتف لتحت."
        ),
        Exercise(
            id = 21, name = "تجديف دمبل بيد واحدة", nameEn = "One-Arm Dumbbell Row", muscleId = "back",
            setCount = 3, reps = "10-12", equipment = "دمبل", level = "مبتدئ", featured = false,
            steps = listOf("اتسند بركبة وإيد على البنش وضهرك مفرود", "اسحب الدمبل لحد وسطك وكوعك ورا جسمك", "نزّل ببطء لحد التمدّد"),
            mistakes = listOf("لف الجذع مع كل عدّة", "السحب بالذراع بس"),
            tip = "تخيّل إنك بتحط كوعك في جيبك الخلفي."
        ),
        Exercise(
            id = 22, name = "ديدليفت", nameEn = "Deadlift", muscleId = "back",
            setCount = 4, reps = "5-8", equipment = "بار", level = "متقدم", featured = true,
            steps = listOf("قف والبار فوق نص قدمك ومسكه بعرض الكتف", "شدّ ضهرك وادفع الأرض برجلك وانت رافع البار قريب من جسمك", "اقف مستقيم واعصر المؤخرة، ثم انزل بعكس الحركة"),
            mistakes = listOf("تقويس الضهر السفلي", "بعد البار عن الجسم"),
            tip = "اتعلّم الحركة بوزن خفيف أو تراب بار قبل الأوزان التقيلة."
        ),
        Exercise(
            id = 23, name = "سحب وجه بالكابل", nameEn = "Cable Face Pull", muscleId = "back",
            setCount = 3, reps = "12-15", equipment = "كابل", level = "مبتدئ", featured = false,
            steps = listOf("ظبط الكابل عند مستوى وشك ومسك الحبل", "اسحب الحبل ناحية جبهتك وكوعك عالي", "ارجع ببطء وحافظ على صدرك مفرود"),
            mistakes = listOf("استخدام وزن تقيل يبوّظ الأداء", "نزول الكوع لتحت"),
            tip = "تمرين ممتاز لصحة الكتف ووضعية الجسم."
        ),
        Exercise(
            id = 24, name = "تجديف بالجهاز", nameEn = "Machine Row", muscleId = "back",
            setCount = 3, reps = "10-12", equipment = "جهاز", level = "مبتدئ", featured = false,
            steps = listOf("اقعد وصدرك مسنود على الوسادة", "اسحب المقابض لحد وسطك واعصر لوحين الكتف", "ارجع ببطء لحد التمدّد الكامل"),
            mistakes = listOf("رفع الكتف ناحية الودن", "سرعة زيادة في الرجوع"),
            tip = "ثبّت ثانية واحدة عند العصر في كل عدّة."
        ),
        Exercise(
            id = 25, name = "طعنات بالمشي", nameEn = "Walking Lunges", muscleId = "legs",
            setCount = 3, reps = "10 لكل رجل", equipment = "دمبل", level = "متوسط", featured = true,
            steps = listOf("امسك دمبل في كل إيد وخد خطوة واسعة لقدام", "انزل لحد ما ركبتك الخلفية تقرب من الأرض", "ادفع برجلك الأمامية وكمل مشي بالرجل التانية"),
            mistakes = listOf("خطوة قصيرة تضغط على الركبة", "ميل الجذع لقدام زيادة"),
            tip = "خلي ركبتك الأمامية في اتجاه صوابع قدمك."
        ),
        Exercise(
            id = 26, name = "رفعة رومانية", nameEn = "Romanian Deadlift", muscleId = "legs",
            setCount = 3, reps = "10-12", equipment = "بار", level = "متوسط", featured = false,
            steps = listOf("امسك البار واقفًا وركبك مثنية ثنية بسيطة", "ادفع وركك لورا ونزّل البار على رجلك لحد ما تحس بتمدّد الخلفية", "اطلع بعصر المؤخرة لحد الوقوف"),
            mistakes = listOf("تقويس الضهر", "ثني الركب زيادة فتتحول لسكوات"),
            tip = "الحركة من الورك، مش من الضهر."
        ),
        Exercise(
            id = 27, name = "مد رجل بالجهاز", nameEn = "Leg Extension", muscleId = "legs",
            setCount = 3, reps = "12-15", equipment = "جهاز", level = "مبتدئ", featured = false,
            steps = listOf("اقعد وظبط الوسادة فوق كعبك", "افرد ركبك لفوق واعصر الأمامية", "نزّل ببطء من غير ما الوزن يخبط"),
            mistakes = listOf("الرفع بسرعة ومرجحة الوزن", "قفل الركبة بعنف"),
            tip = "ثبّت ثانية فوق في كل عدّة."
        ),
        Exercise(
            id = 28, name = "ثني رجل خلفي", nameEn = "Lying Leg Curl", muscleId = "legs",
            setCount = 3, reps = "12-15", equipment = "جهاز", level = "مبتدئ", featured = false,
            steps = listOf("نام على الجهاز والوسادة ورا كعبك", "اثني ركبك واسحب الوسادة ناحية المؤخرة", "ارجع ببطء لحد الفرد تقريبًا"),
            mistakes = listOf("رفع الورك عن الوسادة", "استخدام زخم الجسم"),
            tip = "خفّف الوزن لو حسيت بشد في أسفل الضهر."
        ),
        Exercise(
            id = 29, name = "رفع سمانة واقف", nameEn = "Standing Calf Raise", muscleId = "legs",
            setCount = 4, reps = "12-20", equipment = "جهاز", level = "مبتدئ", featured = false,
            steps = listOf("قف على طرف المنصة وكعبك بره", "اطلع على صوابعك لأعلى نقطة", "انزل ببطء لحد تمدّد السمانة الكامل"),
            mistakes = listOf("مدى حركة قصير", "الارتداد بسرعة تحت"),
            tip = "اثبت ثانيتين فوق وثانيتين تحت."
        ),
        Exercise(
            id = 30, name = "سكوات بلغاري", nameEn = "Bulgarian Split Squat", muscleId = "legs",
            setCount = 3, reps = "8-10 لكل رجل", equipment = "دمبل", level = "متقدم", featured = false,
            steps = listOf("حط رجلك الخلفية على بنش والأمامية قدامك", "انزل مستقيم لتحت لحد ما فخدك الأمامي يوازي الأرض", "ادفع من كعبك الأمامي واطلع"),
            mistakes = listOf("الوقوف قريب زيادة من البنش", "دخول الركبة لجوه"),
            tip = "ابدأ بوزن الجسم لحد ما تثبّت توازنك."
        ),
        Exercise(
            id = 31, name = "ضغط عسكري بالبار", nameEn = "Barbell Overhead Press", muscleId = "shoulders",
            setCount = 4, reps = "6-10", equipment = "بار", level = "متوسط", featured = true,
            steps = listOf("امسك البار عند أعلى صدرك وشدّ بطنك ومؤخرتك", "ادفع البار لفوق وعدّي راسك لورا شوية", "اقفل فوق وارجع ببطء لحد صدرك"),
            mistakes = listOf("تقويس الضهر السفلي", "دفع البار لقدام بدل لفوق"),
            tip = "لو كتفك بيوجعك، جرّب الدمبل بدل البار."
        ),
        Exercise(
            id = 32, name = "رفرفة أمامي", nameEn = "Front Raise", muscleId = "shoulders",
            setCount = 3, reps = "12-15", equipment = "دمبل", level = "مبتدئ", featured = false,
            steps = listOf("قف والدمبل قدام فخدك", "ارفع دراعك لقدام لحد مستوى الكتف", "نزّل ببطء وانت متحكم"),
            mistakes = listOf("مرجحة الجسم", "رفع أعلى من مستوى الكتف"),
            tip = "وزن خفيف وأداء نضيف يكسب دايمًا."
        ),
        Exercise(
            id = 33, name = "رفرفة خلفي", nameEn = "Rear Delt Fly", muscleId = "shoulders",
            setCount = 3, reps = "12-15", equipment = "دمبل", level = "متوسط", featured = false,
            steps = listOf("انحني لقدام بضهر مفرود والدمبل تحت صدرك", "افتح دراعك للجنب واعصر الكتف الخلفي", "نزّل ببطء وحافظ على ثنية كوع ثابتة"),
            mistakes = listOf("استخدام الترابيس برفع الكتف", "وزن تقيل زيادة"),
            tip = "تخيّل إنك بتبعد إيدك عن بعض مش بترفعها."
        ),
        Exercise(
            id = 34, name = "سحب عمودي", nameEn = "Upright Row", muscleId = "shoulders",
            setCount = 3, reps = "10-12", equipment = "كابل", level = "متوسط", featured = false,
            steps = listOf("امسك مقبض الكابل بمسكة واسعة نسبيًا", "اسحب لفوق وكوعك أعلى من إيدك لحد مستوى الصدر", "نزّل ببطء لحد الفرد"),
            mistakes = listOf("مسكة ضيقة تضغط على الكتف", "السحب أعلى من مستوى الصدر"),
            tip = "لو حسيت بقرص في الكتف، بدّله برفرفة جانبي."
        ),
        Exercise(
            id = 35, name = "شراجز بالدمبل", nameEn = "Dumbbell Shrug", muscleId = "shoulders",
            setCount = 3, reps = "12-15", equipment = "دمبل", level = "مبتدئ", featured = false,
            steps = listOf("قف والدمبل جنب جسمك ودراعك مفروودة", "ارفع كتفك ناحية ودنك على طول", "اثبت ثانية ونزّل ببطء"),
            mistakes = listOf("تدوير الكتف في دايرة", "ثني الكوع أثناء الرفع"),
            tip = "الحركة لفوق وتحت بس، من غير تدوير."
        ),
        Exercise(
            id = 36, name = "ضغط كتف بالجهاز", nameEn = "Machine Shoulder Press", muscleId = "shoulders",
            setCount = 3, reps = "10-12", equipment = "جهاز", level = "مبتدئ", featured = false,
            steps = listOf("ظبط الكرسي بحيث المقابض عند مستوى كتفك", "ادفع لفوق لحد فرد الدراع تقريبًا", "ارجع ببطء لحد مستوى الودن"),
            mistakes = listOf("قفل الكوع بعنف", "رفع الكتف ناحية الودن"),
            tip = "مناسب لبناء قوة الكتف بأمان للمبتدئين."
        ),
        Exercise(
            id = 37, name = "بايسبس دمبل بالتبادل", nameEn = "Alternating Dumbbell Curl", muscleId = "arms",
            setCount = 3, reps = "10-12", equipment = "دمبل", level = "مبتدئ", featured = true,
            steps = listOf("قف والدمبل جنب جسمك وكفك لقدام", "ارفع دراع واحدة واعصر البايسبس فوق", "نزّل ببطء وبدّل الدراع التانية"),
            mistakes = listOf("مرجحة الجسم", "تحريك الكوع لقدام"),
            tip = "ثبّت كوعك جنب جسمك طول الحركة."
        ),
        Exercise(
            id = 38, name = "بايسبس همر", nameEn = "Hammer Curl", muscleId = "arms",
            setCount = 3, reps = "10-12", equipment = "دمبل", level = "مبتدئ", featured = false,
            steps = listOf("امسك الدمبل وكفك مواجه لجسمك زي الشاكوش", "ارفع لحد كتفك من غير ما تلف معصمك", "نزّل ببطء لحد الفرد"),
            mistakes = listOf("المرجحة بالضهر", "سرعة زيادة في النزول"),
            tip = "بيستهدف البايسبس والساعد معًا."
        ),
        Exercise(
            id = 39, name = "بايسبس على البنش المائل", nameEn = "Incline Dumbbell Curl", muscleId = "arms",
            setCount = 3, reps = "10-12", equipment = "دمبل", level = "متوسط", featured = false,
            steps = listOf("اقعد على بنش مائل ودراعك نازلة ورا جسمك", "ارفع الدمبل واعصر البايسبس فوق", "نزّل ببطء لحد التمدّد الكامل"),
            mistakes = listOf("رفع الكوع لقدام في أول الحركة", "وزن تقيل يبوّظ الأداء"),
            tip = "التمدّد تحت هو سر قوة التمرين ده."
        ),
        Exercise(
            id = 40, name = "ترايسبس فرنساوي", nameEn = "Skull Crusher", muscleId = "arms",
            setCount = 3, reps = "10-12", equipment = "بار", level = "متوسط", featured = false,
            steps = listOf("نام على البنش وامسك بار EZ فوق صدرك", "اثني كوعك ونزّل البار ناحية جبهتك", "افرد دراعك واعصر الترايسبس"),
            mistakes = listOf("فتح الكوع للجنب", "تحريك الكتف أثناء الحركة"),
            tip = "ابدأ خفيف لحماية مفصل الكوع."
        ),
        Exercise(
            id = 41, name = "ترايسبس فوق الراس", nameEn = "Overhead Cable Extension", muscleId = "arms",
            setCount = 3, reps = "12-15", equipment = "كابل", level = "متوسط", featured = false,
            steps = listOf("امسك الحبل وادّي ضهرك للكابل ودراعك فوق راسك", "افرد كوعك لقدام واعصر الترايسبس", "ارجع ببطء لحد ما تحس بتمدّد خلف دراعك"),
            mistakes = listOf("تقويس الضهر السفلي", "فتح الكوع للجنب زيادة"),
            tip = "شدّ بطنك عشان ضهرك يفضل ثابت."
        ),
        Exercise(
            id = 42, name = "غطس بين بنشين", nameEn = "Bench Dips", muscleId = "arms",
            setCount = 3, reps = "10-15", equipment = "وزن الجسم", level = "مبتدئ", featured = false,
            steps = listOf("حط إيدك على طرف البنش ورجلك قدامك", "انزل بجسمك لحد ما كوعك يبقى ٩٠ درجة", "ادفع لفوق واعصر الترايسبس"),
            mistakes = listOf("النزول العميق زيادة", "بعد الجسم عن البنش"),
            tip = "قرّب رجلك لجسمك لو عايزها أسهل."
        ),
        Exercise(
            id = 43, name = "رفع رجل معلّق", nameEn = "Hanging Leg Raise", muscleId = "core",
            setCount = 3, reps = "10-15", equipment = "وزن الجسم", level = "متقدم", featured = true,
            steps = listOf("اتعلّق في بار العقلة وجسمك ثابت", "ارفع رجلك لحد ما تبقى موازية للأرض أو أعلى", "نزّل ببطء من غير مرجحة"),
            mistakes = listOf("المرجحة بالجسم", "استخدام دفع الرجل بس من غير شد البطن"),
            tip = "ابدأ بثني الركب لو الرجل المفروودة صعبة."
        ),
        Exercise(
            id = 44, name = "روسي تويست", nameEn = "Russian Twist", muscleId = "core",
            setCount = 3, reps = "20 عدّة", equipment = "وزن الجسم", level = "مبتدئ", featured = false,
            steps = listOf("اقعد وميل لورا شوية وارفع رجلك عن الأرض", "لف جذعك يمين وشمال وانت ماسك وزن خفيف أو من غير", "حافظ على صدرك مفرود طول الحركة"),
            mistakes = listOf("تقويس الضهر", "اللف بالإيد بس من غير الجذع"),
            tip = "الحركة البطيئة المتحكمة أنفع من السريعة."
        ),
        Exercise(
            id = 45, name = "بلانك جانبي", nameEn = "Side Plank", muscleId = "core",
            setCount = 3, reps = "30 ثانية لكل جنب", equipment = "وزن الجسم", level = "مبتدئ", featured = false,
            steps = listOf("اتسند على ساعد واحد وجنب جسمك على الأرض", "ارفع وركك لحد ما جسمك يبقى خط مستقيم", "اثبت واتنفس طبيعي ثم بدّل الجنب"),
            mistakes = listOf("نزول الورك لتحت", "لف الجسم لقدام"),
            tip = "حط رجلك العلوية قدامك لو التوازن صعب."
        ),
        Exercise(
            id = 46, name = "كرانش بالكابل", nameEn = "Cable Crunch", muscleId = "core",
            setCount = 3, reps = "12-15", equipment = "كابل", level = "متوسط", featured = false,
            steps = listOf("اركع قدام الكابل وامسك الحبل جنب راسك", "اثني جذعك لتحت بشدّ بطنك وكوعك ناحية فخدك", "ارجع ببطء لحد التمدّد"),
            mistakes = listOf("السحب بالإيد والذراع", "تحريك الورك قدام وورا"),
            tip = "تخيّل إنك بتقرّب ضلوعك من حوضك."
        ),
        Exercise(
            id = 47, name = "ديد بج", nameEn = "Dead Bug", muscleId = "core",
            setCount = 3, reps = "10 لكل جنب", equipment = "وزن الجسم", level = "مبتدئ", featured = false,
            steps = listOf("نام على ضهرك وارفع دراعك ورجلك لفوق", "نزّل دراع ورجل عكس بعض ببطء وانت شادد بطنك", "ارجع وبدّل الجنب التاني"),
            mistakes = listOf("رفع الضهر السفلي عن الأرض", "حبس النفس"),
            tip = "ممتاز لتعليم ثبات الكور وحماية الضهر."
        ),
        Exercise(
            id = 48, name = "عجلة البطن", nameEn = "Ab Wheel Rollout", muscleId = "core",
            setCount = 3, reps = "8-12", equipment = "عجلة بطن", level = "متقدم", featured = false,
            steps = listOf("اركع وامسك عجلة البطن قدامك", "اتحرك لقدام ببطء وانت شادد بطنك ومؤخرتك", "ارجع بشدّ البطن قبل ما ضهرك يقوّس"),
            mistakes = listOf("تقويس الضهر السفلي", "النزول أبعد من قدرتك"),
            tip = "ابدأ بمدى قصير وزوّد المسافة تدريجيًا."
        )
    )

    /** The selected day of a plan, clamped so a stale saved index stays valid. */
    fun planDay(planId: String, dayIndex: Int): PlanDay? {
        val days = planById(planId)?.days ?: return null
        // Guard the empty case: coerceIn(0, -1) would throw.
        if (days.isEmpty()) return null
        return days[dayIndex.coerceIn(0, days.lastIndex)]
    }

    /**
     * Builds today's sets from the chosen plan and day, using real library
     * exercises with their own set counts and rep ranges. Changing the plan
     * or the day therefore produces a genuinely different workout.
     */
    fun workoutSetsFor(planId: String, dayIndex: Int): List<WorkoutSet> {
        val day = planDay(planId, dayIndex) ?: return emptyList()
        var nextId = 1
        return day.exerciseIds.flatMap { exerciseId ->
            val exercise = exerciseById(exerciseId) ?: return@flatMap emptyList()
            val target = targetRepsOf(exercise)
            List(exercise.setCount.coerceAtLeast(1)) { index ->
                WorkoutSet(
                    id = nextId++,
                    exerciseId = exercise.id,
                    exerciseName = exercise.name,
                    setNumber = index + 1,
                    targetReps = target,
                    actualReps = target,
                    weight = startingWeightKg(exercise)
                )
            }
        }
    }

    /** Sensible starting load per exercise (kg); bodyweight moves start at 0. */
    fun startingWeightKg(exercise: Exercise): Float = when (exercise.id) {
        6, 13, 14, 19, 42, 43, 44, 45, 47, 48 -> 0f
        7, 22 -> 60f
        1, 5, 18, 26 -> 40f
        8 -> 80f
        20, 4, 24 -> 35f
        31 -> 30f
        2, 16, 15, 21, 25, 30 -> 16f
        9, 36, 11 -> 12f
        3, 17, 10, 32, 33, 23, 34, 37, 38, 39, 40, 41 -> 8f
        12, 46 -> 20f
        27, 28, 29 -> 30f
        35 -> 20f
        else -> 10f
    }

    fun planById(id: String): Plan? = plans.find { it.id == id }

    fun muscleName(id: String): String = muscles.find { it.id == id }?.name ?: ""

    fun exerciseById(id: Int): Exercise? = exercises.find { it.id == id }

    fun exerciseCount(muscleId: String): Int = exercises.count { it.muscleId == muscleId }

    /** Distinct equipment values present in the library, for filter chips. */
    val equipmentOptions: List<String> =
        exercises.map { it.equipment }.distinct().sorted()

    /** Distinct difficulty levels present in the library, easiest first. */
    val levelOptions: List<String> =
        listOf("مبتدئ", "متوسط", "متقدم").filter { level -> exercises.any { it.level == level } }

    val featuredExercises: List<Exercise> = exercises.filter { it.featured }
}
