package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.mtg.sets.definitions.eve.cards.FangSkulkin
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.model.EntityId
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Fang Skulkin (EVE #168) — {2} Artifact Creature — Scarecrow 2/1.
 *
 *   {2}: Target black creature gains wither until end of turn.
 */
class FangSkulkinScenarioTest : ScenarioTestBase() {

    private val abilityId = FangSkulkin.activatedAbilities.first().id

    init {
        test("gives a black creature wither, which then deals combat damage as -1/-1 counters") {
            val game = scenario()
                .withPlayers("P1", "P2")
                .withCardOnBattlefield(1, "Fang Skulkin")
                .withCardOnBattlefield(1, "Walking Corpse")
                .withCardOnBattlefield(1, "Grizzly Bears")
                .withLandsOnBattlefield(1, "Mountain", 2)
                .withCardOnBattlefield(2, "Hill Giant")
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()

            val skulkin = game.findPermanent("Fang Skulkin")!!
            val corpse = game.findPermanent("Walking Corpse")!!
            val bears = game.findPermanent("Grizzly Bears")!!
            val giant = game.findPermanent("Hill Giant")!!
            fun grantTo(target: EntityId) = game.execute(
                ActivateAbility(
                    playerId = game.player1Id,
                    sourceId = skulkin,
                    abilityId = abilityId,
                    targets = listOf(ChosenTarget.Permanent(target)),
                )
            )

            withClue("Grizzly Bears isn't black") {
                grantTo(bears).error shouldNotBe null
            }

            grantTo(corpse).error shouldBe null
            game.resolveStack()
            game.state.projectedState.hasKeyword(corpse, Keyword.WITHER) shouldBe true

            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Walking Corpse" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_BLOCKERS)
            game.declareBlockers(mapOf("Hill Giant" to listOf("Walking Corpse"))).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.END_COMBAT)

            withClue("the Corpse's 2 damage became two -1/-1 counters on the Giant") {
                game.state.getEntity(giant)?.get<CountersComponent>()
                    ?.getCount(CounterType.MINUS_ONE_MINUS_ONE) shouldBe 2
                game.state.projectedState.getToughness(giant) shouldBe 1
            }
        }
    }
}
