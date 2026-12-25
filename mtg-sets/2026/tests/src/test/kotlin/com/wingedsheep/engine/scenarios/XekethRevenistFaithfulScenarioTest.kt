package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.AlternativeCostType
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import io.kotest.matchers.shouldBe

class XekethRevenistFaithfulScenarioTest : ScenarioTestBase() {
    init {
        val xeketh = "Xeketh, Revenist Faithful"

        test("only sea monster spells gain emerge and the sacrifice discounts generic mana") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, xeketh)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInHand(1, "Narwhal") // Whale, {2}{U}{U}
                .withCardInHand(1, "Hill Giant")
                .withLandsOnBattlefield(1, "Island", 2)
                .withLandsOnBattlefield(1, "Mountain", 1)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Swamp")
                .build()

            val offer = game.getLegalActions(1).single {
                (it.action as? CastSpell)?.alternativeCostType == AlternativeCostType.EMERGE
            }
            (offer.action as CastSpell).cardId shouldBe game.findCardsInHand(1, "Narwhal").single()
            offer.manaCostString shouldBe "{2}{U}{U}"
            offer.additionalCostInfo!!.costAfterSacrifice[game.findPermanent("Grizzly Bears")!!] shouldBe "{U}{U}"
            game.castSpellWithEmerge(1, "Narwhal", "Grizzly Bears").error shouldBe null
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.resolveStack()
            game.isOnBattlefield("Narwhal") shouldBe true
            game.handSize(1) shouldBe 3
            game.selectCards(game.findCardsInHand(1, "Forest")).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 2
            game.isInGraveyard(1, "Forest") shouldBe true
        }

        test("a kindred changeling spell gains emerge without triggering a creature entry") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, xeketh)
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withCardOnBattlefield(2, "Hill Giant")
                .withCardInHand(1, "Nameless Inversion")
                .withLandsOnBattlefield(1, "Swamp", 1)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Island")
                .build()

            val target = ChosenTarget.Permanent(game.findPermanent("Hill Giant")!!)
            game.castSpellWithEmerge(1, "Nameless Inversion", "Grizzly Bears", listOf(target)).error shouldBe null
            game.resolveStack()
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.isInGraveyard(2, "Hill Giant") shouldBe true
            game.librarySize(1) shouldBe 2
        }

        test("normal payment for a sea monster does not trigger the draw") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, xeketh)
                .withCardInHand(1, "Kraken Hatchling")
                .withLandsOnBattlefield(1, "Island", 1)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Swamp")
                .build()

            game.castSpell(1, "Kraken Hatchling").error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Kraken Hatchling") shouldBe true
            game.librarySize(1) shouldBe 2
            game.hasPendingDecision() shouldBe false
        }

        test("an emerging non-sea monster still triggers and its departure preserves the cast choice") {
            val game = scenario().withPlayers()
                .withCardOnBattlefield(1, xeketh)
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardInHand(1, "Drownyard Behemoth") // Printed emerge {7}{U}
                .withCardInHand(1, "Unsummon")
                .withLandsOnBattlefield(1, "Island", 3)
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(1, "Swamp")
                .build()

            game.castSpellWithEmerge(1, "Drownyard Behemoth", "Craw Wurm").error shouldBe null
            repeat(2) { game.passPriority().error shouldBe null }
            game.state.stack.size shouldBe 1
            game.castSpell(1, "Unsummon", game.findPermanent("Drownyard Behemoth")!!).error shouldBe null
            game.resolveStack()
            game.isInHand(1, "Drownyard Behemoth") shouldBe true
            game.handSize(1) shouldBe 3
            game.selectCards(game.findCardsInHand(1, "Drownyard Behemoth")).error shouldBe null
            game.resolveStack()
            game.handSize(1) shouldBe 2
        }
    }
}
