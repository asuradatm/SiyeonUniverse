package com.siyeon.universe.apps

import java.time.LocalDate
import kotlin.random.Random

/**
 * One word card. [en] level is set by hand (0 = 유치원 … 3 = 초3).
 * The Korean level is worked out from how hard the word is to read.
 */
data class Word(
    val emoji: String,
    val category: String,
    val ko: String,
    val en: String,
    val enKo: String,
    val enLevel: Int,
)

val wordLevels = listOf("유치원", "초1", "초2", "초3")
val wordCategories = listOf("음식", "과일·채소", "동물", "사물")

private fun x(emoji: String, cat: String, ko: String, en: String, enKo: String, e: Int): Word {
    val category = when (cat) {
        "F" -> "음식"
        "V" -> "과일·채소"
        "A" -> "동물"
        else -> "사물"
    }
    return Word(emoji, category, ko, en, enKo, e)
}

val allWords: List<Word> = listOf(
    // ---------- 음식 ----------
    x("🍚", "F", "밥", "rice", "라이스", 0), x("🍞", "F", "식빵", "bread", "브레드", 0),
    x("🥛", "F", "우유", "milk", "밀크", 0), x("🥚", "F", "달걀", "egg", "에그", 0),
    x("🍕", "F", "피자", "pizza", "피자", 0), x("🍰", "F", "조각 케이크", "cake", "케이크", 0),
    x("🍬", "F", "사탕", "candy", "캔디", 0), x("🍪", "F", "쿠키", "cookie", "쿠키", 0),
    x("🧃", "F", "주스", "juice", "주스", 0), x("🍦", "F", "아이스크림", "ice cream", "아이스크림", 0),
    x("🍜", "F", "라면", "noodles", "누들즈", 0), x("🍔", "F", "햄버거", "hamburger", "햄버거", 1),
    x("🧀", "F", "치즈", "cheese", "치즈", 1), x("🍙", "F", "주먹밥", "rice ball", "라이스 볼", 1),
    x("🍩", "F", "도넛", "donut", "도넛", 0), x("🌭", "F", "핫도그", "hot dog", "핫도그", 1),
    x("🥣", "F", "수프", "soup", "수프", 1), x("🍿", "F", "팝콘", "popcorn", "팝콘", 1),
    x("🍗", "F", "닭다리", "chicken", "치킨", 0), x("🥤", "F", "음료수", "drink", "드링크", 1),
    x("☕", "F", "커피", "coffee", "커피", 1), x("🥧", "F", "파이", "pie", "파이", 1),
    x("🥪", "F", "샌드위치", "sandwich", "샌드위치", 2), x("🍟", "F", "감자튀김", "french fries", "프렌치 프라이즈", 2),
    x("🥗", "F", "샐러드", "salad", "샐러드", 2), x("🍛", "F", "카레라이스", "curry", "커리", 2),
    x("🍣", "F", "초밥", "sushi", "스시", 2), x("🥞", "F", "팬케이크", "pancake", "팬케이크", 2),
    x("🍫", "F", "초콜릿", "chocolate", "초콜릿", 2), x("🍯", "F", "꿀", "honey", "허니", 2),
    x("🧈", "F", "버터", "butter", "버터", 2), x("🥩", "F", "고기", "meat", "미트", 2),
    x("🍳", "F", "달걀프라이", "fried egg", "프라이드 에그", 2), x("🧁", "F", "컵케이크", "cupcake", "컵케이크", 2),
    x("🍭", "F", "막대사탕", "lollipop", "랄리팝", 2), x("🍱", "F", "도시락", "lunch box", "런치 박스", 2),
    x("🧂", "F", "소금", "salt", "솔트", 2), x("🍵", "F", "녹차", "green tea", "그린 티", 2),
    x("🥟", "F", "군만두", "dumpling", "덤플링", 3), x("🍝", "F", "스파게티", "spaghetti", "스퍼게티", 3),
    x("🥓", "F", "베이컨", "bacon", "베이컨", 3), x("🥖", "F", "바게트", "baguette", "버게트", 3),
    x("🥐", "F", "크루아상", "croissant", "크루아상", 3), x("🥨", "F", "프레첼", "pretzel", "프레첼", 3),
    x("🧇", "F", "와플", "waffle", "와플", 3), x("🌮", "F", "타코", "taco", "타코", 3),
    x("🍮", "F", "푸딩", "pudding", "푸딩", 3), x("🍡", "F", "떡꼬치", "rice cake", "라이스 케이크", 3),
    x("🍤", "F", "새우튀김", "fried shrimp", "프라이드 쉬림프", 3), x("🍘", "F", "쌀과자", "rice cracker", "라이스 크래커", 3),

    // ---------- 과일·채소 ----------
    x("🍎", "V", "사과", "apple", "애플", 0), x("🍌", "V", "바나나", "banana", "버내너", 0),
    x("🍊", "V", "오렌지", "orange", "오렌지", 0), x("🌽", "V", "옥수수", "corn", "콘", 0),
    x("🍇", "V", "포도", "grapes", "그레입스", 0), x("🍓", "V", "딸기", "strawberry", "스트로베리", 0),
    x("🍐", "V", "서양배", "pear", "페어", 1), x("🍑", "V", "복숭아", "peach", "피치", 0),
    x("🍋", "V", "레몬", "lemon", "레몬", 0), x("🍒", "V", "체리", "cherry", "체리", 1),
    x("🥝", "V", "키위", "kiwi", "키위", 1), x("🍈", "V", "멜론", "melon", "멜런", 0),
    x("🥭", "V", "망고", "mango", "맹고", 1), x("🍅", "V", "토마토", "tomato", "터메이토", 0),
    x("🍏", "V", "풋사과", "green apple", "그린 애플", 1), x("🥕", "V", "당근", "carrot", "캐럿", 0),
    x("🥔", "V", "감자", "potato", "퍼테이토", 0),
    x("🍉", "V", "수박", "watermelon", "워터멜런", 2), x("🍍", "V", "파인애플", "pineapple", "파인애플", 2),
    x("🥥", "V", "코코넛", "coconut", "코코넛", 2), x("🫐", "V", "블루베리", "blueberry", "블루베리", 2),
    x("🧅", "V", "양파", "onion", "어니언", 2), x("🍄", "V", "버섯", "mushroom", "머시룸", 2),
    x("🍠", "V", "군고구마", "sweet potato", "스위트 퍼테이토", 2), x("🥜", "V", "땅콩", "peanut", "피넛", 2),
    x("🥑", "V", "아보카도", "avocado", "애버카도", 3), x("🥒", "V", "오이", "cucumber", "큐컴버", 3),
    x("🍆", "V", "가지", "eggplant", "에그플랜트", 3), x("🧄", "V", "마늘", "garlic", "갈릭", 3),
    x("🥦", "V", "브로콜리", "broccoli", "브로콜리", 3), x("🌶️", "V", "고추", "chili pepper", "칠리 페퍼", 3),
    x("🫑", "V", "피망", "bell pepper", "벨 페퍼", 3), x("🥬", "V", "배추", "cabbage", "캐비지", 3),
    x("🌰", "V", "밤", "chestnut", "체스트넛", 3), x("🫒", "V", "올리브", "olive", "알리브", 3),

    // ---------- 동물 ----------
    x("🐶", "A", "강아지", "dog", "도그", 0), x("🐱", "A", "고양이", "cat", "캣", 0),
    x("🐷", "A", "돼지", "pig", "피그", 0), x("🐮", "A", "젖소", "cow", "카우", 0),
    x("🦆", "A", "오리", "duck", "덕", 0), x("🐻", "A", "곰", "bear", "베어", 0),
    x("🐟", "A", "물고기", "fish", "피시", 0), x("🐦", "A", "새", "bird", "버드", 0),
    x("🦁", "A", "사자", "lion", "라이언", 0), x("🐜", "A", "개미", "ant", "앤트", 0),
    x("🐰", "A", "토끼", "rabbit", "래빗", 0), x("🐔", "A", "암탉", "hen", "헨", 1),
    x("🐥", "A", "병아리", "chick", "칙", 1), x("🐯", "A", "호랑이", "tiger", "타이거", 0),
    x("🐵", "A", "원숭이", "monkey", "멍키", 0), x("🐴", "A", "말", "horse", "호스", 1),
    x("🐑", "A", "양", "sheep", "쉽", 1), x("🐸", "A", "개구리", "frog", "프로그", 0),
    x("🦊", "A", "여우", "fox", "폭스", 1), x("🐼", "A", "판다", "panda", "팬더", 0),
    x("🐭", "A", "생쥐", "mouse", "마우스", 0), x("🦇", "A", "박쥐", "bat", "뱃", 1),
    x("🐍", "A", "뱀", "snake", "스네이크", 1), x("🐝", "A", "꿀벌", "bee", "비", 0),
    x("🐘", "A", "코끼리", "elephant", "엘리펀트", 2), x("🐐", "A", "염소", "goat", "고트", 2),
    x("🐢", "A", "거북", "turtle", "터틀", 2), x("🐧", "A", "펭귄", "penguin", "펭귄", 2),
    x("🐺", "A", "늑대", "wolf", "울프", 2), x("🦒", "A", "기린", "giraffe", "지래프", 2),
    x("🦓", "A", "얼룩말", "zebra", "지브러", 2), x("🦛", "A", "하마", "hippo", "히포", 2),
    x("🐨", "A", "코알라", "koala", "코알라", 2), x("🦉", "A", "부엉이", "owl", "아울", 2),
    x("🐳", "A", "고래", "whale", "웨일", 2), x("🦕", "A", "공룡", "dinosaur", "다이너소어", 2),
    x("🦋", "A", "나비", "butterfly", "버터플라이", 2), x("🐬", "A", "돌고래", "dolphin", "돌핀", 2),
    x("🦈", "A", "상어", "shark", "샤크", 2), x("🐹", "A", "햄스터", "hamster", "햄스터", 2),
    x("🦌", "A", "사슴", "deer", "디어", 2), x("🐌", "A", "달팽이", "snail", "스네일", 2),
    x("🦀", "A", "꽃게", "crab", "크랩", 2), x("🦭", "A", "물개", "seal", "실", 2),
    x("🐻‍❄️", "A", "북극곰", "polar bear", "폴러 베어", 2),
    x("🦘", "A", "캥거루", "kangaroo", "캥거루", 3), x("🐫", "A", "낙타", "camel", "캐멀", 3),
    x("🐿️", "A", "다람쥐", "squirrel", "스쿼럴", 3), x("🐙", "A", "문어", "octopus", "악터퍼스", 3),
    x("🦜", "A", "앵무새", "parrot", "패럿", 3), x("🦔", "A", "고슴도치", "hedgehog", "헤지호그", 3),
    x("🐊", "A", "악어", "crocodile", "크라커다일", 3), x("🦩", "A", "홍학", "flamingo", "플러밍고", 3),
    x("🦅", "A", "독수리", "eagle", "이글", 3), x("🦏", "A", "코뿔소", "rhino", "라이노", 3),
    x("🦍", "A", "고릴라", "gorilla", "고릴라", 3), x("🐞", "A", "무당벌레", "ladybug", "레이디버그", 3),
    x("🐛", "A", "애벌레", "caterpillar", "캐터필러", 3), x("🦐", "A", "새우", "shrimp", "쉬림프", 3),
    x("🦑", "A", "오징어", "squid", "스퀴드", 3), x("🐡", "A", "복어", "pufferfish", "퍼퍼피시", 3),
    x("🦢", "A", "백조", "swan", "스완", 3), x("🦚", "A", "공작새", "peacock", "피콕", 3),
    x("🦥", "A", "나무늘보", "sloth", "슬로스", 3), x("🦦", "A", "수달", "otter", "아터", 3),
    x("🦫", "A", "비버", "beaver", "비버", 3), x("🦎", "A", "도마뱀", "lizard", "리저드", 3),
    x("🐓", "A", "수탉", "rooster", "루스터", 3), x("🦃", "A", "칠면조", "turkey", "터키", 3),
    x("🦙", "A", "라마", "llama", "라마", 3),

    // ---------- 사물 ----------
    x("⚽", "O", "축구공", "ball", "볼", 0), x("📕", "O", "책", "book", "북", 0),
    x("🎩", "O", "모자", "hat", "햇", 0), x("🎒", "O", "책가방", "bag", "백", 0),
    x("🛏️", "O", "침대", "bed", "베드", 0), x("🚗", "O", "자동차", "car", "카", 0),
    x("🚌", "O", "버스", "bus", "버스", 0), x("📦", "O", "상자", "box", "박스", 0),
    x("🏠", "O", "집", "house", "하우스", 0),
    x("👟", "O", "운동화", "shoes", "슈즈", 0), x("🪑", "O", "의자", "chair", "체어", 0),
    x("⏰", "O", "자명종", "clock", "클락", 1), x("✏️", "O", "연필", "pencil", "펜슬", 0),
    x("🧸", "O", "곰인형", "teddy bear", "테디 베어", 1), x("🚪", "O", "문", "door", "도어", 0),
    x("🔑", "O", "열쇠", "key", "키", 0), x("📱", "O", "휴대폰", "phone", "폰", 0),
    x("🎹", "O", "피아노", "piano", "피애노", 0), x("🧼", "O", "비누", "soap", "소프", 1),
    x("🛋️", "O", "소파", "sofa", "소파", 1), x("🖍️", "O", "크레파스", "crayon", "크레이언", 1),
    x("🥁", "O", "북", "drum", "드럼", 1), x("⌚", "O", "손목시계", "watch", "워치", 1),
    x("🪁", "O", "연", "kite", "카이트", 1), x("🪀", "O", "요요", "yo-yo", "요요", 1),
    x("🧦", "O", "양말", "socks", "삭스", 0), x("👗", "O", "원피스", "dress", "드레스", 1),
    x("👕", "O", "티셔츠", "T-shirt", "티셔트", 1), x("💍", "O", "반지", "ring", "링", 1),
    x("🚂", "O", "기차", "train", "트레인", 0), x("🚢", "O", "배", "ship", "쉽", 0),
    x("⛺", "O", "텐트", "tent", "텐트", 1),
    x("☂️", "O", "우산", "umbrella", "엄브렐러", 2), x("👓", "O", "안경", "glasses", "글래시스", 2),
    x("🚲", "O", "자전거", "bicycle", "바이시클", 2), x("✈️", "O", "비행기", "airplane", "에어플레인", 2),
    x("📷", "O", "사진기", "camera", "캐머러", 2), x("💻", "O", "노트북", "computer", "컴퓨터", 2),
    x("🎸", "O", "기타", "guitar", "기타", 2), x("🎈", "O", "풍선", "balloon", "벌룬", 2),
    x("🎁", "O", "선물 상자", "present", "프레즌트", 2), x("👑", "O", "왕관", "crown", "크라운", 2),
    x("🚀", "O", "로켓", "rocket", "라킷", 2), x("🔨", "O", "망치", "hammer", "해머", 2),
    x("🌍", "O", "지구", "earth", "어스", 2), x("🧺", "O", "바구니", "basket", "배스킷", 2),
    x("🪥", "O", "칫솔", "toothbrush", "투스브러시", 2), x("🪞", "O", "거울", "mirror", "미러", 2),
    x("🕯️", "O", "양초", "candle", "캔들", 2), x("📏", "O", "자", "ruler", "룰러", 2),
    x("🖌️", "O", "붓", "paintbrush", "페인트브러시", 2), x("📒", "O", "공책", "notebook", "노트북", 2),
    x("✉️", "O", "편지 봉투", "letter", "레터", 2), x("🎻", "O", "바이올린", "violin", "바이얼린", 2),
    x("🛷", "O", "썰매", "sled", "슬레드", 2), x("🏀", "O", "농구공", "basketball", "배스킷볼", 2),
    x("⚾", "O", "야구공", "baseball", "베이스볼", 2), x("🧩", "O", "퍼즐", "puzzle", "퍼즐", 2),
    x("🎲", "O", "주사위", "dice", "다이스", 2), x("🧤", "O", "장갑", "gloves", "글러브즈", 2),
    x("🧣", "O", "목도리", "scarf", "스카프", 2), x("👖", "O", "청바지", "jeans", "진즈", 2),
    x("🚒", "O", "소방차", "fire truck", "파이어 트럭", 2), x("🚓", "O", "경찰차", "police car", "펄리스 카", 2),
    x("🛸", "O", "비행접시", "UFO", "유에프오", 2),
    x("✂️", "O", "가위", "scissors", "시저스", 3), x("🔭", "O", "망원경", "telescope", "텔러스코프", 3),
    x("📺", "O", "텔레비전", "television", "텔러비전", 3), x("🔬", "O", "현미경", "microscope", "마이크러스코프", 3),
    x("🧭", "O", "나침반", "compass", "컴퍼스", 3), x("🔍", "O", "돋보기", "magnifying glass", "매그니파잉 글래스", 3),
    x("🧲", "O", "자석", "magnet", "매그닛", 3), x("🔋", "O", "건전지", "battery", "배터리", 3),
    x("💡", "O", "전구", "light bulb", "라이트 벌브", 3), x("🚁", "O", "헬리콥터", "helicopter", "헬리캅터", 3),
    x("🧯", "O", "소화기", "fire extinguisher", "파이어 익스팅귀셔", 3), x("⏳", "O", "모래시계", "hourglass", "아워글래스", 3),
    x("🪣", "O", "양동이", "bucket", "버킷", 3), x("🧹", "O", "빗자루", "broom", "브룸", 3),
    x("🛁", "O", "욕조", "bathtub", "배스텁", 3), x("🪜", "O", "사다리", "ladder", "래더", 3),
    x("🧵", "O", "실타래", "thread", "스레드", 3), x("🧶", "O", "털실", "yarn", "얀", 3),
    x("📎", "O", "클립", "paper clip", "페이퍼 클립", 3), x("🎺", "O", "트럼펫", "trumpet", "트럼핏", 3),
    x("🎤", "O", "마이크", "microphone", "마이크러폰", 3), x("🎧", "O", "헤드폰", "headphones", "헤드폰즈", 3),
    x("🛹", "O", "스케이트보드", "skateboard", "스케이트보드", 3), x("🚑", "O", "구급차", "ambulance", "앰뷸런스", 3),
    x("🚜", "O", "트랙터", "tractor", "트랙터", 3),
)

