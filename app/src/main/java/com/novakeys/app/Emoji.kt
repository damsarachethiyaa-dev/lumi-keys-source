package com.novakeys.app

/** Emoji for the picker, by category. The first entry of each category is its tab icon. */
object Emoji {
    class Category(val icon: String, val name: String, val items: List<String>)

    private fun split(s: String): List<String> {
        // Emoji can be several code points (skin tones, joiners, flags); entries are separated by spaces.
        return s.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    }

    /** Text faces for the :-) tab. */
    val emoticons = listOf(":-)", ":)", ";)", ":D", "XD", ":P", ":(", ":'(", "<3", ":O", ":/", "-_-", "^_^", "^^",
        ">_<", "T_T", "o_O", "UwU", "OwO", "xD", "¯\\_(ツ)_/¯", "(╯°□°)╯︵ ┻━┻", "┬─┬ノ( º _ ºノ)", "( ͡° ͜ʖ ͡°)",
        "ʕ•ᴥ•ʔ", "(づ｡◕‿‿◕｡)づ", "♥‿♥", "(ಥ﹏ಥ)", "(¬‿¬)", "ヽ(•‿•)ノ", "(⌐■_■)", "(｡♥‿♥｡)", "(✿◠‿◠)",
        "(ﾉ◕ヮ◕)ﾉ*:･ﾟ✧", "(っ˘ω˘ς)", "(•_•)", "( ˘ ³˘)♥", "(ง •̀_•́)ง", "(*^▽^*)", "(ᵔᴥᵔ)")

    // Unicode names of each emoji ("SMILING FACE WITH HEART-SHAPED EYES"), for search. Built on first search.
    private val names by lazy {
        val all = categories.flatMap { it.items }.distinct()
        all.associateWith { e ->
            val sb = StringBuilder(); var i = 0
            while (i < e.length) {
                val cp = e.codePointAt(i)
                Character.getName(cp)?.let { if (!it.startsWith("VARIATION") && !it.startsWith("ZERO WIDTH")) sb.append(it).append(' ') }
                i += Character.charCount(cp)
            }
            sb.toString().lowercase()
        }
    }
    // A few everyday words that are not in the official names.
    private val extra = mapOf("love" to "heart", "lol" to "tears of joy", "laugh" to "tears of joy", "sad" to "crying",
        "happy" to "smiling", "kiss" to "kiss", "angry" to "pouting", "ok" to "ok hand", "yes" to "thumbs up", "no" to "cross mark",
        "party" to "party", "sleep" to "sleeping", "cool" to "sunglasses", "food" to "pizza", "dog" to "dog", "cat" to "cat")

    /** Emoji whose name contains every word of [query], best matches first. */
    fun search(query: String): List<String> {
        val words = query.lowercase().split(' ').filter { it.isNotEmpty() }.map { extra[it] ?: it }
        if (words.isEmpty()) return emptyList()
        return names.entries.filter { (_, n) -> words.all { w -> w.split(' ').all { n.contains(it) } } }
            .sortedBy { it.value.length }.map { it.key }.take(60)
    }

