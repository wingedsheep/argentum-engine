package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.state.components.battlefield.CastChoicesComponent
import com.wingedsheep.engine.state.components.battlefield.ChoiceValue
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.p02.cards.Piracy
import com.wingedsheep.mtg.sets.definitions.tsp.cards.GauntletOfPower
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Gauntlet of Power (TSP #255) — "Creatures of the chosen color get +1/+1. Whenever a basic land is
 * tapped for mana of the chosen color, its controller adds an additional one mana of that color."
 *
 * "Its controller" is what separates it from Caged Sun: when Piracy lets you tap an opponent's
 * Forest, that opponent gets the extra {G}, by hand and by auto-pay alike.
 */
class GauntletOfPowerScenarioTest : FunSpec({

    fun driver(): GameTestDriver {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(GauntletOfPower, Piracy))
        d.initMirrorMatch(deck = Deck.of("Grizzly Bears" to 40), startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d
    }

    /** A Gauntlet of Power under [player]'s control that chose [color] as it entered. */
    fun GameTestDriver.gauntlet(player: EntityId, color: Color) {
        val id = putPermanentOnBattlefield(player, "Gauntlet of Power")
        replaceState(state.updateEntity(id) {
            it.with(CastChoicesComponent(chosen = mapOf(ChoiceSlot.COLOR to ChoiceValue.ColorChoice(color))))
        })
    }

    fun GameTestDriver.castPiracy() {
        repeat(2) { putLandOnBattlefield(player1, "Island") }
        castSpell(player1, putCardInHand(player1, "Piracy")).error shouldBe null
        bothPass()
    }

    fun GameTestDriver.tapForMana(player: EntityId, land: EntityId) {
        val tap = legalActions(player).first { it.isManaAbility && (it.action as? ActivateAbility)?.sourceId == land }
        submit(tap.action).outcome shouldBe Outcome.Done
    }

    fun GameTestDriver.green(player: EntityId): Int =
        state.getEntity(player)?.get<ManaPoolComponent>()?.green ?: 0

    test("creatures of the chosen color get +1/+1, whoever controls them") {
        val d = driver()
        val opp = d.getOpponent(d.player1)
        val mine = d.putCreatureOnBattlefield(d.player1, "Grizzly Bears")
        val theirs = d.putCreatureOnBattlefield(opp, "Grizzly Bears")
        val white = d.putCreatureOnBattlefield(d.player1, "Savannah Lions")
        d.gauntlet(d.player1, Color.GREEN)

        val projected = d.state.projectedState
        listOf(mine, theirs).forEach { projected.getPower(it) shouldBe 3 }
        projected.getPower(white) shouldBe 1
    }

    test("a basic tapped for the chosen color adds one more; another color doesn't") {
        val d = driver()
        val forest = d.putLandOnBattlefield(d.player1, "Forest")
        val island = d.putLandOnBattlefield(d.player1, "Island")
        d.gauntlet(d.player1, Color.GREEN)

        d.tapForMana(d.player1, forest)
        d.tapForMana(d.player1, island)
        d.green(d.player1) shouldBe 2
        d.state.getEntity(d.player1)?.get<ManaPoolComponent>()?.blue shouldBe 1
    }

    test("auto-pay counts the bonus: one Forest casts a two-mana spell") {
        val d = driver()
        val forest = d.putLandOnBattlefield(d.player1, "Forest")
        d.gauntlet(d.player1, Color.GREEN)

        d.castSpell(d.player1, d.putCardInHand(d.player1, "Grizzly Bears")).error shouldBe null
        d.isTapped(forest) shouldBe true
        d.green(d.player1) shouldBe 0
    }

    test("tapping an opponent's Forest gives that opponent the extra mana") {
        val d = driver()
        val opp = d.getOpponent(d.player1)
        val forest = d.putLandOnBattlefield(opp, "Forest")
        d.gauntlet(d.player1, Color.GREEN)
        d.castPiracy()

        d.tapForMana(d.player1, forest)

        withClue("the Forest's controller") { d.green(opp) shouldBe 1 }
        val pool = d.state.getEntity(d.player1)!!.get<ManaPoolComponent>()!!
        withClue("the player who tapped it gets only the land's own mana") {
            pool.green + pool.restrictedMana.count { it.color == Color.GREEN } shouldBe 1
        }
    }

    test("auto-pay off an opponent's Forests doesn't spend their bonus, and still adds it for them") {
        val d = driver()
        val opp = d.getOpponent(d.player1)
        val first = d.putLandOnBattlefield(opp, "Forest")
        d.gauntlet(d.player1, Color.GREEN)
        d.castPiracy()

        withClue("one borrowed Forest is one mana, not two") {
            (d.castSpell(d.player1, d.putCardInHand(d.player1, "Grizzly Bears")).error != null) shouldBe true
        }
        val second = d.putLandOnBattlefield(opp, "Forest")
        d.castSpell(d.player1, d.findCardInHand(d.player1, "Grizzly Bears")!!).error shouldBe null
        listOf(first, second).forEach { d.isTapped(it) shouldBe true }
        d.green(opp) shouldBe 2
    }
})
