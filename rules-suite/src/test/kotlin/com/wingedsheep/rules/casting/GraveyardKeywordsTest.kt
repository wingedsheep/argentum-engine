package com.wingedsheep.rules.casting

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.core.AlternativeCostType.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.ModeOption
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.costs.CostAtom
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import io.kotest.matchers.shouldBe

/** Keywords that work from the graveyard: casting the card again, or cashing it in. */
class GraveyardKeywordsTest : RulesTest({

    keyword(Keyword.FLASHBACK) {
        fun card() = instant("{5}", text = { keywordAbility(KeywordAbility.flashback("{1}")) }) { effect = gainLife() }

        fact("a graveyard filter sees printed and granted flashback, even in another player's graveyard") {
            val printed = opponent.hasInGraveyard(card())
            val granted = opponent.hasInGraveyard(spell(gainLife()))
            val plain = opponent.hasInGraveyard(spell(gainLife()))
            you.does(granted) { Effects.GrantFlashback(it) }
            you.does(Effects.Pipeline {
                exile(gather(Zone.GRAVEYARD, Player.EachOpponent, Filter.Any.withKeyword(Keyword.FLASHBACK)))
            })
            printed.zone shouldBe Zone.EXILE
            granted.zone shouldBe Zone.EXILE
            plain.zone shouldBe Zone.GRAVEYARD
        }

        fact("a static flashback grant changes which graveyard cards a keyword filter matches") {
            val instant = you.hasInGraveyard(spell(gainLife()))
            val creature = you.hasInGraveyard(creature(1, 1))
            you.controls(static(GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Flashback, Filter.Instant)))
            you.does(Effects.Pipeline {
                exile(gather(Zone.GRAVEYARD, Player.You, Filter.Any.withKeyword(Keyword.FLASHBACK)))
            })
            instant.zone shouldBe Zone.EXILE
            creature.zone shouldBe Zone.GRAVEYARD
        }

        fact("a spell cast from a graveyard isn't among the cards there that set its number of targets") {
            val burst = card("Test Burst") {
                manaCost = "{0}"
                typeLine = "Instant"
                spell {
                    val copies = DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, Filter.Any.named("Test Burst").notSourceItself())
                    targets(TargetFilter.Creature, optional = true, dynamicMaxCount = copies + 1)
                    effect = Effects.ForEachTarget(Effects.Tap(EffectTarget.ContextTarget(0)))
                }
            }
            val card = you.hasInGraveyard(burst)
            you.does(card) { Effects.GrantFlashback(it) }
            val (one, two) = List(2) { opponent.controls(creature(1, 1)) }
            val offer = driver.legalActions(you.id).first { (it.action as? CastSpell)?.cardId == card.id }
            offer.targetCount shouldBe 1
            illegal { you.casts(card, one, two, with = via(FLASHBACK)) }
            you.hasInGraveyard(burst)
            you.casts(card, one, two, with = via(FLASHBACK))
            resolve()
            (one.isTapped to two.isTapped) shouldBe (true to true)
        }

        fact("a grant filtered on flashback cannot recursively give itself to a plain card") {
            val plain = you.hasInGraveyard(spell(gainLife()))
            val matching = Filter.Instant.withKeyword(Keyword.FLASHBACK)
            you.controls(static(GraveyardCardsHaveCastKeyword(GraveyardCastKeyword.Flashback, matching)))
            you.does(Effects.Pipeline { exile(gather(Zone.GRAVEYARD, Player.You, matching)) })
            plain.zone shouldBe Zone.GRAVEYARD
        }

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
        rule("702.138c", "an escape counter choice is made only on escape") {
            val card = creature(1, 1, cost = "{0}") {
                keywordAbility(KeywordAbility.escape("{1}", Costs.additional.ExileOtherCards(1)))
                replacementEffect(EntersWithChoice(
                    ChoiceType.MODE, condition = Conditions.Escaped,
                    modeOptions = listOf(ModeOption("grow", "Grow"), ModeOption("fly", "Fly"))
                ))
                replacementEffect(EntersWithCounters(
                    counterType = CounterType.FLYING, count = 1, selfOnly = true,
                    condition = com.wingedsheep.sdk.scripting.conditions.SourceChosenModeIs("fly")
                ))
            }
            val normal = you.casts(card)
            resolve()
            normal.counters(CounterType.FLYING) shouldBe 0
            val escaped = you.hasInGraveyard(card)
            val fuel = you.hasInGraveyard(land())
            you.casts(escaped, paying = "{1}", with = via(ESCAPE, costs(exiling = listOf(fuel))))
            resolveTop()
            chooseOption("Fly")
            resolve()
            escaped.counters(CounterType.FLYING) shouldBe 1
        }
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
        fact("a graveyard grant prices each activation from the recipient's mana cost") {
            you.controls(static(GrantActivatedAbility(
                embalmAbility(),
                GroupFilter(Filter.Creature.ownedByYou()),
                recipientZone = Zone.GRAVEYARD,
            )))
            val small = you.hasInGraveyard(creature(1, 1, cost = "{U}"))
            val large = you.hasInGraveyard(creature(4, 4, cost = "{2}{G}"))
            illegal { you.activates(large, paying = "{U}") }
            you.activates(small, paying = "{U}")
            resolve()
            small.zone shouldBe Zone.EXILE
            you.activates(large, paying = "{2}{G}")
            resolve()
            large.zone shouldBe Zone.EXILE
            you.tokens.map { it.stats }.toSet() shouldBe setOf(1 to 1, 4 to 4)
        }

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

        val cycler = creature(1, 1) { keywordAbility(KeywordAbility.cycling("{0}")) }
        val landcycler = creature(1, 1) { keywordAbility(KeywordAbility.typecycling("Forest", "{0}")) }

        rule("602.2a", "is an ability on the stack: the card is discarded as it is activated and the draw waits") {
            val card = you.holds(cycler)
            val before = you.hand.size
            you.takes { CycleCard(it, card.id) }
            (card.inGraveyard to you.hand.size) shouldBe (true to before - 1)
            stackSize shouldBe 1
            resolve()
            you.hand.size shouldBe before
        }
        rule("702.29f", "typecycling is on the stack too: the search waits") {
            you.hasOnTopOfLibrary(land("Basic Land — Forest", name = "Forest"))
            you.takes { TypecycleCard(it, you.holds(landcycler).id) }
            (decision to stackSize) shouldBe (null to 1)
        }
        rule("702.29c", "an ability that triggers on the discard resolves before the draw") {
            val card = you.holds(creature(1, 1) {
                keywordAbility(KeywordAbility.cycling("{0}"))
                triggeredAbility { trigger = Triggers.self.isCycled(); effect = gainLife() }
            })
            val before = you.hand.size
            you.takes { CycleCard(it, card.id) }
            resolveTop()
            (you.life to you.hand.size) shouldBe (21 to before - 1)
            resolve()
            you.hand.size shouldBe before
        }
        rule("701.6a", "can be countered, and then nothing is drawn") {
            val before = you.hand.size
            you.takes { CycleCard(it, you.holds(cycler).id) }
            givePriorityTo(opponent)
            opponent.casts(
                targeting(TargetFilter.ActivatedOrTriggeredAbilityOnStack) { Effects.CounterAbility() },
                obj(state.stack.single())
            )
            resolve()
            you.hand.size shouldBe before
        }
        rule("602.2", "activates an ability that isn't a mana ability, whichever player cycles and whatever is fetched") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.anyPlayer.activatesAbility(excludeManaAbilities = true)
                    effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
                }
            })
            you.takes { CycleCard(it, you.holds(cycler).id) }
            resolve()
            (you.life to opponent.life) shouldBe (19 to 20)
            you.takes { TypecycleCard(it, you.holds(landcycler).id) }
            resolveTop()
            (you.life to opponent.life) shouldBe (18 to 20)
            resolve()
            if (decision != null) choose()
            givePriorityTo(opponent)
            opponent.takes { CycleCard(it, opponent.holds(cycler).id) }
            resolve()
            (you.life to opponent.life) shouldBe (18 to 19)
        }
        rule("707.10", "can be copied, with the life that was paid to activate it known to the copier") {
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.you.activatesAbility(excludeManaAbilities = true)
                    interveningIf = Conditions.CompareAmounts(DynamicAmounts.triggerLifeLost(), ComparisonOperator.GT, 0)
                    effect = Effects.MayPay(
                        Effects.PayDynamicLife(DynamicAmounts.triggerLifeLost()),
                        Effects.CopyTargetSpellOrAbility(EffectTarget.TriggeringEntity)
                    )
                }
            })
            val before = you.hand.size
            you.takes { CycleCard(it, you.holds(cycler).id) }
            resolve()
            (you.life to you.hand.size) shouldBe (20 to before + 1)
            val wraith = you.holds(creature(1, 1) { keywordAbility(KeywordAbility.Cycling(nonManaCost = CostAtom.PayLife(2))) })
            you.takes { CycleCard(it, wraith.id) }
            resolve()
            yes()
            resolve()
            (you.life to you.hand.size) shouldBe (16 to before + 3)
        }
    }

    keyword("Scavenge") {
        rule("702.97a", "exiles the card to put counters equal to its power on a creature") {
            val bear = you.controls(creature(1, 1))
            val ghoul = you.hasInGraveyard(creature(3, 3))
            you.controls(static(GrantActivatedAbility(
                scavengeAbility(ManaCost.parse("{1}")),
                GroupFilter(Filter.Creature.ownedByYou()),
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

    keyword(Keyword.RECOVER) {
        fun recovering(cost: String = "{0}") = sorcery(text = { recover(ManaCost.parse(cost)) }) { effect = gainLife() }
        fun Game.dies(creature: Obj) = you.does(creature) { Effects.Destroy(it) }

        rule("702.59a", "a creature is put into your graveyard: pay to return the card to your hand") {
            val card = you.hasInGraveyard(recovering("{1}{B}"))
            val bear = you.controls(creature(2, 2))
            you.addMana("{1}{B}")
            dies(bear)
            yes()
            card.zone shouldBe Zone.HAND
            you.floatingMana shouldBe 0
        }
        rule("702.59a", "exiles the card if you don't pay") {
            val card = you.hasInGraveyard(recovering("{1}{B}"))
            you.addMana("{1}{B}")
            dies(you.controls(creature(2, 2)))
            no()
            card.zone shouldBe Zone.EXILE
            you.floatingMana shouldBe 2
        }
        rule("702.59a", "exiles the card without asking if you can't pay") {
            val card = you.hasInGraveyard(recovering("{1}{B}"))
            you.addMana("{B}")
            dies(you.controls(creature(2, 2)))
            decision shouldBe null
            card.zone shouldBe Zone.EXILE
        }
        rule("702.59a", "two creatures die at once: the second trigger can't exile the returned card") {
            val card = you.hasInGraveyard(recovering("{1}{B}"))
            repeat(2) { you.controls(creature(2, 2)) }
            you.addMana("{2}{B}{B}")
            you.does(Effects.DestroyAll(Filter.Creature))
            yes()
            resolve()
            no()
            card.zone shouldBe Zone.HAND
        }
        rule("702.59a", "two creatures die at once: the second trigger can't return the exiled card") {
            val card = you.hasInGraveyard(recovering("{1}{B}"))
            repeat(2) { you.controls(creature(2, 2)) }
            you.addMana("{2}{B}{B}")
            you.does(Effects.DestroyAll(Filter.Creature))
            no()
            resolve()
            yes()
            card.zone shouldBe Zone.EXILE
        }
        rule("400.7", "a second trigger doesn't exile the card if it was returned, then discarded") {
            val card = you.hasInGraveyard(recovering("{1}{B}"))
            repeat(2) { you.controls(creature(2, 2)) }
            you.addMana("{1}{B}")
            you.does(Effects.DestroyAll(Filter.Creature))
            yes()
            card.zone shouldBe Zone.HAND
            you.casts(you.holds(spell(Patterns.Hand.discardHand())))
            resolve()
            decision shouldBe null
            card.zone shouldBe Zone.GRAVEYARD
        }
        rule("702.59a", "your graveyard is where the creatures you own go, whoever controls them") {
            val mine = you.hasInGraveyard(recovering())
            val theirs = opponent.hasInGraveyard(recovering())
            val stolen = you.controls(creature(2, 2))
            opponent.does(stolen) { Effects.GainControl(it) }
            stolen.controller shouldBe opponent
            dies(stolen)
            yes()
            resolve()
            (mine.zone to theirs.zone) shouldBe (Zone.HAND to Zone.GRAVEYARD)
        }
        rule("702.59a", "a creature put into an opponent's graveyard doesn't count") {
            val card = you.hasInGraveyard(recovering())
            dies(opponent.controls(creature(2, 2)))
            decision shouldBe null
            card.zone shouldBe Zone.GRAVEYARD
        }
        rule("702.59a", "a creature that leaves for another zone doesn't count") {
            val card = you.hasInGraveyard(recovering())
            you.does(you.controls(creature(2, 2))) { Effects.Exile(it) }
            decision shouldBe null
            card.zone shouldBe Zone.GRAVEYARD
        }
        rule("111.7", "a creature token is put into the graveyard too") {
            val card = you.hasInGraveyard(recovering())
            you.does(Effects.CreateToken(1, 1, setOf(Color.BLACK), setOf("Zombie")))
            dies(you.tokens.single())
            yes()
            card.zone shouldBe Zone.HAND
        }
        rule("702.59a", "a cost other than mana") {
            val card = you.hasInGraveyard(creature(2, 2) {
                recover(Effects.PayDynamicLife(DynamicAmounts.lifeTotal(Player.You) divRoundedUp 2), "Pay half your life, rounded up")
            })
            you.does(Effects.LoseLife(5, EffectTarget.Controller))
            dies(you.controls(creature(2, 2)))
            yes()
            (you.life to card.zone) shouldBe (7 to Zone.HAND)
        }

        // The card has to be in the graveyard already when the creature dies.
        val freeRecover: CardBuilder.() -> Unit = { recover(ManaCost.parse("{0}")) }
        rule("603.10a", "doesn't see its own death, or one at the same time") {
            val beast = you.controls(creature(2, 2, text = freeRecover))
            you.controls(creature(2, 2))
            you.does(Effects.DestroyAll(Filter.Creature))
            decision shouldBe null
            beast.zone shouldBe Zone.GRAVEYARD
        }
        rule("608.2n", "doesn't see the creature its own spell destroyed") {
            val rot = you.resolves(instant(text = freeRecover) { effect = Effects.Destroy(target(TargetFilter.Creature)) }, you.controls(creature(2, 2)))
            decision shouldBe null
            rot.zone shouldBe Zone.GRAVEYARD
        }
        rule("608.2n", "nor when that spell stops for a choice after destroying it") {
            val rot = you.resolves(instant(text = freeRecover) {
                val creature = target(TargetFilter.Creature)
                effect = Effects.Destroy(creature) then Effects.May(gainLife())
            }, you.controls(creature(2, 2)))
            yes()
            resolve()
            decision shouldBe null
            (you.life to rot.zone) shouldBe (21 to Zone.GRAVEYARD)
        }
        rule("704.3", "sees a creature its own spell dealt lethal damage, which dies after the spell is put away") {
            val bolt = you.resolves(instant(text = freeRecover) {
                effect = Effects.DealDamage(2, target(TargetFilter.Creature))
            }, you.controls(creature(2, 2)))
            yes()
            bolt.zone shouldBe Zone.HAND
        }
        rule("603.10a", "sees a creature that dies after it was milled or discarded by the same spell") {
            val milled = you.hasOnTopOfLibrary(recovering())
            val discarded = you.holds(recovering())
            you.does(you.controls(creature(2, 2))) { Patterns.Library.mill(1) then Patterns.Hand.discardHand() then Effects.Destroy(it) }
            yes()
            resolve()
            yes()
            listOf(milled.zone, discarded.zone) shouldBe listOf(Zone.HAND, Zone.HAND)
        }
        rule("603.10a", "doesn't see a creature that died before it was milled or discarded by the same spell") {
            val milled = you.hasOnTopOfLibrary(recovering())
            val discarded = you.holds(recovering())
            you.does(you.controls(creature(2, 2))) { Effects.Destroy(it) then Patterns.Library.mill(1) then Patterns.Hand.discardHand() }
            decision shouldBe null
            listOf(milled.zone, discarded.zone) shouldBe listOf(Zone.GRAVEYARD, Zone.GRAVEYARD)
        }
        rule("603.10a", "a card sacrificed to pay for an ability sees the creature that ability destroys") {
            val assassin = you.controls(creature(2, 2) {
                activatedAbility { cost = Costs.SacrificeSelf; effect = Effects.Destroy(target(TargetFilter.Creature)) }
                freeRecover()
            })
            you.activates(assassin, you.controls(creature(2, 2)))
            resolve()
            yes()
            assassin.zone shouldBe Zone.HAND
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
        rule("121.2c", "asks one player during their draws, and the others still make theirs") {
            you.hasInGraveyard(creature(1, 1) { keywordAbility(KeywordAbility.dredge(1)) })
            val wurm = you.controls(creature(5, 9) {
                triggeredAbility { trigger = Triggers.self.leaves(); effect = Effects.EachPlayerDrawsForDamageDealtToSource() }
            })
            you.does(Effects.DrawCards(2, EffectTarget.PlayerRef(Player.Each)))
            while (decision is YesNoDecision) no()
            listOf(you.hand.size, opponent.hand.size) shouldBe listOf(2, 2)
            you.resolves(damageSpell(1), wurm)
            opponent.resolves(damageSpell(1), wurm)
            you.does(wurm) { Effects.Destroy(it) }
            while (decision is YesNoDecision) no()
            listOf(you.hand.size, opponent.hand.size) shouldBe listOf(3, 3)
        }
    }
})