    val categories = listOf(
        Category("😀", "Smileys & Emotions", split("""
            😀 😃 😄 😁 😆 😅 🤣 😂 🙂 🙃 🫠 😉 😊 😇 🥰 😍 🤩 😘 😗 ☺️ 😚 😙 🥲 😋 😛 😜 🤪 😝 🤑 🤗 🤭 🫢 🫣 🤫 🤔 🫡
            🤐 🤨 😐 😑 😶 🫥 😏 😒 🙄 😬 😮‍💨 🤥 😌 😔 😪 🤤 😴 😷 🤒 🤕 🤢 🤮 🤧 🥵 🥶 🥴 😵 🤯 🤠 🥳 🥸 😎 🤓 🧐
            😕 🫤 😟 🙁 ☹️ 😮 😯 😲 😳 🥺 🥹 😦 😧 😨 😰 😥 😢 😭 😱 😖 😣 😞 😓 😩 😫 🥱 😤 😡 😠 🤬 😈 👿 💀 💩 🤡
            👻 👽 🤖 😺 😸 😹 😻 😼 😽 🙀 😿 😾 🙈 🙉 🙊
        """)),
        Category("👋", "People", split("""
            👋 🤚 🖐️ ✋ 🖖 🫱 🫲 👌 🤌 🤏 ✌️ 🤞 🫰 🤟 🤘 🤙 👈 👉 👆 👇 ☝️ 👍 👎 ✊ 👊 🤛 🤜 👏 🙌 🫶 👐 🤲 🤝 🙏
            ✍️ 💅 🤳 💪 🦵 🦶 👂 👃 🧠 👀 👁️ 👅 👄 🫦 👶 🧒 👦 👧 🧑 👱 👨 🧔 👩 🧓 👴 👵 🙍 🙎 🙅 🙆 💁 🙋 🧏 🙇
            🤦 🤷 👮 💂 👷 🤴 👸 👰 🤵 🤰 🤱 👼 🎅 🤶 🦸 🦹 🧙 🧚 🧛 🧜 🧝 💆 💇 🚶 🧍 🧎 🏃 💃 🕺 👯 🧖 🧗 🤸 ⛹️
            🏋️ 🚴 🤼 🧘 🛀 🛌 👭 👫 👬 💏 💑 👪
        """)),
        Category("❤️", "Hearts & Love", split("""
            ❤️ 🧡 💛 💚 💙 💜 🤎 🖤 🤍 🩷 🩵 🩶 💔 ❤️‍🔥 ❤️‍🩹 ❣️ 💕 💞 💓 💗 💖 💘 💝 💟 💌 💋 💯 💢 💥 💫 💦 💨
            🕳️ 💬 💭 💤 🌹 🥀 💐 🌷 🌸 💍 💎 🎁 🎀 🧸 🍫 🍾 🥂 🕯️
        """)),
        Category("🐶", "Animals & Nature", split("""
            🐶 🐱 🐭 🐹 🐰 🦊 🐻 🐼 🐻‍❄️ 🐨 🐯 🦁 🐮 🐷 🐸 🐵 🐔 🐧 🐦 🐤 🦆 🦅 🦉 🦇 🐺 🐗 🐴 🦄 🐝 🪱 🐛 🦋 🐌 🐞
            🐜 🪰 🐢 🐍 🦎 🐙 🦑 🦐 🦀 🐡 🐠 🐟 🐬 🐳 🐋 🦈 🐊 🐅 🐆 🦓 🦍 🐘 🦛 🦏 🐪 🦒 🦘 🐃 🐄 🐎 🐖 🐏 🐑 🐐
            🦌 🐕 🐩 🐈 🐓 🦃 🦚 🦜 🦢 🕊️ 🐇 🦝 🦨 🦡 🦫 🦦 🦥 🐁 🐿️ 🦔 🌵 🎄 🌲 🌳 🌴 🌱 🌿 ☘️ 🍀 🍃 🍂 🍁 🍄 🌾
            🌺 🌻 🌼 🌞 🌝 🌛 🌙 🌎 🪐 ⭐ 🌟 ✨ ⚡ 🔥 🌈 ☀️ ⛅ ☁️ 🌧️ ⛈️ ❄️ ☃️ 🌊 💧
        """)),
        Category("🍕", "Food & Drink", split("""
            🍏 🍎 🍐 🍊 🍋 🍌 🍉 🍇 🍓 🫐 🍈 🍒 🍑 🥭 🍍 🥥 🥝 🍅 🍆 🥑 🥦 🥬 🥒 🌶️ 🫑 🌽 🥕 🧄 🧅 🥔 🍠 🥐 🥯
            🍞 🥖 🥨 🧀 🥚 🍳 🧈 🥞 🧇 🥓 🥩 🍗 🍖 🌭 🍔 🍟 🍕 🥪 🌮 🌯 🥗 🍝 🍜 🍲 🍛 🍣 🍱 🥟 🍤 🍙 🍚 🍘 🥮
            🍢 🍡 🍧 🍨 🍦 🥧 🧁 🍰 🎂 🍮 🍭 🍬 🍫 🍿 🍩 🍪 🥜 🍯 🥛 ☕ 🫖 🍵 🧋 🥤 🧃 🍺 🍻 🥂 🍷 🥃 🍸 🍹 🍾
        """)),
        Category("⚽", "Activities & Travel", split("""
            ⚽ 🏀 🏈 ⚾ 🎾 🏐 🏉 🎱 🏓 🏸 🥅 🏒 🏏 ⛳ 🏹 🎣 🥊 🥋 🎽 🛹 ⛸️ 🎿 🏂 🏆 🥇 🥈 🥉 🏅 🎖️ 🎗️ 🎫 🎟️ 🎪
            🎭 🎨 🎬 🎤 🎧 🎼 🎹 🥁 🎷 🎺 🎸 🎻 🎲 ♟️ 🎯 🎳 🎮 🧩 🎉 🎊 🎈 🚗 🚕 🚌 🏎️ 🚓 🚑 🚒 🚲 🛵 🏍️ ✈️ 🚀
            🛸 🚁 ⛵ 🚢 🚂 🗺️ 🏖️ 🏝️ 🏔️ 🏕️ 🏠 🏡 🏢 🏥 🏫 ⛪ 🕌 🗼 🗽 🎡 🎢 🌃 🌆 🌇 🌉
        """)),
        Category("💡", "Objects", split("""
            ⌚ 📱 💻 ⌨️ 🖥️ 🖨️ 🖱️ 💾 💿 📷 📸 📹 🎥 📞 ☎️ 📺 📻 ⏰ ⏳ 🔋 🔌 💡 🔦 🧯 💸 💵 💴 💶 💷 💰 💳 🧾 ✉️
            📧 📦 📮 📝 📁 📅 📆 📌 📎 ✂️ 🔒 🔓 🔑 🗝️ 🔨 🛠️ 🧰 🧲 💊 💉 🩺 🧬 🔬 🔭 🛏️ 🛋️ 🚪 🪞 🧴 🧼 🪥 🧻
            🛒 🎒 👓 🕶️ 👔 👕 👖 🧣 🧤 🧥 🧦 👗 👘 👙 👚 👛 👜 👝 🛍️ 👞 👟 👠 👡 👢 👑 👒 🎩 🎓 🧢 💄 💼 🌂
        """)),
        Category("✅", "Symbols", split("""
            ✅ ❌ ⭕ ❗ ❓ ‼️ ⁉️ 💯 🔞 📵 🚫 ⛔ ⚠️ 🔆 ♻️ ✔️ ☑️ ➕ ➖ ➗ ✖️ 🟰 ♾️ 💲 ©️ ®️ ™️ 🔴 🟠 🟡 🟢 🔵 🟣
            ⚫ ⚪ 🟤 🔺 🔻 🔸 🔹 🔶 🔷 ⬆️ ⬇️ ⬅️ ➡️ ↩️ ↪️ 🔄 🔃 🔁 🔀 ▶️ ⏸️ ⏹️ ⏺️ ⏭️ ⏮️ 🔊 🔇 🔔 🔕 🎵 🎶 ♈ ♉
            ♊ ♋ ♌ ♍ ♎ ♏ ♐ ♑ ♒ ♓ ☮️ ☯️ ✝️ ☪️ 🕉️ ✡️ 🆗 🆕 🆒 🆓 🆙 🔝 🔜 🏁 🚩 🏳️ 🏴 🏳️‍🌈
        """)),
    )
}