/* ---------- how hard a Korean word is to read ---------- */

private val doubleFinals = setOf(3, 5, 6, 9, 10, 11, 12, 13, 14, 15, 18) // ㄳ ㄵ ㄶ ㄺ ㄻ ㄼ ㄽ ㄾ ㄿ ㅀ ㅄ
private val complexVowels = setOf(3, 7, 9, 10, 11, 14, 15, 16, 19)      // ㅒ ㅖ ㅘ ㅙ ㅚ ㅝ ㅞ ㅟ ㅢ
private val tenseInitials = setOf(1, 4, 8, 10, 13)                    // ㄲ ㄸ ㅃ ㅆ ㅉ

fun koreanDifficulty(word: String): Double {
    var score = 0.0
    for (ch in word) {
        if (ch !in '가'..'힣') continue
        val code = ch - '가'
        val initial = code / (21 * 28)
        val vowel = (code % (21 * 28)) / 28
        val final = code % 28
        score += 1.0
        if (final != 0) score += 0.8
        if (final in doubleFinals) score += 2.0
        if (vowel in complexVowels) score += 1.2
        if (initial in tenseInitials) score += 0.6
    }
    return score
}

/** 0.0 = easiest Korean word in its category, 1.0 = hardest. */
val koreanRank: Map<Word, Double> by lazy {
    val result = HashMap<Word, Double>()
    wordCategories.forEach { cat ->
        val sorted = allWords.filter { it.category == cat }.sortedBy { koreanDifficulty(it.ko) }
        sorted.forEachIndexed { i, w -> result[w] = i.toDouble() / (sorted.size - 1).coerceAtLeast(1) }
    }
    result
}

