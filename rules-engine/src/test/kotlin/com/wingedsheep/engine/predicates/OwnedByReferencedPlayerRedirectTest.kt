package com.wingedsheep.engine.predicates

import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * `ControllerPredicate.OwnedByReferencedPlayer` read by the zone-change redirect path off the
 * replacement's host: `PlayerRef(You)` is the host's controller, `PlayerRef(EnchantedPlayer)` the
 * player the host Aura enchants (Wheel of Sun and Moon). An unresolvable reference fails closed.
 */
class OwnedByReferencedPlayerRedirectTest : FunSpec({

    fun exileIfOwnedBy(name: String, player: Player) = card(name) {
        manaCost = "{W}"
        typeLine = "Enchantment"
        replacementEffect(
            RedirectZoneChange(
                newDestination = Zone.EXILE,
                appliesTo = EventPattern.ZoneChangeEvent(
                    filter = GameObjectFilter.Any.ownedBy(EffectTarget.PlayerRef(player)),
                    to = Zone.GRAVEYARD,
                ),
            )
        )
    }

    val yours = exileIfOwnedBy("Owned-By-You Test Redirect", Player.You)
    val enchanted = exileIfOwnedBy("Owned-By-Enchanted Test Redirect", Player.EnchantedPlayer)

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all)
        registerCards(listOf(yours, enchanted))
        initMirrorMatch(Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.destroy(by: EntityId, target: EntityId) {
        val result = services.effectExecutorRegistry.execute(
            state, Effects.Destroy(EffectTarget.ContextTarget(0)),
            EffectContext(sourceId = null, controllerId = by, targets = listOf(ChosenTarget.Permanent(target)))
        )
        result.error shouldBe null
        replaceState(result.state)
    }

    fun GameTestDriver.attach(aura: EntityId, player: EntityId) =
        replaceState(state.updateEntity(aura) { it.with(AttachedToComponent(player)) })

    test("PlayerRef(You) is the host's controller") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.putPermanentOnBattlefield(me, yours.name)
        val mine = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val theirs = d.putCreatureOnBattlefield(opp, "Grizzly Bears")

        d.destroy(me, mine); d.destroy(me, theirs)

        d.state.getExile(me).contains(mine) shouldBe true
        d.state.getGraveyard(opp).contains(theirs) shouldBe true
    }

    test("PlayerRef(EnchantedPlayer) is the player the host Aura enchants, not its controller") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        val aura = d.putPermanentOnBattlefield(me, enchanted.name)
        d.attach(aura, opp)
        val mine = d.putCreatureOnBattlefield(me, "Grizzly Bears")
        val theirs = d.putCreatureOnBattlefield(opp, "Grizzly Bears")

        d.destroy(me, mine); d.destroy(me, theirs)

        d.state.getGraveyard(me).contains(mine) shouldBe true
        d.state.getExile(opp).contains(theirs) shouldBe true
    }

    test("an unattached host names no enchanted player and redirects nothing") {
        val d = driver(); val me = d.activePlayer!!; val opp = d.getOpponent(me)
        d.putPermanentOnBattlefield(me, enchanted.name)
        val theirs = d.putCreatureOnBattlefield(opp, "Grizzly Bears")

        d.destroy(me, theirs)

        d.state.getGraveyard(opp).contains(theirs) shouldBe true
    }
})
