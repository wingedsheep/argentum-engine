package com.wingedsheep.rules.effects

import com.wingedsheep.engine.core.ClashRevealedEvent
import com.wingedsheep.engine.core.ClashedEvent
import com.wingedsheep.engine.state.components.identity.RevealedToComponent
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.shouldBe

class LibraryAndEntryTest : RulesTest({
    section("Seek") {
        fact("only the chosen card leaves the library and the rest stay hidden and in order") {
            val first = you.hasOnTopOfLibrary(creature(2, 2))
            val second = you.hasOnTopOfLibrary(creature(3, 3))
            val before = you.library.toList()
            you.does(Patterns.Library.seek(GameObjectFilter.Creature, top = 2))
            val chosen = listOf(first, second).single { it in you.hand }
            you.library shouldBe before - chosen
            val remaining = if (chosen == first) second else first
            state.getEntity(remaining.id)?.has<RevealedToComponent>() shouldBe false
        }
        fact("the top limit applies before filtering and finding fewer cards is allowed") {
            val deep = you.hasOnTopOfLibrary(creature(2, 2))
            you.hasOnTopOfLibrary(enchantment())
            val near = you.hasOnTopOfLibrary(creature(1, 1))
            you.does(Patterns.Library.seek(GameObjectFilter.Creature, count = 2, top = 2))
            (near in you.hand) shouldBe true
            (deep in you.library) shouldBe true
        }
    }

    section("Clash") {
        fun Game.reveal() = driver.events.filterIsInstance<ClashRevealedEvent>().single()
        fun Game.ends() = driver.events.filterIsInstance<ClashedEvent>()

        rule("701.30c", "both cards and the winner are announced before anyone chooses top or bottom") {
            val mine = you.hasOnTopOfLibrary(creature(1, 1, cost = "{3}"))
            val theirs = opponent.hasOnTopOfLibrary(creature(1, 1, cost = "{1}"))
            you.does(Patterns.Mechanic.clash())
            reveal().sides.map { Triple(it.playerId, it.cardId, it.manaValue) } shouldBe
                listOf(Triple(you.id, mine.id, 3), Triple(opponent.id, theirs.id, 1))
            reveal().winnerId shouldBe you.id
            ends() shouldBe emptyList()
            choose(mine)
            choose()
            ends().map { it.playerId to it.putOnBottom } shouldBe listOf(you.id to true, opponent.id to false)
        }
        rule("701.30d", "equal mana values are announced as won by nobody") {
            listOf(you, opponent).forEach { it.hasOnTopOfLibrary(creature(1, 1, cost = "{2}")) }
            you.does(Patterns.Mechanic.clash())
            reveal().winnerId shouldBe null
            repeat(2) { choose() }
        }
    }

    section("Library destinations") {
        val observer = enchantment {
            triggeredAbility {
                trigger = Triggers.oneOrMore(GameObjectFilter.Any).putIntoLibrary()
                effect = Effects.GainLife(1)
            }
        }
        rule("603.2c", "a simultaneous move of two cards triggers each observer just once") {
            repeat(2) { you.controls(observer) }
            val creatures = List(2) { you.controls(creature(1, 1)) }
            you.resolves(instant {
                effect = Effects.Pipeline {
                    val cards = gather(CardSource.BattlefieldMatching(GameObjectFilter.Creature))
                    toLibraryBottom(cards, order = CardOrder.Random)
                }
            })
            creatures.all { it in you.library } shouldBe true
            you.life shouldBe 22
        }
        rule("603.10a", "a permanent put into a library sees itself go, once however many go with it") {
            val watcher = creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.oneOrMore(GameObjectFilter.Any).putIntoLibrary()
                    effect = Effects.GainLife(1)
                }
            }
            fun tuckAll() = you.resolves(instant {
                effect = Effects.Pipeline {
                    val cards = gather(CardSource.BattlefieldMatching(GameObjectFilter.Creature))
                    toLibraryBottom(cards, order = CardOrder.Random)
                }
            })
            you.controls(watcher)
            tuckAll()
            you.life shouldBe 21
            you.controls(watcher)
            repeat(2) { you.controls(creature(1, 1)) }
            tuckAll()
            you.life shouldBe 22
            you.controls(watcher)
            opponent.controls(creature(1, 1))
            tuckAll()
            you.life shouldBe 24
        }
        rule("603.2c", "reordering the top card within the library does not trigger") {
            you.controls(observer)
            you.resolves(instant {
                effect = Effects.Pipeline { toLibraryBottom(gather(CardSource.TopOfLibrary(1))) }
            })
            you.life shouldBe 20
        }
    }

    section("Returning with different characteristics") {
        rule("205.1a", "a returning land enters tapped with its new name and no creature type") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.a(GameObjectFilter.Land).enters()
                    effect = Effects.GainLife(1)
                }
            })
            val card = you.controls(creature(3, 2, type = "Legendary Creature — Human") {
                triggeredAbility {
                    trigger = Triggers.self.matching(GameObjectFilter.Creature.withCardPredicate(CardPredicate.IsNonland)).dies()
                    effect = Effects.PutOntoBattlefieldFromGraveyard(
                        EffectTarget.Self, tapped = true, underYourControl = true,
                        entersWith = EntersWithCharacteristics(cardTypes = setOf(CardType.LAND), name = "Moon")
                    ) then Effects.GrantActivatedAbility(
                        grantedActivatedAbility {
                            cost = Costs.Tap
                            effect = Effects.AddColorlessMana(1)
                            manaAbility = true
                            timing = TimingRule.ManaAbility
                        },
                        EffectTarget.Self, Duration.Permanent
                    )
                }
            })
            you.resolves(instant { effect = Effects.Destroy(target(TargetFilter.Creature)) }, card)
            card.name shouldBe "Moon"
            card.isTapped shouldBe true
            card.isCreature shouldBe false
            ("LAND" in card.types) shouldBe true
            ("Human" in card.subtypes) shouldBe false
            you.life shouldBe 21
            advanceToNextTurn()
            advanceToNextTurn()
            you.activates(card)
            card.isTapped shouldBe true
            you.floatingMana shouldBe 1
            you.resolves(instant { effect = Effects.Destroy(target(TargetFilter.Land)) }, card)
            card.inGraveyard shouldBe true
        }
    }

    section("Multiple counterspell targets") {
        rule("608.2b", "counter each spell in the first group and untap the second group") {
            val body = you.controls(creature(1, 1), tapped = true)
            val first = you.casts(instant { effect = Effects.GainLife(1) })
            val second = you.casts(instant { effect = Effects.GainLife(2) })
            you.resolves(instant {
                val spells = targets(TargetFilter.SpellOrAbilityOnStack, count = 2)
                val others = targets(TargetFilter.CreatureOrArtifact, count = 1)
                effect = Effects.ForEachTargetOf(spells, Effects.CounterSpellOrAbility()) then
                    Effects.ForEachTargetOf(others, Effects.Untap(EffectTarget.IterationEntity))
            }, first, second, body)
            you.life shouldBe 20
            body.isTapped shouldBe false
        }
    }
})