/**
 * Today's cards: about 30 words for this level and category. The same set all day,
 * a new set tomorrow; the order is mixed again each time the app opens.
 */
fun todaysWords(english: Boolean, level: Int, category: String): List<Word> {
    val inCategory = if (category == "랜덤") allWords else allWords.filter { it.category == category }
    val main: List<Word>
    val review: List<Word>
    if (english) {
        main = inCategory.filter { it.enLevel == level }
        review = inCategory.filter { it.enLevel == level - 1 }
    } else {
        // Korean is the child's own language, so each level covers a band of harder words:
        // 유치원 0~40%, 초1 20~60%, 초2 40~80%, 초3 60~100% of each category.
        val low = level * 0.2
        val band = inCategory.filter { (koreanRank[it] ?: 0.0) in low..(low + 0.4) }
        main = band.filter { (koreanRank[it] ?: 0.0) >= low + 0.2 }
        review = band.filter { (koreanRank[it] ?: 0.0) < low + 0.2 }
    }
    val seed = LocalDate.now().toEpochDay() * 131 + level * 17 + (if (english) 7 else 0) +
        (wordCategories.indexOf(category) + 1) * 3
    val rnd = Random(seed)
    val picked = (main.shuffled(rnd) + review.shuffled(rnd)).take(30)
    return picked.shuffled()
}
