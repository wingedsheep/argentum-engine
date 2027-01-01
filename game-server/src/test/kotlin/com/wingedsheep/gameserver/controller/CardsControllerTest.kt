package com.wingedsheep.gameserver.controller

import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.registry.PrintingRegistry
import com.wingedsheep.mtg.sets.definitions.chk.cards.BudokaGardener
import com.wingedsheep.mtg.sets.definitions.por.PortalSet
import com.wingedsheep.mtg.sets.definitions.znr.cards.AgadeemsAwakening
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import org.springframework.http.HttpHeaders
import org.springframework.http.converter.json.JacksonJsonHttpMessageConverter
import tools.jackson.databind.JsonNode
import tools.jackson.databind.json.JsonMapper
import java.util.zip.GZIPInputStream

private fun HttpHeaders.contentEncoding() = getFirst(HttpHeaders.CONTENT_ENCODING)

class CardsControllerTest : FunSpec({

    val registry = CardRegistry().apply { register(PortalSet.cards.map { it.copy(setCode = "POR") }) }
    val controller = CardsController(registry, PrintingRegistry())

    test("a secondary face finds the whole card and never appears separately") {
        val cards = CardRegistry().apply { register(listOf(AgadeemsAwakening, BudokaGardener)) }
        val browse = CardsController(cards, PrintingRegistry())
        browse.getCards().map { it.name } shouldBe listOf("Agadeem's Awakening", "Budoka Gardener")

        val awakening = browse.search("undercrypt").cards.single()
        awakening.name shouldBe "Agadeem's Awakening"
        awakening.backFaceName shouldBe "Agadeem, the Undercrypt"
        awakening.backFaceImageUri shouldBe AgadeemsAwakening.backFace!!.metadata.imageUri
        awakening.isDoubleFaced shouldBe true

        val gardener = browse.search("dokai").cards.single()
        gardener.name shouldBe "Budoka Gardener"
        gardener.isDoubleFaced shouldBe false
        cards.getCard("Agadeem, the Undercrypt") shouldBe AgadeemsAwakening.backFace
        cards.getCard("Dokai, Weaver of Life") shouldBe BudokaGardener.flipSide
    }

    test("the catalog carries printed power and toughness, which pow/tou search reads") {
        val snake = controller.getCards().single { it.name == "Anaconda" }
        snake.power shouldBe "3"
        snake.toughness shouldBe "3"
    }

    test("pow/tou search filters the catalog by printed power") {
        val result = controller.search("pow=3 tou=3 t:snake")
        result.errors shouldBe emptyList()
        result.cards.map { it.name } shouldContain "Anaconda"
        controller.search("pow>=4 t:snake").cards.map { it.name } shouldNotContain "Anaconda"
    }

    test("the compressed catalog is the plain one, under the same revalidatable tag") {
        val plain = controller.catalog(null)
        val compressed = controller.catalog("gzip, br")
        plain.body shouldBe controller.getCards()
        plain.headers.contentEncoding() shouldBe null
        compressed.headers.contentEncoding() shouldBe "gzip"
        compressed.headers.eTag shouldBe plain.headers.eTag
        compressed.headers.cacheControl shouldBe "no-cache"

        val json = GZIPInputStream((compressed.body as ByteArray).inputStream()).use { JsonMapper().readTree(it) }
        json.values().map { it["name"].asString() } shouldBe controller.getCards().map { it.name }
    }

    test("the catalog leaves out the search engine's own working fields") {
        val json = JacksonJsonHttpMessageConverter().mapper.valueToTree<JsonNode>(controller.getCards().first())
        json.has("name") shouldBe true
        json.has("view") shouldBe false
        json.has("printedNames") shouldBe false
    }

    test("a different catalog gets a different tag") {
        val other = CardRegistry().apply { register(listOf(BudokaGardener)) }
        CardsController(other, PrintingRegistry()).catalog("gzip").headers.eTag shouldNotBe controller.catalog("gzip").headers.eTag
    }
})
