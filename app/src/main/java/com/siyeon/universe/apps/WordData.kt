package com.siyeon.universe.apps

/** One word card: picture, Korean word, English spelling, English said in Korean letters. */
data class Word(val emoji: String, val ko: String, val en: String, val enKo: String)

private fun w(emoji: String, ko: String, en: String, enKo: String) = Word(emoji, ko, en, enKo)

val wordLevels = listOf("유치원", "초1~2", "초3~4", "초5~6")
val wordCategories = listOf("음식", "과일·채소", "동물", "사물")

/** wordBank[level][category] */
val wordBank: List<Map<String, List<Word>>> = listOf(
    // 유치원
    mapOf(
        "음식" to listOf(
            w("🍚", "밥", "rice", "라이스"), w("🍞", "빵", "bread", "브레드"), w("🥛", "우유", "milk", "밀크"),
            w("🥚", "계란", "egg", "에그"), w("🍜", "국수", "noodle", "누들"), w("🍕", "피자", "pizza", "피자"),
            w("🍰", "케이크", "cake", "케이크"), w("🍬", "사탕", "candy", "캔디"), w("🍪", "쿠키", "cookie", "쿠키"),
            w("🧃", "주스", "juice", "주스"),
        ),
        "과일·채소" to listOf(
            w("🍎", "사과", "apple", "애플"), w("🍌", "바나나", "banana", "버내너"), w("🍇", "포도", "grape", "그레이프"),
            w("🍓", "딸기", "strawberry", "스트로베리"), w("🍉", "수박", "watermelon", "워터멜런"),
            w("🍊", "오렌지", "orange", "오렌지"), w("🍐", "배", "pear", "페어"), w("🍑", "복숭아", "peach", "피치"),
            w("🍋", "레몬", "lemon", "레몬"), w("🍒", "체리", "cherry", "체리"),
        ),
        "동물" to listOf(
            w("🐶", "강아지", "dog", "도그"), w("🐱", "고양이", "cat", "캣"), w("🐰", "토끼", "rabbit", "래빗"),
            w("🐷", "돼지", "pig", "피그"), w("🐮", "소", "cow", "카우"), w("🐔", "닭", "hen", "헨"),
            w("🦆", "오리", "duck", "덕"), w("🐻", "곰", "bear", "베어"), w("🐟", "물고기", "fish", "피시"),
            w("🐦", "새", "bird", "버드"),
        ),
        "사물" to listOf(
            w("⚽", "공", "ball", "볼"), w("📕", "책", "book", "북"), w("🎩", "모자", "hat", "햇"),
            w("👟", "신발", "shoes", "슈즈"), w("☂️", "우산", "umbrella", "엄브렐러"), w("🪑", "의자", "chair", "체어"),
            w("⏰", "시계", "clock", "클락"), w("🎒", "가방", "bag", "백"), w("✏️", "연필", "pencil", "펜슬"),
            w("🧸", "곰인형", "teddy bear", "테디 베어"),
        ),
    ),
    // 초1~2
    mapOf(
        "음식" to listOf(
            w("🍔", "햄버거", "hamburger", "햄버거"), w("🥪", "샌드위치", "sandwich", "샌드위치"),
            w("🧀", "치즈", "cheese", "치즈"), w("🍙", "주먹밥", "rice ball", "라이스 볼"),
            w("🍩", "도넛", "donut", "도넛"), w("🍦", "아이스크림", "ice cream", "아이스크림"),
            w("🍟", "감자튀김", "french fries", "프렌치 프라이즈"), w("🌭", "핫도그", "hot dog", "핫도그"),
            w("🥣", "수프", "soup", "수프"), w("🥟", "만두", "dumpling", "덤플링"),
        ),
        "과일·채소" to listOf(
            w("🍍", "파인애플", "pineapple", "파인애플"), w("🥝", "키위", "kiwi", "키위"),
            w("🍈", "멜론", "melon", "멜런"), w("🥭", "망고", "mango", "맹고"), w("🥥", "코코넛", "coconut", "코코넛"),
            w("🫐", "블루베리", "blueberry", "블루베리"), w("🍅", "토마토", "tomato", "터메이토"),
            w("🍏", "풋사과", "green apple", "그린 애플"), w("🥑", "아보카도", "avocado", "애버카도"),
            w("🍊", "귤", "tangerine", "탠저린"),
        ),
        "동물" to listOf(
            w("🦁", "사자", "lion", "라이언"), w("🐯", "호랑이", "tiger", "타이거"), w("🐘", "코끼리", "elephant", "엘리펀트"),
            w("🐵", "원숭이", "monkey", "멍키"), w("🐴", "말", "horse", "호스"), w("🐑", "양", "sheep", "쉽"),
            w("🐸", "개구리", "frog", "프로그"), w("🐢", "거북이", "turtle", "터틀"), w("🐧", "펭귄", "penguin", "펭귄"),
            w("🦊", "여우", "fox", "폭스"),
        ),
        "사물" to listOf(
            w("🛏️", "침대", "bed", "베드"), w("🚪", "문", "door", "도어"), w("🔑", "열쇠", "key", "키"),
            w("✂️", "가위", "scissors", "시저스"), w("👓", "안경", "glasses", "글래시스"), w("📱", "휴대폰", "phone", "폰"),
            w("🚗", "자동차", "car", "카"), w("🚌", "버스", "bus", "버스"), w("🚲", "자전거", "bicycle", "바이시클"),
            w("✈️", "비행기", "airplane", "에어플레인"),
        ),
    ),
    // 초3~4
    mapOf(
        "음식" to listOf(
            w("🥗", "샐러드", "salad", "샐러드"), w("🍝", "스파게티", "spaghetti", "스퍼게티"), w("🍛", "카레", "curry", "커리"),
            w("🍣", "초밥", "sushi", "스시"), w("🥞", "팬케이크", "pancake", "팬케이크"), w("🍿", "팝콘", "popcorn", "팝콘"),
            w("🍫", "초콜릿", "chocolate", "초콜릿"), w("🍯", "꿀", "honey", "허니"), w("🧈", "버터", "butter", "버터"),
            w("🥓", "베이컨", "bacon", "베이컨"),
        ),
        "과일·채소" to listOf(
            w("🥕", "당근", "carrot", "캐럿"), w("🥔", "감자", "potato", "퍼테이토"), w("🌽", "옥수수", "corn", "콘"),
            w("🥒", "오이", "cucumber", "큐컴버"), w("🍆", "가지", "eggplant", "에그플랜트"), w("🧅", "양파", "onion", "어니언"),
            w("🧄", "마늘", "garlic", "갈릭"), w("🍄", "버섯", "mushroom", "머시룸"),
            w("🍠", "고구마", "sweet potato", "스위트 퍼테이토"), w("🥦", "브로콜리", "broccoli", "브로콜리"),
        ),
        "동물" to listOf(
            w("🦒", "기린", "giraffe", "지래프"), w("🦓", "얼룩말", "zebra", "지브러"), w("🦛", "하마", "hippo", "히포"),
            w("🦘", "캥거루", "kangaroo", "캥거루"), w("🐼", "판다", "panda", "팬더"), w("🐨", "코알라", "koala", "코알라"),
            w("🐫", "낙타", "camel", "캐멀"), w("🐿️", "다람쥐", "squirrel", "스쿼럴"), w("🦉", "부엉이", "owl", "아울"),
            w("🐳", "고래", "whale", "웨일"),
        ),
        "사물" to listOf(
            w("🔭", "망원경", "telescope", "텔러스코프"), w("📷", "카메라", "camera", "캐머러"),
            w("📺", "텔레비전", "television", "텔러비전"), w("💻", "컴퓨터", "computer", "컴퓨터"),
            w("🎸", "기타", "guitar", "기타"), w("🎹", "피아노", "piano", "피애노"), w("🎈", "풍선", "balloon", "벌룬"),
            w("🎁", "선물", "present", "프레즌트"), w("👑", "왕관", "crown", "크라운"), w("🚀", "로켓", "rocket", "라킷"),
        ),
    ),
    // 초5~6
    mapOf(
        "음식" to listOf(
            w("🥩", "스테이크", "steak", "스테이크"), w("🥖", "바게트", "baguette", "버게트"),
            w("🥐", "크루아상", "croissant", "크루아상"), w("🥨", "프레첼", "pretzel", "프레첼"),
            w("🧇", "와플", "waffle", "와플"), w("🌮", "타코", "taco", "타코"), w("🌯", "부리토", "burrito", "버리토"),
            w("🍳", "계란 프라이", "fried egg", "프라이드 에그"), w("🧁", "컵케이크", "cupcake", "컵케이크"),
            w("🍮", "푸딩", "pudding", "푸딩"),
        ),
        "과일·채소" to listOf(
            w("🌶️", "고추", "chili pepper", "칠리 페퍼"), w("🫑", "피망", "bell pepper", "벨 페퍼"),
            w("🥬", "배추", "cabbage", "캐비지"), w("🌰", "밤", "chestnut", "체스트넛"), w("🥜", "땅콩", "peanut", "피넛"),
            w("🫒", "올리브", "olive", "알리브"), w("🍑", "복숭아", "peach", "피치"),
            w("🍉", "수박", "watermelon", "워터멜런"), w("🍍", "파인애플", "pineapple", "파인애플"),
            w("🥥", "코코넛", "coconut", "코코넛"),
        ),
        "동물" to listOf(
            w("🐙", "문어", "octopus", "악터퍼스"), w("🦜", "앵무새", "parrot", "패럿"), w("🦔", "고슴도치", "hedgehog", "헤지호그"),
            w("🦕", "공룡", "dinosaur", "다이너소어"), w("🐊", "악어", "crocodile", "크라커다일"),
            w("🦩", "홍학", "flamingo", "플러밍고"), w("🦋", "나비", "butterfly", "버터플라이"), w("🦅", "독수리", "eagle", "이글"),
            w("🐬", "돌고래", "dolphin", "돌핀"), w("🦈", "상어", "shark", "샤크"),
        ),
        "사물" to listOf(
            w("🔬", "현미경", "microscope", "마이크러스코프"), w("🧭", "나침반", "compass", "컴퍼스"),
            w("🔍", "돋보기", "magnifying glass", "매그니파잉 글래스"), w("🔨", "망치", "hammer", "해머"),
            w("🧲", "자석", "magnet", "매그닛"), w("🔋", "건전지", "battery", "배터리"), w("💡", "전구", "light bulb", "라이트 벌브"),
            w("🌍", "지구본", "globe", "글로브"), w("🚁", "헬리콥터", "helicopter", "헬리캅터"),
            w("🧯", "소화기", "fire extinguisher", "파이어 익스팅귀셔"),
        ),
    ),
)
