package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.state.components.stack.ChosenTarget
import com.wingedsheep.engine.support.GameTestDriver
import com.wingedsheep.engine.support.TestCards
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Deck
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.PermanentsEnterTapped
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.shouldBe

/**
 * [EntersWithCharacteristics]: a card an effect puts onto the battlefield already has the added
 * characteristics as it enters — "those permanents are 4/4 creatures in addition to their other
 * types" (Dance of the Manse), "they're 5/5 Elemental creatures" (Relive the Past). Per the cards'
 * rulings they "don't enter as noncreature permanents and then become creatures", so entry
 * replacements and "whenever a creature enters" triggers see a creature, and a later effect that
 * sets P/T still wins by timestamp.
 */
class EntersWithCharacteristicsTest : FunSpec({
    val elemental = EntersWithCharacteristics.creature(5, 5, "Elemental")

    val relic = card("Test Entry Relic") {
        manaCost = "{3}"
        typeLine = "Artifact"
    }
    val idol = card("Test Entry Idol") {
        manaCost = "{2}"
        typeLine = "Enchantment"
    }
    val reanimate = card("Test Entry Reanimate") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            val t = target(TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD))
            effect = Effects.PutOntoBattlefieldFromGraveyard(t, entersWith = elemental)
        }
    }
    val massReturn = card("Test Entry Mass Return") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.Pipeline {
                move(
                    gather(CardSource.FromZone(Zone.GRAVEYARD, filter = GameObjectFilter.Artifact or GameObjectFilter.Enchantment)),
                    CardDestination.ToZone(Zone.BATTLEFIELD),
                    entersWith = elemental,
                )
            }
        }
    }
    val watcher = card("Test Entry Watcher") {
        manaCost = "{W}"
        typeLine = "Creature — Human"
        power = 1
        toughness = 1
        triggeredAbility {
            trigger = Triggers.another(GameObjectFilter.Creature).enters()
            effect = Effects.GainLife(1)
        }
    }
    val creaturesEnterTapped = card("Test Entry Tapper") {
        manaCost = "{1}"
        typeLine = "Enchantment"
        replacementEffect(
            PermanentsEnterTapped(
                appliesTo = EventPattern.ZoneChangeEvent(filter = GameObjectFilter.Creature, to = Zone.BATTLEFIELD)
            )
        )
    }
    val shrink = card("Test Entry Shrink") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Permanent)
            effect = Effects.BecomeCreature(t, power = 1, toughness = 1, duration = Duration.EndOfTurn)
        }
    }

    val priest = card("Test Entry Priest") {
        manaCost = "{1}{W}"
        typeLine = "Creature — Human Cleric"
        power = 2
        toughness = 2
        replacementEffect(
            RedirectZoneChange(
                newDestination = Zone.EXILE,
                appliesTo = EventPattern.ZoneChangeEvent(
                    filter = GameObjectFilter.Creature.nontoken().notCast(),
                    to = Zone.BATTLEFIELD,
                ),
            )
        )
    }
    val plainReanimate = card("Test Entry Plain Reanimate") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            val t = target(TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD))
            effect = Effects.PutOntoBattlefieldFromGraveyard(t)
        }
    }
    val shatter = card("Test Entry Shatter") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Permanent)
            effect = Effects.Destroy(t)
        }
    }
    val pump = card("Test Entry Pump") {
        manaCost = "{0}"
        typeLine = "Instant"
        spell {
            val t = target(TargetFilter.Permanent)
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, t)
        }
    }

    // "If it's a creature, it's a Zombie in addition to its other creature types."
    val zombieIfCreature = EntersWithCharacteristics.adding(Subtype.ZOMBIE, onlyIf = GameObjectFilter.Creature)
    val gatedReanimate = card("Test Entry Gated Reanimate") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            val t = target(TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD))
            effect = Effects.PutOntoBattlefieldFromGraveyard(t, entersWith = zombieIfCreature)
        }
    }
    val gatedMassReturn = card("Test Entry Gated Mass Return") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            effect = Effects.Pipeline {
                move(
                    gather(CardSource.FromZone(Zone.GRAVEYARD, filter = GameObjectFilter.Artifact or GameObjectFilter.Enchantment)),
                    CardDestination.ToZone(Zone.BATTLEFIELD),
                    entersWith = zombieIfCreature,
                )
            }
        }
    }
    // Only an artifact comes back as a creature.
    val animateArtifacts = card("Test Entry Animate Artifacts") {
        manaCost = "{0}"
        typeLine = "Sorcery"
        spell {
            val t = target(TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD))
            effect = Effects.PutOntoBattlefieldFromGraveyard(t, entersWith = elemental.copy(onlyIf = GameObjectFilter.Artifact))
        }
    }
    val march = card("Test Entry March") {
        manaCost = "{3}{U}"
        typeLine = "Enchantment"
        staticAbility {
            ability = GrantCardType(
                cardType = "CREATURE",
                filter = GroupFilter(GameObjectFilter.Artifact),
            )
        }
        staticAbility {
            ability = SetBasePowerToughnessStatic(3, 3, GroupFilter(GameObjectFilter.Artifact))
        }
    }
    val dormantGod = card("Test Entry Dormant God") {
        manaCost = "{3}{W}"
        typeLine = "Enchantment Creature — God"
        power = 5
        toughness = 6
        staticAbility {
            ability = RemoveCardType("CREATURE", GroupFilter.source())
        }
    }

    fun driver(): GameTestDriver = GameTestDriver().also {
        it.registerCards(TestCards.all + listOf(relic, idol, reanimate, massReturn, watcher, creaturesEnterTapped, shrink, plainReanimate, shatter, pump, priest,
            gatedReanimate, gatedMassReturn, animateArtifacts, march, dormantGod))
        it.initMirrorMatch(Deck.of("Forest" to 40), skipMulligans = true)
        it.passPriorityUntil(Step.PRECOMBAT_MAIN)
    }

    fun GameTestDriver.cast(name: String, targets: List<EntityId> = emptyList()) {
        val p = activePlayer!!
        castSpellWithTargets(p, putCardInHand(p, name), targets.map { ChosenTarget.Card(it, p, Zone.GRAVEYARD) })
            .error shouldBe null
        repeat(6) { if (state.pendingDecision == null && state.stack.isNotEmpty()) bothPass() }
    }

    fun GameTestDriver.castAtPermanent(name: String, target: EntityId) {
        val p = activePlayer!!
        castSpellWithTargets(p, putCardInHand(p, name), listOf(ChosenTarget.Permanent(target))).error shouldBe null
        repeat(6) { if (state.pendingDecision == null && state.stack.isNotEmpty()) bothPass() }
    }

    test("a returned artifact is a 5/5 Elemental artifact creature, and creature-enters observers see it") {
        val d = driver()
        val p = d.activePlayer!!
        d.putCreatureOnBattlefield(p, watcher.name)
        val relicId = d.putCardInGraveyard(p, relic.name)
        val life = d.getLifeTotal(p)

        d.cast(reanimate.name, listOf(relicId))

        val projected = d.state.projectedState
        (relicId in d.state.getBattlefield()) shouldBe true
        projected.isCreature(relicId) shouldBe true
        projected.getTypes(relicId) shouldContainAll setOf("ARTIFACT", "CREATURE")
        projected.getSubtypes(relicId) shouldContain "Elemental"
        projected.getPower(relicId) shouldBe 5
        projected.getToughness(relicId) shouldBe 5
        d.getLifeTotal(p) shouldBe life + 1
    }

    test("a 'creatures enter tapped' replacement applies, because it is a creature as it enters") {
        val d = driver()
        val p = d.activePlayer!!
        d.putPermanentOnBattlefield(p, creaturesEnterTapped.name)
        val relicId = d.putCardInGraveyard(p, relic.name)

        d.cast(reanimate.name, listOf(relicId))

        d.isTapped(relicId) shouldBe true
    }

    test("a collection enters together as creatures; counters and a later P/T-setting effect apply on top") {
        val d = driver()
        val p = d.activePlayer!!
        d.putCreatureOnBattlefield(p, watcher.name)
        val relicId = d.putCardInGraveyard(p, relic.name)
        val idolId = d.putCardInGraveyard(p, idol.name)
        val life = d.getLifeTotal(p)

        d.cast(massReturn.name)

        val projected = d.state.projectedState
        listOf(relicId, idolId).forEach {
            projected.isCreature(it) shouldBe true
            projected.getPower(it) shouldBe 5
        }
        projected.getTypes(idolId) shouldContain "ENCHANTMENT"
        d.getLifeTotal(p) shouldBe life + 2

        d.castAtPermanent(pump.name, relicId)
        d.state.projectedState.getPower(relicId) shouldBe 6

        // A later effect that sets base P/T as it makes the permanent a creature wins by timestamp.
        d.castAtPermanent(shrink.name, idolId)
        d.state.projectedState.getPower(idolId) shouldBe 1
    }

    test("the characteristics belong to that object only — returned again without the rider, it is no creature") {
        val d = driver()
        val p = d.activePlayer!!
        val relicId = d.putCardInGraveyard(p, relic.name)
        d.cast(reanimate.name, listOf(relicId))
        d.state.projectedState.isCreature(relicId) shouldBe true

        d.castAtPermanent(shatter.name, relicId)
        d.getGraveyard(p) shouldContain relicId
        d.cast(plainReanimate.name, listOf(relicId))
        (relicId in d.state.getBattlefield()) shouldBe true
        d.state.projectedState.isCreature(relicId) shouldBe false
    }

    test("a 'nontoken creature would enter' redirect judges it as the creature it enters as (Containment Priest)") {
        val d = driver()
        val p = d.activePlayer!!
        d.putCreatureOnBattlefield(p, priest.name)
        val relicId = d.putCardInGraveyard(p, relic.name)
        val idolId = d.putCardInGraveyard(p, idol.name)

        d.cast(reanimate.name, listOf(relicId))
        d.getExile(p) shouldContain relicId

        d.cast(massReturn.name)
        d.getExile(p) shouldContain idolId
        (idolId in d.state.getBattlefield()) shouldBe false
    }

    fun GameTestDriver.isZombie(id: EntityId): Boolean {
        (id in state.getBattlefield()) shouldBe true
        return state.projectedState.hasSubtype(id, "Zombie")
    }

    test("onlyIf: a creature card takes the gated characteristics, a noncreature card enters without them") {
        val d = driver()
        val p = d.activePlayer!!
        val bear = d.putCardInGraveyard(p, "Grizzly Bears")
        val relicId = d.putCardInGraveyard(p, relic.name)

        d.cast(gatedReanimate.name, listOf(bear))
        d.cast(gatedReanimate.name, listOf(relicId))

        d.isZombie(bear) shouldBe true
        d.state.projectedState.getSubtypes(bear) shouldContain "Bear"
        d.isZombie(relicId) shouldBe false
    }

    test("onlyIf reads the card as it would exist on the battlefield (CR 614.12)") {
        val d = driver()
        val p = d.activePlayer!!
        // Its own static ability keeps the God from being a creature, though its printed type says so.
        val god = d.putCardInGraveyard(p, dormantGod.name)
        d.cast(gatedReanimate.name, listOf(god))
        d.isZombie(god) shouldBe false

        // An effect already on the battlefield makes the artifact a creature as it enters.
        d.putPermanentOnBattlefield(p, march.name)
        val relicId = d.putCardInGraveyard(p, relic.name)
        d.cast(gatedReanimate.name, listOf(relicId))
        d.isZombie(relicId) shouldBe true
    }

    test("onlyIf isn't influenced by a permanent entering at the same time") {
        val d = driver()
        val p = d.activePlayer!!
        val marchId = d.putCardInGraveyard(p, march.name)
        val relicId = d.putCardInGraveyard(p, relic.name)

        d.cast(gatedMassReturn.name)

        (marchId in d.state.getBattlefield()) shouldBe true
        d.state.projectedState.isCreature(relicId) shouldBe true
        d.isZombie(relicId) shouldBe false
    }

    test("a redirect judges the entrant with the gated characteristics only when the gate passes") {
        val d = driver()
        val p = d.activePlayer!!
        d.putCreatureOnBattlefield(p, priest.name)
        val relicId = d.putCardInGraveyard(p, relic.name)
        val idolId = d.putCardInGraveyard(p, idol.name)

        d.cast(animateArtifacts.name, listOf(relicId))
        d.cast(animateArtifacts.name, listOf(idolId))

        d.getExile(p) shouldContain relicId
        (idolId in d.state.getBattlefield()) shouldBe true
        d.state.projectedState.isCreature(idolId) shouldBe false
    }

    test("a redirect doesn't judge an entrant by a permanent entering at the same time") {
        val d = driver()
        val p = d.activePlayer!!
        d.putCreatureOnBattlefield(p, priest.name)
        d.putCardInGraveyard(p, march.name)
        val relicId = d.putCardInGraveyard(p, relic.name)

        // The March makes the relic a creature only once both are there (CR 614.12).
        d.cast(gatedMassReturn.name)

        d.isZombie(relicId) shouldBe false
        d.state.projectedState.isCreature(relicId) shouldBe true
    }
})
