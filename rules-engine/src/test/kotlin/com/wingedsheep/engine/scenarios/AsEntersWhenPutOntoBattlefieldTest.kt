package com.wingedsheep.engine.scenarios

import com.wingedsheep.engine.state.components.battlefield.CountersComponent
import com.wingedsheep.engine.state.components.battlefield.TappedComponent
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.core.SelectCardsDecision
import com.wingedsheep.engine.support.ScenarioTestBase
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.PutOntoBattlefieldThen
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.SearchDestination
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf

/**
 * "As this enters, …" ([OnEnterRun]) on a permanent an effect moves onto the battlefield, alone or
 * in a batch.
 *
 * Pins: a searched-up permanent runs its clause and can ask its question; in a batch everything
 * enters first and each clause runs in turn, before the next instruction and before triggers; a
 * clause can neither see nor choose what entered alongside its permanent (CR 614.13a); it comes
 * before another effect's "then …" about the same entry; an Aura runs it too; a face-down entry
 * (CR 708.2a) and a permanent with no abilities (CR 614.12) don't.
 */
class AsEntersWhenPutOntoBattlefieldTest : ScenarioTestBase() {

    private fun revealLand(name: String) = card(name) {
        typeLine = "Land"
        replacementEffect(OnEnterRun(Effects.MayRevealCardFromHand(
            filter = GameObjectFilter.Land.withSubtype("Forest"), otherwise = Effects.EnterTapped())))
    }

    private val soldierLand = card("Entry Barracks") {
        typeLine = "Land"
        replacementEffect(OnEnterRun(Effects.If(
            condition = Conditions.Not(Conditions.YouControl(GameObjectFilter.Creature.withSubtype("Soldier"))),
            then = Effects.EnterTapped())))
    }

    private val soldier = card("Entry Soldier") {
        manaCost = "{W}"; typeLine = "Creature — Human Soldier"; power = 1; toughness = 1
    }

