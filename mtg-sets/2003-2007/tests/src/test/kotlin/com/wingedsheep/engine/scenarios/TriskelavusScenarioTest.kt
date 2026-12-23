package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.DamageDealtEvent
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.tsp.cards.Triskelavus
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Triskelavus (TSP #266): its counters become flying Triskelavites, each of which sacrifices itself
 * to deal 1 damage as the source of that damage.
 */
class TriskelavusScenarioTest : ScenarioTestBase() {

    private val cardName = "Triskelavus"
    private val tokenName = "Triskelavite Token"
    private val makeToken = Triskelavus.activatedAbilities.single()
    private val ping = (makeToken.effect as CreateTokenEffect).activatedAbilities.single()

    private fun board(extraLands: Int) = scenario()
        .withPlayers("Alice", "Bob")
        .withCardInHand(1, cardName)
        .withLandsOnBattlefield(1, "Plains", 7 + extraLands)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    /** Cast it, so that it enters with its counters. */
    private fun TestGame.castIt(): EntityId {
        castSpell(1, cardName).error shouldBe null
        resolveStack()
        return findPermanent(cardName)!!
    }

    private fun TestGame.counters(id: EntityId): Int =
        state.getEntity(id)?.get<CountersComponent>()?.getCount(CounterType.PLUS_ONE_PLUS_ONE) ?: 0

    private fun TestGame.makeTriskelavite(source: EntityId) {
        execute(ActivateAbility(player1Id, source, makeToken.id)).error shouldBe null
        resolveStack()
    }

    private fun TestGame.sacrifice(token: EntityId, target: ChosenTarget): List<DamageDealtEvent> {
        execute(ActivateAbility(player1Id, token, ping.id, targets = listOf(target))).error shouldBe null
        withClue("the token is sacrificed as a cost") {
            state.getBattlefield().contains(token) shouldBe false
        }
        return resolveStack().flatMap { it.events }.filterIsInstance<DamageDealtEvent>()
    }

    init {
        test("it enters as a 4/4 flier and trades a counter for a flying artifact Triskelavite") {
            val game = board(extraLands = 1).build()
            val triskelavus = game.castIt()
            game.counters(triskelavus) shouldBe 3
            game.state.projectedState.getPower(triskelavus) shouldBe 4
            game.state.projectedState.getToughness(triskelavus) shouldBe 4
            game.state.projectedState.hasKeyword(triskelavus, Keyword.FLYING) shouldBe true

            game.execute(ActivateAbility(game.player1Id, triskelavus, makeToken.id)).error shouldBe null
            withClue("the counter is a cost, paid before the ability resolves") {
                game.counters(triskelavus) shouldBe 2
                game.isOnBattlefield(tokenName) shouldBe false
            }
            game.resolveStack()

            val token = game.findPermanent(tokenName)!!
            val projected = game.state.projectedState
            projected.getPower(token) shouldBe 1
            projected.getToughness(token) shouldBe 1
            projected.isCreature(token) shouldBe true
            projected.hasType(token, "ARTIFACT") shouldBe true
            projected.getSubtypes(token) shouldBe setOf("Triskelavite")
            projected.getColors(token) shouldBe emptySet()
            projected.hasKeyword(token, Keyword.FLYING) shouldBe true
        }

        test("without counters it survives as a 1/1 and can't make another token") {
            val game = board(extraLands = 4).build()
            val triskelavus = game.castIt()
            repeat(3) { game.makeTriskelavite(triskelavus) }

            game.findPermanents(tokenName).size shouldBe 3
            game.isOnBattlefield(cardName) shouldBe true
            game.state.projectedState.getToughness(triskelavus) shouldBe 1
            game.execute(ActivateAbility(game.player1Id, triskelavus, makeToken.id)).error shouldNotBe null
        }

        test("Triskelavites made this turn ping a player and a creature") {
            val game = board(extraLands = 2).withCardOnBattlefield(2, "Grizzly Bears").build()
            val triskelavus = game.castIt()
            repeat(2) { game.makeTriskelavite(triskelavus) }
            val (first, second) = game.findPermanents(tokenName)
            val bears = game.findPermanent("Grizzly Bears")!!

            game.sacrifice(first, ChosenTarget.Player(game.player2Id))
            game.getLifeTotal(2) shouldBe 19

            game.sacrifice(second, ChosenTarget.Permanent(bears))
            game.state.getEntity(bears)?.get<DamageComponent>()?.amount shouldBe 1
        }

        test("the sacrificed token is the source of the damage, with its last-known lifelink") {
            val game = board(extraLands = 1).withCardOnBattlefield(1, "Whip of Erebos").build()
            game.makeTriskelavite(game.castIt())
            val token = game.findPermanent(tokenName)!!

            game.sacrifice(token, ChosenTarget.Player(game.player2Id)).single().sourceId shouldBe token
            game.getLifeTotal(2) shouldBe 19
            game.getLifeTotal(1) shouldBe 21
        }
    }
}
