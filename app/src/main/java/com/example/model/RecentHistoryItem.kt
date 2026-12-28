package com.example.model

import org.json.JSONArray
import org.json.JSONObject

data class RecentHistoryItem(
    val kind: CatalogKind,
    val itemId: Int,
    val name: String,
    val timestampMs: Long = System.currentTimeMillis()
) {
    companion object {
        const val MAX_ITEMS = 16

        fun encodeList(list: List<RecentHistoryItem>): String {
            val arr = JSONArray()
            list.take(MAX_ITEMS).forEach { item ->
                arr.put(JSONObject().apply {
                    put("k", item.kind.name)
                    put("id", item.itemId)
                    put("n", item.name.take(50))
                    put("t", item.timestampMs)
                })
            }
            return arr.toString()
        }

        fun decodeList(raw: String?): List<RecentHistoryItem> {
            if (raw.isNullOrBlank()) return emptyList()
            return try {
                val arr = JSONArray(raw)
                val out = mutableListOf<RecentHistoryItem>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val kindName = o.optString("k", "")
                    val kind = CatalogKind.entries.firstOrNull { it.name == kindName } ?: continue
                    val id = o.optInt("id", 0)
                    if (id !in 1..500) continue
                    out.add(
                        RecentHistoryItem(
                            kind = kind,
                            itemId = id,
                            name = o.optString("n", "#$id"),
                            timestampMs = o.optLong("t", 0L)
                        )
                    )
                }
                out
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}

data class KeyboardSnippet(
    val id: String,
    val text: String,
    val isStarter: Boolean = false
) {
    companion object {
        val starters: List<KeyboardSnippet> = listOf(
            KeyboardSnippet("st_fa_1", "سلام، وقت بخیر!", true),
            KeyboardSnippet("st_fa_2", "ممنون از پیامتان 🙏", true),
            KeyboardSnippet("st_fa_3", "لطفاً جزئیات را ارسال کنید", true),
            KeyboardSnippet("st_en_1", "On my way!", true),
            KeyboardSnippet("st_en_2", "Thank you so much!", true)
        )

        fun encodeCustomList(list: List<KeyboardSnippet>): String {
            val arr = JSONArray()
            list.filterNot { it.isStarter }.take(20).forEach { s ->
                arr.put(JSONObject().apply {
                    put("id", s.id)
                    put("tx", s.text.take(120))
                })
            }
            return arr.toString()
        }

        fun decodeWithStarters(raw: String?): List<KeyboardSnippet> {
            if (raw.isNullOrBlank()) return starters
            return try {
                val arr = JSONArray(raw)
                val custom = mutableListOf<KeyboardSnippet>()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val tx = o.optString("tx", "").trim()
                    if (tx.isNotEmpty()) {
                        custom.add(KeyboardSnippet(o.optString("id", "sn_$i"), tx, isStarter = false))
                    }
                }
                custom + starters
            } catch (_: Exception) {
                starters
            }
        }
    }
}
