package com.example.ui.i18n

import com.example.domain.model.AppLanguage
import com.example.domain.model.LearningItem

data class LocalizedLetterNote(
    val articulationTitle: String,
    val articulationCue: String,
    val tip: String
)

private val arabicLetterNotes: Map<String, LocalizedLetterNote> = mapOf(
    "tif_ya" to LocalizedLetterNote(
        "حركة مفتوحة — وسطية",
        "افتح فمك براحة مع بقاء اللسان منبسطاً ومنخفضاً مثل الألف الخفيفة.",
        "النقطة الواحدة ⴰ هي أبسط حرف في تيفيناغ وتظهر في كلمات يومية مثل aman (الماء)."
    ),
    "tif_yi" to LocalizedLetterNote(
        "حركة أمامية عالية",
        "ارفع مقدّمة اللسان نحو الحنك الأعلى مع استرخاء الشفتين مثل الكسرة الممدودة.",
        "تخيّلها كقصبة رفيعة منحنية برفق إلى اليمين."
    ),
    "tif_yu" to LocalizedLetterNote(
        "حركة خلفية مضمومة",
        "ضمّ شفتيك وارفع مؤخرة اللسان مثل الضمّة الممدودة القصيرة والواضحة.",
        "ميّزها عن ⵔ (يار) التي تمثّل دائرة أكبر لحرف الراء."
    ),
    "tif_yam" to LocalizedLetterNote(
        "أنفي شفوي مجهور",
        "أطبق شفتيك برفق وأخرج الصوت عبر الأنف مثل حرف الميم.",
        "تشبه قوساً مفتوحاً يحتضن صوت الميم."
    ),
    "tif_yan" to LocalizedLetterNote(
        "أنفي لثوي مجهور",
        "المس بطرف لسانك خلف الأسنان العلوية ودع الهواء يخرج عبر الأنف مثل النون.",
        "عمود واحد = ⵏ (يان). عمودان متوازيان = ⵍ (يال)!"
    ),
    "tif_yab" to LocalizedLetterNote(
        "انفجاري شفوي مجهور",
        "أغلق الشفتين قليلاً ثم أطلق الصوت مع اهتزاز الحنجرة مثل الباء.",
        "تحافظ تشلحيت على نطق الباء الواضح كما في كلمة baba (أبي)."
    ),
    "tif_yat" to LocalizedLetterNote(
        "انفجاري لثوي مهموس",
        "المس بطرف لسانك خلف الأسنان العلوية دون اهتزاز الحنجرة مثل التاء.",
        "علامة الزائد (+) هي علامة التأنيث في تشلحيت!"
    ),
    "tif_yad" to LocalizedLetterNote(
        "انفجاري لثوي مجهور",
        "نفس موضع حرف ⵜ لكن مع تشغيل الصوت في الحنجرة مثل الدال.",
        "قارن بين الدال الخفيفة ⴷ والدال المفخّمة ⴹ."
    ),
    "tif_yal" to LocalizedLetterNote(
        "جانبي لثوي مجهور",
        "ثبّت طرف لسانك خلف الأسنان العلوية ودع الهواء يمرّ من جانبيه مثل اللام.",
        "خطّان عموديان متوازيان = جانبا اللسان عند نطق اللام!"
    ),
    "tif_yar" to LocalizedLetterNote(
        "تكراري لثوي",
        "نقرة سريعة وخفيفة بطرف اللسان على اللثة العلوية مثل الراء المرقّقة.",
        "دائرة مفتوحة ⵔ — وعند إضافة خطّ سفلي تصبح الراء المفخّمة ⵕ."
    ),
    "tif_yas" to LocalizedLetterNote(
        "احتكاكي لثوي مهموس",
        "قرّب طرف اللسان من اللثة وأطلق هواءً هادئاً متصلاً مثل السين.",
        "دائرة داخلها خطان متقاطعان — أو علامة سين واضحة!"
    ),
    "tif_yaf" to LocalizedLetterNote(
        "احتكاكي شفوي أسناني مهموس",
        "المس بالشفة السفلى أطراف الأسنان العلوية وانفخ الهواء برفق مثل الفاء.",
        "تذكّر شكلها كرمز واضح يتكرّر في كلمة afus (اليد)."
    ),
    "tif_yaz" to LocalizedLetterNote(
        "احتكاكي لثوي مجهور",
        "نفس موضع السين لكن مع اهتزاز الصوت مثل الزاي.",
        "الحرف الأمازيغي الرمزي ⵣ (ياز) يرمز إلى الإنسان الحر (أمزغ)."
    ),
    "tif_yaw" to LocalizedLetterNote(
        "شبه حركة شفوية",
        "ضمّ الشفتين ثم افتحهما بانسيابية مثل الواو الخفيفة.",
        "تسمعها بوضوح في كلمة awal (الكلمة / الكلام)."
    ),
    "tif_yay" to LocalizedLetterNote(
        "شبه حركة غارية",
        "ارفع وسط اللسان قرب الحنك الأعلى مثل الياء الخفيفة.",
        "شكلها المتوازن يظهر في كلمة ayyur (القمر / الشهر)."
    ),
    "tif_yak" to LocalizedLetterNote(
        "انفجاري طبقي مهموس",
        "اضغط بمؤخرة اللسان على الحنك اللين ثم أطلقه دون صوت مثل الكاف.",
        "لا تخلط بين الكاف العادية ⵠ/ⴽ وبين المركّبة المشفّفة ⴽⵯ."
    ),
    "tif_yag" to LocalizedLetterNote(
        "انفجاري طبقي مجهور",
        "نفس موضع الكاف لكن مع اهتزاز الصوت مثل الجيم المصرية (g).",
        "تسمعها في اسم مدينة أكادير (Agadir)."
    ),
    "tif_yey" to LocalizedLetterNote(
        "حركة مركزية مختصرة (شوا)",
        "صوت محايد قصير ومريح بين الصوامت دون مدّ أو شدّ.",
        "تستعمل الشوا ⴻ لتسهيل القراءة في المقاطع المتتالية."
    ),
    "tif_yash" to LocalizedLetterNote(
        "احتكاكي غاري لثوي مهموس",
        "ارفع وسط اللسان نحو الحنك مع تقريب الشفتين قليلاً مثل الشين.",
        "حرف أساسي في اسم اللغة نفسها: ⵜⴰⵛⵍⵃⵉⵜ (تشلحيت)."
    ),
    "tif_yazh" to LocalizedLetterNote(
        "احتكاكي غاري لثوي مجهور",
        "نفس موضع الشين لكن مع تشغيل الصوت في الحنجرة (j/ژ).",
        "مقابله المهموس هو حرف الشين ⵛ."
    ),
    "tif_yatt" to LocalizedLetterNote(
        "انفجاري لثوي مفخّم مهموس",
        "اسحب مؤخرة اللسان إلى الخلف قليلاً لنطق التاء/الطاء المفخّمة.",
        "تظهر في كلمة ⵜⵉⵟ (tiṭ — العين)."
    ),
    "tif_yadd" to LocalizedLetterNote(
        "انفجاري لثوي مفخّم مجهور",
        "مثل حرف ⴷ لكن بتفخيم وعمق في مؤخرة الفم مثل الضاد.",
        "قارن صوتها العميق مع الدال العادية ⴷ."
    ),
    "tif_yass" to LocalizedLetterNote(
        "احتكاكي لثوي مفخّم مهموس",
        "مثل حرف السين ⵙ لكن بتفخيم الصوت مثل الصاد.",
        "حرف مهم في اسم منطقة سوس (Souss)."
    ),
    "tif_yarr" to LocalizedLetterNote(
        "تكراري مفخّم",
        "راء عميقة ومفخّمة تُنطق بسحب مؤخرة اللسان للخلف.",
        "هي حرف ⵔ نفسه مع علامة إضافية لتمييز التفخيم."
    ),
    "tif_yazz" to LocalizedLetterNote(
        "احتكاكي لثوي مفخّم مجهور",
        "زاي عميقة ومفخّمة مع اهتزاز الصوت وتراجع اللسان للخلف.",
        "فرّق بينها وبين الزاي الخفيفة ⵣ (ياز)."
    ),
    "tif_yah" to LocalizedLetterNote(
        "احتكاكي حنجري مهموس",
        "نَفَس هادئ ولطيف يخرج من الحنجرة مثل الهاء.",
        "خفيفة مقارنةً بالحاء الحلقية ⵃ."
    ),
    "tif_yahh" to LocalizedLetterNote(
        "احتكاكي حلقي مهموس",
        "ضيّق الحلق برفق لدفع هواء دافئ مثل الحاء العربية.",
        "تظهر في اسم تشلحيت ⵜⴰⵛⵍⵃⵉⵜ."
    ),
    "tif_yaa" to LocalizedLetterNote(
        "احتكاكي حلقي مجهور",
        "نفس موضع الحاء لكن مع تشغيل الصوت مثل العين العربية.",
        "حرف مميّز في الكلمات المشتركة والمتداولة في سوس."
    ),
    "tif_yakh" to LocalizedLetterNote(
        "احتكاكي لهوي مهموس",
        "احتكاك خشن لطيف في مؤخرة الفم مثل الخاء العربية.",
        "مقابله المجهور هو حرف الغين ⵖ."
    ),
    "tif_yagh" to LocalizedLetterNote(
        "احتكاكي لهوي مجهور",
        "مثل حرف الخاء لكن مع اهتزاز الصوت مثل الغين العربية.",
        "يسمع بوضوح في الأفعال والأسماء الشائعة في تشلحيت."
    ),
    "tif_yaq" to LocalizedLetterNote(
        "انفجاري لهوي مهموس",
        "اضغط بأقصى اللسان على اللهاة ثم أطلقه بوضوح مثل القاف.",
        "صوت عميق أبعد إلى الخلف من حرف الكاف ⴽ."
    ),
    "tif_yakw" to LocalizedLetterNote(
        "طبقي مهموس مشفّف (Kʷ)",
        "انطق الكاف مع ضمّ الشفتين مباشرةً كصوت واو سريعة مرافقة.",
        "الحرف نفسه ⴽ مضافاً إليه علامة التشفّف ⵯ."
    ),
    "tif_yagw" to LocalizedLetterNote(
        "طبقي مجهور مشفّف (Gʷ)",
        "انطق G مع ضمّ الشفتين فوراً كصوت واو قصيرة مرافقة.",
        "الحرف نفسه ⴳ مضافاً إليه علامة التشفّف ⵯ."
    )
)

