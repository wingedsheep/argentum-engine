package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.components.identity.FaceDownComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.scavengeAbility
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveEscape
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.StateTriggeredAbility
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe

/**
 * An ability a resolved effect gave a permanent is an ability-adding effect of layer 6: a "loses all
 * abilities" that came later takes it, an earlier one doesn't, and it is back once the removal ends
 * (CR 613.7). An ability the object has of its own goes with any removal. The same holds for what a
 * dead creature is looked back to have had (CR 603.10a).
 */
class GrantedAbilityTimestampTest : FunSpec({
    fun static(name: String, text: String, ability: StaticAbility) = card(name) {
        typeLine = "Enchantment"
        oracleText = text
        staticAbility { this.ability = ability }
    }

    val everyone = GroupFilter(Filters.Creature)
    val mute = static("Stamp Mute", "All creatures lose all abilities.", LoseAllAbilities(everyone))
    val bloodSun = static("Stamp Sun", "All lands lose all abilities except mana abilities.",
        LoseAllAbilities(GroupFilter(GameObjectFilter.Land), exceptManaAbilities = true))
    val landMute = static("Stamp Land Mute", "All lands lose all abilities.",
        LoseAllAbilities(GroupFilter(GameObjectFilter.Land)))
    val jailer = static("Stamp Jailer", "Cards in graveyards lose all abilities.",
        LoseAllAbilities.cardsInGraveyards())
    val scavenger = static("Stamp Scavenger", "Each creature card in your graveyard has scavenge.",
        GrantActivatedAbility(scavengeAbility(), GroupFilter(GameObjectFilter.Creature.ownedByYou()), recipientZone = Zone.GRAVEYARD))
    val breach = static("Stamp Breach", "Each creature card in your graveyard has escape.",
        GraveyardCardsHaveEscape(GameObjectFilter.Creature))

    val tapForLife = ActivatedAbility(id = AbilityId("stamp-life"), cost = Costs.Tap, effect = Effects.GainLife(1))
    val tapForMana = ActivatedAbility(
        id = AbilityId("stamp-mana"), cost = Costs.Tap, effect = Effects.AddColorlessMana(2), isManaAbility = true)
    val lastWords = TriggeredAbility.create(
        id = AbilityId("stamp-dies"), trigger = Triggers.self.dies(), effect = Effects.GainLife(3))

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(mute, bloodSun, landMute, jailer, scavenger, breach))
        initMirrorMatch(Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.mine(name: String) = putPermanentOnBattlefield(activePlayer!!, name)
    fun GameTestDriver.run(effect: Effect, on: EntityId? = null) {
        val result = services.effectExecutorRegistry.execute(
            state, effect,
            EffectContext(sourceId = on, controllerId = activePlayer!!, targets = listOfNotNull(on).map { ChosenTarget.Permanent(it) })
        )
        result.error shouldBe null
        replaceState(result.state)
    }
    val it0 = EffectTarget.ContextTarget(0)
    fun GameTestDriver.give(ability: ActivatedAbility, to: EntityId) =
        run(Effects.GrantActivatedAbility(ability, it0, Duration.Permanent), to)
    fun GameTestDriver.activate(on: EntityId, ability: ActivatedAbility) =
        submit(ActivateAbility(activePlayer!!, on, ability.id))
    fun GameTestDriver.manaFrom(id: EntityId) =
        services.manaSolver.findAvailableManaSources(state, activePlayer!!).any { it.entityId == id }
    fun GameTestDriver.bare(id: EntityId) = services.predicateEvaluator.matchesCardPredicate(
        state, state.projectedState, id, CardPredicate.HasNoAbilities)
    fun GameTestDriver.bears(): EntityId = mine("Grizzly Bears").also(::removeSummoningSickness)

    test("a later removal takes a granted activated ability, and gives it back when it ends") {
        val d = driver()
        val bears = d.bears()
        d.give(tapForLife, bears)
        d.bare(bears) shouldBe false
        val muted = d.mine(mute.name)
        d.bare(bears) shouldBe true
        d.activate(bears, tapForLife).error shouldNotBe null
        d.moveToGraveyard(muted)
        d.bare(bears) shouldBe false
        d.activate(bears, tapForLife).error shouldBe null
    }

    test("an ability granted after the removal is kept") {
        val d = driver()
        val bears = d.bears()
        d.mine(mute.name)
        d.give(tapForLife, bears)
        d.bare(bears) shouldBe false
        d.activate(bears, tapForLife).error shouldBe null
    }

    test("a removal resolving right after the grant, with nothing cast in between, still comes later") {
        val d = driver()
        val bears = d.bears()
        d.give(tapForLife, bears)
        d.run(Effects.RemoveAllAbilities(it0, Duration.EndOfTurn), bears)
        d.activate(bears, tapForLife).error shouldNotBe null
    }

    test("a removal and a grant of the same later effect: losing the older grant, keeping the new one") {
        val d = driver()
        val bears = d.bears()
        d.give(tapForMana, bears)
        d.run(Effects.BecomeArtifact(
            target = it0, cardTypes = setOf("ARTIFACT"), subtypes = setOf("Treasure"),
            loseAllAbilities = true, grantedAbility = tapForLife, duration = Duration.Permanent), bears)
        d.manaFrom(bears) shouldBe false
        d.activate(bears, tapForLife).error shouldBe null
    }

    test("the auto-payer and manual taps agree on a granted mana ability that was lost") {
        val d = driver()
        val bears = d.bears()
        d.give(tapForMana, bears)
        d.manaFrom(bears) shouldBe true
        d.mine(mute.name)
        d.manaFrom(bears) shouldBe false
        d.activate(bears, tapForMana).error shouldNotBe null
    }

    test("a removal that spares mana abilities leaves a granted one, and takes the rest") {
        val d = driver()
        val forest = d.mine("Forest")
        d.give(tapForMana, forest)
        d.give(tapForLife, forest)
        val sun = d.mine(bloodSun.name)
        d.activate(forest, tapForLife).error shouldNotBe null
        d.activate(forest, tapForMana).error shouldBe null
        d.moveToGraveyard(sun)
        val other = d.mine("Forest")
        d.give(tapForMana, other)
        d.mine(landMute.name)
        d.activate(other, tapForMana).error shouldNotBe null
    }

    test("a mana ability granted between a full removal and one that spares mana abilities is kept") {
        val d = driver()
        val forest = d.mine("Forest")
        d.mine(landMute.name)
        d.give(tapForMana, forest)
        d.mine(bloodSun.name)
        d.activate(forest, tapForMana).error shouldBe null
    }

    test("a token's own mana ability goes with any removal, even an earlier one") {
        val d = driver()
        d.mine(mute.name)
        val before = d.state.getBattlefield().toSet()
        d.run(Effects.CreateToken(power = 0, toughness = 1, creatureTypes = setOf("Eldrazi", "Spawn"),
            activatedAbilities = listOf(tapForMana)))
        val spawn = (d.state.getBattlefield() - before).single()
        d.removeSummoningSickness(spawn)
        d.manaFrom(spawn) shouldBe false
        d.bare(spawn) shouldBe true
    }

    test("a token's own mana ability is gone while it is face down, a granted one isn't") {
        val d = driver()
        val before = d.state.getBattlefield().toSet()
        d.run(Effects.CreateToken(power = 0, toughness = 1, creatureTypes = setOf("Eldrazi", "Spawn"),
            activatedAbilities = listOf(tapForMana)))
        val spawn = (d.state.getBattlefield() - before).single()
        d.removeSummoningSickness(spawn)
        d.manaFrom(spawn) shouldBe true
        d.replaceState(d.state.updateEntity(spawn) { it.with(FaceDownComponent) })
        d.manaFrom(spawn) shouldBe false
        d.give(tapForMana.copy(id = AbilityId("stamp-mana-granted")), spawn)
        d.manaFrom(spawn) shouldBe true
    }

    test("a face-down creature's granted dies trigger still looks back, unless a later removal took it") {
        for (removed in listOf(false, true)) {
            val d = driver()
            val me = d.activePlayer!!
            val bears = d.bears()
            d.replaceState(d.state.updateEntity(bears) { it.with(FaceDownComponent) })
            d.run(Effects.GrantTriggeredAbility(lastWords, it0, Duration.Permanent), bears)
            if (removed) d.mine(mute.name)
            val life = d.getLifeTotal(me)
            val bolt = d.putCardInHand(me, "Lightning Bolt")
            d.giveMana(me, Color.RED, 1)
            d.castSpell(me, bolt, listOf(bears)).error shouldBe null
            var guard = 0
            while (d.stackSize > 0 && guard++ < 10) d.bothPass()
            (bears in d.state.getBattlefield()) shouldBe false
            withClue("removed later: $removed") { d.getLifeTotal(me) shouldBe if (removed) life else life + 3 }
        }
    }

    test("a granted state trigger fires, also face down, unless a later removal took it") {
        val ability = StateTriggeredAbility(
            id = AbilityId("stamp-state"), condition = Conditions.LifeAtMost(20), effect = Effects.GainLife(1))
        for (faceDown in listOf(false, true)) for (removedLater in listOf(false, true)) {
            val d = driver()
            val bears = d.bears()
            if (faceDown) d.replaceState(d.state.updateEntity(bears) { it.with(FaceDownComponent) })
            if (!removedLater) d.mine(mute.name)
            d.run(Effects.GrantStateTriggeredAbility(ability, it0, Duration.Permanent), bears)
            if (removedLater) d.mine(mute.name)
            d.bare(bears) shouldBe removedLater
            d.bothPass()
            var guard = 0
            while (d.stackSize > 0 && guard++ < 10) d.bothPass()
            withClue("face down: $faceDown, removed later: $removedLater") {
                d.getLifeTotal(d.activePlayer!!) shouldBe if (removedLater) 20 else 21
            }
        }
    }

    test("a graveyard card has the scavenge or escape a permanent gives it, until Yixlid Jailer's effect") {
        for (granter in listOf(scavenger, breach)) {
            val d = driver()
            val me = d.activePlayer!!
            val bears = d.putCardInGraveyard(me, "Grizzly Bears")
            val theirs = d.putCardInGraveyard(d.getOpponent(me), "Grizzly Bears")
            d.bare(bears) shouldBe true
            val source = d.mine(granter.name)
            withClue(granter.name) {
                d.bare(bears) shouldBe false
                d.bare(theirs) shouldBe true
                val jail = d.mine(jailer.name)
                d.bare(bears) shouldBe true
                d.moveToGraveyard(jail)
                d.bare(bears) shouldBe false
                d.moveToGraveyard(source)
                d.bare(bears) shouldBe true
            }
        }
    }
})
