package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.bfz.cards.OracleOfDust
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AdditionalCostPayment
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Phyrexian Ingester — "Imprint — When this creature enters, you may exile target nontoken creature.
 * This creature gets +X/+Y, where X is the exiled creature card's power and Y is its toughness."
 */
class PhyrexianIngesterScenarioTest : FunSpec({

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        initMirrorMatch(deck = Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    /** Casts Phyrexian Ingester; each imprint trigger takes the next of [victims]. */
    fun GameTestDriver.castIngester(victims: List<EntityId>, accept: Boolean = true): EntityId {
        val inHand = putCardInHand(player1, "Phyrexian Ingester")
        giveMana(player1, Color.BLUE, 7)
        castSpell(player1, inHand).error shouldBe null

        val targets = ArrayDeque(victims)
        var steps = 0
        while ((pendingDecision != null || state.stack.isNotEmpty()) && steps++ < 20) {
            when (val decision = pendingDecision) {
                null -> bothPass()
                is ChooseTargetsDecision ->
                    submitTargetSelection(player1, listOf(targets.removeFirst())).error shouldBe null
                is YesNoDecision -> submitYesNo(player1, accept).error shouldBe null
                else -> error("unexpected decision $decision")
            }
        }
        targets.isEmpty() shouldBe true
        return findPermanent(player1, "Phyrexian Ingester")!!
    }

    fun GameTestDriver.stats(id: EntityId) =
        state.projectedState.getPower(id) to state.projectedState.getToughness(id)

    test("gets the exiled card's power and toughness, ignoring counters it had on the battlefield") {
        val d = driver()
        val spider = d.putCreatureOnBattlefield(d.player2, "Giant Spider")
        d.addComponent(spider, CountersComponent(mapOf(CounterType.PLUS_ONE_PLUS_ONE to 1)))
        d.stats(spider) shouldBe (3 to 5)

        val ingester = d.castIngester(listOf(spider))

        d.getExileCardNames(d.player2) shouldBe listOf("Giant Spider")
        withClue("3/3 plus Giant Spider's printed 2/4") { d.stats(ingester) shouldBe (5 to 7) }
    }

    test("declining the exile leaves a 3/3") {
        val d = driver()
        val wurm = d.putCreatureOnBattlefield(d.player2, "Craw Wurm")

        val ingester = d.castIngester(listOf(wurm), accept = false)

        d.findPermanent(d.player2, "Craw Wurm") shouldBe wurm
        d.stats(ingester) shouldBe (3 to 3)
    }

    test("a characteristic-defining ability keeps applying in exile, from its owner's perspective") {
        val d = driver()
        val squadron = d.putCreatureOnBattlefield(d.player2, "Battle Squadron")
        d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.putCreatureOnBattlefield(d.player2, "Hill Giant")

        val ingester = d.castIngester(listOf(squadron))
        withClue("Battle Squadron in exile counts its owner's two creatures") {
            d.stats(ingester) shouldBe (5 to 5)
        }

        d.putCreatureOnBattlefield(d.player2, "Craw Wurm")
        withClue("the bonus follows the exiled card's current values") { d.stats(ingester) shouldBe (6 to 6) }
    }

    test("a noncreature card that was a creature on the battlefield gives no bonus") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player2, "March of the Machines")
        val skiff = d.putPermanentOnBattlefield(d.player2, "Sky Skiff")
        d.state.projectedState.isCreature(skiff) shouldBe true

        val ingester = d.castIngester(listOf(skiff))

        d.getExileCardNames(d.player2) shouldBe listOf("Sky Skiff")
        withClue("a Vehicle card has printed power and toughness but isn't a creature card") {
            d.stats(ingester) shouldBe (3 to 3)
        }
    }

    test("the bonus ends when the card leaves exile") {
        val d = driver()
        val oracle = d.putCreatureOnBattlefield(d.player1, "Oracle of Dust")
        val wurm = d.putCreatureOnBattlefield(d.player2, "Craw Wurm")
        val ingester = d.castIngester(listOf(wurm))
        d.stats(ingester) shouldBe (9 to 7)

        d.giveColorlessMana(d.player1, 2)
        d.submit(
            ActivateAbility(
                playerId = d.player1,
                sourceId = oracle,
                abilityId = OracleOfDust.activatedAbilities.first().id,
                costPayment = AdditionalCostPayment(exiledCards = listOf(wurm)),
            )
        ).error shouldBe null

        d.getGraveyardCardNames(d.player2) shouldBe listOf("Craw Wurm")
        d.stats(ingester) shouldBe (3 to 3)
    }

    test("if the imprint resolves twice, both exiled cards count") {
        val d = driver()
        d.putPermanentOnBattlefield(d.player1, "Panharmonicon")
        val spider = d.putCreatureOnBattlefield(d.player2, "Giant Spider")
        val wurm = d.putCreatureOnBattlefield(d.player2, "Craw Wurm")

        val ingester = d.castIngester(listOf(spider, wurm))

        d.getExileCardNames(d.player2).toSet() shouldBe setOf("Giant Spider", "Craw Wurm")
        withClue("3/3 plus 2/4 plus 6/4") { d.stats(ingester) shouldBe (11 to 11) }
    }
})
