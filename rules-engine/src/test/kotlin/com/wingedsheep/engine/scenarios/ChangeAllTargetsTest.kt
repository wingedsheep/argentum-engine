package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.core.CastSpell
import com.wingedsheep.engine.core.PaymentStrategy
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.engine.state.components.stack.TargetsComponent
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ChangedTargets
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * "Change the target of target spell that targets only …" — `targetsOnly(filter)`
 * (`CardPredicate.TargetsMatching.only`) with `ChangedTargets.ALL`.
 *
 * CR 115.9c: "targets only" counts the different objects and players chosen, however often and
 * legal or not. CR 115.7a: every target changes to another legal target, or none does.
 */
class ChangeAllTargetsTest : FunSpec({

    fun redirector(cardName: String, to: EffectTarget?) = card(cardName) {
        manaCost = "{3}"
        typeLine = "Artifact Creature — Construct"
        power = 1
        toughness = 4
        activatedAbility {
            cost = Costs.Free
            target(TargetFilter.SpellOnStack.targetsOnly(GameObjectFilter.Creature))
            effect = Effects.ChangeTarget(to = to, changes = ChangedTargets.ALL)
        }
    }

    val chooser = redirector("Open Redirector", to = null)
    val magnet = redirector("Magnet Redirector", to = EffectTarget.Self)

    val hexproofBear = card("Hexproof Bear") {
        manaCost = "{1}{G}"
        typeLine = "Creature — Bear"
        power = 2
        toughness = 2
        keywords(Keyword.HEXPROOF)
    }
    val goblin = card("Plain Goblin") {
        manaCost = "{R}"
        typeLine = "Creature — Goblin"
        power = 1
        toughness = 1
    }

    /** Two instances of "target" with different requirements: any creature, and a nonartifact one. */
    val twoNotes = card("Two Notes") {
        manaCost = "{R}"
        typeLine = "Instant"
        spell {
            val any = target(TargetFilter.Creature)
            val living = target(TargetFilter(GameObjectFilter.Creature.nonartifact()))
            effect = Effects.ModifyStats(1, 0, any) then Effects.ModifyStats(1, 0, living)
        }
    }
    val creatureAndPlayer = card("Creature and Player") {
        manaCost = "{R}"
        typeLine = "Instant"
        spell {
            val c = target(TargetFilter.Creature)
            val p = target(Targets.Player)
            effect = Effects.ModifyStats(1, 0, c) then Effects.LoseLife(1, p)
        }
    }

    val redirectSpell = card("Redirect Spell") {
        manaCost = "{R}"
        typeLine = "Instant"
        spell {
            target(TargetFilter.SpellOnStack.withSingleTarget())
            effect = Effects.ChangeTarget()
        }
    }

    class Board(val d: GameTestDriver, val me: EntityId, val opponent: EntityId, val redirector: EntityId)

    fun board(redirector: CardDefinition): Board {
        val d = GameTestDriver()
        d.registerCards(TestCards.all + listOf(chooser, magnet, hexproofBear, goblin, twoNotes, creatureAndPlayer, redirectSpell))
        d.initMirrorMatch(deck = Deck.of("Island" to 40), skipMulligans = true, startingPlayer = 0)
        d.passPriorityUntil(Step.PRECOMBAT_MAIN)
        // The redirector is the non-active player's; the active player casts.
        return Board(d, d.player2, d.player1, d.putPermanentOnBattlefield(d.player2, redirector.name))
    }

    fun Board.cast(spell: String, vararg targets: ChosenTarget): EntityId {
        val id = d.putCardInHand(opponent, spell)
        d.giveMana(opponent, Color.RED, 1)
        d.submit(CastSpell(opponent, id, targets.toList(), paymentStrategy = PaymentStrategy.FromPool)).error shouldBe null
        d.passPriority(opponent)
        return id
    }

    fun Board.redirect(spell: EntityId, card: CardDefinition) = d.submit(
        ActivateAbility(me, redirector, card.activatedAbilities.single().id, targets = listOf(ChosenTarget.Spell(spell)))
    )

    fun Board.targetsOf(spell: EntityId) = d.state.getEntity(spell)!!.get<TargetsComponent>()!!.targets

    test("targetsOnly: one creature named by every target qualifies; a second creature or a player doesn't") {
        val b = board(chooser)
        val bears = b.d.putCreatureOnBattlefield(b.opponent, "Grizzly Bears")
        val other = b.d.putCreatureOnBattlefield(b.opponent, goblin.name)

        val mixed = b.cast(twoNotes.name, ChosenTarget.Permanent(bears), ChosenTarget.Permanent(other))
        b.redirect(mixed, chooser).error shouldNotBe null
        b.d.passPriority(b.me)

        val withPlayer = b.cast(creatureAndPlayer.name, ChosenTarget.Permanent(bears), ChosenTarget.Player(b.me))
        b.redirect(withPlayer, chooser).error shouldNotBe null
        b.d.passPriority(b.me)

        val same = b.cast(twoNotes.name, ChosenTarget.Permanent(bears), ChosenTarget.Permanent(bears))
        b.redirect(same, chooser).error shouldBe null
    }

    test("a chosen new target must be legal for every target, and all of them change") {
        val b = board(chooser)
        val bears = b.d.putCreatureOnBattlefield(b.opponent, "Grizzly Bears")
        val other = b.d.putCreatureOnBattlefield(b.opponent, goblin.name)
        val spell = b.cast(twoNotes.name, ChosenTarget.Permanent(bears), ChosenTarget.Permanent(bears))

        b.redirect(spell, chooser).error shouldBe null
        b.d.bothPass()

        withClue("the redirector is an artifact, so it can't fill the nonartifact target") {
            (b.d.state.pendingDecision as SelectCardsDecision).options shouldBe listOf(other)
        }
        b.d.submitCardSelection(b.me, listOf(other)).error shouldBe null
        b.targetsOf(spell) shouldBe List(2) { ChosenTarget.Permanent(other) }
    }

    test("CR 115.7a: a named object that can't fill every target changes none of them") {
        val b = board(magnet)
        val bears = b.d.putCreatureOnBattlefield(b.opponent, "Grizzly Bears")
        val spell = b.cast(twoNotes.name, ChosenTarget.Permanent(bears), ChosenTarget.Permanent(bears))

        b.redirect(spell, magnet).error shouldBe null
        b.d.bothPass()

        b.d.state.pendingDecision shouldBe null
        b.targetsOf(spell) shouldBe List(2) { ChosenTarget.Permanent(bears) }
    }

    test("the choice leaves out what the spell's controller couldn't target") {
        val b = board(chooser)
        val bears = b.d.putCreatureOnBattlefield(b.opponent, "Grizzly Bears")
        val mine = b.d.putCreatureOnBattlefield(b.me, hexproofBear.name)
        val theirs = b.d.putCreatureOnBattlefield(b.opponent, hexproofBear.name)
        val spell = b.cast("Lightning Bolt", ChosenTarget.Permanent(bears))

        b.redirect(spell, chooser).error shouldBe null
        b.d.bothPass()

        val options = (b.d.state.pendingDecision as SelectCardsDecision).options
        (mine in options) shouldBe false
        (theirs in options) shouldBe true
    }

    test("a counterspell can be turned onto the redirecting spell, which is still on the stack") {
        val b = board(chooser)
        val bears = b.d.putCreatureOnBattlefield(b.opponent, "Grizzly Bears")
        val growth = b.cast(twoNotes.name, ChosenTarget.Permanent(bears), ChosenTarget.Permanent(bears))
        val counter = b.d.putCardInHand(b.me, "Counterspell")
        b.d.giveMana(b.me, Color.BLUE, 2)
        b.d.castSpellWithTargets(b.me, counter, listOf(ChosenTarget.Spell(growth))).error shouldBe null
        b.d.passPriority(b.me)
        val swerve = b.d.putCardInHand(b.opponent, redirectSpell.name)
        b.d.giveMana(b.opponent, Color.RED, 1)
        b.d.castSpellWithTargets(b.opponent, swerve, listOf(ChosenTarget.Spell(counter))).error shouldBe null
        b.d.bothPass()

        withClue("not the counterspell itself (CR 115.5), and not its current target") {
            (b.d.state.pendingDecision as SelectCardsDecision).options shouldBe listOf(swerve)
        }
        b.d.submitCardSelection(b.opponent, listOf(swerve)).error shouldBe null
        b.targetsOf(counter) shouldBe listOf(ChosenTarget.Spell(swerve))
        repeat(2) { b.d.bothPass() }

        withClue("the counterspell's target is gone, so the pump resolves") {
            b.d.state.projectedState.getPower(bears) shouldBe 4
        }
    }

    test("CR 115.7f: a division stays with the target it was announced for") {
        val b = board(magnet)
        val bears = b.d.putCreatureOnBattlefield(b.opponent, "Grizzly Bears")
        val spell = b.cast("Lightning Bolt", ChosenTarget.Permanent(bears))
        // A division onto one target, as an announced "divided as you choose" spell records it.
        b.d.replaceState(b.d.state.updateEntity(spell) {
            it.with(it.get<SpellOnStackComponent>()!!.copy(damageDistribution = mapOf(bears to 3)))
        })

        b.redirect(spell, magnet).error shouldBe null
        b.d.bothPass()

        b.targetsOf(spell) shouldBe listOf(ChosenTarget.Permanent(b.redirector))
        b.d.state.getEntity(spell)!!.get<SpellOnStackComponent>()!!.damageDistribution shouldBe mapOf(b.redirector to 3)
    }
})
