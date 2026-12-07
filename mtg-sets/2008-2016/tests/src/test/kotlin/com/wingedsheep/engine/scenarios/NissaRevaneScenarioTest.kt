package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CardsSelectedResponse
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.zen.cards.NissaRevane
import com.wingedsheep.mtg.sets.definitions.zen.cards.NissasChosen
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Nissa Revane (ZEN #170) — loyalty 2.
 *   +1: Search your library for a card named Nissa's Chosen, put it onto the battlefield, then shuffle.
 *   +1: You gain 2 life for each Elf you control.
 *   −7: Search your library for any number of Elf creature cards, put them onto the battlefield, then shuffle.
 *
 * The first +1 may only find Nissa's Chosen (another Elf in the library is not offered). The second
 * counts only Elves you control — not the opponent's, not your non-Elves. The −7 offers only Elf
 * creature cards and puts every chosen one onto the battlefield.
 */
class NissaRevaneScenarioTest : FunSpec({

    fun newGame(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(NissaRevane, NissasChosen))
        initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.putNissa(player: EntityId, loyalty: Int): EntityId {
        val nissa = putPermanentOnBattlefield(player, "Nissa Revane")
        addComponent(nissa, CountersComponent(mapOf(CounterType.LOYALTY to loyalty)))
        return nissa
    }

    fun GameTestDriver.loyalty(nissa: EntityId): Int =
        state.getEntity(nissa)?.get<CountersComponent>()?.getCount(CounterType.LOYALTY) ?: 0

    fun GameTestDriver.library(player: EntityId) = state.getZone(ZoneKey(player, Zone.LIBRARY))

    val abilities = NissaRevane.script.activatedAbilities

    test("first +1 finds only a card named Nissa's Chosen and puts it onto the battlefield") {
        val driver = newGame()
        val me = driver.activePlayer!!
        val nissa = driver.putNissa(me, 2)
        val chosen = driver.putCardOnTopOfLibrary(me, "Nissa's Chosen")
        val otherElf = driver.putCardOnTopOfLibrary(me, "Llanowar Elves")

        driver.submitSuccess(ActivateAbility(playerId = me, sourceId = nissa, abilityId = abilities[0].id))
        driver.bothPass()

        val decision = driver.pendingDecision
        decision.shouldBeInstanceOf<SelectCardsDecision>()
        withClue("only Nissa's Chosen is offered") { decision.options shouldBe listOf(chosen) }
        driver.submitDecision(me, CardsSelectedResponse(decision.id, listOf(chosen)))

        withClue("Nissa's Chosen entered the battlefield") { driver.getCreatures(me) shouldContain chosen }
        withClue("the other Elf stayed in the library") { driver.library(me) shouldContain otherElf }
        driver.loyalty(nissa) shouldBe 3
    }

    test("second +1 gains 2 life for each Elf you control") {
        val driver = newGame()
        val me = driver.activePlayer!!
        val opp = driver.getOpponent(me)
        val nissa = driver.putNissa(me, 2)
        driver.putPermanentOnBattlefield(me, "Llanowar Elves")
        driver.putPermanentOnBattlefield(me, "Nissa's Chosen")
        driver.putPermanentOnBattlefield(me, "Grizzly Bears")
        driver.putPermanentOnBattlefield(opp, "Llanowar Elves")
        val life = driver.getLifeTotal(me)

        driver.submitSuccess(ActivateAbility(playerId = me, sourceId = nissa, abilityId = abilities[1].id))
        driver.bothPass()

        withClue("two Elves you control -> 4 life; the opponent's Elf and your Bears don't count") {
            driver.getLifeTotal(me) shouldBe life + 4
        }
        driver.loyalty(nissa) shouldBe 3
    }

    test("−7 puts any number of Elf creature cards from your library onto the battlefield") {
        val driver = newGame()
        val me = driver.activePlayer!!
        val nissa = driver.putNissa(me, 7)
        val elfA = driver.putCardOnTopOfLibrary(me, "Llanowar Elves")
        val elfB = driver.putCardOnTopOfLibrary(me, "Nissa's Chosen")
        val bears = driver.putCardOnTopOfLibrary(me, "Grizzly Bears")

        driver.submitSuccess(ActivateAbility(playerId = me, sourceId = nissa, abilityId = abilities[2].id))
        driver.bothPass()

        val decision = driver.pendingDecision
        decision.shouldBeInstanceOf<SelectCardsDecision>()
        withClue("only the Elf creature cards are offered") {
            decision.options shouldContainExactlyInAnyOrder listOf(elfA, elfB)
        }
        driver.submitDecision(me, CardsSelectedResponse(decision.id, listOf(elfA, elfB)))

        withClue("both Elves entered the battlefield") {
            driver.getCreatures(me) shouldContainExactlyInAnyOrder listOf(elfA, elfB)
        }
        withClue("the non-Elf stayed in the library") {
            driver.library(me) shouldContain bears
            driver.library(me) shouldNotContain elfA
        }
        withClue("Nissa went to 0 loyalty and was put into the graveyard") {
            driver.getGraveyard(me) shouldContain nissa
        }
    }
})
