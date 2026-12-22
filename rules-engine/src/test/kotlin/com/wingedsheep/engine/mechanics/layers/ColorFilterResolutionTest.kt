package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantColor
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.SetColors
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * A group that reads colours ("blue creatures can't be blocked") is picked once Layer 5 has settled
 * every object's colours, whether what it gets is an ability (Layer 6) or a restriction applied
 * after all layers (CR 613.11). An effect spanning several layers still keeps the group it had where
 * it first applied (CR 613.6).
 */
class ColorFilterResolutionTest : FunSpec({
    val white = GroupFilter(GameObjectFilter.Creature.withColor(Color.WHITE))
    val blue = GroupFilter(GameObjectFilter.Creature.withColor(Color.BLUE))

    fun enchantment(title: String, vararg statics: StaticAbility) = card("Color Filter $title") {
        manaCost = "{0}"; typeLine = "Enchantment"
        statics.forEach { static -> staticAbility { ability = static } }
    }

    val unblockableBlue = enchantment("Unblockable Blue", CantBeBlocked(blue))
    val vigilantWhite = enchantment("Vigilant White", GrantKeyword(Keyword.VIGILANCE, white))
    val pacifiedWhite = enchantment("Pacified White", CompositeStaticAbility(listOf(CantAttack(white), CantBlock(white))))
    val armedWhite = enchantment(
        "Armed White", CompositeStaticAbility(listOf(GrantKeyword(Keyword.FLYING, white), ModifyStats(1, 1, white)))
    )
    // Reads the very colour it changes: the group is the one Layer 5 found.
    val whiteTurnsBlue = enchantment(
        "White Turns Blue",
        CompositeStaticAbility(listOf(SetColors(setOf(Color.BLUE), white), GrantKeyword(Keyword.FLYING, white)))
    )
    val monoLock = enchantment("Mono Lock", CantBlock(GroupFilter(GameObjectFilter.Creature.monocolored())))
    val alsoBlue = enchantment("Also Blue", GrantColor(Color.BLUE, GroupFilter(GameObjectFilter.Creature)))

    fun dye(color: Color) = card("Color Filter Dye ${color.name}") {
        manaCost = "{0}"; typeLine = "Instant"
        spell { val t = target(TargetFilter.Creature); effect = Effects.ChangeColor(t, setOf(color)) }
    }
    val dyeWhite = dye(Color.WHITE)
    val dyeBlue = dye(Color.BLUE)
    val dyeGreen = dye(Color.GREEN)
    val monoSpell = card("Color Filter Mono Spell") {
        manaCost = "{0}"; typeLine = "Sorcery"
        spell { effect = Effects.CantBlockGroup(GroupFilter(GameObjectFilter.Creature.monocolored())) }
    }

    fun driver() = GameTestDriver().apply {
        registerCards(
            TestCards.all + listOf(
                unblockableBlue, vigilantWhite, pacifiedWhite, armedWhite, whiteTurnsBlue, monoLock, alsoBlue,
                dyeWhite, dyeBlue, dyeGreen, monoSpell
            )
        )
        initMirrorMatch(Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.cast(name: String, target: EntityId? = null) {
        val me = activePlayer!!
        castSpell(me, putCardInHand(me, name), listOfNotNull(target)).error shouldBe null
        bothPass()
    }

    test("blue creatures can't be blocked: a creature turned blue joins, one turned green leaves") {
        val d = driver()
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, unblockableBlue.name)
        val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        fun unblockable() = d.state.projectedState.hasKeyword(bears, AbilityFlag.CANT_BE_BLOCKED)
        unblockable() shouldBe false

        d.cast(dyeBlue.name, bears)
        unblockable() shouldBe true
        d.cast(dyeGreen.name, bears)
        unblockable() shouldBe false
    }

    test("a keyword granted to white creatures follows the colour, whichever effect is older") {
        listOf(true, false).forEach { grantFirst ->
            withClue("grant first: $grantFirst") {
                val d = driver()
                val me = d.activePlayer!!
                val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
                if (grantFirst) d.putPermanentOnBattlefield(me, vigilantWhite.name)
                d.cast(dyeWhite.name, bears)
                if (!grantFirst) d.putPermanentOnBattlefield(me, vigilantWhite.name)
                d.state.projectedState.hasKeyword(bears, Keyword.VIGILANCE) shouldBe true
            }
        }
    }

    test("one ability restricting both attacks and blocks follows the colour") {
        val d = driver()
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, pacifiedWhite.name)
        val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        d.state.projectedState.cantAttack(bears) shouldBe false

        d.cast(dyeWhite.name, bears)
        d.state.projectedState.cantAttack(bears) shouldBe true
        d.state.projectedState.cantBlock(bears) shouldBe true
        d.cast(dyeGreen.name, bears)
        d.state.projectedState.cantAttack(bears) shouldBe false
        d.state.projectedState.cantBlock(bears) shouldBe false
    }

    test("an ability granting a keyword and stats picks its group after Layer 5 for both") {
        val d = driver()
        val me = d.activePlayer!!
        d.putPermanentOnBattlefield(me, armedWhite.name)
        val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        d.cast(dyeWhite.name, bears)
        d.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe true
        d.state.projectedState.getPower(bears) shouldBe 3
    }

    test("an effect that changes the colour it reads keeps the group it started with") {
        val d = driver()
        val me = d.activePlayer!!
        val lions = d.putCreatureOnBattlefield(me, "Savannah Lions")
        d.putPermanentOnBattlefield(me, whiteTurnsBlue.name)
        d.state.projectedState.getColors(lions) shouldBe setOf(Color.BLUE.name)
        d.state.projectedState.hasKeyword(lions, Keyword.FLYING) shouldBe true
    }

    test("a creature that gains a second colour is no longer monocolored, for a static and a spell") {
        listOf(true, false).forEach { static ->
            withClue("static: $static") {
                val d = driver()
                val me = d.activePlayer!!
                val bears = d.putCreatureOnBattlefield(me, "Grizzly Bears")
                if (static) d.putPermanentOnBattlefield(me, monoLock.name) else d.cast(monoSpell.name)
                d.state.projectedState.cantBlock(bears) shouldBe true
                d.putPermanentOnBattlefield(me, alsoBlue.name)
                d.state.projectedState.cantBlock(bears) shouldBe false
            }
        }
    }
})
