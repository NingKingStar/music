package com.muses.player.core.search

import com.muses.player.core.search.http.SearchHttp
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class SearchSuggestionProviderTest {
    @Test fun `保留服务返回的词句及顺序并正确编码关键词`() = runTest {
        val client = HttpClient(MockEngine { request ->
            assertEquals("tips.kuwo.cn", request.url.host)
            assertEquals("窗外的麻雀 & 另一个词", request.url.parameters["w"])
            respond("""{"STATUS":"OK","WORDITEMS":[{"RELWORD":"窗外的麻雀 在电线杆上多嘴"},{"RELWORD":"窗外的麻雀"},{"TAG_DESC":"忽略标签"},42]}""")
        })
        client.use {
            assertEquals(
                listOf("窗外的麻雀 在电线杆上多嘴", "窗外的麻雀"),
                KuwoSearchSuggestionProvider(SearchHttp(it)).suggest("窗外的麻雀 & 另一个词"),
            )
        }
    }

    @Test fun `空列表允许缓存而错误状态传播为失败`() = runTest {
        val client = HttpClient(MockEngine { request ->
            respond(if (request.url.parameters["w"] == "空") """{"STATUS":"OK","WORDITEMS":[]}""" else """{"STATUS":"ERROR"}""")
        })
        client.use {
            val provider = KuwoSearchSuggestionProvider(SearchHttp(it))
            assertEquals(emptyList(), provider.suggest("空"))
            assertFailsWith<IllegalStateException> { provider.suggest("失败") }
        }
    }
}
