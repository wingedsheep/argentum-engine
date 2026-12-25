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

/** Keywords that work from the graveyard: casting the card again, or cashing it in. */
class GraveyardKeywordsTest : RulesTest({

    keyword(Keyword.FLASHBACK) {
        fun card() = instant("{5}", text = { keywordAbility(KeywordAbility.flashback("{1}")) }) { effect = gainLife() }

        rule("702.34a", "casts the card from your graveyard, then exiles it") {
            val spell = you.hasInGraveyard(card())
            you.casts(spell, paying = "{1}", with = via(FLASHBACK))
            resolve()
            you.life shouldBe 21
            spell.zone shouldBe Zone.EXILE
        }
        rule("702.34a", "exiles the card even if the spell is countered") {
            val spell = you.hasInGraveyard(card())
            you.casts(spell, paying = "{1}", with = via(FLASHBACK))
            opponent.resolves(counterSpell, spell)
            spell.zone shouldBe Zone.EXILE
        }
    }

    keyword(Keyword.HARMONIZE) {
        rule("702.180a", "taps a creature to cost {1} less for each point of its power") {
            val giant = you.controls(creature(3, 3))
            val song = you.hasInGraveyard(
                sorcery("{1}", text = { keywordAbility(KeywordAbility.harmonize("{4}{G}")) }) { effect = gainLife() }
            )
            you.casts(song, paying = "{1}{G}") {
                via(HARMONIZE)().copy(alternativePayment = AlternativePaymentChoice(harmonizeCreature = giant.id))
            }
            giant.isTapped shouldBe true
            resolve()
            song.zone shouldBe Zone.EXILE
        }
    }

    keyword(Keyword.ESCAPE) {
        rule("702.138a", "exiles other cards from your graveyard as part of the cost") {
            val fuel = List(2) { you.hasInGraveyard(land()) }
            val giant = you.hasInGraveyard(creature(6, 6, cost = "{5}") {
                keywordAbility(KeywordAbility.escape("{1}", Costs.additional.ExileOtherCards(2)))
            })
            illegal { you.casts(giant, paying = "{1}", with = via(ESCAPE, costs(exiling = fuel.take(1)))) }
            you.casts(giant, paying = "{1}", with = via(ESCAPE, costs(exiling = fuel)))
            resolve()
            giant.onBattlefield shouldBe true
            fuel.map { it.zone } shouldBe listOf(Zone.EXILE, Zone.EXILE)
        }
    }

    keyword(Keyword.MAYHEM) {
        rule("702.187b", "may be cast from your graveyard only the turn it was discarded") {
            val card = sorcery("{5}", text = { mayhem("{1}") }) { effect = gainLife() }
            val old = you.hasInGraveyard(card)
            illegal { you.casts(old, paying = "{1}", with = via(MAYHEM)) }
            val fresh = you.holds(card)
            you.resolves(spell(Effects.Discard(1)))
            you.casts(fresh, paying = "{1}", with = via(MAYHEM))
        }
        rule("702.187c", "a land is played, only the turn it was discarded") {
            val tower = land { mayhem("") }
            illegal { you.plays(you.hasInGraveyard(tower)) }
            val fresh = you.holds(tower)
            you.does(Effects.Discard(1))
            you.plays(fresh)
            fresh.onBattlefield shouldBe true
        }
    }

    keyword(Keyword.DISTURB) {
        rule("702.146a", "casts the card transformed") {
            val human = CardDefinition.doubleFacedCreature(
                creature(1, 1, cost = "{5}") { disturb("{1}") },
                creature(3, 2, Keyword.FLYING, cost = "", type = "Creature — Spirit"),
            )
            val spirit = you.hasInGraveyard(human)
            you.casts(spirit, paying = "{1}", with = via(DISTURB))
            resolve()
            spirit.stats shouldBe (3 to 2)
        }
        rule("702.146a", "as an Aura spell, which then needs something to enchant") {
            val lantern = you.hasInGraveyard(CardDefinition.doubleFacedPermanent(
                creature(1, 1, cost = "{5}") { disturb("{1}") },
                aura(cost = "") { staticAbility { ability = ModifyStats(1, 1) } },
            ))
            illegal { you.casts(lantern, paying = "{1}", with = via(DISTURB)) }
            val bear = you.controls(creature(2, 2))
            you.casts(lantern, bear, paying = "{1}", with = via(DISTURB))
            resolve()
            bear.stats shouldBe (3 to 3)
        }
    }

    keyword(Keyword.BEAM_ME_UP) {
        rule("702.196a", "returns a creature you control to hand, and exiles the card") {
            val crew = you.controls(creature(1, 1))
            val marooned = you.controls(creature(1, 1) { flags(AbilityFlag.CANT_BE_BEAMED_UP) })
            val card = you.hasInGraveyard(sorcery("{5}", text = { beamMeUp("{1}") }) { effect = gainLife() })
            illegal { you.casts(card, paying = "{1}", with = via(BEAM_ME_UP, costs(returning = listOf(marooned)))) }
            you.casts(card, paying = "{1}", with = via(BEAM_ME_UP, costs(returning = listOf(crew))))
            resolve()
            crew.zone shouldBe Zone.HAND
            card.zone shouldBe Zone.EXILE
        }
    }

    keyword(Keyword.UNEARTH) {
        rule("702.84a", "returns with haste, and is exiled at the end step or if it would leave") {
            val body = creature(3, 3) { unearth("{1}") }
            val first = you.hasInGraveyard(body)
            you.activates(first, paying = "{1}")
            resolve()
            attack(first)
            advanceTo(Step.END)
            resolve()
            first.zone shouldBe Zone.EXILE
        }
        rule("702.84a", "goes to exile instead of dying") {
            val shade = you.hasInGraveyard(creature(3, 3) { unearth("{1}") })
            you.activates(shade, paying = "{1}")
            resolve()
            you.resolves(destroySpell, shade)
            shade.zone shouldBe Zone.EXILE
        }
    }

    keyword(Keyword.EMBALM) {
        rule("702.128a", "creates a white Zombie copy with no mana cost") {
            val cleric = you.hasInGraveyard(creature(2, 3, Keyword.LIFELINK, cost = "{B}", type = "Creature — Human") {
                embalm("{1}")
            })
            you.activates(cleric, paying = "{1}")
            cleric.zone shouldBe Zone.EXILE
            resolve()
            val token = you.tokens.single()
            token.stats shouldBe (2 to 3)
            token.colors shouldBe setOf(Color.WHITE.name)
            token.subtypes shouldBe setOf("Zombie", "Human")
            token has Keyword.LIFELINK shouldBe true
        }
    }

    keyword(Keyword.ETERNALIZE) {
        rule("702.129a", "creates a 4/4 black Zombie copy") {
            val cleric = you.hasInGraveyard(creature(1, 1, cost = "{W}", type = "Creature — Human") { eternalize("{1}") })
            you.activates(cleric, paying = "{1}")
            resolve()
            you.tokens.single().stats shouldBe (4 to 4)
            you.tokens.single().colors shouldBe setOf(Color.BLACK.name)
        }
    }

    keyword(Keyword.ENCORE) {
        rule("702.141a", "creates a hasty attacker for each opponent, sacrificed at the next end step", players = 3) {
            val pirate = you.hasInGraveyard(creature(2, 2) { encore("{1}") })
            you.activates(pirate, paying = "{1}")
            resolve()
            val (first, second) = you.tokens
            attackEach(first to opponent, second to thirdPlayer)
            advanceTo(Step.END)
            resolve()
            you.tokens shouldBe emptyList()
        }
    }

    keyword(Keyword.CYCLING) {
        rule("702.29a", "discards the card from your hand to draw one, at instant speed, and triggers") {
            you.controls(enchantment { triggeredAbility { trigger = Triggers.you.cycles(); effect = gainLife() } })
            val card = you.holds(creature(1, 1) { keywordAbility(KeywordAbility.cycling("{2}")) })
            val before = you.hand.size
            advanceTo(Step.UPKEEP, opponent)
            you.takes("{2}") { CycleCard(it, card.id, PaymentStrategy.FromPool) }
            resolve()
            (card.inGraveyard to you.hand.size) shouldBe (true to before)
            you.life shouldBe 21
        }
        rule("702.29e", "typecycling finds a card of the type instead") {
            val card = you.holds(creature(1, 1) { keywordAbility(KeywordAbility.typecycling("Forest", "{1}")) })
            val forest = you.hasOnTopOfLibrary(land("Basic Land — Forest", name = "Forest"))
            you.takes("{1}") { TypecycleCard(it, card.id, PaymentStrategy.FromPool) }
            resolve()
            choose(forest)
            forest.zone shouldBe Zone.HAND
        }
    }

    keyword("Scavenge") {
        rule("702.97a", "exiles the card to put counters equal to its power on a creature") {
            val bear = you.controls(creature(1, 1))
            val ghoul = you.hasInGraveyard(creature(3, 3))
            you.controls(static(GrantActivatedAbility(
                scavengeAbility(ManaCost.parse("{1}")),
                GroupFilter(GameObjectFilter.Creature.ownedByYou()),
                recipientZone = Zone.GRAVEYARD,
            )))
            you.activates(ghoul, bear, paying = "{1}")
            resolve()
            bear.counters() shouldBe 3
        }
    }

    keyword(Keyword.RENEW) {
        rule("207.2c", "exiles the card from your graveyard to put counters on a creature, at sorcery speed") {
            val bear = you.controls(creature(1, 1))
            val agent = you.hasInGraveyard(creature(2, 1) {
                renew("{1}") {
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, target(TargetFilter.Creature))
                }
            })
            you.activates(agent, bear, paying = "{1}")
            resolve()
            bear.counters() shouldBe 2
            agent.zone shouldBe Zone.EXILE
        }
    }

    keyword(Keyword.DREDGE) {
        rule("702.52a", "replaces a draw with milling N and returning the card") {
            val imp = you.hasInGraveyard(creature(1, 1) { keywordAbility(KeywordAbility.dredge(3)) })
            you.resolves(spell(Effects.DrawCards(1)))
            yes()
            imp.zone shouldBe Zone.HAND
            you.graveyard.size shouldBe 4
        }
    }
})