private val frenchLetterNotes: Map<String, LocalizedLetterNote> = mapOf(
    "tif_ya" to LocalizedLetterNote(
        "Voyelle ouverte centrale",
        "Ouvrez la bouche confortablement, langue basse et détendue, comme le « a » de « papa ».",
        "Le point unique ⴰ est la lettre la plus simple et apparaît dans aman (eau)."
    ),
    "tif_yi" to LocalizedLetterNote(
        "Voyelle haute antérieure",
        "Levez l'avant de la langue avec les lèvres détendues, comme « i » dans « lit ».",
        "Imaginez un fin roseau légèrement courbé."
    ),
    "tif_yu" to LocalizedLetterNote(
        "Voyelle haute arrondie",
        "Arrondissez les lèvres et relevez l'arrière de la langue, comme « ou » dans « loup ».",
        "Ne la confondez pas avec le grand cercle ⵔ (yar)."
    ),
    "tif_yam" to LocalizedLetterNote(
        "Nasale bilabiale sonore",
        "Fermez les lèvres et laissez passer l'air par le nez, comme « m ».",
        "Pensez à un crochet ouvert qui embrasse le son « m »."
    ),
    "tif_yan" to LocalizedLetterNote(
        "Nasale alvéolaire sonore",
        "Placez la pointe de la langue derrière les dents du haut, air par le nez, comme « n ».",
        "Une barre verticale = ⵏ (n). Deux barres = ⵍ (l) !"
    ),
    "tif_yab" to LocalizedLetterNote(
        "Occlusive bilabiale sonore",
        "Fermez les lèvres puis relâchez avec la voix, comme « b ».",
        "Le son /b/ est très net dans baba (mon père)."
    ),
    "tif_yat" to LocalizedLetterNote(
        "Occlusive alvéolaire sourde",
        "Touchez l'arrière des dents du haut sans faire vibrer la gorge, comme « t ».",
        "Le signe plus (+) marque souvent le féminin en tachelhit !"
    ),
    "tif_yad" to LocalizedLetterNote(
        "Occlusive alvéolaire sonore",
        "Même position que ⵜ mais avec la voix, comme « d ».",
        "Comparez le ⴷ simple avec son partenaire emphatique ⴹ."
    ),
    "tif_yal" to LocalizedLetterNote(
        "Latérale alvéolaire sonore",
        "Pointe de langue derrière les dents, l'air passe sur les côtés, comme « l ».",
        "Deux lignes parallèles comme les deux côtés de la langue !"
    ),
    "tif_yar" to LocalizedLetterNote(
        "Battue / roulée alvéolaire",
        "Petit battement rapide de la pointe de la langue derrière les dents du haut.",
        "Cercle ouvert ⵔ — avec une barre en bas, il devient emphatique ⵕ."
    ),
    "tif_yas" to LocalizedLetterNote(
        "Fricative alvéolaire sourde",
        "Approchez la langue de la gencive et laissez passer un souffle continu, comme « s ».",
        "Facile à repérer dans le mot afus (main)."
    ),
    "tif_yaf" to LocalizedLetterNote(
        "Fricative labio-dentale sourde",
        "Lèvre inférieure contre les dents du haut avec un souffle doux, comme « f ».",
        "Se retrouve aussi dans afus (main)."
    ),
    "tif_yaz" to LocalizedLetterNote(
        "Fricative alvéolaire sonore",
        "Même position que « s » mais avec la voix, comme « z ».",
        "La lettre emblématique ⵣ (yaz) symbolise l'homme libre."
    ),
    "tif_yaw" to LocalizedLetterNote(
        "Semi-voyelle bilabiale",
        "Arrondissez puis ouvrez les lèvres en douceur, comme « w » dans « kiwi ».",
        "Très présente dans awal (mot / parole)."
    ),
    "tif_yay" to LocalizedLetterNote(
        "Semi-voyelle palatale",
        "Relevez le milieu de la langue vers le palais, comme « y » dans « yeux ».",
        "Visible dans ayyur (lune / mois)."
    ),
    "tif_yak" to LocalizedLetterNote(
        "Occlusive vélaire sourde",
        "Arrière de la langue contre le palais mou, sans voix, comme « k ».",
        "À distinguer de la version arrondie ⴽⵯ."
    ),
    "tif_yag" to LocalizedLetterNote(
        "Occlusive vélaire sonore",
        "Même position que « k » mais avec la voix, comme « g » dur.",
        "On l'entend dans le nom d'Agadir."
    ),
    "tif_yey" to LocalizedLetterNote(
        "Voyelle centrale brève (schwa)",
        "Son neutre très court et détendu entre les consonnes.",
        "Le schwa ⴻ facilite la lecture de certains groupes."
    ),
    "tif_yash" to LocalizedLetterNote(
        "Fricative post-alvéolaire sourde",
        "Comme « ch » dans « chat ».",
        "On la retrouve dans ⵜⴰⵛⵍⵃⵉⵜ (tachelhit)."
    ),
    "tif_yazh" to LocalizedLetterNote(
        "Fricative post-alvéolaire sonore",
        "Comme « j » dans « jour ».",
        "Sa paire sourde est ⵛ (ch)."
    ),
    "tif_yatt" to LocalizedLetterNote(
        "Occlusive emphatique sourde",
        "Comme « t » mais avec l'arrière de la langue reculé et plus profond.",
        "Présente dans ⵜⵉⵟ (tiṭ — œil)."
    ),
    "tif_yadd" to LocalizedLetterNote(
        "Occlusive emphatique sonore",
        "Comme « d » mais avec une résonance plus grave et profonde.",
        "Comparez-la au ⴷ simple."
    ),
    "tif_yass" to LocalizedLetterNote(
        "Fricative emphatique sourde",
        "Comme « s » mais plus grave, arrière de la langue abaissé.",
        "Apparaît dans le nom de la région du Souss."
    ),
    "tif_yarr" to LocalizedLetterNote(
        "Roulée emphatique",
        "Un « r » plus grave et profond que ⵔ.",
        "Variante emphatique de la lettre ⵔ."
    ),
    "tif_yazz" to LocalizedLetterNote(
        "Fricative emphatique sonore",
        "Un « z » profond avec résonance vocale.",
        "À distinguer du ⵣ simple (yaz)."
    ),
    "tif_yah" to LocalizedLetterNote(
        "Fricative glottale sourde",
        "Souffle léger venant de la gorge, comme « h » aspiré.",
        "Plus douce que la pharyngale ⵃ."
    ),
    "tif_yahh" to LocalizedLetterNote(
        "Fricative pharyngale sourde",
        "Léger resserrement de la gorge produisant un souffle chaud (ḥ).",
        "Présente dans ⵜⴰⵛⵍⵃⵉⵜ (tachelhit)."
    ),
    "tif_yaa" to LocalizedLetterNote(
        "Fricative pharyngale sonore",
        "Même position que ⵃ mais avec la voix (ɛ / ع).",
        "Très reconnaissable à l'oreille."
    ),
    "tif_yakh" to LocalizedLetterNote(
        "Fricative uvulaire sourde",
        "Frottement doux au fond du palais, comme la « jota » espagnole.",
        "Sa paire sonore est ⵖ (gh)."
    ),
    "tif_yagh" to LocalizedLetterNote(
        "Fricative uvulaire sonore",
        "Comme le « r » grasseyé français prononcé au fond de la gorge.",
        "Très fréquent en tachelhit."
    ),
    "tif_yaq" to LocalizedLetterNote(
        "Occlusive uvulaire sourde",
        "Point d'articulation plus profond que « k », contre la luette.",
        "Son sec et distinct de ⴽ."
    ),
    "tif_yakw" to LocalizedLetterNote(
        "Vélaire sourde arrondie (Kʷ)",
        "Prononcez « k » en arrondissant aussitôt les lèvres vers un « w » bref.",
        "Formée avec ⴽ et le modificateur ⵯ."
    ),
    "tif_yagw" to LocalizedLetterNote(
        "Vélaire sonore arrondie (Gʷ)",
        "Prononcez « g » dur en arrondissant aussitôt les lèvres vers un « w » bref.",
        "Formée avec ⴳ et le modificateur ⵯ."
    )
)

fun LearningItem.localizedNote(lang: AppLanguage): LocalizedLetterNote {
    val map = when (lang) {
        AppLanguage.ARABIC -> arabicLetterNotes
        AppLanguage.FRENCH -> frenchLetterNotes
        AppLanguage.ENGLISH -> return LocalizedLetterNote(articulationTitle, articulationCue, tip)
    }
    return map[id] ?: LocalizedLetterNote(articulationTitle, articulationCue, tip)
}
