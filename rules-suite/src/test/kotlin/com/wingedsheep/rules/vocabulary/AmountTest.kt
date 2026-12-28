package com.wingedsheep.rules.vocabulary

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
import com.wingedsheep.engine.handlers.PipelineState
import com.wingedsheep.sdk.scripting.GameObjectFilter as Filter
import com.wingedsheep.sdk.scripting.values.DynamicAmount as Amount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty as Its

/** What each amount an ability can count comes to: "the number of", "equal to its power", "for each". */
class AmountTest : RulesTest({

    fun fixed(n: Int) = DynamicAmounts.fixed(n)
    val creatures = Filter.Creature
    val idle = Effects.Composite(emptyList())

    /** The life a spell saying "you gain life equal to [amount]" gains when cast this way. */
    fun Game.whenCast(
        amount: Amount, cost: String = "{0}", paying: String = cost, x: Int? = null,
        with: CastSpell.() -> CastSpell = { this }, text: CardBuilder.() -> Unit = {},
    ): Int {
        val before = you.life
        you.resolves(instant(cost, text = text) { effect = Effects.GainLife(amount) }, x = x, paying = paying, with = with)
        return you.life - before
    }

    section("Arithmetic") {
        fact("combining amounts") {
            count(Amount.Add(fixed(2), fixed(3))) shouldBe 5
            count(Amount.Subtract(fixed(2), fixed(3))) shouldBe -1
            count(Amount.Multiply(fixed(2), 3)) shouldBe 6
            count(Amount.Divide(fixed(5), fixed(2), roundUp = true)) shouldBe 3
            count(Amount.Divide(fixed(5), fixed(2), roundUp = false)) shouldBe 2
            count(Amount.Max(fixed(2), fixed(3))) shouldBe 3
            count(Amount.Min(fixed(2), fixed(3))) shouldBe 2
            count(Amount.Power(2, fixed(3))) shouldBe 8
        }
        fact("numbers chosen and stored along the way") {
            count(Amount.XValue, knowing = { copy(xValue = 4) }) shouldBe 4
            count(Amount.VariableReference("n"), knowing = { copy(pipeline = PipelineState(storedNumbers = mapOf("n" to 6))) }) shouldBe 6
        }
    }

    section("Players") {
        fact("life totals and unspent mana") {
            you.resolves(spell(gainLife(5)))
            count(Amount.LifeTotal(Player.You)) shouldBe 25
            count(Amount.StartingLifeTotal(Player.You)) shouldBe 20
            you.addMana("{R}{R}{G}")
            count(Amount.UnspentMana(Player.You)) shouldBe 3
            count(Amount.UnspentMana(Player.You, ManaType.RED)) shouldBe 2
            count(Amount.UnspentMana(Player.EachOpponent)) shouldBe 0
        }
        fact("how many there are, and who meets a condition", players = 3) {
            count(Amount.PlayerCount(Player.EachOpponent)) shouldBe 2
            count(Amount.PlayerCount(Player.Each)) shouldBe 3
            opponent.controls(creature(1, 1))
            count(Amount.CountPlayersWith(Player.EachOpponent, Conditions.YouControl(creatures))) shouldBe 1
        }
        fact("who has more than you: \"you\" is the player being counted, the controller of the source stays put", players = 3) {
            fun creaturesOf(player: Player) = DynamicAmounts.battlefield(player, creatures).count()
            val more = Amount.CountPlayersWith(
                Player.EachOpponent,
                Conditions.CompareAmounts(creaturesOf(Player.You), ComparisonOperator.GT, creaturesOf(Player.ControllerOfSource)),
            )
            you.controls(creature(1, 1))
            repeat(2) { opponent.controls(creature(1, 1)) }
            seats[2].controls(creature(1, 1))
            you.does(Effects.GainLife(more))
            you.life shouldBe 21
        }
        fact("measured player by player") {
            repeat(3) { opponent.controls(creature(1, 1)) }
            you.controls(creature(1, 1))
            val theirCreatures = Amount.AggregateBattlefield(Player.You, creatures)
            count(Amount.GreatestAmongPlayers(Player.Each, theirCreatures)) shouldBe 3
            count(Amount.LeastAmongPlayers(Player.Each, theirCreatures)) shouldBe 1
        }
        fact("counters on a player") {
            you.resolves(spell(Effects.GetEnergy(3)))
            count(Amount.PlayerCounterCount(CounterType.ENERGY)) shouldBe 3
            count(Amount.PlayerCounterCount(CounterType.POISON)) shouldBe 0
        }
        fact("how many have lost the game", players = 3) {
            count(DynamicAmounts.playersLost()) shouldBe 0
            opponent.does(Effects.LoseGame(EffectTarget.Controller))
            count(DynamicAmounts.playersLost()) shouldBe 1
        }
        fact("the size of the deck you started with") {
            val size = you.library.size + you.hand.size
            you.does(Patterns.Library.mill(3))
            count(DynamicAmounts.startingDeckSize()) shouldBe size
        }
    }

    section("The board") {
        fact("counting, summing and comparing permanents") {
            you.controls(creature(2, 1, cost = "{1}{R}", type = "Creature — Elf", name = "scout"))
            you.controls(creature(2, 1, cost = "{1}{R}", type = "Creature — Elf", name = "scout"))
            val ogre = you.controls(creature(5, 4, cost = "{3}{G}", type = "Artifact Creature — Ogre"))
            opponent.controls(creature(9, 9))
            fun mine(how: Aggregation, property: CardNumericProperty? = null) =
                count(Amount.AggregateBattlefield(Player.You, creatures, how, property))
            mine(Aggregation.COUNT) shouldBe 3
            mine(Aggregation.SUM, CardNumericProperty.POWER) shouldBe 9
            mine(Aggregation.MAX, CardNumericProperty.TOUGHNESS) shouldBe 4
            mine(Aggregation.MIN, CardNumericProperty.MANA_VALUE) shouldBe 2
            mine(Aggregation.DISTINCT_COLORS) shouldBe 2
            mine(Aggregation.DISTINCT_NAMES) shouldBe 2
            mine(Aggregation.DISTINCT_TYPES) shouldBe 2
            mine(Aggregation.DISTINCT_CREATURE_TYPES) shouldBe 2
            count(Amount.AggregateBattlefield(Player.You, creatures, excludeSelf = true), ogre) shouldBe 2
            count(Amount.LargestSharedCreatureTypeCount()) shouldBe 2
        }
        fact("adding up only the permanents chosen") {
            val chosen = List(2) { you.controls(creature(2, 5)) }
            you.controls(creature(7, 7))
            you.casts(spell(Effects.Pipeline {
                val picked = chooseAnyNumber(gather(creatures, player = Player.You))
                run(Effects.GainLife(DynamicAmounts.battlefield(Player.You).within(picked).sumPower()))
            }))
            resolveTop()
            choose(*chosen.toTypedArray())
            you.life shouldBe 24
        }
        fact("counting cards in another zone") {
            repeat(2) { you.hasInGraveyard(creature(1, 1)) }
            you.hasInGraveyard(artifact())
            count(Amount.AggregateZone(Player.You, Zone.GRAVEYARD, creatures)) shouldBe 2
            count(Amount.AggregateZone(Player.You, Zone.GRAVEYARD, aggregation = Aggregation.DISTINCT_TYPES)) shouldBe 2
        }
        fact("how many different ones there are") {
            fun mine(filter: Filter = anything) = DynamicAmounts.battlefield(Player.You, filter)
            you.controls(land("Basic Land — Forest"))
            you.controls(land("Land — Forest Island", name = "dual"))
            repeat(2) { you.controls(creature(2, 2, cost = "{G}{W}", name = "twin")).withCounters(CounterType.CHARGE, 1) }
            you.controls(creature(2, 5, cost = "{U}")).withCounters(CounterType.CHARGE, 1).withCounters(CounterType.SHIELD, 2)
            you.controls(planeswalker(3)); you.controls(permanent("Legendary Planeswalker — Jace") { startingLoyalty = 1 })
            count(DynamicAmounts.domain()) shouldBe 2
            count(DynamicAmounts.colorPairsAmongPermanents()) shouldBe 1
            count(Amount.AggregateBattlefield(Player.You, creatures, Aggregation.DISTINCT_COUNTER_TYPES)) shouldBe 2
            count(mine(creatures).totalCounters()) shouldBe 5
            count(mine(creatures).distinctValues(CardNumericProperty.POWER)) shouldBe 1
            count(mine(creatures).distinctValues(CardNumericProperty.TOUGHNESS)) shouldBe 2
            count(mine(creatures).distinctValues(CardNumericProperty.COLOR_COUNT)) shouldBe 2
            count(mine(creatures).largestSameNameGroup()) shouldBe 2
            count(DynamicAmounts.planeswalkerTypes()) shouldBe 1
        }
        fact("different mana costs and permanent types in a graveyard") {
            listOf(creature(1, 1, cost = "{1}{G}"), creature(1, 1, cost = "{G}{1}"), artifact("{2}"), spell(idle, "{2}"), land()).forEach { you.hasInGraveyard(it) }
            count(DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, Filter.Nonland).distinctManaCosts()) shouldBe 2
            count(Amount.AggregateZone(Player.You, Zone.GRAVEYARD, aggregation = Aggregation.DISTINCT_PERMANENT_TYPES)) shouldBe 3
        }
        rule("700.5", "devotion counts colored symbols, and a hybrid symbol once") {
            you.controls(creature(1, 1, cost = "{1}{G}{G}"))
            you.controls(creature(1, 1, cost = "{G/W}"))
            opponent.controls(creature(1, 1, cost = "{G}"))
            count(Amount.DevotionTo(listOf(Color.GREEN))) shouldBe 3
            count(Amount.DevotionTo(listOf(Color.GREEN, Color.WHITE))) shouldBe 3
            count(Amount.DevotionTo(listOf(Color.WHITE))) shouldBe 1
        }
        rule("700.8", "a party has at most one of each class, and a creature fills only one role") {
            you.controls(creature(1, 1, type = "Creature — Cleric Rogue"))
            count(Amount.PartySize()) shouldBe 1
            repeat(2) { you.controls(creature(1, 1, type = "Creature — Cleric")) }
            count(Amount.PartySize()) shouldBe 2
            opponent.controls(creature(1, 1, type = "Creature — Wizard"))
            you.controls(permanent("Kindred Artifact — Wizard"))
            count(Amount.PartySize()) shouldBe 2
            you.controls(creature(1, 1, type = "Creature — Wizard"))
            you.controls(creature(1, 1, type = "Creature — Warrior"))
            count(Amount.PartySize()) shouldBe 4
        }
        fact("a card's place in its graveyard") {
            val bottom = you.hasInGraveyard(creature(1, 1))
            val middle = you.hasInGraveyard(creature(1, 1))
            you.hasInGraveyard(artifact())
            count(Amount.GraveyardRelativeCount(EffectTarget.Self, above = true), middle) shouldBe 1
            count(Amount.GraveyardRelativeCount(EffectTarget.Self, above = false), middle) shouldBe 1
            count(Amount.GraveyardRelativeCount(EffectTarget.Self, above = true, filter = creatures), bottom) shouldBe 1
        }
        fact("besides the one that triggered it") {
            val (one, _) = List(2) { you.controls(land("Basic Land — Forest")) }
            count(Amount.AggregateBattlefield(Player.You, Filter.Land, excludeTriggeringEntity = true), knowing = about(one)) shouldBe 1
        }
    }

    section("One object") {
        fun Game.its(property: Its, obj: Obj) = count(Amount.EntityProperty(EffectTarget.Self, property), obj)
        fact("its printed and current characteristics") {
            val bear = you.controls(creature(2, 3, cost = "{1}{U}{U}{R}", type = "Creature — Elf Druid"))
                .withCounters(CounterType.PLUS_ONE_PLUS_ONE, 2)
            its(Its.Power, bear) shouldBe 4
            its(Its.Toughness, bear) shouldBe 5
            its(Its.BasePower, bear) shouldBe 2
            its(Its.BaseToughness, bear) shouldBe 3
            its(Its.ManaValue, bear) shouldBe 4
            its(Its.ColorCount, bear) shouldBe 2
            its(Its.SubtypeCount, bear) shouldBe 2
            its(Its.ColoredManaSymbolCount(listOf(Color.BLUE)), bear) shouldBe 2
            its(Its.CounterCount(CounterType.PLUS_ONE_PLUS_ONE), bear) shouldBe 2
            its(Its.CounterCount(null), bear.withCounters(CounterType.SHIELD, 1)) shouldBe 3
        }
        fact("all supertypes, types and subtypes on one object count, including noncreature subtypes") {
            val treasure = you.controls(creature(1, 1, type = "Legendary Artifact Creature — Treasure Dog"))
            its(Its.TypeLineCount, treasure) shouldBe 5
            its(Its.SubtypeCount, treasure) shouldBe 2
        }
        fact("its attachments") {
            val bear = you.controls(creature(1, 1))
            you.resolves(aura(), bear)
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.resolves(aura(), bear)
            its(Its.AttachmentCount(AttachmentKind.AURA, Player.You), bear) shouldBe 1
            its(Its.AttachmentCount(AttachmentKind.AURA, Player.Each), bear) shouldBe 2
            advanceTo(Step.PRECOMBAT_MAIN, you)
            you.activates(you.controls(equipment()), bear)
            resolve()
            its(Its.AttachmentCount(AttachmentKind.EQUIPMENT, Player.You), bear) shouldBe 1
            its(Its.AttachmentCount(AttachmentKind.ANY, Player.Each), bear) shouldBe 3
        }
        fact("its combat") {
            val brute = you.controls(creature(3, 9) { keywordAbility(KeywordAbility.bushido(2)) })
            val one = opponent.controls(creature(1, 2))
            val two = opponent.controls(creature(1, 1))
            attack(brute)
            block(one to brute, two to brute)
            its(Its.BlockerCount, brute) shouldBe 2
            its(Its.TimesAttackedThisTurn, brute) shouldBe 1
            its(Its.KeywordValue(Keyword.BUSHIDO), brute) shouldBe 2
            combatDamage()
            its(Its.DamageDealtThisTurn, brute) shouldBe 5 // bushido made it 5/11
        }
        fact("Curses on the enchanted player") {
            fun curse() = permanent("Enchantment — Aura Curse", cost = "{0}") {
                auraTarget = Targets.Player
                triggeredAbility {
                    trigger = Triggers.player(Player.EnchantedPlayer).beginningOf(Step.UPKEEP)
                    effect = Effects.DealDamage(DynamicAmounts.cursesAttachedToEnchantedPlayer(), EffectTarget.PlayerRef(Player.EnchantedPlayer))
                }
            }
            repeat(2) { you.resolves(curse(), opponent) }
            advanceTo(Step.PRECOMBAT_MAIN, opponent)
            opponent.life shouldBe 16
        }
        fact("the kinds of counters on it, and the creature types noted for it") {
            val journal = you.controls(artifact {
                triggeredAbility { trigger = Triggers.you.casts(creatures); effect = Effects.NoteCreatureType(amongTypesOf = EffectTarget.TriggeringEntity) }
            }).withCounters(CounterType.CHARGE, 3).withCounters(CounterType.SHIELD, 1)
            its(Its.CounterKindCount, journal) shouldBe 2
            its(Its.NotedCreatureTypeCount, journal) shouldBe 0
            for (type in listOf("Elf", "Orc", "Elf")) {
                you.resolves(creature(1, 1, type = "Creature — $type"))
                if (decision != null) { chooseOption(0); resolve() }
            }
            its(Its.NotedCreatureTypeCount, journal) shouldBe 2
        }
    }

    section("This turn and this game") {
        fact("spells cast") {
            you.resolves(spell(idle))
            you.resolves(creature(1, 1, name = "echo"))
            count(Amount.SpellsCastThisTurn()) shouldBe 2
            count(Amount.SpellsCastThisTurn(filter = creatures)) shouldBe 1
            count(Amount.SpellsCastThisGame(cardName = "echo")) shouldBe 1
            count(Amount.SpellsCastLastTurn()) shouldBe 0
            advanceToNextTurn()
            count(Amount.SpellsCastThisTurn()) shouldBe 0
            count(Amount.SpellsCastLastTurn()) shouldBe 2
            count(Amount.SpellsCastThisGame()) shouldBe 2
        }
        fact("permanents entered, died and were sacrificed") {
            val elf = you.resolves(creature(1, 1, type = "Creature — Elf"))
            count(Amount.PermanentsEnteredUnderControlThisTurn(Player.You, creatures)) shouldBe 1
            count(Amount.SubtypeEnteredUnderControlThisTurn(Player.You, setOf(Subtype.ELF))) shouldBe 1
            you.resolves(spell(Effects.SacrificeOwn(creatures)))
            elf.inGraveyard shouldBe true
            count(Amount.PermanentsSacrificedThisTurn()) shouldBe 1
            count(Amount.CreaturesDiedThisTurnMatching(creatures)) shouldBe 1
            count(Amount.TurnTracking(Player.You, TurnTracker.CREATURES_DIED)) shouldBe 1
            count(Amount.CardTypeEnteredUnderControlLastTurn(Player.You, CardType.CREATURE)) shouldBe 0
            advanceToNextTurn()
            count(Amount.CardTypeEnteredUnderControlLastTurn(Player.You, CardType.CREATURE)) shouldBe 1
        }
        fact("sources that dealt damage") {
            attack(you.controls(creature(1, 1)), you.controls(creature(1, 1)))
            combatDamage()
            count(Amount.DamageSourcesThisTurn(), by = opponent) shouldBe 2
            count(Amount.DamageSourcesThisTurn(combatOnly = true)) shouldBe 0
        }
        fact("whether the creature asking dealt the damage, even once it has died") {
            for (dies in listOf(false, true)) {
                val hits = Amount.DamageSourcesThisTurn(Player.EachOpponent, Filter.Any.sourceItself() or Filter.Any.withSubtype("Dragon"), combatOnly = true)
                val asking = you.controls(creature(1, 1) {
                    triggeredAbility { trigger = Triggers.you.beginningOf(Step.POSTCOMBAT_MAIN); effect = Effects.GainLife(hits) }
                })
                attack(asking, you.controls(creature(1, 1, type = "Creature — Dragon")), you.controls(creature(1, 1)))
                combatDamage()
                val before = you.life
                if (dies) you.does(asking) { Effects.Destroy(it) }
                resolve()
                you.life - before shouldBe 2
                if (!dies) { you.does(asking) { Effects.Destroy(it) }; advanceTo(Step.PRECOMBAT_MAIN, opponent); advanceTo(Step.PRECOMBAT_MAIN, you) }
            }
        }
        fact("extra turns and cycled cards") {
            you.resolves(spell(Effects.TakeExtraTurn()))
            count(Amount.ExtraTurnsBegunThisGame()) shouldBe 0
            val cycler = you.holds(creature(1, 1) { keywordAbility(KeywordAbility.cycling("{1}")) })
            you.takes("{1}") { CycleCard(it, cycler.id, PaymentStrategy.FromPool) }
            count(Amount.CardsCycledThisGame()) shouldBe 1
            resolve()
            advanceTo(Step.UPKEEP, you)
            count(Amount.ExtraTurnsBegunThisGame()) shouldBe 1
        }
        fact("spells cast this turn, by type, before this one, or besides this one") {
            val history = { amount: Amount, obj: Obj -> count(amount, source = obj, knowing = about(obj)) }
            you.resolves(artifact())
            you.resolves(instant { effect = gainLife() })
            val third = you.casts(instant { effect = gainLife() })
            history(DynamicAmounts.spellsCastThisTurn(countDistinctCardTypes = true), third) shouldBe 2
            history(DynamicAmounts.spellsCastThisTurn(beforeTriggeringSpell = true), third) shouldBe 2
            history(DynamicAmounts.spellsCastThisTurn(filter = Filter.Instant, excludeSelf = true), third) shouldBe 1
        }
        fact("casts by every player before the triggering spell exclude later responses") {
            you.resolves(instant { effect = gainLife() })
            val second = opponent.casts(instant { effect = gainLife() })
            you.casts(instant { effect = gainLife() })
            count(DynamicAmounts.spellsCastThisTurn(
                player = Player.Each, filter = Filter.Instant, beforeTriggeringSpell = true
            ), knowing = about(second)) shouldBe 1
        }
        fact("what else entered, this turn or last") {
            val elf = creature(1, 1, type = "Creature — Elf")
            val first = you.resolves(elf)
            val others = DynamicAmounts.permanentsEnteredUnderControlThisTurn(Filter.Creature, excludeSource = true)
            count(others, source = first) shouldBe 0
            you.resolves(elf)
            count(others, source = first) shouldBe 1
            count(DynamicAmounts.subtypeEnteredUnderControlThisTurn(Subtype.ELF, excludeSource = true), source = first) shouldBe 1
            count(DynamicAmounts.subtypeEnteredUnderControlThisTurn(Subtype.ELF, excludeTriggeringEntity = true), knowing = about(first)) shouldBe 1
            advanceToNextTurn()
            count(DynamicAmounts.cardTypeEnteredUnderControlLastTurn(CardType.CREATURE, excludeSource = true), source = first) shouldBe 1
        }
        fact("card types among permanents sacrificed") {
            listOf(creature(1, 1, type = "Artifact Creature — Golem"), creature(1, 1), artifact()).forEach { you.controls(it) }
            you.does(Effects.Pipeline { sacrifice(gather(Filter.Permanent)) })
            count(DynamicAmounts.permanentsSacrificedThisTurn()) shouldBe 3
            count(DynamicAmounts.permanentsSacrificedThisTurn(countDistinctCardTypes = true)) shouldBe 2
        }
    }

    section("The mana spent on a spell") {
        fact("how much, of which colors, and where from") {
            whenCast(Amount.TotalManaSpent, "{X}{R}", "{X}{R}", x = 2) shouldBe 3
            whenCast(Amount.DistinctColorsManaSpent(), "{3}", "{W}{U}{U}") shouldBe 2
            whenCast(Amount.ManaOfColorSpent(Color.BLUE), "{3}", "{W}{U}{U}") shouldBe 2
        }
        fact("which colors paid for {X}, when only some may") {
            you.casts(instant("{X}{G}") {
                xManaRestriction = setOf(Color.RED, Color.BLACK)
                effect = Effects.GainLife(Amount.ManaSpentOnX(Color.RED))
            }, x = 3, paying = "{R}{R}{B}{G}")
            resolve()
            you.life shouldBe 22
        }
        fact("a number frozen as the spell was cast") {
            val army = List(2) { you.controls(creature(1, 1)) }
            val card = instant {
                captureAtCast("army", Amount.AggregateBattlefield(Player.You, creatures))
                effect = Effects.GainLife(Amount.CapturedAtCast("army"))
            }
            you.casts(card)
            opponent.casts(destroySpell, army[0])
            resolve()
            you.life shouldBe 22
        }
        fact("permanents sacrificed by the effect") {
            repeat(2) { you.controls(creature(3, 3)) }
            you.resolves(spell(Effects.Composite(listOf(
                Effects.SacrificeOwn(creatures, 2), Effects.GainLife(Amount.PermanentsSacrificedThisWay)))))
            you.life shouldBe 22
            repeat(2) { you.controls(creature(3, 3)) }
            you.resolves(spell(Effects.Composite(listOf(
                Effects.SacrificeOwn(creatures, 2), Effects.GainLife(Amount.TotalPowerSacrificedThisWay)))))
            you.life shouldBe 28
        }
        fact("the greatest power among creatures sacrificed by the effect") {
            you.controls(creature(3, 3)); you.controls(creature(2, 2))
            you.does(Effects.SacrificeOwn(creatures, 2) then Effects.GainLife(DynamicAmounts.greatestPowerSacrificedThisWay()))
            you.life shouldBe 23
        }
    }

    section("Cards gathered by the effect") {
        fact("counted, summed and compared") {
            val cheap = you.hasInGraveyard(creature(1, 1, cost = "{1}", name = "twin"))
            val twin = you.hasInGraveyard(creature(1, 1, cost = "{1}", name = "twin"))
            val dear = you.hasInGraveyard(artifact("{4}"))
            val pile: Knowing = {
                copy(pipeline = PipelineState(storedCollections = mapOf(
                    "pile" to listOf(cheap.id, twin.id, dear.id), "more" to listOf(dear.id), "players" to listOf(you.id, you.id),
                )))
            }
            count(Amount.SumOfCollection("pile"), knowing = pile) shouldBe 6
            count(Amount.StoredCardManaValue("more"), knowing = pile) shouldBe 4
            count(Amount.DistinctNamesInCollections(listOf("pile")), knowing = pile) shouldBe 2
            count(Amount.DistinctCardTypesInCollections(listOf("pile")), knowing = pile) shouldBe 2
            count(Amount.DistinctEntitiesInCollections(listOf("pile", "more")), knowing = pile) shouldBe 3
            count(Amount.TallyInCollection("players"), knowing = pile) shouldBe 2
        }
        fact("their power and toughness, as they are now") {
            you.controls(creature(1, 2)).withCounters(CounterType.PLUS_ONE_PLUS_ONE, 1)
            you.controls(creature(2, 4))
            you.does(Effects.Pipeline {
                val pile = gather(Filter.Creature)
                run(Effects.GainLife(DynamicAmounts.powerSumOf(pile) * 10 + DynamicAmounts.toughnessSumOf(pile)))
            })
            you.life shouldBe 20 + 47
        }
    }
})
