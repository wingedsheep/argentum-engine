package com.wingedsheep.engine.mechanics.targeting

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.state.components.battlefield.DamageComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * Protection from colored spells — "protection from spells that are one or more colors" (Emrakul,
 * the Aeons Torn). The quality is *a spell* that is *colored*: a colored spell can't target it and
 * its damage is prevented (CR 702.16b, 702.16e); a colorless spell, an ability of a colored
 * permanent, and a colored creature (no longer a spell once it resolved) all can.
 */
class ColoredSpellsProtectionTest : FunSpec({

    val warded = card("Test Aeons Ward") {
        manaCost = "{2}"
        typeLine = "Creature — Eldrazi"
        power = 2
        toughness = 2
        keywordAbility(KeywordAbility.Protection(ProtectionScope.ColoredSpells))
    }
    val colorlessBolt = card("Test Colorless Bolt") {
        manaCost = "{1}"
        typeLine = "Kindred Instant — Eldrazi"
        spell {
            val t = target(Targets.Any)
            effect = Effects.DealDamage(1, t)
        }
    }
    fun sweeper(name: String, cost: String) = card(name) {
        manaCost = cost
        typeLine = "Sorcery"
        spell {
            effect = Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature),
                Effects.DealDamage(1, EffectTarget.IterationEntity)
            )
        }
    }
    val redSweeper = sweeper("Test Red Sweeper", "{R}")
    val colorlessSweeper = sweeper("Test Colorless Sweeper", "{1}")
    val redPinger = card("Test Red Pinger") {
        manaCost = "{R}"
        typeLine = "Creature — Goblin"
        power = 1
        toughness = 1
        activatedAbility {
            cost = Costs.Mana("{1}")
            val t = target(Targets.Any)
            effect = Effects.DealDamage(1, t)
        }
    }

    fun driver() = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(warded, colorlessBolt, redSweeper, colorlessSweeper, redPinger))
        it.initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true, startingPlayer = 0)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }
    fun GameTestDriver.damage(id: EntityId) = state.getEntity(id)?.get<DamageComponent>()?.amount ?: 0
    fun GameTestDriver.offeredTargets(player: EntityId, matches: (com.wingedsheep.engine.core.GameAction) -> Boolean) =
        legalActions(player).first { matches(it.action) }.let { la ->
            la.targetRequirements?.firstOrNull()?.validTargets ?: la.validTargets.orEmpty()
        }

    test("a colored spell can't target it and doesn't offer it") {
        val d = driver()
        val ward = d.putCreatureOnBattlefield(d.player2, warded.name)
        val bear = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        val bolt = d.putCardInHand(d.player1, "Lightning Bolt")
        d.giveMana(d.player1, Color.RED, 1)
        val offered = d.offeredTargets(d.player1) { it is CastSpell && it.cardId == bolt }
        offered.contains(ward) shouldBe false
        offered.contains(bear) shouldBe true
        d.castSpell(d.player1, bolt, listOf(ward)).error shouldNotBe null
    }

    test("a colorless spell can target and damage it") {
        val d = driver()
        val ward = d.putCreatureOnBattlefield(d.player2, warded.name)
        val spell = d.putCardInHand(d.player1, colorlessBolt.name)
        d.giveColorlessMana(d.player1, 1)
        d.offeredTargets(d.player1) { it is CastSpell && it.cardId == spell }.contains(ward) shouldBe true
        d.castSpell(d.player1, spell, listOf(ward)).error shouldBe null
        d.bothPass()
        d.damage(ward) shouldBe 1
    }

    test("damage from a colored spell that doesn't target is prevented; a colorless one's isn't") {
        val d = driver()
        val ward = d.putCreatureOnBattlefield(d.player2, warded.name)
        val red = d.putCardInHand(d.player1, redSweeper.name)
        d.giveMana(d.player1, Color.RED, 1)
        d.castSpell(d.player1, red).error shouldBe null
        d.bothPass()
        d.damage(ward) shouldBe 0

        val colorless = d.putCardInHand(d.player1, colorlessSweeper.name)
        d.giveColorlessMana(d.player1, 1)
        d.castSpell(d.player1, colorless).error shouldBe null
        d.bothPass()
        d.damage(ward) shouldBe 1
    }

    test("an ability of a colored permanent can target and damage it") {
        val d = driver()
        val ward = d.putCreatureOnBattlefield(d.player2, warded.name)
        val pinger = d.putCreatureOnBattlefield(d.player1, redPinger.name)
        val abilityId = redPinger.script.activatedAbilities.single().id
        d.giveColorlessMana(d.player1, 1)
        d.submit(ActivateAbility(d.player1, pinger, abilityId, listOf(ChosenTarget.Permanent(ward)))).error shouldBe null
        d.bothPass()
        d.damage(ward) shouldBe 1
    }

    test("a colored creature on the battlefield can block it") {
        val d = driver()
        val ward = d.putCreatureOnBattlefield(d.player1, warded.name)
        d.removeSummoningSickness(ward)
        val bear = d.putCreatureOnBattlefield(d.player2, "Grizzly Bears")
        d.passPriorityUntil(Step.DECLARE_ATTACKERS)
        d.declareAttackers(d.player1, listOf(ward), d.player2).error shouldBe null
        d.passPriorityUntil(Step.DECLARE_BLOCKERS)
        d.declareBlockers(d.player2, mapOf(bear to listOf(ward))).error shouldBe null
    }
})
