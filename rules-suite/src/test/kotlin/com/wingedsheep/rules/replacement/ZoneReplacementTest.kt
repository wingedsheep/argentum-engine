package com.wingedsheep.rules.replacement

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import io.kotest.matchers.*
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter as Group
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount

/** "If ... would be put into a zone, ... instead." */
class ZoneReplacementTest : RulesTest({
    val dying = EventPattern.ZoneChangeEvent(filter = Filter.Creature, from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD)

    /** An activated ability that puts everything exiled with it into its owner's hand. */
    fun CardBuilder.returnsExiled() = activatedAbility {
        cost = Costs.Free
        effect = Effects.Pipeline { toHand(gather(CardSource.FromLinkedExile())) }
    }

    section("Whatever would go there") {
        fact("a death redirect for enchanted creatures checks the host's controller and any Aura") {
            you.controls(replacing(RedirectZoneChange(
                Zone.HAND, dying.copy(filter = Filter.Creature.youControl().enchanted())
            )))
            val enchanted = you.controls(creature(2, 2))
            val bare = you.controls(creature(2, 2))
            val phasedAuraHost = you.controls(creature(2, 2))
            val theirs = opponent.controls(creature(2, 2))
            opponent.resolves(aura { keywords(Keyword.FLASH) }, enchanted)
            you.resolves(aura(), theirs)
            val phasedAura = you.resolves(aura(), phasedAuraHost)
            opponent.does(phasedAura) { Effects.PhaseOut(it) }
            you.does(Effects.DestroyAll(Filter.Creature))
            enchanted.zone shouldBe Zone.HAND
            bare.zone shouldBe Zone.GRAVEYARD
            phasedAuraHost.zone shouldBe Zone.GRAVEYARD
            theirs.zone shouldBe Zone.GRAVEYARD
        }
        for (order in listOf("Auras first", "host first", "whole group", "whole collection")) {
            fact("simultaneous deaths use the original controller, attachments and replacement sources ($order)") {
                val host = opponent.controls(creature(2, 2))
                val control = you.resolves(aura { staticAbility { ability = ControlEnchantedPermanent } }, host)
                val redirect = you.resolves(aura {
                    replacementEffect(RedirectZoneChange(
                        Zone.HAND, dying.copy(filter = Filter.Creature.youControl().enchanted())
                    ))
                }, host)
                host.controller shouldBe you
                when (order) {
                    "whole group" -> you.does(Effects.ForEachInGroup(Group(Filter.NonlandPermanent)) { Effects.Destroy(it) })
                    "whole collection" -> you.does(Effects.DestroyAll(Filter.NonlandPermanent))
                    else -> {
                        val ordered = if (order == "host first") listOf(host, control, redirect) else listOf(control, redirect, host)
                        you.resolves(instant {
                            targets(TargetFilter.Permanent, count = 3)
                            effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0)))
                        }, *ordered.toTypedArray())
                    }
                }
                opponent.hand shouldContain host
                listOf(control.zone, redirect.zone) shouldBe listOf(Zone.GRAVEYARD, Zone.GRAVEYARD)
            }
        }
        // Each filter names some cards: they are exiled, and the others go to the graveyard.
        val instantCard = instant { effect = gainLife() }
        for ((words, filter, cards) in listOf(
            Triple("instant or sorcery cards", Filter.InstantOrSorcery, instantCard to creature(2, 2)),
            Triple("black or red ones", Filter.Any.withAnyColor(Color.BLACK, Color.RED), creature(2, 2, cost = "{R}") to creature(2, 2, cost = "{G}")),
            Triple("Warlocks", Filter.Permanent.withSubtype("Warlock"), creature(1, 1, type = "Creature — Warlock") to creature(2, 2)),
            Triple("artifacts or enchantments", Filter.Artifact or Filter.Enchantment, artifact() to creature(2, 2)),
        )) {
            fact("only $words are exiled instead") {
                you.controls(replacing(RedirectZoneChange(Zone.EXILE, EventPattern.ZoneChangeEvent(filter = filter, to = Zone.GRAVEYARD))))
                val (named, other) = listOf(cards.first, cards.second).map { you.holds(it) }
                you.does(Patterns.Hand.discardHand())
                (named.zone to other.zone) shouldBe (Zone.EXILE to Zone.GRAVEYARD)
            }
        }
        fact("a dying Warlock is what it is on the battlefield: made one, or no longer one") {
            you.controls(replacing(RedirectZoneChange(Zone.EXILE, dying.copy(filter = Filter.Permanent.withSubtype("Warlock").youControl()))))
            val made = you.controls(creature(2, 2))
            val unmade = you.controls(creature(2, 2, type = "Creature — Warlock"))
            you.does(made) { Effects.SetCreatureSubtypes(setOf("Warlock"), it) }
            you.does(unmade) { Effects.SetCreatureSubtypes(setOf("Bear"), it) }
            you.does(Effects.DestroyAll(Filter.Creature))
            (made.zone to unmade.zone) shouldBe (Zone.EXILE to Zone.GRAVEYARD)
        }
        fact("the affected controller chooses between hand and exile, and neither move is a death") {
            you.controls(replacing(RedirectZoneChange(
                Zone.HAND, dying.copy(filter = Filter.Creature.youControl().enchanted())
            )))
            opponent.controls(replacing(RedirectZoneChange(
                Zone.EXILE, EventPattern.ZoneChangeEvent(filter = Filter.Any.nontoken().ownedByOpponent(), to = Zone.GRAVEYARD)
            )))
            for (destination in listOf(Zone.HAND, Zone.EXILE)) {
                val host = you.controls(creature(2, 2) {
                    triggeredAbility { trigger = Triggers.self.dies(); effect = gainLife() }
                })
                you.resolves(aura(), host)
                opponent.resolves(destroySpell, host)
                pending<YesNoDecision>().playerId shouldBe you.id
                if (destination == Zone.HAND) yes() else no()
                resolve()
                host.zone shouldBe destination
                you.life shouldBe 20
            }
        }
        val exilesTheDying = RedirectZoneChangeWith(Zone.EXILE, additionalEffect = gainLife(2), selfOnly = false, linkToSource = true, appliesTo = dying)
        val exiles: Map<String, Pair<Int, Game.(Obj) -> Unit>> = mapOf(
            "a mark on it" to (0 to { host -> opponent.does(host) { Effects.MarkExileOnDeath(it) } }),
            "a finality counter" to (0 to { host -> opponent.does(host) { Effects.AddCounters(CounterType.FINALITY, 1, it) } }),
            "an effect that does more" to (2 to { you.controls(replacing(exilesTheDying)) }),
        )
        val deaths: Map<String, Game.(Obj) -> Unit> = mapOf(
            "destroyed" to { host -> opponent.resolves(destroySpell, host) },
            "dealt lethal damage" to { host -> opponent.resolves(damageSpell(5), host) },
        )
        for ((exiler, how) in exiles) for ((death, dies) in deaths) for (handFirst in listOf(true, false)) {
            rule("616.1", "its controller chooses its hand or $exiler when it is $death (${if (handFirst) "hand" else "exile"} effect first)") {
                val (gained, exiling) = how
                for (destination in listOf(Zone.HAND, Zone.EXILE)) {
                    val host = you.controls(creature(2, 2))
                    val before = you.life
                    val toHand = replacing(RedirectZoneChange(Zone.HAND, dying.copy(filter = Filter.Creature.youControl())))
                    if (handFirst) you.controls(toHand)
                    exiling(host)
                    if (!handFirst) you.controls(toHand)
                    dies(host)
                    pending<YesNoDecision>().playerId shouldBe you.id
                    if (destination == Zone.HAND) yes() else no()
                    resolve()
                    host.zone shouldBe destination
                    if (destination == Zone.HAND) you.life shouldBe before
                    else if (gained > 0) (you.life > before) shouldBe true
                }
            }
        }
        rule("614.1a", "creatures that would die are exiled, and remembered") {
            val gisa = you.controls(artifact {
                replacementEffect(RedirectZoneChange(Zone.EXILE, dying, selfOnly = false, linkToSource = true))
                returnsExiled()
            })
            val bear = opponent.controls(creature(2, 2))
            you.resolves(destroySpell, bear)
            bear.zone shouldBe Zone.EXILE
            you.activates(gisa)
            resolve()
            bear.zone shouldBe Zone.HAND
        }
        rule("614.1a", "exiled and remembered, and something else happens too") {
            val crystal = you.controls(artifact {
                replacementEffect(RedirectZoneChangeWith(Zone.EXILE, additionalEffect = gainLife(2), selfOnly = false, linkToSource = true, appliesTo = dying))
                returnsExiled()
            })
            val bear = opponent.controls(creature(2, 2))
            you.resolves(destroySpell, bear)
            resolve()
            (bear.zone to you.life) shouldBe (Zone.EXILE to 22)
            you.activates(crystal)
            resolve()
            bear.zone shouldBe Zone.HAND
        }
        fact("unless it was cycled") {
            you.controls(replacing(RedirectZoneChange(
                Zone.EXILE, EventPattern.ZoneChangeEvent(filter = Filter.Any.ownedByYou(), to = Zone.GRAVEYARD), requiredCause = ZoneChangeCause.NotCycled, selfOnly = false,
            )))
            val (cycled, discarded) = List(2) { you.holds(artifact { keywordAbility(KeywordAbility.cycling("{0}")) }) }
            you.takes { CycleCard(it, cycled.id) }
            resolve()
            you.does(Effects.Pipeline { discard(filter(gather(Zone.HAND), Filter.Artifact)) })
            (cycled.zone to discarded.zone) shouldBe (Zone.GRAVEYARD to Zone.EXILE)
        }
        fact("a card an opponent makes you discard, onto the library") {
            you.controls(replacing(OptionalEffectDiscardDestination(
                CardDestination.ToZone(Zone.LIBRARY, placement = ZonePlacement.Top),
                EventPattern.DiscardEvent(Player.You, cause = ZoneChangeCause.DiscardedByOpponentEffect), reveal = true,
            )))
            val (kept, lost) = List(2) { you.holds(land()) }
            opponent.does(you) { Effects.Discard(1, it) }
            choose(kept)
            chooseOption(pending<ChooseOptionDecision>().options.indexOfFirst { "library" in it.lowercase() })
            (you.library.first() to opponent.sees(kept)) shouldBe (kept to true)
            you.does(Effects.Discard(1))
            lost.zone shouldBe Zone.GRAVEYARD
        }
        rule("707.10", "exiled unless it was cast: a copy of a creature spell isn't, nor is a token") {
            val moonlight = replacing(RedirectZoneChange(newDestination = Zone.EXILE, appliesTo = EventPattern.ZoneChangeEvent(filter = Filter.Creature.notCast(), to = Zone.BATTLEFIELD)))
            opponent.controls(moonlight)
            val bear = you.casts(creature(2, 2))
            you.does(bear) { Effects.CopyTargetSpell(it) }
            resolve()
            you.creatures shouldBe listOf(bear)
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf")))
            you.creatures shouldBe listOf(bear)
            you.does(Effects.CreateTreasure(1))
            you.tokens.size shouldBe 1
        }
        for ((what, replaced, deaths) in listOf(
            Triple("a card: a token isn't one, so it still dies", Filter.Any.nontoken(), 1),
            Triple("a card or token: neither dies", Filter.Any, 0),
        )) rule("108.2b", "exiled from anywhere, $what") {
            you.controls(replacing(RedirectZoneChange(
                Zone.EXILE, EventPattern.ZoneChangeEvent(filter = replaced.ownedByYou(), to = Zone.GRAVEYARD)
            )))
            opponent.controls(enchantment { triggeredAbility { trigger = Triggers.a(Filter.Creature).dies(); effect = gainLife(1) } })
            val card = you.controls(creature(2, 2))
            val discarded = you.holds(land())
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf")))
            you.does(Effects.DestroyAll(Filter.Creature))
            you.does(Effects.Discard(1))
            resolve()
            you.creatures shouldBe emptyList()
            listOf(card, discarded).map { it.zone } shouldBe listOf(Zone.EXILE, Zone.EXILE)
            opponent.life shouldBe 20 + deaths
        }
        rule("603.10a", "exiled by a permanent that dies along with them") {
            you.controls(creature(3, 4) { replacementEffect(RedirectZoneChangeWith(
                newDestination = Zone.EXILE, additionalEffect = gainLife(),
                appliesTo = EventPattern.ZoneChangeEvent(filter = Filter.Creature.opponentControls(), from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD),
            )) })
            val two = List(2) { opponent.controls(creature(1, 1)) }
            you.does(Effects.DestroyAll(Filter.Creature))
            (two.map { it.zone } to you.life) shouldBe (listOf(Zone.EXILE, Zone.EXILE) to 22)
        }
        for ((words, sweep) in listOf(
            "destroyed" to Effects.DestroyAll(Filter.Creature),
            "dealt lethal damage" to Effects.ForEachInGroup(Group(Filter.Creature), Effects.DealDamage(5, EffectTarget.IterationEntity)),
        )) fact("another creature: all but the one that says so, when they are $words together") {
            val maw = creature(4, 5) { replacementEffect(RedirectZoneChange(
                Zone.EXILE, EventPattern.ZoneChangeEvent(Filter.Creature.notSourceItself(), from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD), selfOnly = false,
            )) }
            val bear = creature(2, 2)
            val before = you.controls(bear)
            val eater = you.controls(maw)
            val after = listOf(you.controls(bear), opponent.controls(bear))
            you.does(sweep)
            eater.zone shouldBe Zone.GRAVEYARD
            (after + before).map { it.zone }.toSet() shouldBe setOf(Zone.EXILE)
        }
        rule("616.1", "creatures that die together with what exiles them, itself among them") {
            you.controls(creature(3, 4) {
                replacementEffect(RedirectZoneChangeWith(Zone.EXILE, additionalEffect = Effects.CreateToken(2, 2, creatureTypes = setOf("Zombie")), selfOnly = false,
                    appliesTo = EventPattern.ZoneChangeEvent(filter = Filter.Creature.opponentControls().nontoken(), from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD)))
            })
            val bears = List(3) { opponent.controls(creature(2, 2)) }
            you.does(Effects.DestroyAll(Filter.Creature))
            resolve()
            bears.map { it.zone }.toSet() shouldBe setOf(Zone.EXILE)
            you.tokens.size shouldBe 3
        }
    }

    section("Itself") {
        rule("614.12", "shuffled into its library, revealed, from anywhere") {
            val nexus = instant(text = {
                replacementEffect(RedirectZoneChange(Zone.LIBRARY, EventPattern.ZoneChangeEvent(to = Zone.GRAVEYARD), selfOnly = true, placement = ZonePlacement.Shuffled, reveal = true))
            }) { effect = gainLife() }
            you.resolves(nexus).zone shouldBe Zone.LIBRARY
            val held = you.holds(nexus)
            you.does(Effects.Pipeline { discard(gather(Zone.HAND)) })
            held.zone shouldBe Zone.LIBRARY
        }
        fact("shuffled into its library when it is countered, or its target is gone") {
            fun cast(at: Obj) = you.casts(instant(text = {
                replacementEffect(RedirectZoneChange(Zone.LIBRARY, EventPattern.ZoneChangeEvent(to = Zone.GRAVEYARD), selfOnly = true, placement = ZonePlacement.Shuffled))
            }) { val it = target(TargetFilter.Creature); effect = Effects.Tap(it) }, at)
            val bear = you.controls(creature(2, 2))
            you.controls(enchantment { countsEach(Triggers.you.shufflesLibrary()) })
            val countered = cast(bear)
            opponent.resolves(counterSpell, countered)
            val aimless = cast(bear)
            opponent.resolves(destroySpell, bear)
            resolve()
            listOf(countered, aimless).map { it.zone } shouldBe listOf(Zone.LIBRARY, Zone.LIBRARY)
            you.counters(CounterType.ENERGY) shouldBe 2
        }
        fact("if you like, as an ability it was given") {
            val slivers = List(2) { you.controls(creature(1, 1, type = "Creature — Sliver")) }
            you.controls(static(GrantReplacementEffect(
                RedirectZoneChange(Zone.LIBRARY, EventPattern.ZoneChangeEvent(from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD), selfOnly = true, optional = true),
                Group(Filter.Creature.withSubtype("Sliver")),
            )))
            you.resolves(destroySpell, slivers[0])
            yes()
            you.resolves(destroySpell, slivers[1])
            no()
            slivers.map { it.zone } shouldBe listOf(Zone.LIBRARY, Zone.GRAVEYARD)
            // Whoever's effect grants it, the creature's controller decides and its owner's library gets it.
            val theirs = opponent.controls(creature(1, 1, type = "Creature — Sliver"))
            you.resolves(destroySpell, theirs)
            yes()
            opponent.library.first() shouldBe theirs
        }
        fact("a permanent that would die is exiled, and something else happens too") {
            val nexus = you.controls(creature(2, 2) {
                replacementEffect(RedirectZoneChangeWith(
                    Zone.EXILE, gainLife(), selfOnly = true, appliesTo = EventPattern.ZoneChangeEvent(from = Zone.BATTLEFIELD, to = Zone.GRAVEYARD),
                ))
            })
            opponent.resolves(destroySpell, nexus)
            nexus.zone shouldBe Zone.EXILE
            you.life shouldBe 21
        }
        rule("614.1a", "onto the battlefield if an opponent makes you discard it, but not if you do") {
            val golem = creature(3, 3) {
                replacementEffect(RedirectZoneChange(
                    newDestination = Zone.BATTLEFIELD, selfOnly = true, requiredCause = ZoneChangeCause.DiscardedByOpponentEffect,
                    appliesTo = EventPattern.ZoneChangeEvent(filter = Filter.Any, from = Zone.HAND, to = Zone.GRAVEYARD),
                ))
            }
            you.does(Patterns.Hand.discardHand())
            val mine = you.holds(golem)
            you.does(Patterns.Hand.discardHand())
            mine.inGraveyard shouldBe true
            val forced = you.holds(golem)
            opponent.does(you) { Effects.Discard(1, it) }
            forced.onBattlefield shouldBe true
        }
        rule("614.12", "exiled instead of entering, unless mana was spent on it") {
            val spawn = creature(3, 3, cost = "{3}") {
                replacementEffect(RedirectZoneChange(
                    newDestination = Zone.EXILE, selfOnly = true, appliesTo = EventPattern.ZoneChangeEvent(to = Zone.BATTLEFIELD),
                    restrictions = listOf(Conditions.CompareAmounts(DynamicAmounts.manaSpentToCast(EffectTarget.Self), ComparisonOperator.EQ, 0)),
                ))
            }
            val put = you.hasInGraveyard(spawn)
            you.does(put) { Effects.PutOntoBattlefield(it) }
            put.zone shouldBe Zone.EXILE
            you.resolves(spawn, paying = "{3}").onBattlefield shouldBe true
        }
    }
})
