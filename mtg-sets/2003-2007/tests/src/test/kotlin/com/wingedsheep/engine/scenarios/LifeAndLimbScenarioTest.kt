package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.PlayLand
import com.wingedsheep.engine.state.components.player.ManaPoolComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.mtg.sets.definitions.mh2.cards.YavimayaCradleOfGrowth
import com.wingedsheep.mtg.sets.definitions.plc.cards.LifeAndLimb
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * Life and Limb — "All Forests and all Saprolings are 1/1 green Saproling creatures and Forest lands
 * in addition to their other types."
 */
class LifeAndLimbScenarioTest : FunSpec({
    val redSaproling = card("Red Saproling") {
        manaCost = "{R}"; typeLine = "Creature — Saproling"; power = 3; toughness = 3
    }
    val creatureWatcher = card("Creature Watcher") {
        manaCost = "{0}"; typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Creature).enters()
            effect = Effects.GainLife(1)
        }
    }
    val landWatcher = card("Land Watcher") {
        manaCost = "{0}"; typeLine = "Enchantment"
        triggeredAbility {
            trigger = Triggers.a(GameObjectFilter.Land).enters()
            effect = Effects.GainLife(5)
        }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(LifeAndLimb, YavimayaCradleOfGrowth, redSaproling, creatureWatcher, landWatcher))
        initMirrorMatch(Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.shouldBeSaprolingForest(id: EntityId) {
        val projected = state.projectedState
        projected.isCreature(id) shouldBe true
        projected.hasType(id, "LAND") shouldBe true
        projected.hasSubtype(id, "Forest") shouldBe true
        projected.hasSubtype(id, "Saproling") shouldBe true
        projected.getColors(id) shouldBe setOf("GREEN")
        projected.getPower(id) shouldBe 1
        projected.getToughness(id) shouldBe 1
    }

    test("Forests and Saprolings of every player become 1/1 green Saproling creatures and Forest lands") {
        val d = driver()
        val me = d.activePlayer!!
        val opponent = d.state.getOpponents(me).single()
        d.putPermanentOnBattlefield(me, "Life and Limb")
        d.shouldBeSaprolingForest(d.putLandOnBattlefield(me, "Forest"))
        d.shouldBeSaprolingForest(d.putLandOnBattlefield(opponent, "Forest"))
        d.shouldBeSaprolingForest(d.putCreatureOnBattlefield(opponent, redSaproling.name))

        val plains = d.putLandOnBattlefield(me, "Plains")
        d.state.projectedState.isCreature(plains) shouldBe false
        val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        d.state.projectedState.hasType(bears, "LAND") shouldBe false
    }

    test("a Saproling taps for green once it is no longer summoning sick") {
        val d = driver()
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, "Life and Limb")
        val saproling = d.putCreatureOnBattlefield(me, redSaproling.name)
        val tap = ActivateAbility(me, saproling, AbilityId.intrinsicMana('G'))
        (d.submit(tap).error != null) shouldBe true

        d.removeSummoningSickness(saproling)
        d.submitSuccess(tap)
        (d.state.getEntity(me)?.get<ManaPoolComponent>() ?: ManaPoolComponent()).green shouldBe 1
    }

    test("a Forest played enters as a creature and can't be tapped for mana that turn") {
        val d = driver()
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, "Life and Limb")
        d.putPermanentOnBattlefield(me, creatureWatcher.name)
        d.putPermanentOnBattlefield(me, landWatcher.name)
        val life = d.getLifeTotal(me)
        val forest = d.putCardInHand(me, "Forest")

        d.submitSuccess(PlayLand(me, forest))
        while (d.state.stack.isNotEmpty() || d.state.pendingDecision != null) {
            if (d.state.pendingDecision != null) d.autoResolveDecision() else d.bothPass()
        }

        d.getLifeTotal(me) shouldBe life + 6
        (d.submit(ActivateAbility(me, forest, AbilityId.intrinsicMana('G'))).error != null) shouldBe true
    }

    test("it waits for a newer Yavimaya that makes every land a Forest (CR 613.8)") {
        val d = driver()
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, "Life and Limb")
        val plains = d.putLandOnBattlefield(me, "Plains")
        val yavimaya = d.putLandOnBattlefield(me, "Yavimaya, Cradle of Growth")

        d.shouldBeSaprolingForest(plains)
        d.state.projectedState.hasSubtype(plains, "Plains") shouldBe true
        d.shouldBeSaprolingForest(yavimaya)
    }

    test("with a Saproling that only it makes a land, the two effects loop and apply by timestamp (CR 613.8b)") {
        val d = driver()
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, "Life and Limb")
        val plains = d.putLandOnBattlefield(me, "Plains")
        val saproling = d.putCreatureOnBattlefield(me, redSaproling.name)
        d.putLandOnBattlefield(me, "Yavimaya, Cradle of Growth")

        d.shouldBeSaprolingForest(saproling)
        d.state.projectedState.hasSubtype(plains, "Forest") shouldBe true
        d.state.projectedState.isCreature(plains) shouldBe false
    }
})
