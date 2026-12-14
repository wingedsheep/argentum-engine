package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.core.ActivateAbility
import com.wingedsheep.engine.handlers.EffectContext
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.CopiedAbilities
import com.wingedsheep.sdk.scripting.DonorCards
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GainActivatedAbilitiesOfPermanents
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.SetLandTypesForGroup
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.assertions.withClue
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

/**
 * An activated ability a static gives a group ("Creatures you control have '{T}: …'") is a layer-6
 * effect with its granter's timestamp (CR 613.7a), so a "loses all abilities" that came later takes
 * it from the recipient and an earlier one doesn't. Legal actions, activation, the auto-payer and
 * "has no abilities" all agree, whichever static or emblem gives it. [GrantedAbilityTimestampTest]
 * covers abilities a resolved effect gave directly.
 */
class StaticGrantedActivatedAbilityTimestampTest : FunSpec({
    fun static(name: String, text: String, ability: StaticAbility) = card(name) {
        typeLine = "Enchantment"
        oracleText = text
        staticAbility { this.ability = ability }
    }

    val tapForLife = ActivatedAbility(id = AbilityId("lord-life"), cost = Costs.Tap, effect = Effects.GainLife(1))
    val tapForMana = ActivatedAbility(
        id = AbilityId("lord-mana"), cost = Costs.Tap, effect = Effects.AddColorlessMana(2), isManaAbility = true)

    val everyone = GroupFilter(Filters.Creature)
    val mine = GroupFilter(GameObjectFilter.Creature.youControl())
    val mute = static("Lord Mute", "All creatures lose all abilities.", LoseAllAbilities(everyone))
    val artifactMute = static("Lord Artifact Mute", "All artifacts lose all abilities.",
        LoseAllAbilities(GroupFilter(GameObjectFilter.Artifact)))
    val bloodSun = static("Lord Sun", "All lands lose all abilities except mana abilities.",
        LoseAllAbilities(GroupFilter(GameObjectFilter.Land), exceptManaAbilities = true))
    val moon = static("Lord Moon", "Nonbasic lands are Mountains.",
        SetLandTypesForGroup(GroupFilter(GameObjectFilter.NonbasicLand), setOf("Mountain")))
    val plainLand = card("Plain Land") { typeLine = "Land" }
    val skyLord = static("Sky Lord", "Creatures you control have flying.", GrantKeyword(Keyword.FLYING, mine))
    // The grants are listed first on purpose: the removal still applies before them.
    val punishment = card("Punishment") {
        typeLine = "Enchantment — Aura"
        oracleText = "Enchant creature\nEnchanted creature has flying and \"{T}: You gain 1 life,\" and it loses all other abilities."
        staticAbility { ability = GrantKeyword(Keyword.FLYING, GroupFilter.attachedCreature()) }
        staticAbility { ability = GrantActivatedAbility(tapForLife, GroupFilter.attachedCreature()) }
        staticAbility { ability = LoseAllAbilities(GroupFilter.attachedCreature()) }
    }
    val landMute = static("Lord Land Mute", "All lands lose all abilities.",
        LoseAllAbilities(GroupFilter(GameObjectFilter.Land)))
    val lifeLord = static("Life Lord", "Creatures you control have \"{T}: You gain 1 life.\"",
        GrantActivatedAbility(tapForLife, mine))
    val manaLord = static("Mana Lord", "Creatures you control have \"{T}: Add {C}{C}.\"",
        GrantActivatedAbility(tapForMana, mine))
    val landLife = static("Land Life", "Lands you control have \"{T}: You gain 1 life.\"",
        GrantActivatedAbility(tapForLife, GroupFilter(GameObjectFilter.Land.youControl())))
    val landMana = static("Land Mana", "Lands you control have \"{T}: Add {C}{C}.\"",
        GrantActivatedAbility(tapForMana, GroupFilter(GameObjectFilter.Land.youControl())))

    // The donor and "gain the abilities of" spellings, over the same two abilities.
    val teacher = card("Teacher") {
        typeLine = "Artifact"
        oracleText = "{T}: You gain 1 life.\n{T}: Add {C}{C}."
        activatedAbility { cost = Costs.Tap; effect = Effects.GainLife(1) }
        activatedAbility { cost = Costs.Tap; effect = Effects.AddColorlessMana(2); manaAbility = true }
    }
    val (taughtLife, taughtMana) = teacher.script.activatedAbilities
    val donorLord = static("Donor Lord", "Creatures you control have all activated abilities of the artifact cards in your graveyard.",
        HasAllActivatedAbilitiesOfCards(DonorCards.YOUR_GRAVEYARD, GameObjectFilter.Artifact, receivedBy = mine))
    val copyLord = static("Copy Lord", "Creatures you control have all activated abilities of artifacts you control.",
        GainActivatedAbilitiesOfPermanents(mine, GameObjectFilter.Artifact.youControl(), CopiedAbilities.ALL))
    val donorRock = card("Donor Rock") {
        typeLine = "Artifact"
        oracleText = "This artifact has all activated abilities of the artifact cards in your graveyard."
        staticAbility { ability = HasAllActivatedAbilitiesOfCards(DonorCards.YOUR_GRAVEYARD, GameObjectFilter.Artifact) }
    }
    val wand = card("Life Wand") {
        manaCost = "{0}"
        typeLine = "Artifact — Equipment"
        oracleText = "Equipped creature has \"{T}: You gain 1 life.\"\nEquip {0}"
        staticAbility { ability = GrantActivatedAbility(tapForLife, GroupFilter.attachedCreature()) }
        equipAbility("{0}")
    }

    fun driver() = GameTestDriver().apply {
        registerCards(TestCards.all + listOf(
            mute, artifactMute, bloodSun, landMute, moon, plainLand, skyLord, punishment, lifeLord, manaLord, landLife, landMana, teacher, donorLord, copyLord, donorRock, wand))
        initMirrorMatch(Deck.of("Forest" to 40))
        passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.put(name: String) = putPermanentOnBattlefield(activePlayer!!, name)
    fun GameTestDriver.bears(): EntityId = put("Grizzly Bears").also(::removeSummoningSickness)
    fun GameTestDriver.run(effect: Effect, on: EntityId? = null) {
        val result = services.effectExecutorRegistry.execute(
            state, effect,
            EffectContext(sourceId = on, controllerId = activePlayer!!, targets = listOfNotNull(on).map { ChosenTarget.Permanent(it) })
        )
        result.error shouldBe null
        replaceState(result.state)
    }
    fun GameTestDriver.offered(on: EntityId, ability: ActivatedAbility) = legalActions(activePlayer!!).any {
        val action = it.action
        action is ActivateAbility && action.sourceId == on && action.abilityId == ability.id
    }
    /** Every reader of [ability] on [on] answers the same; the last one tries the activation itself. */
    fun GameTestDriver.shouldHave(on: EntityId, ability: ActivatedAbility, expected: Boolean) {
        withClue("offered") { offered(on, ability) shouldBe expected }
        if (ability.isManaAbility) withClue("auto-payer") {
            services.manaSolver.findAvailableManaSources(state, activePlayer!!)
                .any { it.entityId == on && it.producesColorless } shouldBe expected
        }
        val before = state
        withClue("activated") { (submit(ActivateAbility(activePlayer!!, on, ability.id)).error == null) shouldBe expected }
        replaceState(before)
    }
    fun GameTestDriver.bare(id: EntityId) = services.predicateEvaluator.matchesCardPredicate(
        state, state.projectedState, id, CardPredicate.HasNoAbilities)

    for ((lord, ability) in listOf(lifeLord to tapForLife, manaLord to tapForMana)) {
        test("${lord.name}: a later removal takes the ability from the group and gives it back when it ends") {
            val d = driver()
            val bears = d.bears()
            d.put(lord.name)
            d.shouldHave(bears, ability, true)
            val muted = d.put(mute.name)
            d.shouldHave(bears, ability, false)
            d.bare(bears) shouldBe true
            d.moveToGraveyard(muted)
            d.shouldHave(bears, ability, true)
        }

        test("${lord.name}: a granter newer than the removal keeps granting") {
            val d = driver()
            val bears = d.bears()
            d.put(mute.name)
            d.put(lord.name)
            d.shouldHave(bears, ability, true)
            d.bare(bears) shouldBe false
        }
    }

    test("a keyword a static gives a group is ordered the same way") {
        for (removedLater in listOf(true, false)) {
            val d = driver()
            val bears = d.bears()
            for (name in listOf(skyLord.name, mute.name).let { if (removedLater) it else it.reversed() }) d.put(name)
            withClue("removed later: $removedLater") {
                d.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe !removedLater
                d.bare(bears) shouldBe removedLater
            }
        }
    }

    test("one Aura that takes all abilities and gives one leaves the one it gives") {
        val d = driver()
        val bears = d.bears()
        val aura = d.put(punishment.name)
        d.replaceState(d.state.updateEntity(aura) { it.with(AttachedToComponent(bears)) })
        d.shouldHave(bears, tapForLife, true)
        d.state.projectedState.hasKeyword(bears, Keyword.FLYING) shouldBe true
    }

    test("of two granters around the removal, the newer one still grants") {
        val d = driver()
        val bears = d.bears()
        d.put(lifeLord.name)
        d.put(mute.name)
        d.shouldHave(bears, tapForLife, false)
        d.put(lifeLord.name)
        d.shouldHave(bears, tapForLife, true)
    }

    test("a one-shot removal until end of turn counts from when it resolved") {
        val d = driver()
        val bears = d.bears()
        val other = d.bears()
        d.put(lifeLord.name)
        d.run(Effects.RemoveAllAbilities(EffectTarget.ContextTarget(0), Duration.EndOfTurn), bears)
        d.shouldHave(bears, tapForLife, false)
        d.shouldHave(other, tapForLife, true)
    }

    test("a removal that spares mana abilities leaves a granted one and takes the rest") {
        val d = driver()
        val forest = d.put("Forest")
        d.put(landLife.name)
        d.put(landMana.name)
        d.put(bloodSun.name)
        d.shouldHave(forest, tapForLife, false)
        d.shouldHave(forest, tapForMana, true)
    }

    test("a land with nothing but a granted mana ability still has an ability under a removal that spares it") {
        for ((lord, kept) in listOf(landMana to true, landLife to false)) {
            val d = driver()
            val land = d.put(plainLand.name)
            d.bare(land) shouldBe true
            d.put(lord.name)
            d.put(bloodSun.name)
            withClue(lord.name) { d.bare(land) shouldBe !kept }
            d.put(landMute.name)
            d.bare(land) shouldBe true
        }
    }

    test("Blood Moon's land types take no granted ability, whichever came first") {
        val d = driver()
        val land = d.put(plainLand.name)
        d.put(landLife.name)
        d.put(moon.name)
        d.shouldHave(land, tapForLife, true)
        d.put(landMana.name)
        d.shouldHave(land, tapForMana, true)
    }

    test("equipping again renews the grant, so it postdates the removal") {
        val d = driver()
        val me = d.activePlayer!!
        val bears = d.bears()
        val other = d.bears()
        val equipment = d.put(wand.name)
        val equip = wand.script.activatedAbilities.single { it.isEquipAbility }
        fun equipTo(creature: EntityId) {
            d.submit(ActivateAbility(me, equipment, equip.id, targets = listOf(ChosenTarget.Permanent(creature)))).error shouldBe null
            var guard = 0
            while (d.stackSize > 0 && guard++ < 10) d.bothPass()
        }
        equipTo(bears)
        d.shouldHave(bears, tapForLife, true)
        d.put(mute.name)
        d.shouldHave(bears, tapForLife, false)
        equipTo(other)
        d.shouldHave(other, tapForLife, true)
    }

    for (lord in listOf(donorLord, copyLord)) {
        test("${lord.name}: abilities taken from other cards follow the same order") {
            for (removedLater in listOf(true, false)) {
                val d = driver()
                val bears = d.bears()
                if (lord == donorLord) d.putCardInGraveyard(d.activePlayer!!, teacher.name) else d.put(teacher.name)
                if (!removedLater) d.put(mute.name)
                d.put(lord.name)
                if (removedLater) {
                    d.shouldHave(bears, taughtLife, true)
                    d.put(mute.name)
                }
                withClue("removed later: $removedLater") {
                    d.shouldHave(bears, taughtLife, !removedLater)
                    // The auto-payer doesn't collect Copy Lord's static, whatever the timestamps.
                    if (lord == donorLord) d.shouldHave(bears, taughtMana, !removedLater)
                    else d.offered(bears, taughtMana) shouldBe !removedLater
                }
            }
        }
    }

    test("a permanent that lost \"has all activated abilities of …\" has none of them") {
        val d = driver()
        d.putCardInGraveyard(d.activePlayer!!, teacher.name)
        val rock = d.put(donorRock.name)
        d.shouldHave(rock, taughtLife, true)
        d.shouldHave(rock, taughtMana, true)
        d.put(artifactMute.name)
        d.shouldHave(rock, taughtLife, false)
        d.shouldHave(rock, taughtMana, false)
    }

    test("an emblem's grant is ordered by when the player got the emblem") {
        for (removedLater in listOf(true, false)) {
            val d = driver()
            val bears = d.bears()
            if (!removedLater) d.put(mute.name)
            d.run(Effects.CreatePermanentEmblem(
                groupFilter = mine, grantedActivatedAbilities = listOf(tapForLife, tapForMana),
                emblemDescription = "Creatures you control have \"{T}: You gain 1 life\" and \"{T}: Add {C}{C}.\""))
            if (removedLater) {
                d.shouldHave(bears, tapForLife, true)
                d.put(mute.name)
            }
            withClue("removed later: $removedLater") {
                d.shouldHave(bears, tapForLife, !removedLater)
                d.shouldHave(bears, tapForMana, !removedLater)
                d.bare(bears) shouldBe removedLater
            }
        }
    }

    test("a granting static a permanent gained counts from when it gained it, and goes when the holder loses it") {
        for (ability in listOf(tapForLife, tapForMana)) {
            val d = driver()
            val bears = d.bears()
            val holder = d.put(teacher.name)
            d.put(mute.name)
            d.run(Effects.GrantStaticAbility(
                GrantActivatedAbility(ability, mine), EffectTarget.ContextTarget(0), Duration.Permanent), holder)
            withClue(ability.id.value) {
                d.shouldHave(bears, ability, true)
                val later = d.put(mute.name)
                d.shouldHave(bears, ability, false)
                d.moveToGraveyard(later)
                d.shouldHave(bears, ability, true)
                d.put(artifactMute.name)
                d.shouldHave(bears, ability, false)
            }
        }
    }
})
