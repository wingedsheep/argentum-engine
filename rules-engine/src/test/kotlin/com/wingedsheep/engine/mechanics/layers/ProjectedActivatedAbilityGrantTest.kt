package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * The vocabulary under Bludgeon Brawl, on inline cards:
 *
 *  - a [GrantActivatedAbility] *held in projection* — handed out by a layer-6 [GrantStaticAbility]
 *    inside a [CompositeStaticAbility] — is offered and activatable on its holder, and keeps riding
 *    the group's CR 613.6 locked set after the layer-4 part changes what the filter reads;
 *  - [AbilityCost.OwnManaValue] prices each holder at its own mana value in generic mana, and an
 *    object with no mana cost at {0} (CR 202.3a);
 *  - a "noncreature" group re-resolves after a later Layer-4 animation (CR 613.8a), so an animated
 *    artifact drops out of it.
 */
class ProjectedActivatedAbilityGrantTest : FunSpec({

    // "Each noncreature, non-Totem artifact is a Totem with '{X}: You gain 1 life,' where X is its mana value."
    val totemizer = card("Test Totemizer") {
        manaCost = "{2}"
        typeLine = "Enchantment"
        val pinged = grantedActivatedAbility {
            cost = AbilityCost.OwnManaValue
            effect = Effects.GainLife(1)
        }
        val group = GroupFilter(GameObjectFilter.Artifact.notCreature().notSubtype(com.wingedsheep.sdk.core.Subtype("Totem")))
        staticAbility {
            ability = CompositeStaticAbility(
                listOf(
                    GrantAdditionalTypesToGroup(filter = group, addSubtypes = listOf("Totem")),
                    GrantStaticAbility(GrantActivatedAbility(pinged, GroupFilter.source()), group),
                )
            )
        }
    }
    val pinged = (totemizer.staticAbilities.single() as CompositeStaticAbility).abilities
        .filterIsInstance<GrantStaticAbility>().single().ability.let { (it as GrantActivatedAbility).ability }
    val rock = card("Test Rock") { manaCost = "{3}"; typeLine = "Artifact" }
    val freeRock = card("Test Free Rock") { typeLine = "Artifact" }
    val animator = card("Test Animator") {
        manaCost = "{1}"
        typeLine = "Enchantment"
        staticAbility { ability = GrantCardType("CREATURE", GroupFilter(GameObjectFilter.Artifact)) }
    }

    // March of the Machines' Layer-4 half, and a creature-reading type effect (Maskwood Nexus's shape).
    val marcher = card("Test Marcher") {
        manaCost = "{3}"
        typeLine = "Enchantment"
        staticAbility { ability = GrantCardType("CREATURE", GroupFilter(GameObjectFilter.Artifact.notCreature())) }
    }
    val elfLord = card("Test Elf Lord") {
        manaCost = "{3}"
        typeLine = "Enchantment"
        staticAbility { ability = GrantAdditionalTypesToGroup(GroupFilter(GameObjectFilter.Creature), addSubtypes = listOf("Elf")) }
    }

    fun driver(): GameTestDriver = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(totemizer, rock, freeRock, animator, marcher, elfLord))
        initMirrorMatch(deck = Deck.of("Plains" to 60), startingLife = 20)
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.grantedOn(source: EntityId) = legalActions(activePlayer!!).filter {
        (it.action as? ActivateAbility)?.let { a -> a.sourceId == source && a.abilityId == pinged.id } == true
    }

    test("the holder is offered the projected grant, priced at its own mana value") {
        val d = driver()
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, "Test Totemizer")
        val rockId = d.putPermanentOnBattlefield(me, "Test Rock")
        val freeId = d.putPermanentOnBattlefield(me, "Test Free Rock")
        repeat(3) { d.putPermanentOnBattlefield(me, "Plains") }

        d.state.projectedState.hasSubtype(rockId, "Totem") shouldBe true
        d.grantedOn(rockId).single().manaCostString shouldBe "{3}"
        d.grantedOn(freeId).single().manaCostString shouldBe "{0}"

        d.submit(d.grantedOn(rockId).single().action).error shouldBe null
        if (d.state.pendingDecision != null) d.submitManaAutoPayOrDecline(me, autoPay = true)
        d.bothPass()
        d.getLifeTotal(me) shouldBe 21
    }

    test("with no grant source, nothing is offered") {
        val d = driver()
        val rockId = d.putPermanentOnBattlefield(d.activePlayer!!, "Test Rock")
        d.grantedOn(rockId) shouldBe emptyList()
    }

    test("a later animation removes the artifact from the noncreature group in every layer") {
        val d = driver()
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, "Test Totemizer")
        val rockId = d.putPermanentOnBattlefield(me, "Test Rock")
        d.putPermanentOnBattlefield(me, "Test Animator")

        d.state.projectedState.isCreature(rockId) shouldBe true
        d.state.projectedState.hasSubtype(rockId, "Totem") shouldBe false
        d.grantedOn(rockId) shouldBe emptyList()
    }

    test("an animation over a noncreature group still lands before an earlier creature-reading type effect") {
        val d = driver()
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, "Test Elf Lord")
        val rockId = d.putPermanentOnBattlefield(me, "Test Rock")
        d.putPermanentOnBattlefield(me, "Test Marcher")

        d.state.projectedState.isCreature(rockId) shouldBe true
        d.state.projectedState.hasSubtype(rockId, "Elf") shouldBe true
    }
})
