package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.core.*
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.events.SpellCastPredicate
import com.wingedsheep.sdk.scripting.events.AttackPredicate
import com.wingedsheep.sdk.scripting.values.CardNumericProperty
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.*
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/** Unfinity ability stickers use the same DSL as card text. The synthetic names scope ability
 * IDs only. These scripts are not registered, printed, or available as cards. */
object StickerAbilities {
    fun get(sheet: Int, slot: Int): CardDefinition = abilities.getValue(sheet * 10 + slot - 6)

    private val abilities by lazy {
        mapOf(
            10 to card("SUNF 1 1") {
                keywords(Keyword.HASTE)
            },
            11 to card("SUNF 1 2") {
                staticAbility { ability = MayCastSelfFromZones(listOf(Zone.GRAVEYARD), additionalCost = Costs.additional.PayLife(2)) }
            },
            20 to card("SUNF 2 1") {
                keywords(Keyword.DEATHTOUCH)
            },
            21 to card("SUNF 2 2") {
                triggeredAbility {
                    trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                    effect = Effects.CreateToken(count = DynamicAmounts.triggerDamageAmount(), power = 1, toughness = 1, colors = setOf(Color.GREEN), creatureTypes = setOf("Squirrel"))
                }
            },
            30 to card("SUNF 3 1") {
                keywords(Keyword.MENACE)
            },
            31 to card("SUNF 3 2") {
                keywords(Keyword.PERSIST)
            },
            40 to card("SUNF 4 1") {
                triggeredAbility {
                    trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(setOf(AttackPredicate.Alone))
                    effect = Effects.ModifyStats(1, 1, EffectTarget.TriggeringEntity)
                }
                triggeredAbility {
                    trigger = Triggers.a(GameObjectFilter.Creature.youControl()).attacks(setOf(AttackPredicate.Alone))
                    effect = Effects.ModifyStats(1, 1, EffectTarget.TriggeringEntity)
                }
            },
            41 to card("SUNF 4 2") {
                keywords(Keyword.SHADOW)
            },
            50 to card("SUNF 5 1") {
                triggeredAbility {
                    trigger = Triggers.you.casts()
                    val amount = DynamicAmounts.propertyOf(EffectTarget.TriggeringEntity, EntityNumericProperty.GenericManaSymbols)
                    effect = Effects.ModifyStats(amount, amount, EffectTarget.Self)
                }
            },
            51 to card("SUNF 5 2") {
                keywords(Keyword.HEXPROOF)
            },
            60 to card("SUNF 6 1") {
                keywords(Keyword.FIRST_STRIKE)
            },
            61 to card("SUNF 6 2") {
                triggeredAbility {
                    trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                    effect = Effects.DrawCards(DynamicAmounts.triggerDamageAmount())
                }
            },
            70 to card("SUNF 7 1") {
                activatedAbility {
                    cost = Costs.SacrificeSelf
                    effect = Effects.DrawCards(2)
                }
            },
            71 to card("SUNF 7 2") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Effects.Proliferate()
                }
            },
            80 to card("SUNF 8 1") {
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.AddColorlessMana(2, ManaRestriction.NoncreatureSpellsOnly)
                    manaAbility = true
                    timing = TimingRule.ManaAbility
                }
            },
            81 to card("SUNF 8 2") {
                keywords(Keyword.INFECT)
            },
            90 to card("SUNF 9 1") {
                staticAbility { ability = GrantKeyword("BUSHIDO_2", Filters.Self) }
            },
            91 to card("SUNF 9 2") {
                keywords(Keyword.DOUBLE_STRIKE)
            },
            100 to card("SUNF 10 1") {
                keywords(Keyword.VIGILANCE)
            },
            101 to card("SUNF 10 2") {
                activatedAbility {
                    cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
                    effect = Effects.Tap(target(TargetFilter.Creature))
                }
            },
            110 to card("SUNF 11 1") {
                keywords(Keyword.LIFELINK)
            },
            111 to card("SUNF 11 2") {
                staticAbility { ability = MustBeBlocked() }
                triggeredAbility {
                    trigger = Triggers.self.becomesBlocked()
                    effect = Effects.ModifyStats(DynamicAmounts.numberOfBlockers(), DynamicAmounts.numberOfBlockers(), EffectTarget.Self)
                }
            },
            120 to card("SUNF 12 1") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Effects.GainLife(2)
                }
            },
            121 to card("SUNF 12 2") {
                keywords(Keyword.VIGILANCE, Keyword.REACH)
            },
            130 to card("SUNF 13 1") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Patterns.Mechanic.bolster(1)
                }
            },
            131 to card("SUNF 13 2") {
                keywords(Keyword.INDESTRUCTIBLE)
            },
            140 to card("SUNF 14 1") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Effects.Scry(1)
                }
            },
            141 to card("SUNF 14 2") {
                triggeredAbility {
                    trigger = Triggers.self.leaves()
                    optional = true
                    effect = Effects.Destroy(target(TargetFilter.ArtifactOrEnchantment))
                }
            },
            150 to card("SUNF 15 1") {
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.GrantKeyword(Keyword.HASTE, target(TargetFilter.Creature))
                }
            },
            151 to card("SUNF 15 2") {
                keywords(Keyword.DEATHTOUCH, Keyword.LIFELINK)
            },
            160 to card("SUNF 16 1") {
                triggeredAbility {
                    trigger = Triggers.self.dies()
                    optional = true
                    effect = Effects.ReturnToHand(target(TargetFilter.Creature))
                }
            },
            161 to card("SUNF 16 2") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Effects.ForEachInGroup(Filters.AllControlledCreatures, Effects.ModifyStats(1, 1, EffectTarget.IterationEntity))
                }
            },
            170 to card("SUNF 17 1") {
                mentor()
            },
            171 to card("SUNF 17 2") {
                triggeredAbility {
                    trigger = Triggers.self.leaves()
                    optional = true
                    effect = Effects.Destroy(target(TargetFilter(GameObjectFilter.Creature.powerAtLeast(4))))
                }
            },
            180 to card("SUNF 18 1") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Effects.AddCounters(CounterType.TICKET, 1, EffectTarget.Controller)
                }
            },
            181 to card("SUNF 18 2") {
                keywords(Keyword.UNDYING)
            },
            190 to card("SUNF 19 1") {
                triggeredAbility {
                    trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                    val creature = target(TargetFilter.CreatureYouControl)
                    effect = Effects.Move(creature, Zone.EXILE) then Effects.Move(creature, Zone.BATTLEFIELD)
                }
            },
            191 to card("SUNF 19 2") {
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.Untap(target(TargetFilter(GameObjectFilter.Permanent, excludeSelf = true)))
                }
            },
            200 to card("SUNF 20 1") {
                keywords(Keyword.TRAMPLE)
            },
            201 to card("SUNF 20 2") {
                activatedAbility {
                    cost = Costs.Mana("{3}")
                    effect = Effects.Monstrosity(3)
                }
            },
            210 to card("SUNF 21 1") {
                activatedAbility {
                    cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
                    timing = TimingRule.SorcerySpeed
                }
            },
            211 to card("SUNF 21 2") {
                triggeredAbility {
                    trigger = Triggers.self.dies()
                    effect = Effects.AddCounters(CounterType.TICKET, 7, EffectTarget.Controller)
                }
            },
            220 to card("SUNF 22 1") {
                triggeredAbility {
                    trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
                    effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
                }
                triggeredAbility {
                    trigger = Triggers.you.casts(GameObjectFilter.Noncreature)
                    effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
                }
            },
            221 to card("SUNF 22 2") {
                activatedAbility {
                    cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
                    effect = Effects.DealDamage(2, target(Targets.Any))
                }
            },
            230 to card("SUNF 23 1") {
                staticAbility { ability = GrantKeyword("AFFLICT_2", Filters.Self) }
            },
            231 to card("SUNF 23 2") {
                keywords(Keyword.FLYING)
            },
            240 to card("SUNF 24 1") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Effects.Untap(target(TargetFilter.Permanent))
                }
            },
            241 to card("SUNF 24 2") {
                triggeredAbility {
                    trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
                    effect = Effects.ForEachInGroup(Filters.AllControlledCreatures, Effects.ModifyStats(1, 1, EffectTarget.IterationEntity))
                }
            },
            250 to card("SUNF 25 1") {
                triggeredAbility {
                    trigger = Triggers.self.leaves()
                    effect = Effects.CreateFood(2)
                }
            },
            251 to card("SUNF 25 2") {
                triggeredAbility {
                    trigger = Triggers.self.dies()
                    effect = Effects.Destroy(target(TargetFilter.NonlandPermanent))
                }
            },
            260 to card("SUNF 26 1") {
                activatedAbility {
                    cost = Costs.Mana("{1}")
                    effect = Effects.GrantKeyword(Keyword.CHANGELING, target(TargetFilter.Creature))
                }
            },
            261 to card("SUNF 26 2") {
                triggeredAbility {
                    trigger = Triggers.you.castsOrCopies(GameObjectFilter.InstantOrSorcery)
                    effect = Effects.DrawCards(1)
                }
            },
            270 to card("SUNF 27 1") {
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.GrantStaticAbility(RollAdditionalDice(nextRollChosenByGrantor = true), target(Targets.Player), gainsAbility = false)
                }
            },
            271 to card("SUNF 27 2") {
                staticAbility { ability = GrantProtectionFromToGroup(ProtectionScope.ManaValueParity(Parity.ODD), Filters.Self) }
            },
            280 to card("SUNF 28 1") {
                triggeredAbility {
                    trigger = Triggers.self.leaves()
                    effect = Effects.DrawCards(1)
                }
            },
            281 to card("SUNF 28 2") {
                triggeredAbility {
                    trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
                    effect = Effects.BecomeCreature(power = 13, toughness = 13, creatureTypes = setOf("Eldrazi"))
                }
            },
            290 to card("SUNF 29 1") {
                keywords(Keyword.SKULK)
            },
            291 to card("SUNF 29 2") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.attacking(), excludeSelf = true), Effects.ModifyStats(1, 0, EffectTarget.IterationEntity))
                }
            },
            300 to card("SUNF 30 1") {
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.DrawCards(1) then Effects.Discard(1)
                }
            },
            301 to card("SUNF 30 2") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Effects.GainLife(3) then Effects.DrawCards(1)
                }
            },
            310 to card("SUNF 31 1") {
                activatedAbility {
                    cost = Costs.Mana("{1}")
                    effect = Effects.CantBlock(target = target(TargetFilter.Creature), attacker = EffectTarget.Self)
                }
            },
            311 to card("SUNF 31 2") {
                triggeredAbility {
                    trigger = Triggers.anyPlayer.beginningOf(Step.END)
                    interveningIf = Conditions.All(Conditions.CreatureDiedThisTurn, Conditions.SourceMatches(GameObjectFilter.Creature))
                    effect = Effects.AddCounters(CounterType.MINUS_ONE_MINUS_ONE, 1, EffectTarget.Self) then Effects.DrawCards(1)
                }
            },
            320 to card("SUNF 32 1") {
                activatedAbility {
                    cost = Costs.Mana("{2}")
                    effect = Effects.ModifyStats(2, 0, EffectTarget.Self)
                }
            },
            321 to card("SUNF 32 2") {
                triggeredAbility {
                    trigger = Triggers.a(GameObjectFilter.Creature.youControl()).enters()
                    effect = Effects.DealDamage(2, target(Targets.Player))
                }
            },
            330 to card("SUNF 33 1") {
                activatedAbility {
                    cost = Costs.Mana("{1}")
                    effect = Effects.ModifyStats(1, -1, EffectTarget.Self)
                }
            },
            331 to card("SUNF 33 2") {
                triggeredAbility {
                    trigger = Triggers.self.dies()
                    optional = true
                    effect = Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, DynamicAmounts.sourcePower(), target(TargetFilter.Creature))
                }
            },
            340 to card("SUNF 34 1") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Effects.CreateTreasure()
                }
            },
            341 to card("SUNF 34 2") {
                activatedAbility {
                    cost = Costs.Mana("{3}")
                    effect = Effects.GrantKeyword(Keyword.FLYING, target(TargetFilter.Creature))
                }
            },
            350 to card("SUNF 35 1") {
                triggeredAbility {
                    trigger = Triggers.self.leaves()
                    effect = Effects.Discard(1, target(Targets.Player))
                }
            },
            351 to card("SUNF 35 2") {
                triggeredAbility {
                    trigger = Triggers.self.leaves()
                    effect = Effects.CreateToken(power = 1, toughness = 1, colors = setOf(Color.WHITE), creatureTypes = setOf("Clown", "Robot"), count = 5, artifactToken = true)
                }
            },
            360 to card("SUNF 36 1") {
                triggeredAbility {
                    trigger = Triggers.self.dies()
                    effect = Effects.ReturnToHand(target(TargetFilter((GameObjectFilter.Noncreature and GameObjectFilter.Nonland).ownedByYou(), zone = Zone.GRAVEYARD)))
                }
            },
            361 to card("SUNF 36 2") {
                triggeredAbility {
                    trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                    effect = Patterns.Library.mill(DynamicAmounts.triggerDamageAmount() * 2, EffectTarget.PlayerRef(Player.TriggeringPlayer))
                }
            },
            370 to card("SUNF 37 1") {
                staticAbility { ability = GrantWard(WardCost.Mana("{2}"), Filters.Self) }
            },
            371 to card("SUNF 37 2") {
                keywords(Keyword.PROVOKE)
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    optional = true
                    effect = Effects.Provoke(target(TargetFilter(GameObjectFilter.Creature.defendingPlayerControls())))
                }
            },
            380 to card("SUNF 38 1") {
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.AddAnyColorMana()
                    manaAbility = true
                    timing = TimingRule.ManaAbility
                }
            },
            381 to card("SUNF 38 2") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    interveningIf = Conditions.SourceMatches(GameObjectFilter.Any.notSubtype(Subtype("Brushwagg")))
                    effect = Effects.ModifyStats(DynamicAmounts.propertyOf(EffectTarget.Self, EntityNumericProperty.TypeLineCount), DynamicAmounts.fixed(0), EffectTarget.Self)
                }
            },
            390 to card("SUNF 39 1") {
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.GainLife(1)
                }
            },
            391 to card("SUNF 39 2") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    val creatures = GameObjectFilter.Creature.opponentControls()
                    val power = creatures.compareNumericProperty(CardNumericProperty.POWER, ComparisonOperator.EQ, DynamicAmounts.sourcePower())
                    val toughness = creatures.compareNumericProperty(CardNumericProperty.TOUGHNESS, ComparisonOperator.EQ, DynamicAmounts.sourceToughness())
                    effect = Effects.ForEachInGroup(GroupFilter(power or toughness), Effects.Tap(EffectTarget.IterationEntity))
                }
            },
            400 to card("SUNF 40 1") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
                }
            },
            401 to card("SUNF 40 2") {
                staticAbility { ability = ConditionalStaticAbility(GrantProtectionFromToGroup(ProtectionScope.NoncreaturePermanents, Filters.Self), Conditions.YouControlAtLeast(3, GameObjectFilter.Artifact)) }
            },
            410 to card("SUNF 41 1") {
                activatedAbility {
                    cost = Costs.Mana("{5}")
                    effect = Effects.ForEachInGroup(Filters.AllControlledCreatures, Effects.ModifyStats(1, 1, EffectTarget.IterationEntity))
                }
            },
            411 to card("SUNF 41 2") {
                staticAbility { ability = GrantProtectionFromToGroup(ProtectionScope.MultipleCreatureTypes, Filters.Self) }
            },
            420 to card("SUNF 42 1") {
                triggeredAbility {
                    trigger = Triggers.you.casts(requires = setOf(SpellCastPredicate.TargetsSource))
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self)
                }
            },
            421 to card("SUNF 42 2") {
                staticAbility { ability = GrantProtectionFromToGroup(ProtectionScope.ManaValueParity(Parity.EVEN), Filters.Self) }
            },
            430 to card("SUNF 43 1") {
                staticAbility { ability = ConditionalStaticAbility(ModifyStats(3, 3, Filters.Self), Conditions.EmptyHand) }
            },
            431 to card("SUNF 43 2") {
                activatedAbility {
                    cost = Costs.Composite(Costs.Mana("{2}"), Costs.SacrificeSelf)
                    val creatures = targets(TargetFilter.Creature, optional = true, dynamicMaxCount = DynamicAmounts.sourcePower())
                    effect = Effects.DividedDamage(minTargets = 0, dynamicTotal = DynamicAmounts.sourcePower(), among = creatures)
                }
            },
            440 to card("SUNF 44 1") {
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.Exile(target(TargetFilter.CardInGraveyard))
                }
            },
            441 to card("SUNF 44 2") {
                staticAbility { ability = ConditionalStaticAbility(ModifyStats(4, 0, Filters.Self), Conditions.CardsInGraveyardAtLeast(7)) }
                staticAbility { ability = ConditionalStaticAbility(GrantKeyword(Keyword.TRAMPLE, Filters.Self), Conditions.CardsInGraveyardAtLeast(7)) }
            },
            450 to card("SUNF 45 1") {
                activatedAbility {
                    cost = Costs.Tap
                    effect = Effects.AddColorlessMana(2, ManaRestriction.CreatureSpellsOnly)
                    manaAbility = true
                    timing = TimingRule.ManaAbility
                }
            },
            451 to card("SUNF 45 2") {
                triggeredAbility {
                    trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
                    val artifact = target(TargetFilter((GameObjectFilter.Artifact and GameObjectFilter.Noncreature).youControl()))
                    effect = Effects.BecomeCreature(artifact, 4, 4, setOf(Keyword.FLYING))
                }
            },
            460 to card("SUNF 46 1") {
                activatedAbility {
                    cost = Costs.ExileSelf
                    target(TargetFilter((GameObjectFilter.Nonland).ownedByYou(), zone = Zone.GRAVEYARD))
                    effect = Effects.Pipeline {
                        val chosen = gather(CardSource.ChosenTargets)
                        run(Effects.GrantMayPlayFromExile(from = chosen, expiry = MayPlayExpiry.EndOfTurn, nonLandOnly = true))
                    }
                }
            },
            461 to card("SUNF 46 2") {
                triggeredAbility {
                    trigger = Triggers.a(GameObjectFilter.Creature.youControl()).dies()
                    effect = Effects.LoseLife(1, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(1)
                }
            },
            470 to card("SUNF 47 1") {
                activatedAbility {
                    cost = Costs.Mana("{1}")
                    effect = Effects.SwitchPowerToughness(EffectTarget.Self)
                }
            },
            471 to card("SUNF 47 2") {
                triggeredAbility {
                    trigger = Triggers.self.attacks()
                    effect = Effects.ModifyStats(5, 5, EffectTarget.Self)
                }
            },
            480 to card("SUNF 48 1") {
                triggeredAbility {
                    trigger = Triggers.a(GameObjectFilter.Land.youControl()).enters()
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
                }
            },
            481 to card("SUNF 48 2") {
                triggeredAbility {
                    trigger = Triggers.self.becomesBlocked(by = GameObjectFilter.Creature)
                    effect = Effects.ModifyStats(-4, -4, EffectTarget.TriggeringEntity)
                }
            },
        )
    }
}
