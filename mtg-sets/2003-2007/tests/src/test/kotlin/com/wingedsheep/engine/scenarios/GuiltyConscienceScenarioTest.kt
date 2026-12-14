package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.matchers.shouldBe

/**
 * Guilty Conscience — "Whenever enchanted creature deals damage, Guilty Conscience deals that much
 * damage to that creature."
 *
 * "That creature" is the one that dealt the damage: it stays so when the Aura moves in response,
 * and a creature that was blinked in response is a new object the Aura does nothing to (CR 400.7).
 */
class GuiltyConscienceScenarioTest : ScenarioTestBase() {
    init {
        // Attaches the one Aura in play to the target creature.
        cardRegistry.register(card("Move The Attachment") {
            manaCost = "{0}"
            typeLine = "Instant"
            spell {
                val creature = target(TargetFilter.Creature)
                effect = Effects.ForEachInGroup(
                    GroupFilter(GameObjectFilter.Enchantment),
                    Effects.AttachTargetEquipmentToCreature(EffectTarget.IterationEntity, creature)
                )
            }
        })

        fun TestGame.damageOn(name: String) =
            state.getEntity(findPermanent(name)!!)?.get<DamageComponent>()?.amount ?: 0

        /** The enchanted 3/3 connects, and the Aura's trigger is on the stack. */
        fun connected(response: String): TestGame {
            val game = scenario()
                .withPlayers("Alice", "Bob")
                .withCardOnBattlefield(1, "Trained Armodon")
                .withCardAttachedTo(1, "Guilty Conscience", "Trained Armodon")
                .withCardOnBattlefield(1, "Craw Wurm")
                .withCardInHand(1, response)
                .withLandsOnBattlefield(1, "Plains", 2)
                .withActivePlayer(1)
                .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                .build()
            game.passUntilPhase(Phase.COMBAT, Step.DECLARE_ATTACKERS)
            game.declareAttackers(mapOf("Trained Armodon" to 2)).error shouldBe null
            game.passUntilPhase(Phase.COMBAT, Step.COMBAT_DAMAGE)
            game.getLifeTotal(2) shouldBe 17
            game.state.stack.size shouldBe 1
            return game
        }

        test("the creature that dealt the damage takes it, even after the Aura moved in response") {
            val game = connected("Move The Attachment")
            game.castSpell(1, "Move The Attachment", game.findPermanent("Craw Wurm")!!).error shouldBe null
            game.resolveStack()
            withClue("3 damage kills the 3/3 that connected, not the Aura's new host") {
                game.isInGraveyard(1, "Trained Armodon") shouldBe true
                game.damageOn("Craw Wurm") shouldBe 0
                game.isOnBattlefield("Guilty Conscience") shouldBe true
            }
        }

        test("a creature blinked in response is a new object and takes nothing") {
            val game = connected("Momentary Blink")
            game.castSpell(1, "Momentary Blink", game.findPermanent("Trained Armodon")!!).error shouldBe null
            game.resolveStack()
            game.isOnBattlefield("Trained Armodon") shouldBe true
            game.damageOn("Trained Armodon") shouldBe 0
        }
    }
}
