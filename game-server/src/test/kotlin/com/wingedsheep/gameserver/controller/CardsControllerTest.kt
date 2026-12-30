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
})
