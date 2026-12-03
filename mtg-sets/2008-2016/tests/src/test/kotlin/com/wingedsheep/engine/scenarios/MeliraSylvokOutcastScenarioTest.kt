package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.SelectManaSourcesDecision
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Melira, Sylvok Outcast (NPH #115) — {1}{G} Legendary Creature — Human Scout 2/2.
 *
 *   You can't get poison counters.
 *   Creatures you control can't have -1/-1 counters put on them.
 *   Creatures your opponents control lose infect.
 *
 * Pins each static through the counter paths that reach it: an effect giving poison (Ichor Rats),
 * an effect putting a -1/-1 counter (Scar), wither combat damage, an enters-with counter (persist),
 * and proliferate — plus the layer-6 infect loss on the opponent's side only.
 */
class MeliraSylvokOutcastScenarioTest : ScenarioTestBase() {

    private fun count(game: TestGame, id: EntityId, type: CounterType): Int =
        game.state.getEntity(id)?.get<CountersComponent>()?.getCount(type) ?: 0

    init {
        test("opponents' creatures lose infect, so their damage is ordinary; yours keep it") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Melira, Sylvok Outcast")
                .withCardOnBattlefield(1, "Glistener Elf")
                .withCardOnBattlefield(2, "Plague Stinger")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val stinger = game.findPermanent("Plague Stinger")!!
            val elf = game.findPermanent("Glistener Elf")!!
            game.state.projectedState.hasKeyword(stinger, Keyword.INFECT) shouldBe false
            game.state.projectedState.hasKeyword(elf, Keyword.INFECT) shouldBe true

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Plague Stinger" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            game.getLifeTotal(1) shouldBe 19
            count(game, game.player1Id, CounterType.POISON) shouldBe 0
        }

        test("an effect gives every player a poison counter except Melira's controller") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Melira, Sylvok Outcast")
                .withCardInHand(1, "Ichor Rats")
                .withLandsOnBattlefield(1, "Swamp", 3)
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.castSpell(1, "Ichor Rats").error shouldBe null
            game.resolveStack()
            game.resolveStack()

            count(game, game.player1Id, CounterType.POISON) shouldBe 0
            count(game, game.player2Id, CounterType.POISON) shouldBe 1
        }

        test("a -1/-1 counter effect does nothing to your creature but still hits the opponent's") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Melira, Sylvok Outcast")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withCardsInHand(1, "Scar", 2)
                .withLandsOnBattlefield(1, "Swamp", 2)
                .withCardInLibrary(1, "Swamp")
                .withCardInLibrary(2, "Swamp")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val giant = game.findPermanent("Hill Giant")!!
            val wurm = game.findPermanent("Craw Wurm")!!

            game.castSpell(1, "Scar", giant).error shouldBe null
            game.resolveStack()
            count(game, giant, CounterType.MINUS_ONE_MINUS_ONE) shouldBe 0

            game.castSpell(1, "Scar", wurm).error shouldBe null
            game.resolveStack()
            count(game, wurm, CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
        }

        test("wither damage to your creature puts no -1/-1 counters on it") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Melira, Sylvok Outcast")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardOnBattlefield(2, "Boggart Ram-Gang")
                .withCardInLibrary(1, "Forest")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Boggart Ram-Gang" to 1)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Craw Wurm" to listOf("Boggart Ram-Gang"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            val wurm = game.findPermanent("Craw Wurm")
            wurm shouldNotBe null
            count(game, wurm!!, CounterType.MINUS_ONE_MINUS_ONE) shouldBe 0
            game.state.projectedState.getToughness(wurm) shouldBe 4
            game.isInGraveyard(2, "Boggart Ram-Gang") shouldBe true
        }

        test("a persist creature returns without its -1/-1 counter, so it persists again") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Melira, Sylvok Outcast")
                .withCardOnBattlefield(1, "Kitchen Finks")
                .withCardsInHand(1, "Lightning Bolt", 2)
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardInLibrary(1, "Mountain")
                .withCardInLibrary(2, "Mountain")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            repeat(2) { round ->
                val finks = game.findPermanent("Kitchen Finks")!!
                game.castSpell(1, "Lightning Bolt", finks).error shouldBe null
                repeat(3) { game.resolveStack() }
                val returned = game.findPermanent("Kitchen Finks")
                withClue("persist returns it after death ${round + 1}") { returned shouldNotBe null }
                count(game, returned!!, CounterType.MINUS_ONE_MINUS_ONE) shouldBe 0
            }
        }

        test("proliferate can't add poison to you or -1/-1 counters to your creatures; existing ones stay") {
            val game = scenario()
                .withPlayers("Player", "Opponent")
                .withCardOnBattlefield(1, "Melira, Sylvok Outcast")
                .withCardOnBattlefield(1, "Hill Giant")
                .withCardOnBattlefield(2, "Contagion Clasp")
                .withCardOnBattlefield(2, "Craw Wurm")
                .withLandsOnBattlefield(2, "Plains", 4)
                .withCardInLibrary(1, "Plains")
                .withCardInLibrary(2, "Plains")
                .withActivePlayer(2)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            val giant = game.findPermanent("Hill Giant")!!
            val wurm = game.findPermanent("Craw Wurm")!!
            game.state = game.state
                .updateEntity(game.player1Id) { it.with(CountersComponent(mapOf(CounterType.POISON to 2))) }
                .updateEntity(giant) { it.with(CountersComponent(mapOf(CounterType.MINUS_ONE_MINUS_ONE to 1))) }
                .updateEntity(wurm) { it.with(CountersComponent(mapOf(CounterType.MINUS_ONE_MINUS_ONE to 1))) }

            val clasp = game.findPermanent("Contagion Clasp")!!
            val abilityId = cardRegistry.getCard("Contagion Clasp")!!.activatedAbilities.first().id
            game.execute(ActivateAbility(game.player2Id, clasp, abilityId)).error shouldBe null
            if (game.getPendingDecision() is SelectManaSourcesDecision) {
                game.submitManaSourcesAutoPay()
            }
            game.resolveStack()
            game.selectCards(listOf(game.player1Id, giant, wurm)).error shouldBe null
            game.resolveStack()

            withClue("Melira keeps the counters already there but stops new ones") {
                count(game, game.player1Id, CounterType.POISON) shouldBe 2
                count(game, giant, CounterType.MINUS_ONE_MINUS_ONE) shouldBe 1
            }
            count(game, wurm, CounterType.MINUS_ONE_MINUS_ONE) shouldBe 2
        }
    }
}
