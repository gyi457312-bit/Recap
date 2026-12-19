package com.example.data.ai

/**
 * Built-in 100% offline Chinese / English -> Burmese (Myanmar) drama & recap phrase helper.
 * Works immediately on Android devices with zero network or API keys.
 */
object MyanmarOfflineGlossary {

    private val exactPhrases = linkedMapOf(
        // Common Chinese short-drama / wuxia / romance lines
        "你为什么在这里" to "မင်းဘာလို့ ဒီမှာရောက်နေတာလဲ",
        "你是谁" to "မင်းက ဘယ်သူလဲ",
        "别走" to "မသွားပါနဲ့",
        "对不起" to "တောင်းပန်ပါတယ်",
        "谢谢你" to "ကျေးဇူးတင်ပါတယ်",
        "我爱你" to "မင်းကို ချစ်တယ်",
        "不可能" to "မဖြစ်နိုင်ဘူး",
        "快点" to "မြန်မြန်လုပ်",
        "救命" to "ကယ်ကြပါ",
        "我知道了" to "ငါသိပြီ",
        "没关系" to "ကိစ္စမရှိပါဘူး",
        "放开我" to "ငါ့ကိုလွှတ်",
        "闭嘴" to "ပါးစပ်ပိတ်ထား",
        "等一下" to "ခဏစောင့်ပါ",
        "你骗我" to "မင်းငါ့ကို လိမ်ခဲ့တယ်",
        "是真的吗" to "တကယ်လား",
        "我会保护你" to "မင်းကို ငါကာကွယ်ပေးမယ်",
        "我们走吧" to "သွားကြရအောင်",
        "我不会原谅你" to "မင်းကို ငါခွင့်မလွှတ်ဘူး",
        "这一切都是为了你" to "ဒါတွေအားလုံးက မင်းအတွက်ပါ",
        "师父" to "ဆရာ",
        "王爷" to "မင်းသား",
        "小姐" to "သခင်မလေး",
        "总裁" to "ဥက္ကဋ္ဌ",
        // Common English drama lines
        "who are you" to "မင်းက ဘယ်သူလဲ",
        "why are you here" to "မင်းဘာလို့ ဒီမှာရောက်နေတာလဲ",
        "i'm sorry" to "တောင်းပန်ပါတယ်",
        "thank you" to "ကျေးဇူးတင်ပါတယ်",
        "don't go" to "မသွားပါနဲ့",
        "please wait" to "ခဏစောင့်ပါ",
        "let me go" to "ငါ့ကိုလွှတ်ပါ",
        "i love you" to "မင်းကို ချစ်တယ်",
        "i will protect you" to "မင်းကို ငါကာကွယ်ပေးမယ်",
        "that's impossible" to "မဖြစ်နိုင်ဘူး",
        "are you okay" to "အဆင်ပြေရဲ့လား",
        "let's go" to "သွားကြရအောင်",
        "i understand" to "ငါနားလည်ပြီ",
        "you lied to me" to "မင်းငါ့ကို လိမ်ခဲ့တယ်",
        "it's over" to "ပြီးဆုံးသွားပြီ",
        "revenge" to "လက်စားချေခြင်း",
        "secret" to "လျှို့ဝှက်ချက်",
        "finally" to "နောက်ဆုံးတော့"
    )

    private val wordTokens = listOf(
        "不要" to "မလုပ်ပါနဲ့",
        "不能" to "မဖြစ်နိုင်ဘူး",
        "知道" to "သိတယ်",
        "喜欢" to "သဘောကျတယ်",
        "离开" to "ထွက်ခွာ",
        "回来" to "ပြန်လာ",
        "帮助" to "ကူညီ",
        "复仇" to "လက်စားချေ",
        "秘密" to "လျှို့ဝှက်ချက်",
        "相信" to "ယုံကြည်",
        "忘记" to "မေ့ပစ်",
        "开始" to "စတင်",
        "结束" to "ပြီးဆုံး",
        "幸福" to "ပျော်ရွှင်မှု",
        "dangerous" to "အန္တရာယ်များတယ်",
        "believe" to "ယုံကြည်",
        "truth" to "အမှန်တရား",
        "memory" to "အမှတ်တရ",
        "promise" to "ကတိ",
        "power" to "စွမ်းအား",
        "family" to "မိသားစု",
        "friend" to "သူငယ်ချင်း",
        "enemy" to "ရန်သူ"
    )

    fun translateLine(input: String): String {
        val cleaned = input.trim()
        if (cleaned.isEmpty()) return ""
        val lower = cleaned.lowercase().trimEnd('.', '!', '?', '。', '！', '？')
        exactPhrases[lower]?.let { return it }
        exactPhrases[cleaned.trimEnd('。', '！', '？')]?.let { return it }

        var matchedAny = false
        var working = cleaned
        for ((key, myanmar) in exactPhrases) {
            if (working.contains(key, ignoreCase = true)) {
                working = working.replace(key, myanmar, ignoreCase = true)
                matchedAny = true
            }
        }
        for ((key, myanmar) in wordTokens) {
            if (working.contains(key, ignoreCase = true)) {
                working = working.replace(key, " $myanmar ", ignoreCase = true)
                matchedAny = true
            }
        }

        return if (matchedAny) {
            working.replace(Regex("\\s+"), " ").trim()
        } else {
            "[Local] $cleaned"
        }
    }

    fun buildOfflineCaption(title: String): Pair<String, String> {
        val cleanTitle = title.ifBlank { "ဒီနေ့ ဇာတ်လမ်းအကျဉ်း" }
        val caption = "အသက်မပြည့်ခင်ကတည်းက ဆက်တိုက်ဖြစ်ပွားနေခဲ့တဲ့ လျှို့ဝှက်ချက်တွေကို \"$cleanTitle\" ထဲမှာ ပြန်လည်စုစည်းပြီး မြန်မာစာတန်းထိုးနဲ့ တင်ဆက်ပေးလိုက်ပါတယ်။ နောက်ထပ် ဇာတ်လမ်းကောင်းတွေ ဆက်လက်ကြည့်ရှုဖို့ Follow လုပ်ထားပေးပါ။"
        val hashtags = "#ဇာတ်လမ်းအကျဉ်း #မြန်မာစာတန်းထိုး #တရုတ်ဇာတ်ကား #MyaRecap #MovieRecapMM #ViralReels"
        return caption to hashtags
    }
}