    private val turner = card("Entry Turner") {
        manaCost = "{U}"; typeLine = "Creature — Illusion"; power = 1; toughness = 1
        replacementEffect(OnEnterRun(Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.nontoken()).other(),
            Effects.TurnFaceDown(EffectTarget.IterationEntity))))
    }

    private val eater = card("Entry Eater") {
        manaCost = "{R}"; typeLine = "Creature — Demon"; power = 1; toughness = 1
        replacementEffect(OnEnterRun(Effects.Pipeline {
            val permanents = gather(GameObjectFilter.Permanent, player = Player.You, excludeSelf = true)
            val eaten = chooseAnyNumber(from = permanents, prompt = "Sacrifice any number")
            sacrifice(eaten)
            run(Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE,
                DynamicAmounts.distinctEntitiesIn(eaten), EffectTarget.Self))
        }))
    }

    /** Gains life as it enters, and again when it enters. */
    private val blesser = card("Entry Blesser") {
        manaCost = "{W}"; typeLine = "Creature — Cleric"; power = 1; toughness = 1
        replacementEffect(OnEnterRun(Effects.GainLife(3)))
        triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.GainLife(10) }
    }

    private val blessedAura = card("Entry Aura") {
        manaCost = "{W}"; typeLine = "Enchantment — Aura"
        auraTarget = TargetObject(filter = TargetFilter.Creature)
        replacementEffect(OnEnterRun(Effects.GainLife(3)))
    }

    private fun search(name: String, count: Int) = card(name) {
        manaCost = "{G}"; typeLine = "Sorcery"
        spell {
            effect = Patterns.Library.searchLibrary(
                filter = GameObjectFilter.Land, count = count, destination = SearchDestination.BATTLEFIELD)
        }
    }

    /** "Put all permanent cards from your graveyard onto the battlefield. You gain 1 life for each card put there this way." */
    private val massReturn = card("Entry Mass Return") {
        manaCost = "{G}"; typeLine = "Sorcery"
        spell {
            effect = Effects.Pipeline {
                val cards = gather(CardSource.FromZone(Zone.GRAVEYARD, Player.You, GameObjectFilter.Permanent))
                val moved = moveTracked(cards, CardDestination.ToZone(Zone.BATTLEFIELD, Player.You))
                run(Effects.GainLife(DynamicAmounts.distinctEntitiesIn(moved)))
            }
        }
    }

    private val equilibrium = card("Entry Equilibrium") {
        manaCost = "{U}"; typeLine = "Enchantment"
        replacementEffect(PutOntoBattlefieldThen(
            putter = Player.EachOpponent,
            effect = Effects.Sacrifice(GameObjectFilter.Land, 1, EffectTarget.PlayerRef(Player.TriggeringPlayer)),
            appliesTo = EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Land, to = Zone.BATTLEFIELD)))
    }

    private val silence = card("Entry Silence") {
        manaCost = "{W}"; typeLine = "Enchantment"
        staticAbility { ability = LoseAllAbilities(filter = GroupFilter(GameObjectFilter.Creature)) }
    }

    private val manifest = card("Entry Manifest") {
        manaCost = "{G}"; typeLine = "Sorcery"
        spell { effect = Patterns.Library.manifest() }
    }

    private fun board(spell: String) = scenario()
        .withPlayers("Player", "Opponent")
        .withCardInHand(1, spell)
        .withLandsOnBattlefield(1, "Forest", 1)
        .withActivePlayer(1)
        .inPhase(Phase.PRECOMBAT_MAIN, Step.PRECOMBAT_MAIN)

    private fun TestGame.cast(spell: String) {
        castSpell(1, spell).error shouldBe null
        resolveStack()
    }

    private fun TestGame.tapped(name: String) = state.getEntity(findPermanent(name)!!)!!.has<TappedComponent>()
    private fun TestGame.faceDown(id: EntityId) = state.getEntity(id)!!.has<FaceDownComponent>()
    private fun TestGame.options() = state.pendingDecision.shouldBeInstanceOf<SelectCardsDecision>().options

    init {
        listOf(revealLand("Entry Grove"), revealLand("Entry Thicket"), soldierLand, soldier, turner, eater, blesser,
            blessedAura, search("Entry Search", 1), search("Entry Double Search", 2), massReturn, manifest,
            equilibrium, silence)
            .forEach(cardRegistry::register)

        test("a land found by a search asks its reveal question, and enters untapped when the card is shown") {
            val game = board("Entry Search").withCardInHand(1, "Forest").withCardInLibrary(1, "Entry Grove").build()
            val forest = game.findCardsInHand(1, "Forest").single()
            game.cast("Entry Search")
            game.selectCards(game.findCardsInLibrary(1, "Entry Grove")).error shouldBe null
            game.options() shouldContain forest
            game.selectCards(listOf(forest)).error shouldBe null
            game.tapped("Entry Grove") shouldBe false
        }

        test("declining the reveal taps it") {
            val game = board("Entry Search").withCardInHand(1, "Forest").withCardInLibrary(1, "Entry Grove").build()
            game.cast("Entry Search")
            game.selectCards(game.findCardsInLibrary(1, "Entry Grove")).error shouldBe null
            game.skipSelection().error shouldBe null
            game.tapped("Entry Grove") shouldBe true
        }

        test("two lands found together both enter, then each asks its own question") {
            val game = board("Entry Double Search").withCardInHand(1, "Forest")
                .withCardInLibrary(1, "Entry Grove").withCardInLibrary(1, "Entry Thicket").withCardInLibrary(1, "Swamp").build()
            val forest = game.findCardsInHand(1, "Forest").single()
            game.cast("Entry Double Search")
            game.selectCards(game.findCardsInLibrary(1, "Entry Grove") + game.findCardsInLibrary(1, "Entry Thicket"))
                .error shouldBe null
            withClue("both are already in place when the first question is asked") {
                game.isOnBattlefield("Entry Grove") shouldBe true
                game.isOnBattlefield("Entry Thicket") shouldBe true
            }
            val first = game.state.pendingDecision!!.context.sourceId
            game.selectCards(listOf(forest)).error shouldBe null
            val second = game.state.pendingDecision!!.context.sourceId
            setOf(first, second) shouldBe setOf(game.findPermanent("Entry Grove"), game.findPermanent("Entry Thicket"))
            game.skipSelection().error shouldBe null
            game.state.getEntity(first!!)!!.has<TappedComponent>() shouldBe false
            game.state.getEntity(second!!)!!.has<TappedComponent>() shouldBe true
            game.hasPendingDecision() shouldBe false
        }

        test("a creature returning alongside others doesn't turn them face down, only what was already there") {
            val game = board("Entry Mass Return").withCardOnBattlefield(2, "Grizzly Bears")
                .withCardInGraveyard(1, "Entry Turner").withCardInGraveyard(1, "Entry Soldier").build()
            game.cast("Entry Mass Return")
            game.faceDown(game.findPermanent("Entry Soldier")!!) shouldBe false
            game.faceDown(game.findPermanent("Grizzly Bears")!!) shouldBe true
        }

        test("it can't choose to sacrifice what is entering with it") {
            val game = board("Entry Mass Return").withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Entry Eater").withCardInGraveyard(1, "Entry Soldier").build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.cast("Entry Mass Return")
            game.options() shouldContain bears
            game.options() shouldNotContain game.findPermanent("Entry Soldier")!!
            game.selectCards(listOf(bears)).error shouldBe null
            game.isInGraveyard(1, "Grizzly Bears") shouldBe true
            game.state.getEntity(game.findPermanent("Entry Eater")!!)!!.get<CountersComponent>()!!
                .getCount(CounterType.PLUS_ONE_PLUS_ONE) shouldBe 1
            withClue("the next instruction still knows both cards that were put there") { game.getLifeTotal(1) shouldBe 22 }
        }

        test("'unless you control a Soldier' doesn't count a Soldier entering at the same time") {
            val together = board("Entry Mass Return").withCardInGraveyard(1, "Entry Barracks")
                .withCardInGraveyard(1, "Entry Soldier").build()
            together.cast("Entry Mass Return")
            together.tapped("Entry Barracks") shouldBe true

            val already = board("Entry Mass Return").withCardOnBattlefield(1, "Entry Soldier")
                .withCardInGraveyard(1, "Entry Barracks").build()
            already.cast("Entry Mass Return")
            already.tapped("Entry Barracks") shouldBe false
        }

        test("the clause runs once, and the enters trigger still fires") {
            val game = board("Entry Mass Return").withCardInGraveyard(1, "Entry Blesser").build()
            game.cast("Entry Mass Return")
            // 3 as it enters, 1 for the card put there, 10 from the trigger.
            game.getLifeTotal(1) shouldBe 34
        }

        test("an Aura put onto the battlefield runs it once attached") {
            val game = board("Entry Mass Return").withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Entry Aura").build()
            game.cast("Entry Mass Return")
            game.selectTargets(listOf(game.findPermanent("Grizzly Bears")!!)).error shouldBe null
            game.isOnBattlefield("Entry Aura") shouldBe true
            // 3 as it enters, 1 for the card put there.
            game.getLifeTotal(1) shouldBe 24
        }

        test("an Aura entering in the same batch can't be chosen either, though it is placed after") {
            val game = board("Entry Mass Return").withCardOnBattlefield(1, "Grizzly Bears")
                .withCardInGraveyard(1, "Entry Aura").withCardInGraveyard(1, "Entry Eater").build()
            val bears = game.findPermanent("Grizzly Bears")!!
            game.cast("Entry Mass Return")
            game.selectTargets(listOf(bears)).error shouldBe null
            game.options() shouldContain bears
            game.options() shouldNotContain game.findPermanent("Entry Aura")!!
        }

        test("a land that would have no abilities has no clause to run") {
            val game = board("Entry Search").withCardOnBattlefield(2, "Blood Moon")
                .withCardInHand(1, "Forest").withCardInLibrary(1, "Entry Grove").build()
            game.cast("Entry Search")
            game.selectCards(game.findCardsInLibrary(1, "Entry Grove")).error shouldBe null
            game.hasPendingDecision() shouldBe false
            game.tapped("Entry Grove") shouldBe false
        }

        test("a creature cast while creatures lose all abilities runs no clause either") {
            val game = board("Entry Blesser").withCardOnBattlefield(2, "Entry Silence")
                .withLandsOnBattlefield(1, "Plains", 1).build()
            game.cast("Entry Blesser")
            game.isOnBattlefield("Entry Blesser") shouldBe true
            game.getLifeTotal(1) shouldBe 20
        }

        test("'puts it onto the battlefield, then sacrifices a land' waits for the land's own clause") {
            val game = board("Entry Search").withCardOnBattlefield(2, "Entry Equilibrium")
                .withCardInHand(1, "Forest").withCardInLibrary(1, "Entry Grove").build()
            game.cast("Entry Search")
            game.selectCards(game.findCardsInLibrary(1, "Entry Grove")).error shouldBe null
            val grove = game.findPermanent("Entry Grove")!!
            withClue("first the reveal") {
                game.state.pendingDecision!!.context.sourceId shouldBe grove
                game.options() shouldNotContain grove
            }
            game.skipSelection().error shouldBe null
            withClue("then the sacrifice") { game.options() shouldContain grove }
            game.selectCards(listOf(grove)).error shouldBe null
            game.isInGraveyard(1, "Entry Grove") shouldBe true
            game.hasPendingDecision() shouldBe false
        }

        test("a card manifested face down has no such clause") {
            val game = board("Entry Manifest").withCardInLibrary(1, "Entry Blesser").build()
            game.cast("Entry Manifest")
            game.getLifeTotal(1) shouldBe 20
        }
    }
}
