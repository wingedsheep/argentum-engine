package com.wingedsheep.rules.vocabulary

import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.handlers.PredicateContext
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
import com.wingedsheep.sdk.scripting.predicates.*
import com.wingedsheep.sdk.scripting.references.*
import com.wingedsheep.sdk.scripting.targets.*
import com.wingedsheep.sdk.scripting.values.*
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.tooling.*
import io.kotest.assertions.withClue
import io.kotest.matchers.*
import io.kotest.matchers.ints.shouldBeGreaterThan
import io.kotest.matchers.collections.*
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.rules.support.Target as Aim

/** When each condition an ability can ask about is true, and when it isn't. */
class ConditionTest : RulesTest({

    /** "If [condition], you gain 1 life", asked as the spell resolves. */
    fun asking(condition: Condition) = Effects.If(condition, gainLife())

    /** "Whenever [trigger], if [condition], you gain 1 life", asked as the ability resolves. */
    fun watcher(trigger: TriggerSpec, condition: Condition) = enchantment {
        triggeredAbility { this.trigger = trigger; effect = asking(condition) }
    }

    val idle = Effects.Composite(emptyList())
    val creatureCard = Filter.Creature

    section("What a sacrificed permanent was") {
        fun sacrificed(filter: Filter) = Conditions.SacrificedPermanentMatches(filter)
        val red = Filter.Any.withColor(Color.RED)
        val black = Filter.Any.withColor(Color.BLACK)

        /** "Sacrifice a creature: If it was [each filter in turn], you gain 1, 10, 100, … life." */
        fun altar(vararg filters: Filter) = artifact {
            activatedAbility {
                cost = Costs.Sacrifice(Filter.Creature)
                effect = Effects.Composite(filters.mapIndexed { i, filter ->
                    Effects.If(sacrificed(filter), gainLife("1".padEnd(i + 1, '0').toInt()))
                })
            }
        }
        fun Game.gains(altar: Obj, victim: Obj, inResponse: () -> Unit = {}): Int {
            val before = you.life
            you.activates(altar) { copy(costPayment = costs(sacrificing = listOf(victim))) }
            inResponse()
            resolve()
            return you.life - before
        }
        fun Game.gains(victim: Obj, vararg filters: Filter) = gains(you.controls(altar(*filters)), victim)

        fact("its color: one, both or neither of those asked about") {
            for ((cost, life) in listOf("{R}" to 1, "{B}" to 10, "{B}{R}" to 11, "{G}" to 0, "{2}" to 0)) {
                gains(you.controls(creature(1, 1, cost = cost)), red, black) shouldBe life
            }
        }
        rule("608.2h", "is what it last was, whatever color an effect had made it") {
            val turnedRed = you.controls(creature(1, 1, cost = "{G}"))
            you.does(turnedRed) { Effects.ChangeColor(it, setOf(Color.RED)) }
            gains(turnedRed, red, Filter.Any.withColor(Color.GREEN)) shouldBe 1
            val turnedBlue = you.controls(creature(1, 1, cost = "{R}"))
            you.does(turnedBlue) { Effects.ChangeColor(it, setOf(Color.BLUE)) }
            gains(turnedBlue, red) shouldBe 0
        }
        rule("704.5d", "is still known once a sacrificed token has ceased to exist") {
            you.does(Effects.CreateToken(1, 1, colors = setOf(Color.RED), creatureTypes = setOf("Goblin")))
            val goblin = you.tokens.single()
            gains(goblin, red, Filter.Creature.withSubtype("Goblin"), Filter.Any.token(), black) shouldBe 111
        }
        rule("608.2h", "isn't what its card is once it has come back") {
            val victim = you.controls(creature(1, 1, cost = "{G}"))
            you.does(victim) { Effects.ChangeColor(it, setOf(Color.RED)) }
            val altar = you.controls(altar(red, Filter.Any.withColor(Color.GREEN)))
            gains(altar, victim) { victim.putInto(Zone.BATTLEFIELD) } shouldBe 1
        }
        fact("its types, supertypes and size, as changed by effects") {
            val land = you.controls(land())
            you.does(land) { Effects.BecomeCreature(it, 3, 3) }
            gains(land, Filter.Creature, Filter.Land, Filter.Any.powerAtLeast(3), Filter.Artifact) shouldBe 111
            gains(you.controls(creature(1, 1, type = "Legendary Creature — Elf")),
                Filter.Any.legendary(), Filter.Any.withSubtype("Elf"), Filter.Any.withSubtype("Orc")) shouldBe 11
        }
        fact("its keywords, counters, attachments and status") {
            val veteran = you.controls(creature(1, 1, Keyword.FLYING))
            you.does(veteran) { Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, it) }
            you.does(veteran) { Effects.Suspect(it) }
            you.does(veteran) { Effects.Tap(it) }
            you.activates(you.controls(equipment()), veteran)
            resolve()
            val asked = arrayOf(Filter.Any.withKeyword(Keyword.FLYING), Filter.Any.withCounter(CounterType.PLUS_ONE_PLUS_ONE),
                Filter.Any.suspected(), Filter.Any.tapped(), Filter.Any.equipped(), Filter(statePredicates = listOf(StatePredicate.IsModified)))
            gains(veteran, *asked) shouldBe 111_111
            gains(you.controls(creature(1, 1)), *asked) shouldBe 0
        }
        fact("whose it was") {
            val borrowed = opponent.controls(creature(1, 1))
            you.does(borrowed) { Effects.GainControl(it) }
            gains(borrowed, Filter.Any.youControl(), Filter.Any.ownedByYou()) shouldBe 1
        }
        fact("for a spell's cost, and for a sacrifice the spell itself asked for") {
            fun victim() = you.controls(creature(1, 1, cost = "{R}"))
            val paid = victim()
            you.resolves(instant(text = { additionalCost(Costs.additional.SacrificePermanent(creatureCard)) }) { effect = asking(sacrificed(red)) },
                with = { copy(additionalCostPayment = costs(sacrificing = listOf(paid))) })
            you.life shouldBe 21
            victim()
            you.does(Effects.SacrificeOwn(creatureCard) then asking(sacrificed(red)))
            you.life shouldBe 22
        }
        fact("is no to everything when nothing was sacrificed") {
            you.does(asking(sacrificed(red)))
            you.does(asking(sacrificed(Filter.Any)))
            you.life shouldBe 20
        }
        /*
         * The linter keeps a card from asking what nobody recorded. Everything it does let through has
         * to be answered, of a card and of a token alike.
         */
        fact("is answered for every word a card may ask it about") {
            fun admitted(filter: Filter) = CardLinter.lint(instant { effect = asking(sacrificed(filter)) })
                .none { it is CardValidationError.UnansweredByLastKnownInformation }
            val words = CardPredicate::class.sealedSubclasses.mapNotNull { it.objectInstance }.map { Filter(cardPredicates = listOf(it)) } +
                StatePredicate::class.sealedSubclasses.flatMap { listOf(it) + it.sealedSubclasses }.mapNotNull { it.objectInstance }
                    .map { Filter(statePredicates = listOf(it)) }
            val source = you.controls(creature(1, 1))
            you.does(Effects.CreateToken(1, 1, creatureTypes = setOf("Goblin")))
            val evaluator = driver.services.predicateEvaluator
            val records = evaluator.lastKnownInformation(state, battlefield.map { it.id })
            val asked = words.filter(::admitted)
            asked.size shouldBeGreaterThan 50
            for (word in asked) for (record in records) withClue(word) {
                evaluator.matchesSnapshotOrNull(
                    state, record, word, PredicateContext(controllerId = you.id, sourceId = source.id), Zone.BATTLEFIELD,
                ) shouldNotBe null
            }
            admitted(Filter.Any.copy(cardPredicates = listOf(CardPredicate.HasAdventure))) shouldBe false
        }
    }

    section("Whose turn, and when") {
        fact("your turn and an opponent's") {
            holds(IsYourTurn) shouldBe true
            holds(IsNotYourTurn) shouldBe false
            holds(IsYourTurn, by = opponent) shouldBe false
            holds(IsOpponentsTurn, by = opponent) shouldBe true
            holds(IsPlayersTurn(Player.You)) shouldBe true
            holds(IsPlayersTurn(Player.TriggeringPlayer), knowing = about(player = opponent)) shouldBe false
        }
        fact("the step and phase") {
            holds(IsInPhase(listOf(Phase.PRECOMBAT_MAIN))) shouldBe true
            holds(IsInPhase(listOf(Phase.PRECOMBAT_MAIN)), by = opponent) shouldBe false
            holds(IsInPhase(listOf(Phase.PRECOMBAT_MAIN), yoursOnly = false), by = opponent) shouldBe true
            holds(IsInStep(listOf(Step.UPKEEP))) shouldBe false
            holds(BeforeFirstCombatStepThisTurn(Step.DECLARE_ATTACKERS)) shouldBe true
            holds(AfterCombatThisTurn) shouldBe false
            attack(you.controls(creature(1, 1)))
            holds(IsInStep(listOf(Step.DECLARE_ATTACKERS))) shouldBe true
            holds(BeforeFirstCombatStepThisTurn(Step.DECLARE_ATTACKERS)) shouldBe false
            holds(IsFirstCombatPhaseOfTurn) shouldBe true
            combatDamage()
            holds(AfterCombatThisTurn) shouldBe true
            holds(IsFirstCombatPhaseOfTurn) shouldBe false
            advanceTo(Step.END)
            holds(IsFirstEndStepOfTurn) shouldBe true
            advanceTo(Step.UPKEEP, opponent)
            holds(IsFirstUpkeepStepOfTurn) shouldBe true
        }
        fact("sorcery timing") {
            holds(CouldCastSorcery) shouldBe true
            holds(CouldCastSorcery, by = opponent) shouldBe false
            you.casts(spell(idle))
            holds(CouldCastSorcery) shouldBe false
        }
        fact("an extra turn, and how many turns you have taken") {
            holds(ControllerTurnsTakenAtMost(1)) shouldBe true
            holds(IsExtraTurn) shouldBe false
            you.resolves(spell(Effects.TakeExtraTurn()))
            advanceTo(Step.UPKEEP, you)
            holds(IsExtraTurn) shouldBe true
            holds(ControllerTurnsTakenAtMost(1)) shouldBe false
        }
        fact("day and night") {
            holds(IsDay) shouldBe false
            holds(IsNight) shouldBe false
            you.resolves(spell(Effects.BecomeNight))
            holds(IsNight) shouldBe true
            holds(IsDay) shouldBe false
        }
        fact("a step of anyone's turn") {
            val upkeep = IsInStep(listOf(Step.UPKEEP), yoursOnly = false)
            holds(upkeep) shouldBe false
            advanceTo(Step.UPKEEP, opponent)
            holds(upkeep) shouldBe true
        }
    }

    section("The board") {
        fact("a matching card exists in a zone") {
            val bear = you.controls(creature(1, 1))
            holds(Exists(Player.You, Zone.BATTLEFIELD, creatureCard)) shouldBe true
            holds(Exists(Player.You, Zone.BATTLEFIELD, creatureCard, excludeSelf = true), bear) shouldBe false
            holds(Exists(Player.EachOpponent, Zone.BATTLEFIELD, creatureCard, negate = true)) shouldBe true
        }
        fact("who has the most") {
            you.controls(creature(1, 1, type = "Creature — Elf"))
            holds(APlayerControlsMostOfSubtype(Subtype.ELF)) shouldBe true
            holds(YouControlMostOfChosenType("type"), knowing = chosen("type" to "Elf")) shouldBe true
            opponent.controls(creature(1, 1, type = "Creature — Elf"))
            holds(APlayerControlsMostOfSubtype(Subtype.ELF)) shouldBe false
            you.controls(creature(1, 1, Keyword.CHANGELING, type = "Creature — Shapeshifter"))
            holds(APlayerControlsMostOfSubtype(Subtype.ELF)) shouldBe true // every creature type counts
            holds(YouControlMostOfChosenType("type"), by = opponent, knowing = chosen("type" to "Elf")) shouldBe false
            holds(PlayerHasMost(Player.You, DynamicAmounts.lifeTotal(Player.You))) shouldBe true
            holds(PlayerHasMost(Player.You, DynamicAmounts.lifeTotal(Player.You), includeTies = false)) shouldBe false
        }
        fact("an opponent has more cards in hand, not all of them together", players = 3) {
            repeat(2) { you.holds(land()) }
            for (other in listOf(opponent, thirdPlayer)) while (other.hand.size < you.hand.size) other.holds(land())
            holds(Conditions.OpponentHasMoreCardsInHand) shouldBe false
            thirdPlayer.holds(land())
            holds(Conditions.OpponentHasMoreCardsInHand) shouldBe true
        }
        rule("608.2c", "no cards in hand, asked as a spell resolves, and the spell isn't one of them") {
            val burn = instant {
                val player = target(Targets.Player)
                effect = Effects.If(Conditions.EmptyHand, then = Effects.DealDamage(5, player), otherwise = Effects.DealDamage(3, player))
            }
            you.resolves(burn, opponent)
            opponent.life shouldBe 15
            you.casts(burn, opponent)
            val card = you.holds(land())
            resolve()
            opponent.life shouldBe 12
            you.casts(burn, opponent)
            card.putInto(Zone.LIBRARY)
            resolve()
            opponent.life shouldBe 7
        }
        fact("the most common color") {
            repeat(2) { you.controls(creature(1, 1, cost = "{R}")) }
            val elf = you.controls(creature(1, 1, cost = "{G}"))
            val goblin = you.controls(creature(1, 1, cost = "{R}"))
            holds(ColorIsMostCommon(Color.RED)) shouldBe true
            holds(ColorIsMostCommon(Color.GREEN)) shouldBe false
            holds(TargetSharesMostCommonColor(0), knowing = targeting(goblin)) shouldBe true
            holds(TargetSharesMostCommonColor(0), knowing = targeting(elf)) shouldBe false
        }
        fact("a number's properties") {
            fun amount(n: Int) = DynamicAmounts.fixed(n)
            holds(NumberMatches(amount(4), NumberProperty.Even)) shouldBe true
            holds(NumberMatches(amount(4), NumberProperty.Odd)) shouldBe false
            holds(NumberMatches(amount(7), NumberProperty.Prime)) shouldBe true
            holds(NumberMatches(amount(1), NumberProperty.Prime)) shouldBe false
            holds(NumberMatches(amount(9), NumberProperty.MultipleOf(3))) shouldBe true
        }
        fact("two references name the same player") {
            holds(PlayerIs(Player.TriggeringPlayer, Player.You), knowing = about(player = you)) shouldBe true
            holds(PlayerIs(Player.TriggeringPlayer, Player.You), knowing = about(player = opponent)) shouldBe false
        }
        fact("a player's designations, and the Ring") {
            holds(PlayerHasDesignation(Player.You, PlayerDesignation.MONARCH)) shouldBe false
            you.resolves(spell(Effects.BecomeMonarch()))
            holds(PlayerHasDesignation(Player.You, PlayerDesignation.MONARCH)) shouldBe true
            holds(PlayerHasDesignation(Player.You, PlayerDesignation.MONARCH), by = opponent) shouldBe false
            val bearer = you.controls(creature(1, 1))
            val other = you.controls(creature(1, 1))
            holds(RingHasTemptedPlayerAtLeast(1)) shouldBe false
            you.resolves(spell(Effects.TheRingTemptsYou()))
            choose(bearer)
            holds(RingHasTemptedPlayerAtLeast(1)) shouldBe true
            holds(RingHasTemptedPlayerAtLeast(2)) shouldBe false
            holds(SourceIsRingBearer, bearer) shouldBe true
            holds(SourceIsRingBearer, other) shouldBe false
        }
        fact("a modified source") {
            val bear = you.controls(creature(1, 1))
            holds(SourceIsModified, bear) shouldBe false
            bear.withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            holds(SourceIsModified, bear) shouldBe true
        }
        rule("607.2d", "what was chosen as it entered") {
            you.casts(creature(1, 1) {
                replacementEffect(EntersWithChoice(ChoiceType.COLOR))
                staticAbility { condition = CastChoiceIs(ChoiceSlot.COLOR, "RED"); ability = GrantKeyword(Keyword.HASTE, GroupFilter.source()) }
            }).let {
                resolveTop()
                chooseColor(Color.RED)
                it has Keyword.HASTE shouldBe true
            }
        }
        fact("whether you were the monarch as the turn began") {
            you.does(Effects.BecomeMonarch())
            holds(Conditions.YouWereMonarchAsTurnBegan) shouldBe false
            advanceToNextTurn()
            holds(Conditions.YouWereMonarchAsTurnBegan) shouldBe true
            opponent.does(Effects.BecomeMonarch())
            holds(Conditions.YouWereMonarchAsTurnBegan) shouldBe true
        }
    }

    section("What players can do") {
        rule("119.7", "who can gain life") {
            holds(PlayerCanGainLife(Player.You)) shouldBe true
            you.controls(replacing(PreventLifeGain()))
            holds(PlayerCanGainLife(Player.You)) shouldBe false
            holds(PlayerCanGainLife(Player.AnOpponent)) shouldBe true
            holds(PlayerCanGainLife(Player.AnOpponent), by = opponent) shouldBe false
        }
    }

    section("Targets") {
        fact("what the target is") {
            val tapped = you.controls(creature(1, 1, name = "twin"), tapped = true)
            val untapped = you.controls(creature(1, 1))
            val spell = you.casts(spell(idle))
            holds(TargetIsTapped(0), knowing = targeting(tapped)) shouldBe true
            holds(TargetIsTapped(0), knowing = targeting(untapped)) shouldBe false
            holds(TargetIsPlayer(0), knowing = targeting(opponent)) shouldBe true
            holds(TargetIsPlayer(0), knowing = targeting(tapped)) shouldBe false
            holds(TargetIsSource(0), tapped, knowing = targeting(tapped)) shouldBe true
            holds(TargetIsSource(0), untapped, knowing = targeting(tapped)) shouldBe false
            holds(TargetIsSpellOnStack(0), knowing = targeting(spell)) shouldBe true
            holds(TargetIsSpellOnStack(0), knowing = targeting(tapped)) shouldBe false
            holds(TargetIsCreatureCard(0), knowing = targeting(tapped)) shouldBe true
            holds(TargetIsCreatureCard(0), knowing = targeting(you.controls(artifact()))) shouldBe false
            holds(AnotherPermanentWithSameNameAsTarget(0), knowing = targeting(tapped)) shouldBe false
            opponent.controls(creature(1, 1, name = "twin"))
            holds(AnotherPermanentWithSameNameAsTarget(0), knowing = targeting(tapped)) shouldBe true
        }
        fact("excess damage") {
            fun bolt(damage: Int) = targeting(TargetFilter.Creature) {
                Effects.Composite(listOf(Effects.DealDamage(damage, it), asking(TargetMarkedDamageExceedsToughness(0))))
            }
            you.resolves(bolt(2), opponent.controls(creature(2, 2)))
            you.life shouldBe 20
            you.resolves(bolt(3), opponent.controls(creature(2, 2)))
            you.life shouldBe 21
        }
        fact("an opponent's spell is on the stack") {
            holds(OpponentSpellOnStack) shouldBe false
            you.casts(spell(idle))
            holds(OpponentSpellOnStack) shouldBe false
            holds(OpponentSpellOnStack, by = opponent) shouldBe true
        }
        fact("a player you may target: an opponent, or one damaged by this at some time", players = 3) {
            val vermin = you.controls(creature(1, 1) {
                triggeredAbility {
                    trigger = Triggers.you.beginningOf(Step.UPKEEP)
                    val it = target(TargetPlayer(restriction = Conditions.All(Conditions.candidateIsOpponentOf(Player.ActivePlayer), Conditions.candidateWasDealtDamageBySource())))
                    effect = Effects.LoseLife(5, it)
                }
            })
            attack(vermin, defender = thirdPlayer)
            combatDamage()
            advanceTo(Step.UPKEEP, opponent)
            advanceTo(Step.UPKEEP, you)
            resolve()
            (opponent.life to thirdPlayer.life) shouldBe (20 to 14)
        }
    }

    section("This turn") {
        fact("creatures and other permanents died, left or were destroyed") {
            val elf = you.controls(creature(1, 1, type = "Creature — Elf"))
            holds(CreatureDiedThisTurnCondition) shouldBe false
            holds(PermanentLeftBattlefieldThisTurn()) shouldBe false
            you.resolves(destroySpell, elf)
            holds(CreatureDiedThisTurnCondition) shouldBe true
            holds(ControlledCreatureDiedThisTurnCondition) shouldBe true
            holds(ControlledCreatureDiedThisTurnCondition, by = opponent) shouldBe false
            holds(CreatureDiedThisTurnMatching(Filter.Any.withSubtype("Elf"))) shouldBe true
            holds(CreatureDiedThisTurnMatching(Filter.Any.withSubtype("Orc"))) shouldBe false
            holds(PermanentDestroyedThisTurn(creatureCard)) shouldBe true
            holds(PermanentDestroyedThisTurn(creatureCard, destroyedBy = Player.EachOpponent)) shouldBe false
            holds(PermanentLeftBattlefieldThisTurn()) shouldBe true
            holds(PermanentPutIntoZoneFromBattlefieldThisTurn(cardType = CardType.CREATURE)) shouldBe true
            holds(PermanentPutIntoZoneFromBattlefieldThisTurn(toZone = Zone.HAND)) shouldBe false
            holds(PermanentWithCounterPutIntoGraveyardThisTurn(CounterType.PLUS_ONE_PLUS_ONE)) shouldBe false
            you.resolves(destroySpell, you.controls(creature(1, 1)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1))
            holds(PermanentWithCounterPutIntoGraveyardThisTurn(CounterType.PLUS_ONE_PLUS_ONE)) shouldBe true
            holds(VoidCondition) shouldBe true
        }
        fact("and none of it still counts the turn after") {
            val history = listOf(CreatureDiedThisTurnCondition, PermanentDestroyedThisTurn(creatureCard), PermanentLeftBattlefieldThisTurn(),
                PermanentPutIntoZoneFromBattlefieldThisTurn(cardType = CardType.CREATURE), PermanentPutIntoZoneFromBattlefieldThisTurn(toZone = Zone.HAND),
                SpellCounteredThisTurn(), VoidCondition, PlayerCommittedCrimeThisTurn(), PlayerDrewCardsThisTurn(), PlayerCastSpellsThisTurn(atLeast = 1))
            you.resolves(destroySpell, you.controls(creature(1, 1)))
            you.does(you.controls(creature(1, 1))) { Effects.ReturnToHand(it) }
            you.does(Effects.DrawCards(1))
            you.resolves(counterSpell, you.casts(damageSpell(1), opponent))
            history.filterNot { holds(it) } shouldBe emptyList()
            advanceTo(Step.UPKEEP, opponent)
            history.filter { holds(it) } shouldBe emptyList()
        }
        fact("any one of the players a condition names will do", players = 3) {
            val everyone = listOf(Player.You, Player.AnOpponent, Player.EachOpponent, Player.Each)
            fun answers(condition: (Player) -> Condition) = everyone.map { holds(condition(it)) }
            val histories = listOf<(Player) -> Condition>(
                { PermanentLeftBattlefieldThisTurn(it) },
                { PlayerCommittedCrimeThisTurn(it) },
                { PlayerCastSpellsThisTurn(it, atLeast = 1) },
            )
            histories.map { answers(it) } shouldBe List(3) { listOf(false, false, false, false) }
            thirdPlayer.resolves(destroySpell, you.controls(creature(1, 1)))
            answers(histories[0]) shouldBe listOf(true, false, false, true)
            thirdPlayer.resolves(destroySpell, thirdPlayer.controls(creature(1, 1)))
            histories.drop(1).map { answers(it) } shouldBe List(2) { listOf(false, true, true, true) }
            answers(histories[0]) shouldBe listOf(true, true, true, true)
            holds(PlayerDrewCardsThisTurn(Player.EachOpponent)) shouldBe false
            thirdPlayer.does(Effects.DrawCards(1))
            holds(PlayerDrewCardsThisTurn(Player.EachOpponent)) shouldBe true
        }
        fact("two opponents with one spell each are not an opponent with two", players = 3) {
            fun twice() = holds(PlayerCastSpellsThisTurn(Player.AnOpponent, atLeast = 2))
            opponent.resolves(instant { effect = gainLife() })
            thirdPlayer.resolves(instant { effect = gainLife() })
            twice() shouldBe false
            thirdPlayer.resolves(instant { effect = gainLife() })
            twice() shouldBe true
        }
        fact("a land leaving doesn't turn on void") {
            you.resolves(destroySpell, you.controls(land()))
            holds(VoidCondition) shouldBe false
        }
        fact("a permanent entered") {
            holds(PermanentTypeEnteredBattlefieldThisTurn(CardType.ARTIFACT)) shouldBe false
            you.resolves(artifact())
            holds(PermanentTypeEnteredBattlefieldThisTurn(CardType.ARTIFACT)) shouldBe true
            holds(PermanentTypeEnteredBattlefieldThisTurn(CardType.ARTIFACT), by = opponent) shouldBe false
        }
        fact("a permanent entered face down, or was turned face up") {
            opponent.resolves(targeting(TargetFilter.CardInGraveyard) { Effects.PutOntoBattlefieldUnderYourControl(it) }, opponent.hasInGraveyard(creature(1, 1)))
            val spy = you.casts(creature(5, 5, cost = "{6}") { keywordAbility(KeywordAbility.morph("{1}")) }, paying = "{3}") {
                copy(castFaceDown = true)
            }
            resolve()
            holds(PermanentEnteredFaceDownThisTurn()) shouldBe true
            holds(PermanentEnteredFaceDownThisTurn(), by = opponent) shouldBe false
            holds(PlayerTurnedPermanentFaceUpThisTurn(Player.You)) shouldBe false
            you.takes("{1}") { TurnFaceUp(it, spy.id, PaymentStrategy.FromPool) }
            holds(PlayerTurnedPermanentFaceUpThisTurn(Player.You)) shouldBe true
        }
        fact("counters were put on or removed") {
            val bear = you.controls(creature(1, 1))
            val plusOne = CounterType.PLUS_ONE_PLUS_ONE
            holds(PutCounterKindOnCreatureThisTurn(plusOne)) shouldBe false
            you.resolves(targeting(TargetFilter.Creature) { Effects.AddCounters(plusOne, 1, it) }, bear)
            holds(PutCounterKindOnCreatureThisTurn(plusOne)) shouldBe true
            holds(CounterPutOnPermanentYouControlledThisTurn(plusOne)) shouldBe true
            holds(CounterRemovedFromPermanentYouControlledThisTurn(plusOne)) shouldBe false
            you.resolves(targeting(TargetFilter.Creature) { Effects.RemoveCounters(plusOne, 1, it) }, bear)
            holds(CounterRemovedFromPermanentYouControlledThisTurn(plusOne)) shouldBe true
        }
        fact("cards were drawn, lands played, spells cast and countered") {
            holds(PlayerDrewCardsThisTurn()) shouldBe false
            you.resolves(spell(Effects.DrawCards(2)))
            holds(PlayerDrewCardsThisTurn(atLeast = 2)) shouldBe true
            holds(PlayerDrewCardsThisTurn(atLeast = 3)) shouldBe false
            holds(PlayerPlayedLandThisTurn()) shouldBe false
            you.plays(you.holds(land()))
            holds(PlayerPlayedLandThisTurn()) shouldBe true
            holds(PlayerPlayedLandThisTurn(fromZone = Zone.GRAVEYARD)) shouldBe false
            holds(PlayerCastSpellsThisTurn(atLeast = 1)) shouldBe true
            holds(PlayerCastSpellsThisTurn(filter = creatureCard, atLeast = 1)) shouldBe false
            holds(SpellCounteredThisTurn()) shouldBe false
            val doomed = you.casts(creature(1, 1))
            opponent.resolves(counterSpell, doomed)
            holds(SpellCounteredThisTurn(creatureCard, counteredBy = Player.EachOpponent)) shouldBe true
        }
        fact("a crime was committed") {
            holds(PlayerCommittedCrimeThisTurn()) shouldBe false
            you.resolves(damageSpell(1), you)
            holds(PlayerCommittedCrimeThisTurn()) shouldBe false
            you.resolves(damageSpell(1), opponent)
            holds(PlayerCommittedCrimeThisTurn()) shouldBe true
        }
        rule("700.13", "a crime was committed, with an activated or triggered ability") {
            fun gun(text: CardBuilder.() -> Unit) = you.controls(artifact(text = text))
            val activated = gun { activatedAbility { cost = Costs.Free; effect = Effects.DealDamage(1, target(Targets.Any)) } }
            val triggered = gun { triggeredAbility { trigger = Triggers.you.gainsLife(); effect = Effects.DealDamage(1, target(Targets.Any)) } }
            fun crimes(event: (Aim) -> Unit) = listOf(you, opponent).map { event(it); resolve(); holds(PlayerCommittedCrimeThisTurn()) }
            crimes { you.activates(activated, it) } shouldBe listOf(false, true)
            advanceToNextTurn()
            you.does(Effects.SacrificeTarget(EffectTarget.SpecificEntity(activated.id)))
            crimes { you.resolves(spell(gainLife())); chooseTargets(it) } shouldBe listOf(false, true)
        }
        fact("exhaust abilities were activated") {
            val engine = you.controls(artifact { activatedAbility { cost = Costs.Free; isExhaust = true; effect = gainLife() } })
            holds(PlayerActivatedExhaustAbilitiesThisTurn(Player.You, 1)) shouldBe false
            you.activates(engine)
            holds(PlayerActivatedExhaustAbilitiesThisTurn(Player.You, 1)) shouldBe true
        }
        fact("this ability was activated before") {
            val engine = you.controls(artifact {
                activatedAbility { cost = Costs.Free; trackActivations = true; effect = asking(ThisAbilityActivatedThisTurnAtLeast(2)) }
            })
            you.activates(engine); resolve()
            you.life shouldBe 20
            you.activates(engine); resolve()
            you.life shouldBe 21
        }
        fact("a land you controlled was put into a graveyard, though it isn't yours") {
            fun binned(byController: Boolean) = Conditions.PermanentPutIntoZoneFromBattlefieldThisTurn(Zone.GRAVEYARD, CardType.LAND, byController = byController)
            val stolen = opponent.controls(land())
            you.does(stolen) { Effects.GainControl(it) }
            you.does(stolen) { Effects.Destroy(it) }
            listOf(true, false).map { holds(binned(it)) } shouldBe listOf(true, false)
            listOf(true, false).map { holds(binned(it), by = opponent) } shouldBe listOf(false, true)
        }
    }

    section("Combat") {
        fact("who attacked whom") {
            val elf = you.controls(creature(2, 2, type = "Creature — Elf"))
            val wall = opponent.controls(creature(0, 4, type = "Creature — Wall"))
            attack(elf)
            holds(YouWereAttackedThisStep, by = opponent) shouldBe true
            holds(YouWereAttackedThisStep) shouldBe false
            block(wall to elf)
            holds(SourceIsBlockingOrBlockedBySubtype(listOf("Wall")), elf) shouldBe true
            holds(SourceIsBlockingOrBlockedBySubtype(listOf("Elf")), elf) shouldBe false
            combatDamage()
            holds(PlayerAttackedWithCreaturesThisTurn(filter = creatureCard, atLeast = 1)) shouldBe true
            holds(PlayerAttackedWithCreaturesThisTurn(filter = creatureCard, atLeast = 2)) shouldBe false
            holds(PlayerAttackedPlayer(Player.TriggeringPlayer), by = opponent, knowing = about(player = you)) shouldBe true
            holds(PlayerAttackedPlayer(Player.TriggeringPlayer), knowing = about(player = opponent)) shouldBe false
            holds(SourceAttackedPlayer(Player.You), elf, by = opponent) shouldBe true
            holds(SourceAttackedPlayer(Player.You), elf) shouldBe false
            holds(SourceDealtDamageToPlayer(Player.You), elf, by = opponent) shouldBe false
        }
        fact("combat damage to a player") {
            val striker = you.controls(creature(3, 3))
            attack(striker)
            combatDamage()
            holds(AnyPlayerDealtCombatDamageThisTurnAtLeast(3)) shouldBe true
            holds(AnyPlayerDealtCombatDamageThisTurnAtLeast(4)) shouldBe false
            holds(SourceDealtDamageToPlayer(Player.You, DamageType.Combat), striker, by = opponent) shouldBe true
        }
        fact("an attack trigger knows who was attacked") {
            opponent.controls(watcher(Triggers.anOpponent.attacks(), TriggeringAttackersAttackedPlayer(Player.You)))
            attack(you.controls(creature(1, 1)))
            resolve()
            opponent.life shouldBe 21
        }
        fact("an opponent attacked you, whichever one it was", players = 3) {
            advanceTo(Step.PRECOMBAT_MAIN, thirdPlayer)
            holds(PlayerAttackedPlayer(Player.AnOpponent, Player.You)) shouldBe false
            attack(thirdPlayer.controls(creature(1, 1)), defender = you)
            holds(PlayerAttackedPlayer(Player.AnOpponent, Player.You)) shouldBe true
            holds(PlayerAttackedPlayer(Player.AnOpponent, Player.You), by = opponent) shouldBe false
        }
        fact("someone attacked a player's planeswalker, which isn't attacking that player") {
            attack(you.controls(creature(1, 1)), defender = opponent.controls(planeswalker(5)))
            holds(PlayerAttackedPlayer(Player.You, Player.EachOpponent)) shouldBe false
            holds(PlayerAttackedPlayer(Player.You, Player.EachOpponent, orTheirPlaneswalker = true)) shouldBe true
            holds(PlayerAttackedPlayer(Player.You, Player.You, orTheirPlaneswalker = true)) shouldBe false
        }
        fact("who attacked whom on their last turn") {
            val elf = you.controls(creature(2, 2))
            attack(elf)
            combatDamage()
            advanceToNextTurn()
            holds(PlayerAttackedPlayer(Player.TriggeringPlayer, Player.You, lastOwnTurn = true), by = opponent, knowing = about(player = you)) shouldBe true
            holds(SourceAttackedPlayer(Player.You, lastCombatOf = Player.TriggeringPlayer), elf, by = opponent, knowing = about(player = you)) shouldBe true
            holds(PlayerAttackedPlayer(Player.TriggeringPlayer, Player.You), by = opponent, knowing = about(player = you)) shouldBe false
        }
    }

    section("How a spell was cast and paid for") {
        fact("from which zone, by whom") {
            fun hatchling(condition: Condition) = creature(1, 1) {
                triggeredAbility { trigger = Triggers.self.enters(); effect = asking(condition) }
            }
            you.resolves(hatchling(WasCast(Zone.HAND, caster = Player.You)))
            you.life shouldBe 21
            you.resolves(hatchling(WasCast(Zone.GRAVEYARD)))
            you.life shouldBe 21
        }
        fact("with which mana") {
            fun Game.gains(condition: Condition, paying: String): Int {
                val before = you.life
                you.resolves(spell(asking(condition), "{1}{W}"), paying = paying)
                return you.life - before
            }
            gains(ManaSpentToCastIncludes(requiredWhite = 2), "{W}{W}") shouldBe 1
            gains(ManaSpentToCastIncludes(requiredWhite = 2), "{W}{U}") shouldBe 0
            val each = mapOf(
                "{U}" to ManaSpentToCastIncludes(requiredBlue = 1), "{B}" to ManaSpentToCastIncludes(requiredBlack = 1),
                "{R}" to ManaSpentToCastIncludes(requiredRed = 1), "{G}" to ManaSpentToCastIncludes(requiredGreen = 1),
            )
            for ((color, condition) in each) (gains(condition, "{W}$color") to gains(condition, "{W}{W}")) shouldBe (1 to 0)
        }
        /** "When this creature enters, sacrifice it unless {R} was spent to cast it." */
        val ogre = creature(1, 1, cost = "{1}{G}") {
            triggeredAbility {
                trigger = Triggers.self.enters()
                effect = Effects.If(Conditions.Not(Conditions.ManaSpentToCastIncludes(requiredRed = 1)), Effects.SacrificeTarget(EffectTarget.Self))
            }
        }
        rule("400.7d", "with which mana, asked by the creature the spell became, and with none if it enters any other way") {
            fun Game.stays(paying: String): Obj? {
                val cast = you.casts(ogre, paying = paying)
                resolveTop()
                stackSize shouldBe 1
                resolve()
                return cast.takeIf { it.onBattlefield }
            }
            stays("{W}{G}") shouldBe null
            val kept = stays("{R}{G}")!!
            you.does(kept) { Effects.Destroy(it) }
            you.does(kept) { Effects.Move(it, Zone.BATTLEFIELD) }
            kept.inGraveyard shouldBe true
        }
        rule("707.10", "with no mana for a copy of the spell, which wasn't cast") {
            val original = you.casts(ogre, paying = "{R}{G}")
            you.casts(targeting(TargetFilter.SpellOnStack) { Effects.CopyTargetSpell(it) }, original)
            repeat(2) { resolveTop() }
            you.tokens.size shouldBe 1
            resolve()
            (you.tokens to original.onBattlefield) shouldBe (emptyList<Obj>() to true)
        }
        fact("without paying mana") {
            fun beast(cost: String) = creature(1, 1, cost = cost) {
                triggeredAbility { trigger = Triggers.self.enters(); effect = asking(NoManaSpentToCast) }
            }
            you.resolves(beast("{1}"))
            you.life shouldBe 20
            you.resolves(beast("{0}"))
            you.life shouldBe 21
        }
        fact("by mayhem, sneak, web-slinging or escape") {
            val card = sorcery("{5}", text = { mayhem("{1}") }) { effect = asking(MayhemCostWasPaid) }
            val fresh = you.holds(card)
            you.resolves(spell(Effects.Discard(1)))
            holds(YouDiscardedThisCardThisTurn, fresh) shouldBe true
            you.casts(fresh, paying = "{1}", with = via(AlternativeCostType.MAYHEM))
            resolve()
            you.life shouldBe 21
            val tapped = you.controls(creature(1, 1), tapped = true)
            you.resolves(creature(1, 1, cost = "{5}") {
                webSlinging("{W}")
                triggeredAbility { trigger = Triggers.self.enters(); effect = asking(WebSlungCostWasPaid) }
            }, paying = "{W}", with = via(AlternativeCostType.WEB_SLINGING, costs(returning = listOf(tapped))))
            you.life shouldBe 22
            val titan = you.hasInGraveyard(creature(1, 1, cost = "{5}") {
                keywordAbility(KeywordAbility.escape("{1}", Costs.additional.ExileOtherCards(1)))
                triggeredAbility { trigger = Triggers.self.enters(); effect = asking(Escaped) }
            })
            you.casts(titan, paying = "{1}", with = via(AlternativeCostType.ESCAPE, costs(exiling = listOf(fresh))))
            resolve()
            you.life shouldBe 23
            val hound = you.holds(creature(1, 1, cost = "{5}") {
                mayhem("{1}")
                triggeredAbility { trigger = Triggers.self.enters(); effect = asking(MayhemCostWasPaid) }
            })
            you.does(Effects.Discard(1))
            if (decision is SelectCardsDecision) choose(hound)
            you.resolves(hound, paying = "{1}", with = via(AlternativeCostType.MAYHEM))
            you.life shouldBe 24
        }
        fact("from which zone, asked of the permanent") {
            val zones = listOf(Zone.HAND to 1, Zone.GRAVEYARD to 10, Zone.LIBRARY to 100, Zone.EXILE to 1000)
            val pilgrim = creature(1, 1) {
                for ((zone, life) in zones) triggeredAbility { trigger = Triggers.self.enters(); effect = Effects.If(Conditions.WasCastFromZone(zone), gainLife(life)) }
            }
            listOf(MayCastFromGraveyard(Filter.Any), PlayLandsAndCastFilteredFromTopOfLibrary(Filter.Any), MayPlayCardsFromExile(Filter.Any)).forEach { you.controls(static(it)) }
            for ((zone, life) in zones) {
                val before = you.life
                you.casts(when (zone) {
                    Zone.HAND -> you.holds(pilgrim)
                    Zone.GRAVEYARD -> you.hasInGraveyard(pilgrim)
                    Zone.LIBRARY -> you.hasOnTopOfLibrary(pilgrim)
                    else -> you.hasInExile(pilgrim)
                })
                resolve()
                you.life - before shouldBe life
            }
        }
        fact("by sneaking") {
            val attacker = you.controls(creature(1, 1))
            attack(attacker)
            block()
            you.casts(sorcery("{5}", text = { sneak("{U}") }) { effect = asking(SneakCostWasPaid) }, paying = "{U}",
                with = via(AlternativeCostType.SNEAK, costs(returning = listOf(attacker))))
            resolve()
            you.life shouldBe 21
        }
        fact("by sacrificing a permanent") {
            fun altar(condition: Condition) = instant(text = {
                additionalCost(Costs.additional.SacrificePermanent(creatureCard))
            }) { effect = asking(condition) }
            fun Game.gains(condition: Condition, victim: Obj): Int {
                val before = you.life
                you.resolves(altar(condition), with = { copy(additionalCostPayment = costs(sacrificing = listOf(victim))) })
                return you.life - before
            }
            gains(YouSacrificedPermanentThisWay, you.controls(creature(1, 1))) shouldBe 1
        }
        fact("with waterbending") {
            val lesson = instant("{1}", text = { waterbendCost(amount = 2, optional = true) }) { effect = asking(WaterbendWasPaid) }
            you.resolves(lesson)
            you.life shouldBe 20
            you.resolves(lesson, paying = "{3}", with = { copy(wasWaterbendPaid = true) })
            you.life shouldBe 21
        }
        fact("with waterbending, remembered by the permanent for good") {
            val bender = creature(1, 1, cost = "{1}") { waterbendCost(amount = 2, optional = true); activatedAbility { cost = Costs.Free; effect = asking(WaterbendWasPaid) } }
            for (paid in listOf(false, true)) {
                val cast = you.resolves(bender, paying = if (paid) "{3}" else "{1}", with = { copy(wasWaterbendPaid = paid) })
                advanceTo(Step.POSTCOMBAT_MAIN)
                you.activates(cast); resolve()
                you.life shouldBe (if (paid) 21 else 20)
                advanceToNextTurn(); advanceToNextTurn()
            }
        }
        fact("by exiling a creature of a type") {
            val exchange = instant(text = { additionalCost(Costs.additional.ExileCards(1, creatureCard, fromZone = CostZone.BATTLEFIELD)) }) {
                effect = asking(ExiledAsCostHadSubtype("Thrull"))
            }
            for ((type, life) in listOf("Orc" to 20, "Thrull" to 21)) {
                val paid = you.controls(creature(1, 1, type = "Creature — $type"))
                you.resolves(exchange, with = { copy(additionalCostPayment = costs(exiling = listOf(paid))) })
                you.life shouldBe life
            }
        }
    }

    section("The object a trigger is about") {
        rule("702.26b", "its source is not on the battlefield while phased out") {
            for (phases in listOf(false, true)) {
                val before = you.life
                val bear = you.controls(creature(2, 2) {
                    activatedAbility { cost = Costs.Free; effect = Effects.If(Conditions.SourceInZone(Zone.BATTLEFIELD), gainLife()) }
                })
                you.activates(bear)
                if (phases) opponent.casts(targeting(TargetFilter.Creature) { Effects.PhaseOut(it) }, bear)
                resolve()
                you.life - before shouldBe if (phases) 0 else 1
            }
        }
        fact("dying with counters, or of a type") {
            fun Game.gains(condition: Condition, victim: Obj): Int {
                val watcher = you.controls(watcher(Triggers.a(creatureCard).dies(), condition))
                val before = you.life
                you.resolves(destroySpell, victim)
                val gained = you.life - before
                you.resolves(destroySpell, watcher)
                return gained
            }
            val bear = { you.controls(creature(1, 1)) }
            val withered = { you.controls(creature(3, 3)).withCounters(CounterType.MINUS_ONE_MINUS_ONE, 1) }
            val legend = { you.controls(creature(1, 1, type = "Legendary Creature — Elf")) }
            gains(TriggeringEntityHadCounters, withered()) shouldBe 1
            gains(TriggeringEntityHadCounters, bear()) shouldBe 0
            gains(TriggeringEntityHadMinusOneMinusOneCounter, withered()) shouldBe 1
            gains(TriggeringEntityHadMinusOneMinusOneCounter, bear()) shouldBe 0
            gains(TriggeringEntityWas(Filter.Any.withSubtype("Elf")), legend()) shouldBe 1
            gains(TriggeringEntityWas(Filter.Any.withSubtype("Elf")), bear()) shouldBe 0
            gains(TriggeringEntityWasHistoric, legend()) shouldBe 1
            gains(TriggeringEntityWasHistoric, bear()) shouldBe 0
        }
        fact("entering, cast or not") {
            you.controls(watcher(Triggers.a(creatureCard).enters(), TriggeringEntityWasCast(caster = Player.You)))
            you.resolves(creature(1, 1))
            you.life shouldBe 21
            you.resolves(spell(Effects.CreateToken(1, 1, creatureTypes = setOf("Elf"))))
            you.life shouldBe 21
        }
        fact("entering from a graveyard") {
            you.controls(watcher(Triggers.a(creatureCard).enters(), TriggeringEntityEnteredOrWasCastFrom(Zone.GRAVEYARD)))
            you.resolves(creature(1, 1))
            you.life shouldBe 20
            you.resolves(targeting(TargetFilter.CreatureInYourGraveyard) { Effects.Move(it, Zone.BATTLEFIELD) }, you.hasInGraveyard(creature(1, 1)))
            you.life shouldBe 21
        }
        fact("a spell with a single target, or enough mana") {
            val single = you.controls(watcher(Triggers.you.casts(), TriggeringSpellHasSingleTarget))
            you.resolves(spell(idle))
            you.life shouldBe 20
            you.resolves(damageSpell(1), opponent)
            you.life shouldBe 21
            you.resolves(destroySpell, single)
            you.life shouldBe 22
            you.controls(watcher(Triggers.you.casts(), TriggeringSpellManaSpentAtLeast(2)))
            you.resolves(spell(idle, "{1}"))
            you.life shouldBe 22
            you.resolves(spell(idle, "{2}"))
            you.life shouldBe 23
        }
        fact("a spell cast without paying mana") {
            you.controls(watcher(Triggers.you.casts(), TriggeringSpellCastWithoutPayingMana))
            you.resolves(spell(idle, "{1}"))
            you.life shouldBe 20
            you.resolves(spell(idle))
            you.life shouldBe 21
        }
        fact("entering together: none paid for, or any from a zone") {
            fun batch(condition: Condition) = watcher(Triggers.oneOrMore(creatureCard).enter(), condition)
            you.controls(batch(NoManaSpentToCastEntered))
            you.resolves(creature(1, 1, cost = "{1}"))
            you.life shouldBe 20
            you.resolves(creature(1, 1))
            you.life shouldBe 21
            you.controls(batch(AnyEnteredOrWasCastFrom(Zone.GRAVEYARD)))
            you.resolves(creature(1, 1, cost = "{1}"))
            you.life shouldBe 21
            repeat(2) { you.hasInGraveyard(creature(1, 1)) }
            you.does(Effects.Pipeline { move(gather(Zone.GRAVEYARD, filter = creatureCard), CardDestination.ToZone(Zone.BATTLEFIELD)) })
            resolve()
            you.life shouldBe 23
        }
        fact("not put there by this ability itself") {
            repeat(2) { you.holds(land()) }
            you.controls(enchantment {
                triggeredAbility {
                    trigger = Triggers.a(Filter.Land).enters()
                    interveningIf = TriggeringEntityWasNotPutByThisSource
                    effect = gainLife() then Effects.Pipeline {
                        val land = chooseUpTo(1, gather(Zone.HAND, filter = Filter.Land))
                        move(land, CardDestination.ToZone(Zone.BATTLEFIELD), markEnteredViaSourceAbility = true)
                    }
                }
            })
            you.takes { PlayLand(it, you.hand.first { card -> card.printed.isLand }.id) }
            resolveTop()
            choose(you.hand.first { it.printed.isLand })
            resolve()
            you.life shouldBe 21
        }
        fact("a clash you won") {
            you.controls(watcher(Triggers.you.clashes(), YouWonTheClash))
            for ((mine, theirs, life) in listOf(Triple("{1}", "{3}", 20), Triple("{3}", "{1}", 21))) {
                you.hasOnTopOfLibrary(spell(idle, mine))
                opponent.hasOnTopOfLibrary(spell(idle, theirs))
                you.does(Patterns.Mechanic.clash())
                while (decision != null || stackSize > 0) if (decision != null) driver.autoResolveDecision() else resolveTop()
                you.life shouldBe life
            }
        }
        fact("the Ring-bearer you chose, when it is another creature") {
            val (gandalf, frodo) = you.controls(creature(1, 1) {
                triggeredAbility { trigger = Triggers.you.isTemptedByTheRing(); effect = asking(YouChoseOtherCreatureAsRingBearer) }
            }) to you.controls(creature(1, 1))
            for ((bearer, life) in listOf(gandalf to 20, frodo to 21)) {
                you.does(Effects.TheRingTemptsYou())
                choose(bearer)
                resolve()
                you.life shouldBe life
            }
        }
    }
})
