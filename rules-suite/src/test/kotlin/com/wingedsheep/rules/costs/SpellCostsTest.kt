package com.wingedsheep.rules.costs

import com.wingedsheep.engine.core.*
import com.wingedsheep.rules.support.*
import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.dsl.*
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.model.*
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.conditions.*
import com.wingedsheep.sdk.scripting.costs.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.*
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import io.kotest.assertions.withClue
import io.kotest.matchers.*
import io.kotest.matchers.collections.*

/** What a spell asks for besides its mana cost, when it may be cast at all, and what "unless you pay" asks. */
class SpellCostsTest : RulesTest({

    val creatures = Filter.Creature
    val idle = Effects.Composite(emptyList())
    val plusOne = CounterType.PLUS_ONE_PLUS_ONE

    fun costing(cost: AdditionalCost, mana: String = "{0}", life: DynamicAmount = DynamicAmounts.fixed(1)) =
        instant(mana, text = { additionalCost(cost) }) { effect = Effects.GainLife(life) }

    fun Game.cast(cost: AdditionalCost, payment: AdditionalCostPayment, paying: String = "") =
        you.resolves(costing(cost), paying = paying, with = { copy(additionalCostPayment = payment) })

    fun atRandom(filter: Filter = Filter.Any, minCount: Int = 0) =
        Costs.additional.DiscardVariableCards(minCount, filter, random = true)

    fun Game.offer(card: Obj) = driver.legalActions(you.id).filter { it.affordable }
        .singleOrNull { (it.action as? CastSpell)?.cardId == card.id }

    section("Additional costs") {
        for (count in 0..3) {
            rule("601.2f", "sacrifice half of $count lands rounded up, before paying mana") {
                val lands = List(count) { you.controls(land()) }
                you.controls(creature(1, 1))
                opponent.controls(land())
                val spell = you.holds(costing(Costs.additional.SacrificeHalfRoundedUp(Filter.Land)))
                val required = (count + 1) / 2
                fun pay(n: Int) = costs(sacrificing = lands.take(n))
                if (required > 0) illegal {
                    you.casts(spell, with = { copy(additionalCostPayment = pay(required - 1)) })
                }
                if (required < count) illegal {
                    you.casts(spell, with = { copy(additionalCostPayment = pay(required + 1)) })
                }
                if (count == 0) you.resolves(spell)
                else you.resolves(spell, with = { copy(additionalCostPayment = pay(required)) })
                lands.count { it.inGraveyard } shouldBe required
                you.life shouldBe 21
            }
        }

        rule("601.2f", "half the lands is counted the same way when the spell is cast from the library") {
            you.controls(static(PlayFromTopOfLibrary))
            val lands = List(3) { you.controls(land()) }
            val spell = you.hasOnTopOfLibrary(costing(Costs.additional.SacrificeHalfRoundedUp(Filter.Land)))
            offer(spell)!!.additionalCostInfo!!.sacrificeCount shouldBe 2
            you.resolves(spell, with = { copy(additionalCostPayment = costs(sacrificing = lands.take(2))) })
            lands.count { it.inGraveyard } shouldBe 2
            you.life shouldBe 21
        }
        rule("601.2g", "the lands a spell sacrifices can be tapped for its mana first") {
            val lands = List(4) { you.controls(land("Basic Land — Forest", name = "Woods")) }
            val spell = you.holds(costing(Costs.additional.SacrificeHalfRoundedUp(Filter.Land), "{2}{G}{G}"))
            you.resolves(spell, paying = "", with = {
                copy(additionalCostPayment = costs(sacrificing = lands.take(2)), paymentStrategy = PaymentStrategy.AutoPay)
            })
            lands.count { it.inGraveyard } shouldBe 2
            lands.drop(2).all { it.isTapped } shouldBe true
            you.life shouldBe 21
        }

        rule("601.2h", "an alternative cost requiring a land and another card offers both discards only with two cards") {
            val spell = you.holds(instant("{7}", text = {
                selfAlternativeCost = SelfAlternativeCost(
                    ManaCost.parse("{0}"),
                    listOf(Costs.additional.DiscardCards(filter = Filter.Land), Costs.additional.DiscardCards())
                )
            }) { effect = gainLife() })
            val land = you.holds(land())
            offer(spell) shouldBe null
            val second = you.holds(creature(1, 1))
            val picker = offer(spell)!!.additionalCostInfo!!
            picker.validDiscardTargets shouldBe listOf(land.id)
            picker.alsoRequired.single().validDiscardTargets.toSet() shouldBe setOf(land.id, second.id)
            illegal {
                you.casts(spell, paying = "", with = via(
                    AlternativeCostType.SELF_ALTERNATIVE, costs(discarding = listOf(land, land))
                ))
            }
            you.resolves(spell, paying = "", with = via(
                AlternativeCostType.SELF_ALTERNATIVE, costs(discarding = listOf(land, second))
            ))
            (land.inGraveyard && second.inGraveyard) shouldBe true
        }
        rule("601.2h", "a spell can't be cast without its additional cost") {
            illegal { you.casts(costing(Costs.additional.DiscardCards())) }
        }
        fact("as many as it says, not of what doesn't fit, and none at all unless each can be paid") {
            fun rejects(cost: AdditionalCost, vararg payments: AdditionalCostPayment, x: Int? = null) = payments.forEach {
                illegal { you.casts(costing(cost), x = x, with = { copy(additionalCostPayment = it) }) }
            }
            val feast = costing(Costs.additional.SacrificePermanents(creatures, minCount = 1))
            you.canCast(you.holds(feast)) shouldBe false
            val (one, two) = List(2) { you.controls(creature(1, 1)) }
            val cards = List(2) { you.holds(land()) }
            rejects(Costs.additional.DiscardCards(), costs(discarding = cards))
            rejects(Costs.additional.SacrificePermanents(creatures, minCount = 1), costs())
            rejects(Costs.additional.SacrificeX(creatures), costs(choosing = listOf(one)), costs(), x = 2)
            you.resolves(costing(Costs.additional.TapPermanentsVariable()), with = { copy(additionalCostPayment = costs(choosing = listOf(one))) })
            one.isTapped shouldBe true
            rejects(Costs.additional.TapPermanentsVariable(), costs(choosing = listOf(one)))
            val both = instant(text = { additionalCost(Costs.additional.DiscardCards()); additionalCost(Costs.additional.SacrificePermanent(creatures)) }) { effect = gainLife() }
            for (half in listOf(costs(discarding = cards.take(1)), costs(sacrificing = listOf(two)))) illegal { you.casts(both, with = { copy(additionalCostPayment = half) }) }
            you.resolves(both, with = { copy(additionalCostPayment = costs(discarding = cards.take(1), sacrificing = listOf(two))) })
            cards[0].inGraveyard && two.inGraveyard shouldBe true
        }
        rule("601.2h", "a card, or X cards, discarded at random go last, after the mana") {
            for ((random, x) in listOf(Costs.additional.DiscardCards(random = true) to null, Costs.additional.DiscardVariableCards(random = true) to 1)) {
                // The spell and the card are still in hand while the mana is made: {C}{C}, or {C} once one is discarded.
                val library = you.controls(artifact { activatedAbility {
                    cost = Costs.Tap
                    manaAbility = true
                    effect = Effects.AddColorlessMana(DynamicAmounts.cardsInYourHand())
                } })
                val card = you.holds(land())
                you.resolves(
                    costing(Costs.additional.Composite(listOf(Costs.additional.PayLife(1), random)), mana = "{2}"),
                    x = x, paying = "", with = { copy(paymentStrategy = PaymentStrategy.AutoPay) }
                )
                (library.isTapped to card.inGraveyard) shouldBe (true to true)
            }
        }
        rule("701.9b", "X cards discarded at random: you announce X, but don't choose the cards") {
            val cards = List(4) { you.holds(land()) }
            val dreams = you.holds(costing(atRandom(), life = DynamicAmounts.xValue()))
            // The spell itself is on the stack by then, so it is never one of the cards.
            with(offer(dreams)!!) { Triple(hasXCost, maxAffordableX, additionalCostInfo) shouldBe Triple(true, 4, null) }
            illegal { you.casts(dreams, x = 5) }
            illegal { you.casts(dreams, x = 1) { copy(additionalCostPayment = costs(discarding = cards.take(1))) } }
            you.casts(dreams, x = 3)
            decision shouldBe null
            (you.hand.size to cards.count { it.inGraveyard }) shouldBe (1 to 3)
            resolve()
            you.life shouldBe 23
            you.resolves(costing(atRandom(), life = DynamicAmounts.xValue()), x = 0)
            (you.life to you.hand.size) shouldBe (23 to 1)
        }
        fact("X cards of a kind at random, no fewer than it says") {
            val (land, bear) = you.holds(land()) to you.holds(creature(1, 1))
            val spell = costing(atRandom(creatures, minCount = 1))
            illegal { you.casts(spell, x = 0) }
            illegal { you.casts(spell, x = 2) }
            you.resolves(spell, x = 1)
            (land.zone to bear.zone) shouldBe (Zone.HAND to Zone.GRAVEYARD)
            you.canCast(you.holds(spell)) shouldBe false
        }
        rule("118.9", "a spell with no mana cost can be cast for its own alternative cost, once that is allowed") {
            val cook = you.holds(creature(3, 3, cost = "") {
                selfAlternativeCost = SelfAlternativeCost(
                    ManaCost.parse("{B/R}"),
                    condition = Conditions.CompareAmounts(DynamicAmounts.cardsDiscardedThisTurn(), ComparisonOperator.GTE, 1)
                )
            })
            you.canCast(cook) shouldBe false
            you.holds(land())
            you.does(Effects.Discard(1, EffectTarget.Controller))
            if (decision != null) choose(you.hand.first { it != cook })
            illegal { you.casts(cook, paying = "") }
            you.resolves(cook, paying = "{R}", with = via(AlternativeCostType.SELF_ALTERNATIVE))
            cook.onBattlefield shouldBe true
        }
        rule("118.9d", "X is still asked for, and paid, when the mana cost isn't") {
            val free = "without paying its mana cost"
            val ways = listOf(
                Triple(free, 3, { cast: CastSpell -> cast.useWithoutPayingManaCost }),
                Triple("for its own other cost", 3, { cast: CastSpell -> cast.alternativeCostType == AlternativeCostType.SELF_ALTERNATIVE }),
                // The card discarded instead of paying the mana cost isn't one of the X.
                Triple("for a cost something else gives it", 2, { cast: CastSpell -> cast.alternativeCostType == AlternativeCostType.GRANTED }),
            )
            you.controls(static(MayCastWithoutPayingManaCost()))
            you.controls(static(GrantAlternativeCastingCost("{0}", additionalCosts = listOf(Costs.additional.DiscardCards()))))
            opponent.controls(creature(1, 1))
            fun discarding(mana: String, targets: Boolean) = instant(mana, text = {
                additionalCost(Costs.additional.DiscardVariableCards())
                selfAlternativeCost = SelfAlternativeCost(ManaCost.parse("{0}"))
            }) {
                if (targets) target(TargetFilter.Creature)
                effect = Effects.GainLife(DynamicAmounts.xValue())
            }
            repeat(3) { you.holds(land()) }
            for (targets in listOf(false, true)) for ((mana, xIsPaid) in listOf("{9}" to true, "{X}{9}" to false)) {
                val spell = you.holds(discarding(mana, targets))
                val offers = driver.legalActions(you.id).filter { it.affordable && (it.action as? CastSpell)?.cardId == spell.id }
                for ((way, most, taken) in ways) with(offers.single { taken(it.action as CastSpell) }) {
                    // CR 107.3b: an {X} in a mana cost that isn't paid can only be 0.
                    withClue("$way, $mana") { (hasXCost to maxAffordableX) shouldBe (true to if (xIsPaid) most else 0) }
                }
                you.does(spell) { Effects.Exile(it) }
            }
            val cards = you.hand
            you.resolves(discarding("{9}", targets = false), x = 2, paying = "", with = via(AlternativeCostType.GRANTED, costs(discarding = cards)))
            (you.life to you.hand.size) shouldBe (22 to 0)
        }
        rule("601.2c", "X targets, for X cards discarded at random") {
            val bears = List(2) { opponent.controls(creature(1, 1)) }
            repeat(2) { you.holds(land()) }
            val spell = instant(text = { additionalCost(atRandom()) }) {
                targets(TargetObject(filter = TargetFilter.Creature, optional = true, dynamicMaxCount = DynamicAmounts.xValue()))
                effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0)))
            }
            illegal { you.casts(spell, *bears.toTypedArray(), x = 1) }
            you.resolves(spell, *bears.toTypedArray(), x = 2)
            (opponent.creatures.size to you.hand.size) shouldBe (0 to 0)
        }
        fact("a card you choose, and more at random") {
            for ((random, x) in listOf(Costs.additional.DiscardCards(random = true) to null, atRandom() to 1)) {
                val (chosen, other) = you.holds(land()) to you.holds(land())
                val both = costing(Costs.additional.Composite(listOf(Costs.additional.DiscardCards(), random)))
                illegal { you.casts(both, x = x) { copy(additionalCostPayment = costs(discarding = listOf(chosen, other))) } }
                you.resolves(both, x = x) { copy(additionalCostPayment = costs(discarding = listOf(chosen))) }
                chosen.inGraveyard && other.inGraveyard shouldBe true
            }
        }
        fact("a random discard to cast it from the graveyard asks for no card either") {
            for ((random, x) in listOf(Costs.additional.DiscardCards(random = true) to null, atRandom(minCount = 1) to 1)) {
                val spell = you.hasInGraveyard(instant("{5}", text = { keywordAbility(KeywordAbility.flashback("{0}", random)) }) { effect = gainLife() })
                offer(spell) shouldBe null
                val card = you.holds(land())
                offer(spell)!!.additionalCostInfo shouldBe null
                you.resolves(spell, x = x, paying = "") { copy(useAlternativeCost = true, alternativeCostType = AlternativeCostType.FLASHBACK) }
                (card.zone to spell.zone) shouldBe (Zone.GRAVEYARD to Zone.EXILE)
            }
        }
        fact("discarding cards, or the whole hand") {
            val cards = List(3) { you.holds(land()) }
            cast(Costs.additional.DiscardCards(), costs(discarding = cards.take(1)))
            you.hand shouldBe cards.drop(1)
            you.resolves(costing(Costs.additional.DiscardHand))
            you.hand shouldBe emptyList()
        }
        fact("sacrificing everything of a kind") {
            repeat(2) { you.controls(creature(1, 1)) }
            val rock = you.controls(artifact())
            you.resolves(costing(Costs.additional.SacrificeAll(creatures)))
            you.battlefield shouldBe listOf(rock)
        }
        fact("tapping, or putting counters on, a creature") {
            val bear = you.controls(creature(2, 2))
            cast(Costs.additional.PutCountersOnPermanent(CounterType.MINUS_ONE_MINUS_ONE), costs(puttingCountersOn = listOf(bear)))
            bear.stats shouldBe (1 to 1)
            cast(Costs.additional.TapPermanents(1), costs(tapping = listOf(bear)))
            bear.isTapped shouldBe true
        }
        fact("an empty remaining hand is a legal reveal cost") {
            you.resolves(costing(Costs.additional.RevealHand))
            you.life shouldBe 21
        }
        fact("revealing the remaining hand requires no selections and excludes the spell itself") {
            val cards = listOf(you.holds(land()), you.holds(creature(2, 2)))
            val spell = you.holds(costing(Costs.additional.RevealHand))
            // Inspect a single cast. The normal submit helper also tries alternative payments.
            val result = driver.submit(CastSpell(you.id, spell.id))
            result.error shouldBe null
            result.events.filterIsInstance<CardsRevealedEvent>().single().cardIds shouldBe cards.map { it.id }
            you.hand shouldBe cards
        }
        fact("revealing a card, or beholding a creature") {
            val dragon = you.holds(creature(1, 1, type = "Creature — Dragon"))
            val dragons = Filter.Any.withSubtype("Dragon")
            cast(Costs.additional.RevealFromHand(dragons), costs(revealing = listOf(dragon)))
            cast(Costs.additional.Behold(dragons), costs(beholding = listOf(dragon)))
            dragon.zone shouldBe Zone.HAND
            illegal { cast(Costs.additional.Behold(creatures.withSubtype("Elf")), costs(beholding = listOf(dragon))) }
        }
        fact("X life, or life for each target") {
            you.resolves(costing(Costs.additional.PayXLife()), with = { copy(additionalCostPayment = AdditionalCostPayment(payXLifeAmount = 4)) })
            you.life shouldBe 17
            you.resolves(costing(Costs.additional.PayLifeEqualToManaValueOfSpell, mana = "{3}"))
            you.life shouldBe 15
            val bears = List(2) { opponent.controls(creature(1, 1)) }
            you.resolves(instant(text = { additionalCost(Costs.additional.PayLifePerTarget(2)) }) {
                targets(TargetFilter.Creature, count = 2)
                effect = idle
            }, *bears.toTypedArray())
            you.life shouldBe 11
        }
        fact("exiling or discarding any number of cards") {
            val cards = List(3) { you.hasInGraveyard(land()) }
            cast(Costs.additional.ExileVariableCards(), costs(exiling = cards.take(2)))
            you.exile.toSet() shouldBe cards.take(2).toSet()
        }
        fact("one thing or another, or more mana") {
            val card = you.holds(land())
            val either = Costs.additional.DiscardOrPay("{2}")
            you.resolves(costing(either), paying = "{2}")
            card.zone shouldBe Zone.HAND
            cast(either, costs(discarding = listOf(card)))
            card.inGraveyard shouldBe true
        }
        fact("several things at once") {
            val card = you.holds(land())
            cast(Costs.additional.Composite(listOf(Costs.additional.DiscardCards(), Costs.additional.PayLife(3))), costs(discarding = listOf(card)))
            you.life shouldBe 18
        }
        fact("any number of creatures, for a cheaper spell") {
            val fodder = List(2) { you.controls(creature(1, 1)) }
            you.resolves(costing(Costs.additional.SacrificeAnyNumberForCostReduction(creatures, 2), mana = "{5}"), paying = "{1}",
                with = { copy(additionalCostPayment = costs(sacrificing = fodder)) })
            you.creatures shouldBe emptyList()
        }
        rule("701.61a", "foraging") {
            val cards = List(3) { you.hasInGraveyard(land()) }
            cast(Costs.additional.Forage, costs(exiling = cards))
            you.exile.size shouldBe 3
        }
        rule("701.67a", "waterbend {X}, partly by tapping artifacts and creatures") {
            val lesson = instant("{1}", text = { waterbendCost(isX = true) }) { effect = Effects.GainLife(DynamicAmounts.xValue()) }
            val helper = you.controls(artifact())
            you.casts(lesson, x = 3, paying = "{3}") { copy(alternativePayment = AlternativePaymentChoice(tapForGenericPermanents = setOf(helper.id))) }
            resolve()
            (you.life to helper.isTapped) shouldBe (23 to true)
        }
        fact("putting an opponent's exiled card into their graveyard") {
            val processor = sorcery(text = { additionalCost(Costs.additional.PutFromExileIntoGraveyard()) }) { effect = gainLife() }
            val theirs = opponent.hasInExile(land())
            you.resolves(processor) { copy(additionalCostPayment = costs(exiling = listOf(theirs))) }
            (theirs.inGraveyard to you.life) shouldBe (true to 21)
        }
        fact("nothing that doesn't fit, or can't be sacrificed") {
            val card = you.holds(sorcery(text = { additionalCost(Costs.additional.SacrificePermanent(Filter.Creature)) }) { effect = gainLife() })
            val (rock, bear) = you.controls(artifact()) to you.controls(creature(1, 1))
            illegal { you.casts(card) { copy(additionalCostPayment = costs(sacrificing = listOf(rock))) } }
            val sworn = you.controls(static(CantBeSacrificed(GroupFilter(Filter.Creature), CantBeSacrificed.Scope.CASTING_AND_ACTIVATION_COSTS)))
            illegal { you.casts(card) { copy(additionalCostPayment = costs(sacrificing = listOf(bear))) } }
            you.does(sworn) { Effects.Destroy(it) }
            you.casts(card) { copy(additionalCostPayment = costs(sacrificing = listOf(bear))) }
        }
    }

    section("An X only some mana may pay for") {
        fun drain(vararg keywords: Keyword) = sorcery("{X}{1}{B}", text = { keywords(*keywords) }) {
            xManaRestriction = setOf(Color.BLACK)
            effect = Effects.GainLife(DynamicAmounts.xValue())
        }
        fun Game.lands(black: Int, red: Int) {
            repeat(black) { you.controls(land("Basic Land — Swamp")) }
            repeat(red) { you.controls(land("Basic Land — Mountain")) }
        }
        fun Game.mostX(card: Obj) = offer(card)!!.maxAffordableX
        fun auto(): CastSpell.() -> CastSpell = { copy(paymentStrategy = PaymentStrategy.AutoPay) }

        rule("601.2b", "the offer asks for no more X than that mana can pay beside the colored cost") {
            lands(black = 2, red = 3)
            val card = you.holds(drain())
            mostX(card) shouldBe 1
            offer(card)!!.xManaColors shouldBe setOf(Color.BLACK)
            illegal { you.casts(card, x = 2, paying = "", with = auto()) }
            you.resolves(card, x = 1, paying = "", with = auto())
            you.life shouldBe 21
        }
        rule("601.2b", "other mana still pays the generic part, and the total still counts") {
            lands(black = 4, red = 1)
            mostX(you.holds(drain())) shouldBe 3
        }
        rule("601.2b", "floating mana counts by its color too") {
            you.addMana("{B}{B}{B}{R}{R}{R}")
            val card = you.holds(drain())
            mostX(card) shouldBe 2
            you.resolves(card, x = 2, paying = "", with = auto())
            you.life shouldBe 22
        }
        rule("601.2h", "floating mana X needs isn't spent on the generic part") {
            you.addMana("{B}{B}{R}")
            you.resolves(drain(), x = 1, paying = "")
            you.addMana("{B}{B}")
            lands(black = 0, red = 1)
            you.resolves(drain(), x = 1, paying = "", with = auto())
            you.life shouldBe 22
        }
        rule("601.2b", "with none to spare, 0 is the only X") {
            lands(black = 1, red = 4)
            mostX(you.holds(drain())) shouldBe 0
        }
        rule("702.51a", "convoke spends no mana, so the restriction doesn't stop it") {
            lands(black = 1, red = 0)
            repeat(3) { you.controls(creature(1, 1)) }
            mostX(you.holds(drain(Keyword.CONVOKE))) shouldBe 2
        }
        rule("702.51a", "a black creature convoking for the black pip leaves that mana for X") {
            lands(black = 1, red = 1)
            you.controls(creature(1, 1, cost = "{B}"))
            mostX(you.holds(drain(Keyword.CONVOKE))) shouldBe 1
        }
    }

    section("X life beside an {X} mana cost") {
        val bond = sorcery("{X}{B}", text = { additionalCost(Costs.additional.PayXLife()) }) {
            effect = Effects.LoseLife(DynamicAmounts.xValue(), EffectTarget.PlayerRef(Player.EachOtherPlayer))
        }
        fun paying(life: Int): CastSpell.() -> CastSpell = { copy(additionalCostPayment = AdditionalCostPayment(payXLifeAmount = life)) }
        fun Game.mostX(card: Obj) = offer(card)!!.maxAffordableX

        rule("107.3a", "one X is announced, and paid in both mana and life") {
            you.casts(bond, x = 3)
            (you.life to opponent.life) shouldBe (17 to 20)
            resolve()
            (you.life to opponent.life) shouldBe (17 to 17)
            you.resolves(bond, x = 2, with = paying(2))
            (you.life to opponent.life) shouldBe (15 to 15)
        }
        rule("107.3i", "the life can't be another number than the mana") {
            illegal { you.casts(bond, x = 3, with = paying(2)) }
            illegal { you.casts(bond, x = 1, with = paying(2)) }
            illegal { you.casts(bond, paying = "{B}", with = paying(2)) }
            you.life shouldBe 20
        }
        rule("119.4", "the offer asks for one X, no more than the mana or the life can pay") {
            val card = you.holds(bond)
            you.addMana("{4}{B}")
            with(offer(card)!!) { listOf(hasXCost, maxAffordableX, xAlsoPaidInLife, additionalCostInfo) shouldBe listOf(true, 4, true, null) }
            you.life = 3
            mostX(card) shouldBe 3
            illegal { you.casts(card, x = 4, paying = "") }
        }
        rule("119.4", "damage from a land becoming tapped comes too late to take life from X") {
            val card = you.holds(bond)
            repeat(4) {
                you.controls(land {
                    activatedAbility { cost = Costs.Tap; manaAbility = true; effect = Effects.AddMana(Color.BLACK) }
                    triggeredAbility { trigger = Triggers.self.becomesTapped(); effect = Effects.DealDamage(1, EffectTarget.Controller) }
                })
            }
            you.life = 3
            mostX(card) shouldBe 3
        }
        rule("119.4", "all your life can go to X, and you lose before the spell resolves") {
            you.life = 3
            you.casts(bond, x = 3)
            (you.hasLost to opponent.life) shouldBe (true to 20)
        }
        rule("119.4b", "someone who can't pay life can still choose 0") {
            opponent.controls(static(PlayersCantPayLifeForCosts()))
            val card = you.holds(bond)
            you.addMana("{4}{B}")
            mostX(card) shouldBe 0
            illegal { you.casts(card, x = 1, paying = "") }
            you.resolves(card, x = 0, paying = "")
            (you.life to opponent.life) shouldBe (20 to 20)
        }
        rule("119.4", "life another cost of the spell takes isn't left for X") {
            val card = you.holds(sorcery("{X}{B}", text = {
                additionalCost(Costs.additional.PayXLife())
                additionalCost(Costs.additional.PayLife(4))
            }) { effect = idle })
            you.addMana("{9}{B}")
            you.life = 6
            mostX(card) shouldBe 2
            illegal { you.casts(card, x = 3, paying = "") }
            you.resolves(card, x = 1, paying = "")
            you.life shouldBe 1
        }
        rule("119.4", "life that makes the mana isn't left for X") {
            you.does(Effects.GrantPlayerAction(
                cost = Costs.pay.PayLife(1), effect = Effects.AddColorlessMana(1), timing = PlayerActionTiming.ManaAbility,
                actionDescription = "Pay 1 life to add {C}",
            ))
            val card = you.holds(bond)
            you.addMana("{1}{B}")
            you.life = 6
            // {1}{B} floats: X = 3 costs 3 life and {2} more, one life each. X = 4 would take 4 and 3.
            mostX(card) shouldBe 3
            illegal { you.casts(card, x = 4, paying = "", with = { copy(paymentStrategy = PaymentStrategy.AutoPay) }) }
        }
        rule("119.4", "nor is life a land's mana costs") {
            repeat(4) { you.controls(land { activatedAbility {
                cost = Costs.Composite(Costs.Tap, Costs.PayLife(1))
                manaAbility = true
                effect = Effects.AddMana(Color.BLACK)
            } }) }
            val card = you.holds(bond)
            mostX(card) shouldBe 3
            you.life = 5
            mostX(card) shouldBe 2
            you.casts(card, x = 2, paying = "", with = { copy(paymentStrategy = PaymentStrategy.AutoPay) })
            you.life shouldBe 0
        }
        rule("601.2f", "a cost reduction pays for the mana half only, a tax raises it only") {
            val cheaper = you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(Filter.Any), CostModification.ReduceGeneric(2))))
            val card = you.holds(bond)
            you.addMana("{1}{B}")
            mostX(card) shouldBe 3
            you.resolves(card, x = 3, paying = "")
            (you.life to opponent.life) shouldBe (17 to 17)
            you.does(cheaper) { Effects.Exile(it) }
            you.controls(static(ModifySpellCost(SpellCostTarget.YouCast(Filter.Any), CostModification.IncreaseGeneric(2))))
            val taxed = you.holds(bond)
            you.addMana("{3}{B}")
            mostX(taxed) shouldBe 1
        }
        rule("107.3b", "cast without paying its mana cost, X is 0 and takes no life") {
            you.controls(static(MayCastWithoutPayingManaCost()))
            you.controls(static(GrantAlternativeCastingCost("{0}")))
            val card = you.holds(bond)
            val offers = driver.legalActions(you.id).filter { it.affordable && (it.action as? CastSpell)?.cardId == card.id }
            offers.size shouldBe 2
            offers.forEach { Triple(it.hasXCost, it.xAlsoPaidInLife, it.additionalCostInfo) shouldBe Triple(false, false, null) }
            val free: CastSpell.() -> CastSpell = { copy(useWithoutPayingManaCost = true) }
            illegal { you.casts(card, x = 2, paying = "", with = free) }
            illegal { you.casts(card, x = 2, paying = "", with = via(AlternativeCostType.GRANTED)) }
            illegal { you.casts(card, paying = "", with = { free().copy(additionalCostPayment = AdditionalCostPayment(payXLifeAmount = 2)) }) }
            you.resolves(card, paying = "", with = free)
            (you.life to opponent.life) shouldBe (20 to 20)
        }
        rule("107.3b", "an alternative cost with an {X} asks for the same X, one without it for none") {
            for ((flashback, most) in listOf("{X}{B}" to 2, "{B}" to null)) {
                val spell = sorcery("{X}{9}{B}", text = {
                    additionalCost(Costs.additional.PayXLife())
                    keywordAbility(KeywordAbility.flashback(flashback))
                }) { effect = Effects.LoseLife(DynamicAmounts.xValue(), EffectTarget.PlayerRef(Player.EachOtherPlayer)) }
                val card = you.hasInGraveyard(spell)
                you.life = 2
                you.addMana("{4}{B}")
                offer(card)!!.maxAffordableX shouldBe most
                illegal { you.casts(card, x = 3, paying = "", with = via(AlternativeCostType.FLASHBACK)) }
                if (most == null) illegal { you.casts(card, x = 1, paying = "", with = via(AlternativeCostType.FLASHBACK)) }
                val x = if (most == null) 0 else 1
                you.resolves(card, x = x, paying = "", with = via(AlternativeCostType.FLASHBACK))
                (you.life to opponent.life) shouldBe (2 - x to 20 - x)
                opponent.life = 20
            }
        }
        rule("107.3a", "an Adventure's own cost says how X is announced, not the creature's") {
            val card = you.holds(creature(1, 1, cost = "{X}{9}") {
                adventure("Quest") {
                    manaCost = "{B}"
                    typeLine = "Sorcery — Adventure"
                    additionalCost(Costs.additional.PayXLife())
                    spell { effect = Effects.LoseLife(DynamicAmounts.xValue(), EffectTarget.PlayerRef(Player.EachOtherPlayer)) }
                }
            })
            you.resolves(card, paying = "{B}") { paying(3)(this).copy(faceIndex = 0) }
            (you.life to opponent.life) shouldBe (17 to 17)
        }
        rule("707.10", "a copy keeps the X, and nobody pays for it again") {
            val original = you.casts(bond, x = 3)
            you.does(original) { Effects.CopyTargetSpell(it) }
            (you.life to opponent.life) shouldBe (17 to 14)
        }
    }

    section("Additional costs that choose or give") {
        fact("a creature type chosen during casting remains on the resulting permanent") {
            val beast = creature(0, 0, type = "Creature — Beast") {
                castTimeCreatureTypeChoice = CastTimeCreatureTypeSource.ANY
                dynamicStats(DynamicAmounts.battlefield(Player.Each, Filter.Creature.withChosenSubtype()).count())
            }
            opponent.controls(creature(1, 1, type = "Creature — Elf"))
            val spell = you.casts(beast)
            legal {
                answer(CancelDecisionResponse(pending<ChooseOptionDecision>().id))
                listOf(decision, spell.zone, stackSize) shouldBe listOf(null, Zone.HAND, 0)
            }
            pending<ChooseOptionDecision>().options shouldContain "Goblin"
            chooseOption("Elf")
            spell.zone shouldBe Zone.STACK
            resolve()
            spell.stats shouldBe (1 to 1)
            you.controls(creature(2, 2, type = "Creature — Elf"))
            spell.stats shouldBe (2 to 2)
        }
        fact("one of two costs") {
            val either = Costs.additional.Choice(Costs.additional.SacrificePermanent(Filter.Artifact), Costs.additional.DiscardCards())
            val (rock, card) = you.controls(artifact()) to you.holds(land())
            cast(either, costs(discarding = listOf(card)))
            (rock.zone to card.zone) shouldBe (Zone.BATTLEFIELD to Zone.GRAVEYARD)
            cast(either, costs(sacrificing = listOf(rock)))
            illegal { you.casts(costing(either)) }
        }
        rule("701.68a", "blighting, or paying more mana") {
            val bear = you.controls(creature(4, 4))
            val either = Costs.additional.BlightOrPay(2, "{1}")
            val spell = instant(text = { additionalCost(either) }) { effect = Effects.If(Conditions.BlightWasPaid, gainLife()) }
            you.resolves(spell, paying = "{1}")
            (you.life to bear.stats) shouldBe (20 to (4 to 4))
            you.resolves(spell, paying = "", with = { copy(additionalCostPayment = costs(blighting = listOf(bear))) })
            (you.life to bear.stats) shouldBe (21 to (2 to 2))
        }
        rule("701.68a", "blighting X, which the creature it paid for remembers") {
            val bear = you.controls(creature(4, 4))
            val imp = creature(1, 1) {
                additionalCost(Costs.additional.BlightVariable())
                triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.GainLife(DynamicAmounts.castChoice(ChoiceSlot.BLIGHT_AMOUNT)) }
            }
            you.resolves(imp, with = { copy(additionalCostPayment = costs(blighting = listOf(bear)).copy(blightAmount = 2)) })
            (you.life to bear.stats) shouldBe (22 to (2 to 2))
        }
        rule("701.68a", "blighting X, up to your greatest toughness") {
            val bear = you.controls(creature(4, 4))
            val soul = costing(Costs.additional.BlightVariable(), life = DynamicAmounts.castChoice(ChoiceSlot.BLIGHT_AMOUNT))
            fun blight(x: Int) = you.resolves(soul, with = { copy(additionalCostPayment = costs(blighting = listOf(bear)).copy(blightAmount = x)) })
            illegal { blight(5) }
            blight(3)
            (you.life to bear.stats) shouldBe (23 to (1 to 1))
        }
        fact("choosing a creature you control or a creature card in your hand") {
            val brute = you.holds(creature(5, 5))
            val emergence = instant(text = {
                additionalCost(Costs.additional.ChooseEntity(mapOf(Zone.BATTLEFIELD to creatures, Zone.HAND to creatures), captureSnapshot = true))
            }) { effect = Effects.GainLife(DynamicAmounts.propertyOf(EffectTarget.PipelineTarget("chosen"), EntityNumericProperty.Power)) }
            you.resolves(emergence, with = { copy(additionalCostPayment = costs(beholding = listOf(brute))) })
            you.life shouldBe 25
        }
        fact("beholding a card and exiling it") {
            val card = you.holds(creature(1, 1))
            cast(AdditionalCost.BeholdAndExile(creatures), costs(beholding = listOf(card)))
            card.zone shouldBe Zone.EXILE
        }
        rule("400.7", "beholding a creature and exiling it, which leaves the battlefield like any other") {
            val beheld = you.controls(creature(2, 2)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2)
            val printed = beheld.name
            you.does(beheld, you.controls(creature(1, 1))) { it, other -> Effects.EachPermanentBecomesCopyOfTarget(other, affected = it) }
            cast(AdditionalCost.BeholdAndExile(creatures), costs(beholding = listOf(beheld)))
            Triple(beheld.zone, beheld.counters(), beheld.name) shouldBe Triple(Zone.EXILE, 0, printed)
            state.nonlandPermanentLeftBattlefieldThisTurn shouldBe true
        }
        fact("an opponent gaining life") {
            you.resolves(costing(Costs.additional.OthersGainLife(3)))
            (you.life to opponent.life) shouldBe (21 to 23)
        }
        rule("101.2", "any number of permanents, but only of the right kind and none that can't be sacrificed for it") {
            val any = Costs.additional.SacrificePermanents(Filter.Creature, minCount = 1)
            val (rock, bear) = you.controls(artifact()) to you.controls(creature(1, 1))
            illegal { you.casts(costing(any)) { copy(additionalCostPayment = costs(choosing = listOf(rock))) } }
            val sworn = you.controls(static(CantBeSacrificed(GroupFilter(Filter.Creature), CantBeSacrificed.Scope.CASTING_AND_ACTIVATION_COSTS)))
            illegal { you.casts(costing(any)) { copy(additionalCostPayment = costs(choosing = listOf(bear))) } }
            you.does(sworn) { Effects.Destroy(it) }
            you.casts(costing(any)) { copy(additionalCostPayment = costs(choosing = listOf(bear))) }
            bear.inGraveyard shouldBe true
        }
    }

    section("When a spell may be cast") {
        fun limited(limit: SpellBuilder.() -> Unit) = instant { limit(); effect = gainLife() }
        fact("only during a step or phase, or if something is true") {
            illegal { you.casts(limited { castOnlyDuring(Step.DECLARE_ATTACKERS) }) }
            illegal { you.casts(limited { castOnlyDuring(Phase.COMBAT) }) }
            illegal { you.casts(limited { castOnlyIf(Conditions.YouControl(creatures)) }) }
            val bear = you.controls(creature(1, 1))
            you.casts(limited { castOnlyIf(Conditions.YouControl(creatures)) })
            resolve()
            attack(bear)
            you.casts(limited { castOnlyDuring(Step.DECLARE_ATTACKERS) })
            you.casts(limited { castOnlyDuring(Phase.COMBAT) })
        }
        fact("only during combat after blockers are declared, even on another player's turn") {
            val steps = arrayOf(Step.DECLARE_BLOCKERS, Step.FIRST_STRIKE_COMBAT_DAMAGE, Step.COMBAT_DAMAGE, Step.END_COMBAT)
            val card = opponent.holds(limited { castOnlyIf(Conditions.IsInStep(*steps, yoursOnly = false)) })
            fun offered(): Boolean {
                givePriorityTo(opponent)
                return opponent.canCast(card).also { if (!it) illegal { opponent.casts(card) } }
            }
            offered() shouldBe false
            attack(you.controls(creature(1, 1)))
            offered() shouldBe false
            advanceTo(Step.DECLARE_BLOCKERS)
            opponent.canCast(card) shouldBe false // they haven't been declared yet
            block()
            offered() shouldBe true
            advanceTo(Step.END_COMBAT)
            offered() shouldBe true
            advanceTo(Step.POSTCOMBAT_MAIN)
            offered() shouldBe false
        }
        rule("205.4e", "a legendary instant or sorcery, only while you control a legendary creature or planeswalker") {
            val card = you.holds(instant(type = "Legendary Instant") { effect = gainLife() })
            you.controls(artifact())
            illegal { you.casts(card) }
            you.controls(creature(1, 1, type = "Legendary Creature — Elf"))
            you.casts(card)
        }
    }

    section("Ward's costs") {
        /** The opponent targets a creature with this ward while able to pay it. */
        fun Game.warded(cost: WardCost, ready: Seat.() -> Unit = {}): Obj {
            val bear = you.controls(creature(2, 2) { keywordAbility(KeywordAbility.Ward(cost)) })
            opponent.ready()
            opponent.resolves(destroySpell, bear)
            return bear
        }
        rule("702.21a", "life, fixed or counted") {
            val bear = warded(WardCost.Life(3))
            yes()
            resolve()
            opponent.life shouldBe 17
            bear.inGraveyard shouldBe true
            warded(WardCost.DynamicLife(DynamicAmounts.fixed(2)))
            no()
            resolve()
            opponent.life shouldBe 17
            you.creatures.size shouldBe 1
        }
        rule("702.21a", "a discarded card or a sacrificed permanent") {
            val bear = warded(WardCost.Discard()) { holds(land()) }
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(opponent.hand.single())
            resolve()
            bear.inGraveyard shouldBe true
            opponent.hand shouldBe emptyList()
            val other = warded(WardCost.Sacrifice(Filter.Land)) { controls(land()) }
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(opponent.battlefield.single())
            resolve()
            other.inGraveyard shouldBe true
            opponent.battlefield shouldBe emptyList()
        }
        rule("702.21a", "blight: -1/-1 counters on a creature the payer controls") {
            var payer: Obj? = null
            val bear = warded(WardCost.Blight(2)) { payer = controls(creature(3, 3)) }
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(payer!!)
            resolve()
            payer!!.stats shouldBe (1 to 1)
            bear.inGraveyard shouldBe true
            // Without a creature to put them on, the cost can't be paid.
            opponent.does(payer!!) { Effects.SacrificeTarget(it) }
            val safe = warded(WardCost.Blight(1))
            resolve()
            safe.onBattlefield shouldBe true
        }
        rule("702.21a", "counters, evidence, or several costs at once") {
            val bear = warded(WardCost.PlayerCounters(CounterType.POISON, 5))
            yes()
            resolve()
            opponent.counters(CounterType.POISON) shouldBe 5
            bear.inGraveyard shouldBe true
            warded(WardCost.CollectEvidence(4)) { hasInGraveyard(artifact("{4}")) }
            if (decision is YesNoDecision) yes()
            if (decision is SelectCardsDecision) choose(opponent.graveyard.first { it.printed.manaCost.cmc == 4 })
            resolve()
            opponent.exile.size shouldBe 1
            warded(WardCost.Composite(listOf(WardCost.Mana("{2}"), WardCost.Life(2)))) { addMana("{2}") }
            pay()
            yes()
            resolve()
            (opponent.life to opponent.floatingMana) shouldBe (18 to 0)
        }
        rule("702.21a", "one of two costs") {
            val bear = warded(WardCost.Choice(listOf(WardCost.Discard(), WardCost.Life(2)))) { holds(land()) }
            chooseOption(1)
            if (decision is YesNoDecision) yes()
            resolve()
            opponent.life shouldBe 18
            bear.inGraveyard shouldBe true
        }
        rule("702.21a", "a card discarded at random, or waterbending") {
            val bear = warded(WardCost.Discard(random = true)) { holds(land()); holds(land()) }
            yes()
            resolve()
            (bear.zone to opponent.hand.size) shouldBe (Zone.GRAVEYARD to 1)
            val helpers = List(2) { opponent.controls(artifact()) }
            val other = warded(WardCost.Mana("{2}", waterbend = true))
            pay(tapping = helpers)
            resolve()
            other.inGraveyard shouldBe true
        }
        fact("what the player has no way to pay isn't asked for") {
            val witch = you.controls(creature(3, 3) { keywordAbility(KeywordAbility.Ward(WardCost.Blight(2))) })
            opponent.casts(targeting(TargetFilter.Creature) { Effects.Destroy(it) }, witch)
            resolve()
            (decision to witch.onBattlefield) shouldBe (null to true)
        }
    }

    section("Unless you pay") {
        fun Game.asked(cost: PayCost, ready: Seat.() -> Unit = {}) {
            you.ready()
            you.resolves(spell(Effects.PayOrSuffer(cost, suffer = Effects.LoseLife(5, EffectTarget.Controller))))
        }
        fact("life") {
            asked(Costs.pay.PayDynamicLife(DynamicAmounts.fixed(2)))
            yes()
            you.life shouldBe 18
        }
        fact("one of several costs") {
            asked(Costs.pay.Choice(listOf(Costs.pay.PayLife(1), Costs.pay.Discard()))) { holds(land()) }
            chooseOption(0)
            yes()
            you.life shouldBe 19
        }
        fact("a cost that can't be paid isn't offered") {
            asked(Costs.pay.Discard())
            you.life shouldBe 15
        }
        fact("its own mana cost") {
            val leak = you.controls(artifact("{2}") {
                activatedAbility { cost = Costs.Free; effect = Effects.PayOrSuffer(Costs.pay.OwnManaCost, suffer = Effects.SacrificeTarget(EffectTarget.Self)) }
            })
            you.activates(leak)
            you.addMana("{2}")
            resolve()
            if (decision is YesNoDecision) yes() else pay()
            (leak.onBattlefield to you.floatingMana) shouldBe (true to 0)
        }
        val payOrLeave = enchantment {
            activatedAbility {
                cost = Costs.Free
                val it = target(TargetFilter.Permanent)
                effect = Effects.GrantTriggeredAbility(
                    TriggeredAbility.create(
                        Triggers.you.beginningOf(Step.UPKEEP),
                        Effects.PayOrSuffer(Costs.pay.OwnManaCost, suffer = Effects.SacrificeTarget(EffectTarget.Self))
                    ), it, Duration.Permanent
                )
            }
        }
        fun Game.taxed(permanent: Obj) {
            you.activates(you.controls(payOrLeave), permanent)
            resolve()
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            resolve()
        }
        rule("118.6", "an object with no mana cost can't have it paid") {
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf")))
            taxed(you.tokens.single())
            decision shouldBe null
            you.tokens shouldBe emptyList()
        }
        rule("708.2a", "nor can a face-down creature") {
            val spy = you.controls(creature(2, 2, cost = "{0}") { keywordAbility(KeywordAbility.morph("{1}")) })
            you.does(spy) { Effects.TurnFaceDown(it) }
            taxed(spy)
            decision shouldBe null
            spy.inGraveyard shouldBe true
        }
        fact("a mana cost of {0} can be paid") {
            val ornithopter = you.controls(creature(0, 2, cost = "{0}"))
            taxed(ornithopter)
            if (decision is YesNoDecision) yes() else if (decision != null) pay()
            ornithopter.onBattlefield shouldBe true
        }
    }
})
