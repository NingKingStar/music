package com.muses.player.core.search

import com.muses.player.core.search.http.SearchHttp
import com.muses.player.core.search.provider.arr
import com.muses.player.core.search.provider.str
import com.muses.player.core.search.provider.urlEncode
import kotlinx.serialization.json.JsonObject

fun interface SearchSuggestionProvider {
    suspend fun suggest(keyword: String): List<String>
}

class KuwoSearchSuggestionProvider(private val http: SearchHttp) : SearchSuggestionProvider {
    override suspend fun suggest(keyword: String): List<String> {
        val encoded = urlEncode(keyword)
        val response = http.getText(
            "https://tips.kuwo.cn/t.s?corp=kuwo&newver=3&p2p=1&notrace=0&c=mbox&w=$encoded&encoding=utf8&rformat=json",
            referer = "https://www.kuwo.cn/",
        )
        val payload = http.parseObject(response)
        check(payload.str("STATUS") == "OK") { "联想查询失败" }
        val items = checkNotNull(payload.arr("WORDITEMS")) { "联想响应缺少词句列表" }
        return items.mapNotNull { (it as? JsonObject)?.str("RELWORD") }
    }
}
