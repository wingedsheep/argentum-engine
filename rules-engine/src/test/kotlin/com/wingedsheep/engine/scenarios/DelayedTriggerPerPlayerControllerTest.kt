package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.Outcome
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/**
 * A delayed trigger created inside a per-player `ForEach` is still controlled by the player who
 * controlled the creating ability (CR 603.7d, 603.7e, 603.7g), even though the loop rebinds
 * `Player.You` to each iterated player. "When each opponent casts their first spell of the game"
 * (Chancellor of the Annex) is one trigger per opponent, each watching that opponent, each yours.
 */
class DelayedTriggerPerPlayerControllerTest : FunSpec({
    // "When each opponent next casts a spell, you gain 5 life." `Player.You` at creation names the
    // iterated opponent (the watched caster); at resolution "you" is the trigger's controller.
    val watcher = card("Test Per-Opponent Watcher") {
        typeLine = "Artifact"
        activatedAbility {
            cost = Costs.Tap
            effect = Effects.ForEachPlayer(
                Player.EachOpponent,
                Effects.CreateDelayedTrigger(
                    trigger = Triggers.anyPlayer.casts(),
                    watchedTarget = EffectTarget.PlayerRef(Player.You),
                    expiry = DelayedTriggerExpiry.Never,
                    fireOnce = true,
                    effect = Effects.GainLife(DynamicAmount.Fixed(5)),
                )
            )
        }
    }

    fun setup(): Pair<GameTestDriver, List<EntityId>> {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + watcher)
        val players = d.initMultiplayer(List(3) { Deck.of("Mountain" to 40) })
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        return d to players
    }

    /** Pass priority around the table until the stack is empty. */
    fun GameTestDriver.resolveAll() {
        var guard = 0
        while (state.stack.isNotEmpty() && guard++ < 30) passPriority(state.priorityPlayerId!!)
    }

    /** [caster] casts Lightning Bolt at [target] once it has priority, and everything resolves. */
    fun GameTestDriver.boltFrom(caster: EntityId, target: EntityId) {
        var guard = 0
        while (state.priorityPlayerId != caster && guard++ < 5) passPriority(state.priorityPlayerId!!)
        val bolt = putCardInHand(caster, "Lightning Bolt")
        giveMana(caster, Color.RED, 1)
        castSpell(caster, bolt, listOf(target)).error shouldBe null
        resolveAll()
    }

    test("one trigger per opponent, each controlled by the activator and watching that opponent") {
        val (d, players) = setup()
        val (you, opp1, opp2) = players
        d.activePlayer shouldBe you
        val source = d.putPermanentOnBattlefield(you, watcher.name)
        val ability = d.cardRegistry.getCard(watcher.name)!!.script.activatedAbilities.single().id
        d.submit(ActivateAbility(you, source, ability)).outcome shouldBe Outcome.Done
        d.resolveAll()

        d.state.delayedTriggers.size shouldBe 2
        d.state.delayedTriggers.map { it.controllerId }.toSet() shouldBe setOf(you)
        d.state.delayedTriggers.map { it.watchedEntityId } shouldContainExactlyInAnyOrder listOf(opp1, opp2)
    }

    test("an opponent's cast fires only their trigger, the controller gains the life, and it fires once") {
        val (d, players) = setup()
        val (you, opp1, opp2) = players
        val source = d.putPermanentOnBattlefield(you, watcher.name)
        val ability = d.cardRegistry.getCard(watcher.name)!!.script.activatedAbilities.single().id
        d.submit(ActivateAbility(you, source, ability)).outcome shouldBe Outcome.Done
        d.resolveAll()

        // Your own spell is nobody's watched cast.
        d.boltFrom(you, opp2)
        d.getLifeTotal(you) shouldBe 20
        d.state.delayedTriggers.size shouldBe 2

        d.boltFrom(opp1, opp2)
        d.getLifeTotal(you) shouldBe 25
        d.getLifeTotal(opp1) shouldBe 20
        d.state.delayedTriggers.map { it.watchedEntityId } shouldBe listOf(opp2)

        // opp1's trigger is spent (CR 603.7b: no stated duration, so it triggers only once).
        d.boltFrom(opp1, opp2)
        d.getLifeTotal(you) shouldBe 25

        d.boltFrom(opp2, opp1)
        d.getLifeTotal(you) shouldBe 30
        d.getLifeTotal(opp2) shouldBe 11
        d.getLifeTotal(opp1) shouldBe 17
        d.state.delayedTriggers shouldBe emptyList()
    }
})
