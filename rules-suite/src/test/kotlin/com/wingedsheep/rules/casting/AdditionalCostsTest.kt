package com.wingedsheep.rules.casting

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.core.AlternativeCostType.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.dsl.mechanics.squad
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.effects.TextWordCategory
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther
import com.wingedsheep.sdk.scripting.targets.TargetSpellOrPermanent
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe

/** Keywords that offer an optional additional cost, and what paying it buys. */
class AdditionalCostsTest : RulesTest({

    keyword("Kicker") {
        fun card(text: KeywordAbility) = sorcery("{1}", text = { keywordAbility(text) }) {
            effect = Effects.If(Conditions.WasKicked, gainLife(4), gainLife(2))
        }
        rule("702.33a", "changes the spell only if it was kicked") {
            you.resolves(card(KeywordAbility.kicker("{2}")))
            you.life shouldBe 22
            you.resolves(card(KeywordAbility.kicker("{2}")), paying = "{3}", with = paying(ChoiceSlot.KICKED))
            you.life shouldBe 26
        }
        rule("702.33a", "may be a nonmana cost") {
            val fodder = you.controls(creature(1, 1))
            you.resolves(
                card(KeywordAbility.kicker(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))),
                with = paying(ChoiceSlot.KICKED, costs = costs(sacrificing = listOf(fodder))),
            )
            you.life shouldBe 24
            fodder.inGraveyard shouldBe true
        }
        rule("702.33a", "one kicker can require both mana and a sacrifice") {
            val spell = card(KeywordAbility.kicker("{R}", Costs.additional.SacrificePermanent(GameObjectFilter.Land)))
            val land = you.controls(land())
            val kicked = paying(ChoiceSlot.KICKED, costs = costs(sacrificing = listOf(land)))
            illegal { you.casts(spell, paying = "{1}", with = kicked) }
            you.casts(spell, paying = "{1}{R}", with = kicked)
            land.inGraveyard shouldBe true
            resolve()
            you.life shouldBe 24
        }
        rule("702.33g", "another target is required only when kicked and must differ from the first") {
            val spell = you.holds(instant(text = { keywordAbility(KeywordAbility.kicker("{1}")) }) {
                effect = Effects.Tap(target(TargetFilter.Creature))
                val first = kickerTarget(TargetFilter.Creature)
                val other = kickerTarget(TargetOther(TargetObject(filter = TargetFilter.Creature)))
                kickerEffect = Effects.Tap(first) then Effects.Tap(other)
            })
            val first = you.controls(creature(1, 1))
            you.addMana("{1}")
            fun offered() = you.legalActions.filterIsInstance<CastSpell>().filter { it.cardId == spell.id }
            offered().single().declaredCostSlot shouldBe null
            val second = opponent.controls(creature(1, 1))
            offered().any { it.declaredCostSlot == ChoiceSlot.KICKED } shouldBe true
            illegal { you.casts(spell, first, first, with = paying(ChoiceSlot.KICKED)) }
            you.resolves(spell, first, second, with = paying(ChoiceSlot.KICKED))
            (first.isTapped to second.isTapped) shouldBe (true to true)
        }
        val restrictedX = creature(1, 2, cost = "{2}", type = "Artifact Creature — Golem") {
            keywordAbility(KeywordAbility.kicker("{X}", xPayment = XManaPayment.DISTINCT_COLORS))
            replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.conditional(
                Conditions.WasKicked, DynamicAmounts.xValue(), DynamicAmounts.fixed(0)
            )))
        }
        fact("only distinct colors may pay X, with no restriction on the base cost") {
            val kicked = paying(ChoiceSlot.KICKED)
            illegal { you.casts(restrictedX, x = 2, paying = "{2}{B}{B}", with = kicked) }
            illegal { you.casts(restrictedX, x = 2, paying = "{3}{R}", with = kicked) }
            illegal { you.casts(restrictedX, x = 6, paying = "{2}{W}{U}{B}{R}{G}{G}", with = kicked) }
            you.resolves(restrictedX, x = 0, paying = "{2}", with = kicked).counters() shouldBe 0
            you.resolves(restrictedX, x = 2, paying = "{W}{W}{W}{U}", with = kicked).counters() shouldBe 2
            you.resolves(restrictedX, x = 5, paying = "{2}{W}{U}{B}{R}{G}", with = kicked).counters() shouldBe 5
        }
        fact("the offered X reserves enough mana for the base and counts each color once") {
            val card = you.holds(restrictedX)
            fun maximum() = driver.legalActions(you.id).single {
                val cast = it.action as? CastSpell
                cast?.cardId == card.id && cast.declaredCostSlot == ChoiceSlot.KICKED
            }.maxAffordableX
            you.addMana("{W}{U}{B}")
            maximum() shouldBe 1
            you.addMana("{2}{B}{B}")
            maximum() shouldBe 3
        }
        val reducer = static(ModifySpellCost(
            SpellCostTarget.YouCast(GameObjectFilter.Artifact), CostModification.ReduceGeneric(1)
        ))
        rule("601.2f", "reductions can pay the entire kicker without changing the announced X") {
            repeat(3) { you.controls(reducer) }
            val spell = you.holds(restrictedX)
            val offer = driver.legalActions(you.id).single {
                val cast = it.action as? CastSpell
                cast?.cardId == spell.id && cast.declaredCostSlot == ChoiceSlot.KICKED
            }
            offer.affordable shouldBe true
            offer.maxAffordableX shouldBe 1
            you.resolves(spell, x = 1, paying = "", with = paying(ChoiceSlot.KICKED)).counters() shouldBe 1
        }
        rule("601.2f", "only the remaining mana on a reduced X needs distinct colors") {
            repeat(3) { you.controls(reducer) }
            val kicked = paying(ChoiceSlot.KICKED)
            illegal { you.casts(restrictedX, x = 3, paying = "{W}{W}", with = kicked) }
            illegal { you.casts(restrictedX, x = 3, paying = "{1}{W}", with = kicked) }
            you.resolves(restrictedX, x = 3, paying = "{W}{U}", with = kicked).counters() shouldBe 3
            you.resolves(restrictedX, x = 6, paying = "{W}{U}{B}{R}{G}", with = kicked).counters() shouldBe 6
        }
        rule("601.2f", "reductions also cover the fixed generic mana of a kicker") {
            repeat(3) { you.controls(reducer) }
            val spell = artifact("{2}") { keywordAbility(KeywordAbility.kicker("{1}{R}")) }
            you.resolves(spell, paying = "{R}", with = paying(ChoiceSlot.KICKED))
        }
        rule("601.2f", "what a kicker leaves of the reductions pays a printed X") {
            repeat(3) { you.controls(reducer) }
            val spell = you.holds(artifact("{X}") {
                keywordAbility(KeywordAbility.kicker("{1}"))
                replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.xValue()))
            })
            you.addMana("{R}")
            driver.legalActions(you.id).single {
                val cast = it.action as? CastSpell
                cast?.cardId == spell.id && cast.declaredCostSlot == ChoiceSlot.KICKED
            }.maxAffordableX shouldBe 3
            you.resolves(spell, x = 3, paying = "", with = paying(ChoiceSlot.KICKED)).counters() shouldBe 3
        }
        rule("601.2f", "each mode of a kicked spell is offered at the price its own targets give") {
            val target = you.controls(creature(1, 1))
            you.controls(static(ModifySpellCost(
                SpellCostTarget.YouCast(GameObjectFilter.Any), CostModification.ReduceGenericBy(CostReductionSource.ChosenTargets())
            )))
            val spell = you.holds(sorcery("{R}", text = { keywordAbility(KeywordAbility.kicker("{2}")) }) {
                modal(chooseCount = 1) {
                    mode("Tap") { effect = Effects.Tap(target(TargetFilter.Creature)) }
                    mode("Gain life", gainLife())
                }
            })
            you.addMana("{R}{R}")
            driver.legalActions(you.id).single {
                val cast = it.action as? CastSpell
                cast?.cardId == spell.id && cast.declaredCostSlot == ChoiceSlot.KICKED
            }.modalEnumeration!!.modes.map { it.available } shouldBe listOf(true, false)
            you.casts(spell, target, paying = "") { paying(ChoiceSlot.KICKED)().copy(chosenModes = listOf(0)) }
            resolve()
            target.isTapped shouldBe true
        }
        rule("702.33c", "multikicker may be paid any number of times") {
            you.resolves(
                sorcery("{1}", text = { keywordAbility(KeywordAbility.multikicker("{1}")) }) {
                    effect = Effects.GainLife(DynamicAmounts.castChoice(ChoiceSlot.KICKED))
                },
                paying = "{4}", with = paying(ChoiceSlot.KICKED, 3),
            )
            you.life shouldBe 23
        }
    }

    keyword("Buyback") {
        val buyback = sorcery("{2}", text = { keywordAbility(KeywordAbility.buyback("{3}{R}")) }) {
            effect = gainLife()
        }
        val reducer = artifact { staticAbility { ability = ModifySpellCost(SpellCostTarget.AnyCaster(GameObjectFilter.Any),
            CostModification.ReduceGeneric(2), optionalCost = ChoiceSlot.BOUGHT_BACK) } }

        rule("601.2f", "a buyback reduction applies to either player and only to the extra payment") {
            opponent.controls(reducer)
            you.resolves(buyback, paying = "{3}{R}", with = paying(ChoiceSlot.BOUGHT_BACK)).zone shouldBe Zone.HAND
            you.resolves(buyback, paying = "{2}").zone shouldBe Zone.GRAVEYARD
        }
        rule("601.2f", "stacking reductions leave the colored buyback mana and the base cost intact") {
            repeat(2) { you.controls(reducer) }
            you.resolves(buyback, paying = "{2}{R}", with = paying(ChoiceSlot.BOUGHT_BACK)).zone shouldBe Zone.HAND
        }

        rule("702.27a", "returns the spell to its owner's hand as it resolves") {
            val spell = you.resolves(
                sorcery("{1}", text = { keywordAbility(KeywordAbility.buyback("{3}")) }) { effect = gainLife() },
                paying = "{4}", with = paying(ChoiceSlot.BOUGHT_BACK),
            )
            spell.zone shouldBe Zone.HAND
        }
    }

    keyword(Keyword.ENTWINE) {
        fact("both modes can target the same permanent, even when the first mode pauses for a choice") {
            val spell = instant(text = { entwine("{1}") }) {
                entwineModal {
                    mode("Change a basic land type") {
                        val subject = target(TargetSpellOrPermanent())
                        effect = Effects.ChangeWordInText(setOf(TextWordCategory.BASIC_LAND_TYPE), subject, Duration.Permanent)
                    }
                    mode("Tap a land") { effect = Effects.Tap(target(TargetFilter.Land)) }
                }
            }
            val forest = opponent.controls(land("Basic Land — Forest"))
            val one = listOf(chosenTarget(forest))
            you.resolves(spell, forest, forest, paying = "{1}") {
                paying(ChoiceSlot.ENTWINED)().copy(chosenModes = listOf(0, 1), modeTargetsOrdered = listOf(one, one))
            }
            forest.isTapped shouldBe false
            changeWord("Forest", "Island")
            forest.subtypes shouldBe setOf("Island")
            forest.isTapped shouldBe true
        }
        rule("702.42a", "chooses every mode") {
            you.resolves(
                sorcery("{1}", text = { entwine("{2}") }) {
                    entwineModal {
                        mode("You gain 1 life", gainLife(1))
                        mode("You gain 3 life", gainLife(3))
                    }
                },
                paying = "{3}",
                with = { paying(ChoiceSlot.ENTWINED)().copy(chosenModes = listOf(0, 1)) },
            )
            you.life shouldBe 24
        }
    }

    keyword(Keyword.REPLICATE) {
        rule("702.56a", "copies the spell for each time it was paid") {
            you.resolves(
                sorcery("{1}", text = { keywordAbility(KeywordAbility.replicate("{1}")) }) { effect = gainLife() },
                paying = "{3}", with = paying(ChoiceSlot.REPLICATED, 2),
            )
            you.life shouldBe 23
        }
    }

    keyword(Keyword.SQUAD) {
        rule("702.157a", "creates a token copy for each time it was paid") {
            you.resolves(
                creature(2, 2, cost = "{1}") { squad("{1}") },
                paying = "{3}", with = paying(ChoiceSlot.SQUAD, 2),
            )
            you.tokens.map { it.stats } shouldBe listOf(2 to 2, 2 to 2)
        }
    }

    keyword(Keyword.OFFSPRING) {
        rule("702.175a", "creates a 1/1 token copy") {
            you.resolves(
                creature(3, 3, Keyword.FLYING, cost = "{1}") {
                    keywordAbility(KeywordAbility.offspring("{2}"))
                    triggeredAbility {
                        trigger = Triggers.self.enters()
                        interveningIf = Conditions.WasKicked
                        effect = Effects.CreateTokenCopyOfSelf(overridePower = 1, overrideToughness = 1)
                    }
                },
                paying = "{3}", with = paying(ChoiceSlot.KICKED),
            )
            you.tokens.single().stats shouldBe (1 to 1)
            you.tokens.single() has Keyword.FLYING shouldBe true
        }
    }

    keyword(Keyword.BARGAIN) {
        rule("702.166a", "sacrifices an artifact, enchantment or token") {
            val spell = sorcery("{1}", text = { bargain() }) {
                effect = Effects.If(Conditions.WasBargained, gainLife(5), gainLife(1))
            }
            val bear = you.controls(creature(1, 1))
            val trinket = you.controls(artifact())
            illegal { you.casts(spell, with = paying(ChoiceSlot.BARGAINED, costs = costs(sacrificing = listOf(bear)))) }
            you.resolves(spell, with = paying(ChoiceSlot.BARGAINED, costs = costs(sacrificing = listOf(trinket))))
            you.life shouldBe 25
        }
    }

    keyword(Keyword.CASUALTY) {
        rule("702.153a", "sacrifices a creature with power N or greater to copy the spell") {
            val spell = sorcery("{1}", text = { keywordAbility(KeywordAbility.casualty(2)) }) { effect = gainLife() }
            val small = you.controls(creature(1, 1))
            val big = you.controls(creature(2, 2))
            illegal { you.casts(spell) { copy(casualtyCreature = small.id) } }
            you.resolves(spell) { copy(casualtyCreature = big.id) }
            you.life shouldBe 22
            big.inGraveyard shouldBe true
        }
    }

    keyword(Keyword.CONSPIRE) {
        rule("702.78a", "taps two creatures sharing a color with the spell to copy it") {
            val spell = sorcery("{R}", text = { keywordAbility(KeywordAbility.Conspire) }) { effect = gainLife() }
            val red = List(2) { you.controls(creature(1, 1, cost = "{R}")) }
            val blue = you.controls(creature(1, 1, cost = "{U}"))
            illegal { you.casts(spell) { copy(conspiredCreatures = listOf(red[0].id, blue.id)) } }
            you.resolves(spell) { copy(conspiredCreatures = red.map { it.id }) }
            you.life shouldBe 22
            red.map { it.isTapped } shouldBe listOf(true, true)
        }
    }

    keyword(Keyword.TEAMWORK) {
        rule("702.194a", "taps creatures with total power N or more") {
            val spell = sorcery("{1}", text = { teamwork(3) }) {
                effect = Effects.If(Conditions.TeamworkWasPaid, gainLife(5), gainLife(1))
            }
            val team = List(2) { you.controls(creature(2, 2)) }
            illegal { you.casts(spell, with = paying(ChoiceSlot.TEAMWORK, costs = costs(choosing = team.take(1)))) }
            you.resolves(spell, with = paying(ChoiceSlot.TEAMWORK, costs = costs(choosing = team)))
            you.life shouldBe 25
        }
    }

    keyword(Keyword.SPLICE) {
        rule("608.2h", "a countered spell still supplies every spliced card name") {
            fun arcane() = instant("{1}", "Instant — Arcane", { splice("{1}") }) { effect = gainLife() }
            val rider = arcane()
            val first = you.holds(rider)
            val duplicate = you.holds(rider)
            val second = you.holds(arcane())
            val other = you.holds(arcane())
            val original = you.casts(arcane(), paying = "{3}") {
                copy(splicedCardIds = listOf(first.id, second.id))
            }
            opponent.resolves(instant {
                val spell = target(TargetFilter.SpellOnStack)
                val controller = Player.ControllerOf("target spell", spell)
                effect = Effects.CounterSpell() then Effects.RevealHand(EffectTarget.PlayerRef(controller)) then Effects.Pipeline {
                    discard(gather(Zone.HAND, controller, GameObjectFilter.Any.sharingNameWithCardSplicedOnto(spell)), controller)
                }
            }, original)
            you.hand shouldBe listOf(other)
            you.graveyard.toSet() shouldBe setOf(original, first, duplicate, second)
            you.life shouldBe 20
        }
        rule("702.47a", "a lock on the names spliced onto a spell leaves the spell's own name castable") {
            val rider = instant("{1}", "Instant — Arcane", { splice("{1}") }) { effect = gainLife() }
            val host = instant("{1}", "Instant — Arcane") { effect = gainLife() }
            val card = you.holds(rider)
            val original = you.casts(host, paying = "{2}") { copy(splicedCardIds = listOf(card.id)) }
            opponent.resolves(instant {
                val spell = target(TargetFilter.SpellOnStack)
                effect = Effects.CantCastSpells(
                    EffectTarget.PlayerRef(Player.You), spellFilter = GameObjectFilter.Any.sharingNameWithCardSplicedOnto(spell)
                )
            }, original)
            illegal { opponent.casts(rider) }
            opponent.resolves(host).inGraveyard shouldBe true
        }
        rule("702.47a", "adds the spliced card's text to an Arcane spell and keeps the card in hand") {
            val rider = you.holds(instant("{5}", "Instant — Arcane", { splice("{1}") }) { effect = gainLife(3) })
            you.resolves(
                instant("{1}", "Instant — Arcane") { effect = gainLife(1) },
                paying = "{2}",
            ) { copy(splicedCardIds = listOf(rider.id)) }
            you.life shouldBe 24
            rider.zone shouldBe Zone.HAND
        }
        rule("702.47a", "the spliced card charges its nonmana cost only when spliced") {
            fun rider() = instant("{1}", "Instant — Arcane", {
                splice(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))
            }) { effect = gainLife(3) }
            you.resolves(rider())
            val card = you.holds(rider())
            val host = you.holds(instant("{1}", "Instant — Arcane") { effect = gainLife(1) })
            fun offer() = driver.legalActions(you.id).single { (it.action as? CastSpell)?.splicedCardIds == listOf(card.id) }
            offer().affordable shouldBe false
            illegal { you.casts(host) { copy(splicedCardIds = listOf(card.id)) } }
            val fodder = you.controls(creature(1, 1))
            you.addMana("{1}")
            (offer().affordable to offer().additionalCostInfo?.validSacrificeTargets) shouldBe (true to listOf(fodder.id))
            driver.replaceState(state.updateEntity(you.id) { it.with(com.wingedsheep.engine.state.components.player.ManaPoolComponent()) })
            you.resolves(host) {
                copy(splicedCardIds = listOf(card.id), additionalCostPayment = costs(sacrificing = listOf(fodder)))
            }
            fodder.inGraveyard shouldBe true
            card.zone shouldBe Zone.HAND
            you.life shouldBe 27
        }

        rule("702.47a", "an opponent who gains life as the splice cost is named with the cast", players = 3) {
            val card = you.holds(instant("{1}", "Instant — Arcane", { splice(Costs.additional.OthersGainLife(5)) }) { effect = gainLife(3) })
            val host = you.holds(instant("{0}", "Instant — Arcane") { effect = gainLife(1) })
            val offers = you.legalActions.filterIsInstance<CastSpell>().filter { it.splicedCardIds == listOf(card.id) }
            offers.map { it.additionalCostPayment?.lifeGainRecipient }.toSet() shouldBe setOf(opponent.id, thirdPlayer.id)
            you.resolves(host) {
                copy(splicedCardIds = listOf(card.id), additionalCostPayment = AdditionalCostPayment(lifeGainRecipient = thirdPlayer.id))
            }
            listOf(you.life, opponent.life, thirdPlayer.life) shouldBe listOf(24, 20, 25)
        }

        rule("702.47a", "onto a spell with {X}, whichever way that spell is paid for") {
            val card = you.holds(instant("{5}", "Instant — Arcane", { splice("{1}") }) { effect = gainLife(5) })
            val shoal = you.holds(instant("{X}{G}", "Instant — Arcane", {
                selfAlternativeCost = SelfAlternativeCost(ManaCost.ZERO, additionalCosts = listOf(
                    Costs.additional.ExileCards(filter = GameObjectFilter.Creature.manaValueEqualsX(), fromZone = CostZone.HAND)
                ))
            }) { effect = Effects.GainLife(DynamicAmounts.xValue()) })
            val payer = you.holds(creature(2, 2, cost = "{3}"))
            you.addMana("{G}{G}{G}{G}")
            val offers = driver.legalActions(you.id).filter { (it.action as? CastSpell)?.splicedCardIds == listOf(card.id) }
            offers.map { Triple((it.action as CastSpell).xValue, it.hasXCost, it.maxAffordableX) } shouldContainExactlyInAnyOrder
                listOf(Triple(null, true, 2), Triple(3, false, null))
            val free = offers.single { !it.hasXCost }.action as CastSpell
            you.takes { free.copy(additionalCostPayment = costs(exiling = listOf(payer))) }
            resolve()
            (you.life to payer.zone) shouldBe (28 to Zone.EXILE)
        }

        rule("702.47a", "only onto a spell with the quality it names") {
            val arcane = you.holds(instant("{5}", "Instant — Arcane", { splice("{1}") }) { effect = gainLife(3) })
            val any = you.holds(instant("{5}", text = { keywordAbility(KeywordAbility.Splice(ManaCost.parse("{1}"), onto = null)) }) { effect = gainLife(5) })
            illegal { you.casts(instant("{1}") { effect = gainLife(1) }, paying = "{2}") { copy(splicedCardIds = listOf(arcane.id)) } }
            illegal { you.casts(creature(1, 1, cost = "{1}"), paying = "{2}") { copy(splicedCardIds = listOf(any.id)) } }
            you.resolves(instant("{1}") { effect = gainLife(1) }, paying = "{2}") { copy(splicedCardIds = listOf(any.id)) }
            you.life shouldBe 26
        }
    }

    keyword("Gift") {
        rule("702.174a", "promises an opponent the gift, which they get when the permanent enters") {
            you.resolves(creature(2, 2, cost = "{1}") {
                gift(GiftKind.CARD)
                triggeredAbility {
                    trigger = Triggers.self.enters()
                    interveningIf = Conditions.GiftWasPromised
                    effect = gainLife(3)
                }
            }) { copy(giftRecipient = opponent.id) }
            opponent.hand.size shouldBe 1
            you.life shouldBe 23
        }
    }

    keyword("Collect evidence") {
        rule("701.59a", "exiles cards from your graveyard with total mana value N or more") {
            val cards = List(2) { you.hasInGraveyard(creature(1, 1, cost = "{3}")) }
            val spell = sorcery("{1}", text = { collectEvidence(6) }) {
                effect = Effects.If(Conditions.WasEvidenceCollected, gainLife(5), gainLife(1))
            }
            illegal {
                you.casts(spell, with = paying(ChoiceSlot.EVIDENCE_COLLECTED, costs = costs(exiling = cards.take(1))))
            }
            you.resolves(spell, with = paying(ChoiceSlot.EVIDENCE_COLLECTED, costs = costs(exiling = cards)))
            you.life shouldBe 25
        }
    }

    section("Mandatory additional costs") {
        fun altar() = sorcery("{1}", text = {
            additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))
        }) { effect = gainLife(3) }

        rule("601.2h", "a spell can't be cast unless all of its costs can be paid") {
            val card = you.holds(altar())
            illegal { you.casts(card) }
            val fodder = you.controls(creature(1, 1))
            you.casts(card) { copy(additionalCostPayment = costs(sacrificing = listOf(fodder))) }
            fodder.inGraveyard shouldBe true
        }
        rule("118.9d", "still apply when the spell is cast for an alternative cost") {
            val fodder = you.controls(creature(1, 1))
            val card = you.hasInGraveyard(sorcery("{5}", text = {
                keywordAbility(KeywordAbility.flashback("{1}"))
                additionalCost(Costs.additional.SacrificePermanent(GameObjectFilter.Creature))
            }) { effect = gainLife(3) })
            illegal { you.casts(card, paying = "{1}", with = via(FLASHBACK)) }
            you.casts(card, paying = "{1}", with = via(FLASHBACK, costs(sacrificing = listOf(fodder))))
        }
        rule("701.59a", "evidence for the mana value of its targets") {
            val target = opponent.controls(artifact("{3}"))
            val necropsy = instant(text = { additionalCost(Costs.additional.CollectEvidenceForTargetsTotalManaValue) }) {
                val it = target(TargetFilter.Artifact)
                effect = Effects.Destroy(it)
            }
            val evidence = List(2) { you.hasInGraveyard(artifact("{2}")) }
            illegal { you.casts(necropsy, target) { copy(additionalCostPayment = costs(exiling = evidence.take(1))) } }
            you.resolves(necropsy, target) { copy(additionalCostPayment = costs(exiling = evidence)) }
            target.inGraveyard shouldBe true
        }
        rule("702.138a", "other cards with so many card types among them") {
            val goyf = you.hasInGraveyard(creature(2, 2) { keywordAbility(KeywordAbility.escape("{1}", Costs.additional.ExileOtherCardsWithCardTypes(2))) })
            val fuel = listOf(artifact(), enchantment()).map { you.hasInGraveyard(it) }
            illegal { you.casts(goyf, paying = "{1}", with = via(AlternativeCostType.ESCAPE, costs(exiling = listOf(goyf, fuel[0])))) }
            you.casts(goyf, paying = "{1}", with = via(AlternativeCostType.ESCAPE, costs(exiling = fuel)))
            resolve()
            goyf.onBattlefield shouldBe true
        }
        rule("118.9a", "its own alternative cost, or for nothing, but not both") {
            val card = you.holds(instant("{5}", text = { selfAlternativeCost = SelfAlternativeCost(manaCost = ManaCost.parse("{1}")) }) { effect = gainLife() })
            you.controls(static(MayCastWithoutPayingManaCost()))
            illegal { you.casts(card, paying = "{1}") { copy(useWithoutPayingManaCost = true, useAlternativeCost = true, alternativeCostType = AlternativeCostType.SELF_ALTERNATIVE) } }
            you.casts(card, paying = "") { copy(useWithoutPayingManaCost = true) }
        }
        fact("removing counters, each of which makes it cheaper") {
            val titan = you.holds(creature(6, 6, cost = "{5}{G}") { additionalCost(Costs.additional.RemoveXCounters(counterType = CounterType.PLUS_ONE_PLUS_ONE, filter = GameObjectFilter.Creature, reductionPerCounter = 2)) })
            val bear = you.controls(creature(1, 1)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 3)
            fun removing(count: Int): CastSpell.() -> CastSpell = { copy(xValue = count, additionalCostPayment = AdditionalCostPayment(distributedCounterRemovals = listOf(DistributedCounterRemoval(bear.id, CounterType.PLUS_ONE_PLUS_ONE.name, count)))) }
            illegal { you.casts(titan, paying = "{1}{G}", with = removing(1)) }
            you.casts(titan, paying = "{1}{G}", with = removing(2))
            bear.counters() shouldBe 1
        }
    }
})
