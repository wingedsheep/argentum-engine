package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.YesNoDecision
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.state.ZoneKey
import com.wingedsheep.engine.state.components.identity.PlayerComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.engine.view.ClientStateTransformer
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/** What the stack and a "you may" question say about the players and cards an ability is about. */
class AbilityTextNamingTest : FunSpec({

    val linked = card("Naming Scourge") {
        manaCost = "{0}"; typeLine = "Creature — Horror"; power = 1; toughness = 1
        triggeredAbility {
            trigger = Triggers.self.enters()
            linksTargetedPlayer = true
            effect = Effects.LoseLife(3, target(Targets.Player))
        }
        triggeredAbility {
            trigger = Triggers.self.leaves()
            effect = Effects.GainLife(3, EffectTarget.PlayerRef(Player.TargetedByLinkedAbility))
            description = "When this creature leaves the battlefield, that player gains 3 life."
        }
    }
    val gouger = card("Naming Gouger") {
        manaCost = "{0}"; typeLine = "Creature — Horror"; power = 1; toughness = 1
        triggeredAbility {
            trigger = Triggers.self.enters()
            target(TargetFilter.Creature)
            effect = Effects.Pipeline { exile(gather(CardSource.ChosenTargets), linkToSource = true) }
            description = "When this creature enters, exile target creature."
        }
    }
    val wall = card("Naming Wall") {
        manaCost = "{0}"; typeLine = "Creature — Wall"; power = 0; toughness = 5
        triggeredAbility {
            trigger = Triggers.you.discards()
            effect = Effects.MayPay(SacrificeSelfEffect, Effects.ReturnToHandFromGraveyard(EffectTarget.TriggeringEntity))
        }
    }
    val bolt = card("Naming Bolt") {
        manaCost = "{0}"; typeLine = "Sorcery"; oracleText = "Destroy target creature."
        spell { effect = Effects.Destroy(target(TargetFilter.Creature)) }
    }
    val purge = card("Naming Purge") {
        manaCost = "{0}"; typeLine = "Sorcery"; oracleText = "Discard your hand."
        spell { effect = Patterns.Hand.discardHand(EffectTarget.Controller) }
    }
    val later = card("Naming Later") {
        manaCost = "{0}"; typeLine = "Sorcery"; oracleText = "At the beginning of the next end step, draw a card."
        spell { effect = Effects.CreateDelayedTrigger(step = Step.END, effect = Effects.DrawCards(1)) }
    }
    val copies = card("Naming Copies") {
        manaCost = "{0}"; typeLine = "Sorcery"
        oracleText = "For each creature token on the battlefield, its controller creates a token that's a copy of that creature."
        spell {
            effect = Effects.ForEachInGroup(
                GroupFilter(GameObjectFilter.Creature.token()),
                Effects.CreateTokenCopyOfTarget(EffectTarget.IterationEntity)
            )
        }
    }

    fun game() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(linked, gouger, wall, bolt, purge, later, copies))
        initMirrorMatch(deck = Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.cast(name: String, target: EntityId? = null) =
        castSpell(activePlayer!!, putCardInHand(activePlayer!!, name), listOfNotNull(target))

    fun GameTestDriver.topText() = ClientStateTransformer(cardRegistry = cardRegistry, predicateEvaluator = PredicateEvaluator(cardRegistry = null))
        .transform(state, viewingPlayerId = activePlayer!!).cards.getValue(state.stack.last()).oracleText

    test("\"that player\" of a linked ability is named") {
        val d = game()
        val opponent = d.getOpponent(d.activePlayer!!)
        d.cast("Naming Scourge")
        d.bothPass()
        d.submitTargetSelection(d.activePlayer!!, listOf(opponent))
        d.bothPass()
        d.cast("Naming Bolt", d.state.getBattlefield().single())
        d.bothPass()
        val name = d.state.getEntity(opponent)!!.get<PlayerComponent>()!!.name
        d.topText() shouldBe "When this creature leaves the battlefield, that player ($name) gains 3 life."
    }

    test("a targeted ability's own sentence stands in for its steps") {
        val d = game()
        val bear = d.putCreatureOnBattlefield(d.getOpponent(d.activePlayer!!), "Grizzly Bears")
        d.cast("Naming Gouger")
        d.bothPass()
        d.submitTargetSelection(d.activePlayer!!, listOf(bear))
        d.topText() shouldBe "Exile target creature."
    }

    fun GameTestDriver.discardBesideAWall(): EntityId {
        val player = activePlayer!!
        putCreatureOnBattlefield(player, "Naming Wall")
        val hand = ZoneKey(player, Zone.HAND)
        val kept = state.getZone(hand).first()
        replaceState(state.getZone(hand).drop(1).fold(state) { s, id -> s.moveToZone(id, hand, ZoneKey(player, Zone.LIBRARY)) })
        cast("Naming Purge")
        bothPass()
        return kept
    }

    fun GameTestDriver.offer() = pendingDecision.shouldBeInstanceOf<YesNoDecision>().prompt

    test("the offer to return the discarded card names it, whatever kind of card it is") {
        val d = game()
        d.discardBesideAWall()
        d.bothPass()
        d.offer() shouldBe "You may sacrifice Naming Wall. If you do, return Forest from the graveyard to its owner's hand"
    }

    test("the offer to return a card that can't be found anymore says so") {
        for ((back, offer) in listOf(
            false to "nothing returns, because that card isn't in the graveyard",
            true to "nothing returns, because Forest has changed zones since",
        )) {
            val d = game()
            val card = d.discardBesideAWall()
            val graveyard = ZoneKey(d.activePlayer!!, Zone.GRAVEYARD)
            val exile = ZoneKey(d.activePlayer!!, Zone.EXILE)
            val gone = d.state.moveToZone(card, graveyard, exile)
            d.replaceState(if (back) gone.moveToZone(card, exile, graveyard) else gone)
            d.bothPass()
            d.offer() shouldBe "You may sacrifice Naming Wall. If you do, $offer"
        }
    }

    test("a spell whose generated text would leave out what it does shows its printed text") {
        val d = game()
        d.cast("Naming Later")
        d.topText() shouldBe later.oracleText
        d.bothPass()
        d.cast("Naming Copies")
        d.topText() shouldBe copies.oracleText
    }
})
