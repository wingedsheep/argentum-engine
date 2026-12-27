package com.wingedsheep.rules.casting

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.core.AlternativeCostType.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.shouldBe

/** Keywords that let a card in hand be cast for a different cost, and what that changes about it. */
class AlternativeCostsTest : RulesTest({

    keyword(Keyword.EVOKE) {
        rule("702.74a", "enters, triggers, and is sacrificed") {
            val elemental = you.casts(
                creature(3, 3, cost = "{5}") {
                    evoke = "{1}"
                    triggeredAbility { trigger = Triggers.self.enters(); effect = gainLife() }
                },
                paying = "{1}", with = via(EVOKE),
            )
            resolve()
            if (decision is OrderTriggersDecision) driver.autoResolveDecision()
            resolve()
            you.life shouldBe 21
            elemental.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.DASH) {
        rule("702.109a", "has haste and returns to hand at the next end step") {
            val raider = you.resolves(creature(3, 1, cost = "{5}") { dash = "{1}" }, paying = "{1}", with = via(DASH))
            attack(raider)
            combatDamage()
            opponent.life shouldBe 17
            advanceTo(Step.END)
            resolve()
            raider.zone shouldBe Zone.HAND
        }
    }

    keyword(Keyword.BLITZ) {
        fact("a blitz grant may name a cost independent of the creature's printed cost") {
            you.controls(static(GrantKeywordToOwnSpells(
                Keyword.BLITZ, GameObjectFilter.Creature, fromZone = Zone.HAND, keywordCost = ManaCost.parse("{2}")
            )))
            val rider = you.holds(creature(2, 1, cost = "{5}"))
            illegal { you.casts(rider, paying = "{1}", with = via(BLITZ)) }
            you.casts(rider, paying = "{2}", with = via(BLITZ))
            resolve()
            rider has Keyword.HASTE shouldBe true
        }

        rule("702.152b", "any one of several blitz costs may be paid") {
            val grants = listOf("{2}", "{3}").map { cost ->
                you.controls(static(GrantKeywordToOwnSpells(
                    Keyword.BLITZ, GameObjectFilter.Creature, fromZone = Zone.HAND, keywordCost = ManaCost.parse(cost)
                )))
            }
            fun rider() = you.holds(creature(2, 1, cost = "{5}") { keywordAbility(KeywordAbility.blitz("{1}")) })
            val card = rider()
            driver.legalActions(you.id).mapNotNull { it.action as? CastSpell }
                .filter { it.cardId == card.id && it.alternativeCostType == BLITZ }
                .map { it.alternativeCostSource } shouldBe listOf(null) + grants.map { it.id }
            you.casts(card, paying = "{3}") { via(BLITZ)().copy(alternativeCostSource = grants[1].id) }
            resolve()
            card has Keyword.HASTE shouldBe true
            you.casts(rider(), paying = "{1}", with = via(BLITZ))
        }

        rule("702.152a", "has haste, draws a card when it dies, and is sacrificed at the next end step") {
            val devil = you.resolves(
                creature(3, 1, cost = "{5}") { keywordAbility(KeywordAbility.blitz("{1}")) },
                paying = "{1}", with = via(BLITZ),
            )
            attack(devil)
            advanceTo(Step.END)
            resolve()
            devil.inGraveyard shouldBe true
            you.hand.size shouldBe 1
        }
    }

    keyword("Warp") {
        rule("702.185a", "is exiled at the next end step and may be cast on a later turn") {
            val drone = you.resolves(creature(3, 3, cost = "{5}") { warp = "{1}" }, paying = "{1}", with = via(WARP))
            drone.onBattlefield shouldBe true
            advanceTo(Step.END)
            resolve()
            drone.zone shouldBe Zone.EXILE
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.casts(drone)
            resolve()
            drone.onBattlefield shouldBe true
        }
    }

    keyword("Prowl") {
        fun rogueSpell() = sorcery("{5}", text = {
            typeLine = "Kindred Sorcery — Rogue"
            keywordAbility(KeywordAbility.prowl("{1}"))
        }) { effect = gainLife() }

        rule("702.76a", "needs combat damage to a player this turn by a creature sharing a type with the spell") {
            val rogue = you.controls(creature(1, 1, type = "Creature — Rogue"))
            val spell = you.holds(rogueSpell())
            illegal { you.casts(spell, paying = "{1}", with = via(PROWL)) }
            attack(rogue)
            combatDamage()
            you.casts(spell, paying = "{1}", with = via(PROWL))
        }
    }

    keyword("Surge") {
        rule("702.117a", "needs another spell cast this turn") {
            val wave = you.holds(sorcery("{5}", text = { keywordAbility(KeywordAbility.surge("{1}")) }) { effect = gainLife() })
            illegal { you.casts(wave, paying = "{1}", with = via(SURGE)) }
            you.resolves(spell(gainLife()))
            you.casts(wave, paying = "{1}", with = via(SURGE))
        }
    }

    keyword(Keyword.BESTOW) {
        fun nymph() = creature(2, 2, cost = "{5}", type = "Enchantment Creature — Nymph") {
            keywordAbility(KeywordAbility.bestow("{1}"))
            staticAbility { ability = ModifyStats(2, 2) }
        }
        rule("702.103b", "is an Aura while attached, and a creature again once its host is gone") {
            val bear = you.controls(creature(2, 2))
            val nymph = you.resolves(nymph(), bear, paying = "{1}", with = via(BESTOW))
            bear.stats shouldBe (4 to 4)
            nymph.isCreature shouldBe false
            you.resolves(destroySpell, bear)
            nymph.onBattlefield shouldBe true
            nymph.isCreature shouldBe true
        }
        rule("702.103e", "resolves as a creature if its target has become illegal") {
            val bear = you.controls(creature(2, 2))
            val nymph = you.casts(nymph(), bear, paying = "{1}", with = via(BESTOW))
            opponent.casts(destroySpell, bear)
            resolve()
            nymph.isCreature shouldBe true
        }
    }

    keyword(Keyword.PROTOTYPE) {
        rule("702.160a", "has the prototype's cost, color and size") {
            val golem = you.resolves(
                creature(6, 6, cost = "{7}", type = "Artifact Creature — Golem") {
                    keywordAbility(KeywordAbility.prototype("{1}{R}", 2, 1))
                },
                paying = "{1}{R}", with = { copy(castPrototyped = true) },
            )
            golem.stats shouldBe (2 to 1)
            golem.colors shouldBe setOf(Color.RED.name)
        }
    }

    keyword(Keyword.IMPENDING) {
        rule("702.176a", "isn't a creature until its last time counter is removed") {
            val overlord = you.resolves(
                creature(5, 5, cost = "{5}", type = "Enchantment Creature — Avatar") { impending(1, "{1}") },
                paying = "{1}", with = via(IMPENDING),
            )
            overlord.isCreature shouldBe false
            overlord.counters(CounterType.TIME) shouldBe 1
            advanceTo(Step.END)
            resolve()
            overlord.isCreature shouldBe true
        }
    }

    keyword(Keyword.EMERGE) {
        rule("702.119a", "sacrifices a creature and costs less by its mana value") {
            val fodder = you.controls(creature(1, 1, cost = "{3}"))
            you.casts(
                creature(5, 5, cost = "{9}") { emerge("{5}{U}") },
                paying = "{2}{U}", with = via(EMERGE, costs(sacrificing = listOf(fodder))),
            )
            fodder.inGraveyard shouldBe true
        }
        rule("702.119a", "the permanent emerged, and is remembered so as it dies, but not once it comes back") {
            val fodder = you.controls(creature(1, 1, cost = "{9}"))
            val horror = you.casts(creature(5, 5, cost = "{9}") {
                emerge("{5}")
                triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.If(Conditions.TriggeringEntityEmerged, gainLife(1), gainLife(10)) }
                triggeredAbility { trigger = Triggers.self.dies(); effect = Effects.If(Conditions.TriggeringEntityEmerged, gainLife(100), gainLife(1000)) }
            }, paying = "", with = via(EMERGE, costs(sacrificing = listOf(fodder))))
            resolve()
            you.life shouldBe 21
            you.does(horror) { Effects.Destroy(it) }
            you.life shouldBe 121
            you.does(horror) { Effects.PutOntoBattlefield(it) }
            you.life shouldBe 131
            you.does(horror) { Effects.Destroy(it) }
            you.life shouldBe 1131
        }
    }

    keyword(Keyword.OFFERING) {
        rule("702.48a", "sacrifices one of a kind to cast it as an instant, for less by that permanent's whole mana cost") {
            val rat = you.controls(creature(1, 1, cost = "{1}{B}", type = "Creature — Rat"))
            val patron = you.holds(creature(6, 6, cost = "{5}{B}{B}") { keywordAbility(KeywordAbility.offering("Rat")) })
            advanceTo(Step.BEGIN_COMBAT)
            illegal { you.casts(patron) }
            you.casts(patron, paying = "{4}{B}", with = via(EMERGE, costs(sacrificing = listOf(rat))))
            rat.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.WEB_SLINGING) {
        rule("702.188a", "returns a tapped creature you control to hand") {
            val spider = creature(3, 3, cost = "{5}") { webSlinging("{W}") }
            val fresh = you.controls(creature(1, 1))
            val tapped = you.controls(creature(1, 1), tapped = true)
            illegal { you.casts(spider, paying = "{W}", with = via(WEB_SLINGING, costs(returning = listOf(fresh)))) }
            you.casts(spider, paying = "{W}", with = via(WEB_SLINGING, costs(returning = listOf(tapped))))
            tapped.zone shouldBe Zone.HAND
        }
    }

    keyword(Keyword.SNEAK) {
        rule("702.190a", "returns an unblocked attacker during your declare blockers step") {
            val technique = sorcery("{5}", text = { sneak("{U}") }) { effect = gainLife() }
            val attacker = you.controls(creature(1, 1))
            attack(attacker)
            illegal { you.casts(technique, paying = "{U}", with = via(SNEAK, costs(returning = listOf(attacker)))) }
            block()
            you.casts(technique, paying = "{U}", with = via(SNEAK, costs(returning = listOf(attacker))))
            resolve()
            attacker.zone shouldBe Zone.HAND
            you.life shouldBe 21
        }
        rule("702.190b", "a creature enters tapped and attacking what the returned one did, anything else just tapped") {
            val attackers = List(2) { you.controls(creature(1, 1)) }
            attack(*attackers.toTypedArray())
            block()
            fun sneaks(card: CardDefinition, returned: Obj) = you.casts(card, paying = "{U}", with = via(SNEAK, costs(returning = listOf(returned)))).also { resolve() }
            val rat = sneaks(creature(3, 3, cost = "{5}") {
                sneak("{U}")
                triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.If(Conditions.SneakCostWasPaid, gainLife()) }
            }, attackers[0])
            val relic = sneaks(artifact("{5}") { sneak("{U}") }, attackers[1])
            listOf(rat, relic).map { it.isTapped } shouldBe listOf(true, true)
            combatDamage()
            (opponent.life to you.life) shouldBe (17 to 21)
        }
    }

    keyword(Keyword.CLEAVE) {
        rule("702.148a", "removes the bracketed text") {
            val small = opponent.controls(creature(1, 1, cost = "{1}"))
            val big = opponent.controls(creature(5, 5, cost = "{5}"))
            you.resolves(
                sorcery("{1}", text = { keywordAbility(KeywordAbility.cleave("{3}")) }) {
                    effect = Effects.DestroyAll(GameObjectFilter.Creature.manaValueAtMost(2))
                    cleaveEffect = Effects.DestroyAll(GameObjectFilter.Creature)
                },
                paying = "{3}", with = via(CLEAVE),
            )
            (small.inGraveyard to big.inGraveyard) shouldBe (true to true)
        }
    }

    keyword(Keyword.OVERLOAD) {
        rule("702.96a", "affects each legal object instead of a target, so hexproof doesn't help") {
            val bears = listOf(creature(2, 2), creature(2, 2, Keyword.HEXPROOF)).map { opponent.controls(it) }
            you.resolves(
                sorcery("{1}", text = { keywordAbility(KeywordAbility.overload("{4}")) }) {
                    val bear = target(TargetFilter.CreatureOpponentControls)
                    effect = Effects.Destroy(bear)
                    overloadEffect = Effects.DestroyAll(GameObjectFilter.Creature.opponentControls())
                },
                paying = "{4}", with = via(OVERLOAD),
            )
            bears.map { it.inGraveyard } shouldBe listOf(true, true)
        }
    }

    keyword(Keyword.AWAKEN) {
        rule("702.113a", "also puts N counters on a land you control, which becomes a 0/0 creature with haste") {
            val spell = you.holds(sorcery("{1}", text = { keywordAbility(KeywordAbility.awaken(3, "{4}")) }) { effect = gainLife() })
            you.addMana("{4}")
            fun offered() = you.legalActions.any { it is CastSpell && it.alternativeCostType == AWAKEN }
            offered() shouldBe false
            val plains = you.controls(land())
            offered() shouldBe true
            advanceToNextTurn()
            advanceTo(Step.PRECOMBAT_MAIN, you)
            illegal { you.casts(spell, plains, paying = "{1}", with = via(AWAKEN)) }
            you.resolves(spell, plains, paying = "{4}", with = via(AWAKEN))
            you.life shouldBe 21
            plains.stats shouldBe (3 to 3)
            plains has Keyword.HASTE shouldBe true
            (plains.types.contains("LAND") to plains.subtypes.contains("Elemental")) shouldBe (true to true)
        }
    }

    keyword(Keyword.MIRACLE) {
        rule("702.94a", "may be cast for its miracle cost when it is the first card drawn this turn") {
            advanceTo(Step.END)
            val miracle = you.hasOnTopOfLibrary(
                sorcery("{7}", text = { keywordAbility(KeywordAbility.miracle("{W}")) }) { effect = gainLife(5) }
            )
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.resolves(spell(Effects.DrawCards(1, EffectTarget.PlayerRef(com.wingedsheep.sdk.scripting.references.Player.EachOpponent))))
            yes()
            resolve()
            you.addMana("{W}")
            yes()
            resolve()
            you.floatingMana shouldBe 0
            you.life shouldBe 25
            miracle.inGraveyard shouldBe true
        }
        rule("702.94a", "not later, if it wasn't revealed as it was drawn") {
            advanceTo(Step.END)
            val miracle = you.hasOnTopOfLibrary(instant("{7}", text = { keywordAbility(KeywordAbility.miracle("{W}")) }) { effect = gainLife(5) })
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            you.does(Effects.DrawCards(1))
            no()
            illegal { you.casts(miracle, paying = "{W}", with = via(AlternativeCostType.MIRACLE)) }
            miracle.zone shouldBe Zone.HAND
        }
    }

    keyword(Keyword.MADNESS) {
        rule("702.35a", "is exiled when discarded, and may then be cast for its madness cost") {
            val fiery = you.holds(instant("{5}", text = { madness("{R}") }) { effect = gainLife(3) })
            you.resolves(spell(Effects.Discard(1)))
            fiery.zone shouldBe Zone.EXILE
            you.addMana("{R}")
            yes()
            resolve()
            you.floatingMana shouldBe 0
            you.life shouldBe 23
            fiery.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.NINJUTSU) {
        rule("702.49a", "swaps an unblocked attacker for the Ninja, which enters tapped and attacking") {
            val scout = you.controls(creature(1, 1))
            val ninja = you.holds(creature(4, 4, cost = "{5}") { ninjutsu("{U}") })
            attack(scout)
            block()
            you.activates(ninja, paying = "{U}") { copy(costPayment = costs(returning = listOf(scout))) }
            resolve()
            ninja.isTapped shouldBe true
            combatDamage()
            opponent.life shouldBe 16
            scout.zone shouldBe Zone.HAND
        }
    }
})
