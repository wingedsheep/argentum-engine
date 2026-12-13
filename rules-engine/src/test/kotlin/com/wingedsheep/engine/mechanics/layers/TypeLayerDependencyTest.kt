package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.scripting.AnimateLandGroup
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.SetLandTypesForGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * CR 613.8 inside Layer 4: a type-changing effect whose objects, or whose existence, another
 * type-changing effect would change waits for it; otherwise, and in a loop, timestamps decide.
 */
class TypeLayerDependencyTest : FunSpec({
    fun lands(subtype: String) = GroupFilter(GameObjectFilter.Land.withSubtype(subtype))

    val livingForests = card("Type Layer Living Forests") {
        manaCost = "{0}"; typeLine = "Enchantment"
        staticAbility { ability = AnimateLandGroup(lands("Forest"), 1, 1, colors = setOf(Color.BLACK)) }
    }
    val forestCradle = card("Type Layer Forest Cradle") {
        typeLine = "Land"
        staticAbility { ability = GrantAdditionalTypesToGroup(GroupFilter.AllLands, addSubtypes = listOf("Forest")) }
    }
    val moon = card("Type Layer Moon") {
        manaCost = "{0}"; typeLine = "Enchantment"
        staticAbility { ability = SetLandTypesForGroup(GroupFilter(GameObjectFilter.NonbasicLand), setOf("Mountain")) }
    }
    val forestsToPlains = card("Type Layer Forests To Plains") {
        manaCost = "{0}"; typeLine = "Enchantment"
        staticAbility { ability = SetLandTypesForGroup(lands("Forest"), setOf("Plains")) }
    }
    val plainsToForests = card("Type Layer Plains To Forests") {
        manaCost = "{0}"; typeLine = "Enchantment"
        staticAbility { ability = SetLandTypesForGroup(lands("Plains"), setOf("Forest")) }
    }
    val elvenCreatures = card("Type Layer Elven Creatures") {
        manaCost = "{0}"; typeLine = "Enchantment"
        staticAbility { ability = GrantAdditionalTypesToGroup(GroupFilter.AllCreatures, addSubtypes = listOf("Elf")) }
    }
    val hastyForests = card("Type Layer Hasty Forests") {
        manaCost = "{0}"; typeLine = "Enchantment"
        staticAbility { ability = GrantKeyword(Keyword.HASTE, lands("Forest")) }
    }
    val conditionalElves = card("Type Layer Conditional Elves") {
        manaCost = "{0}"; typeLine = "Enchantment"
        staticAbility {
            ability = ConditionalStaticAbility(
                GrantAdditionalTypesToGroup(GroupFilter.AllCreatures, addSubtypes = listOf("Elf")),
                Conditions.YouControl(GameObjectFilter.Land.withSubtype("Forest"))
            )
        }
    }
    val greenArbor = card("Type Layer Arbor") {
        manaCost = "{G}"; typeLine = "Land Creature — Forest Dryad"; power = 1; toughness = 1
    }

    fun driver() = GameTestDriver().apply {
        registerCards(
            TestCards.all + listOf(
                livingForests, forestCradle, moon, forestsToPlains, plainsToForests, elvenCreatures, hastyForests,
                conditionalElves, greenArbor
            )
        )
        initMirrorMatch(Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    for (animationFirst in listOf(true, false)) {
        test("a subtype-reading group waits for the effect that gives the subtype (group first: $animationFirst)") {
            val d = driver()
            val me = d.activePlayer!!
            val plains = d.putLandOnBattlefield(me, "Plains")
            if (animationFirst) d.putPermanentOnBattlefield(me, livingForests.name)
            d.putLandOnBattlefield(me, forestCradle.name)
            if (!animationFirst) d.putPermanentOnBattlefield(me, livingForests.name)

            d.state.projectedState.isCreature(plains) shouldBe true
            d.state.projectedState.getPower(plains) shouldBe 1
        }

        test("a chain of dependencies applies in order (reader first: $animationFirst)") {
            val d = driver()
            val me = d.activePlayer!!
            val plains = d.putLandOnBattlefield(me, "Plains")
            // Elves reads creatures, which the animation makes of this Forest; the animation reads
            // Forests, which the land makes of the Plains.
            d.putLandOnBattlefield(me, "Forest")
            val order = listOf(elvenCreatures.name, livingForests.name, forestCradle.name)
            (if (animationFirst) order else order.reversed()).forEach { d.putPermanentOnBattlefield(me, it) }

            d.state.projectedState.hasSubtype(plains, "Elf") shouldBe true
        }

        test("setting a land's type takes away its type-changing ability (the land first: $animationFirst)") {
            val d = driver()
            val me = d.activePlayer!!
            val plains = d.putLandOnBattlefield(me, "Plains")
            if (animationFirst) d.putLandOnBattlefield(me, forestCradle.name)
            d.putPermanentOnBattlefield(me, moon.name)
            if (!animationFirst) d.putLandOnBattlefield(me, forestCradle.name)

            d.state.projectedState.hasSubtype(plains, "Forest") shouldBe false
        }

        test("a group stops holding what another effect takes out of it (group first: $animationFirst)") {
            val d = driver()
            val me = d.activePlayer!!
            val forest = d.putLandOnBattlefield(me, "Forest")
            val order = listOf(livingForests.name, forestsToPlains.name)
            (if (animationFirst) order else order.reversed()).forEach { d.putPermanentOnBattlefield(me, it) }

            d.state.projectedState.hasSubtype(forest, "Plains") shouldBe true
            d.state.projectedState.isCreature(forest) shouldBe false
        }
    }

    test("two effects that feed each other loop and apply in timestamp order") {
        val d = driver()
        val me = d.activePlayer!!
        val forest = d.putLandOnBattlefield(me, "Forest")
        val plains = d.putLandOnBattlefield(me, "Plains")
        d.putPermanentOnBattlefield(me, forestsToPlains.name)
        d.putPermanentOnBattlefield(me, plainsToForests.name)

        for (land in listOf(forest, plains)) {
            d.state.projectedState.hasSubtype(land, "Forest") shouldBe true
            d.state.projectedState.hasSubtype(land, "Plains") shouldBe false
        }
    }

    test("an effect whose condition reads a type waits for the effect that changes it") {
        val d = driver()
        val me = d.activePlayer!!
        val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        d.putPermanentOnBattlefield(me, conditionalElves.name)
        d.putLandOnBattlefield(me, "Plains")
        d.state.projectedState.hasSubtype(bears, "Elf") shouldBe false

        d.putLandOnBattlefield(me, forestCradle.name)
        d.state.projectedState.hasSubtype(bears, "Elf") shouldBe true
    }

    test("a later layer's subtype-reading group sees the types Layer 4 gave") {
        val d = driver()
        val me = d.activePlayer!!
        val plains = d.putLandOnBattlefield(me, "Plains")
        d.putPermanentOnBattlefield(me, hastyForests.name)
        d.state.projectedState.hasKeyword(plains, Keyword.HASTE) shouldBe false

        d.putLandOnBattlefield(me, forestCradle.name)
        d.state.projectedState.hasKeyword(plains, Keyword.HASTE) shouldBe true
    }

    test("an animated land's new color replaces the one it had (CR 105.3)") {
        val d = driver()
        val me = d.activePlayer!!
        val arbor = d.putCreatureOnBattlefield(me, greenArbor.name)
        d.state.projectedState.getColors(arbor) shouldBe setOf("GREEN")

        d.putPermanentOnBattlefield(me, livingForests.name)
        d.state.projectedState.getColors(arbor) shouldBe setOf("BLACK")
    }
})
