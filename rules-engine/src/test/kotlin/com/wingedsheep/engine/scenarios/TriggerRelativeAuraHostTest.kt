package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ChooseTargetsDecision
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * Aura host filters read with the resolving effect's context, so a host filter may be
 * trigger-relative — "attached to a creature that shares a creature type with that creature"
 * (Reins of the Vinesteed). Covers both host-choosing paths:
 *  - `PutOntoBattlefieldAttachedToChosenEffect.hostFilter`, and
 *  - `MoveCollectionEffect.auraHostFilter`.
 * The dead creature's types are its last-known ones (a type it gained until end of turn counts).
 */
class TriggerRelativeAuraHostTest : ScenarioTestBase() {

    init {
        fun creature(name: String, subtypes: String) = card(name) {
            manaCost = "{1}"
            typeLine = "Creature — $subtypes"
            power = 1
            toughness = 1
        }
        cardRegistry.register(creature("Kin Elf Warrior", "Elf Warrior"))
        cardRegistry.register(creature("Kin Elf Druid", "Elf Druid"))
        cardRegistry.register(creature("Kin Bear", "Bear"))
        cardRegistry.register(creature("Kin Goblin", "Goblin"))

        // "When enchanted creature dies, return this card to the battlefield attached to a creature
        //  that shares a creature type with that creature."
        cardRegistry.register(card("Kin Reins") {
            manaCost = "{G}"
            typeLine = "Enchantment — Aura"
            auraTarget = TargetObject(filter = TargetFilter.Creature)
            staticAbility { ability = ModifyStats(1, 1) }
            triggeredAbility {
                trigger = Triggers.attached.dies()
                effect = Effects.PutOntoBattlefieldAttachedToChosen(
                    target = EffectTarget.Self,
                    hostFilter = GameObjectFilter.Creature.sharingCreatureTypeWith(EffectTarget.TriggeringEntity),
                )
            }
        })

        // "Whenever a creature you control dies, return all Aura cards from your graveyard to the
        //  battlefield attached to creatures that share a creature type with it."
        cardRegistry.register(card("Kin Altar") {
            manaCost = "{G}"
            typeLine = "Enchantment"
            triggeredAbility {
                trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dies()
                effect = Effects.Pipeline {
                    val auras = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Enchantment.withSubtype("Aura")))
                    moveTracked(
                        auras,
                        CardDestination.ToZone(Zone.BATTLEFIELD),
                        auraHostFilter = GameObjectFilter.Creature.sharingCreatureTypeWith(EffectTarget.TriggeringEntity),
                    )
                }
            }
        })

        // "Target creature becomes a Goblin in addition to its other types until end of turn."
        cardRegistry.register(card("Kin Mask") {
            manaCost = "{0}"
            typeLine = "Instant"
            spell {
                val t = target(TargetFilter.Creature)
                effect = Effects.AddSubtype("Goblin", t)
            }
        })

        fun board(vararg extra: Pair<Int, String>) = scenario()
            .withPlayers("Player1", "Player2")
            .withCardOnBattlefield(1, "Kin Elf Warrior")
            .withCardAttachedTo(1, "Kin Reins", "Kin Elf Warrior")
            .apply { extra.forEach { (p, n) -> withCardOnBattlefield(p, n) } }
            .withCardInHand(1, "Lightning Bolt")
            .withCardInHand(1, "Kin Mask")
            .withLandsOnBattlefield(1, "Mountain", 1)
            .withActivePlayer(1)
            .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
            .build()

        context("PutOntoBattlefieldAttachedToChosen hostFilter") {
            test("only creatures of any player sharing a type with the dead creature are offered") {
                val game = board(1 to "Kin Elf Druid", 1 to "Kin Bear", 2 to "Kin Goblin")
                game.castSpell(1, "Lightning Bolt", game.findPermanent("Kin Elf Warrior")!!).error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
                decision.legalTargets[0]!! shouldContainExactlyInAnyOrder listOf(game.findPermanent("Kin Elf Druid")!!)
                val druid = game.findPermanent("Kin Elf Druid")!!
                game.selectTargets(listOf(druid)).error shouldBe null
                val reins = game.findPermanent("Kin Reins")!!
                game.state.getEntity(reins)?.get<AttachedToComponent>()?.targetId shouldBe druid
            }

            test("the dead creature's last-known types count — a type it gained until end of turn") {
                val game = board(1 to "Kin Bear", 2 to "Kin Goblin")
                val warrior = game.findPermanent("Kin Elf Warrior")!!
                game.castSpell(1, "Kin Mask", warrior).error shouldBe null
                game.resolveStack()
                game.castSpell(1, "Lightning Bolt", warrior).error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
                withClue("it died a Goblin as well as an Elf Warrior") {
                    decision.legalTargets[0]!! shouldContainExactlyInAnyOrder listOf(game.findPermanent("Kin Goblin")!!)
                }
            }

            test("with no creature sharing a type, the Aura stays in the graveyard") {
                val game = board(1 to "Kin Bear")
                game.castSpell(1, "Lightning Bolt", game.findPermanent("Kin Elf Warrior")!!).error shouldBe null
                game.resolveStack()
                game.hasPendingDecision() shouldBe false
                game.isInGraveyard(1, "Kin Reins") shouldBe true
            }
        }

        context("MoveCollection auraHostFilter") {
            test("the trigger-relative filter narrows each Aura's hosts") {
                val game = scenario()
                    .withPlayers("Player1", "Player2")
                    .withCardOnBattlefield(1, "Kin Altar")
                    .withCardOnBattlefield(1, "Kin Elf Warrior")
                    .withCardOnBattlefield(1, "Kin Elf Druid")
                    .withCardOnBattlefield(1, "Kin Bear")
                    .withCardInGraveyard(1, "Kin Reins")
                    .withCardInHand(1, "Lightning Bolt")
                    .withLandsOnBattlefield(1, "Mountain", 1)
                    .withActivePlayer(1)
                    .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)
                    .build()
                game.castSpell(1, "Lightning Bolt", game.findPermanent("Kin Elf Warrior")!!).error shouldBe null
                game.resolveStack()

                val decision = game.getPendingDecision().shouldBeInstanceOf<ChooseTargetsDecision>()
                decision.legalTargets.values.flatten() shouldBe listOf(game.findPermanent("Kin Elf Druid")!!)
            }
        }
    }
}
