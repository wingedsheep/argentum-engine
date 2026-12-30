package com.wingedsheep.sdk.dsl

import com.wingedsheep.sdk.scripting.ReplacementRiderTiming
import com.wingedsheep.sdk.scripting.effects.LifeLossOrigin
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.scripting.effects.CopyRecipient
import com.wingedsheep.sdk.scripting.effects.ChainCopyEffect
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.core.BendType
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Speed
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.*
import com.wingedsheep.sdk.scripting.effects.SwitchPowerToughnessEffect
import com.wingedsheep.sdk.scripting.effects.AddManaOfChoiceEffect
import com.wingedsheep.sdk.scripting.effects.AddColorlessManaEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicManaEffect
import com.wingedsheep.sdk.scripting.values.LandControllerScope
import com.wingedsheep.sdk.scripting.values.ManaColorSet
import com.wingedsheep.sdk.scripting.effects.AddOneManaOfEachColorAmongEffect
import com.wingedsheep.sdk.scripting.effects.ManaColorSource
import com.wingedsheep.sdk.scripting.effects.ManaExpiry
import com.wingedsheep.sdk.scripting.effects.ManaRestriction
import com.wingedsheep.sdk.scripting.effects.ManaSpellRider
import com.wingedsheep.sdk.scripting.effects.AddCardTypeEffect
import com.wingedsheep.sdk.scripting.effects.CantBeRegeneratedEffect
import com.wingedsheep.sdk.scripting.effects.OpenLifeBidEffect
import com.wingedsheep.sdk.scripting.effects.AddCountersEffect
import com.wingedsheep.sdk.scripting.effects.AddCountersUpToEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicCountersEffect
import com.wingedsheep.sdk.scripting.effects.PutSameCountersEffect
import com.wingedsheep.sdk.scripting.effects.AddSubtypeEffect
import com.wingedsheep.sdk.scripting.effects.SetLandTypeEffect
import com.wingedsheep.sdk.scripting.effects.AddCountersToCollectionEffect
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.sdk.scripting.effects.AnimateLandEffect
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.PayManaCostEffect
import com.wingedsheep.sdk.scripting.effects.ExploreEffect
import com.wingedsheep.sdk.scripting.effects.BecomeCreatureEffect
import com.wingedsheep.sdk.scripting.effects.BecomePreparedEffect
import com.wingedsheep.sdk.scripting.effects.UnprepareEffect
import com.wingedsheep.sdk.scripting.effects.BecomeSaddledEffect
import com.wingedsheep.sdk.scripting.effects.AllowLoyaltyActivationsThisTurnEffect
import com.wingedsheep.sdk.scripting.effects.BecomeMonstrousEffect
import com.wingedsheep.sdk.scripting.effects.BecomeRenownedEffect
import com.wingedsheep.sdk.scripting.effects.BecomeSolvedEffect
import com.wingedsheep.sdk.scripting.effects.EachPermanentBecomesCopyOfTargetEffect
import com.wingedsheep.sdk.scripting.effects.SetBaseStatsEffect

import com.wingedsheep.sdk.scripting.effects.ChooseColorThenEffect
import com.wingedsheep.sdk.scripting.effects.ChooseNumberThenEffect
import com.wingedsheep.sdk.scripting.effects.GrantHexproofFromChosenColorEffect
import com.wingedsheep.sdk.scripting.effects.GrantProtectionFromChosenColorEffect
import com.wingedsheep.sdk.scripting.effects.GrantProtectionFromChosenCardTypeEffect
import com.wingedsheep.sdk.scripting.effects.GrantPlayerProtectionEffect
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.sdk.scripting.effects.ForEachColorOfEffect
import com.wingedsheep.sdk.scripting.effects.GrantCantBeBlockedByChosenColorEffect
import com.wingedsheep.sdk.scripting.effects.GrantCantBeBlockedExceptByEffect
import com.wingedsheep.sdk.scripting.effects.GrantEmbalmEffect
import com.wingedsheep.sdk.scripting.effects.GrantFlashbackEffect
import com.wingedsheep.sdk.scripting.effects.GrantEscapeEffect
import com.wingedsheep.sdk.scripting.effects.GrantHarmonizeEffect
import com.wingedsheep.sdk.scripting.effects.CantAttackGroupEffect
import com.wingedsheep.sdk.scripting.effects.AttacksWithoutTappingGroupEffect
import com.wingedsheep.sdk.scripting.effects.CantAttackEffect
import com.wingedsheep.sdk.scripting.effects.CantBlockEffect
import com.wingedsheep.sdk.scripting.effects.GoadEffect
import com.wingedsheep.sdk.scripting.effects.MarkMustAttackEffect
import com.wingedsheep.sdk.scripting.effects.MustAttackWindow
import com.wingedsheep.sdk.scripting.effects.MustAttackGroupEffect
import com.wingedsheep.sdk.scripting.MustAttackDefender
import com.wingedsheep.sdk.scripting.effects.MarkMustBlockEffect
import com.wingedsheep.sdk.scripting.effects.RemoveSuspectedEffect
import com.wingedsheep.sdk.scripting.effects.SuspectEffect
import com.wingedsheep.sdk.scripting.effects.CantBlockGroupEffect
import com.wingedsheep.sdk.scripting.effects.MustBlockGroupEffect
import com.wingedsheep.sdk.scripting.effects.CantBeBlockedGroupEffect
import com.wingedsheep.sdk.scripting.effects.CantActivateLoyaltyAbilitiesEffect
import com.wingedsheep.sdk.scripting.effects.CantCastSpellsEffect
import com.wingedsheep.sdk.scripting.effects.CantSearchLibrariesEffect
import com.wingedsheep.sdk.scripting.effects.BlockerCountLimitThisCombatEffect
import com.wingedsheep.sdk.scripting.effects.CantCastSpellsFromNonHandZonesEffect
import com.wingedsheep.sdk.scripting.effects.CantPlayCardsFromHandEffect
import com.wingedsheep.sdk.scripting.effects.PreventLandPlaysThisTurnEffect
import com.wingedsheep.sdk.scripting.conditions.CollectionContainsMatch
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.EmitBendEventEffect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.ForEachInGroupEffect
import com.wingedsheep.sdk.scripting.effects.ForEachPlayerEffect
import com.wingedsheep.sdk.scripting.effects.CopyCardIntoCollectionEffect
import com.wingedsheep.sdk.scripting.effects.CopyCollectionIntoCollectionEffect
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.PlayFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.CastAnyNumberFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.AnyPlayerMayPayEffect
import com.wingedsheep.sdk.scripting.costs.PayCost
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.ChoiceLabels
import com.wingedsheep.sdk.scripting.effects.DynamicHint
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.effects.GrantDamageBonusEffect
import com.wingedsheep.sdk.scripting.effects.DamageCantBePreventedThisTurnEffect
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.DividedDamageEffect
import com.wingedsheep.sdk.scripting.effects.DrawCardsEffect
import com.wingedsheep.sdk.scripting.effects.EachPlayerReturnsPermanentToHandEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.GrantMayPlayFromExileEffect
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry
import com.wingedsheep.sdk.scripting.effects.MakePlottedEffect
import com.wingedsheep.sdk.scripting.effects.GrantPlayWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.GrantPlayWithAdditionalCostEffect
import com.wingedsheep.sdk.scripting.effects.GrantFreeCastTargetFromExileEffect
import com.wingedsheep.sdk.scripting.effects.FightEffect
import com.wingedsheep.sdk.scripting.effects.ForceSacrificeEffect
import com.wingedsheep.sdk.scripting.effects.SacrificeTargetEffect
import com.wingedsheep.sdk.scripting.effects.ExchangeControlEffect
import com.wingedsheep.sdk.scripting.effects.ExchangeTextBoxesEffect
import com.wingedsheep.sdk.scripting.effects.ChangeOwnershipEffect
import com.wingedsheep.sdk.scripting.effects.CreatureStat
import com.wingedsheep.sdk.scripting.effects.ExchangeLifeAndStatEffect
import com.wingedsheep.sdk.scripting.effects.GainControlByRankEffect
import com.wingedsheep.sdk.scripting.effects.PlayerRankDirection
import com.wingedsheep.sdk.scripting.effects.PlayerRankMetric
import com.wingedsheep.sdk.scripting.effects.RankTieBreak
import com.wingedsheep.sdk.scripting.effects.ForagedEffect
import com.wingedsheep.sdk.scripting.effects.GrantSpellKeywordEffect
import com.wingedsheep.sdk.scripting.effects.GrantFlashToSpellsEffect
import com.wingedsheep.sdk.scripting.effects.GrantSpellsCantBeCounteredEffect
import com.wingedsheep.sdk.scripting.effects.GainControlEffect
import com.wingedsheep.sdk.scripting.effects.GainLifeEffect
import com.wingedsheep.sdk.scripting.effects.GrantExileOnLeaveEffect
import com.wingedsheep.sdk.scripting.effects.GrantEvasionKeywordEffect
import com.wingedsheep.sdk.scripting.effects.GrantKeywordEffect
import com.wingedsheep.sdk.scripting.effects.GrantReplacementEffectEffect
import com.wingedsheep.sdk.scripting.effects.GrantStaticAbilityEffect
import com.wingedsheep.sdk.scripting.effects.GrantTriggeredAbilityEffect
import com.wingedsheep.sdk.scripting.effects.GrantKeywordToAttackersBlockedByEffect
import com.wingedsheep.sdk.scripting.effects.RemoveAllAbilitiesEffect
import com.wingedsheep.sdk.scripting.effects.RemoveCountersEffect
import com.wingedsheep.sdk.scripting.effects.RemoveKeywordEffect
import com.wingedsheep.sdk.scripting.effects.LoseLifeEffect
import com.wingedsheep.sdk.scripting.effects.SetLifeTotalEffect
import com.wingedsheep.sdk.scripting.effects.ModifyStatsEffect
import com.wingedsheep.sdk.scripting.effects.FaceDownMode
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.EntryCounter
import com.wingedsheep.sdk.scripting.effects.GrantSuspendEffect
import com.wingedsheep.sdk.scripting.effects.LibraryChoicePosition
import com.wingedsheep.sdk.scripting.effects.PutOnLibraryPositionOfChoiceEffect
import com.wingedsheep.sdk.scripting.effects.ExileFromTopRepeatingEffect
import com.wingedsheep.sdk.scripting.effects.ExileLibraryUntilManaValueEffect
import com.wingedsheep.sdk.scripting.effects.ExileOpponentsGraveyardsEffect
import com.wingedsheep.sdk.scripting.effects.ExileUntilLeavesEffect
import com.wingedsheep.sdk.scripting.effects.ExileAndGrantOwnerPlayPermissionEffect
import com.wingedsheep.sdk.scripting.effects.CreateGlobalTriggeredAbilityEffect
import com.wingedsheep.sdk.scripting.effects.ReturnCreaturesPutInGraveyardThisTurnEffect
import com.wingedsheep.sdk.scripting.effects.ReturnOneFromLinkedExileEffect
import com.wingedsheep.sdk.scripting.effects.ExileAndReturnTransformedEffect
import com.wingedsheep.sdk.scripting.effects.MeldEffect
import com.wingedsheep.sdk.scripting.effects.ReturnFace
import com.wingedsheep.sdk.scripting.effects.ReturnSelfFromExileTransformedEffect
import com.wingedsheep.sdk.scripting.effects.ReturnSelfFromZoneTransformedEffect
import com.wingedsheep.sdk.scripting.effects.ReturnSelfToBattlefieldAttachedEffect
import com.wingedsheep.sdk.scripting.effects.PutOntoBattlefieldAsAuraEffect
import com.wingedsheep.sdk.scripting.effects.DrawUpToEffect
import com.wingedsheep.sdk.scripting.effects.RemoveFromCombatEffect
import com.wingedsheep.sdk.scripting.effects.RepeatCondition
import com.wingedsheep.sdk.scripting.effects.RepeatWhileEffect
import com.wingedsheep.sdk.scripting.effects.DrawReplacementSpan
import com.wingedsheep.sdk.scripting.effects.ReplaceNextDrawWithEffect
import com.wingedsheep.sdk.scripting.effects.ChooseOptionEffect
import com.wingedsheep.sdk.scripting.effects.NoteCreatureTypeEffect
import com.wingedsheep.sdk.scripting.effects.ChangeColorToChosenEffect
import com.wingedsheep.sdk.scripting.effects.ChooseColorForTargetEffect
import com.wingedsheep.sdk.scripting.effects.BecomeChosenManaColorEffect
import com.wingedsheep.sdk.scripting.effects.AddColorEffect
import com.wingedsheep.sdk.scripting.effects.ChangeColorEffect
import com.wingedsheep.sdk.scripting.effects.ChangeWordInTextEffect
import com.wingedsheep.sdk.scripting.effects.TextWordCategory
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.effects.OptionType
import com.wingedsheep.sdk.scripting.effects.SelectTargetEffect
import com.wingedsheep.sdk.scripting.effects.TapUntapEffect
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.effects.CreateRandomCreatureTokenWithManaValueEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfEquippedCreatureEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfSourceEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfTargetEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.effects.CREATED_TOKENS
import com.wingedsheep.sdk.scripting.effects.CreatePredefinedTokenEffect
import com.wingedsheep.sdk.scripting.effects.InvestigateEffect
import com.wingedsheep.sdk.scripting.effects.CreateAuraTokenEffect
import com.wingedsheep.sdk.scripting.effects.CounterAllOnStackEffect
import com.wingedsheep.sdk.scripting.effects.CounterCondition
import com.wingedsheep.sdk.scripting.effects.CounterDestination
import com.wingedsheep.sdk.scripting.effects.CounterEffect
import com.wingedsheep.sdk.scripting.effects.ExileTargetSpellEffect
import com.wingedsheep.sdk.scripting.effects.ReturnSpellToOwnersHandEffect
import com.wingedsheep.sdk.scripting.effects.CounterTarget
import com.wingedsheep.sdk.scripting.effects.CounterTargetSource
import com.wingedsheep.sdk.scripting.effects.ChangeSpellTargetEffect
import com.wingedsheep.sdk.scripting.effects.ChangeTargetEffect
import com.wingedsheep.sdk.scripting.effects.ChangedTargets
import com.wingedsheep.sdk.scripting.effects.ReselectTargetRandomlyEffect
import com.wingedsheep.sdk.scripting.effects.CopyEachSpellCastEffect
import com.wingedsheep.sdk.scripting.effects.CopyNextSpellCastEffect
import com.wingedsheep.sdk.scripting.effects.CopyTargetSpellEffect
import com.wingedsheep.sdk.scripting.effects.CopyTargetTriggeredAbilityEffect
import com.wingedsheep.sdk.scripting.effects.AddCreatureTypeEffect
import com.wingedsheep.sdk.scripting.effects.LoseAllCreatureTypesEffect
import com.wingedsheep.sdk.scripting.effects.SetCreatureSubtypesEffect
import com.wingedsheep.sdk.scripting.effects.DestroyAllEquipmentOnTargetEffect
import com.wingedsheep.sdk.scripting.effects.ForceExileMultiZoneEffect
import com.wingedsheep.sdk.scripting.effects.LoseGameEffect
import com.wingedsheep.sdk.scripting.effects.PreventDamageEffect
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.effects.PreventionScope
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.effects.HijackNextTurnEffect
import com.wingedsheep.sdk.scripting.effects.SkipDuration
import com.wingedsheep.sdk.scripting.effects.SkipStepOrPhaseEffect
import com.wingedsheep.sdk.scripting.effects.SkipNextTurnEffect
import com.wingedsheep.sdk.scripting.effects.ChooseActionEffect
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.effects.FeasibilityCheck
import com.wingedsheep.sdk.scripting.effects.TokenTemplateSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

/**
 * Facade object providing convenient factory methods for creating atomic Effects.
 *
 * For composite effect patterns (search, scry, mill, discard, etc.), use the domain
 * pattern objects directly: [LibraryPatterns], [HandPatterns], [GroupPatterns],
 * [ExilePatterns], [CreatureTypePatterns], [MechanicPatterns].
 *
 * Usage:
 * ```kotlin
 * Effects.DealDamage(3, EffectTarget.ContextTarget(0))
 * Effects.DrawCards(2)
 * Effects.GainLife(5)
 * effect1 then effect2
 * ```
 */
object Effects {

    fun Conjure(
        cardName: String,
        destination: Zone = Zone.HAND,
        count: Int = 1,
        attachedTo: EffectTarget? = null,
        player: EffectTarget = EffectTarget.Controller,
    ): Effect = com.wingedsheep.sdk.scripting.effects.ConjureEffect(cardName, destination, count, attachedTo, player)

    fun GrantKeywordPerpetually(keyword: Keyword, target: EffectTarget): Effect =
        GrantKeywordEffect(keyword.name, target, Duration.Permanent, perpetual = true)

    // =========================================================================
    // Damage Effects
    // =========================================================================

    /**
     * Deal damage to a target.
     * No default — every damage effect must explicitly declare its target.
     *
     * @param damageSource The object dealing the damage, when it isn't the resolving spell or
     *   ability's source ("target creature you control deals damage equal to its power …").
     * @param cantBePrevented "This damage can't be prevented" (Arrow Storm's raid rider).
     * @param damageDealtVariable stores the total damage actually dealt ("the damage dealt this
     *   way"); bind it with `runStoringNumber { DealDamage(..., damageDealtVariable = it) }`.
     * @param storeDamagedAs stores the permanents and players actually dealt damage ("each player
     *   dealt damage this way"); bind it with `runStoringCollection { DealDamage(..., storeDamagedAs = it) }`.
     */
    fun DealDamage(
        amount: Int,
        target: EffectTarget,
        damageSource: EffectTarget? = null,
        cantBePrevented: Boolean = false,
        excessDamageVariable: String? = null,
        damageDealtVariable: String? = null,
        storeDamagedAs: String? = null
    ): Effect = DealDamageEffect(
        DynamicAmount.Fixed(amount), target, cantBePrevented = cantBePrevented, damageSource = damageSource,
        excessDamageVariable = excessDamageVariable, damageDealtVariable = damageDealtVariable,
        storeDamagedAs = storeDamagedAs
    )

    /**
     * Deal dynamic damage to a target.
     * Used for effects like "deal damage equal to the number of lands you control".
     */
    fun DealDamage(
        amount: DynamicAmount,
        target: EffectTarget,
        damageSource: EffectTarget? = null,
        cantBePrevented: Boolean = false,
        excessDamageVariable: String? = null,
        damageDealtVariable: String? = null,
        storeDamagedAs: String? = null,
        creatureDamageCantBePreventedOrRedirected: Boolean = false
    ): Effect = DealDamageEffect(
        amount, target, cantBePrevented = cantBePrevented, damageSource = damageSource,
        excessDamageVariable = excessDamageVariable, damageDealtVariable = damageDealtVariable,
        storeDamagedAs = storeDamagedAs, creatureDamageCantBePreventedOrRedirected = creatureDamageCantBePreventedOrRedirected
    )

    /**
     * Deal damage to a creature, dealing any excess (CR 120.4a — damage beyond lethal) to that
     * creature's controller instead. Used by Gandalf's Sanction. [damageSource] names a source other
     * than the resolving spell ("the creature you control deals damage…" — Ram Through).
     */
    fun DealDamageExcessToController(
        amount: DynamicAmount,
        target: EffectTarget,
        damageSource: EffectTarget? = null
    ): Effect =
        DealDamageEffect(amount, target, damageSource = damageSource, excessToController = true)

    /**
     * Deal X damage to a target, where X is the spell's X value.
     * Used for X spells like Blaze.
     */
    fun DealXDamage(target: EffectTarget): Effect =
        DealDamageEffect(DynamicAmount.XValue, target)

    /**
     * "N damage divided as you choose among …" (Arc Lightning, Chandra, Flameshaper's −4).
     *
     * The targets among which the total is split come from the ability's own target requirement,
     * not from here — so the requirement decides whether the wording is "1, 2, or 3 target
     * creatures" (`targets(TargetFilter.Creature, count = 3, minCount = 1)`) or "any number of target creatures
     * and/or planeswalkers" (`TargetObject(unlimited = true, …)`). Because each chosen target must
     * be assigned at least 1 damage (CR 601.2d), cap the requirement's target count at the total:
     * pass `dynamicMaxCount = DynamicAmount.Fixed(total)` on an `unlimited` requirement, or let a
     * board-derived cap do it when the total itself is dynamic.
     *
     * The division is chosen as the spell is cast / the ability is activated, never at resolution;
     * if a target becomes illegal in between, its share is simply not dealt and the rest keep what
     * they were assigned.
     *
     * @param total Fixed total to divide. Ignored when [dynamicTotal] is supplied.
     * @param dynamicTotal Total computed at resolution instead ("X damage …, where X is the number
     *        of lands you control" — Ureni, the Song Unending).
     * @param among The handles of the one target requirement the damage is divided among, when the
     *        spell targets more than once (Magma Opus: `among = targets(Targets.Any.withCount(4)...)`).
     *        Null divides among every target.
     * @param storeDamagedAs Pipeline key under which to store what was actually dealt damage —
     *        "creatures dealt damage this way" (`runStoringCollection { DividedDamage(…, storeDamagedAs = it) }`).
     */
    fun DividedDamage(
        total: Int = 0,
        minTargets: Int = 1,
        maxTargets: Int = 3,
        dynamicTotal: DynamicAmount? = null,
        among: List<EffectTarget.BoundVariable>? = null,
        storeDamagedAs: String? = null
    ): Effect = DividedDamageEffect(
        totalDamage = total,
        minTargets = minTargets,
        maxTargets = maxTargets,
        dynamicTotal = dynamicTotal,
        storeDamagedAs = storeDamagedAs,
        among = among?.let { handles ->
            val ids = handles.map { it.name.substringBefore('[') }.toSet()
            require(ids.size == 1) { "DividedDamage(among = ...) takes the handles of exactly one target requirement" }
            ids.single()
        }
    )

    /**
     * [damageSource] deals [amount] damage divided among the permanents in [among] — untargeted, so
     * [chooser] splits it as the effect resolves; members that left the battlefield are skipped and
     * any member may get none. Master of the Wild Hunt's "that creature deals damage equal to its
     * power divided as its controller chooses among any number of those Wolves".
     */
    fun DistributeDamageAmongCollection(
        amount: DynamicAmount,
        among: CollectionSlot,
        damageSource: EffectTarget,
        chooser: Chooser = Chooser.Controller
    ): Effect = com.wingedsheep.sdk.scripting.effects.DistributeDamageAmongCollectionEffect(
        amount = amount,
        collectionName = among.key,
        damageSource = damageSource,
        chooser = chooser
    )

    /**
     * Install a turn-duration replacement that adds [bonus] to every damage instance matching
     * [appliesTo] for the rest of the turn (CR 616). The bonus is fixed at resolution; multiple
     * installs stack additively. [appliesTo]'s `source` / `recipient` / `damageType` are "you"-relative
     * to the effect's controller.
     *
     * - Taii Wakeen, Perfect Shot: `AmplifyDamageThisTurn(DynamicAmounts.xValue(),
     *   DamageEvent(source = GameObjectFilter.Any.youControl(), damageType = DamageType.NonCombat))`.
     * - Rankle and Torbran: `AmplifyDamageThisTurn(DynamicAmounts.fixed(2),
     *   DamageEvent(recipient = Recipient.AnyPlayerOrBattle))`.
     */
    fun AmplifyDamageThisTurn(bonus: DynamicAmount, appliesTo: EventPattern.DamageEvent): Effect =
        com.wingedsheep.sdk.scripting.effects.AmplifyDamageThisTurnEffect(bonus, appliesTo)

    /** Double the complete next matching damage event from [source] this turn. */
    fun DoubleNextDamageFrom(
        source: EffectTarget,
        damageType: com.wingedsheep.sdk.scripting.events.DamageType = com.wingedsheep.sdk.scripting.events.DamageType.Any
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.AmplifyDamageThisTurnEffect(
            DynamicAmount.Fixed(0), EventPattern.DamageEvent(damageType = damageType),
            multiplier = 2, nextInstanceOf = source
        )

    /**
     * Install a turn-duration replacement that doubles every damage instance matching [appliesTo]
     * for the rest of the turn (CR 616) — the multiplying form of [AmplifyDamageThisTurn]. Each
     * install doubles once, so two of them quadruple.
     *
     * - Insult // Injury (Insult): `DoubleDamageThisTurn(DamageEvent(source = GameObjectFilter.Any.youControl()))`.
     */
    fun DoubleDamageThisTurn(appliesTo: EventPattern.DamageEvent, onlyFromSource: EffectTarget? = null): Effect =
        com.wingedsheep.sdk.scripting.effects.AmplifyDamageThisTurnEffect(
            DynamicAmount.Fixed(0), appliesTo, multiplier = 2, onlyFromSource = onlyFromSource
        )

    fun MultiplyDamageThisTurn(multiplier: Int, appliesTo: EventPattern.DamageEvent): Effect =
        com.wingedsheep.sdk.scripting.effects.AmplifyDamageThisTurnEffect(
            DynamicAmount.Fixed(0), appliesTo, multiplier = multiplier
        )

    /**
     * Install a duration-bounded replacement that doubles all damage — any source, combat or
     * noncombat — dealt to [target] (a player) and to any permanent that player controls, for
     * [duration]. The player is captured at resolution, so the doubling outlives the source that
     * created it. Backs the "Stagger" ability word — Lightning, Army of One:
     * `DoubleDamageToPlayer(EffectTarget.PlayerRef(Player.TriggeringPlayer))`.
     */
    fun DoubleDamageToPlayer(
        target: EffectTarget,
        duration: com.wingedsheep.sdk.scripting.Duration = com.wingedsheep.sdk.scripting.Duration.UntilYourNextTurn
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.DoubleDamageToPlayerEffect(target, duration)

    /**
     * Two creatures fight — each deals damage equal to its power to the other.
     *
     * [excessDamageVariable], when set, stores the excess damage (CR 120.4a) that [target1]
     * dealt to [target2] into a pipeline number variable for a following effect to read via
     * `DynamicAmount.VariableReference` (The Last Agni Kai).
     */
    fun Fight(
        target1: EffectTarget,
        target2: EffectTarget,
        excessDamageVariable: String? = null
    ): Effect =
        FightEffect(target1, target2, excessDamageVariable)

    /** Members at corresponding positions fight simultaneously. Unpaired members don't fight. */
    fun FightPairs(first: CollectionSlot, second: CollectionSlot): Effect =
        FightEffect(first.asTarget, second.asTarget, pairCollections = true)

    /**
     * "Each of those creatures deals damage equal to its toughness to the other" (Grim Contest) —
     * both deal damage at once, each equal to its own [stat]. Not a fight: no fought events.
     */
    fun MutualDamage(
        target1: EffectTarget,
        target2: EffectTarget,
        stat: CreatureStat
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.MutualDamageEffect(target1, target2, stat)

    /**
     * "Damage can't be prevented this turn." Turn-scoped shutoff of all damage prevention
     * (shields, prevention/replacement-of-damage effects, protection's prevention clause).
     * Used by Fear, Fire, Foes!.
     */
    fun DamageCantBePreventedThisTurn(): Effect =
        DamageCantBePreventedThisTurnEffect

    /**
     * "Damage that would be dealt to [target] this turn can't be prevented" — the single-object
     * scope of [DamageCantBePreventedThisTurn] (Whippoorwill).
     */
    fun DamageCantBePreventedThisTurn(target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.DamageToTargetCantBePreventedThisTurnEffect(target)

    // =========================================================================
    // Life & Game Effects
    // =========================================================================

    /**
     * Gain life. Default target is the controller.
     */
    fun GainLife(amount: Int, target: EffectTarget = EffectTarget.Controller): Effect =
        GainLifeEffect(amount, target)

    /**
     * Gain life with a dynamic amount. Default target is the controller.
     */
    fun GainLife(amount: DynamicAmount, target: EffectTarget = EffectTarget.Controller): Effect =
        GainLifeEffect(amount, target)

    /**
     * Pay life equal to a [DynamicAmount] (e.g. "pay life equal to its power"). Used as the
     * `cost` effect inside a [com.wingedsheep.sdk.scripting.effects.Gate.MayPay] gate — pair with
     * `Effects.OptionalCost` / `Effects.MayPay`-style gating so the same dynamic amount can
     * also feed the `then` effect. A non-positive evaluated amount pays nothing (still "paid").
     */
    fun PayDynamicLife(
        amount: DynamicAmount,
        payer: Player = Player.You
    ): Effect = com.wingedsheep.sdk.scripting.effects.PayDynamicLifeEffect(amount, payer)

    /**
     * Pay [amount] life — the effect-position payment inside a gate ("you may pay 2 life. If you
     * do, …"). The cost-position spelling is `Costs.PayLife`.
     */
    fun PayLife(amount: Int): Effect = com.wingedsheep.sdk.scripting.effects.PayLifeEffect(amount)

    /**
     * "Its owner gains [amount] life" — the owner of the spell's first target (Path of Peace,
     * Misfortune's Gain).
     */
    fun OwnerGainsLife(amount: Int): Effect = com.wingedsheep.sdk.scripting.effects.OwnerGainsLifeEffect(amount)

    /**
     * "As this enters, pay any amount of life up to [maxAmount]" — the chosen amount is recorded on
     * the permanent for its characteristic-defining ability (Nameless Race).
     */
    fun PayAnyAmountOfLifeAsEnters(maxAmount: DynamicAmount): Effect =
        com.wingedsheep.sdk.scripting.effects.PayAnyAmountOfLifeAsEntersEffect(maxAmount)

    /**
     * Record [amount] on the entering permanent for its characteristic-defining ability, read back
     * through `EntityNumericProperty.ValueChosenAsEntered` — the outcome of an "as this enters"
     * action, e.g. the Forests Wood Elemental sacrificed as it entered. Use inside `OnEnterRun`.
     */
    fun RecordValueAsEntered(amount: DynamicAmount): Effect =
        com.wingedsheep.sdk.scripting.effects.RecordValueAsEnteredEffect(amount)

    /**
     * Lose life. Default target is target opponent.
     */
    fun LoseLife(amount: Int, target: EffectTarget = EffectTarget.PlayerRef(Player.TargetOpponent)): Effect =
        LoseLifeEffect(amount, target)

    /**
     * Lose life and publish the total life actually lost as pipeline number [storeLostAs], for a
     * later step's "for each 1 life lost this way" (`DynamicAmount.VariableReference(storeLostAs)`).
     * Blood Tyrant: `LoseLife(1, PlayerRef(Player.Each), storeLostAs = "lost") then
     * AddDynamicCounters(PLUS_ONE_PLUS_ONE, DynamicAmounts.storedNumber("lost"), Self)`.
     */
    fun LoseLife(amount: Int, target: EffectTarget, storeLostAs: String): Effect =
        LoseLifeEffect(DynamicAmount.Fixed(amount), target, storeLostAs = storeLostAs)

    /**
     * Lose dynamic life amount. Default target is target opponent.
     */
    fun LoseLife(
        amount: DynamicAmount,
        target: EffectTarget = EffectTarget.PlayerRef(Player.TargetOpponent),
        origin: LifeLossOrigin = LifeLossOrigin.EFFECT,
        storeLostAs: String? = null
    ): Effect = LoseLifeEffect(amount, target, origin, storeLostAs)

    /**
     * Life drain: each player in [from] loses [amount] life, then [to] gains life equal to
     * the total life actually lost this way, as a single life-gain event ("Each opponent
     * loses X life. You gain life equal to the life lost this way." — Exsanguinate).
     *
     * [amountPerLoser] measures [amount] once per losing player, with `Player.You` inside it
     * meaning *that* player ("each opponent loses life equal to the life that player lost this
     * turn" — Gul Dukat, Colonial Prefect); the gain still goes to [to].
     */
    fun DrainLife(
        amount: DynamicAmount,
        from: EffectTarget = EffectTarget.PlayerRef(Player.EachOpponent),
        to: EffectTarget = EffectTarget.Controller,
        amountPerLoser: Boolean = false
    ): Effect = com.wingedsheep.sdk.scripting.effects.DrainLifeEffect(amount, from, to, amountPerLoser)

    /**
     * Life drain with a fixed amount — see [DrainLife].
     */
    fun DrainLife(
        amount: Int,
        from: EffectTarget = EffectTarget.PlayerRef(Player.EachOpponent),
        to: EffectTarget = EffectTarget.Controller
    ): Effect = com.wingedsheep.sdk.scripting.effects.DrainLifeEffect(amount, from, to)

    /**
     * Target player loses the game.
     */
    fun LoseGame(target: EffectTarget = EffectTarget.Controller, message: String? = null): Effect =
        LoseGameEffect(target, message)

    /**
     * Target player wins the game (e.g., Simic Ascendancy, Coalition Victory).
     */
    fun WinGame(target: EffectTarget = EffectTarget.Controller, message: String? = null): Effect =
        com.wingedsheep.sdk.scripting.effects.WinGameEffect(target, message)

    /**
     * "The game is a draw." (CR 104.4c — Divine Intervention.)
     */
    fun GameIsDraw(): Effect = com.wingedsheep.sdk.scripting.effects.GameIsDrawEffect

    /**
     * Restart the game (CR 728), the controller taking the first turn. The cards in pipeline
     * collection [exempt] stay in exile through the restart; [afterRestart] is the ability's remaining
     * text, followed just before the new game's first untap step (CR 728.4) with [exempt] still
     * readable under the same slot. Must be the ability's last instruction (Karn Liberated).
     */
    fun RestartGame(exempt: CollectionSlot? = null, afterRestart: Effect? = null): Effect =
        com.wingedsheep.sdk.scripting.effects.RestartGameEffect(exempt?.key, afterRestart)

    /**
     * Players play a Magic subgame using their libraries as their decks (CR 729). [afterSubgame]
     * builds the rest of the spell's text from the players who didn't win the subgame (a plural
     * collection — read it with [CollectionSlot.asPlayers]); it runs in the main game once the
     * subgame is over. Must be the ability's last instruction (Shahrazad).
     */
    fun PlaySubgame(afterSubgame: ((nonWinners: CollectionSlot) -> Effect)? = null): Effect {
        val nonWinners = CollectionSlot(SUBGAME_NON_WINNERS)
        return com.wingedsheep.sdk.scripting.effects.PlaySubgameEffect(
            nonWinners = nonWinners.key.takeIf { afterSubgame != null },
            afterSubgame = afterSubgame?.invoke(nonWinners),
        )
    }

    /** The pipeline collection [PlaySubgame] records the players who didn't win the subgame in. */
    const val SUBGAME_NON_WINNERS: String = "subgameNonWinners"

    /**
     * Take an extra turn after this one (Time Walk, Lost Isle Calling). When [loseAtEndStep]
     * is true, the player loses the game at the beginning of that turn's end step (Last Chance,
     * Final Fortune). When [powerUpAbilitiesCantBeActivated] is true, no player may activate a
     * power-up ability during that turn (Kang the Conqueror). When [damageCantBePrevented] is
     * true, damage can't be prevented during that turn (Alchemist's Gambit). When [skipUntapStep] is
     * true, that turn's untap step is skipped (Savor the Moment). All four riders are
     * scoped to the extra turn this effect creates and apply when it begins, so none applies when
     * `SkipExtraTurns` (Ugin's Nexus, Trouble in Pairs) skips the extra turn as it would begin.
     */
    fun TakeExtraTurn(
        target: EffectTarget = EffectTarget.Controller,
        loseAtEndStep: Boolean = false,
        powerUpAbilitiesCantBeActivated: Boolean = false,
        damageCantBePrevented: Boolean = false,
        skipUntapStep: Boolean = false,
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.TakeExtraTurnEffect(
            loseAtEndStep, target, powerUpAbilitiesCantBeActivated, damageCantBePrevented, skipUntapStep
        )

    /**
     * Force a player to exile from multiple zones (battlefield, hand, graveyard).
     * Used for Lich's Mastery: "for each 1 life you lost, exile a permanent you control
     * or a card from your hand or graveyard."
     */
    fun ForceExileMultiZone(count: DynamicAmount, target: EffectTarget = EffectTarget.Controller): Effect =
        ForceExileMultiZoneEffect(count, target)

    /**
     * Set a player's life total to a fixed amount.
     * Per Rule 118.5, the player gains or loses the necessary amount of life.
     */
    fun SetLifeTotal(amount: Int, target: EffectTarget = EffectTarget.Controller): Effect =
        SetLifeTotalEffect(amount, target)

    /**
     * Set a player's life total to a dynamic amount.
     */
    fun SetLifeTotal(amount: DynamicAmount, target: EffectTarget = EffectTarget.Controller): Effect =
        SetLifeTotalEffect(amount, target)

    /**
     * Exchange a player's life total with a creature's power or toughness (CR 701.12g).
     * "{4}: Exchange your life total with this creature's power." — Evra, Halcyon Witness.
     * "{T}: Exchange target opponent's life total with this creature's toughness." — Tree of
     * Perdition, via `stat = CreatureStat.TOUGHNESS, player = EffectTarget.ContextTarget(0)`.
     */
    fun ExchangeLifeAndStat(
        target: EffectTarget = EffectTarget.Self,
        stat: CreatureStat = CreatureStat.POWER,
        player: EffectTarget = EffectTarget.Controller
    ): Effect = ExchangeLifeAndStatEffect(target, stat, player)

    /**
     * Exchange the controller's life total with [target] player's (CR 701.12c). When
     * [drawEqualToLifeLost] is true, the controller then draws a card for each point of life they
     * lost in the exchange (Mister Negative). [player] is the other side of the exchange — the
     * controller by default; pass a second target for "two target players exchange life totals"
     * (Axis of Mortality).
     */
    fun ExchangeLifeTotals(
        target: EffectTarget,
        drawEqualToLifeLost: Boolean = false,
        player: EffectTarget = EffectTarget.Controller
    ): Effect = com.wingedsheep.sdk.scripting.effects.ExchangeLifeTotalsEffect(target, drawEqualToLifeLost, player)

    /**
     * "Redistribute any number of players' life totals." — the controller hands each player one of
     * the current life totals (Reverse the Sands).
     */
    fun RedistributeLifeTotals(): Effect = com.wingedsheep.sdk.scripting.effects.RedistributeLifeTotalsEffect

    /**
     * Lose half your life, rounded up.
     * Composes as LoseLifeEffect with Divide(LifeTotal, 2).
     *
     * @param roundUp Whether to round up (true) or down (false)
     * @param target Who loses life (default: Controller)
     * @param lifePlayer Which player's life total to halve (default: Player.You for controller)
     */
    fun LoseHalfLife(
        roundUp: Boolean = true,
        target: EffectTarget = EffectTarget.Controller,
        lifePlayer: Player = Player.You
    ): Effect = LoseLifeEffect(
        amount = DynamicAmount.Divide(
            DynamicAmount.LifeTotal(lifePlayer),
            DynamicAmount.Fixed(2),
            roundUp = roundUp
        ),
        target = target
    )

    // =========================================================================
    // Card Drawing, Hand & Library Effects
    // =========================================================================

    /**
     * Draw cards. Default target is the controller.
     */
    fun DrawCards(count: Int, target: EffectTarget = EffectTarget.Controller): Effect =
        DrawCardsEffect(count, target)

    /**
     * Reveal a face-down permanent (make the hidden card public). Informational only — does not
     * turn it face up. Pair with `Conditions.TargetIsCreatureCard` + `TurnFaceUpEffect` for
     * "Reveal target face-down permanent. If it's a creature card, you may turn it face up."
     */
    fun RevealFaceDownPermanent(target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.RevealFaceDownPermanentEffect(target)

    /**
     * Draw a dynamic number of cards. Default target is the controller.
     */
    fun DrawCards(count: DynamicAmount, target: EffectTarget = EffectTarget.Controller): Effect =
        DrawCardsEffect(count, target)

    /**
     * Draw up to N cards. The player chooses how many (0 to maxCards).
     */
    fun DrawUpTo(maxCards: Int, target: EffectTarget = EffectTarget.Controller): Effect =
        DrawUpToEffect(maxCards, target)

    /**
     * Draw X cards, then for each card drawn, discard a card unless you sacrifice a permanent.
     * Composed from atomic pipeline primitives — see [HandPatterns.readTheRunes].
     */
    fun ReadTheRunes(): Effect = HandPatterns.readTheRunes()

    /**
     * "Scry [count]" (CR 701.22): look at the top [count] cards of your library, put any number on
     * the bottom and the rest on top in any order. Returns the compact `ScryEffect` macro node,
     * which the engine expands into the shared Gather → Select → Move pipeline at resolution (so the
     * card serializes as one `{"type":"Scry"}` node — see [LibraryPatterns.scry]).
     */
    fun Scry(count: Int): Effect = LibraryPatterns.scry(count)

    /**
     * "Target player scries [count]" (CR 701.22): the chosen [target] player looks at the top
     * [count] cards of *their* library and reorders them. Player-scoped twin of [Scry]`(count)` —
     * when [target] is the controller it is identical to it; otherwise it expands to a
     * [LibraryPatterns.scryPipeline] keyed to the target player. Used by modal "• Target player
     * scries N" modes (Bumi, King of Three Trials).
     */
    fun Scry(count: Int, target: EffectTarget): Effect = LibraryPatterns.scry(count, target)

    /**
     * "Scry X" / "Target player scries X" with a dynamic count (CR 701.22) — X resolved at
     * resolution (Kozilek's Command: "Target player scries X, then draws a card."). The scrying
     * player is [target] (default: the controller); X = 0 is no scry event (CR 701.22b). See
     * [LibraryPatterns.scry].
     */
    fun Scry(amount: DynamicAmount, target: EffectTarget = EffectTarget.Controller): Effect =
        LibraryPatterns.scry(amount, target)

    /**
     * "Surveil [count]" (CR 701.25): look at the top [count] cards of your library, put any number
     * into your graveyard and the rest on top in any order. The surveil twin of [Scry]; see
     * [LibraryPatterns.surveil].
     */
    fun Surveil(count: Int): Effect = LibraryPatterns.surveil(count)

    /**
     * "Surveil X" with a dynamic count (CR 701.25) — X resolved at resolution time, e.g.
     * "surveil X, where X is the number of counters on it" (Spider-Man Noir). Expands to the
     * dynamic surveil pipeline; see [LibraryPatterns.surveil].
     */
    fun Surveil(amount: DynamicAmount): Effect = LibraryPatterns.surveil(amount)

    /**
     * Target player discards N cards (the discarding player chooses, mandatory). [target] may be
     * [EffectTarget.TargetController] — "Destroy target creature. Its controller discards a card."
     * (Assassin's Strike): that player chooses from their own hand, last-known controller once gone.
     * Delegates to the LibraryPatterns/HandPatterns pipeline: Gather → Select → Move (Discard).
     */
    fun Discard(count: Int = 1, target: EffectTarget = EffectTarget.Controller): Effect =
        HandPatterns.discardCards(count, target)

    /**
     * Target player discards a [DynamicAmount] of cards (controller chooses, mandatory) — e.g.
     * "discard X cards, where X is the number of colors of mana spent" (Converge). Delegates to
     * the same Gather → Select → Move pipeline as the fixed-count overload.
     */
    fun Discard(count: DynamicAmount, target: EffectTarget = EffectTarget.Controller): Effect =
        HandPatterns.discardCards(count, target)

    /**
     * Discard [count] cards unless the player discards [reducedCount] cards matching [unlessFilter].
     * Presented as one selection decision: a matching lower-count selection is valid, otherwise
     * the full [count] cards must be selected.
     */
    fun DiscardUnlessMatching(
        count: Int,
        unlessFilter: GameObjectFilter,
        target: EffectTarget = EffectTarget.Controller,
        reducedCount: Int = 1,
        requiredMatches: Int = 1,
        prompt: String = "Choose $count cards to discard, or $reducedCount ${unlessFilter.description} card${if (reducedCount != 1) "s" else ""}"
    ): Effect = HandPatterns.discardCardsUnlessMatching(
        count = count,
        unlessFilter = unlessFilter,
        target = target,
        reducedCount = reducedCount,
        requiredMatches = requiredMatches,
        prompt = prompt
    )

    /**
     * "[otherwise] unless you waterbend [amount]." — an in-resolution waterbend payment gate
     * (Avatar: The Last Airbender). While the effect resolves the controller may pay a waterbend
     * {amount} cost, paying the generic with mana and/or by tapping their untapped artifacts and
     * creatures (each {1}, the shared waterbend tap-to-help path). If they pay, nothing else
     * happens; if they decline or cannot pay, [otherwise] runs.
     *
     * Lowers to a [GatedEffect] with a [Gate.MayPay] over a waterbend-flagged [PayManaCostEffect]
     * (`{amount}` generic), an empty `then` (paying is its own reward) and [otherwise] as the
     * failure branch — the gated executor recognizes the waterbend flag and surfaces a
     * tap-to-help mana-source decision instead of a plain "pay?" yes/no. Waterbend is generic-only,
     * so [amount] carries no colored pips.
     *
     * (Waterbending Lesson: "Draw three cards. Then discard a card unless you waterbend {2}.")
     */
    fun UnlessYouWaterbend(amount: Int, otherwise: Effect): Effect =
        GatedEffect(
            gate = Gate.MayPay(PayManaCostEffect(ManaCost.parse("{$amount}"), waterbend = true)),
            then = Nothing,
            otherwise = otherwise,
            descriptionOverride =
                "${otherwise.description.replaceFirstChar { it.uppercase() }} unless you waterbend {$amount}"
        )

    /**
     * Connive (CR 701.50): draw a card, then discard a card. If the discarded card
     * is a nonland, put a +1/+1 counter on [target].
     *
     * The keyword action proper: a
     * [com.wingedsheep.sdk.scripting.effects.ConniveEffect] naming [target] as the conniving
     * permanent, wrapped around the atomic pipeline that carries it out — so the action can be
     * replaced ("if a creature you control would connive, instead …") and observed ("whenever a
     * creature you control connives"). See [HandPatterns.connive].
     */
    fun Connive(target: EffectTarget = EffectTarget.Self): Effect =
        HandPatterns.connive(target)

    /**
     * Connive N (CR 701.50d): draw [count] cards, discard that many, then put a +1/+1 counter on
     * [target] for each nonland card discarded — "connives X, where X is …" (Spymaster's Vault).
     * A connive 0 does nothing and fires no connive trigger (CR 701.50e). See [HandPatterns.connive].
     */
    fun Connive(target: EffectTarget, count: DynamicAmount): Effect =
        HandPatterns.connive(target, count)

    /**
     * Connive whose +1/+1 counter lands on a *reflexively chosen* target rather than the conniving
     * permanent — "draw a card, then discard a card. When you discard a nonland card this way, put a
     * +1/+1 counter on target creature you control" (Teo, Spirited Glider).
     *
     * The counter recipient is selected at resolution, *after* a nonland card has actually been
     * discarded — so the player never picks a target up front or when the discard is a land. Pass the
     * recipient's [requirement] (e.g. `TargetObject(filter = TargetFilter.CreatureYouControl)`); do NOT also declare it as a
     * cast-time `target(...)` on the ability. See [HandPatterns.conniveTargeting].
     */
    fun ConniveTargeting(requirement: TargetRequirement): Effect =
        HandPatterns.conniveTargeting(requirement)

    /**
     * Each opponent discards N cards.
     * Delegates to the LibraryPatterns/HandPatterns pipeline: ForEachPlayer(EachOpponent) → Gather → Select → Move.
     */
    fun EachOpponentDiscards(count: Int = 1): Effect = HandPatterns.eachOpponentDiscards(count)

    /** Each opponent discards a [DynamicAmount] of cards, read at resolution (Bladecoil Serpent). */
    fun EachOpponentDiscards(count: DynamicAmount): Effect = HandPatterns.eachOpponentDiscards(count)

    /**
     * Each player (including you) discards N cards, each choosing their own — Rankle's Prank.
     * Every player chooses in APNAP order before anything moves, then all chosen cards are
     * discarded simultaneously (CR 101.4). See [HandPatterns.eachPlayerDiscards].
     */
    fun EachPlayerDiscards(count: Int = 1): Effect = HandPatterns.eachPlayerDiscards(count)

    /**
     * Each player (including you) puts N cards from their hand on top of their library, each
     * choosing their own — Sadistic Augermage. [EachPlayerDiscards] with the destination swapped
     * for the top of the iterated player's own library, so it is a tuck rather than a discard and
     * feeds no discard trigger. See [HandPatterns.eachPlayerPutsCardsOnTopOfLibrary].
     */
    fun EachPlayerPutsCardsOnTopOfLibrary(count: Int = 1): Effect =
        HandPatterns.eachPlayerPutsCardsOnTopOfLibrary(count)

    /** Each opponent chooses and exiles [count] cards from their own hand (Mindleech Ghoul). */
    fun EachOpponentExilesFromHand(count: Int = 1): Effect = HandPatterns.eachOpponentExilesFromHand(count)

    /**
     * Note the type and amount of mana spent on this activation, for [AddNotedMana] to give back (Jeweled
     * Amulet). [linkedCard] also remembers the card just exiled into that slot (Ice Cauldron).
     */
    fun NoteManaSpent(linkedCard: CollectionSlot? = null): Effect =
        com.wingedsheep.sdk.scripting.effects.NoteManaSpentEffect(linkedCard?.key)

    /**
     * Add the mana [NoteManaSpent] last noted: all of it (Ice Cauldron), or with [justOne] a single mana of
     * the noted type (Jeweled Amulet). [onlyToCastLinkedCard] restricts it to the remembered exiled card.
     */
    fun AddNotedMana(onlyToCastLinkedCard: Boolean = false, justOne: Boolean = false): Effect =
        com.wingedsheep.sdk.scripting.effects.AddNotedManaEffect(onlyToCastLinkedCard, justOne)

    /**
     * "Any player may [cost]. If a player does, [consequence]."
     * Each player in APNAP order is offered the cost; the first to pay triggers [consequence].
     * (Prowling Pangolin: "any player may sacrifice two creatures. If a player does, sacrifice this.")
     * [otherwise] runs when nobody pays; [prompt] replaces the generic question of a life payment.
     */
    fun AnyPlayerMayPay(
        cost: PayCost,
        consequence: Effect,
        eligiblePlayers: Player = Player.Each,
        storePayerAs: String? = null,
        otherwise: Effect? = null,
        prompt: String? = null,
    ): Effect = AnyPlayerMayPayEffect(
        cost = cost, consequence = consequence, eligiblePlayers = eligiblePlayers, storePayerAs = storePayerAs,
        consequenceIfNonePaid = otherwise, prompt = prompt
    )

    /** Offer the referenced spell's mana cost to each eligible player, in turn order. */
    fun AnyPlayerMayPayManaCostOf(
        spell: EffectTarget,
        consequence: Effect,
        except: Player? = null,
        eligiblePlayers: Player = Player.Each,
        otherwise: Effect? = null
    ): Effect = AnyPlayerMayPayEffect(
        cost = null, manaCostOfSpell = spell, consequence = consequence, except = except,
        eligiblePlayers = eligiblePlayers, consequenceIfNonePaid = otherwise
    )

    /**
     * "Any opponent may have [consequence]. If a player does, … Otherwise, [otherwise]." — the free
     * choice form of [AnyPlayerMayPay]: nothing is paid, each eligible player in turn order answers
     * [prompt] (written to the player being asked), and the first yes runs [consequence], which can
     * name that player as `EffectTarget.PipelineTarget(storePayerAs)` (Sin Prodder: "deals damage to that
     * player"). If nobody says yes, [otherwise] runs.
     */
    fun AnyPlayerMayChoose(
        prompt: String,
        consequence: Effect,
        otherwise: Effect? = null,
        eligiblePlayers: Player = Player.Each,
        storePayerAs: String? = null,
    ): Effect = AnyPlayerMayPayEffect(
        cost = null, consequence = consequence, consequenceIfNonePaid = otherwise,
        eligiblePlayers = eligiblePlayers, prompt = prompt, storePayerAs = storePayerAs,
    )

    /**
     * "[effect] unless any player pays [cost]." — the inverse reading of [AnyPlayerMayPay].
     * Each player in APNAP order may pay; if any does, nothing happens. If none pays, [effect] runs.
     * (Aether Rift: "return it from your graveyard to the battlefield unless any player pays 5 life.")
     * [consequenceDescription] words [effect] for the player asked for mana (Scarwood Bandits).
     */
    fun UnlessAnyPlayerPays(
        cost: PayCost,
        effect: Effect,
        eligiblePlayers: Player = Player.Each,
        consequenceDescription: String? = null,
    ): Effect = AnyPlayerMayPayEffect(
        cost = cost, consequence = null, consequenceIfNonePaid = effect, eligiblePlayers = eligiblePlayers,
        consequenceDescription = consequenceDescription
    )

    /**
     * Each player returns a permanent they control to its owner's hand.
     * Used as a replacement in Words of Wind:
     * ReplaceNextDraw(Effects.EachPlayerReturnPermanentToHand())
     */
    fun EachPlayerReturnPermanentToHand(): Effect = EachPlayerReturnsPermanentToHandEffect

    /**
     * Each player draws cards equal to the damage dealt to the source this turn by sources
     * they controlled. Reads the per-player damage map captured on LTB. Used for
     * Grothama, All-Devouring.
     */
    fun EachPlayerDrawsForDamageDealtToSource(): Effect =
        com.wingedsheep.sdk.scripting.effects.EachPlayerDrawsForDamageDealtToSourceEffect

    /**
     * Replace [player]'s next draw this turn with the given effect instead — the controller's by
     * default (the "Words of" enchantment cycle). Aimed at another player, the replacement effect
     * names that player as `Player.TriggeringPlayer` (Urabrask, Heretic Praetor).
     */
    fun ReplaceNextDraw(effect: Effect, player: EffectTarget = EffectTarget.Controller): Effect =
        ReplaceNextDrawWithEffect(effect, player)

    /**
     * Until end of turn, replace each draw [player] would make with [effect] instead — every draw,
     * not just the next one. Plagiarize: "Until end of turn, if target player would draw a card,
     * instead that player skips that draw and you draw a card" —
     * `ReplaceDrawsThisTurn(DrawCards(1), player = ContextTarget(0))`. The replacement stays the
     * caster's, so "you" in [effect] is still the caster.
     */
    fun ReplaceDrawsThisTurn(effect: Effect, player: EffectTarget = EffectTarget.Controller): Effect =
        ReplaceNextDrawWithEffect(effect, player, DrawReplacementSpan.EACH_DRAW_THIS_TURN)

    /**
     * Each player discards a card or loses [lifeLoss] life, their choice (Strongarm Tactics).
     */
    fun EachPlayerDiscardsOrLosesLife(lifeLoss: Int): Effect =
        com.wingedsheep.sdk.scripting.effects.EachPlayerDiscardsOrLoseLifeEffect(lifeLoss)

    /** [target] player reveals their hand. */
    fun RevealHand(target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.RevealHandEffect(target)

    /**
     * The owner of the card [target] plays with it revealed in their hand for [duration] (default:
     * until that player's next turn) — it stays face up to every player for the whole window, and
     * ends early only if the card leaves the hand. Firestorm Phoenix; see [com.wingedsheep.sdk.scripting.effects.RevealCardInHandEffect].
     */
    fun RevealCardInHand(
        target: EffectTarget,
        duration: Duration = Duration.UntilAffectedOwnersNextTurn
    ): Effect = com.wingedsheep.sdk.scripting.effects.RevealCardInHandEffect(target, duration)

    /** Look at [target] player's hand. */
    fun LookAtHand(target: EffectTarget, randomCount: Int? = null): Effect =
        com.wingedsheep.sdk.scripting.effects.LookAtTargetHandEffect(target, randomCount)

    /**
     * Look at a face-down permanent (or, with [scope], every face-down permanent its controller
     * controls) — Smoke Teller, Spy Network.
     */
    fun LookAtFaceDown(
        target: EffectTarget,
        scope: com.wingedsheep.sdk.scripting.effects.FaceDownLookScope
    ): Effect = com.wingedsheep.sdk.scripting.effects.LookAtFaceDownEffect(target, scope)

    /** [target] player shuffles their library. */
    fun ShuffleLibrary(target: EffectTarget = EffectTarget.Controller): Effect =
        com.wingedsheep.sdk.scripting.effects.ShuffleLibraryEffect(target)

    /** Complete a custom library search after its moves and shuffle, even if nothing was found. */
    fun EmitLibrarySearched(): Effect = com.wingedsheep.sdk.scripting.effects.EmitLibrarySearchedEventEffect

    /** [target] player reorders their graveyard as they choose (Fossil Find). */
    fun ReorderGraveyard(target: EffectTarget = EffectTarget.Controller): Effect =
        com.wingedsheep.sdk.scripting.effects.ReorderGraveyardEffect(target)

    // =========================================================================
    // Zone Movement Effects
    // =========================================================================

    /**
     * Destroy a target.
     *
     * @param noRegenerate If true, the target can't be regenerated — composes the
     *   "can't be regenerated" marker before the destroy (Terror, Smother, Tunnel).
     */
    fun Destroy(target: EffectTarget, noRegenerate: Boolean = false): Effect {
        val destroy = MoveToZoneEffect(target, Zone.GRAVEYARD, byDestruction = true)
        return if (noRegenerate) CantBeRegeneratedEffect(target) then destroy else destroy
    }

    /**
     * Destroy all permanents matching a filter using the pipeline.
     * Correctly handles indestructible and regeneration via MoveType.Destroy. Every matching
     * permanent is destroyed at once: indestructibility is read off the board before the wipe, so
     * a lord granting indestructible (Knight Exemplar) still saves the rest when it is destroyed too.
     *
     * @param filter Which permanents to destroy
     * @param noRegenerate If true, destroyed permanents can't be regenerated
     * @param storeDestroyedAs If set, stores actually-destroyed IDs for follow-up effects
     *   (count available as DynamicAmount.VariableReference("{key}_count"))
     * @param excludeTriggering If true, the triggering entity is excluded from the destroyed
     *   set — for "destroy all *other* … with it" triggers (Spreading Plague).
     */
    fun DestroyAll(
        filter: GameObjectFilter,
        noRegenerate: Boolean = false,
        storeDestroyedAs: String? = null,
        excludeTriggering: Boolean = false
    ): Effect = GroupPatterns.destroyAllPipeline(filter, noRegenerate, storeDestroyedAs, excludeTriggering)

    /**
     * Each permanent matching [filter] is *sacrificed by its controller* (CR 701.21) — emits
     * `PermanentsSacrificedEvent` (so sacrifice triggers fire) and routes each card to its owner's
     * graveyard. Symmetric to [DestroyAll] but for the "is sacrificed" wording, which ignores
     * regeneration and indestructibility. Used by Golgothian Sylex ("Each nontoken permanent with
     * a name originally printed in the Antiquities expansion is sacrificed by its controller").
     *
     * @param filter Which permanents are sacrificed
     * @param excludeTriggering If true, the triggering/source entity is excluded (e.g. "except for
     *   Golgothian Sylex" — pass a `filter` that already excludes self, or set this for trigger-based
     *   "each other" wording).
     */
    fun SacrificeAll(
        filter: GameObjectFilter,
        excludeTriggering: Boolean = false
    ): Effect = GroupPatterns.sacrificeAllPipeline(filter, excludeTriggering)

    /**
     * Destroy all permanents matching [filter] and all permanents attached to them.
     * Used by End Hostilities-style board wipes.
     */
    fun DestroyAllAndAttached(
        filter: GameObjectFilter,
        noRegenerate: Boolean = false
    ): Effect = GroupPatterns.destroyAllAndAttachedPipeline(filter, noRegenerate)

    /**
     * Destroy the creature with the least power among all creatures on the battlefield. On a tie
     * for least power the controller chooses which one (Drop of Honey, Porphyry Nodes). A creature
     * with indestructible still sets the minimum but can't be the one chosen.
     */
    fun DestroyLeastPowerCreature(
        noRegenerate: Boolean = false
    ): Effect = GroupPatterns.destroyLeastPowerCreature(noRegenerate)

    /**
     * Destroy all creatures blocking or blocked by the effect's source (CR 509), using the
     * combat pairing last known when the source left the battlefield. Intended for a dies
     * trigger (Abu Ja'far) — the live combat cross-references are already gone by resolution, so
     * the pairing is read from the leaves-battlefield snapshot.
     */
    fun DestroyCreaturesBlockingOrBlockedBySource(
        noRegenerate: Boolean = false
    ): Effect = GroupPatterns.destroyCombatPairedWithSourcePipeline(noRegenerate)

    /**
     * Destroy all creatures sharing a creature type with the sacrificed creature.
     * Requires a creature sacrificed as additional cost.
     */
    fun DestroyAllSharingTypeWithSacrificed(
        noRegenerate: Boolean = false
    ): Effect = CreatureTypePatterns.destroyAllSharingTypeWithSacrificed(noRegenerate)

    /**
     * Destroy all Equipment attached to the target permanent.
     */
    fun DestroyAllEquipmentOnTarget(target: EffectTarget): Effect =
        DestroyAllEquipmentOnTargetEffect(target)

    /**
     * Exile a target.
     *
     * [fromZone] gates the exile on the card still being in that zone — "exile it from their
     * graveyard" does nothing if the card left the graveyard before the ability resolved (CR 400.7:
     * it would be a new object). [addCounterType] puts one counter of that type on the exiled card
     * once it lands ("exile it with a stash counter on it"); it is skipped along with the move when
     * the [fromZone] gate closes.
     */
    fun Exile(
        target: EffectTarget,
        fromZone: Zone? = null,
        addCounterType: CounterType? = null
    ): Effect = MoveToZoneEffect(
        target = target,
        destination = Zone.EXILE,
        fromZone = fromZone,
        entryCounters = listOfNotNull(addCounterType?.let { EntryCounter(it) })
    )

    /**
     * Exile a target and let its owner play it while it remains exiled.
     * Optionally taxes opponents who cast it this way.
     */
    fun ExileAndGrantOwnerPlayPermission(
        target: EffectTarget,
        opponentCostIncrease: Int = 0
    ): Effect = ExileAndGrantOwnerPlayPermissionEffect(target, opponentCostIncrease)

    /** The default Airbend recast cost: {2} (Avatar: The Last Airbender). */
    private val AIRBEND_COST: ManaCost = ManaCost.parse("{2}")

    /**
     * Airbend the spell/ability's chosen target(s) — "Exile it. While it's exiled, its owner may
     * cast it for [cost] rather than its mana cost." (Avatar: The Last Airbender.)
     *
     * Target-agnostic by design: the *card* declares the targeting shape via its
     * [com.wingedsheep.sdk.scripting.targets.TargetRequirement] ("up to one", "any number of",
     * "another", "you control", "target nonland permanent"), and this effect airbends whatever was
     * chosen by gathering [CardSource.ChosenTargets]. The recast permission is granted to each
     * exiled card's *owner* for as long as it stays exiled, paying the fixed [cost] instead of the
     * card's printed mana cost (see [GrantMayPlayFromExileEffect.fixedAlternativeManaCost]).
     */
    fun Airbend(cost: ManaCost = AIRBEND_COST): Effect = airbend(cost) {
        gather(CardSource.ChosenTargets, name = "airbendChosen")
    }

    /** Permission and the bend event follow the cards actually exiled, even for an optional target. */
    private fun airbend(cost: ManaCost, choose: PipelineBuilder.() -> CollectionSlot): Effect =
        PipelineBuilder.namedPattern {
            val exiled = moveTracked(choose(), CardDestination.ToZone(Zone.EXILE), name = "airbendExiled")
            run(GrantMayPlayFromExile(
                exiled, expiry = MayPlayExpiry.Permanent, ownerControls = true, fixedAlternativeManaCost = cost
            ))
            run(If(whenMatches(exiled), EmitBendEventEffect(BendType.AIR)))
        }

    /**
     * Airbend the permanent that fired the trigger — "you may airbend **that creature**" (Monk
     * Gyatso: "Whenever another creature you control becomes the target of a spell or ability, you
     * may airbend that creature"). The untargeted sibling of [Airbend]: the object comes from
     * [CardSource.Entity] instead of the chosen targets, and the same exile +
     * fixed-[cost]-recast-to-owner + "whenever you airbend" tail follows (CR 701.65a/b).
     *
     * The gathered entity is kept only while it is **still a permanent on the battlefield**:
     * `TriggeringEntity` follows the card into any zone, so a creature bounced to hand or killed in
     * response is a new object (CR 400.7) the instruction no longer refers to — it airbends nothing,
     * and "whenever you airbend" does not fire.
     */
    fun AirbendTriggeringPermanent(cost: ManaCost = AIRBEND_COST): Effect = airbend(cost) {
        val triggering = gather(CardSource.Entity(EffectTarget.TriggeringEntity), name = "airbendTriggering")
        filter(triggering, GameObjectFilter.Permanent.onBattlefield(), name = "airbendChosen")
    }

    /**
     * Airbend every permanent matching [filter] (a group, not a target) — "Airbend all other
     * creatures" (Avatar's Wrath). Same exile + fixed-cost recast-to-owner tail as [Airbend], but
     * the set is gathered from the battlefield by filter rather than from the chosen targets.
     *
     * @param excludeSelf exclude the source permanent (the "other" in "all other creatures").
     * @param excludeChosenTargets exclude the spell/ability's chosen target(s) — the "other" in
     *   "Choose up to one target creature, then airbend all *other* creatures" (Avatar's Wrath).
     */
    fun AirbendAll(
        filter: GameObjectFilter,
        excludeSelf: Boolean = true,
        excludeChosenTargets: Boolean = false,
        cost: ManaCost = AIRBEND_COST
    ): Effect = airbend(cost) {
        gather(
            CardSource.BattlefieldMatching(
                filter = filter, player = Player.Each, excludeSelf = excludeSelf,
                excludeChosenTargets = excludeChosenTargets
            ),
            name = "airbendChosen"
        )
    }

    /**
     * Airbend a *spell on the stack* — the stack-zone sibling of [Airbend] ("airbend … target …
     * spell", Aang, Swift Savior). Exiles the targeted spell (not a counter: works on can't-be-
     * countered spells and fires no "spell was countered" trigger) and grants its **owner** a fixed
     * [cost] recast from exile, then fires "whenever you airbend" — but only if the spell was
     * actually exiled (CR 701.65b). Pair with a spell target; branch to it from a creature-or-spell
     * effect via [com.wingedsheep.sdk.dsl.Conditions.TargetIsSpellOnStack].
     */
    fun AirbendSpell(cost: ManaCost = AIRBEND_COST): Effect =
        ExileTargetSpellEffect(fixedAlternativeManaCost = cost, emitAirbend = true)

    /**
     * Emit a "you bent" notification of [bendType] for the resolving effect's controller — fires
     * `Triggers.you.bends(types)` triggers and records the type in the player's
     * per-turn distinct-bend set. Wired into [Earthbend] / [Airbend] and the firebending attack
     * trigger; card authors normally reach a bend through those, not this facade (CR 701.65b /
     * 701.66b / 702.189b). Waterbend is emitted engine-side at cost payment (CR 701.67c).
     */
    fun EmitBend(bendType: BendType): Effect = EmitBendEventEffect(bendType)

    /**
     * Exile all cards in each opponent's graveyard.
     */
    fun ExileOpponentsGraveyards(): Effect = ExileOpponentsGraveyardsEffect

    /** Move out of a zone and return immediately when this source leaves, without a return trigger. */
    fun MoveUntilSourceLeaves(target: EffectTarget, destination: Zone): Effect =
        com.wingedsheep.sdk.scripting.effects.MoveUntilSourceLeavesEffect(target, destination)

    /**
     * "Exile all <filter> until this leaves the battlefield": every matching permanent moves in one
     * simultaneous move, and they all return at once when this source leaves (Aligned Hedron
     * Network, Consulate Crackdown). If the source already left, nothing moves.
     */
    fun MoveUntilSourceLeaves(group: GroupFilter, destination: Zone): Effect =
        MoveUntilSourceLeaves(EffectTarget.GroupRef(group), destination)

    /**
     * Move out of a zone and return immediately when [anchor] — another permanent, usually a
     * target — leaves the battlefield ("exile target creature until target enchantment you
     * control leaves the battlefield"). Nothing moves if the anchor is already gone.
     */
    fun MoveUntilLeaves(target: EffectTarget, destination: Zone, anchor: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.MoveUntilSourceLeavesEffect(target, destination, anchor)

    /**
     * "Exile target creature **until an opponent becomes the monarch**" (Palace Jailer): the object
     * returns at that moment without using the stack, whatever has happened to this source.
     */
    fun MoveUntilOpponentBecomesMonarch(target: EffectTarget, destination: Zone): Effect =
        com.wingedsheep.sdk.scripting.effects.MoveUntilSourceLeavesEffect(target, destination, untilOpponentIsMonarch = true)

    /**
     * Exile and link to this source; a separate **printed** return ability must retrieve the card
     * ("When this leaves the battlefield, return the exiled card…", Journey to Nowhere). For "exile
     * … **until** this leaves the battlefield" use [MoveUntilSourceLeaves]: a return trigger is lost
     * when its controller leaves the game, a duration isn't.
     */
    fun ExileUntilLeaves(target: EffectTarget): Effect =
        ExileUntilLeavesEffect(target)

    /**
     * Exile target creature and all Auras attached to it (linked to the source), noting the
     * number and kind of counters that were on the creature. The exile half of a state-preserving
     * blink — pair with [ReturnNotedExileTappedWithAuras] on the source's leaves-the-battlefield
     * and becomes-untapped triggers (Tawnos's Coffin).
     */
    fun ExileWithAurasNotingCounters(target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.ExileWithAurasNotingCountersEffect(target)

    /**
     * Return the noted exiled creature to the battlefield tapped under its owner's control with the
     * noted counters restored, then return its exiled Auras attached to it (Auras that can't
     * legally re-attach go to their owners' graveyards). The return half of
     * [ExileWithAurasNotingCounters]; a no-op when nothing is noted, so it is safe to fire from
     * both the untap and the leaves-the-battlefield trigger.
     */
    fun ReturnNotedExileTappedWithAuras(): Effect =
        com.wingedsheep.sdk.scripting.effects.ReturnNotedExileTappedWithAurasEffect

    /**
     * Exile a target permanently and link it to the source permanent via
     * `LinkedExileComponent` (the source's linked-exile pile). Unlike [MoveUntilSourceLeaves]
     * there is no automatic return — the link only records which card the source exiled, so
     * later abilities can reference it (e.g. Territory Forge's "this permanent has all
     * activated abilities of the exiled card").
     */
    fun ExileLinkedToSource(target: EffectTarget): Effect =
        MoveToZoneEffect(target, Zone.EXILE, linkToSource = true)

    /** Append current battlefield identities from [from] to this source visit's named history. */
    fun RecordSourceObjects(from: String, key: String, on: EffectTarget.SingleEntity? = null): Effect =
        com.wingedsheep.sdk.scripting.effects.RecordSourceObjectsEffect(from, key, on)

    fun RecordSourceObjects(from: CollectionSlot, key: String, on: EffectTarget.SingleEntity? = null): Effect =
        RecordSourceObjects(from.key, key, on)

    /**
     * Record the card selected into the pipeline collection [from] as the source's "last chosen
     * card" (stamps `ChosenLinkedExileComponent`). Pair after a [SelectFromCollection] over the
     * source's linked-exile pile so a [com.wingedsheep.sdk.scripting.HasAbilitiesOfChosenLinkedExiledCard]
     * static ability can grant the source that card's activated and triggered abilities
     * (Koh, the Face Stealer).
     */
    fun RecordChosenLinkedExile(from: String): Effect =
        com.wingedsheep.sdk.scripting.effects.RecordChosenLinkedExileEffect(from)

    /**
     * File the exiled cards in the pipeline collection [from] under [permanent]'s linked-exile
     * pile, so that permanent's abilities can name them as "the cards exiled with it" — a pile
     * that belongs to another object than the resolving ability's source (Mechtitan Core's
     * token returns the cards its cost exiled when the token leaves).
     */
    fun LinkCollectionToPermanent(from: String, permanent: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.LinkCollectionToPermanentEffect(from, permanent)

    fun LinkCollectionToPermanent(from: CollectionSlot, permanent: EffectTarget): Effect =
        LinkCollectionToPermanent(from.key, permanent)

    /**
     * Exile all permanents matching a filter that the controller controls and link
     * them to the source permanent. Used for Day of the Dragons-style effects.
     * The count is available as DynamicAmount.VariableReference("{storeAs}_count").
     */
    fun ExileGroupAndLink(filter: GroupFilter, storeAs: String = "linked_exile"): Effect =
        ExilePatterns.exileGroupAndLink(filter, storeAs)

    /**
     * Return all cards linked to the source permanent (via LinkedExileComponent)
     * to the battlefield under the controller's control.
     */
    fun ReturnLinkedExile(): Effect = ExilePatterns.returnLinkedExile()

    /**
     * Return all cards linked to the source permanent (via LinkedExileComponent)
     * to the battlefield under their owners' control.
     */
    fun ReturnLinkedExileUnderOwnersControl(): Effect = ExilePatterns.returnLinkedExile(underOwnersControl = true)

    /**
     * Return all cards linked to the source permanent (via LinkedExileComponent)
     * to their owner's hand.
     */
    fun ReturnLinkedExileToHand(): Effect = ExilePatterns.returnLinkedExileToHand()

    /**
     * Return every card in the source's linked exile to **the zone it was exiled from** — the
     * generic "return it to its previous zone" of CR 610.3, for a printed return ability whose exile
     * half can reach more than one zone. Cards going back to the battlefield return as new
     * objects (CR 400.7) under their owners' control (CR 610.3c). "Until this leaves the
     * battlefield" needs no return ability at all: use [MoveUntilSourceLeaves].
     *
     * Prefer the fixed-destination [ReturnLinkedExile] / [ReturnLinkedExileUnderOwnersControl] /
     * [ReturnLinkedExileToHand] when the card names one zone explicitly ("return the exiled card to
     * the battlefield under its owner's control") — those say what the card says. Reach for this
     * only when the destination genuinely varies per exiled card.
     */
    fun ReturnLinkedExileToZoneExiledFrom(): Effect =
        ExilePatterns.returnLinkedExileToZoneExiledFrom()

    /**
     * Return one card from the source's linked exile to the battlefield.
     * The active player chooses one of their owned exiled cards.
     */
    fun ReturnOneFromLinkedExile(): Effect = ReturnOneFromLinkedExileEffect

    /**
     * Craft resolution effect — return the source from exile to the battlefield transformed
     * under its owner's control. Paired with [com.wingedsheep.sdk.scripting.AbilityCost.Craft]
     * as the activated ability's effect; see CR 702.167a.
     */
    val ReturnSelfFromExileTransformed: Effect = ReturnSelfFromExileTransformedEffect

    /**
     * Return the source card from your graveyard to the battlefield with its back face up —
     * "Return this card from your graveyard to the battlefield transformed" (Garland, Knight
     * of Cornelia). Pair with `activateFromZone = Zone.GRAVEYARD` on the owning ability, or wire
     * it to `Triggers.self.dies()` for the LCI "god cycle" dies-and-return templating. No-ops if the
     * source left the graveyard before resolution or is not a double-faced card.
     *
     * @param tapped return the back-face permanent tapped ("...return it to the battlefield
     *   **tapped** and transformed", Ojer Axonil/Kaslem/Pakpatiq/Taq // Temples, Aclazotz).
     * @param underYourControl the permanent enters under the ability's controller rather than its
     *   owner ("...return this card to the battlefield transformed **under your control**", Journey
     *   to Eternity) — the same axis as [PutOntoBattlefieldFromGraveyard]'s.
     */
    fun ReturnSelfFromGraveyardTransformed(tapped: Boolean = false, underYourControl: Boolean = false): Effect =
        ReturnSelfFromZoneTransformedEffect(
            Zone.GRAVEYARD,
            tapped = tapped,
            controllerOverride = if (underYourControl) EffectTarget.Controller else null
        )

    /**
     * Exile a double-faced permanent, then return it to the battlefield as a new object on the
     * chosen face (FIN "Dominant" / eikon transform — "Exile this, then return it transformed").
     * Distinct from [Transform], which flips a permanent in place; this re-enters a fresh object,
     * so counters/auras drop, ETB/LTB triggers fire, and a Saga face re-enters with one lore
     * counter. Defaults to the source returning [ReturnFace.TRANSFORMED] (opposite face).
     * [underYourControl]: "…transformed under your control" (Conqueror's Galleon) — it re-enters
     * under the ability's controller rather than its owner.
     */
    fun ExileAndReturnTransformed(
        target: EffectTarget = EffectTarget.Self,
        returnAs: ReturnFace = ReturnFace.TRANSFORMED,
        underYourControl: Boolean = false
    ): Effect = ExileAndReturnTransformedEffect(
        target, returnAs,
        controllerOverride = if (underYourControl) EffectTarget.Controller else null
    )

    /**
     * Meld (CR 701.42) — "If you both own and control [this] and a [partner], exile them, then
     * meld them into [into]." [partner] names the other meld card (`Filters.Creature.named(...)`,
     * plus `.attacking()` when the oracle asks for it); [into]'s definition declares the pair with
     * `meldOf(...)`. [tappedAndAttacking]: "It enters tapped and attacking." See [MeldEffect].
     */
    fun Meld(
        partner: GameObjectFilter,
        into: String,
        tappedAndAttacking: Boolean = false
    ): Effect = MeldEffect(partner, into, tappedAndAttacking)

    /**
     * Return to hand all creature cards in a player's graveyard that were put there this turn.
     * Used by Garna, the Bloodflame and similar effects.
     */
    fun ReturnCreaturesPutInGraveyardThisTurn(player: Player = Player.You): Effect =
        ReturnCreaturesPutInGraveyardThisTurnEffect(player)

    /**
     * Return the target graveyard card and every other card with the same name in your graveyard
     * to the battlefield tapped (Rat King, Verminister).
     */
    fun ReturnSameNamedFromGraveyard(target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.ReturnSameNamedFromGraveyardEffect(target)

    // =========================================================================
    // Emblems, Player Designations & Speed
    // =========================================================================

    /**
     * Create a global triggered ability that is not attached to any specific permanent, lasting for
     * the given [duration].
     *
     * The duration is a plain parameter, so this one method covers every lifetime:
     * [Duration.EndOfTurn] (False Cure, Death Frenzy), [Duration.UntilYourNextTurn]
     * (Season of the Bold), [Duration.EndOfCombat], [Duration.Permanent] (Dimensional Breach,
     * planeswalker emblems), etc. Pass [descriptionOverride] to set emblem display text.
     *
     * Pass [emblem] = true for "you get an emblem with '…'": the emblem — colorless, with no other
     * characteristics — becomes the ability's source, so "this emblem deals N damage" comes from a
     * colorless source rather than the planeswalker. Wrap it in
     * `ForEachPlayer(Player.EachOpponent, …)` for "each opponent gets an emblem" (Chandra,
     * Awakened Inferno): the iteration rebinds the controller, so each opponent owns their own.
     */
    fun CreateGlobalTriggeredAbility(
        ability: TriggeredAbility,
        duration: Duration = Duration.Permanent,
        descriptionOverride: String? = null,
        emblem: Boolean = false
    ): Effect = CreateGlobalTriggeredAbilityEffect(ability, duration, descriptionOverride, emblem)

    /**
     * Create a permanent emblem that grants a static modification to permanents matching a filter.
     * Used for planeswalker -X abilities that produce static-ability emblems.
     *
     * [ownedStaticAbilities] carries wording the emblem has *itself* rather than grants to a group —
     * "You may cast spells from your hand without paying their mana costs" (Tamiyo, Field
     * Researcher). Such an emblem leaves [groupFilter] and the group modifications at their
     * defaults.
     */
    fun CreatePermanentEmblem(
        groupFilter: com.wingedsheep.sdk.scripting.filters.unified.GroupFilter =
            com.wingedsheep.sdk.scripting.filters.unified.GroupFilter(
                com.wingedsheep.sdk.scripting.GameObjectFilter.Any
            ),
        powerBonus: Int = 0,
        toughnessBonus: Int = 0,
        grantedKeywords: List<String> = emptyList(),
        grantedActivatedAbilities: List<com.wingedsheep.sdk.scripting.ActivatedAbility> = emptyList(),
        ownedStaticAbilities: List<com.wingedsheep.sdk.scripting.StaticAbility> = emptyList(),
        ownedActivatedAbilities: List<com.wingedsheep.sdk.scripting.ActivatedAbility> = emptyList(),
        ownedReplacementEffects: List<com.wingedsheep.sdk.scripting.ReplacementEffect> = emptyList(),
        emblemDescription: String
    ): Effect = com.wingedsheep.sdk.scripting.effects.CreatePermanentEmblemEffect(
        groupFilter = groupFilter,
        powerBonus = powerBonus,
        toughnessBonus = toughnessBonus,
        grantedKeywords = grantedKeywords,
        grantedActivatedAbilities = grantedActivatedAbilities,
        ownedStaticAbilities = ownedStaticAbilities,
        ownedActivatedAbilities = ownedActivatedAbilities,
        ownedReplacementEffects = ownedReplacementEffects,
        emblemDescription = emblemDescription
    )

    /**
     * Grants the city's blessing to a player (CR 702.131 / 700.5).
     *
     * Once granted, never lost — applying again is a no-op. Used as the
     * resolution effect of Ascend triggers, typically gated by an intervening-if
     * such as `Conditions.ControlPermanentsAtLeast(10)`.
     */
    fun GainCitysBlessing(target: EffectTarget = EffectTarget.Controller): Effect =
        com.wingedsheep.sdk.scripting.effects.GainCitysBlessingEffect(target)

    /**
     * "[target] becomes the monarch" (CR 725). The title moves — the previous monarch stops being it
     * (CR 725.3). Queen Marchesa, Palace Jailer and the rest of the monarch cycle.
     */
    fun BecomeMonarch(
        target: EffectTarget = EffectTarget.Controller,
        barredUntilEndOfTurn: EffectTarget? = null,
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.TakeDesignationEffect(
            com.wingedsheep.sdk.core.PlayerDesignation.MONARCH, target, barredUntilEndOfTurn
        )

    /**
     * "[target] takes the initiative" (CR 726). The designation moves (CR 726.3), and taking it —
     * even while already having it (CR 726.5) — triggers the inherent "that player ventures into
     * Undercity". White Plume Adventurer and the rest of the CLB initiative cards.
     */
    fun TakeTheInitiative(target: EffectTarget = EffectTarget.Controller): Effect =
        com.wingedsheep.sdk.scripting.effects.TakeDesignationEffect(
            com.wingedsheep.sdk.core.PlayerDesignation.INITIATIVE, target
        )

    /**
     * "Venture into the dungeon" (CR 701.49): enter the first room of a dungeon of your choice, or
     * advance to the next room of the one you're in. Pass [into] for the "venture into [quality]"
     * variant (CR 701.49d) — only `"Undercity"` is printed, and only the initiative does it.
     */
    fun VentureIntoTheDungeon(
        target: EffectTarget = EffectTarget.Controller,
        into: String? = null
    ): Effect = com.wingedsheep.sdk.scripting.effects.VentureIntoTheDungeonEffect(target, into)

    /**
     * "[target]'s speed increases by [amount]" (Aetherdrift, CR 702.179).
     *
     * Clamped to [com.wingedsheep.sdk.core.Speed.MAX]; a player with no speed ends up at [amount]
     * (CR 702.179c). This backs the inherent speed trigger (CR 702.179d) and is the primitive for
     * any card that raises speed. Speed itself is started by the "Start your engines!" keyword —
     * see the `startYourEngines()` helper on [CardBuilder].
     */
    fun IncreaseSpeed(
        amount: DynamicAmount = DynamicAmount.Fixed(1),
        target: EffectTarget = EffectTarget.Controller
    ): Effect = com.wingedsheep.sdk.scripting.effects.ChangeSpeedEffect(target, amount)

    /**
     * "Reduce [target]'s speed by [amount]" (Aetherdrift, CR 702.179) — the mirror of
     * [IncreaseSpeed], sharing its one effect type and executor.
     *
     * [minimum] is the card's own floor: Spikeshell Harrier prints "This effect can't reduce their
     * speed below 1", so it passes [com.wingedsheep.sdk.core.Speed.STARTING] (the default). A player
     * with no speed is never *given* speed by a reduction, whatever the floor.
     */
    fun ReduceSpeed(
        amount: DynamicAmount = DynamicAmount.Fixed(1),
        target: EffectTarget = EffectTarget.Controller,
        minimum: Int = Speed.STARTING
    ): Effect = com.wingedsheep.sdk.scripting.effects.ChangeSpeedEffect(
        target = target,
        amount = DynamicAmount.Multiply(amount, -1),
        minimum = minimum
    )

    /**
     * "[target] has no maximum hand size for the rest of the game." A one-shot resolution effect
     * that confers a permanent, player-scoped property (survives the source leaving play), as
     * opposed to the battlefield-only [com.wingedsheep.sdk.scripting.NoMaximumHandSize] static
     * ability used by Reliquary Tower / Thought Vessel. Used by Wisdom of Ages. Pass
     * `duration = Duration.UntilYourNextTurn` for "... no maximum hand size until your next turn"
     * (Deep Space Scan).
     */
    fun RemoveMaximumHandSize(
        target: EffectTarget = EffectTarget.Controller,
        duration: com.wingedsheep.sdk.scripting.Duration = com.wingedsheep.sdk.scripting.Duration.Permanent
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.RemoveMaximumHandSizeEffect(target, duration)

    /**
     * "It becomes day" (CR 731.1). Sets the game's day/night designation to day, cascading any
     * daybound/nightbound transforms the change entails (CR 702.145e — back-face nightbound
     * permanents transform to their front). A no-op if it's already day. See
     * [com.wingedsheep.sdk.scripting.effects.SetDayNightEffect].
     */
    val BecomeDay: Effect =
        com.wingedsheep.sdk.scripting.effects.SetDayNightEffect(com.wingedsheep.sdk.core.DayNight.DAY)

    /**
     * "It becomes night" (CR 731.1). Sets the game's day/night designation to night, cascading any
     * daybound/nightbound transforms the change entails (CR 702.145b — front-face daybound
     * permanents transform to their back). A no-op if it's already night. Used by Into the Night.
     */
    val BecomeNight: Effect =
        com.wingedsheep.sdk.scripting.effects.SetDayNightEffect(com.wingedsheep.sdk.core.DayNight.NIGHT)

    /**
     * "[target]'s maximum hand size is reduced by [amount] for the rest of the game" (Inspired
     * Idea). A one-shot resolution effect that confers a permanent, accumulating, player-scoped
     * reduction (survives the source leaving the stack), distinct from the battlefield-only
     * [com.wingedsheep.sdk.scripting.SetMaximumHandSize] static. Repeat applications stack.
     */
    fun ReduceMaximumHandSize(
        amount: Int,
        target: EffectTarget = EffectTarget.Controller
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.ReduceMaximumHandSizeEffect(DynamicAmount.Fixed(amount), target)

    /** [DynamicAmount]-parameterized overload of [ReduceMaximumHandSize]. */
    fun ReduceMaximumHandSize(
        amount: DynamicAmount,
        target: EffectTarget = EffectTarget.Controller
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.ReduceMaximumHandSizeEffect(amount, target)

    /**
     * "[target] can't gain life for [duration]." A one-shot effect that tags the player directly,
     * so the lock is independent of the source (unlike the
     * [com.wingedsheep.sdk.scripting.PreventLifeGain] static replacement). Defaults to the rest of
     * the game (Screaming Nemesis). Non-player targets are a no-op.
     */
    fun LockLifeGain(
        target: EffectTarget = EffectTarget.PlayerRef(com.wingedsheep.sdk.scripting.references.Player.TargetPlayer),
        duration: com.wingedsheep.sdk.scripting.Duration = com.wingedsheep.sdk.scripting.Duration.Permanent
    ): Effect = com.wingedsheep.sdk.scripting.effects.LockLifeGainEffect(target, duration)

    /**
     * "[target] can't lose life for [duration]" (CR 119.8) — damage and life loss leave the total
     * unchanged and life can't be paid. The sibling of [LockLifeGain]; "your life total can't
     * change" is both (Flare of Fortitude). Defaults to the rest of the game.
     */
    fun LockLifeLoss(
        target: EffectTarget = EffectTarget.PlayerRef(com.wingedsheep.sdk.scripting.references.Player.TargetPlayer),
        duration: com.wingedsheep.sdk.scripting.Duration = com.wingedsheep.sdk.scripting.Duration.Permanent
    ): Effect = com.wingedsheep.sdk.scripting.effects.LockLifeLossEffect(target, duration)

    /**
     * "[target] can't get counters for [duration]" — no counter of any kind can be put on that
     * player (Suncleanser: "That player can't get counters for as long as this creature remains on
     * the battlefield", with [com.wingedsheep.sdk.scripting.Duration.WhileSourceOnBattlefield]).
     * For a permanent, grant `AbilityFlag.CANT_RECEIVE_COUNTERS` with [GrantKeyword] instead.
     */
    fun LockPlayerCounters(
        target: EffectTarget = EffectTarget.PlayerRef(com.wingedsheep.sdk.scripting.references.Player.TargetPlayer),
        duration: com.wingedsheep.sdk.scripting.Duration = com.wingedsheep.sdk.scripting.Duration.Permanent
    ): Effect = com.wingedsheep.sdk.scripting.effects.LockPlayerCountersEffect(target, duration)

    /**
     * "The Ring tempts you" (CR 701.54). The target player gets the Ring emblem (if they don't have
     * one), then chooses a creature they control to become their Ring-bearer. Defaults to the
     * controller. Tempting still happens even if the player controls no creatures.
     */
    fun TheRingTemptsYou(target: EffectTarget = EffectTarget.Controller): Effect =
        com.wingedsheep.sdk.scripting.effects.TheRingTemptsYouEffect(target)

    /**
     * "Amass [subtype] N" (CR 701.47). The controller puts N +1/+1 counters on an Army they
     * control, creating a 0/0 black [subtype] Army token first if they control no Army, and the
     * chosen Army becomes that subtype in addition to its other types.
     */
    fun Amass(count: Int, subtype: String): Effect =
        com.wingedsheep.sdk.scripting.effects.AmassEffect(DynamicAmount.Fixed(count), subtype)

    /** "Amass [subtype] X" with a dynamic amount (e.g. Fall of Cair Andros, The Mouth of Sauron). */
    fun Amass(amount: DynamicAmount, subtype: String): Effect =
        com.wingedsheep.sdk.scripting.effects.AmassEffect(amount, subtype)

    // =========================================================================
    // Return & Library Placement Effects
    // =========================================================================

    /**
     * Return to hand.
     *
     * Also the right facade for a **targeted** return out of a graveyard ("Return target creature
     * card from your graveyard to your hand"): the target requirement's own `zone = GRAVEYARD` is
     * re-checked at resolution under CR 608.2b, so the clause needs no `fromZone` guard.
     * [ReturnToHandFromGraveyard] is for the *self*-return, which has no target to re-check — see
     * its KDoc for why the two sentences take different effects.
     */
    fun ReturnToHand(target: EffectTarget): Effect =
        MoveToZoneEffect(target, Zone.HAND)

    /** Return the same permanent as the specified player next untaps their permanents. */
    fun ReturnToHand(target: EffectTarget, duringNextUntapOf: EffectTarget): Effect =
        MoveToZoneEffect(target, Zone.HAND, fromZone = Zone.BATTLEFIELD, duringNextUntapOf = duringNextUntapOf)

    /**
     * Put on top of library.
     */
    fun PutOnTopOfLibrary(target: EffectTarget): Effect =
        MoveToZoneEffect(target, Zone.LIBRARY, ZonePlacement.Top)

    /**
     * Put on the bottom of its owner's library (forced — no player choice). Mirror of
     * [PutOnTopOfLibrary]; used by graveyard-hate abilities like Sundering Archaic's
     * "{2}: Put target card from a graveyard on the bottom of its owner's library."
     */
    fun PutOnBottomOfLibrary(target: EffectTarget): Effect =
        MoveToZoneEffect(target, Zone.LIBRARY, ZonePlacement.Bottom)

    /**
     * Owner chooses to put target on top or bottom of their library.
     */
    fun PutOnTopOrBottomOfLibrary(target: EffectTarget): Effect =
        PutOnLibraryPositionOfChoiceEffect(
            target,
            listOf(LibraryChoicePosition.Top, LibraryChoicePosition.Bottom)
        )

    /**
     * Owner chooses to put target second from the top or on the bottom of their library.
     * Used by Temporal Cleansing.
     */
    fun PutSecondFromTopOrBottomOfLibrary(target: EffectTarget): Effect =
        PutOnLibraryPositionOfChoiceEffect(
            target,
            listOf(LibraryChoicePosition.SecondFromTop, LibraryChoicePosition.Bottom)
        )

    /**
     * Shuffle into library.
     *
     * [fromZone] guards a self-reference that names its origin — "shuffle this card into your
     * library from your graveyard" (Kogla and Yidaro): the move is skipped if the card has left that
     * zone by resolution, so a card exiled in response stays in exile. See [ReturnToHandFromGraveyard].
     */
    fun ShuffleIntoLibrary(target: EffectTarget, fromZone: Zone? = null): Effect =
        MoveToZoneEffect(target, Zone.LIBRARY, ZonePlacement.Shuffled, fromZone = fromZone)

    /**
     * Put into owner's library at a specific position from the top.
     * @param positionFromTop 0-indexed: 0 = top, 1 = second, 2 = third from top, etc.
     */
    fun PutIntoLibraryNthFromTop(target: EffectTarget, positionFromTop: Int): Effect =
        MoveToZoneEffect(target, Zone.LIBRARY, positionFromTop = DynamicAmount.Fixed(positionFromTop))

    /**
     * Put into owner's library "just beneath the top X cards of that library" — X read as the
     * effect resolves (Quarry Colossus: X is the number of Plains you control). X at or past the
     * library's size puts the card on the bottom; X = 0 puts it on top.
     */
    fun PutIntoLibraryBeneathTop(target: EffectTarget, cards: DynamicAmount): Effect =
        MoveToZoneEffect(target, Zone.LIBRARY, positionFromTop = cards)

    /**
     * Grant "may play from exile" permission to all cards in a named collection.
     * Does NOT waive mana cost — pair with [GrantPlayWithoutPayingCost] for free play.
     *
     * Set [ownerControls] for "its owner may cast/play that card" (each card's owner is the
     * grantee, and a turn-keyed [expiry] follows that owner's turns), and [castColorRestriction]
     * for "you may cast red spells from among them" — a cast-time check on the face being cast,
     * not a filter over the exiled cards ([castColorCount] is the same check for "spells with
     * exactly three colors", Meeting of the Five; [castSpellTypes] for "if it's a creature spell",
     * Vivien, Champion of the Wilds). Set [maxPlays] to cap the plays the grant authorises
     * across the whole group: `1` for "you may cast **a** spell from among them" (Chandra, Hope's
     * Beacon), `2` for "you may play up to two of those cards" (March of Reckless Joy).
     *
     * Set [fixedAlternativeManaCost] for a specific recast cost, as in [Airbend].
     * Set [entersTapped] for "each land played this way enters tapped" clauses
     * ([GameObjectFilter.Land], Lightstall Inquisitor) or "if you do, it enters tapped"
     * ([GameObjectFilter.Any], Kaldring, the Rimestaff). Pair with [GrantPlayWithCostIncrease] to also tax
     * spells cast via the permission.
     *
     * The grant also covers cards left in a **graveyard** — set [castFaceIndex] for
     * "you may cast it from your graveyard as an Adventure" (Mosswood Dreadknight), which
     * authorizes only the card's alternative face at that index.
     *
     * Set [spendAsAnyColor] for "you may spend colorless mana as though it were mana of any
     * color to cast that spell" (Abstruse Appropriation, [com.wingedsheep.sdk.scripting.effects.ManaSpentAsAnyColor.COLORLESS])
     * — narrower than [withAnyManaColor].
     * Set [withAnyManaColor] for "you may spend mana as though it were mana of any color to cast
     * those spells" (Stolen Strategy) — every colored pip relaxed, but `{C}` still needs colorless.
     */
    fun GrantMayPlayFromExile(
        from: String,
        expiry: com.wingedsheep.sdk.scripting.effects.MayPlayExpiry =
            com.wingedsheep.sdk.scripting.effects.MayPlayExpiry.EndOfTurn,
        withAnyManaType: Boolean = false,
        condition: com.wingedsheep.sdk.scripting.conditions.Condition? = null,
        entersTapped: GameObjectFilter? = null,
        onPlayRider: Effect? = null,
        insteadOfGraveyard: AfterResolveDestination? = null,
        nonLandOnly: Boolean = false,
        castFaceIndex: Int? = null,
        ownerControls: Boolean = false,
        castColorRestriction: Color? = null,
        castColorCount: Int? = null,
        castSpellTypes: Set<com.wingedsheep.sdk.core.CardType>? = null,
        maxPlays: Int? = null,
        onePerCardType: Boolean = false,
        spendAsAnyColor: com.wingedsheep.sdk.scripting.effects.ManaSpentAsAnyColor? = null,
        withAnyManaColor: Boolean = false,
        fixedAlternativeManaCost: ManaCost? = null
    ): Effect = GrantMayPlayFromExile(
        from = CollectionSlot(from),
        expiry = expiry,
        withAnyManaType = withAnyManaType,
        withAnyManaColor = withAnyManaColor,
        spendAsAnyColor = spendAsAnyColor,
        condition = condition,
        entersTapped = entersTapped,
        onPlayRider = onPlayRider,
        insteadOfGraveyard = insteadOfGraveyard,
        nonLandOnly = nonLandOnly,
        castFaceIndex = castFaceIndex,
        ownerControls = ownerControls,
        castColorRestriction = castColorRestriction,
        castColorCount = castColorCount,
        castSpellTypes = castSpellTypes,
        maxPlays = maxPlays,
        onePerCardType = onePerCardType,
        fixedAlternativeManaCost = fixedAlternativeManaCost
    )

    /**
     * Grant a "may cast from exile by waterbending {its mana value}" permission to every card in a
     * named collection (the cards must already be in exile). The alternative cost *replaces* each
     * card's printed cost with `{its mana value}` generic, paid as a **waterbend** (CR 701.67) — its
     * whole generic may be paid by tapping untapped artifacts/creatures, each {1} — instead of mana.
     * Models Hama, the Bloodbender: "For as long as you control Hama, you may cast the exiled card
     * during your turn by waterbending {X} rather than paying its mana cost, where X is its mana
     * value." The permission is granted to the effect's controller (not the card's owner) and lasts
     * until [expiry] — by default while the card stays exiled, [MayPlayExpiry.WhileYouControlSource]
     * for "for as long as you control Hama". [condition] is a gate re-checked on every query
     * (`IsYourTurn` for "during your turn").
     */
    fun WaterbendCastFromExile(
        from: String,
        condition: com.wingedsheep.sdk.scripting.conditions.Condition? = null,
        expiry: MayPlayExpiry = MayPlayExpiry.Permanent,
    ): Effect = GrantMayPlayFromExileEffect(
        from = from,
        expiry = expiry,
        condition = condition,
        fixedAlternativeCostIsManaValue = true,
        waterbend = true,
    )

    /**
     * Make every card in a named collection *plotted* (CR 718). The cards must already be in
     * exile (chain after a `MoveCollection` to `Zone.EXILE`). Each card gets the plotted
     * designation + a permanent free-cast-as-a-sorcery-on-a-later-turn permission — the Plot
     * keyword's state without the plot cost. Used by Make Your Own Luck ("it becomes plotted").
     */
    fun MakePlotted(from: String): Effect = MakePlottedEffect(from)

    /**
     * Grant "play without paying mana cost" permission to all cards in a named collection.
     * Card must still be in a playable zone (hand, or exile with GrantMayPlayFromExile).
     * Lasts this turn unless [expiry] says otherwise — match the paired grant's expiry for
     * "until the end of your next turn … without paying their mana costs". Set [ownerControls]
     * for "its owner may cast it without paying its mana cost", alongside the paired
     * [GrantMayPlayFromExile]`(ownerControls = true)`.
     */
    fun GrantPlayWithoutPayingCost(
        from: String,
        expiry: MayPlayExpiry = MayPlayExpiry.EndOfTurn,
        ownerControls: Boolean = false
    ): Effect = GrantPlayWithoutPayingCostEffect(from, expiry, ownerControls)

    /**
     * Require [additionalCost] when casting cards in a named collection. Compose with
     * [GrantMayPlayFromExile] and [GrantPlayWithoutPayingCost] for "pay [cost] rather than pay
     * its mana cost" permissions.
     */
    fun GrantPlayWithAdditionalCost(from: String, additionalCost: AdditionalCost): Effect =
        GrantPlayWithAdditionalCostEffect(from, additionalCost)

    /**
     * Tax spells cast from a named collection — each card in [from] gets a
     * generic-mana surcharge so the controller pays [amount] more to cast it.
     * Pair with [GrantMayPlayFromExile] for "each spell cast this way costs {N}
     * more to cast" clauses (Lightstall Inquisitor). [unlessTargets] waives the tax
     * when the spell targets a matching object — "if that spell doesn't target a
     * creature you control, it costs {8} more to cast this way" (Mavinda, Students' Advocate).
     */
    fun GrantPlayWithCostIncrease(from: String, amount: Int, unlessTargets: GameObjectFilter? = null): Effect =
        com.wingedsheep.sdk.scripting.effects.GrantPlayWithCostIncreaseEffect(from, amount, unlessTargets)

    /**
     * Grant a single target entity in exile permission to be cast without paying its mana cost.
     * [insteadOfGraveyard] is the cast-this-way destination rider — "If that spell would be put
     * into a graveyard, exile it instead" (`EXILE`) or "…put it on the bottom of its owner's
     * library instead" (`BOTTOM_OF_LIBRARY`, Quintorius, Loremaster).
     */
    fun GrantFreeCastTargetFromExile(
        target: EffectTarget,
        insteadOfGraveyard: AfterResolveDestination? = null
    ): Effect = GrantFreeCastTargetFromExileEffect(target, insteadOfGraveyard)

    /**
     * Mark a spell on the stack so that it is exiled with the given counters on
     * it instead of being put into its owner's graveyard when it resolves.
     * Used by triggered abilities that read like a replacement effect, e.g.
     * Goliath Daydreamer's "exile that card with a dream counter on it instead
     * of putting it into your graveyard as it resolves".
     */
    fun MarkSpellExileWithCounters(
        target: EffectTarget = EffectTarget.TriggeringEntity,
        counterType: CounterType = com.wingedsheep.sdk.core.CounterType.PLUS_ONE_PLUS_ONE,
        count: Int = 1,
        grantSuspend: Boolean = false
    ): Effect = com.wingedsheep.sdk.scripting.effects.MarkSpellExileWithCountersEffect(
        target = target,
        counterType = counterType,
        count = count,
        grantSuspend = grantSuspend
    )

    /**
     * Mark a spell on the stack so that it is exiled instead of being put into its owner's
     * graveyard as it resolves, and then [then] happens to the exiled card. Sibling of
     * [MarkSpellExileWithCounters] for triggered abilities that read like a replacement effect —
     * Lilah, Undefeated Slickshot ("If you do, it becomes plotted"), Feather, the Redeemed ("If you
     * do, return it to your hand at the beginning of the next end step"). With no [then] the spell is
     * only exiled (Sail into the West). Nothing happens if the spell is countered or fizzles.
     */
    fun MarkSpellExileOnResolve(
        then: com.wingedsheep.sdk.scripting.effects.ExiledSpellRider? = null,
        target: EffectTarget = EffectTarget.TriggeringEntity,
    ): Effect = com.wingedsheep.sdk.scripting.effects.MarkSpellExileOnResolveEffect(target = target, then = then)

    /**
     * Put onto the battlefield.
     *
     * [fromZone] gates the move on the card still being in that zone — "put this card from exile
     * onto the battlefield" (Torrent Elemental) does nothing if the card left exile before the
     * ability resolved (CR 400.7: it would be a new object). The graveyard case has its own facade,
     * [PutOntoBattlefieldFromGraveyard].
     */
    fun PutOntoBattlefield(target: EffectTarget, tapped: Boolean = false, fromZone: Zone? = null): Effect =
        MoveToZoneEffect(target, Zone.BATTLEFIELD, if (tapped) ZonePlacement.Tapped else ZonePlacement.Default, fromZone = fromZone)

    /**
     * Assimilate (Star Trek): "Put it onto the battlefield under your control with a +1/+1 counter.
     * It's a Borg artifact creature and loses all other creature types." — a move to the battlefield
     * under the effect's controller with a +1/+1 entry counter and
     * [EntersWithCharacteristics.assimilated] as its entry rider, so the permanent is already a Borg
     * artifact creature as it arrives (entry replacements and "whenever an artifact creature enters"
     * triggers see it). [target] may be in any zone — a graveyard card (Death Is Irrelevant) or an
     * exiled one. [fromZone] is the zone the card is assimilated from ("target creature card from a
     * graveyard" → `Zone.GRAVEYARD`): the move is skipped if it has left that zone, and the AI reads
     * a graveyard assimilation as recursion. For a card chosen at resolution, use a pipeline `move`
     * with the same rider.
     */
    fun Assimilate(target: EffectTarget, fromZone: Zone? = null): Effect = MoveToZoneEffect(
        target,
        Zone.BATTLEFIELD,
        fromZone = fromZone,
        controllerOverride = EffectTarget.Controller,
        entryCounters = listOf(EntryCounter(CounterType.PLUS_ONE_PLUS_ONE)),
        entersWith = com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics.assimilated()
    )

    /**
     * "Return target creature card from your graveyard to the battlefield." — the return that is
     * *guarded* on the card still being in the graveyard.
     *
     * [PutOntoBattlefield]'s sibling, and the difference is `fromZone`: the move is skipped if the
     * card has left the graveyard by resolution. 92 hand-written cards spell that guard by hand and
     * 3 omit it; naming it here is what stops the next card having to choose. Argentum Assay builds
     * this for the sentence, so a card that omits the guard shows up in the differential.
     *
     * [underYourControl] adds the "*under your control*" half — the card enters under the effect's
     * controller rather than under its owner (Scythe of the Wretched: "return that card to the
     * battlefield under your control"). It sets the same `controllerOverride` that
     * [PutOntoBattlefieldUnderYourControl] does; the two axes are independent, so a card wanting both
     * the graveyard guard and the control override says so here rather than reaching past the facade
     * for a raw `MoveToZoneEffect`.
     *
     * [tapped] is the third independent axis, and it was missing until Assay's recursion band went
     * looking: "Return this card from your graveyard to the battlefield **tapped**" (Reassembling
     * Skeleton, Haunted Dead, Persistent Specimen, Tunnel Rats, Teacher's Pest) had no way to say
     * *both*, so five cards reached for [PutOntoBattlefield] and silently dropped the guard this
     * facade exists to carry. A frozen parameter on a facade is a card's missing word.
     *
     * [entersWith] is the fourth: characteristics the card has as it enters — "they're 5/5 Elemental
     * creatures in addition to their other types" (Relive the Past). See `EntersWithCharacteristics`.
     */
    fun PutOntoBattlefieldFromGraveyard(
        target: EffectTarget,
        underYourControl: Boolean = false,
        tapped: Boolean = false,
        entersWith: com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics? = null
    ): Effect = MoveToZoneEffect(
        target,
        Zone.BATTLEFIELD,
        placement = if (tapped) ZonePlacement.Tapped else ZonePlacement.Default,
        fromZone = Zone.GRAVEYARD,
        controllerOverride = if (underYourControl) EffectTarget.Controller else null,
        entersWith = entersWith
    )

    /**
     * "Return this card from your graveyard to your hand." — [ReturnToHand] with the graveyard guard,
     * and [PutOntoBattlefieldFromGraveyard]'s sibling one destination over.
     *
     * The same `fromZone` and the same reason for it: the move is skipped if the card has left the
     * graveyard by the time the ability resolves. `ActivateAbilityHandler` checks an ability's
     * `activateFromZone` when it is *activated* and nothing re-checks it on resolution, so without
     * the guard a card exiled from the graveyard in response to its own ability still comes back —
     * from exile.
     *
     * **This is the self-return facade, and only the self-return.** The clause it exists for names no
     * target — the ability reaches for its own source, so nothing re-examines the card at resolution
     * and the guard is the only thing that can. Argentum Assay builds exactly this effect for that
     * sentence (`Recursion.kt`'s move table), so a *self*-return that omits the guard shows up in the
     * differential — every caller of this facade passes `EffectTarget.Self`, and the self-returns that
     * once omitted the guard were a live bug.
     *
     * A **targeted** graveyard return — "Return target creature card from your graveyard to your
     * hand" — writes plain [ReturnToHand] instead, and that is correct rather than a missing guard.
     * The requirement's own `zone = GRAVEYARD` is re-checked at resolution under CR 608.2b
     * (`StackResolver` re-validates, `TargetValidator` rejects a card no longer in that zone), so a
     * card exiled in response is no longer a legal target and the spell fizzles without needing
     * `fromZone`. Assay's `Graveyard.kt` row therefore builds no guard for that sentence —
     * deliberately, and the corpus's targeted returns agree — so writing one here would *create* a
     * divergence rather than fix one. The asymmetry with
     * [PutOntoBattlefieldFromGraveyard], whose targeted row does keep the guard, is empirical:
     * dropping it there was tried and the differential answered by breaking six cards.
     */
    fun ReturnToHandFromGraveyard(target: EffectTarget): Effect =
        MoveToZoneEffect(target, Zone.HAND, fromZone = Zone.GRAVEYARD)

    /**
     * Put onto the battlefield under your control (the effect controller's control).
     */
    fun PutOntoBattlefieldUnderYourControl(target: EffectTarget): Effect =
        MoveToZoneEffect(target, Zone.BATTLEFIELD, controllerOverride = EffectTarget.Controller)

    /**
     * Return this card from its current zone to the battlefield face down under your control.
     * Used by Ashcloud Phoenix and similar cards that return as morph creatures.
     * Only moves if the card is currently in [fromZone] (defaults to GRAVEYARD).
     */
    fun PutOntoBattlefieldFaceDown(
        target: EffectTarget = EffectTarget.Self,
        controllerOverride: EffectTarget = EffectTarget.Controller,
        fromZone: Zone? = Zone.GRAVEYARD
    ): Effect = MoveToZoneEffect(
        target = target,
        destination = Zone.BATTLEFIELD,
        controllerOverride = controllerOverride,
        fromZone = fromZone,
        faceDown = FaceDownMode.MORPH
    )

    /**
     * Return this card from its current zone to the battlefield attached to the target.
     * Used by the Dragon aura cycle (Dragon Shadow, Dragon Breath, etc.).
     *
     * [target] may name a **player** as well as a permanent — "attached to target opponent" for a
     * Curse — and [transformed] returns the card back face up (Radiant Grace's
     * "return this card to the battlefield transformed under your control attached to target
     * opponent"). [controllerOverride] names who controls the returned Aura when the printed text
     * says "under your control" and the host is a permanent another player may control (Vengeful
     * Strangler: `controllerOverride = EffectTarget.Controller`).
     */
    fun ReturnSelfToBattlefieldAttached(
        target: EffectTarget = EffectTarget.TriggeringEntity,
        transformed: Boolean = false,
        controllerOverride: EffectTarget? = null,
    ): Effect = ReturnSelfToBattlefieldAttachedEffect(target, transformed, controllerOverride)

    /**
     * "Return it to the battlefield. It's an Aura enchantment with enchant [enchant] and \"…\", and
     * it loses all other abilities" — the card enters already an Aura, its controller choosing what it
     * enchants as it enters (Harold and Bob, First Numens; Bronzehide Lion). Pass
     * `losesOtherAbilities = false` when the text doesn't strip them (Old-Growth Troll). See
     * [PutOntoBattlefieldAsAuraEffect].
     */
    fun PutOntoBattlefieldAsAura(
        enchant: GameObjectFilter,
        grantedStaticAbilities: List<com.wingedsheep.sdk.scripting.StaticAbility> = emptyList(),
        grantedAbilities: List<com.wingedsheep.sdk.scripting.ActivatedAbility> = emptyList(),
        target: EffectTarget = EffectTarget.Self,
        fromZone: Zone? = Zone.GRAVEYARD,
        losesOtherAbilities: Boolean = true,
    ): Effect = PutOntoBattlefieldAsAuraEffect(
        enchant, grantedStaticAbilities, grantedAbilities, target, fromZone, losesOtherAbilities
    )

    /**
     * "Return this card to the battlefield under your control as a non-Aura enchantment. It loses
     * \"enchant creature\" and gains \"…\"" (Takklemaggot) — the card enters unattached, no longer an
     * Aura, keeping its other abilities. [chosenPlayer] is recorded as its `Player.ChosenPlayer`.
     * See [com.wingedsheep.sdk.scripting.effects.PutOntoBattlefieldAsNonAuraEffect].
     */
    fun PutOntoBattlefieldAsNonAura(
        grantedTriggeredAbilities: List<com.wingedsheep.sdk.scripting.TriggeredAbility> = emptyList(),
        chosenPlayer: EffectTarget? = null,
        target: EffectTarget = EffectTarget.Self,
        fromZone: Zone? = Zone.GRAVEYARD,
    ): Effect = com.wingedsheep.sdk.scripting.effects.PutOntoBattlefieldAsNonAuraEffect(
        grantedTriggeredAbilities, chosenPlayer, target, fromZone
    )

    /**
     * Take the top card from the source's linked exile pile and put it into your hand.
     * Used by Parallel Thoughts and similar cards.
     */
    fun TakeFromLinkedExile(): Effect = ExilePatterns.takeFromLinkedExile()

    /**
     * Repeatedly exile cards from the top of your library until you exile a card
     * matching [matchFilter], then put that card into your hand. If the card's mana
     * value is at least [repeatIfManaValueAtLeast], repeat the process. Deal
     * [damagePerCard] damage to you for each card put into your hand this way.
     *
     * Used for Demonlord Belzenlok and similar repeating exile-to-hand effects.
     */
    fun ExileFromTopRepeating(
        matchFilter: GameObjectFilter = GameObjectFilter.Nonland,
        repeatIfManaValueAtLeast: Int = 4,
        damagePerCard: Int = 1
    ): Effect = ExileFromTopRepeatingEffect(matchFilter, repeatIfManaValueAtLeast, damagePerCard)

    /**
     * For each matching player, exile cards from the top of their library until
     * the total mana value of cards exiled this way for that player reaches at
     * least [threshold]. All exiled card entity IDs are stored in the pipeline
     * collection [storeAs] for downstream pipeline steps (e.g., granting free
     * cast permission via [GrantMayPlayFromExileEffect] +
     * [GrantPlayWithoutPayingCostEffect]).
     *
     * Used for Dream Harvest ("Each opponent exiles cards from the top of their
     * library until they have exiled cards with total mana value 5 or greater").
     */
    fun ExileLibraryUntilManaValue(
        players: Player = Player.EachOpponent,
        threshold: Int,
        storeAs: String
    ): Effect = ExileLibraryUntilManaValueEffect(
        players = players,
        threshold = DynamicAmount.Fixed(threshold),
        storeAs = storeAs
    )

    /**
     * Cascade (CR 702.85). Resolves the cascade ability of the triggering spell.
     * Reads the triggering spell's mana value from the trigger context, then
     * exiles top of library until a nonland card with lower mana value is
     * exiled, lets the controller cast it for free, and puts the remaining
     * exiled cards on the bottom of the library in a random order.
     */
    val Cascade: Effect = com.wingedsheep.sdk.scripting.effects.CascadeEffect

    /**
     * Discover N (CR 701.57). Exile from the top of your library until a nonland card
     * with mana value [amount] or less is exiled; cast it for free or put it into your
     * hand; bottom the rest in a random order. Fixed-threshold form ("Discover 4/5/10").
     *
     * @param storeDiscoveredAs publish the discovered card to this pipeline collection.
     * @param thenEffect resolved after the discover, only if a card was discovered
     *   (Hit the Mother Lode's "…create Treasure tokens equal to the difference").
     */
    fun Discover(
        amount: Int,
        storeDiscoveredAs: String? = null,
        thenEffect: Effect? = null,
    ): Effect = com.wingedsheep.sdk.scripting.effects.DiscoverEffect(
        DynamicAmount.Fixed(amount), storeDiscoveredAs, thenEffect
    )

    /**
     * Discover N with a dynamic threshold ("Discover X, where X is that spell's mana
     * value" — Hurl into History). See the fixed-threshold overload for the parameters.
     */
    fun Discover(
        amount: DynamicAmount,
        storeDiscoveredAs: String? = null,
        thenEffect: Effect? = null,
    ): Effect = com.wingedsheep.sdk.scripting.effects.DiscoverEffect(
        amount, storeDiscoveredAs, thenEffect
    )

    // =========================================================================
    // Stat, Keyword, Ability, Counter & Type Effects
    // =========================================================================

    /** Switch power and toughness after other stat changes for the given duration. */
    fun SwitchPowerToughness(
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = SwitchPowerToughnessEffect(target, duration)

    /**
     * Modify power and toughness for the given [duration] (default: until end of turn).
     * Pass [com.wingedsheep.sdk.scripting.Duration.WhileSourceTapped] for the Antiquities
     * "tap-locked" buffs (Ashnod's Battle Gear, Tawnos's Weaponry) — the bonus persists for as
     * long as the source artifact remains tapped and ends when it untaps.
     */
    fun ModifyStats(
        power: Int,
        toughness: Int,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect =
        ModifyStatsEffect(power, toughness, target, duration)

    /**
     * Modify power and toughness by dynamic amounts.
     * Used for effects like "Target creature gets -X/-X where X is the number of Zombies."
     */
    fun ModifyStats(
        power: DynamicAmount,
        toughness: DynamicAmount,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect =
        ModifyStatsEffect(power, toughness, target, duration)

    /**
     * Grant hexproof to a target (player or permanent) until end of turn.
     * For players: adds PlayerHexproofComponent.
     * For permanents: creates a floating effect granting the Hexproof keyword.
     */
    fun GrantHexproof(target: EffectTarget = EffectTarget.Controller, duration: Duration = Duration.EndOfTurn): Effect =
        GrantEvasionKeywordEffect(Keyword.HEXPROOF, target, duration)

    /**
     * Grant "hexproof from [from]" (CR 702.11d) to a target player or permanent — Veil of
     * Summer's "You … gain hexproof from blue and from black until end of turn"
     * (`ProtectionScope.Colors(setOf(Color.BLUE, Color.BLACK))`). A player can't be targeted by
     * matching spells or abilities from matching sources their opponents control; a permanent
     * gains the projected `HEXPROOF_FROM_*` keywords a printed hexproof-from carries.
     */
    fun GrantHexproofFrom(
        from: ProtectionScope,
        target: EffectTarget = EffectTarget.Controller,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantEvasionKeywordEffect(Keyword.HEXPROOF, target, duration, from)

    /**
     * Grant shroud to a target (player or permanent) until end of turn.
     * For players: adds PlayerShroudComponent.
     * For permanents: creates a floating effect granting the Shroud keyword.
     */
    fun GrantShroud(target: EffectTarget = EffectTarget.Controller, duration: Duration = Duration.EndOfTurn): Effect =
        GrantEvasionKeywordEffect(Keyword.SHROUD, target, duration)

    /**
     * Grant a keyword to a target. [fixedWord]: the card doesn't print the word in it, so a text change
     * leaves it — one of the five branches of "landwalk of the chosen type" (Giant Slug).
     */
    fun GrantKeyword(
        keyword: Keyword,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn,
        condition: com.wingedsheep.sdk.scripting.conditions.Condition? = null,
        fixedWord: Boolean = false
    ): Effect =
        GrantKeywordEffect(keyword.name, target, duration, condition, fixedWord = fixedWord)

    /**
     * Mark a permanent as unable to regenerate. Composed *before* a destroy for the "destroy it, it
     * can't be regenerated" wording (see [Destroy]'s `noRegenerate`), but also useful on its own as
     * a standing rider on a creature that was merely damaged — Runesword.
     */
    fun CantBeRegenerated(target: EffectTarget): Effect =
        CantBeRegeneratedEffect(target)

    /** Create a regeneration shield for the target permanent. */
    fun Regenerate(
        target: EffectTarget,
        whenRegenerated: Effect? = null,
        riderTiming: ReplacementRiderTiming = ReplacementRiderTiming.WHEN_YOU_DO
    ): Effect = com.wingedsheep.sdk.scripting.effects.RegenerateEffect(target, whenRegenerated, riderTiming)

    /**
     * "If it would die this turn, exile it instead." Marks a creature so its death is replaced by
     * exile; a no-op on a non-creature. Composed after damage (Carbonize) or granted as a rider
     * on a creature that deals damage (Runesword). Pass [Duration.Permanent] for a creature that
     * *gains* "If this creature would die, exile it instead" (Can't Stay Away): the mark then lasts
     * until the creature leaves the battlefield.
     */
    fun MarkExileOnDeath(target: EffectTarget, duration: Duration = Duration.EndOfTurn): Effect =
        com.wingedsheep.sdk.scripting.effects.MarkExileOnDeathEffect(target, duration)

    /**
     * Grant an ability flag to a target.
     */
    fun GrantKeyword(
        flag: AbilityFlag,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect =
        GrantKeywordEffect(flag.name, target, duration)

    /**
     * Grant a **point-of-use** static ability to a target until end of turn (or another
     * [duration]) — e.g. [com.wingedsheep.sdk.scripting.CantBeBlockedByMoreThan] so the combat
     * blocker validation honors a temporarily-conferred "can't be blocked by more than one
     * creature" (Full Steam Ahead). Compose inside [ForEachInGroup] with
     * [EffectTarget.IterationEntity] for "each creature you control gains ...".
     *
     * The grant lands in `GameState.grantedStaticAbilities`, which the combat, casting, and
     * activation checks read alongside a permanent's printed statics. A grant to a battlefield
     * permanent also projects: the part of the ability that lowers to a continuous effect when
     * printed (`GrantKeyword`, `ModifyStats`, `CantBlock`, `GrantWard`'s WARD keyword, …) is lowered
     * from the holder exactly as the printed form would be. A granted `GrantWard` also gets its ward
     * trigger — "until end of turn, this land becomes a 7/7 blue Giant creature with ward {3}" (Hall
     * of Storm Giants) is `BecomeCreature` + `GrantStaticAbility(GrantWard(cost, Filters.Self), Self)`.
     *
     * Pass `gainsAbility = false` when the card states a quality of the permanent rather than saying it
     * gains an ability ("target creature can't be blocked by Walls this turn", detain — CR 113.12).
     */
    fun GrantStaticAbility(
        ability: com.wingedsheep.sdk.scripting.StaticAbility,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn,
        gainsAbility: Boolean = true
    ): Effect = GrantStaticAbilityEffect(ability, target, duration, gainsAbility)

    /**
     * [target] gains a triggered ability until [duration] ends — "until end of turn, target creature
     * gains 'When this creature dies, …'".
     */
    fun GrantTriggeredAbility(
        ability: TriggeredAbility,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn,
        onlyIfAbsent: Boolean = false,
        carry: List<CollectionSlot> = emptyList()
    ): Effect = GrantTriggeredAbilityEffect(ability, target, duration, onlyIfAbsent, carry.map { it.key })

    /** [target] gains a state-triggered ability (CR 603.8) until [duration] ends (Olivia, Crimson Bride). */
    fun GrantStateTriggeredAbility(
        ability: StateTriggeredAbility,
        target: EffectTarget,
        duration: Duration = Duration.Permanent
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantStateTriggeredAbilityEffect(ability, target, duration)

    /** [target] gains an activated ability until [duration] ends ("… gains '{T}: Add {G}{G}{G}'"). */
    /** Grant a repeatable special action. It executes immediately and retains this resolution's context. */
    fun GrantPlayerAction(
        cost: com.wingedsheep.sdk.scripting.costs.PayCost,
        effect: Effect,
        timing: com.wingedsheep.sdk.scripting.effects.PlayerActionTiming,
        actionDescription: String,
        target: EffectTarget = EffectTarget.Controller,
        duration: Duration = Duration.EndOfTurn,
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantPlayerActionEffect(
        cost, effect, timing, target, duration, actionDescription
    )

    fun GrantActivatedAbility(
        ability: ActivatedAbility,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn,
        restrictActivationTo: EffectTarget? = null
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantActivatedAbilityEffect(
        ability, target, duration, restrictActivationTo
    )

    /** Every permanent matching [filter] gains an activated ability until [duration] ends (Song of Freyalise). */
    fun GrantActivatedAbilityToGroup(
        ability: ActivatedAbility,
        filter: GroupFilter = GroupFilter.AllCreaturesYouControl,
        duration: Duration = Duration.EndOfTurn
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantActivatedAbilityToGroupEffect(ability, filter, duration)

    /**
     * "Enchanted creature and other creatures that share a creature type with it get
     * [powerModifier]/[toughnessModifier] and gain [keyword] / protection from [protectionColors]
     * until end of turn" — the Onslaught Crown cycle.
     */
    fun GrantToEnchantedCreatureTypeGroup(
        powerModifier: Int = 0,
        toughnessModifier: Int = 0,
        keyword: Keyword? = null,
        protectionColors: Set<Color> = emptySet(),
        duration: Duration = Duration.EndOfTurn
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantToEnchantedCreatureTypeGroupEffect(
        powerModifier, toughnessModifier, keyword, protectionColors, duration
    )

    /**
     * "[target] gains all activated abilities of [donor] until end of turn" — Quicksilver Elemental.
     *
     * The abilities are **snapshotted as this resolves** and granted with [target] as their source
     * (CR 113.7), so `{T}` and self-references inside a copied ability bind to the permanent that
     * gained it. Only activated abilities activatable from the battlefield are copied, mana
     * abilities included. Use the static
     * [com.wingedsheep.sdk.scripting.GainActivatedAbilitiesOfPermanents] instead when the donors are
     * a *filter* re-read continuously (Sharkey, Marvin) rather than a target picked on resolution.
     */
    fun GainAllActivatedAbilitiesOf(
        donor: EffectTarget,
        target: EffectTarget = EffectTarget.Self,
        duration: Duration = Duration.EndOfTurn,
        substituteColor: Color? = null,
    ): Effect = com.wingedsheep.sdk.scripting.effects.GainAllActivatedAbilitiesOfEffect(
        donor = donor, target = target, duration = duration, substituteColor = substituteColor
    )

    /**
     * Grant a replacement effect to a target for a duration — the runtime sibling of a printed
     * [com.wingedsheep.sdk.scripting.ReplacementEffect]. Anchored to [target] (defaults to the
     * resolving source); the grant's controller is the target's controller. Granting a
     * [com.wingedsheep.sdk.scripting.RedirectZoneChange] gives a durational "if X would be put
     * into a graveyard this turn, exile it instead" rider (Forgotten Cellar); a damage replacement
     * such as [com.wingedsheep.sdk.scripting.SetDamageAmount] gives "if a source would deal damage
     * this turn, it deals 2 damage instead" (Equal Treatment).
     */
    fun GrantReplacementEffect(
        replacement: com.wingedsheep.sdk.scripting.ReplacementEffect,
        target: EffectTarget = EffectTarget.Self,
        duration: Duration = Duration.EndOfTurn,
        yours: Boolean = false
    ): Effect = GrantReplacementEffectEffect(replacement, target, duration, yours)

    /**
     * "The next time damage would be dealt to [target] this turn, [instead] instead" (Kill-Suit
     * Cultist) — a one-shot [com.wingedsheep.sdk.scripting.ReplaceDamageWith] on that permanent. All the
     * damage it would be dealt at once, from however many sources, is replaced together and uses the
     * effect up; it isn't prevention, so damage that can't be prevented is replaced too.
     *
     * [instead] may name the permanent as [EffectTarget.TriggeringEntity] ("that creature"), the
     * total as [com.wingedsheep.sdk.dsl.DynamicAmounts.wouldBeDamage] ("that much"), and you as "you".
     */
    fun ReplaceNextDamage(target: EffectTarget, instead: Effect): Effect = GrantReplacementEffect(
        com.wingedsheep.sdk.scripting.ReplaceDamageWith(instead),
        target,
        Duration.NextUse("damage would be dealt to ${target.description}"),
        yours = true
    )

    /**
     * Mark a permanent so that if it would leave the battlefield, it is exiled instead.
     * Used by Kheru Lich Lord, Whip of Erebos, Sneak Attack, etc.
     */
    fun GrantExileOnLeave(target: EffectTarget): Effect =
        GrantExileOnLeaveEffect(target)

    /**
     * Grant a keyword to all attacking creatures that were blocked by the target creature.
     * "Creatures that were blocked by that creature this combat gain [keyword] until end of turn."
     */
    fun GrantKeywordToAttackersBlockedBy(
        keyword: Keyword,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantKeywordToAttackersBlockedByEffect(target, keyword.name, duration)

    /**
     * Remove a keyword from a single target.
     * "It loses defender."
     */
    fun RemoveKeyword(keyword: Keyword, target: EffectTarget, duration: Duration = Duration.EndOfTurn): Effect =
        RemoveKeywordEffect(keyword.name, target, duration)

    /**
     * Remove an ability flag from a single target.
     */
    fun RemoveKeyword(flag: AbilityFlag, target: EffectTarget, duration: Duration = Duration.EndOfTurn): Effect =
        RemoveKeywordEffect(flag.name, target, duration)

    /** "Target creature loses all landwalk abilities" (Hammerheim): every variant, none of whose words the card prints. */
    fun RemoveAllLandwalk(target: EffectTarget, duration: Duration = Duration.EndOfTurn): Effect =
        Composite(
            Keyword.LANDWALK.map { RemoveKeywordEffect(it.name, target, duration, fixedWord = true) },
            descriptionOverride = "${target.description} loses all landwalk abilities ${duration.description}".trimEnd(),
        )

    /**
     * "Target creature loses all 'bands with other' abilities" (CR 702.22b — Shelkin Brownie,
     * Tolaria): removes every [KeywordAbility.BandsWithOther], whatever its quality. Removing
     * [Keyword.BANDING] already does this too, so "loses banding and all 'bands with other'
     * abilities" is just `RemoveKeyword(Keyword.BANDING, …)`.
     */
    fun RemoveAllBandsWithOther(target: EffectTarget, duration: Duration = Duration.EndOfTurn): Effect =
        RemoveKeywordEffect(KeywordAbility.BandsWithOther.FAMILY_KEYWORD, target, duration)

    /**
     * Remove all abilities from a target creature until end of turn (or other duration).
     * "Target creature loses all abilities until end of turn."
     */
    fun RemoveAllAbilities(target: EffectTarget, duration: Duration = Duration.EndOfTurn): Effect =
        RemoveAllAbilitiesEffect(target, duration)

    /**
     * Remove all creature types from a target creature.
     * "Target creature loses all creature types until end of turn."
     */
    fun LoseAllCreatureTypes(target: EffectTarget, duration: Duration = Duration.EndOfTurn): Effect =
        LoseAllCreatureTypesEffect(target, duration)

    /**
     * Set creature subtypes for a single target.
     * "It becomes a Bird Giant."
     */
    fun SetCreatureSubtypes(subtypes: Set<String>, target: EffectTarget = EffectTarget.Self, duration: Duration = Duration.Permanent): Effect =
        SetCreatureSubtypesEffect(subtypes, target, duration)

    /**
     * Add a creature subtype in addition to other types.
     * "It becomes a Zombie in addition to its other types."
     */
    fun AddCreatureType(subtype: String, target: EffectTarget = EffectTarget.Self, duration: Duration = Duration.Permanent): Effect =
        AddCreatureTypeEffect(subtype, target, duration)

    /**
     * [target] becomes the creature type of the controller's choice, other than [excludedTypes]
     * (the Mistform cycle: "becomes the creature type of your choice until end of turn").
     */
    fun BecomeCreatureType(
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn,
        excludedTypes: List<String> = emptyList()
    ): Effect = com.wingedsheep.sdk.scripting.effects.BecomeCreatureTypeEffect(target, duration, excludedTypes)

    /**
     * Change the text of [target] by replacing all instances of one creature type with another of
     * the controller's choice, other than [excludedTypes] (Artificial Evolution). A
     * [replacementType] fixes the new type, so the controller picks only the type it replaces
     * ("replacing all instances of one creature type with Vampire" — New Blood).
     */
    fun ChangeCreatureTypeText(
        target: EffectTarget,
        excludedTypes: List<String> = emptyList(),
        replacementType: String? = null
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.ChangeCreatureTypeTextEffect(target, excludedTypes, replacementType)

    /** Every creature matching [filter] becomes [subtypes] (replacing its creature types) until [duration] ends. */
    fun SetGroupCreatureSubtypes(
        subtypes: Set<String>,
        filter: GroupFilter = GroupFilter.AllCreaturesYouControl,
        duration: Duration = Duration.EndOfTurn
    ): Effect = com.wingedsheep.sdk.scripting.effects.SetGroupCreatureSubtypesEffect(subtypes, filter, duration)

    /**
     * Add counters. [asCost] marks them as paying a cost, which Doubling Season's "if an effect
     * would put" doesn't see.
     */
    fun AddCounters(counterType: CounterType, count: Int, target: EffectTarget, asCost: Boolean = false): Effect =
        AddCountersEffect(counterType, count, target, asCost)

    /**
     * Adapt [amount] (CR 701.46a): if [target] has no +1/+1 counters on it, put [amount] +1/+1
     * counters on it. Use this rather than an `If` over `AddCounters` so an
     * [AdaptAsThoughNoCounters] shield can see the adapt.
     */
    fun Adapt(amount: Int, target: EffectTarget = EffectTarget.Self): Effect =
        com.wingedsheep.sdk.scripting.effects.AdaptEffect(amount, target)

    /**
     * "The next time [target] adapts this turn, it adapts as though it had no +1/+1 counters on
     * it." — Biomancer's Familiar. Consumed by that creature's next [Adapt].
     */
    fun AdaptAsThoughNoCounters(target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.AdaptAsThoughNoCountersEffect(target)

    /**
     * Add a dynamic number of counters.
     */
    fun AddDynamicCounters(
        counterType: CounterType,
        amount: DynamicAmount,
        target: EffectTarget,
        asCost: Boolean = false,
        fromKeyword: com.wingedsheep.sdk.core.Keyword? = null
    ): Effect = AddDynamicCountersEffect(counterType, amount, target, asCost, fromKeyword)

    /**
     * Put a player-chosen number (0 up to [max]) of a single kind of counter on a target.
     * "Put up to N [counterType] counters on target" — the single-kind mirror of
     * [Effects.RemoveAnyNumberOfCounters] / [RemoveAnyNumberOfCountersEffect].
     */
    fun AddCountersUpTo(counterType: CounterType, max: Int, target: EffectTarget): Effect =
        AddCountersUpToEffect(counterType, DynamicAmount.Fixed(max), target)

    /** [AddCountersUpTo] with a dynamic ceiling ("put up to X counters"). */
    fun AddCountersUpTo(counterType: CounterType, max: DynamicAmount, target: EffectTarget): Effect =
        AddCountersUpToEffect(counterType, max, target)

    /**
     * "Choose a kind of counter on [target]. Put [count] additional counter(s) of that kind on
     * it." — the player picks among the kinds already there (no prompt when only one). The
     * one-kind sibling of the targeted [Proliferate]. Ichormoon Gauntlet.
     */
    fun AddCountersOfChosenKind(
        target: EffectTarget = EffectTarget.ContextTarget(0),
        count: Int = 1,
        kindFrom: com.wingedsheep.sdk.scripting.effects.CounterKindSource =
            com.wingedsheep.sdk.scripting.effects.CounterKindSource.RECIPIENT,
        atRandom: Boolean = false,
        storePlacementsAs: String? = null,
        chooseFrom: EffectTarget? = null,
        onlyIfMissing: Boolean = false,
        putOnOtherCreatures: Boolean = false,
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.AddCountersOfChosenKindEffect(
            target, count, kindFrom, atRandom = atRandom, storePlacementsAs = storePlacementsAs,
            chooseFrom = chooseFrom, onlyIfMissing = onlyIfMissing, putOnOtherCreatures = putOnOtherCreatures,
        )

    /**
     * "Choose a kind of counter [at random] that [target] doesn't have on it from among [kinds].
     * Put [count] counter(s) of that kind on it" (Crystalline Giant) — the printed-list form of
     * [AddCountersOfChosenKind] (`kindFrom = LISTED_ABSENT`). Candidates are read at resolution;
     * none left is a no-op.
     */
    fun AddCounterOfAbsentKind(
        kinds: List<CounterType>,
        target: EffectTarget = EffectTarget.Self,
        count: Int = 1,
        atRandom: Boolean = false
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.AddCountersOfChosenKindEffect(
            target, count, com.wingedsheep.sdk.scripting.effects.CounterKindSource.LISTED_ABSENT, kinds, atRandom
        )

    /**
     * "Remove [count] counter(s) of that kind from [target]" — the kind an enclosing
     * [ForEachCounterKindOn] / [ForEachCounterKindAmong] loop is visiting (Dramatist's Puppet's
     * "or remove one from it"); the removing counterpart of
     * `AddCountersOfChosenKind(kindFrom = ITERATION)`. For a player-chosen kind use
     * [RemoveCounterOfAnyKind].
     */
    fun RemoveCountersOfIteratedKind(
        target: EffectTarget = EffectTarget.ContextTarget(0),
        count: Int = 1
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.RemoveCountersOfIteratedKindEffect(target, count)

    /**
     * Put every counter that was on the triggering source onto a target.
     * Reads the source's last-known counter map (captured on leave-battlefield),
     * not just +1/+1 counters. Use for "put its counters on target creature you
     * control" style triggered abilities (e.g., Essence Channeler).
     */
    fun MoveAllLastKnownCounters(target: EffectTarget): Effect =
        PutSameCountersEffect(target)

    /** Put a copy of the counters on [source] onto [target], leaving [source] unchanged. */
    fun CopyCounters(source: EffectTarget, target: EffectTarget): Effect =
        PutSameCountersEffect(target, copyFrom = source)

    fun RepeatCounterPlacement(target: EffectTarget): Effect =
        PutSameCountersEffect(target, fromPlacement = true)

    /**
     * Install a temporary, duration-scoped counter-placement *modifier* controlled by the
     * resolving ability's controller — the activated/spell-granted analogue of the static
     * `ModifyCounterPlacement` replacement (Hardened Scales).
     *
     * While active, if a player matching [placer] (default: the controller; Player.Any for the
     * passive "would be put") would put counters matching [counterType] (null = every kind, each
     * kind its own placement) on a recipient matching [recipient] (resolved relative to that
     * controller — the default "a creature you control" means a creature the controller
     * controls), [modifier] additional counters are placed instead. The store is consulted from the single counter-placement chokepoint, so every
     * counter-adding effect honors it; it expires per [duration] (default end of turn).
     *
     * Defaults reproduce the common case (+1/+1, creature you control, until end of turn), which is
     * Prairie Dog's "{4}{W}: Until end of turn, if you would put one or more +1/+1 counters on a
     * creature you control, put that many plus one +1/+1 counters on it instead." Brad Boimler
     * (TRK) is `counterType = null, recipient = PermanentYouControl, placer = Player.Any`.
     */
    fun GrantCounterPlacementModifier(
        modifier: Int = 1,
        duration: Duration = Duration.EndOfTurn,
        counterType: CounterType? =
            CounterType.PLUS_ONE_PLUS_ONE,
        recipient: com.wingedsheep.sdk.scripting.events.Recipient =
            com.wingedsheep.sdk.scripting.events.Recipient.CreatureYouControl,
        placer: com.wingedsheep.sdk.scripting.references.Player =
            com.wingedsheep.sdk.scripting.references.Player.You
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.GrantCounterPlacementModifierEffect(
            modifier = modifier,
            duration = duration,
            counterType = counterType,
            recipient = recipient,
            placer = placer
        )

    /**
     * Double the number of counters of [counterType] already on a target (one-shot).
     * Reads the current count and puts that many more on the target, so the total
     * doubles. Distinct from the [ScaleCounterPlacement] replacement, which doubles
     * counters as they are placed in the future. Used by Sage of the Fang.
     */
    fun DoubleCounters(
        counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
        target: EffectTarget
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.DoubleCountersEffect(counterType, target)

    /**
     * "Double the number of each kind of counter on [target]" — the every-kind twin of
     * [DoubleCounters]. Each counter kind currently on the target is doubled independently,
     * so per-kind placement replacements (Hardened Scales, Branching Evolution) apply as
     * normal. No-op when the target has no counters at all. Used by Zimone, Paradox Sculptor.
     */
    fun DoubleAllCounters(
        target: EffectTarget
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.DoubleCountersEffect(counterType = null, target = target)

    /**
     * Remove counters of a given type from a target. A target carrying fewer than `count`
     * counters of that type loses as many as it has.
     */
    fun RemoveCounters(counterType: CounterType, count: Int, target: EffectTarget): Effect =
        RemoveCountersEffect(counterType, DynamicAmount.Fixed(count), target)

    /**
     * [RemoveCounters] with a resolution-time count — "remove that many reprieve counters from
     * this creature" (Magnanimous Magistrate). As a [MayPay] cost it is all-or-nothing: the "yes"
     * is only offered when the target carries the full amount.
     */
    fun RemoveCounters(counterType: CounterType, count: DynamicAmount, target: EffectTarget): Effect =
        RemoveCountersEffect(counterType, count, target)

    /**
     * Remove any number of counters from a target permanent. The controller chooses
     * how many of each kind to remove (one prompt per counter kind currently on the
     * target). Used by Rhys, the Evermore.
     */
    fun RemoveAnyNumberOfCounters(target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.RemoveAnyNumberOfCountersEffect(target)

    /**
     * Remove up to [maxCount] counters total (across all kinds) from a target permanent. The
     * controller chooses how many of each kind to remove, capped at [maxCount] counters in total —
     * the budget-capped form of [RemoveAnyNumberOfCounters] (same effect, with `maxTotal` set).
     * Used by Heartless Act's "Remove up to three counters from target creature".
     */
    fun RemoveCountersUpTo(maxCount: Int, target: EffectTarget): Effect =
        RemoveCountersUpTo(DynamicAmount.Fixed(maxCount), target)

    /** [RemoveCountersUpTo] with a resolution-time budget ("remove up to X counters", Hex Parasite). */
    fun RemoveCountersUpTo(maxCount: DynamicAmount, target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.RemoveAnyNumberOfCountersEffect(target, maxTotal = maxCount)

    /**
     * "Remove a counter from [target]" — the player picks *which kind*, but not *whether*. The
     * floored form of [RemoveCountersUpTo]: exactly [count] counters come off, chosen across
     * whatever kinds the permanent carries.
     *
     * Reach for this, not `RemoveCountersUpTo(1, …)`, whenever a payoff hangs off the removal
     * ("remove a counter … when you do, …", Leatherhead, Swamp Stalker; "… if you do, draw a card",
     * Mister Hyde, Monster Within). A bare ceiling lets the player answer 0 to every prompt and
     * still succeed, which fires the payoff for free. Use [RemoveCountersUpTo] only where the card
     * really does say "up to".
     */
    fun RemoveCounterOfAnyKind(
        target: EffectTarget,
        count: Int = 1
    ): Effect = RemoveCounterOfAnyKind(target, DynamicAmount.Fixed(count))

    /**
     * [RemoveCounterOfAnyKind] with a resolution-time count — "Remove X counters from target
     * permanent, where X is …" (Cemetery Desecrator). Floor and ceiling are the same amount, so
     * the player still picks only *which kinds* come off; the executor clamps the floor to what
     * the permanent actually carries, which is how "remove X" degrades to "remove as many as it
     * has" without a separate spelling.
     */
    fun RemoveCounterOfAnyKind(
        target: EffectTarget,
        count: DynamicAmount
    ): Effect = com.wingedsheep.sdk.scripting.effects.RemoveAnyNumberOfCountersEffect(
        target, maxTotal = count, minTotal = count
    )

    /**
     * "[player] gets N [counterType] counters" (CR 122.1 — counters placed on a player rather
     * than a permanent). Sugar for [AddCounters] targeting the player directly; no new plumbing —
     * `AddCountersExecutor` already resolves player-shaped targets the same way it does for
     * "that player gets two poison counters" (Virulent Silencer).
     *
     * "You get {E}{E}{E}" (three energy counters) is `GetEnergy(3)`.
     */
    fun GetEnergy(amount: Int, target: EffectTarget = EffectTarget.Controller): Effect =
        AddCountersEffect(CounterType.ENERGY, amount, target)

    /**
     * [player] pays any amount of [counterType] counters they currently have (CR 107.14's "pay
     * {E}" generalized to a player-chosen amount and to any player-scoped counter kind), storing
     * the paid amount in the pipeline under [storeAmountAs] for a later composed effect to read
     * via `DynamicAmount.VariableReference(storeAmountAs)`.
     *
     * "you may pay any amount of {E}. [~] deals that much damage to that permanent." (Galvanic
     * Discharge) composes as
     * `Composite(PayCounters(CounterType.ENERGY, storeAmountAs = "paid"), DealDamage(VariableReference("paid"), target))`.
     */
    fun PayCounters(counterType: CounterType, player: Player = Player.You, storeAmountAs: String): Effect =
        com.wingedsheep.sdk.scripting.effects.PayCountersEffect(counterType, player, storeAmountAs)

    /**
     * [player] pays an exact [amount] of [counterType] counters — the all-or-nothing counterpart
     * to [PayCounters]'s "pay any amount". Use as the `action` half of a [ReflexiveTrigger] for
     * "you may pay {E}{E}{E}. When you do, [...]" (Guide of Souls): the reflexive's own "may" gate
     * is the payment decision, and per the 2024-06-07 ruling on {E} you can't pay a partial amount
     * for a partial effect, so this fails outright rather than clamping when unaffordable.
     */
    fun PayExactCounters(counterType: CounterType, amount: Int, player: Player = Player.You): Effect =
        PayExactCounters(counterType, DynamicAmount.Fixed(amount), player)

    /** Pay an exact resolution-computed amount; compose with MayPay or ReflexiveTrigger. */
    fun PayExactCounters(counterType: CounterType, amount: DynamicAmount, player: Player = Player.You): Effect =
        com.wingedsheep.sdk.scripting.effects.PayExactCountersEffect(counterType, amount, player)

    /**
     * [player] collects evidence [amount] (CR 701.59a) — exiles any number of cards from their
     * graveyard with total mana value [amount] or greater.
     *
     * The effect form of the mechanic, for cards where collecting is *not* a cost: use it as the
     * `action` half of a [ReflexiveTrigger] for "you may collect evidence 3. When you do, …"
     * (Sample Collector), or under an "if you do" gate for Izoni, Center of the Web. Per CR 701.59b
     * a player who cannot reach [amount] is never offered the choice at all, so — like
     * [PayExactCounters] — the outer "may" is only shown when the payment can actually be made.
     *
     * For collect evidence as a *cost*, use `Costs.CollectEvidence(n)` (activated abilities),
     * `Costs.additional.CollectEvidence(n)` (mandatory cast cost), or the `collectEvidence()` DSL
     * helper (the optional linked cast cost).
     */
    fun CollectEvidence(amount: Int, player: Player = Player.You): Effect =
        com.wingedsheep.sdk.scripting.effects.CollectEvidenceEffect(amount, player)

    /**
     * Collect evidence **X**, where X is chosen by [player] as this resolves (0 through the total
     * mana value of cards in their graveyard) and republished under [storeAmountAs] for later
     * effects to read via `DynamicAmount.VariableReference(storeAmountAs)`.
     *
     * "You may collect evidence X. When you do, this creature deals X damage to …" (Incinerator of
     * the Guilty) is this as the `action` half of a `ReflexiveTriggerEffect`. Choosing 0 is always
     * legal, so the enclosing "may" is always offered.
     */
    fun CollectEvidenceChosenAmount(storeAmountAs: String, player: Player = Player.You): Effect =
        com.wingedsheep.sdk.scripting.effects.CollectEvidenceChosenAmountEffect(player, storeAmountAs)

    /**
     * Move one counter of each kind on [source] that [destination] does not already have,
     * from the source onto the destination. Deterministic (no player choice). Used by
     * Goldberry, River-Daughter's first ability.
     */
    fun MoveCountersEachKindMissing(source: EffectTarget, destination: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.MoveCountersEachKindMissingEffect(source, destination)

    /**
     * Move a dynamic [amount] of [counterType] counters from [source] onto [destination].
     * Deterministic, count-carrying counterpart to [MoveChosenCountersToTarget] — the count
     * can be a [DynamicAmount] (e.g. `DynamicAmount.XValue` from a may-pay-{X} reflexive), and
     * is capped at the number actually on the source. Used by Tester of the Tangential's
     * "move X +1/+1 counters from this creature onto another target creature".
     */
    fun MoveCounters(
        counterType: CounterType,
        amount: DynamicAmount,
        source: EffectTarget,
        destination: EffectTarget
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.MoveCountersEffect(counterType, amount, source, destination)

    /**
     * Move every counter of every kind from [source] onto [destination]. Deterministic — wrap it in
     * [May] for "you may move all counters". The Ozolith's "move all counters from The Ozolith onto
     * target creature".
     */
    fun MoveAllCounters(source: EffectTarget, destination: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.MoveAllCountersEffect(source, destination)

    /**
     * Move a player-chosen set (one or more) of counters from [source] onto [destination]
     * (one prompt per counter kind on the source). When [drawCardOnMove] is true, the
     * controller draws a card if any counter was moved. Used by Goldberry, River-Daughter's
     * second ability. [counterType] restricts the move to that one kind; a [EffectTarget.GroupRef]
     * [source] gathers from every member of the group as one move ("move any number of +1/+1
     * counters from other permanents you control onto this creature" — Aetherborn Marauder).
     */
    fun MoveChosenCountersToTarget(
        source: EffectTarget,
        destination: EffectTarget,
        drawCardOnMove: Boolean = false,
        counterType: CounterType? = null
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.MoveChosenCountersToTargetEffect(
            source, destination, drawCardOnMove, counterType = counterType
        )

    /**
     * "Move all [counterType] counters from [source] onto [destination]" — the mandatory form of
     * [MoveChosenCountersToTarget] for one kind: nothing is chosen, and a [EffectTarget.GroupRef]
     * [source] gives up every member's counters as one move ("move all +1/+1 counters from all
     * creatures onto it" — Spike Cannibal), so Hardened Scales adds one counter, not one per member.
     */
    fun MoveAllCountersOfType(counterType: CounterType, source: EffectTarget, destination: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.MoveChosenCountersToTargetEffect(
            source, destination, minTotal = Int.MAX_VALUE, counterType = counterType
        )

    /**
     * "Move a counter from [source] onto [destination]" — the player picks *which kind* moves, but
     * not *whether* one does (Nesting Grounds). The floored form of [MoveChosenCountersToTarget]:
     * exactly [count] counters move, chosen across whatever kinds [source] carries; a source with a
     * single kind raises no prompt, and one with fewer than [count] moves all it has.
     */
    fun MoveCounterOfAnyKind(
        source: EffectTarget,
        destination: EffectTarget,
        count: Int = 1
    ): Effect = com.wingedsheep.sdk.scripting.effects.MoveChosenCountersToTargetEffect(
        source, destination, maxTotal = count, minTotal = count
    )

    /**
     * Remove every counter (of any kind) from a target permanent. Mandatory; clears
     * all counter kinds currently on the target. Used by Perfect Intimidation.
     */
    fun RemoveAllCounters(target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.RemoveAllCountersEffect(target)

    /** Remove every counter of [type] from [target], preserving counters of other kinds. */
    fun RemoveAllCountersOfType(
        type: CounterType,
        target: EffectTarget
    ): Effect = com.wingedsheep.sdk.scripting.effects.RemoveAllCountersOfTypeEffect(type, target)

    /**
     * Add counters to all entities in a named collection.
     */
    fun AddCountersToCollection(collectionName: String, counterType: CounterType, count: Int = 1): Effect =
        AddCountersToCollectionEffect(collectionName, counterType, count)

    /**
     * Add a resolution-time–evaluated number of counters to all entities in a named collection —
     * "create a token, then put X counters on it, where X is [amount]" (Emil, Vastlands Roamer).
     * Pair with a token-creating effect that publishes the well-known `CREATED_TOKENS` collection.
     */
    fun AddCountersToCollection(collectionName: String, counterType: CounterType, amount: DynamicAmount): Effect =
        AddCountersToCollectionEffect(collectionName, counterType, amount = amount)

    /**
     * Distribute any number of counters from this creature onto other creatures.
     * Used for Forgotten Ancient's upkeep ability.
     */
    fun DistributeCountersFromSelf(counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE): Effect =
        com.wingedsheep.sdk.scripting.effects.DistributeCountersFromSelfEffect(counterType)

    /**
     * Distribute counters among targets from context.
     * "Distribute N counters among one or more target creatures."
     */
    fun DistributeCountersAmongTargets(
        totalCounters: Int,
        counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
        minPerTarget: Int = 1,
        removeAtStep: com.wingedsheep.sdk.core.Step? = null
    ): Effect = DistributeCountersAmongTargets(
        DynamicAmount.Fixed(totalCounters), counterType, minPerTarget, removeAtStep = removeAtStep
    )

    /**
     * Distribute a dynamically-sized pool of counters among targets from context.
     * "Distribute X +1/+1 counters among any number of target creatures you control"
     * (Grove's Bounty) — pass `DynamicAmount.XValue` and declare the targets with
     * `TargetObject(unlimited = true, dynamicMaxCount = DynamicAmount.XValue)`.
     * Pass `upTo = true` for "distribute **up to** N counters" (Lathiel, the Bounteous Dawn).
     */
    fun DistributeCountersAmongTargets(
        totalCounters: DynamicAmount,
        counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
        minPerTarget: Int = 1,
        upTo: Boolean = false,
        removeAtStep: com.wingedsheep.sdk.core.Step? = null,
        among: List<EffectTarget.BoundVariable>? = null,
    ): Effect = com.wingedsheep.sdk.scripting.effects.DistributeCountersAmongTargetsEffect(
        totalCounters, counterType, minPerTarget, upTo, removeAtStep,
        among = among?.first()?.name?.substringBefore('[')
    )

    /**
     * Distribute [totalCounters] new counters among permanents matching [filter], chosen at
     * resolution (not the spell's targets). `minPerTarget = 0` models "among any number of".
     * Crashing Wave: `DistributeCountersAmongFiltered(3, CounterType.STUN, Filters.Creature.tapped().opponentControls())`.
     */
    fun DistributeCountersAmongFiltered(
        totalCounters: Int,
        counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
        filter: com.wingedsheep.sdk.scripting.GameObjectFilter,
        minPerTarget: Int = 0,
    ): Effect = DistributeCountersAmongFiltered(DynamicAmount.Fixed(totalCounters), counterType, filter, minPerTarget)

    /**
     * Distribute a resolution-evaluated number of new counters among permanents matching [filter].
     * Feast of the Victorious Dead: "distribute that many +1/+1 counters among any number of
     * creatures you control" — `DistributeCountersAmongFiltered(DynamicAmounts.creaturesDiedThisTurn(Player.Each),
     * filter = Filters.Creature.youControl())`.
     */
    fun DistributeCountersAmongFiltered(
        totalCounters: DynamicAmount,
        counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE,
        filter: com.wingedsheep.sdk.scripting.GameObjectFilter,
        minPerTarget: Int = 0,
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.DistributeCountersAmongFilteredEffect(totalCounters, counterType, filter, minPerTarget)

    /**
     * "You may remove any number of [counterType] counters from among [filter]" — chosen at
     * resolution, any total including none; the total removed is stored under [storeAmountAs] for
     * `DynamicAmount.VariableReference(storeAmountAs)`. Galloping Lizrog:
     * `RemoveCountersFromAmong(CounterType.PLUS_ONE_PLUS_ONE, Filters.Creature.youControl(), "removed")`.
     */
    fun RemoveCountersFromAmong(
        counterType: CounterType,
        filter: com.wingedsheep.sdk.scripting.GameObjectFilter,
        storeAmountAs: String,
        maxTotal: Int? = null,
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.RemoveCountersFromAmongEffect(counterType, filter, storeAmountAs, maxTotal)

    /**
     * Proliferate — choose any number of permanents and/or players with counters,
     * then give each another counter of each kind already there (CR 701.34).
     *
     * Pass [target] for the targeted, single-object form — "for each kind of counter on target
     * permanent or player, give that permanent or player another counter of that kind"
     * (Powerful Broker). The recipient is then a real target chosen on announcement rather than
     * a resolution-time choice; pair it with `Targets.PermanentOrPlayer`.
     *
     * Pass [storeAs] (in a pipeline, `runStoringCollection { Effects.Proliferate(storeAs = it) }`)
     * to publish the permanents that had a counter put on them this way, for "then choose any
     * number of permanents you control that had a counter put on them this way".
     */
    fun Proliferate(target: EffectTarget? = null, storeAs: String? = null): Effect =
        com.wingedsheep.sdk.scripting.effects.ProliferateEffect(target, storeAs)

    /**
     * Add a card type to a target permanent.
     * "That creature becomes an artifact in addition to its other types."
     */
    fun AddCardType(cardType: String, target: EffectTarget, duration: Duration = Duration.Permanent): Effect =
        AddCardTypeEffect(cardType, target, duration)

    /**
     * Add a subtype to a target permanent (any type — creature, land, artifact, etc.).
     * "Target land becomes a Forest in addition to its other types."
     * [fixedWord]: the card doesn't print [subtype], as one of "all basic land types" (Energybending).
     */
    fun AddSubtype(
        subtype: String, target: EffectTarget, duration: Duration = Duration.EndOfTurn, fixedWord: Boolean = false
    ): Effect = AddSubtypeEffect(subtype, target, duration, fixedWord = fixedWord)

    /** [target] gains the subtype chosen into [fromChosen] (pipeline form — Navigator's Compass). */
    fun AddSubtype(target: EffectTarget, fromChosen: ChosenSlot, duration: Duration = Duration.EndOfTurn): Effect =
        AddSubtypeEffect("", target, duration, fromChosen.key)

    /**
     * Set a target land's basic land subtype, replacing all existing land subtypes (Rule 305.7).
     * "Target land becomes an Island until end of turn." Pass [fromChosenValueKey] to read the
     * type from a preceding `ChooseOption(OptionType.BASIC_LAND_TYPE)` instead of [landType].
     */
    fun SetLandType(
        landType: String = "",
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn,
        fromChosenValueKey: String? = null
    ): Effect = SetLandTypeEffect(landType, target, duration, fromChosenValueKey)

    /** Set a target land's basic land subtype to the one chosen into [fromChosen] (pipeline form). */
    fun SetLandType(
        target: EffectTarget,
        fromChosen: ChosenSlot,
        duration: Duration = Duration.EndOfTurn
    ): Effect = SetLandTypeEffect("", target, duration, fromChosen.key)

    /** Choose a color and store it on a target permanent. */
    fun ChooseColorForTarget(
        target: EffectTarget = EffectTarget.Self,
        prompt: String = "Choose a color"
    ): Effect = ChooseColorForTargetEffect(target, prompt)

    /**
     * Make the target become the color the controller chose when activating an
     * "Add one mana of any color" mana ability. Pair inside a [Composite]
     * alongside [AddAnyColorMana] so both share the player's pick.
     */
    fun BecomeChosenManaColor(
        target: EffectTarget = EffectTarget.Self,
        duration: Duration = Duration.EndOfTurn
    ): Effect = BecomeChosenManaColorEffect(target, duration)

    /**
     * Replace the colors of a single target with [colors] until [duration] expires.
     * Pass an empty set to make the target colorless.
     */
    fun ChangeColor(
        target: EffectTarget,
        colors: Set<Color>,
        duration: Duration = Duration.EndOfTurn
    ): Effect = ChangeColorEffect(target, colors.map { it.name }.toSet(), duration)

    /** Every creature matching [filter] becomes [colors] (replacing its colors) until [duration] ends. */
    fun ChangeGroupColor(
        colors: Set<Color>,
        filter: GroupFilter = GroupFilter.AllCreaturesYouControl,
        duration: Duration = Duration.EndOfTurn
    ): Effect = com.wingedsheep.sdk.scripting.effects.ChangeGroupColorEffect(colors.map { it.name }.toSet(), filter, duration)

    /**
     * Add [colors] to a single target in addition to its existing colors (default duration:
     * Permanent). Unlike [ChangeColor], the target keeps its other colors. Pair with
     * [AddCreatureType] / [AddCardType] for "becomes a [color] [type] in addition to its other
     * colors and types" (Possessed Goat).
     */
    fun AddColor(
        colors: Set<Color>,
        target: EffectTarget = EffectTarget.Self,
        duration: Duration = Duration.Permanent
    ): Effect = AddColorEffect(colors.map { it.name }.toSet(), target, duration)

    /** Convenience overload adding a single color. */
    fun AddColor(
        color: Color,
        target: EffectTarget = EffectTarget.Self,
        duration: Duration = Duration.Permanent
    ): Effect = AddColorEffect(setOf(color.name), target, duration)

    /**
     * Make a single target become all five colors until [duration] expires.
     * Used by Tam, Mindful First-Year: "Target creature you control becomes all colors until end of turn."
     */
    fun BecomeAllColors(
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = ChangeColorEffect(target, Color.entries.map { it.name }.toSet(), duration)

    /**
     * Make [target] become the chosen color for [duration]. Must run inside a [ChooseColorThen]
     * block — reads the chosen color from the effect context. The target may be a spell on the
     * stack or a permanent. Used by Blind Seer:
     * "{1}{U}: Target spell or permanent becomes the color of your choice until end of turn."
     * Inside a [ChooseColorsThen] block it takes the whole chosen set (Quickchange: "the color or
     * colors of your choice").
     */
    fun ChangeColorToChosen(
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = ChangeColorToChosenEffect(target = target, duration = duration)

    /**
     * Change the text of a target spell or permanent by replacing one color word with another,
     * or one basic land type with another, for [duration]. The player chooses the word to replace
     * and its replacement at resolution, limited to the nonempty [categories] set.
     */
    fun ChangeWordInText(
        categories: Set<TextWordCategory>,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = ChangeWordInTextEffect(categories = categories, target = target, duration = duration)

    /**
     * Set a creature's base power to a dynamic value (Layer 7b, set values), leaving toughness alone.
     * "Change this creature's base power to target creature's power."
     *
     * [reevaluateContinuously] recomputes [power] on every projection pass instead of freezing the
     * number at resolution — what "gains 'this creature's base power is equal to …'" needs
     * (Ms. Marvel, Kamala Khan). It accepts only amounts the projector can still evaluate (no
     * target-, X-, triggering- or cost-scoped references — those are rejected at resolution),
     * reads "your" as the *source's* controller, and applies only while the permanent is a
     * creature. See [SetBaseStatsEffect] for the full contract and for why this is layer 7b and
     * not a CDA.
     */
    fun SetBasePower(
        target: EffectTarget = EffectTarget.Self,
        power: DynamicAmount,
        duration: Duration = Duration.Permanent,
        reevaluateContinuously: Boolean = false
    ): Effect = SetBaseStatsEffect(
        target,
        power = power,
        duration = duration,
        reevaluateContinuously = reevaluateContinuously
    )

    /**
     * Set a creature's base toughness to a dynamic value (Layer 7b, set values), leaving power alone.
     * The toughness-only sibling of [SetBasePower], including [reevaluateContinuously].
     */
    fun SetBaseToughness(
        target: EffectTarget = EffectTarget.Self,
        toughness: DynamicAmount,
        duration: Duration = Duration.Permanent,
        reevaluateContinuously: Boolean = false
    ): Effect = SetBaseStatsEffect(
        target,
        toughness = toughness,
        duration = duration,
        reevaluateContinuously = reevaluateContinuously
    )

    /**
     * Set a creature's base power AND toughness to fixed values (Layer 7b, set values).
     * "Target creature has base power and toughness 5/5 until end of turn." (Dreadful as the Storm)
     */
    fun SetBasePowerAndToughness(
        power: Int,
        toughness: Int,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = SetBaseStatsEffect(target, DynamicAmount.Fixed(power), DynamicAmount.Fixed(toughness), duration)

    /**
     * Set a creature's base power AND toughness to dynamic values (Layer 7b, set values).
     * "Base power and toughness each become equal to ..." — the dynamic counterpart of the fixed
     * overload above. [reevaluateContinuously] behaves as on [SetBasePower].
     */
    fun SetBasePowerAndToughness(
        power: DynamicAmount,
        toughness: DynamicAmount,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn,
        reevaluateContinuously: Boolean = false
    ): Effect = SetBaseStatsEffect(target, power, toughness, duration, reevaluateContinuously)

    // =========================================================================
    // Mana Effects
    // =========================================================================

    /**
     * Add mana of a specific color.
     *
     * [riders] attaches side-effects that fire on whatever spell this mana ends up paying for
     * (Pyromancer's Goggles: "When that mana is spent to cast a red instant or sorcery spell, copy
     * that spell"). See [com.wingedsheep.sdk.scripting.effects.ManaSpellRider].
     * [expiry] is when the mana leaves the pool if unspent ("until end of combat" — Firebending;
     * "until end of turn, you don't lose this mana as steps and phases end" —
     * [com.wingedsheep.sdk.scripting.effects.ManaExpiry.KEPT_UNTIL_END_OF_TURN]).
     */
    fun AddMana(
        color: Color,
        amount: Int = 1,
        restriction: ManaRestriction? = null,
        riders: Set<ManaSpellRider> = emptySet(),
        expiry: com.wingedsheep.sdk.scripting.effects.ManaExpiry = com.wingedsheep.sdk.scripting.effects.ManaExpiry.END_OF_TURN
    ): Effect = AddManaEffect(color, DynamicAmount.Fixed(amount), restriction, expiry, riders)

    /**
     * Add a dynamic amount of mana of a specific color.
     * Used for effects like "Add {R} for each Goblin on the battlefield."
     */
    fun AddMana(
        color: Color,
        amount: DynamicAmount,
        restriction: ManaRestriction? = null,
        riders: Set<ManaSpellRider> = emptySet(),
        expiry: com.wingedsheep.sdk.scripting.effects.ManaExpiry = com.wingedsheep.sdk.scripting.effects.ManaExpiry.END_OF_TURN
    ): Effect = AddManaEffect(color, amount, restriction, expiry, riders)

    /**
     * Add colorless mana. [riders] attach side-effects to whatever spell this mana pays for
     * (Boseiju, Who Shelters All's `ManaSpellRider.MakesSpellUncounterable(InstantOrSorcery)`).
     * [expiry] tags only the produced mana with its retention duration, as on [AddMana].
     */
    fun AddColorlessMana(
        amount: Int,
        restriction: ManaRestriction? = null,
        riders: Set<ManaSpellRider> = emptySet(),
        expiry: com.wingedsheep.sdk.scripting.effects.ManaExpiry = com.wingedsheep.sdk.scripting.effects.ManaExpiry.END_OF_TURN,
        recipient: EffectTarget = EffectTarget.Controller,
    ): Effect = AddColorlessManaEffect(DynamicAmount.Fixed(amount), restriction, riders, expiry, recipient)

    /** A payment for [MayPay] based on the object's actual mana cost, preserving colored symbols. */
    fun PayManaCostOf(target: EffectTarget, genericReduction: Int = 0): Effect =
        PayManaCostEffect(ManaCost.ZERO, manaCostOf = target, genericReduction = genericReduction)

    /**
     * Pay a mana cost at resolution — the payment inside a gate or a reflexive trigger ("you may
     * pay {U}. When you do, …"). The cost-position spelling is `Costs.Mana` / `Costs.pay.Mana`.
     */
    fun PayMana(cost: String): Effect = PayManaCostEffect(ManaCost.parse(cost))

    /**
     * "Until end of turn, you don't lose unspent mana of [colors] as steps and phases end."
     * A colour-filtered, turn-scoped, single-player retention (The Last Agni Kai) — the
     * one-shot cousin of the permanent-static [PreventManaPoolEmptying] (Upwelling).
     */
    fun RetainUnspentMana(vararg colors: Color): Effect =
        com.wingedsheep.sdk.scripting.effects.RetainUnspentManaEffect(colors.toSet())

    /** Forced mana loss, independent of step/phase retention abilities; [transferTo] adds the lost mana to that player. */
    fun LoseUnspentMana(
        target: EffectTarget = EffectTarget.Controller,
        transferTo: EffectTarget? = null,
        storeAmountAs: String? = null
    ): Effect = com.wingedsheep.sdk.scripting.effects.LoseUnspentManaEffect(target, transferTo, storeAmountAs)

    /** [permanent]'s controller activates one of its mana abilities, if able (Drain Power). */
    fun ActivateManaAbility(permanent: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.ActivateManaAbilityEffect(permanent)

    /**
     * Add a dynamic amount of colorless mana.
     */
    fun AddColorlessMana(
        amount: DynamicAmount,
        restriction: ManaRestriction? = null,
        riders: Set<ManaSpellRider> = emptySet(),
        expiry: com.wingedsheep.sdk.scripting.effects.ManaExpiry = com.wingedsheep.sdk.scripting.effects.ManaExpiry.END_OF_TURN,
        recipient: EffectTarget = EffectTarget.Controller,
    ): Effect = AddColorlessManaEffect(amount, restriction, riders, expiry, recipient)

    /**
     * Pay [costPerUnit] ({1}, so generic mana, by default) a dynamically-computed number of times at
     * resolution, in one payment, optionally from a player other than the controller. The dynamic twin of a flat [PayManaCostEffect]; the building block
     * for "pay {N} for each X" templating (e.g. `PayDynamicMana(DynamicAmount.Multiply(
     * DynamicAmount.VariableReference("chosen_count"), 4), Player.TriggeringPlayer)`).
     * [rewardedColors] are the colors a payoff counts, so the payer picks the mana.
     */
    fun PayDynamicMana(
        amount: DynamicAmount,
        payer: Player = Player.You,
        costPerUnit: ManaCost = com.wingedsheep.sdk.scripting.effects.PayDynamicManaCostEffect.GENERIC_UNIT,
        cumulativeUpkeep: Boolean = false,
        rewardedColors: Set<Color> = emptySet()
    ): Effect = com.wingedsheep.sdk.scripting.effects.PayDynamicManaCostEffect(
        amount, payer, costPerUnit, cumulativeUpkeep, rewardedColors)

    /**
     * "Pay [cost] up to [upTo] times" (or "any number of times" when [upTo] is null) — a
     * repeatable optional payment at resolution whose payoff scales with the number of
     * repetitions. See [com.wingedsheep.sdk.scripting.effects.PayManaCostRepeatedlyEffect]: the
     * offered cap is affordability-aware, the count lands in the pipeline under [storeCountAs]
     * (read it with [DynamicAmounts.timesPaid]), and the decline path belongs to the wrapping
     * `ReflexiveTriggerEffect(optional = true)` / `Gate.MayPay`.
     *
     * Hawkeye, Master Marksman: `PayRepeatedly("{1}", upTo = 3)` as the action half of a reflexive
     * trigger whose modal reads `dynamicChooseCount = DynamicAmounts.timesPaid`.
     */
    fun PayRepeatedly(
        cost: String,
        upTo: Int? = null,
        storeCountAs: String =
            com.wingedsheep.sdk.scripting.effects.PayManaCostRepeatedlyEffect.TIMES_PAID
    ): Effect = com.wingedsheep.sdk.scripting.effects.PayManaCostRepeatedlyEffect(
        cost = ManaCost.parse(cost),
        maxTimes = upTo,
        storeCountAs = storeCountAs
    )

    /**
     * Add mana of a color the player chooses from a [ManaColorSet] resolved at resolution
     * time. The unified "choose-from-set" primitive — see [AddManaOfChoiceEffect].
     *
     * Defaults to all five colors and one mana, matching the legacy "Add one mana of any
     * color" shape.
     */
    fun AddManaOfChoice(
        colorSet: ManaColorSet = ManaColorSet.AnyColor,
        amount: Int = 1,
        restriction: ManaRestriction? = null,
        recipient: EffectTarget = EffectTarget.Controller,
        colorChosenByRecipient: Boolean = false,
        riders: Set<ManaSpellRider> = emptySet(),
    ): Effect = AddManaOfChoice(
        colorSet, DynamicAmount.Fixed(amount), restriction, recipient, colorChosenByRecipient, riders
    )

    /**
     * "Choose a player. That player adds [amount] mana of any color they choose." — a
     * **non-targeting** player choice made as the ability resolves, then mana of the chosen
     * player's chosen color into that player's pool (Spectral Searchlight). Because nothing is
     * targeted this stays a mana ability (CR 605.1a) when used on a `{T}:` ability marked
     * `manaAbility`. Choosing yourself is legal (ruling), in which case you pick the color.
     */
    fun ChoosePlayerThenTheyAddManaOfAnyColor(amount: Int = 1): Effect {
        val chosen = "chosenManaRecipient"
        return CompositeEffect(
            listOf(
                SelectTargetEffect(requirement = TargetPlayer(descriptionOverride = "a player"), storeAs = chosen, nonTargeting = true),
                AddManaOfChoiceEffect(
                    ManaColorSet.AnyColor, DynamicAmount.Fixed(amount),
                    recipient = EffectTarget.PipelineTarget(chosen),
                    colorChosenByRecipient = true
                )
            )
        )
    }

    /**
     * Dynamic-amount variant of [AddManaOfChoice].
     *
     * Pass [recipient] for "**target player** adds …" (Radiant Lotus). The colour is still chosen by
     * the ability's controller; only the pool the mana lands in moves.
     */
    fun AddManaOfChoice(
        colorSet: ManaColorSet,
        amount: DynamicAmount,
        restriction: ManaRestriction? = null,
        recipient: EffectTarget = EffectTarget.Controller,
        colorChosenByRecipient: Boolean = false,
        riders: Set<ManaSpellRider> = emptySet(),
    ): Effect = AddManaOfChoiceEffect(
        colorSet, amount, restriction, riders, recipient = recipient,
        colorChosenByRecipient = colorChosenByRecipient
    )

    /**
     * Add N mana of any *one* color ("Add three mana of any one color" — Gilded Lotus):
     * the player picks a single color and gets [amount] of it. For "any **combination** of
     * colors" (each mana independently colored), use [AddManaInAnyCombination] instead.
     */
    fun AddAnyColorMana(amount: Int = 1, restriction: ManaRestriction? = null): Effect =
        AddManaOfChoiceEffect(ManaColorSet.AnyColor, DynamicAmount.Fixed(amount), restriction)

    /** Dynamic-amount variant of [AddAnyColorMana]. */
    fun AddAnyColorMana(
        amount: DynamicAmount,
        restriction: ManaRestriction? = null,
        expiry: ManaExpiry = ManaExpiry.END_OF_TURN
    ): Effect = AddManaOfChoiceEffect(ManaColorSet.AnyColor, amount, restriction, expiry = expiry)

    /**
     * Add one mana of any color, restricted to spells (and optionally activated abilities)
     * of the source's chosen subtype, optionally carrying spell riders.
     *
     * Examples:
     *  - Unclaimed Territory / Eclipsed Realms variants — default args:
     *    `AddAnyColorManaSpendOnChosenType()`
     *  - Cavern of Souls — creature spells only, uncounterable:
     *    `AddAnyColorManaSpendOnChosenType(creatureOnly = true,
     *     riders = setOf(ManaSpellRider.MakesSpellUncounterable))`
     *
     * Composes [AddManaOfChoiceEffect] with the unbound [ManaRestriction.OfChosenType]; the
     * engine binds it to the source's chosen creature type as the mana is made.
     */
    fun AddAnyColorManaSpendOnChosenType(
        amount: Int = 1,
        creatureOnly: Boolean = false,
        riders: Set<ManaSpellRider> = emptySet()
    ): Effect = AddManaOfChoiceEffect(
        ManaColorSet.AnyColor,
        DynamicAmount.Fixed(amount),
        ManaRestriction.OfChosenType(creatureOnly),
        riders,
    )

    /**
     * Add X mana in any combination of the allowed colors.
     * "Add that much mana in any combination of {R} and/or {G}."
     */
    fun AddDynamicMana(amount: DynamicAmount, allowedColors: Set<Color>, restriction: ManaRestriction? = null): Effect =
        AddDynamicManaEffect(amount, allowedColors, restriction)

    /**
     * Add N mana in any combination of the given colors. Player picks each pip's color
     * independently at resolution. Defaults to all five colors — "Add N mana in any
     * combination of colors" (e.g., Interdimensional Web Watch).
     *
     * For one or two allowed colors the executor falls back to its bulk/two-color split
     * paths; with three or more colors it prompts pip-by-pip.
     */
    fun AddManaInAnyCombination(
        amount: Int,
        allowedColors: Set<Color> = Color.entries.toSet(),
        restriction: ManaRestriction? = null,
        expiry: com.wingedsheep.sdk.scripting.effects.ManaExpiry = com.wingedsheep.sdk.scripting.effects.ManaExpiry.END_OF_TURN
    ): Effect = AddDynamicManaEffect(DynamicAmount.Fixed(amount), allowedColors, restriction, expiry)

    /**
     * "Add [amount] mana of different colors" (Firemind Vessel, Guild Globe, Interplanar Beacon):
     * the player picks each unit's color at resolution, and no two units may share a color. Each
     * pip prompt excludes the colors already chosen by this resolution, and the auto-payer never
     * uses one activation to pay two pips of the same color ({U}{R} yes, {G}{G} no).
     */
    fun AddManaOfDifferentColors(
        amount: Int = 2,
        restriction: ManaRestriction? = null,
    ): Effect = AddDynamicManaEffect(
        DynamicAmount.Fixed(amount), Color.entries.toSet(), restriction, differentColors = true
    )

    /**
     * [expiry] covers "Until end of turn, you don't lose this mana as steps and phases end"
     * ([com.wingedsheep.sdk.scripting.effects.ManaExpiry.KEPT_UNTIL_END_OF_TURN] — Klauth, Unrivaled Ancient).
     */
    fun AddManaInAnyCombination(
        amount: DynamicAmount,
        allowedColors: Set<Color> = Color.entries.toSet(),
        restriction: ManaRestriction? = null,
        expiry: com.wingedsheep.sdk.scripting.effects.ManaExpiry = com.wingedsheep.sdk.scripting.effects.ManaExpiry.END_OF_TURN
    ): Effect = AddDynamicManaEffect(amount, allowedColors, restriction, expiry)

    /**
     * Add one mana of the color chosen when this permanent entered the battlefield.
     * Used for cards like Uncharted Haven. Sugar for
     * `AddManaOfChoice(ManaColorSet.SourceChosenColor, amount)`.
     */
    fun AddManaOfChosenColor(amount: Int = 1, restriction: ManaRestriction? = null): Effect =
        AddManaOfChoiceEffect(ManaColorSet.SourceChosenColor, DynamicAmount.Fixed(amount), restriction)

    /**
     * Add one mana of any color among permanents matching a filter that you control.
     * Used for cards like Mox Amber. Sugar for
     * `AddManaOfChoice(ManaColorSet.AmongPermanents(filter))`.
     */
    fun AddManaOfColorAmong(filter: GameObjectFilter, restriction: ManaRestriction? = null): Effect =
        AddManaOfChoiceEffect(ManaColorSet.AmongPermanents(filter), DynamicAmount.Fixed(1), restriction)

    /**
     * Add one mana of any color among the cards in your graveyard matching [filter] (read from each
     * card's base colors). "Add one mana of any color among legendary creature cards in your
     * graveyard." (The Grey Havens)
     */
    fun AddManaOfColorAmongGraveyard(filter: GameObjectFilter, restriction: ManaRestriction? = null): Effect =
        AddManaOfChoiceEffect(ManaColorSet.AmongCardsInGraveyard(filter), DynamicAmount.Fixed(1), restriction)

    /**
     * Add one mana of any color among the cards currently exiled with the source permanent
     * (its `LinkedExileComponent`, still in the exile zone; base colors). "Add one mana of any
     * of the exiled cards' colors." (Pit of Offerings). Sugar for
     * `AddManaOfChoice(ManaColorSet.AmongLinkedExiledCards)`.
     */
    fun AddManaOfColorAmongLinkedExile(restriction: ManaRestriction? = null): Effect =
        AddManaOfChoiceEffect(ManaColorSet.AmongLinkedExiledCards, DynamicAmount.Fixed(1), restriction)

    /**
     * For each color among permanents matching a filter, add one mana of that color.
     * Used for cards like Bloom Tender — produces one mana of every color present (0–5 total).
     */
    fun AddOneManaOfEachColorAmong(filter: GameObjectFilter, restriction: ManaRestriction? = null): Effect =
        AddOneManaOfEachColorAmongEffect(filter, restriction)

    /**
     * For each color among the exiled cards used to craft the source (its
     * `CraftedFromExiledComponent`), add one mana of that color — Sunbird Effigy's mana
     * ability. Printed colors of the exile-zone materials; 0–5 mana total, no choice.
     */
    fun AddOneManaOfEachCraftedMaterialColor(restriction: ManaRestriction? = null): Effect =
        AddOneManaOfEachColorAmongEffect(
            filter = GameObjectFilter.Any,
            restriction = restriction,
            colorSource = ManaColorSource.CraftedMaterials
        )

    /**
     * "Add mana equal to [of]'s mana cost" (Elemental Resonance): its colored, colorless and generic mana,
     * generic as colorless. The controller picks one half of each hybrid symbol as this resolves. An object
     * without a mana cost adds nothing, and one that has left is read as it last existed.
     */
    fun AddManaEqualToManaCost(of: EffectTarget.SingleEntity): Effect =
        com.wingedsheep.sdk.scripting.effects.AddManaEqualToManaCostEffect(of)

    /** Mill as a cost, then produce one mana per colored symbol, choosing a color for each hybrid. */
    fun AddManaForMilledSymbols(): Effect = AddOneManaOfEachColorAmongEffect(
        filter = GameObjectFilter.Any,
        colorSource = ManaColorSource.MilledSymbols
    )

    /**
     * Add one mana of any color that a land in the given scope could produce.
     * Used for cards like Fellwar Stone (OPPONENTS), Exotic Orchard (OPPONENTS),
     * Reflecting Pool (YOU). Sugar for
     * `AddManaOfChoice(ManaColorSet.LandsCouldProduce(scope, landFilter))`; [landFilter] narrows
     * the lands read (Plaza of Harmony: "a Gate you control" is `Land.withSubtype("Gate")`).
     */
    fun AddManaOfColorLandsCouldProduce(
        scope: LandControllerScope,
        restriction: ManaRestriction? = null,
        landFilter: GameObjectFilter? = null,
    ): Effect = AddManaOfChoiceEffect(ManaColorSet.LandsCouldProduce(scope, landFilter), DynamicAmount.Fixed(1), restriction)

    /**
     * Add one mana of any color in your commander's color identity. Used by Arcane Signet
     * and Command Tower. Sugar for
     * `AddManaOfChoice(ManaColorSet.CommanderIdentity)`.
     */
    fun AddManaOfColorInCommanderColorIdentity(
        restriction: ManaRestriction? = null
    ): Effect = AddManaOfChoiceEffect(ManaColorSet.CommanderIdentity, DynamicAmount.Fixed(1), restriction)

    // =========================================================================
    // Token Effects
    // =========================================================================

    /** Create the supplied creature/predefined token groups in one shared creation event. */
    fun CreateTokensTogether(vararg groups: Effect, controller: EffectTarget? = null): Effect =
        com.wingedsheep.sdk.scripting.effects.CreateTokenBatchEffect(groups.toList(), controller)

    /**
     * Create creature tokens.
     * @param controller Who receives the token. Null = spell controller.
     *   Use [EffectTarget.TargetController] to give tokens to the target's controller.
     * @param name The token's name, for the *named* tokens whose card text calls them out —
     *   "create The Tiger God, a legendary 4/4 green Cat God creature token" (White Tiger, Ava
     *   Ayala). Null (the default) names the token after its creature types, which is what an
     *   ordinary "create a 1/1 white Soldier creature token" wants. Pair it with
     *   `legendary = true` when the printed token is legendary, so the legend rule applies.
     * @param exileAtStep Arms a delayed trigger that exiles each created token at the beginning
     *   of the next step of this kind.
     * @param sacrificeAtStep Arms a delayed trigger that sacrifices each created token at the
     *   beginning of the next step of this kind — the "create …, sacrifice it at the beginning of
     *   the next end step" rider (Harried Dronesmith). The plain-token sibling of the parameter of
     *   the same name on [CreateTokenCopyOfTarget]. Null (the default) leaves the token permanent.
     */
    fun CreateToken(
        power: Int,
        toughness: Int,
        colors: Set<Color> = emptySet(),
        creatureTypes: Set<String>,
        keywords: Set<Keyword> = emptySet(),
        count: Int = 1,
        controller: EffectTarget? = null,
        imageUri: String? = null,
        name: String? = null,
        legendary: Boolean = false,
        tapped: Boolean = false,
        artifactToken: Boolean = false,
        enchantmentToken: Boolean = false,
        staticAbilities: List<StaticAbility> = emptyList(),
        exileAtStep: com.wingedsheep.sdk.core.Step? = null,
        sacrificeAtStep: com.wingedsheep.sdk.core.Step? = null,
        attacking: Boolean = false,
        triggeredAbilities: List<TriggeredAbility> = emptyList(),
        activatedAbilities: List<ActivatedAbility> = emptyList(),
        dynamicPower: DynamicAmount? = null,
        dynamicToughness: DynamicAmount? = null,
        initialCounters: Map<CounterType, Int> = emptyMap(),
        stampCreator: Boolean = false,
        numericKeywords: List<KeywordAbility.Numeric> = emptyList(),
        attackDefender: com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender =
            com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender.JOIN_SOURCE,
        attackedPlayer: EffectTarget? = null,
        triggeredAbilitiesOf: List<CollectionSlot> = emptyList(),
        devour: com.wingedsheep.sdk.scripting.EntersWithDevour? = null,
        manaCost: ManaCost = ManaCost.ZERO,
        characteristicStats: com.wingedsheep.sdk.model.CreatureStats? = null,
        landToken: Boolean = false,
        templateSource: TokenTemplateSource = TokenTemplateSource.RULES_TEXT,
    ): CreateTokenEffect = CreateToken(
        DynamicAmount.Fixed(count), power, toughness, colors, creatureTypes, keywords, controller, imageUri,
        name, legendary, tapped, artifactToken, enchantmentToken, staticAbilities, exileAtStep,
        sacrificeAtStep, attacking, triggeredAbilities, activatedAbilities, dynamicPower, dynamicToughness,
        initialCounters, stampCreator, numericKeywords, attackDefender, attackedPlayer, triggeredAbilitiesOf,
        devour, manaCost, characteristicStats, landToken, templateSource,
    )

    /**
     * Create a dynamic number of creature tokens — the count is evaluated at resolution
     * time (e.g. "create X 1/1 green Saproling creature tokens" for Verdeloth the Ancient,
     * where X is the kicker amount read via [DynamicAmount.XValue]). Distinct from the
     * `Int`-count overload above; callers pass `count = DynamicAmount.XValue` etc.
     *
     * @param attacking The tokens enter tapped and attacking when paired with `tapped = true`.
     * @param attackDefender What an [attacking] token attacks: the source's defending player
     *   (default) or, with `CONTROLLER_CHOOSES`, a player / planeswalker / battle its controller
     *   picks per token as it enters (CR 508.4).
     * @param attackedPlayer "attacking **that player**" — or, with `CONTROLLER_CHOOSES`, "that player
     *   or a planeswalker they control" (Adeline, Resplendent Cathar).
     * @param triggeredAbilities / [activatedAbilities] / [staticAbilities] The token's own abilities.
     * @param dynamicPower / [dynamicToughness] Base P/T evaluated at resolution, overriding
     *   [power] / [toughness] ("an X/X token").
     * @param initialCounters Counters the token enters with.
     * @param stampCreator Record the creating permanent on each token, for "tokens created with
     *   this" ([com.wingedsheep.sdk.scripting.predicates.StatePredicate.CreatedBySource]).
     * @param triggeredAbilitiesOf "… and all triggered abilities of the exiled cards" (The Book of
     *   Vile Darkness): the token is created with every triggered ability of the cards in these
     *   collections, as copiable values — see [CreateTokenEffect.triggeredAbilitiesOf].
     * @param devour "a … token with devour 2" (Dragon Broodmother): each token's controller may
     *   sacrifice permanents as it enters for counters — see [CreateTokenEffect.devour].
     * @param templateSource [TokenTemplateSource.NOT_PRINTED] for a token whose characteristics the card has only
     *   in reminder text ("create a Tarmogoyf token"), so no text change reaches them.
     */
    fun CreateToken(
        count: DynamicAmount,
        power: Int,
        toughness: Int,
        colors: Set<Color> = emptySet(),
        creatureTypes: Set<String>,
        keywords: Set<Keyword> = emptySet(),
        controller: EffectTarget? = null,
        imageUri: String? = null,
        name: String? = null,
        legendary: Boolean = false,
        tapped: Boolean = false,
        artifactToken: Boolean = false,
        enchantmentToken: Boolean = false,
        staticAbilities: List<StaticAbility> = emptyList(),
        exileAtStep: com.wingedsheep.sdk.core.Step? = null,
        sacrificeAtStep: com.wingedsheep.sdk.core.Step? = null,
        attacking: Boolean = false,
        triggeredAbilities: List<TriggeredAbility> = emptyList(),
        activatedAbilities: List<ActivatedAbility> = emptyList(),
        dynamicPower: DynamicAmount? = null,
        dynamicToughness: DynamicAmount? = null,
        initialCounters: Map<CounterType, Int> = emptyMap(),
        stampCreator: Boolean = false,
        numericKeywords: List<KeywordAbility.Numeric> = emptyList(),
        attackDefender: com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender =
            com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender.JOIN_SOURCE,
        attackedPlayer: EffectTarget? = null,
        triggeredAbilitiesOf: List<CollectionSlot> = emptyList(),
        devour: com.wingedsheep.sdk.scripting.EntersWithDevour? = null,
        manaCost: ManaCost = ManaCost.ZERO,
        characteristicStats: com.wingedsheep.sdk.model.CreatureStats? = null,
        landToken: Boolean = false,
        templateSource: TokenTemplateSource = TokenTemplateSource.RULES_TEXT,
    ): CreateTokenEffect = CreateTokenEffect(
        count = count, power = power, toughness = toughness, colors = colors,
        creatureTypes = creatureTypes, keywords = keywords, name = name, imageUri = imageUri,
        controller = controller, dynamicPower = dynamicPower, dynamicToughness = dynamicToughness,
        tapped = tapped, attacking = attacking, legendary = legendary,
        artifactToken = artifactToken, enchantmentToken = enchantmentToken,
        staticAbilities = staticAbilities, triggeredAbilities = triggeredAbilities,
        activatedAbilities = activatedAbilities, exileAtStep = exileAtStep,
        sacrificeAtStep = sacrificeAtStep, initialCounters = initialCounters, stampCreator = stampCreator,
        numericKeywords = numericKeywords, attackDefender = attackDefender, attackedPlayer = attackedPlayer,
        triggeredAbilitiesOf = triggeredAbilitiesOf.map { it.key }, devour = devour,
        manaCost = manaCost, characteristicStats = characteristicStats, landToken = landToken,
        templateSource = templateSource,
    )

    /**
     * Create creature tokens with dynamic power/toughness evaluated at resolution time.
     * Used for cards like Kin-Tree Invocation where P/T depends on game state.
     */
    fun CreateDynamicToken(
        dynamicPower: DynamicAmount,
        dynamicToughness: DynamicAmount,
        colors: Set<Color> = emptySet(),
        creatureTypes: Set<String>,
        keywords: Set<Keyword> = emptySet(),
        count: Int = 1,
        controller: EffectTarget? = null,
        imageUri: String? = null,
        templateSource: TokenTemplateSource = TokenTemplateSource.RULES_TEXT,
    ): Effect = CreateTokenEffect(
        count = DynamicAmount.Fixed(count),
        power = 0, toughness = 0,
        colors = colors, creatureTypes = creatureTypes, keywords = keywords,
        controller = controller,
        dynamicPower = dynamicPower, dynamicToughness = dynamicToughness,
        imageUri = imageUri,
        templateSource = templateSource
    )

    /**
     * Create a creature token whose color and creature type are the ones the source locked into its
     * cast-choice slots (e.g. Riptide Replicator: "create an X/X creature token of the chosen color
     * and type"), with dynamic power/toughness. Reads `ChoiceSlot.COLOR` / `ChoiceSlot.CREATURE_TYPE`
     * from the source's durable cast-choices bag at resolution — the generic replacement for the old
     * one-off `CreateChosenTokenEffect`.
     */
    fun CreateTokenOfChosenColorAndType(
        dynamicPower: DynamicAmount,
        dynamicToughness: DynamicAmount,
        count: Int = 1
    ): Effect = CreateTokenEffect(
        count = DynamicAmount.Fixed(count),
        power = 0, toughness = 0,
        colors = emptySet(), creatureTypes = emptySet(),
        dynamicPower = dynamicPower, dynamicToughness = dynamicToughness,
        colorsFromChoice = com.wingedsheep.sdk.scripting.ChoiceSlot.COLOR,
        creatureTypesFromChoice = com.wingedsheep.sdk.scripting.ChoiceSlot.CREATURE_TYPE
    )

    /**
     * Create a token that's a copy of the source permanent.
     * "Create a token that's a copy of this creature."
     */
    fun CreateTokenCopyOfSelf(
        count: Int = 1,
        overridePower: Int? = null,
        overrideToughness: Int? = null,
        removeLegendary: Boolean = false,
        exceptions: com.wingedsheep.sdk.scripting.effects.CopyExceptions =
            com.wingedsheep.sdk.scripting.effects.CopyExceptions.None,
        exileAtStep: com.wingedsheep.sdk.core.Step? = null,
        addCardTypes: Set<String> = emptySet(),
    ): Effect =
        CreateTokenCopyOfSourceEffect(
            count,
            overridePower,
            overrideToughness,
            exileAtStep = exileAtStep,
            addCardTypes = addCardTypes,
            removeLegendary = removeLegendary,
            exceptions = exceptions,
        )

    /**
     * Create a token that's a copy of a permanent matching [filter] the controller chooses as this
     * resolves — no target (Season of Weaving).
     */
    fun CreateTokenCopyOfChosenPermanent(filter: GameObjectFilter = GameObjectFilter.Permanent): Effect =
        com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfChosenPermanentEffect(filter)

    /**
     * Remove every [counterType] counter from the source and create one token from [tokenFactory]
     * for each counter removed (Tetravus).
     */
    fun ConvertCountersToTokens(
        tokenFactory: CreateTokenEffect,
        counterType: CounterType = CounterType.PLUS_ONE_PLUS_ONE
    ): Effect = com.wingedsheep.sdk.scripting.effects.ConvertCountersToTokensEffect(counterType, tokenFactory)

    /**
     * Create a token that's a copy of a randomly chosen creature card with mana value [manaValue]
     * (the Momir Basic avatar payoff). Pool is the active [com.wingedsheep.sdk.core.Format.MomirBasic]'s
     * eligible creatures; see [CreateRandomCreatureTokenWithManaValueEffect].
     */
    fun CreateRandomCreatureTokenWithManaValue(manaValue: DynamicAmount): Effect =
        CreateRandomCreatureTokenWithManaValueEffect(manaValue)

    /**
     * Create a token that's a copy of a targeted permanent.
     * "Create a token that's a copy of target creature, except it's 1/1."
     *
     * @param attackDefender What an [attacking] copy attacks: the source's defending player
     *   (default) or, with `CONTROLLER_CHOOSES`, a player / planeswalker / battle its controller
     *   picks per token as it enters (CR 508.4).
     */
    fun CreateTokenCopyOfTarget(
        target: EffectTarget,
        count: Int = 1,
        overridePower: Int? = null,
        overrideToughness: Int? = null,
        tapped: Boolean = false,
        attacking: Boolean = false,
        triggeredAbilities: List<TriggeredAbility> = emptyList(),
        addedKeywords: Set<com.wingedsheep.sdk.core.Keyword> = emptySet(),
        addedSupertypes: Set<com.wingedsheep.sdk.core.Supertype> = emptySet(),
        removedSupertypes: Set<com.wingedsheep.sdk.core.Supertype> = emptySet(),
        overrideColors: Set<com.wingedsheep.sdk.core.Color>? = null,
        addedColors: Set<com.wingedsheep.sdk.core.Color> = emptySet(),
        overrideSubtypes: Set<com.wingedsheep.sdk.core.Subtype>? = null,
        addedSubtypes: Set<com.wingedsheep.sdk.core.Subtype> = emptySet(),
        overrideCardTypes: Set<com.wingedsheep.sdk.core.CardType>? = null,
        activatedAbilities: List<com.wingedsheep.sdk.scripting.ActivatedAbility> = emptyList(),
        addedStaticAbilities: List<com.wingedsheep.sdk.scripting.StaticAbility> = emptyList(),
        sacrificeAtStep: com.wingedsheep.sdk.core.Step? = null,
        sacrificeOnlyOnControllersTurn: Boolean = false,
        addCardTypes: Set<String> = emptySet(),
        exileAtStep: com.wingedsheep.sdk.core.Step? = null,
        exileUnlessSourceIsRingBearer: Boolean = false,
        controller: EffectTarget? = null,
        exceptions: com.wingedsheep.sdk.scripting.effects.CopyExceptions =
            com.wingedsheep.sdk.scripting.effects.CopyExceptions.None,
        stampCreator: Boolean = false,
        attachedTo: EffectTarget? = null,
        attackedPlayer: EffectTarget? = null,
        attackDefender: com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender =
            com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender.JOIN_SOURCE,
        basePower: DynamicAmount? = null,
        baseToughness: DynamicAmount? = null,
        initialCounters: Map<com.wingedsheep.sdk.core.CounterType, DynamicAmount> = emptyMap(),
        templateSource: TokenTemplateSource = TokenTemplateSource.RULES_TEXT,
    ): Effect = CreateTokenCopyOfTarget(
        target = target,
        count = DynamicAmount.Fixed(count),
        overridePower = overridePower,
        overrideToughness = overrideToughness,
        tapped = tapped,
        attacking = attacking,
        triggeredAbilities = triggeredAbilities,
        addedKeywords = addedKeywords,
        addedSupertypes = addedSupertypes,
        removedSupertypes = removedSupertypes,
        overrideColors = overrideColors,
        addedColors = addedColors,
        overrideSubtypes = overrideSubtypes,
        addedSubtypes = addedSubtypes,
        overrideCardTypes = overrideCardTypes,
        activatedAbilities = activatedAbilities,
        addedStaticAbilities = addedStaticAbilities,
        sacrificeAtStep = sacrificeAtStep,
        sacrificeOnlyOnControllersTurn = sacrificeOnlyOnControllersTurn,
        addCardTypes = addCardTypes,
        exileAtStep = exileAtStep,
        exileUnlessSourceIsRingBearer = exileUnlessSourceIsRingBearer,
        controller = controller,
        exceptions = exceptions,
        stampCreator = stampCreator,
        attachedTo = attachedTo,
        attackedPlayer = attackedPlayer,
        attackDefender = attackDefender,
        basePower = basePower,
        baseToughness = baseToughness,
        initialCounters = initialCounters,
        templateSource = templateSource,
    )

    /**
     * [CreateTokenCopyOfTarget] with a count evaluated at resolution ("create X tokens that are
     * copies of target creature" — For the Common Good).
     */
    fun CreateTokenCopyOfTarget(
        target: EffectTarget,
        count: DynamicAmount,
        overridePower: Int? = null,
        overrideToughness: Int? = null,
        tapped: Boolean = false,
        attacking: Boolean = false,
        triggeredAbilities: List<TriggeredAbility> = emptyList(),
        addedKeywords: Set<com.wingedsheep.sdk.core.Keyword> = emptySet(),
        addedSupertypes: Set<com.wingedsheep.sdk.core.Supertype> = emptySet(),
        removedSupertypes: Set<com.wingedsheep.sdk.core.Supertype> = emptySet(),
        overrideColors: Set<com.wingedsheep.sdk.core.Color>? = null,
        addedColors: Set<com.wingedsheep.sdk.core.Color> = emptySet(),
        overrideSubtypes: Set<com.wingedsheep.sdk.core.Subtype>? = null,
        addedSubtypes: Set<com.wingedsheep.sdk.core.Subtype> = emptySet(),
        overrideCardTypes: Set<com.wingedsheep.sdk.core.CardType>? = null,
        activatedAbilities: List<com.wingedsheep.sdk.scripting.ActivatedAbility> = emptyList(),
        addedStaticAbilities: List<com.wingedsheep.sdk.scripting.StaticAbility> = emptyList(),
        sacrificeAtStep: com.wingedsheep.sdk.core.Step? = null,
        sacrificeOnlyOnControllersTurn: Boolean = false,
        addCardTypes: Set<String> = emptySet(),
        exileAtStep: com.wingedsheep.sdk.core.Step? = null,
        exileUnlessSourceIsRingBearer: Boolean = false,
        controller: EffectTarget? = null,
        exceptions: com.wingedsheep.sdk.scripting.effects.CopyExceptions =
            com.wingedsheep.sdk.scripting.effects.CopyExceptions.None,
        stampCreator: Boolean = false,
        attachedTo: EffectTarget? = null,
        attackedPlayer: EffectTarget? = null,
        attackDefender: com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender =
            com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender.JOIN_SOURCE,
        basePower: DynamicAmount? = null,
        baseToughness: DynamicAmount? = null,
        initialCounters: Map<com.wingedsheep.sdk.core.CounterType, DynamicAmount> = emptyMap(),
        templateSource: TokenTemplateSource = TokenTemplateSource.RULES_TEXT,
    ): Effect = CreateTokenCopyOfTargetEffect(
        target = target,
        count = count,
        overridePower = overridePower,
        overrideToughness = overrideToughness,
        tapped = tapped,
        attacking = attacking,
        triggeredAbilities = triggeredAbilities,
        addedKeywords = addedKeywords,
        addedSupertypes = addedSupertypes,
        removedSupertypes = removedSupertypes,
        overrideColors = overrideColors,
        addedColors = addedColors,
        overrideSubtypes = overrideSubtypes,
        addedSubtypes = addedSubtypes,
        overrideCardTypes = overrideCardTypes,
        activatedAbilities = activatedAbilities,
        addedStaticAbilities = addedStaticAbilities,
        sacrificeAtStep = sacrificeAtStep,
        sacrificeOnlyOnControllersTurn = sacrificeOnlyOnControllersTurn,
        addCardTypes = addCardTypes,
        exileAtStep = exileAtStep,
        exileUnlessSourceIsRingBearer = exileUnlessSourceIsRingBearer,
        controller = controller,
        exceptions = exceptions,
        stampCreator = stampCreator,
        attachedTo = attachedTo,
        attackedPlayer = attackedPlayer,
        attackDefender = attackDefender,
        basePower = basePower,
        baseToughness = baseToughness,
        initialCounters = initialCounters,
        templateSource = templateSource,
    )

    /**
     * Create a token that's a copy of the equipped creature.
     * Used for equipment like Helm of the Host.
     */
    fun CreateTokenCopyOfEquippedCreature(
        removeLegendary: Boolean = false,
        grantHaste: Boolean = false
    ): Effect = CreateTokenCopyOfEquippedCreatureEffect(removeLegendary, grantHaste)

    /**
     * Create [count] of a predefined token — one whose full definition lives in the token registry
     * by [tokenType] ("Sword", "Doombot", "The Void"). The common ones have their own facade
     * ([CreateTreasure], [CreateFood], [CreateClue], …); use this for the rest.
     */
    fun CreatePredefinedToken(
        tokenType: String,
        count: Int = 1,
        controller: EffectTarget? = null,
        tapped: Boolean = false,
        imageUri: String? = null,
        dynamicPower: DynamicAmount? = null,
        dynamicToughness: DynamicAmount? = null,
    ): Effect = CreatePredefinedTokenEffect(
        tokenType, count, controller, tapped, imageUri = imageUri,
        dynamicPower = dynamicPower, dynamicToughness = dynamicToughness,
    )

    /** The printed card Scrap occupies the plain registry key. */
    fun CreateScrap(): Effect = CreatePredefinedTokenEffect("Scrap Token", nameOverride = "Scrap")

    /** [CreatePredefinedToken] with a count evaluated at resolution. */
    fun CreatePredefinedToken(
        tokenType: String,
        count: DynamicAmount,
        controller: EffectTarget? = null,
        tapped: Boolean = false,
        imageUri: String? = null,
        dynamicPower: DynamicAmount? = null,
        dynamicToughness: DynamicAmount? = null,
    ): Effect = CreatePredefinedTokenEffect(
        tokenType, controller = controller, tapped = tapped, dynamicCount = count, imageUri = imageUri,
        dynamicPower = dynamicPower, dynamicToughness = dynamicToughness,
    )

    /**
     * Create Treasure tokens.
     * "{T}, Sacrifice this artifact: Add one mana of any color."
     *
     * @param count Number of tokens to create
     * @param tapped Whether the tokens enter the battlefield tapped
     * @param controller Who controls the tokens (null = effect controller); pass
     *   `EffectTarget.TargetController` for "its controller creates two Treasure tokens"
     *   (An Offer You Can't Refuse)
     */
    fun CreateTreasure(count: Int = 1, tapped: Boolean = false, controller: EffectTarget? = null, imageUri: String? = null): Effect =
        CreatePredefinedTokenEffect("Treasure", count, controller, tapped = tapped, imageUri = imageUri)

    /**
     * Create Gold tokens — an artifact with "Sacrifice this token: Add one mana of any color."
     * (`PredefinedTokens.Gold`; Curse of Opulence). [controller] redirects them, as on
     * [CreateTreasure]; inside `ForEachPlayer` the visited player creates them.
     */
    fun CreateGold(count: Int = 1, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Gold", count, controller)

    /**
     * Create a dynamic number of Treasure tokens — the count is evaluated at resolution
     * time. Used for cards like Goldvein Hydra ("create a number of tapped Treasure tokens
     * equal to its power") where the amount depends on game state.
     */
    fun CreateTreasure(count: DynamicAmount, tapped: Boolean = false, imageUri: String? = null): Effect =
        CreatePredefinedTokenEffect("Treasure", tapped = tapped, dynamicCount = count, imageUri = imageUri)

    /**
     * Create 0/1 colorless Eldrazi Spawn creature tokens.
     * "Sacrifice this creature: Add {C}."
     *
     * @param count Number of tokens to create
     * @param controller Who controls the tokens (null = effect controller)
     */
    fun CreateEldraziSpawn(count: Int = 1, controller: EffectTarget? = null, imageUri: String? = null): Effect =
        CreatePredefinedTokenEffect("Eldrazi Spawn", count, controller, imageUri = imageUri)

    /**
     * Create N 1/1 black and green Pest creature tokens with "When this creature dies, you gain 1
     * life." — Strixhaven's Witherbloom token (`PredefinedTokens.Pest`).
     *
     * Predefined rather than inline because the token is named and carries a triggered ability,
     * which the inline [CreateToken] facade does not expose.
     */
    fun CreatePest(count: Int = 1, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Pest", count, controller)

    /**
     * Create N 1/1 colorless Phyrexian Mite artifact creature tokens with toxic 1 and "This token
     * can't block." — Phyrexia: All Will Be One's Mite (`PredefinedTokens.PhyrexianMite`).
     */
    fun CreatePhyrexianMite(count: Int = 1, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Phyrexian Mite", count, controller)

    /** [CreatePhyrexianMite] with a count evaluated at resolution — White Sun's Twilight's X. */
    fun CreatePhyrexianMite(count: DynamicAmount, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Phyrexian Mite", controller = controller, dynamicCount = count)

    /** Create green 1/1 Forest Dryad land creature tokens with intrinsic Forest mana abilities. */
    fun CreateForestDryad(count: Int = 1, tapped: Boolean = false, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Forest Dryad", count, controller, tapped = tapped)

    /** [CreateForestDryad] with a count evaluated at resolution (Awaken the Woods). */
    fun CreateForestDryad(count: DynamicAmount, tapped: Boolean = false, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Forest Dryad", controller = controller, tapped = tapped, dynamicCount = count)

    /** Create colorless Junk artifacts with the sorcery-speed sacrifice-to-impulse ability. */
    fun CreateJunk(count: Int = 1, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Junk", count, controller)

    /** Dynamic-count variant of [CreateJunk]. */
    fun CreateJunk(count: DynamicAmount, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Junk", controller = controller, dynamicCount = count)

    /**
     * Create N Powerstone tokens — The Brothers' War's colorless artifact with "{T}: Add {C}. This
     * mana can't be spent to cast a nonartifact spell." (`PredefinedTokens.Powerstone`). Almost
     * every printing says "a tapped Powerstone token", hence [tapped]; [controller] redirects them
     * ("its controller creates a tapped Powerstone token" — Cityscape Leveler).
     */
    fun CreatePowerstone(count: Int = 1, tapped: Boolean = false, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Powerstone", count, controller, tapped = tapped)

    /** [CreatePowerstone] with a count evaluated at resolution. */
    fun CreatePowerstone(count: DynamicAmount, tapped: Boolean = false, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Powerstone", controller = controller, tapped = tapped, dynamicCount = count)

    /**
     * Create a dynamic number of 0/1 colorless Eldrazi Spawn creature tokens.
     * The count is evaluated at resolution time.
     */
    fun CreateEldraziSpawn(
        count: DynamicAmount,
        controller: EffectTarget? = null,
        imageUri: String? = null
    ): Effect = CreatePredefinedTokenEffect(
        tokenType = "Eldrazi Spawn",
        controller = controller,
        dynamicCount = count,
        imageUri = imageUri
    )

    /**
     * "You may behold a [filter]. If you do, [ifBeheld]." — the resolution-time behold
     * (choose a matching permanent you control or reveal a matching card from hand). See
     * [com.wingedsheep.sdk.scripting.effects.BeholdEffect]. Used by Sarkhan, Dragon Ascendant.
     */
    fun Behold(
        filter: com.wingedsheep.sdk.scripting.GameObjectFilter,
        ifBeheld: Effect? = null,
        otherwise: Effect? = null
    ): Effect = com.wingedsheep.sdk.scripting.effects.BeholdEffect(filter, ifBeheld, otherwise)

    /**
     * Create Meteorite artifact tokens (Roxanne, Starfall Savant).
     * A colorless artifact named Meteorite with "When this token enters, it deals 2 damage to
     * any target." and "{T}: Add one mana of any color." Roxanne creates them tapped.
     *
     * @param count Number of tokens to create
     * @param tapped Whether the tokens enter the battlefield tapped
     * @param controller Who controls the tokens (null = effect controller)
     */
    fun CreateMeteorite(count: Int = 1, tapped: Boolean = false, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Meteorite", count, controller, tapped = tapped)

    /**
     * Create Food artifact tokens.
     * "{2}, {T}, Sacrifice this artifact: You gain 3 life."
     *
     * @param count Number of tokens to create
     * @param controller Who controls the tokens (null = spell controller)
     */
    fun CreateFood(count: Int = 1, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Food", count, controller)

    /**
     * Create a dynamic number of Food tokens — the count is evaluated at resolution time.
     * Twin of [CreateBlood]'s dynamic overload, for cards whose Food count depends on game state
     * or on a cast-time choice (The Goose Mother: "create half X Food tokens, rounded up").
     */
    fun CreateFood(count: DynamicAmount, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Food", controller = controller, dynamicCount = count)

    /**
     * Create Blood artifact tokens.
     * "{1}, {T}, Discard a card, Sacrifice this artifact: Draw a card."
     *
     * @param count Number of tokens to create
     * @param controller Who controls the tokens (null = spell controller)
     */
    fun CreateBlood(count: Int = 1, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Blood", count, controller)

    /**
     * Create a dynamic number of Blood tokens — the count is evaluated at resolution time.
     * Used for cards like Lacerate Flesh ("create a number of Blood tokens equal to the amount
     * of excess damage dealt to that creature this way") where the amount depends on game state.
     */
    fun CreateBlood(count: DynamicAmount, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Blood", controller = controller, dynamicCount = count)

    /**
     * Create Clue artifact tokens.
     * "{2}, Sacrifice this token: Draw a card."
     *
     * @param count Number of tokens to create
     * @param controller Who controls the tokens (null = spell controller)
     */
    fun CreateClue(count: Int = 1, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Clue", count, controller)

    /** Create a dynamic number of Clue tokens — the count is evaluated at resolution time. */
    fun CreateClue(count: DynamicAmount, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Clue", controller = controller, dynamicCount = count)

    /**
     * Investigate (keyword action, CR 701.16a): create a Clue token, [count] times. Unlike
     * [CreateClue] this *is* the keyword action, so "whenever you investigate" payoffs see it —
     * use it exactly when the card text says "investigate", and [CreateClue] when it says "create
     * a Clue token".
     *
     * @param count Number of times to investigate (e.g. "investigate twice" → 2)
     * @param controller Who investigates and controls the Clues (null = spell controller)
     */
    fun Investigate(count: Int = 1, controller: EffectTarget? = null): Effect =
        InvestigateEffect(DynamicAmount.Fixed(count), controller)

    /**
     * Investigate a dynamic number of times — "investigate once for each …" (Wojek Investigator),
     * where the repetition count is only known at resolution. A count of zero investigates not at
     * all, which is what the wording means when nothing qualifies.
     */
    fun Investigate(count: DynamicAmount, controller: EffectTarget? = null): Effect =
        InvestigateEffect(count, controller)

    /**
     * Create Lander artifact tokens.
     * "{2}, {T}, Sacrifice this token: Search your library for a basic land card,
     * put it onto the battlefield tapped, then shuffle."
     *
     * @param count Number of tokens to create
     * @param controller Who controls the tokens (null = spell controller)
     */
    fun CreateLander(count: Int = 1, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Lander", count, controller)

    /**
     * Create Shard enchantment tokens (Niko, Light of Hope).
     * A colorless "Enchantment — Shard" with "{2}, Sacrifice this enchantment: Scry 1, then draw a
     * card." The Clue token's enchantment cousin.
     *
     * @param count Number of tokens to create
     * @param controller Who controls the tokens (null = spell controller)
     */
    fun CreateShard(count: Int = 1, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Shard", count, controller)

    /**
     * Create Heartwood artifact tokens (Reality Fracture).
     * A red and green "Artifact — Heartwood" with "{T}: Add {R} or {G}."
     *
     * @param count Number of tokens to create
     * @param tapped Whether the tokens enter the battlefield tapped
     * @param controller Who controls the tokens (null = spell controller)
     */
    fun CreateHeartwood(count: Int = 1, tapped: Boolean = false, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Heartwood", count, controller, tapped)

    /**
     * Create Lotus artifact tokens (Reality Fracture — Kwia Vigorbloom).
     * A colorless "Artifact" named Lotus with "{T}, Sacrifice this token: Add three mana of any
     * one color."
     *
     * @param count Number of tokens to create
     * @param controller Who controls the tokens (null = spell controller)
     */
    fun CreateLotus(count: Int = 1, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Lotus", count, controller)

    /**
     * Create Forest Tentacle tokens (Reality Fracture — Verdant Kraken).
     * A 3/3 green "Land Creature — Forest Tentacle"; its "{T}: Add {G}." is the Forest type's
     * intrinsic mana ability (CR 305.6), subject to summoning sickness like any creature's.
     *
     * @param count Number of tokens to create
     * @param tapped Whether the tokens enter the battlefield tapped
     * @param controller Who controls the tokens (null = the ability's controller)
     */
    fun CreateForestTentacle(count: Int = 1, tapped: Boolean = false, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Forest Tentacle", count, controller, tapped)

    /**
     * Create Mutavault land tokens.
     * "{T}: Add {C}."
     * "{1}: This token becomes a 2/2 creature with all creature types until end of turn.
     *  It's still a land."
     *
     * @param count Number of tokens to create
     * @param tapped Whether the tokens enter the battlefield tapped
     * @param controller Who controls the tokens (null = spell controller)
     */
    fun CreateMutavault(count: Int = 1, tapped: Boolean = false, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Mutavault", count, controller, tapped)

    /**
     * Create a Role token attached to a target creature.
     * Role tokens are Enchantment — Aura Role tokens. If the target already has a Role
     * the same player controls, that Role is put into the graveyard first.
     *
     * @param roleName The Role type (e.g., "Sorcerer Role")
     * @param target The creature to attach the Role to
     */
    fun CreateRoleToken(roleName: String, target: EffectTarget): Effect =
        CreateAuraTokenEffect(roleName, target)

    /**
     * Create a named, predefined Aura token attached to a target object — "create a green Aura
     * enchantment token named Settlement attached to up to one target land you control". No token
     * is created when the target is unchosen or can't legally be enchanted by it (CR 303.4i).
     *
     * @param tokenName The registered token name (e.g. "Settlement")
     * @param target The object to attach the token to
     */
    fun CreateAuraToken(tokenName: String, target: EffectTarget): Effect =
        CreateAuraTokenEffect(tokenName, target)

    /**
     * Incubate N (CR 701.51). Create an Incubator token with N +1/+1 counters on it
     * and "{2}: Transform this token." It transforms into a 0/0 Phyrexian artifact creature.
     *
     * Implemented purely as composition: the predefined token executor publishes the
     * created token's entity ID into pipeline collection [CREATED_TOKENS], and a
     * subsequent [AddCountersEffect] places the +1/+1 counters via [EffectTarget.PipelineTarget].
     */
    fun Incubate(n: Int): Effect = MechanicPatterns.incubate(n)

    /**
     * Incubate X (CR 701.51), where the +1/+1 counter count is a [DynamicAmount]
     * resolved at resolution time (e.g., the triggering spell's mana value).
     */
    fun Incubate(amount: com.wingedsheep.sdk.scripting.values.DynamicAmount): Effect =
        MechanicPatterns.incubate(amount)

    /**
     * Target creature explores.
     *
     * "Reveal the top card of your library. If it's a land card, put it into your hand.
     * Otherwise, put a +1/+1 counter on this creature, then put the card back on top of
     * your library or put it into your graveyard."
     *
     * @param target The creature that explores (default: context target 0)
     */
    fun Explore(target: EffectTarget): Effect =
        ExploreEffect(target)

    /**
     * Create a Map artifact token.
     * "{1}, {T}, Sacrifice this artifact: Target creature you control explores.
     *  Activate only as a sorcery."
     *
     * @param count Number of tokens to create
     */
    fun CreateMapToken(count: Int = 1, imageUri: String? = null, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Map", count, controller, imageUri = imageUri)

    /**
     * Create a dynamic number of Map tokens — the count is evaluated at resolution time.
     * Used for cards like Journey On ("create X Map tokens, where X is one plus the number
     * of opponents who control an artifact") where the amount depends on game state.
     */
    fun CreateMapToken(count: DynamicAmount, imageUri: String? = null): Effect =
        CreatePredefinedTokenEffect("Map", dynamicCount = count, imageUri = imageUri)

    /**
     * Create Drone artifact creature tokens.
     * "Flying. This token can block only creatures with flying."
     *
     * @param count Number of tokens to create
     */
    fun CreateDroneToken(count: Int = 1): Effect =
        CreatePredefinedTokenEffect("Drone", count)

    /**
     * Create Munitions artifact tokens (noncreature). Created by Weapons Manufacturing.
     * "When this token leaves the battlefield, it deals 2 damage to any target."
     *
     * @param count Number of tokens to create
     */
    fun CreateMunitionsToken(count: Int = 1): Effect =
        CreatePredefinedTokenEffect("Munitions", count)

    /**
     * Create Aetherdrift's "3/2 colorless Vehicle artifact token with crew 1" — a *noncreature*
     * artifact with power and toughness, so it does nothing until something crews it.
     *
     * @param count Number of tokens to create
     * @param controller Who controls the tokens (null = the effect's controller)
     */
    fun CreateVehicleToken(count: Int = 1, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Vehicle", count, controller)

    /** Dynamic-count variant of [CreateVehicleToken]. */
    fun CreateVehicleToken(count: DynamicAmount, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Vehicle", controller = controller, dynamicCount = count)

    /**
     * Create Mutagen artifact tokens (Teenage Mutant Ninja Turtles).
     * "{1}, {T}, Sacrifice this token: Put a +1/+1 counter on target creature.
     *  Activate only as a sorcery."
     *
     * @param count Number of tokens to create
     */
    fun CreateMutagenToken(count: Int = 1): Effect =
        CreatePredefinedTokenEffect("Mutagen", count)

    /**
     * Create a dynamic number of Mutagen artifact tokens — the count is evaluated at
     * resolution time. Used for X-cost makers like Mutagen Man, Living Ooze
     * ("create X Mutagen tokens").
     */
    fun CreateMutagenToken(count: DynamicAmount): Effect =
        CreatePredefinedTokenEffect("Mutagen", dynamicCount = count)

    /**
     * Create Everywhere land tokens (Overlord of the Hauntwoods).
     * "A colorless land token named Everywhere that is every basic land type."
     * The token has all five basic land subtypes and taps for any color (the mana
     * ability of each basic land type); it does not have the basic supertype.
     *
     * @param count Number of tokens to create
     * @param tapped Whether the tokens enter the battlefield tapped
     * @param controller Who controls the tokens (null = spell controller)
     */
    fun CreateEverywhere(count: Int = 1, tapped: Boolean = false, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("Everywhere", count, controller, tapped)

    /**
     * Create New Planet land tokens (Star Trek): "a tapped Planet land token named New Planet
     * with '{T}: Add one mana of any color.'" Every printed creator makes it tapped.
     *
     * @param count Number of tokens to create
     * @param tapped Whether the tokens enter the battlefield tapped
     * @param controller Who controls the tokens (null = spell controller)
     */
    fun CreateNewPlanet(count: Int = 1, tapped: Boolean = true, controller: EffectTarget? = null): Effect =
        CreatePredefinedTokenEffect("New Planet", count, controller, tapped)

    // =========================================================================
    // Protection, Choice & Keyword-Grant Effects
    // =========================================================================

    /**
     * Grant protection from a fixed color to a target (no player choice).
     * "{W}: Target creature gains protection from red until end of turn." (Crimson Acolyte)
     *
     * Composes [GrantKeywordEffect] with the `PROTECTION_FROM_<COLOR>` string keyword —
     * the same projected keyword the static "Protection from red" ability produces.
     */
    fun GrantProtectionFromColor(
        color: Color,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantKeywordEffect("PROTECTION_FROM_${color.name}", target, duration)

    /**
     * "Target creature gains protection from each color until end of turn." (Eldritch Immunity)
     *
     * Five [GrantProtectionFromColor] grants. The card prints no color word, so unlike five separate
     * grants these stay when a text-changing effect changes one (CR 612.2).
     */
    fun GrantProtectionFromEachColor(target: EffectTarget, duration: Duration = Duration.EndOfTurn): Effect =
        Composite(Color.entries.map { GrantKeywordEffect("PROTECTION_FROM_${it.name}", target, duration, fixedWord = true) })

    /**
     * The inverse of [GrantProtectionFromColor]: "Target creature loses protection from black until
     * end of turn." (Cephalid Snitch)
     *
     * Every instance of protection from [color] goes, printed or granted, but one granted later
     * applies again (CR 613.7). Protection from another quality is a separate ability (CR 702.16g)
     * and stays, protection from everything included.
     */
    fun RemoveProtectionFromColor(
        color: Color,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = RemoveKeywordEffect("PROTECTION_FROM_${color.name}", target, duration)

    /**
     * Grant protection from a fixed card type to a target (no player choice).
     * "Target permanent you control gains protection from artifacts …" (Razor Barrier)
     *
     * The card-type sibling of [GrantProtectionFromColor], composing [GrantKeywordEffect] with
     * the `PROTECTION_FROM_CARDTYPE_<TYPE>` string keyword — the same projected keyword the
     * printed `KeywordAbility.Protection(ProtectionScope.CardType(...))` static and the
     * player-chosen [GrantProtectionFromChosenCardType] both produce, so targeting, blocking,
     * and combat damage all read it from one place.
     *
     * [controller] = `ControllerPredicate.ControlledByOpponent` narrows it to "protection from
     * creatures your opponents control" (Crypsis) — see [ProtectionScope.CardType].
     * [spellsOnly] restricts the quality to spells of this type (Devoted Caretaker). A cycling
     * trigger of an instant card is an ability, even though its source has the right card type.
     */
    fun GrantProtectionFromCardType(
        cardType: CardType,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn,
        controller: com.wingedsheep.sdk.scripting.predicates.ControllerPredicate? = null,
        spellsOnly: Boolean = false
    ): Effect = GrantKeywordEffect(
        ProtectionScope.CardType(cardType.name, controller, spellsOnly).protectionKeyword(),
        target,
        duration
    )

    /**
     * Grant protection from a fixed subtype to a target (no player choice) — the subtype sibling
     * of [GrantProtectionFromCardType]. [cardType] narrows the quality ("from God creatures");
     * [negated] takes its complement: "creatures you control gain protection from non-Human
     * creatures until end of turn" (Spare from Evil) is
     * `ForEachInGroup(GroupFilter(Creature.youControl()), GrantProtectionFromSubtype("Human",
     * IterationEntity, cardType = "Creature", negated = true))`.
     *
     * Composes [GrantKeywordEffect] with the projected
     * [com.wingedsheep.sdk.scripting.ProtectionScope.Subtype.protectionKeyword] — the same keyword
     * a printed `Protection(ProtectionScope.Subtype(...))` projects, so targeting, blocking,
     * attaching and damage all read it from one place.
     */
    fun GrantProtectionFromSubtype(
        subtype: String,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn,
        cardType: String? = null,
        negated: Boolean = false
    ): Effect = GrantKeywordEffect(
        com.wingedsheep.sdk.scripting.ProtectionScope.Subtype(subtype, cardType, negated).protectionKeyword(),
        target,
        duration
    )

    /**
     * Choose a color, then run [then] with the chosen color exposed via the effect
     * context. Atomic effects under [then] (e.g. [GrantHexproofFromChosenColor],
     * [GrantCantBeBlockedByChosenColor]) read the color and apply per-color
     * modifications. Compose with [Composite] for multi-grant cards (e.g. Skrelv).
     * [chooser] names who picks — `Chooser.ControllerOfTarget` for "of its controller's
     * choice" (Pale Wayfarer).
     */
    fun ChooseColorThen(
        then: Effect,
        prompt: String = "Choose a color",
        chooser: Chooser = Chooser.Controller
    ): Effect = ChooseColorThenEffect(then, prompt, chooser = chooser)

    /**
     * Choose **one or more** colors — "the color or colors of your choice" — then run [then] with
     * the whole chosen set exposed via the effect context (`chosenColors`). Pair with
     * [ChangeColorToChosen] for Quickchange: "Target creature becomes the color or colors of your
     * choice until end of turn." Colorless is never a choice: at least one color is picked.
     */
    fun ChooseColorsThen(
        then: Effect,
        prompt: String = "Choose one or more colors"
    ): Effect = ChooseColorThenEffect(then, prompt, maxColors = Color.entries.size)

    /**
     * Choose a number, then run [then] with the chosen number exposed via the effect
     * context (as X). Atomic effects and filters under [then] read it through
     * `manaValueEqualsX()` (via
     * `GameObjectFilter`/`GroupFilter` `manaValueEqualsX()`). Compose with [Composite]
     * for multi-step cards (Void: destroy all, then reveal & discard). [minValue]/[maxValue]
     * bound the legal choice; [random] picks it uniformly at random instead of prompting
     * ("choose 1, 2, or 3 at random" — Tibalt's Trickery).
     */
    fun ChooseNumberThen(
        then: Effect,
        minValue: Int = 0,
        maxValue: Int = 16,
        prompt: String = "Choose a number",
        random: Boolean = false
    ): Effect = ChooseNumberThenEffect(then, minValue, DynamicAmount.Fixed(maxValue), prompt, random)

    /** Choose a number with a ceiling evaluated before the choice replaces X. */
    fun ChooseNumberThen(
        then: Effect,
        maxValue: DynamicAmount,
        minValue: Int = 0,
        prompt: String = "Choose a number"
    ): Effect = ChooseNumberThenEffect(then, minValue, maxValue, prompt)

    /** Place counters while limiting the resulting total, including replacement effects. */
    fun AddCountersWithLimit(
        counterType: CounterType,
        amount: DynamicAmount,
        totalLimit: DynamicAmount,
        target: EffectTarget
    ): Effect = com.wingedsheep.sdk.scripting.effects.AddCountersWithLimitEffect(
        counterType, amount, totalLimit, target
    )

    /**
     * Choose a number in [[minValue], [maxValue]] and store it durably on the source permanent
     * under [slot], to be read by a characteristic-defining ability (or any later ability)
     * through [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastChoice]. Re-callable: the
     * last chosen value wins. Use at entry (wrapped in `OnEnterRun`) and/or from an
     * upkeep trigger. For a "you may choose" clause, mark the running triggered ability
     * `optional = true`. Powers Shapeshifter's repeatable 0–7 P/T choice.
     */
    fun ChooseNumberForSource(
        minValue: Int = 0,
        maxValue: Int = 7,
        slot: com.wingedsheep.sdk.scripting.ChoiceSlot = com.wingedsheep.sdk.scripting.ChoiceSlot.CHOSEN_NUMBER,
        prompt: String = "Choose a number"
    ): Effect = com.wingedsheep.sdk.scripting.effects.ChooseNumberForSourceEffect(
        minValue, maxValue, slot, prompt
    )

    /**
     * "Note [amount]" for the source permanent: evaluate it once and store it durably on the
     * permanent under [slot] (replacing any prior note), read back as "the last noted …" through
     * [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastChoice]. Wrap in `OnEnterRun` for
     * "as this enters, note …". Powers Sigarda's Splendor's noted life total.
     */
    fun NoteNumberForSource(
        amount: DynamicAmount,
        slot: com.wingedsheep.sdk.scripting.ChoiceSlot = com.wingedsheep.sdk.scripting.ChoiceSlot.NOTED_NUMBER
    ): Effect = com.wingedsheep.sdk.scripting.effects.NoteNumberForSourceEffect(amount, slot)

    /**
     * The controller chooses an opponent, stored durably on the source entity under
     * [com.wingedsheep.sdk.scripting.ChoiceSlot.OPPONENT] and read back through
     * [com.wingedsheep.sdk.scripting.references.Player.ChosenOpponent]. Forced (no prompt)
     * with a single opponent, so 2-player games see no extra decision.
     */
    fun ChooseOpponent(
        prompt: String = "Choose an opponent",
        random: Boolean = false,
        secret: Boolean = false,
    ): Effect = com.wingedsheep.sdk.scripting.effects.ChooseOpponentForSourceEffect(prompt, random, secret)

    /**
     * The controller chooses a card type (CR 205.2a), stored durably on the source entity under
     * [com.wingedsheep.sdk.scripting.ChoiceSlot.CARD_TYPE] and read back at cost-calculation /
     * projection time through
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.CardTypeEqualsChosenComponent] (build
     * the filter with `GameObjectFilter.…ofChosenCardTypeComponent()`). [allowedCardTypes] restricts
     * the offered set (default all); pass the non-creature list for "a card type other than
     * creature". [lookAtOpponentHand] reveals an opponent's hand to the controller first. Powers
     * Arachne, Psionic Weaver's "look at an opponent's hand, then choose a card type … Spells of the
     * chosen type cost {1} more."
     */
    fun ChooseCardTypeForSource(
        allowedCardTypes: List<String>? = null,
        lookAtOpponentHand: Boolean = false,
        slot: com.wingedsheep.sdk.scripting.ChoiceSlot = com.wingedsheep.sdk.scripting.ChoiceSlot.CARD_TYPE,
        prompt: String = "Choose a card type",
        sharedByCraftMaterials: Boolean = false,
    ): Effect = com.wingedsheep.sdk.scripting.effects.ChooseCardTypeForSourceEffect(
        allowedCardTypes, lookAtOpponentHand, slot, prompt, sharedByCraftMaterials
    )

    /** Grant a crew ability without replacing any crew ability already on the artifact. */
    fun GrantCrew(
        power: Int,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantKeywordEffect(KeywordAbility.grantedCrew(power), target, duration)

    /**
     * Grant Toxic N to a target until end of turn.
     *
     * Composes [GrantKeywordEffect] with the `TOXIC_<n>` string keyword — the same projected
     * keyword form printed Toxic produces (see `ToxicComponent`/`StateProjector`), so combat
     * damage reads printed + granted toxic from a single source of truth. No dedicated effect
     * type is needed (mirrors [GrantProtectionFromColor]).
     */
    fun GrantToxic(
        amount: Int,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantKeywordEffect("TOXIC_$amount", target, duration)

    /**
     * "[target] gains bushido [amount]" (Sensei Golden-Tail) — [GrantKeywordEffect] with the
     * `BUSHIDO_<n>` string keyword ([com.wingedsheep.sdk.scripting.Bushido.grantedKeyword]). The
     * engine derives the CR 702.45a trigger from it and `KeywordValue(BUSHIDO)` counts it, exactly
     * as for printed bushido; see [com.wingedsheep.sdk.scripting.Bushido].
     */
    fun GrantBushido(
        amount: Int,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantKeywordEffect(com.wingedsheep.sdk.scripting.Bushido.grantedKeyword(amount), target, duration)

    /**
     * "[target] gains rampage [amount]" (Rapid Fire) — [GrantKeywordEffect] with the `RAMPAGE_<n>`
     * string keyword ([com.wingedsheep.sdk.scripting.Rampage.grantedKeyword]). The engine derives
     * the CR 702.23a becomes-blocked trigger from it exactly as for printed rampage, and a
     * "with rampage" keyword filter matches it; see [com.wingedsheep.sdk.scripting.Rampage].
     */
    fun GrantRampage(
        amount: Int,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantKeywordEffect(com.wingedsheep.sdk.scripting.Rampage.grantedKeyword(amount), target, duration)

    /**
     * Grant Harmonize (CR 702.180) to a target instant or sorcery card in a graveyard.
     * "Target instant or sorcery card in your graveyard gains harmonize until end of turn. Its
     * harmonize cost is equal to its mana cost." — Songcrafter Mage.
     *
     * [cost] defaults to `null`, meaning the harmonize cost equals the card's own mana cost;
     * pass a [ManaCost] to grant a fixed harmonize cost instead.
     */
    fun GrantHarmonize(
        target: EffectTarget,
        cost: ManaCost? = null,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantHarmonizeEffect(target, cost, duration)

    /**
     * Grant Flashback (CR 702.34) to a target instant or sorcery card in a graveyard.
     * "Target instant or sorcery card in your graveyard gains flashback until end of turn. The
     * flashback cost is equal to its mana cost." — Archmage's Newt.
     *
     * [cost] defaults to `null`, meaning the flashback cost equals the card's own mana cost;
     * pass a [ManaCost] to grant a fixed flashback cost instead (e.g. `{0}` when saddled).
     */
    fun GrantFlashback(
        target: EffectTarget,
        cost: ManaCost? = null,
        duration: Duration = Duration.EndOfTurn,
        additionalCost: AdditionalCost? = null,
    ): Effect = GrantFlashbackEffect(target, cost, duration, additionalCost)

    /**
     * Grant Escape (CR 702.138) to a target card in a graveyard.
     * "Target creature card in your graveyard … gains escape until end of turn. The escape cost is
     * equal to its mana cost plus exile two other cards from your graveyard." — Desdemona,
     * Freedom's Edge: `GrantEscape(t, additionalCost = Costs.additional.ExileOtherCards(2))`.
     *
     * [cost] defaults to `null`, meaning the escape mana cost equals the card's own mana cost;
     * [additionalCost] is the escape cost's non-mana half.
     */
    fun GrantEscape(
        target: EffectTarget,
        cost: ManaCost? = null,
        additionalCost: AdditionalCost? = null,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantEscapeEffect(target, cost, additionalCost, duration)

    /**
     * Grant Embalm (CR 702.128) to a target creature card in a graveyard.
     * "Target creature card in your graveyard gains embalm until end of turn. The embalm cost is
     * equal to its mana cost." — Cursecloth Wrappings.
     *
     * [cost] defaults to `null`, meaning the embalm cost equals the card's own mana cost; pass a
     * [ManaCost] to grant a fixed embalm cost instead.
     */
    fun GrantEmbalm(
        target: EffectTarget,
        cost: ManaCost? = null,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantEmbalmEffect(target, cost, duration)

    /**
     * Grant "hexproof from the chosen color" to a target. Must run inside a
     * [ChooseColorThen] block — reads the chosen color from the effect context.
     */
    fun GrantHexproofFromChosenColor(
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantHexproofFromChosenColorEffect(target, duration)

    /**
     * Grant "protection from the chosen color" to a target. Must run inside a
     * [ChooseColorThen] block — reads the chosen color from the effect context.
     * Pair with [GrantHexproofFromChosenColor] / [GrantCantBeBlockedByChosenColor]
     * under one [ChooseColorThen] for multi-grant cards.
     */
    fun GrantProtectionFromChosenColor(
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantProtectionFromChosenColorEffect(target, duration)

    /**
     * [target] gains every variant of [keyword] — every protection ability, or every hexproof-from
     * ability — some permanent in [group] has, read at resolution: Concerted Effort's
     * "the same is true for … protection", Majestic Myriarch's hexproof variants. Fan it over a
     * group with [ForEachInGroup] and [EffectTarget.IterationEntity]. See
     * [com.wingedsheep.sdk.scripting.effects.GrantKeywordVariantsSharedByGroupEffect].
     */
    fun GrantKeywordVariantsSharedByGroup(
        keyword: Keyword,
        group: com.wingedsheep.sdk.scripting.filters.unified.GroupFilter,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantKeywordVariantsSharedByGroupEffect(keyword, group, target, duration)

    /**
     * Grant "protection from the card type of your choice" to a target (CR 702.16). The
     * executor presents the fixed protectable card-type choice and grants a floating
     * `PROTECTION_FROM_CARDTYPE_<TYPE>` keyword. Self-contained — unlike [GrantProtectionFromChosenColor]
     * it owns its choice, so it is not nested under a "choose X then" combinator. Used by
     * Pippin, Guard of the Citadel.
     */
    fun GrantProtectionFromChosenCardType(
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantProtectionFromChosenCardTypeEffect(target, duration)

    /**
     * Grant "protection from colorless or from the color of your choice" to a target (CR 702.16).
     * Self-contained like [GrantProtectionFromChosenCardType]: the executor offers Colorless plus
     * the five colors and grants a floating `PROTECTION_FROM_COLORLESS` / `PROTECTION_FROM_<COLOR>`
     * keyword. Used by Angelic Intervention.
     */
    fun GrantProtectionFromColorlessOrChosenColor(
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantProtectionFromColorlessOrChosenColorEffect(target, duration)

    /**
     * Grant a **player** protection from [scope] for [duration] (CR 702.16) — the
     * player-level counterpart of the creature protection statics. Defaults model
     * The One Ring: the controller gains protection from everything until their next turn.
     */
    fun GrantPlayerProtection(
        scope: ProtectionScope = ProtectionScope.Everything,
        duration: Duration = Duration.UntilYourNextTurn,
        target: EffectTarget = EffectTarget.Controller,
    ): Effect = GrantPlayerProtectionEffect(target = target, scope = scope, duration = duration)

    /**
     * [target], a player or a permanent, gains protection from [player] for [duration]: from
     * everything that player controls (Eon Frolicker, Guardian Archon). Compose one grant per
     * recipient; wrap it in [ForEachInGroup] for "you and planeswalkers you control".
     */
    fun GrantProtectionFromPlayer(
        player: EffectTarget,
        target: EffectTarget = EffectTarget.Controller,
        duration: Duration = Duration.UntilYourNextTurn,
    ): Effect = GrantPlayerProtectionEffect(target = target, duration = duration, fromPlayer = player)

    /**
     * Run [effect] once per color of [source], with that color set as the context's chosen
     * color — the non-interactive sibling of [ChooseColorThen]. Compose with any per-color
     * atom that reads the chosen color (e.g. [GrantProtectionFromChosenColor]).
     *
     * "[group] gain protection from each of [source]'s colors" (Éowyn, Fearless Knight) is:
     *
     *     Effects.ForEachColorOf(
     *         source = EffectTarget.ContextTarget(0),
     *         effect = ForEachInGroupEffect(group, Effects.GrantProtectionFromChosenColor(EffectTarget.IterationEntity)),
     *     )
     *
     * Colors are read from projected state on the battlefield (Layer-5 / Devoid honored),
     * else from printed colors (last-known information); a colorless source runs zero times.
     * When [source] is an about-to-leave permanent, run [ForEachColorOf] **before** the
     * exile/destroy step so its projected colors are still readable.
     */
    fun ForEachColorOf(
        source: EffectTarget.SingleEntity,
        effect: Effect
    ): Effect = ForEachColorOfEffect(source, effect)

    /**
     * Run [effect] once per color [source] **chose as it entered**, with that color exposed
     * through the chosen-color context (so `withChosenColor()` filters and the per-color atoms
     * read it). "You gain 1 life for each of the chosen colors it is" (Tablet of the Guilds) is
     *
     *     Effects.ForEachChosenColor(
     *         effect = Effects.If(Conditions.TriggeringSpellMatches(GameObjectFilter.Any.withChosenColor()), Effects.GainLife(1)),
     *     )
     *
     * Reads the recorded choice, not [source]'s own colors (compare [ForEachColorOf]); no choice
     * runs zero times. Iterates in WUBRG order.
     */
    fun ForEachChosenColor(
        source: EffectTarget.SingleEntity = EffectTarget.Self,
        effect: Effect
    ): Effect = com.wingedsheep.sdk.scripting.effects.ForEachEffect(
        com.wingedsheep.sdk.scripting.effects.IterationSpace.ChosenColorsOf(source), effect
    )

    /**
     * Run [effect] once per **kind of counter** among the permanents matching [filter], with
     * that kind exposed to [AddCountersOfChosenKind] via `kindFrom = CounterKindSource.ITERATION`.
     * "Then for each kind of counter among creatures you control, put a counter of that kind on
     * either of those tokens" (Exotic Pets) is a per-kind `SelectFromCollection` of one token
     * followed by `AddCountersOfChosenKind(PipelineTarget(pick, 0), kindFrom = ITERATION)`.
     * Kinds are snapshotted before the first iteration; none → zero iterations.
     */
    fun ForEachCounterKindAmong(
        filter: com.wingedsheep.sdk.scripting.filters.unified.GroupFilter,
        effect: Effect
    ): Effect = com.wingedsheep.sdk.scripting.effects.ForEachCounterKindAmongEffect(filter, effect)

    /**
     * Run [effect] once per **kind of counter** on [entity] (a single permanent — usually the
     * target), with that kind exposed to [AddCountersOfChosenKind] / [RemoveCountersOfIteratedKind]
     * via `kindFrom = CounterKindSource.ITERATION` and to a `{counter}` placeholder in a
     * `ChooseAction` label or selection prompt. "For each kind of counter on target permanent,
     * put another counter of that kind on it or remove one from it" (Dramatist's Puppet) is a
     * per-kind `ChooseAction` between the two. Kinds are snapshotted before the first
     * iteration; none → zero iterations.
     */
    fun ForEachCounterKindOn(
        entity: EffectTarget.SingleEntity,
        effect: Effect
    ): Effect = com.wingedsheep.sdk.scripting.effects.ForEachCounterKindOnEffect(entity, effect)

    /**
     * Grant "can't be blocked by creatures of the chosen color" to a target.
     * Must run inside a [ChooseColorThen] block — reads the chosen color from
     * the effect context.
     */
    fun GrantCantBeBlockedByChosenColor(
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantCantBeBlockedByChosenColorEffect(target, duration)

    /**
     * Grant a creature "can't be blocked except by creatures matching [blockerFilter]" for
     * [duration]. The one-shot, floating-effect counterpart to the static
     * [com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy] ability; for the color-only sibling use
     * [GrantCantBeBlockedExceptByColor]. Routes through the same projected evasion channel the
     * static ability uses, so the existing block rules enforce it.
     *
     * Used by Resilient Roadrunner: "{3}: This creature can't be blocked this turn except by
     * creatures with haste."
     */
    fun GrantCantBeBlockedExceptBy(
        target: EffectTarget,
        blockerFilter: GameObjectFilter,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantCantBeBlockedExceptByEffect(target, blockerFilter, duration)

    /** Remember the objects in [collection]; alternative blockers are checked when blocking. */
    fun GrantCantBeBlockedExceptByCollection(
        target: EffectTarget,
        collection: CollectionSlot,
        alternativeFilter: GameObjectFilter,
        duration: Duration
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantCantBeBlockedExceptByCollectionEffect(
        target, collection.key, alternativeFilter, duration
    )

    // =========================================================================
    // Control Effects
    // =========================================================================

    /**
     * Gain control of target permanent — or of target spell on the stack, until it leaves the stack
     * ([duration] is ignored for a spell).
     */
    fun GainControl(target: EffectTarget, duration: Duration = Duration.Permanent): Effect =
        GainControlEffect(target, duration)

    /**
     * [newController] (a player) gains control of [permanent] — "target opponent gains control of
     * this creature" (Stiltzkin), "enchanted creature's controller changes to target player".
     */
    fun GiveControl(
        permanent: EffectTarget,
        newController: EffectTarget,
        duration: Duration = Duration.Permanent
    ): Effect = com.wingedsheep.sdk.scripting.effects.GiveControlToTargetPlayerEffect(permanent, newController, duration)

    /** The active player gains control of [target] (Contested Game Ball, Risky Move). */
    fun GainControlByActivePlayer(target: EffectTarget = EffectTarget.Self): Effect =
        com.wingedsheep.sdk.scripting.effects.GainControlByActivePlayerEffect(target)

    /**
     * [newOwner] becomes the owner of [card] (CR 407.3) — "You own target card in the ante"
     * (Darkpact). The card stays put; only the ante cards change ownership.
     */
    fun ChangeOwnership(
        card: EffectTarget = EffectTarget.ContextTarget(0),
        newOwner: EffectTarget = EffectTarget.Controller
    ): Effect = ChangeOwnershipEffect(card, newOwner)

    /**
     * Exchange control of two objects — permanents on the battlefield or a spell on the stack
     * ("exchange control of this creature and that spell", Perplexing Chimera).
     */
    fun ExchangeControl(
        target1: EffectTarget,
        target2: EffectTarget
    ): Effect = ExchangeControlEffect(target1, target2)

    /** Exchange control of two equally sized groups of permanents in one action. */
    fun ExchangeControl(first: CollectionSlot, second: CollectionSlot): Effect =
        ExchangeControlEffect(first.asTarget, second.asTarget, exchangeCollections = true)

    /**
     * Exchange the text boxes of two permanents (CR 701.12h) — each one's rules text becomes the
     * other's. Indefinite by default. "As Deadpool enters, you may exchange his text box and another
     * creature's" is the `then` of an `EntersWithChoice(CREATURE_ON_BATTLEFIELD, …)`:
     * `ExchangeTextBoxes(EffectTarget.Self, EffectTarget.ChosenCreature)`.
     */
    fun ExchangeTextBoxes(
        first: EffectTarget,
        second: EffectTarget,
        duration: Duration = Duration.Permanent,
    ): Effect = ExchangeTextBoxesEffect(first, second, duration)

    /**
     * The player who controls the most creatures of the given subtype gains control of the target.
     */
    fun GainControlByMostOfSubtype(subtype: Subtype, target: EffectTarget = EffectTarget.Self): Effect =
        GainControlByRankEffect(PlayerRankMetric.CreaturesOfSubtype(subtype), target)

    /**
     * The player with strictly more life than every other player gains control of the
     * target. On a tie for highest life, nothing happens. (Ghazbán Ogre.)
     */
    fun GainControlByMostLife(target: EffectTarget = EffectTarget.Self): Effect =
        GainControlByRankEffect(PlayerRankMetric.LifeTotal, target)

    /**
     * The player with the lowest life total gains control of the target. The mirror of
     * [GainControlByMostLife] — and, unlike it, a tie is the ordinary case rather than an edge one
     * (two players both on 20), so [tieBreak] defaults to letting the ability's controller pick
     * from the tied players. That is Loxodon Peacekeeper's printed wording: "If two or more players
     * are tied for lowest life total, you choose one of them, and that player gains control of this
     * creature." Pass [RankTieBreak.NONE] for a card that instead does nothing on a tie.
     */
    fun GainControlByLowestLife(
        target: EffectTarget = EffectTarget.Self,
        tieBreak: RankTieBreak = RankTieBreak.CONTROLLER_CHOOSES
    ): Effect = GainControlByRankEffect(
        metric = PlayerRankMetric.LifeTotal,
        target = target,
        direction = PlayerRankDirection.LEAST,
        tieBreak = tieBreak
    )

    /**
     * Choose a creature type. If you control more creatures of that type than each
     * other player, gain control of all creatures of that type.
     */
    fun ChooseCreatureTypeGainControl(duration: Duration = Duration.Permanent): Effect =
        CreatureTypePatterns.chooseCreatureTypeGainControl(duration)

    // =========================================================================
    // Conditional & optional effects — every "if" and "you may" is one GatedEffect
    // =========================================================================
    //
    // Four printed shapes, four facades, one frame. Each lowers to a [GatedEffect] whose [Gate]
    // names *what* must succeed; the gated executor owns the unwind order for all of them (targets
    // lock when the ability is put on the stack, the gate resolves at resolution, then `then` or
    // `otherwise` runs). Card code never builds a `GatedEffect` or a `Gate` itself.

    /**
     * "If [condition], [then]. Otherwise, [otherwise]." — a state test evaluated at resolution;
     * no decision, no pause.
     */
    fun If(
        condition: Condition,
        then: Effect,
        otherwise: Effect? = null,
        descriptionOverride: String? = null
    ): GatedEffect = GatedEffect(
        gate = Gate.WhenCondition(condition),
        then = then,
        otherwise = otherwise,
        descriptionOverride = descriptionOverride
    )

    /**
     * "You may [effect]." — the controller (or [decisionMaker]) answers yes or no at resolution.
     *
     * @param otherwise Runs iff the chooser declines ("If that player doesn't, …").
     * @param decisionMaker Who answers. Defaults to the controller; only the prompt is delegated
     *   (e.g. [EffectTarget.TargetController] for "that creature's controller may …").
     * @param sourceRequiredZone Skip silently if the source has left this zone by resolution.
     * @param inlineOnTrigger Render the yes/no inline on the triggering permanent.
     * @param hint Reminder text shown under the prompt.
     * @param dynamicHint Reminder text whose `{n}` is filled in at resolution ([DynamicHint]); use it
     *   when several instances of one ability can be on the stack carrying different numbers.
     * @param feasibility Precondition for the action being possible at all. Unmet at resolution ⇒ the
     *   prompt is skipped and [otherwise] runs directly. Only for preconditions the *engine* can
     *   decide — never to pre-empt a genuine player choice.
     * @param prompt The question the yes/no asks, when it differs from the effect's description
     *   ("Buy your way out of Worms of the Earth?").
     * @param descriptionOverride Hand-written ability text instead of the derived "You may …".
     */
    fun May(
        effect: Effect,
        otherwise: Effect? = null,
        prompt: String? = null,
        decisionMaker: EffectTarget? = null,
        sourceRequiredZone: Zone? = null,
        inlineOnTrigger: Boolean = false,
        hint: String? = null,
        dynamicHint: DynamicHint? = null,
        feasibility: FeasibilityCheck? = null,
        descriptionOverride: String? = null,
        choiceLabels: ChoiceLabels? = null
    ): GatedEffect = GatedEffect(
        gate = Gate.MayDecide(
            prompt = prompt,
            hint = hint,
            dynamicHint = dynamicHint,
            sourceRequiredZone = sourceRequiredZone,
            inlineOnTrigger = inlineOnTrigger,
            feasibility = feasibility,
            choiceLabels = choiceLabels
        ),
        then = effect,
        otherwise = otherwise,
        decisionMaker = decisionMaker,
        descriptionOverride = descriptionOverride
    )

    /**
     * "You may [cost]. If you do, [then]. Otherwise, [otherwise]." — the gate is *paying* a
     * recognized cost primitive (mana, life, …); the player is only asked when they can pay.
     *
     * @param decisionMaker Who is offered the payment ("…unless that creature's controller pays
     *   {1}"). Defaults to the controller.
     * @param subject The object the question is about, shown beside the prompt ([GatedEffect.subject]).
     */
    fun MayPay(
        cost: Effect,
        then: Effect,
        otherwise: Effect? = null,
        decisionMaker: EffectTarget? = null,
        descriptionOverride: String? = null,
        subject: EffectTarget.SingleEntity? = null
    ): GatedEffect = GatedEffect(
        gate = Gate.MayPay(cost),
        then = then,
        otherwise = otherwise,
        decisionMaker = decisionMaker,
        descriptionOverride = descriptionOverride,
        subject = subject
    )

    /**
     * "You may pay [cost]. If you do, [then]." — the mana form of [MayPay]. With no [otherwise] the
     * engine gives it the optional-mana-payment UX: manual source selection as it resolves. A
     * targeted trigger of this shape chooses its targets on the stack and asks to pay on resolution;
     * "When you do, … target …" passes a `ReflexiveTrigger` as [then], so the reflexive half targets
     * after paying.
     */
    fun MayPay(
        cost: ManaCost,
        then: Effect,
        otherwise: Effect? = null,
        subject: EffectTarget.SingleEntity? = null
    ): GatedEffect = MayPay(PayManaCostEffect(cost), then, otherwise, subject = subject)

    /**
     * "You may pay {X}. If you do, [then]." — asks whether to pay, then for X (0 to the most the
     * player can afford; 0 is a real payment), pays it, and binds it into [then]'s context as
     * `DynamicAmount.XValue`.
     *
     * @param decisionMaker Who chooses X and pays it ("that player may pay any amount of mana" —
     *   Power Leak). Defaults to the controller.
     * @param additionalManaCost The fixed mana paid with X — `ManaCost.parse("{R}")` for "you may pay
     *   {X}{R}" (Tilonalli's Summoner). Empty for a bare "{X}".
     * @param descriptionOverride The printed sentence, for a [then] whose generated text reads
     *   poorly in the prompt (a delayed trigger, tokens entering attacking).
     */
    fun MayPayX(
        then: Effect,
        decisionMaker: EffectTarget? = null,
        additionalManaCost: ManaCost = ManaCost.ZERO,
        descriptionOverride: String? = null
    ): GatedEffect = GatedEffect(
        gate = Gate.MayPayX(additionalManaCost),
        then = then,
        decisionMaker = decisionMaker,
        descriptionOverride = descriptionOverride
    )

    /** Collect payments in turn order, then bind each player's X for the payoff. */
    fun EachPlayerMayPayX(then: Effect, prompt: String): GatedEffect =
        GatedEffect(gate = Gate.MayPayX(eachPlayer = true), then = then, descriptionOverride = prompt)

    /**
     * "You may pay any amount of life. If you do, [then]." — prompts for X (0 to the most life the
     * player can pay), pays it, and binds it into [then]'s context as `DynamicAmount.XValue`
     * (Necrodominance: "draw that many cards").
     */
    fun MayPayAnyAmountOfLife(then: Effect): GatedEffect =
        GatedEffect(gate = Gate.MayPayAnyAmountOfLife, then = then)

    /**
     * "[action]. If you do, [then]. If you don't, [otherwise]." — gates on whether [action]
     * actually accomplished its work, not on a decision. Wrap in [May] for the common
     * "You may [action]. If you do, [then]".
     *
     * The default [SuccessCriterion.Auto] is only legal on action shapes it can infer success
     * from (a terminal zone move) — card-load validation rejects it elsewhere; pass
     * [SuccessCriterion.Always] / [SuccessCriterion.CollectionNonEmpty] explicitly for actions
     * whose outcome isn't a zone-size delta.
     */
    fun IfYouDo(
        action: Effect,
        then: Effect,
        otherwise: Effect? = null,
        successCriterion: SuccessCriterion = SuccessCriterion.Auto,
        descriptionOverride: String? = null
    ): GatedEffect = GatedEffect(
        gate = Gate.DoAction(action, successCriterion),
        then = then,
        otherwise = otherwise,
        descriptionOverride = descriptionOverride
    )

    // =========================================================================
    // Composite, Iteration, Trigger & Modal Effects
    // =========================================================================

    /**
     * Do nothing — the empty sequence, for a branch that has no effect ("otherwise, nothing
     * happens"). Sequencing effects is `a then b`; see [Effect.then].
     */
    val Nothing: Effect = CompositeEffect(emptyList())

    /**
     * Two or more printed sentences, each its own instruction. Adjacent damage steps from one source
     * are one sentence ("deals 2 damage to target creature and 3 damage to its controller") and are
     * dealt as one damage event; a second sentence that deals damage again ("Blooming Blast also
     * deals 3 damage to that creature's controller", Goblin Barrage's kicked half) is a separate
     * event — its own replacement choices, lifelink gain and damage triggers. Adjacent moves off the
     * battlefield are one sentence the same way ("destroy target creature and target land"), and
     * "destroy target land. If this spell was kicked, destroy another target land" is two, as is
     * "destroy …, then destroy …". Each sentence runs as its own sequence, so a damage or move step
     * never continues into the next sentence.
     */
    fun Sentences(vararg sentences: Effect): Effect {
        require(sentences.size >= 2) { "Sentences takes two or more sentences" }
        return CompositeEffect(sentences.map { if (it is CompositeEffect) it else CompositeEffect(listOf(it)) })
    }

    /**
     * Combine a *computed* list of effects — one built by mapping over data, or one that needs a
     * [descriptionOverride]. A written-out sequence is `a then b then c` ([Effect.then]).
     *
     * @param stopOnError when true, abort the remaining effects if one fails.
     * @param descriptionOverride render a single hand-written sentence instead of joining sub-effects.
     * @param descriptionAmounts dynamic values interpolated into `{0}`, `{1}`, … of [descriptionOverride] at runtime.
     */
    fun Composite(
        effects: List<Effect>,
        stopOnError: Boolean = false,
        descriptionOverride: String? = null,
        descriptionAmounts: List<DynamicAmount> = emptyList()
    ): Effect = CompositeEffect(effects, stopOnError, descriptionOverride, descriptionAmounts)

    /**
     * Run [effects] once per target of the spell or ability, each iteration seeing only its own
     * target as `ContextTarget(0)` ("put a +1/+1 counter on each of up to two target creatures").
     * A single DealDamage body deals damage simultaneously to the chosen targets; a multi-effect
     * body executes its sequence per target.
     */
    fun ForEachTarget(vararg effects: Effect): Effect = ForEachTarget(effects.toList())

    /** [ForEachTarget] over a list of per-target effects. */
    fun ForEachTarget(effects: List<Effect>): Effect = com.wingedsheep.sdk.scripting.effects.ForEachTargetEffect(effects)

    /**
     * Run [effect] once per still-legal target of the one declaration [group] came from — the
     * handles `targets(…)` returned — with the visited target bound as `EffectTarget.IterationEntity`
     * and every other declaration still readable through its own handle. For a spell with targets
     * besides the ones it iterates: Spinning Wheel Kick's "target creature you control deals damage
     * equal to its power to each of X target creatures and/or planeswalkers" is
     * `ForEachTargetOf(victims, DealDamage(powerOf(attacker), IterationEntity, damageSource = attacker))`.
     */
    fun ForEachTargetOf(group: List<EffectTarget.BoundVariable>, effect: Effect): Effect {
        require(group.isNotEmpty()) { "ForEachTargetOf needs the handles of a targets(…) declaration" }
        val id = group.first().name.substringBefore('[')
        require(group.all { it.name.substringBefore('[') == id }) {
            "ForEachTargetOf takes the handles of one targets(…) declaration"
        }
        return com.wingedsheep.sdk.scripting.effects.ForEachEffect(
            com.wingedsheep.sdk.scripting.effects.IterationSpace.TargetsOf(id), effect
        )
    }

    /**
     * Run [body] [amount] times, the count evaluated once at resolution ("for each blight counter on
     * it, each opponent …" — Rottenmouth Viper).
     */
    fun Repeat(amount: DynamicAmount, body: Effect): Effect = com.wingedsheep.sdk.scripting.effects.RepeatDynamicTimesEffect(amount, body)

    /**
     * "[player] may [cost]. If they don't, [suffer]." — a punisher choice made at resolution.
     * [consequenceDescription] overrides the rendered "if they don't" clause; [onPaid] is what
     * happens when they do. [keyword] marks the cost as that keyword's own (`echo(…)` sets Echo).
     */
    fun PayOrSuffer(
        cost: PayCost,
        suffer: Effect,
        player: EffectTarget = EffectTarget.Controller,
        consequenceDescription: String? = null,
        onPaid: Effect? = null,
        keyword: com.wingedsheep.sdk.core.Keyword? = null
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.PayOrSufferEffect(cost, suffer, player, consequenceDescription, onPaid, keyword)

    /**
     * A reflexive trigger (CR 603.12): do [action] (optionally — "you may"), and *when you do*,
     * [reflexiveEffect] goes on the stack with its own [reflexiveTargetRequirements], chosen then.
     */
    fun ReflexiveTrigger(
        action: Effect,
        reflexiveEffect: Effect,
        optional: Boolean = true,
        reflexiveTargetRequirements: List<TargetRequirement> = emptyList(),
        hint: String? = null,
        descriptionOverride: String? = null
    ): Effect = com.wingedsheep.sdk.scripting.effects.ReflexiveTriggerEffect(
        action, optional, reflexiveEffect, reflexiveTargetRequirements, hint, descriptionOverride
    )

    /**
     * [ReflexiveTrigger] whose "when you do" effect declares its own targets — chosen when the
     * reflexive trigger goes on the stack, after [action] was done:
     *
     * ```kotlin
     * Effects.ReflexiveTrigger(action = Effects.PayMana("{U}")) {
     *     val attacker = target(TargetFilter.AttackingCreature.other())
     *     effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, attacker)
     * }
     * ```
     */
    fun ReflexiveTrigger(
        action: Effect,
        optional: Boolean = true,
        hint: String? = null,
        descriptionOverride: String? = null,
        whenYouDo: TargetedEffectBuilder.() -> Unit
    ): Effect {
        val body = TargetedEffectBuilder().apply(whenYouDo)
        return com.wingedsheep.sdk.scripting.effects.ReflexiveTriggerEffect(
            action, optional, body.requireEffect("A reflexive trigger"), body.targetRequirements, hint, descriptionOverride
        )
    }

    /**
     * Create a delayed triggered ability (CR 603.7) — at the next [step] ("at the beginning of the
     * next end step, …") or on a [trigger] event (optionally [watchedTarget]-scoped), until [expiry].
     * Use [carry] to let the delayed ability remember cards in pipeline collections.
     * See [com.wingedsheep.sdk.scripting.effects.CreateDelayedTriggerEffect] for every field.
     */
    fun CreateDelayedTrigger(
        effect: Effect,
        step: com.wingedsheep.sdk.core.Step? = null,
        trigger: TriggerSpec? = null,
        watchedTarget: EffectTarget? = null,
        watchedRecipient: EffectTarget? = null,
        expiry: com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry = com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry.EndOfTurn,
        fireOnce: Boolean = false,
        repeatAtEachMatchingStep: Boolean = false,
        timing: com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming = com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming.CURRENT_TURN_OR_LATER,
        stepScope: com.wingedsheep.sdk.scripting.effects.DelayedTriggerStepScope = com.wingedsheep.sdk.scripting.effects.DelayedTriggerStepScope.STEP,
        targetRequirement: TargetRequirement? = null,
        additionalTargetRequirements: List<TargetRequirement> = emptyList(),
        fireOnPlayer: EffectTarget? = null,
        carry: List<CollectionSlot> = emptyList(),
        stopCost: com.wingedsheep.sdk.scripting.effects.DelayedTriggerStopCost? = null,
        interveningIf: Condition? = null
    ): Effect = com.wingedsheep.sdk.scripting.effects.CreateDelayedTriggerEffect(
        step, effect, trigger, watchedTarget, watchedRecipient, expiry, fireOnce, repeatAtEachMatchingStep,
        timing, stepScope, targetRequirement, additionalTargetRequirements, fireOnPlayer,
        carry.map { it.key }, stopCost, interveningIf
    )

    /**
     * [CreateDelayedTrigger] whose effect declares its own targets, chosen when the delayed
     * trigger fires ("at the beginning of the next combat, target creature you control …").
     */
    fun CreateDelayedTrigger(
        step: com.wingedsheep.sdk.core.Step? = null,
        trigger: TriggerSpec? = null,
        watchedTarget: EffectTarget? = null,
        watchedRecipient: EffectTarget? = null,
        expiry: com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry = com.wingedsheep.sdk.scripting.effects.DelayedTriggerExpiry.EndOfTurn,
        fireOnce: Boolean = false,
        repeatAtEachMatchingStep: Boolean = false,
        timing: com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming = com.wingedsheep.sdk.scripting.effects.DelayedTriggerTiming.CURRENT_TURN_OR_LATER,
        stepScope: com.wingedsheep.sdk.scripting.effects.DelayedTriggerStepScope = com.wingedsheep.sdk.scripting.effects.DelayedTriggerStepScope.STEP,
        fireOnPlayer: EffectTarget? = null,
        carry: List<CollectionSlot> = emptyList(),
        body: TargetedEffectBuilder.() -> Unit
    ): Effect {
        val built = TargetedEffectBuilder().apply(body)
        val requirements = built.targetRequirements
        return com.wingedsheep.sdk.scripting.effects.CreateDelayedTriggerEffect(
            step, built.requireEffect("A delayed trigger"), trigger, watchedTarget, watchedRecipient, expiry,
            fireOnce, repeatAtEachMatchingStep, timing, stepScope, requirements.firstOrNull(), requirements.drop(1),
            fireOnPlayer, carry.map { it.key }
        )
    }

    /**
     * A modal effect — choose [chooseCount] (at least [minChooseCount]) of [modes]. The common
     * shapes have shorter spellings: `ModalEffect.chooseOne(…)`, `chooseTwo`, `chooseUpToDynamic`.
     * See [ModalEffect] for every field.
     */
    fun Modal(
        modes: List<Mode>,
        chooseCount: Int = 1,
        minChooseCount: Int = chooseCount,
        allowRepeat: Boolean = false,
        additionalManaCostPerExtraMode: String? = null,
        additionalCostPerExtraMode: com.wingedsheep.sdk.scripting.costs.CostAtom? = null,
        chooseAllIfBlightPaid: Boolean = false,
        dynamicChooseCount: DynamicAmount? = null,
        dynamicMinChooseCount: DynamicAmount? = null,
        excludePreviouslyChosenModes: Boolean = false,
        excludeModesChosenThisTurn: Boolean = false,
        countsAsModalSpell: Boolean = true,
        mayChooseNone: Boolean = false,
        eachModeTargetsDifferent: Boolean = false,
        chooseAtRandom: Boolean = false,
        modeChooser: Player = Player.You,
    ): Effect = ModalEffect(
        modes, chooseCount, minChooseCount, allowRepeat, additionalManaCostPerExtraMode,
        additionalCostPerExtraMode, chooseAllIfBlightPaid, dynamicChooseCount, dynamicMinChooseCount,
        excludePreviouslyChosenModes, excludeModesChosenThisTurn, countsAsModalSpell,
        mayChooseNone, eachModeTargetsDifferent, chooseAtRandom, modeChooser
    )

    /**
     * A budget modal ("choose up to [budget] {P} worth of modes" — the Season cycle): each mode
     * costs [com.wingedsheep.sdk.scripting.effects.BudgetMode.cost] pips and may repeat.
     */
    fun BudgetModal(budget: Int, modes: List<com.wingedsheep.sdk.scripting.effects.BudgetMode>): Effect =
        com.wingedsheep.sdk.scripting.effects.BudgetModalEffect(budget, modes)

    /**
     * Flip a coin; [wonEffect] if you win the flip, [lostEffect] if you lose it. In a loop over
     * players, "for each opponent, you flip a coin" names the [flipper] (Mutalith Vortex Beast).
     */
    fun FlipCoin(
        wonEffect: Effect? = null, lostEffect: Effect? = null, flipper: EffectTarget = EffectTarget.Controller
    ): Effect = com.wingedsheep.sdk.scripting.effects.FlipCoinEffect(wonEffect, lostEffect, flipper)

    /**
     * Flip a coin and look only at the side: "if the coin comes up heads/tails" (Molten Sentry). Nobody
     * wins or loses this flip (CR 705.2), so use [FlipCoin] whenever the card says "win" or "lose".
     */
    fun FlipCoinHeadsOrTails(
        headsEffect: Effect? = null, tailsEffect: Effect? = null, flipper: EffectTarget = EffectTarget.Controller
    ): Effect = com.wingedsheep.sdk.scripting.effects.FlipCoinEffect(headsEffect, tailsEffect, flipper, hasWinner = false)

    /** Flip two coins: [bothHeadsEffect], [bothTailsEffect], or [mixedEffect] (Two-Headed Giant). Nobody wins or loses them. */
    fun FlipTwoCoins(
        bothHeadsEffect: Effect? = null,
        bothTailsEffect: Effect? = null,
        mixedEffect: Effect? = null
    ): Effect = com.wingedsheep.sdk.scripting.effects.FlipTwoCoinsEffect(bothHeadsEffect, bothTailsEffect, mixedEffect)

    /** Collect private choices, reveal together, then execute the chosen outcomes. */
    fun SecretChoice(
        choice: com.wingedsheep.sdk.scripting.effects.SecretChoice,
        participants: List<Player> = listOf(Player.Each),
        then: Effect? = null,
    ): Effect = com.wingedsheep.sdk.scripting.effects.SecretChoiceEffect(participants, choice, then)

    /**
     * Secret ballots over a typed candidate collection. Pair with PipelineBuilder.runStoringCollection
     * to allocate the winning collection without exposing pipeline keys at the card boundary.
     */
    fun SecretEntities(
        from: CollectionSlot,
        storeChosen: String,
        optional: Boolean = true,
        participants: List<Player> = listOf(Player.Each),
        then: Effect? = null,
    ): Effect = SecretChoice(
        com.wingedsheep.sdk.scripting.effects.SecretChoice.Entity(from.key, optional, storeChosen),
        participants, then,
    )

    /** Numeric secret choices; ranked outcomes rebind controller and X to each matching chooser. */
    fun SecretNumbers(
        highestEffect: Effect? = null,
        lowestEffect: Effect? = null,
        tiedEffect: Effect? = null,
        minValue: Int = 0,
        maxValue: DynamicAmount = DynamicAmount.Fixed(99),
        outcomeMinValue: Int = 1,
        matchedEffect: Effect? = null,
        unmatchedEffect: Effect? = null,
        aboveLowestEffect: Effect? = null,
        participants: List<Player> = listOf(Player.Each),
        then: Effect? = null,
        guessUnusedNumber: Boolean = false,
        storeHighestPlayers: CollectionSlot? = null,
        eachEffect: Effect? = null,
    ): Effect = SecretChoice(
        com.wingedsheep.sdk.scripting.effects.SecretChoice.Number(
            minValue, maxValue, outcomeMinValue, highestEffect, lowestEffect, tiedEffect,
            matchedEffect, unmatchedEffect, aboveLowestEffect, guessUnusedNumber, storeHighestPlayers?.key, eachEffect,
        ), participants, then,
    )

    /**
     * Compose an inline Gather → Select → Move pipeline with typed slot handles —
     * the facade-respecting replacement for hand-threading string slot keys between
     * raw pipeline step constructors. Serializes to the exact [CompositeEffect] tree
     * the steps would produce by hand; see [PipelineBuilder] for the step vocabulary.
     *
     * ```kotlin
     * effect = Effects.Pipeline {
     *     val looked = gather(CardSource.TopOfLibrary(DynamicAmount.Fixed(7)))
     *     val (kept, rest) = chooseExactlySplit(2, from = looked)
     *     toHand(kept)
     *     toGraveyard(rest)
     * }
     * ```
     *
     * @param stopOnError when true, abort the remaining steps if one fails.
     * @param descriptionOverride render a single hand-written sentence instead of joining steps.
     * @param descriptionAmounts dynamic values interpolated into `{0}`, `{1}`, … of [descriptionOverride] at runtime.
     */
    fun Pipeline(
        stopOnError: Boolean = false,
        descriptionOverride: String? = null,
        descriptionAmounts: List<DynamicAmount> = emptyList(),
        block: PipelineBuilder.() -> Unit
    ): Effect = PipelineBuilder.build(stopOnError, descriptionOverride, descriptionAmounts, block)

    // -------------------------------------------------------------------------
    // Collection-reading effects, typed. Each takes a pipeline handle from an
    // `Effects.Pipeline { }` step, so card code never spells a collection key.
    // -------------------------------------------------------------------------

    /** Run [effect] once per entity in [collection], bound as [EffectTarget.IterationEntity]. */
    fun ForEachInCollection(collection: CollectionSlot, effect: Effect): Effect =
        com.wingedsheep.sdk.scripting.effects.ForEachInCollectionEffect(collection.key, effect)

    /** Run [effect] once for each player matching [players] (see the list form). */
    fun ForEachPlayer(players: Player, effect: Effect): Effect = ForEachPlayerEffect(players, listOf(effect))

    /** Tap (or, with [tap] = false, untap) every permanent in [collection]. */
    fun TapCollection(collection: CollectionSlot, tap: Boolean = true): Effect =
        com.wingedsheep.sdk.scripting.effects.TapUntapCollectionEffect(collection.key, tap)

    /** Put [count] [counterType] counters on each entity in [collection]. */
    fun AddCountersToCollection(collection: CollectionSlot, counterType: CounterType, count: Int = 1): Effect =
        AddCountersToCollectionEffect(collection.key, counterType, count)

    /** Put [amount] [counterType] counters, evaluated at resolution, on each entity in [collection]. */
    fun AddCountersToCollection(collection: CollectionSlot, counterType: CounterType, amount: DynamicAmount): Effect =
        AddCountersToCollectionEffect(collection.key, counterType, amount = amount)

    /** Omit [from] with [includeMatchingExiledCards] for a purely live permission over exile. */
    fun GrantMayPlayFromExile(
        from: CollectionSlot? = null,
        expiry: com.wingedsheep.sdk.scripting.effects.MayPlayExpiry =
            com.wingedsheep.sdk.scripting.effects.MayPlayExpiry.EndOfTurn,
        withAnyManaType: Boolean = false,
        condition: com.wingedsheep.sdk.scripting.conditions.Condition? = null,
        entersTapped: GameObjectFilter? = null,
        onPlayRider: Effect? = null,
        insteadOfGraveyard: AfterResolveDestination? = null,
        nonLandOnly: Boolean = false,
        castFaceIndex: Int? = null,
        ownerControls: Boolean = false,
        castColorRestriction: Color? = null,
        castColorCount: Int? = null,
        castSpellTypes: Set<com.wingedsheep.sdk.core.CardType>? = null,
        recipient: EffectTarget = EffectTarget.Controller,
        asThoughFlash: Boolean = false,
        maxPlays: Int? = null,
        onePerCardType: Boolean = false,
        spendAsAnyColor: com.wingedsheep.sdk.scripting.effects.ManaSpentAsAnyColor? = null,
        withAnyManaColor: Boolean = false,
        fixedAlternativeManaCost: ManaCost? = null,
        affinityFor: com.wingedsheep.sdk.core.CardType? = null,
        genericCostReduction: Int = 0,
        grantsUndaunted: Boolean = false,
        foretellCostReduction: Int? = null,
        withoutPayingManaCost: Boolean = false,
        includeMatchingExiledCards: GameObjectFilter? = null,
    ): Effect = GrantMayPlayFromExileEffect(
        withoutPayingManaCost = withoutPayingManaCost,
        includeMatchingExiledCards = includeMatchingExiledCards,
        affinityFor = affinityFor, genericCostReduction = genericCostReduction,
        grantsUndaunted = grantsUndaunted,
        foretellCostReduction = foretellCostReduction,
        from = from?.key,
        expiry = expiry,
        withAnyManaType = withAnyManaType,
        withAnyManaColor = withAnyManaColor,
        spendAsAnyColor = spendAsAnyColor,
        condition = condition,
        entersTapped = entersTapped,
        onPlayRider = onPlayRider,
        ownerControls = ownerControls,
        recipient = recipient,
        insteadOfGraveyard = insteadOfGraveyard,
        asThoughFlash = asThoughFlash,
        nonLandOnly = nonLandOnly,
        castFaceIndex = castFaceIndex,
        castColorRestriction = castColorRestriction,
        castColorCount = castColorCount,
        castSpellTypes = castSpellTypes,
        maxPlays = maxPlays,
        onePerCardType = onePerCardType,
        fixedAlternativeManaCost = fixedAlternativeManaCost
    )

    /** Waterbend-cast the cards in [from] from exile (see the String overload). */
    fun WaterbendCastFromExile(
        from: CollectionSlot,
        condition: com.wingedsheep.sdk.scripting.conditions.Condition? = null,
        expiry: MayPlayExpiry = MayPlayExpiry.Permanent,
    ): Effect = WaterbendCastFromExile(from.key, condition, expiry)

    /** The cards in [from] become plotted. */
    fun MakePlotted(from: CollectionSlot, ownerControls: Boolean = false): Effect =
        MakePlottedEffect(from.key, ownerControls)

    /**
     * The cards in [from] may be played without paying their mana costs — this turn, or until
     * [expiry]; [ownerControls] gives each card's waiver to its owner ("its owner may cast it").
     * [fromLibraryTop] is for a card still on top of your library: it is revealed and may be played
     * from there this turn, for as long as it stays on top (Temporal Aperture).
     */
    fun GrantPlayWithoutPayingCost(
        from: CollectionSlot,
        expiry: MayPlayExpiry = MayPlayExpiry.EndOfTurn,
        ownerControls: Boolean = false,
        fromLibraryTop: Boolean = false
    ): Effect = GrantPlayWithoutPayingCostEffect(from.key, expiry, ownerControls, fromLibraryTop)

    /** Casting the cards in [from] this turn requires [additionalCost]. */
    fun GrantPlayWithAdditionalCost(from: CollectionSlot, additionalCost: AdditionalCost): Effect =
        GrantPlayWithAdditionalCostEffect(from.key, additionalCost)

    /** Each spell cast from [from] costs [amount] more — unless it targets something matching [unlessTargets]. */
    fun GrantPlayWithCostIncrease(from: CollectionSlot, amount: Int, unlessTargets: GameObjectFilter? = null): Effect =
        GrantPlayWithCostIncrease(from.key, amount, unlessTargets)

    /** [CastFromCollectionWithoutPayingCost], storing the card that was cast in [storeCastTo]. */
    fun CastFromCollectionWithoutPayingCost(
        from: CollectionSlot,
        storeCastTo: CollectionSlot,
    ): Effect = CastFromCollectionWithoutPayingCost(from.key, storeCastTo.key)

    /** Offer the chosen card at its printed suspend cost (The Face of Boe). */
    fun CastForSuspendCost(from: CollectionSlot): Effect =
        com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect(
            from = from.key, payManaCost = true, castUsing = Keyword.SUSPEND
        )

    /** Exile the permanent face down as a foretold card. */
    fun Foretell(target: EffectTarget, cost: ManaCost): Effect =
        com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect(target, Zone.EXILE, foretellCost = cost)

    /** Cast a card from [from] without paying its mana cost (see the String overload). */
    fun CastFromCollectionWithoutPayingCost(
        from: CollectionSlot,
        insteadOfGraveyard: AfterResolveDestination? = null,
        caster: com.wingedsheep.sdk.scripting.effects.Chooser =
            com.wingedsheep.sdk.scripting.effects.Chooser.Controller,
        storeCastTo: String? = null,
        redirectSpellTypes: Set<com.wingedsheep.sdk.core.CardType> = emptySet(),
    ): Effect = CastFromCollectionWithoutPayingCost(from.key, storeCastTo, insteadOfGraveyard, caster, redirectSpellTypes)

    /**
     * "You may cast that card face down as a 2/2 creature spell without paying its mana cost" —
     * the first card in [from], during this effect's resolution; the card needs no morph. With
     * [turnsFaceUpInstead] the permanent it becomes carries Illusionary Mask's rider: until turned
     * face up, it turns face up instead of assigning/dealing damage, being dealt damage, or
     * becoming tapped, and then does so.
     */
    fun CastFaceDownFromCollection(
        from: CollectionSlot,
        turnsFaceUpInstead: Boolean = false,
        storeCastTo: String? = null,
    ): Effect = CastFromCollectionWithoutPayingCostEffect(
        from = from.key,
        storeCastTo = storeCastTo,
        castFaceDown = true,
        turnsFaceUpInstead = turnsFaceUpInstead,
    )

    /**
     * Cast a card from [from], paying its mana cost (see the String overload). [additionalManaCost]
     * is "by paying {R}{R} in addition to its other costs" (Ogre Battlecaster) — owed on top of the
     * mana cost for this one cast. [costReduction] is "It costs {4} less to cast this way" (Uvilda,
     * Dean of Perfection) — generic mana taken off after every increase. [withAnyManaType] is "and
     * mana of any type can be spent to cast that spell" (Summon: Esper Valigarmanda) — every pip of
     * that one cast accepts mana of any type.
     */
    fun CastFromCollection(
        from: CollectionSlot,
        insteadOfGraveyard: AfterResolveDestination? = null,
        caster: com.wingedsheep.sdk.scripting.effects.Chooser =
            com.wingedsheep.sdk.scripting.effects.Chooser.Controller,
        storeCastTo: String? = null,
        additionalManaCost: String? = null,
        costReduction: Int = 0,
        withAnyManaType: Boolean = false,
    ): Effect = CastFromCollection(
        from.key, storeCastTo, insteadOfGraveyard, caster, additionalManaCost, costReduction, withAnyManaType,
    )

    /**
     * "Cast that card by paying [cost] rather than paying its mana cost" — during this effect's
     * resolution, like [CastFromCollectionWithoutPayingCost], but owing [cost] in place of the mana
     * cost (an alternative cost, CR 118.9). Amped Raptor: `CastFromCollectionByPaying(card,
     * Costs.additional.PayPlayerCounters(CounterType.ENERGY, DynamicAmounts.sourceManaValue()))` —
     * "an amount of {E} equal to its mana value", priced off the spell being cast. Nothing is cast
     * when the caster can't afford [cost]; wrap in [May] for the "you may" wording.
     */
    fun CastFromCollectionByPaying(
        from: CollectionSlot,
        cost: com.wingedsheep.sdk.scripting.AdditionalCost,
        storeCastTo: String? = null,
    ): Effect = CastFromCollectionWithoutPayingCostEffect(
        from = from.key,
        storeCastTo = storeCastTo,
        alternativeCost = cost,
    )

    /**
     * "Cast that card by paying [manaCost] rather than paying its mana cost" — the mana spelling of
     * [CastFromCollectionByPaying]: a fixed alternative mana cost (CR 118.9), from whichever zone the
     * card is in. Jadzi, Oracle of Arcavios: `CastFromCollectionByPaying(spell, "{1}")` over the
     * revealed top card of the library. {X} is 0; cost increases, reductions and additional costs
     * still apply. Nothing is cast when the caster can't pay.
     */
    fun CastFromCollectionByPaying(
        from: CollectionSlot,
        manaCost: String,
        storeCastTo: String? = null,
    ): Effect = CastFromCollectionWithoutPayingCostEffect(
        from = from.key,
        storeCastTo = storeCastTo,
        alternativeManaCost = ManaCost.parse(manaCost),
    )

    /** Play (land or spell) a card from [from] without paying its mana cost. */
    fun PlayFromCollectionWithoutPayingCost(from: CollectionSlot): Effect =
        PlayFromCollectionWithoutPayingCost(from.key)

    /**
     * Cast any number of the cards in [from] without paying their mana costs; [storeCastTo], when
     * set, collects every card actually cast (use it through `runStoringCollection`).
     */
    fun CastAnyNumberFromCollectionWithoutPayingCost(from: CollectionSlot, storeCastTo: String? = null): Effect =
        CastAnyNumberFromCollectionWithoutPayingCost(from.key, storeCastTo)

    /** Play lands and cast spells from among the cards in [from] without paying their mana costs. */
    fun PlayAnyNumberFromCollectionWithoutPayingCost(from: CollectionSlot): Effect =
        PlayAnyNumberFromCollectionWithoutPayingCost(from.key)

    /** Cast up to [maxCasts] of the cards in [from] without paying their mana costs. */
    fun CastUpToNFromCollectionWithoutPayingCost(
        from: CollectionSlot,
        maxCasts: Int,
        maxTotalManaValue: Int? = null,
        insteadOfGraveyard: AfterResolveDestination? = null,
    ): Effect = CastUpToNFromCollectionWithoutPayingCost(from.key, maxCasts, maxTotalManaValue, insteadOfGraveyard)

    /** [CastWithTotalManaValueFromCollectionWithoutPayingCost] with a limit worked out as this resolves ("X or less"). */
    fun CastWithTotalManaValueFromCollectionWithoutPayingCost(from: CollectionSlot, maxTotalManaValue: DynamicAmount): Effect =
        CastAnyNumberFromCollectionWithoutPayingCostEffect(from.key, dynamicManaValueBudget = maxTotalManaValue)

    /** Cast any number of the cards in [from] with total mana value [maxTotalManaValue] or less, without paying their mana costs. */
    fun CastWithTotalManaValueFromCollectionWithoutPayingCost(from: CollectionSlot, maxTotalManaValue: Int): Effect =
        CastWithTotalManaValueFromCollectionWithoutPayingCost(from.key, maxTotalManaValue)

    /** Cast any number of the cards in [from], paying their mana costs. */
    fun CastAnyNumberFromCollection(from: CollectionSlot): Effect = CastAnyNumberFromCollection(from.key)

    /**
     * Deal [damagePerEntity] damage to [target] for each card of [collection] still in [zone] —
     * Dragonhawk's "for each of those cards that are still exiled", usually from a delayed trigger
     * (which pins the collection's entities when it is created).
     */
    fun DealDamagePerCardStillIn(
        collection: CollectionSlot,
        zone: Zone = Zone.EXILE,
        damagePerEntity: Int = 1,
        target: EffectTarget = EffectTarget.PlayerRef(Player.EachOpponent),
        damageSource: EffectTarget? = null
    ): Effect = com.wingedsheep.sdk.scripting.effects.DealDamagePerEntityInZoneEffect(
        collectionName = collection.key,
        zone = zone,
        damagePerEntity = damagePerEntity,
        target = target,
        damageSource = damageSource
    )

    /** Record the card in [from] as this source's chosen linked-exile card. */
    fun RecordChosenLinkedExile(from: CollectionSlot): Effect = RecordChosenLinkedExile(from.key)

    /**
     * Move [target] to [destination] zone — the foundational single-target zone-change effect.
     *
     * Prefer the named shortcuts ([Destroy], [Exile], [ReturnToHand], [PutOnTopOfLibrary],
     * [ShuffleIntoLibrary], [PutOntoBattlefield], …) when one fits; reach for `Move` for the
     * less-common shapes (custom placement, `fromZone` gating, face-down entry, linked exile,
     * `positionFromTop`, controller override). `addCounterType` + `addCounterIf` spell "it enters
     * with a counter on it" and its conditional form "if a creature enters this way, it enters with
     * an additional +1/+1 counter" (the filter is read off projected state as the card lands);
     * [entryCounters] lists several such counters, each with its own condition — "an additional
     * +1/+1 counter if it's a creature and an additional loyalty counter if it's a planeswalker"
     * (Semester's End). [entersWith] is what the card already is as it enters the battlefield — "That
     * creature is a Hero in addition to its other types" (Thunderbolts Conspiracy, CR 611.2e).
     */
    fun Move(
        target: EffectTarget,
        destination: Zone,
        placement: ZonePlacement = ZonePlacement.Default,
        byDestruction: Boolean = false,
        controllerOverride: EffectTarget? = null,
        fromZone: Zone? = null,
        faceDown: FaceDownMode? = null,
        linkToSource: Boolean = false,
        positionFromTop: Int? = null,
        addCounterType: CounterType? = null,
        addCounterIf: GameObjectFilter? = null,
        entryCounters: List<EntryCounter> = emptyList(),
        attackDefender: com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender =
            com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender.JOIN_SOURCE,
        entersWith: com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics? = null
    ): Effect {
        require(addCounterIf == null || addCounterType != null) { "addCounterIf needs an addCounterType" }
        return MoveToZoneEffect(
            target = target,
            destination = destination,
            placement = placement,
            byDestruction = byDestruction,
            controllerOverride = controllerOverride,
            fromZone = fromZone,
            faceDown = faceDown,
            linkToSource = linkToSource,
            positionFromTop = positionFromTop?.let(DynamicAmount::Fixed),
            entryCounters = listOfNotNull(addCounterType?.let { EntryCounter(it, addCounterIf) }) + entryCounters,
            attackDefender = attackDefender,
            entersWith = entersWith
        )
    }

    /**
     * Apply [effect] to every entity matching [filter] (Rule: "each", "all"). Within the inner
     * effect, [EffectTarget.IterationEntity] names the entity being visited; [EffectTarget.Self]
     * stays the source.
     *
     * The group is snapshotted before any iteration applies.
     *
     * @param noRegenerate affected entities cannot be regenerated.
     */
    fun ForEachInGroup(
        filter: GroupFilter,
        effect: Effect,
        noRegenerate: Boolean = false
    ): Effect = ForEachInGroupEffect(filter, effect, noRegenerate)

    /**
     * Build the body once with a handle to the current permanent. The engine snapshots the group
     * at resolution and binds that handle for each member. [EffectTarget.Self] remains the source.
     * Nested group bodies share [EffectTarget.IterationEntity]. Even an outer parameter refers to
     * the innermost member there. Combine actions with [Effect.then] to return a single body.
     */
    inline fun ForEachInGroup(
        filter: GroupFilter,
        noRegenerate: Boolean = false,
        body: (EffectTarget.IterationEntity) -> Effect
    ): ForEachEffect = ForEachInGroupEffect(filter, body(EffectTarget.IterationEntity), noRegenerate)

    /**
     * Run [effects] in sequence once for each player matching [players] (Rule: "each player …",
     * "each opponent …"). Each iteration rebinds the resolution context's controller to the
     * current player, so `Player.You` inside [effects] resolves to the player being processed and
     * a fresh pipeline (stored collections) is used. Use this for per-player effects whose amount
     * or target is measured relative to *that* player — e.g. "each opponent loses 1 life for each
     * creature card in that player's graveyard" (One Ring to Rule Them All).
     */
    fun ForEachPlayer(
        players: Player,
        effects: List<Effect>
    ): Effect = ForEachPlayerEffect(players, effects)

    /**
     * Copy a card referenced by [source] into the pipeline collection [storeAs] (Rule 707.12).
     * The copy is created in the card's current zone and becomes castable; pair with
     * [CastFromCollectionWithoutPayingCost] reading the same key to "cast the copy".
     */
    fun CopyCardIntoCollection(source: EffectTarget, storeAs: String): Effect =
        CopyCardIntoCollectionEffect(source = source, storeAs = storeAs)

    /**
     * Copy every card in the pipeline collection [from] into the collection [storeAs] (Rule
     * 707.12) — the collection-wide "copy them". Each copy is created in its original's current
     * zone; gather/exile the originals first, then pair with [CastAnyNumberFromCollection] over
     * [storeAs] to "may cast any number of the copies" (The Tale of Tamiyo).
     */
    fun CopyCollectionIntoCollection(from: String, storeAs: String): Effect =
        CopyCollectionIntoCollectionEffect(from = from, storeAs = storeAs)

    /**
     * The [affected] permanent becomes a copy of a creature card exiled with the effect's source,
     * for as long as the source remains attached to it (Assimilation Aegis). Defaults [affected]
     * to [EffectTarget.AttachedToTriggeringPermanent] — the creature the source just attached to.
     */
    fun BecomeCopyOfLinkedExile(
        affected: EffectTarget = EffectTarget.AttachedToTriggeringPermanent,
    ): Effect = com.wingedsheep.sdk.scripting.effects.BecomeCopyOfLinkedExileEffect(affected = affected)

    /**
     * Cast the (0..1) card stored under [from] without paying its mana cost. The card must
     * already be in a zone where casting is legal (e.g. exile after a move/copy step, or the
     * hand for "you may cast … from your hand without paying its mana cost"). When [storeCastTo]
     * is set, the cast card's id is published to that pipeline collection on a successful cast,
     * so an enclosing [IfYouDo] with [SuccessCriterion.CollectionNonEmpty] can gate the
     * "if you don't, …" branch (Kellan, the Kid).
     */
    fun CastFromCollectionWithoutPayingCost(
        from: String,
        storeCastTo: String? = null,
        insteadOfGraveyard: AfterResolveDestination? = null,
        caster: com.wingedsheep.sdk.scripting.effects.Chooser =
            com.wingedsheep.sdk.scripting.effects.Chooser.Controller,
        redirectSpellTypes: Set<com.wingedsheep.sdk.core.CardType> = emptySet(),
    ): Effect = CastFromCollectionWithoutPayingCostEffect(
        from = from,
        storeCastTo = storeCastTo,
        insteadOfGraveyard = insteadOfGraveyard,
        caster = caster,
        redirectSpellTypes = redirectSpellTypes,
    )

    /** Each activated mana ability must contribute at least one unit to the nested instruction's payments. */
    fun WithManaSpendingObligations(effect: Effect, player: EffectTarget = EffectTarget.Controller): Effect =
        com.wingedsheep.sdk.scripting.effects.WithManaSpendingObligationsEffect(effect, player)

    /** Source filters are evaluated from the affected player's perspective, at activation time. */
    fun WithManaAbilitySources(
        effect: Effect,
        sources: GameObjectFilter,
        player: EffectTarget = EffectTarget.Controller,
    ): Effect = com.wingedsheep.sdk.scripting.effects.WithManaAbilitySourcesEffect(effect, sources, player)

    /** Instruct [player] to play the first gathered card if able, paying its costs. */
    fun ForcePlay(from: String, player: EffectTarget = EffectTarget.Controller, storePlayedTo: String? = null): Effect =
        com.wingedsheep.sdk.scripting.effects.ForcePlayEffect(from, player, storePlayedTo)

    /** Instruct [player] to play the first gathered card if able, paying its costs. */
    fun ForcePlay(from: CollectionSlot, player: EffectTarget = EffectTarget.Controller, storePlayedTo: CollectionSlot? = null): Effect =
        ForcePlay(from.key, player, storePlayedTo?.key)

    /**
     * Play the (0..1) card stored under [from] immediately during resolution without paying its
     * mana cost. Unlike [CastFromCollectionWithoutPayingCost], this also supports lands; playing
     * one consumes a land play and is impossible when none remain.
     */
    fun PlayFromCollectionWithoutPayingCost(from: String): Effect =
        PlayFromCollectionWithoutPayingCostEffect(from = from)

    /**
     * Cast the (0..1) card stored under [from], **paying its normal mana cost** (the "you may
     * cast it" wording without "without paying its mana cost" — Kaervek, the Punisher). The card
     * must already be in a zone where casting is legal (e.g. exile after a copy step). When
     * [storeCastTo] is set, the cast card's id is published to that pipeline collection on a
     * successful cast, so an enclosing [Effects.IfYouDo] with
     * [com.wingedsheep.sdk.scripting.effects.SuccessCriterion.CollectionNonEmpty] can gate a
     * follow-up ("If you do, …").
     */
    fun CastFromCollection(
        from: String,
        storeCastTo: String? = null,
        insteadOfGraveyard: AfterResolveDestination? = null,
        caster: com.wingedsheep.sdk.scripting.effects.Chooser =
            com.wingedsheep.sdk.scripting.effects.Chooser.Controller,
        additionalManaCost: String? = null,
        costReduction: Int = 0,
        withAnyManaType: Boolean = false,
    ): Effect = CastFromCollectionWithoutPayingCostEffect(
        from = from,
        payManaCost = true,
        storeCastTo = storeCastTo,
        insteadOfGraveyard = insteadOfGraveyard,
        caster = caster,
        additionalManaCost = additionalManaCost?.let { com.wingedsheep.sdk.core.ManaCost.parse(it) },
        costReduction = costReduction,
        withAnyManaType = withAnyManaType,
    )

    /** Time travel (CR 701.56). Take both snapshots before a counter is moved. */
    fun TimeTravel(): Effect = Pipeline(descriptionOverride = "Time travel") {
        val suspended = gather(Zone.EXILE, filter = GameObjectFilter.Any.suspended())
        val permanents = gather(GameObjectFilter.Permanent.youControl().withCounter(CounterType.TIME))
        val choose = ChooseAction(listOf(
            EffectChoice("Add a time counter", AddCounters(CounterType.TIME, 1, EffectTarget.IterationEntity)),
            EffectChoice("Remove a time counter", RemoveCounters(CounterType.TIME, 1, EffectTarget.IterationEntity)),
            EffectChoice("Leave unchanged", Nothing)
        ))
        run(ForEachInCollection(suspended, choose))
        run(ForEachInCollection(permanents, choose))
    }

    /** [Suspend] with a number of time counters worked out as this resolves. */
    fun Suspend(target: EffectTarget, timeCounters: DynamicAmount): Effect =
        CompositeEffect(listOf(
            AddDynamicCountersEffect(CounterType.TIME, timeCounters, target),
            GrantSuspendEffect(target),
        ))

    /**
     * Suspend an already-exiled [target] with [timeCounters] time counters (CR 702.62) — a
     * reusable two-step chain: put N time counters on the card, then mark it suspended. The
     * marker is what the engine keys on to synthesize the owner's-upkeep countdown that
     * removes a counter each turn and, when the last is gone, lets the owner play the card
     * for free with haste (see [com.wingedsheep.sdk.scripting.Suspend]).
     *
     * The caller is responsible for getting the card into exile first, because that step
     * differs by source zone: a spell on the stack is exiled with [CounterSpellToExile]
     * (Taigam, Master Opportunist exiles "the spell you cast"); a printed `suspend N—[cost]`
     * exiles the card from hand as its cast cost.
     */
    fun Suspend(target: EffectTarget, timeCounters: Int): Effect =
        CompositeEffect(
            listOf(
                AddCountersEffect(CounterType.TIME, timeCounters, target),
                GrantSuspendEffect(target),
            )
        )

    /**
     * Cast any number of the cards stored under [from] without paying their mana costs,
     * during this effect's resolution, with card-type timing restrictions ignored. The
     * controller is offered the cards one at a time and may stop at any point; cards left
     * uncast stay where they are. Filter the collection to the eligible set upstream.
     *
     * [storeCastTo] names a collection that ends up holding every card the loop actually cast —
     * "then each player who owns a spell you cast this way loses life equal to its mana value"
     * (Kefka, Dancing Mad). It is written (possibly empty) even when nothing is cast.
     */
    fun CastAnyNumberFromCollectionWithoutPayingCost(from: String, storeCastTo: String? = null): Effect =
        castSpellsForFree(from, storeCastTo = storeCastTo)

    /**
     * "You may **play lands and cast spells** from among [them] without paying their mana costs"
     * (Gix, Yawgmoth Praetor) — [CastAnyNumberFromCollectionWithoutPayingCost] with land plays
     * allowed. During this effect's resolution the controller is offered the cards one at a time;
     * a land is played as their land for the turn (only on their own turn with a land play left),
     * a spell is cast for free. Cards left unplayed stay where they are.
     */
    fun PlayAnyNumberFromCollectionWithoutPayingCost(from: String): Effect =
        CastAnyNumberFromCollectionWithoutPayingCostEffect(from = from, playLands = true)

    /**
     * Cast **up to [maxCasts]** of the cards stored under [from] without paying their mana costs,
     * during this effect's resolution — the capped form of
     * [CastAnyNumberFromCollectionWithoutPayingCost] ("you may cast up to two spells from among
     * the exiled cards without paying their mana costs", Doom Reigns Supreme). The cap is a
     * ceiling only: the controller may stop earlier, and cards left uncast stay where they are.
     *
     * [maxTotalManaValue] adds the "with total mana value N or less" budget on top of the count,
     * and [insteadOfGraveyard] the "if those spells would be put into your graveyard, exile them
     * instead" rider — Invoke Calamity: "cast up to two instant and/or sorcery spells with total
     * mana value 6 or less from your graveyard and/or hand without paying their mana costs".
     */
    fun CastUpToNFromCollectionWithoutPayingCost(
        from: String,
        maxCasts: Int,
        maxTotalManaValue: Int? = null,
        insteadOfGraveyard: AfterResolveDestination? = null,
    ): Effect = castSpellsForFree(from, maxCasts, maxTotalManaValue, insteadOfGraveyard)

    internal fun castSpellsForFree(
        from: String,
        maxCasts: Int? = null,
        maxTotalManaValue: Int? = null,
        insteadOfGraveyard: AfterResolveDestination? = null,
        storeCastTo: String? = null,
        fromLibrary: Boolean = false,
    ): Effect {
        require(maxCasts == null || maxCasts > 0) {
            "maxCasts must be positive (was $maxCasts)"
        }
        require(maxTotalManaValue == null || maxTotalManaValue >= 0) {
            "maxTotalManaValue must not be negative (was $maxTotalManaValue)"
        }
        return CastAnyNumberFromCollectionWithoutPayingCostEffect(
            from = from,
            maxCasts = maxCasts,
            maxTotalManaValue = maxTotalManaValue,
            storeCastTo = storeCastTo,
            insteadOfGraveyard = insteadOfGraveyard,
            fromLibrary = fromLibrary,
        )
    }

    /**
     * Cast any number of the cards stored under [from] **with total mana value [maxTotalManaValue]
     * or less** without paying their mana costs, during this effect's resolution — "you may cast
     * any number of spells with total mana value 6 or less from among the copies without paying
     * their mana costs" (Uldaros Theorix). Each cast spends its mana value from the budget; only
     * cards that still fit are offered, and the controller may stop at any point.
     */
    fun CastWithTotalManaValueFromCollectionWithoutPayingCost(from: String, maxTotalManaValue: Int): Effect =
        castSpellsForFree(from, maxTotalManaValue = maxTotalManaValue)

    /**
     * Cast any number of the cards stored under [from], **paying each one's normal mana cost**,
     * during this effect's resolution (the "you may cast any number of [them]" wording without
     * "without paying their mana costs" — The Tale of Tamiyo IV). The controller is offered the
     * cards one at a time and may stop at any point; an {X} card prompts for X. Cards left uncast
     * stay where they are (copies are then swept by the Rule 707.10a state-based action).
     */
    fun CastAnyNumberFromCollection(from: String): Effect =
        CastAnyNumberFromCollectionWithoutPayingCostEffect(from = from, payManaCost = true)

    /**
     * Repeat a body effect in a do-while loop controlled by a repeat condition.
     */
    fun RepeatWhile(body: Effect, repeatCondition: RepeatCondition): Effect =
        RepeatWhileEffect(body, repeatCondition)

    /**
     * Present a player with labeled options and execute the chosen effect.
     *
     * Infeasible options (per [FeasibilityCheck]) are filtered out at execution time.
     * If only one option remains, it is auto-selected. If zero remain, nothing happens.
     * [prompt] words the question when "Choose one for <this card>" says too little.
     */
    fun ChooseAction(
        choices: List<EffectChoice>,
        player: EffectTarget = EffectTarget.Controller,
        prompt: String? = null,
    ): Effect = ChooseActionEffect(choices, player, prompt = prompt)

    /** Face a villainous choice (CR 701.55). Unlike an ordinary choice, it can be repeated by The Valeyard. */
    fun VillainousChoice(
        choices: List<EffectChoice>,
        player: EffectTarget = EffectTarget.Controller
    ): Effect = ChooseActionEffect(choices, player, villainous = true)

    // =========================================================================
    // Stack Effects (counter, copy, retarget)
    // =========================================================================

    /**
     * Counter target spell.
     *
     * [storeCounteredAs] records the spell into that pipeline collection only if it is actually
     * countered — "you may copy the spell countered this way" (Psychic Rebuttal):
     * `runStoringCollection { Effects.CounterSpell(storeCounteredAs = it) }`, then gate on
     * `Conditions.CollectionContainsMatch(slot)` and name the spell as `slot.asTarget`.
     */
    fun CounterSpell(storeCounteredAs: String? = null): Effect =
        CounterEffect(storeCounteredAs = storeCounteredAs)

    /**
     * Counter target spell. If countered, exile it instead of putting it into
     * its owner's graveyard. Optionally grants free cast from exile.
     * Used by Kheru Spellsnatcher, Spelljack. [storeCounteredAs] records the spell countered this
     * way, as in [CounterSpell] (Delay suspends it).
     */
    fun CounterSpellToExile(grantFreeCast: Boolean = false, storeCounteredAs: String? = null): Effect =
        CounterEffect(counterDestination = CounterDestination.Exile(grantFreeCast), storeCounteredAs = storeCounteredAs)

    /** Put the countered permanent card onto the battlefield under your control (Desertion). */
    fun CounterSpellToBattlefield(): Effect =
        CounterEffect(counterDestination = CounterDestination.Battlefield)

    /**
     * Counter target spell. If countered, put it into its owner's hand instead of their
     * graveyard — Remand.
     *
     * Still a counter in every way that matters: an uncounterable spell is untouched (neither
     * countered nor returned), "whenever a spell is countered" triggers fire, and a flashback
     * card's own exile replacement still wins. Prefer [ReturnSpellToOwnersHand] only for cards
     * that literally return a spell without countering it.
     */
    fun CounterSpellToHand(): Effect =
        CounterEffect(counterDestination = CounterDestination.Hand)

    /**
     * Counter target spell. If countered, put it into its owner's library instead of their
     * graveyard — at the one position given (Memory Lapse: `Top`), or at the counter's
     * controller's choice among several (Hinder: `Top, Bottom`).
     *
     * A real counter, like [CounterSpellToHand]. Prefer [PutOnTopOrBottomOfLibrary] only for
     * cards that move a spell into its library without countering it (Swat Away).
     */
    fun CounterSpellToLibrary(vararg positions: LibraryChoicePosition): Effect =
        CounterEffect(counterDestination = CounterDestination.Library(positions.toList()))

    /**
     * Counter the spell that triggered this ability (non-targeted).
     * "Counter that spell."
     */
    fun CounterTriggeringSpell(counterDestination: CounterDestination = CounterDestination.Graveyard): Effect =
        CounterEffect(targetSource = CounterTargetSource.TriggeringEntity, counterDestination = counterDestination)

    /**
     * Exile target spell (CR 718, "exile target spell" — Aven Interrupter). Not a counter: it
     * exiles even can't-be-countered spells and fires no "spell was countered" trigger, but the
     * spell still fails to resolve. Pass [makePlotted] = true for "it becomes plotted" (the
     * card's owner may cast it for free on a later turn), or [fixedAlternativeManaCost] for the
     * **Airbend** stack branch ("its owner may cast it for {2} rather than its mana cost" — Aang,
     * Swift Savior). Pair with `target(TargetFilter.SpellOnStack)`.
     *
     * [linkToSource] = true records the exiled card in the source's linked-exile pile so a later
     * ability of the same source can refer to "the exiled card" — Spell Queller's leaves-the-
     * battlefield trigger gathers `CardSource.FromLinkedExile()` and hands the card's owner a free
     * cast. It grants no permission by itself.
     */
    fun ExileTargetSpell(
        makePlotted: Boolean = false,
        fixedAlternativeManaCost: ManaCost? = null,
        linkToSource: Boolean = false,
        delayCounters: DynamicAmount? = null
    ): Effect =
        ExileTargetSpellEffect(
            makePlotted = makePlotted,
            fixedAlternativeManaCost = fixedAlternativeManaCost,
            linkToSource = linkToSource,
            delayCounters = delayCounters
        )

    /**
     * Exile the spell that fired this trigger — "whenever a player casts an instant or sorcery
     * card, exile it" (Eye of the Storm). Not a counter, like [ExileTargetSpell]: the spell still
     * fails to resolve because it left the stack, but nothing is targeted and no "countered"
     * trigger fires. [linkToSource] = true records the card in the source's linked-exile pile
     * (`CardSource.FromLinkedExile()`). A no-op when the spell already left the stack.
     */
    fun ExileTriggeringSpell(linkToSource: Boolean = false): Effect =
        ExileTargetSpellEffect(
            linkToSource = linkToSource,
            spell = com.wingedsheep.sdk.scripting.effects.CounterTargetSource.TriggeringEntity
        )

    /**
     * Counter target spell unless its controller pays a mana cost.
     * "Counter target spell unless its controller pays {cost}."
     *
     * [onPaid] is an optional rider that runs **only if** the spell's controller pays
     * — the "If they do, …" clause on cards like Divert Disaster (controller of the
     * counter, not of the countered spell, becomes the rider's `controllerId`).
     *
     * [target] widens what may be countered: `CounterTarget.SpellOrAbility` reads "Counter target
     * spell or ability unless its controller pays {3}" (Mirrorshell Crab) — the payer is then the
     * caster of the spell or the controller of the activated/triggered ability.
     *
     * [targetSource] = `CounterTargetSource.TriggeringEntity` counters the spell that fired a cast
     * trigger instead of a chosen target — Nether Void's "Whenever a player casts a spell, counter it
     * unless that player pays {3}". The payer is still the spell's controller; a spell that already
     * left the stack is a no-op.
     */
    fun CounterUnlessPays(
        cost: String,
        onPaid: Effect? = null,
        target: CounterTarget = CounterTarget.Spell,
        targetSource: CounterTargetSource = CounterTargetSource.Chosen
    ): Effect =
        CounterEffect(
            target = target,
            targetSource = targetSource,
            condition = CounterCondition.UnlessPaysMana(ManaCost.parse(cost), onPaid)
        )

    /**
     * Counter target spell unless its controller pays a dynamic generic mana cost.
     * "Counter target spell unless its controller pays {2} for each Wizard on the battlefield."
     *
     * [onPaid] mirrors [CounterUnlessPays]'s rider, and [targetSource] its triggering-spell form —
     * In the Eye of Chaos's "counter it unless that player pays {X}, where X is its mana value"
     * (amount read off `EffectTarget.TriggeringEntity`).
     */
    fun CounterUnlessDynamicPays(
        amount: DynamicAmount,
        exileOnCounter: Boolean = false,
        onPaid: Effect? = null,
        targetSource: CounterTargetSource = CounterTargetSource.Chosen
    ): Effect =
        CounterEffect(
            targetSource = targetSource,
            condition = CounterCondition.UnlessPaysDynamic(amount, onPaid),
            counterDestination = if (exileOnCounter) CounterDestination.Exile() else CounterDestination.Graveyard
        )

    /**
     * Counter target activated or triggered ability.
     * "Counter target activated or triggered ability."
     */
    fun CounterAbility(): Effect =
        CounterEffect(target = CounterTarget.Ability)

    /**
     * Counter the activated or triggered ability that triggered this ability (non-targeted).
     * "Counter that ability." — Imprison, over `Triggers.attached.hasAbilityActivated(...)`, whose
     * triggering entity is the ability on the stack. Does nothing if it has already left the stack.
     */
    fun CounterTriggeringAbility(): Effect =
        CounterEffect(target = CounterTarget.Ability, targetSource = CounterTargetSource.TriggeringEntity)

    /**
     * Counter the spell or ability that made a becomes-the-target trigger fire — "whenever this
     * creature becomes the target of a spell or ability for the first time each turn, counter that
     * spell or ability" (Glyph Keeper: `Triggers.self.becomesTarget(firstTimeEachTurn = true)`).
     * Untargeted; a no-op when that spell or ability already left the stack.
     */
    fun CounterTargetingSource(): Effect =
        CounterEffect(target = CounterTarget.SpellOrAbility, targetSource = CounterTargetSource.TargetingSource)

    /**
     * Counter the spell or ability that made this trigger fire unless its controller pays [cost] —
     * "counter that spell or ability unless its controller pays {1}" on a becomes-the-target trigger
     * (Valkmira, Protector's Shield: `Triggers.another(Permanent.youControl())
     * .becomesTarget(byOpponent = true, players = Player.You)`). The printed form of the ward
     * keyword's own trigger (CR 702.21a), so it charges any [WardCost] shape the same way; a spell or
     * ability that already left the stack is left alone.
     */
    fun CounterTargetingSourceUnlessPays(cost: com.wingedsheep.sdk.scripting.effects.WardCost): Effect =
        com.wingedsheep.sdk.scripting.effects.WardCounterEffect(cost)

    /**
     * Open life-bidding auction between you and another participant.
     * "You and [participant] bid life. You start the bidding with a bid of 1. In turn order,
     * each player may top the high bid. The bidding ends if the high bid stands. The high
     * bidder loses life equal to the high bid. If you win the bidding, [onWin]." [onWin] runs
     * only if you win, with the original targets in context. For Mages' Contest, bid against
     * the targeted spell's controller and counter it — pair with a `TargetSpell` requirement:
     * `Effects.OpenLifeBid(Effects.CounterSpell(), Player.ControllerOf("target spell"))`.
     */
    fun OpenLifeBid(
        onWin: Effect,
        participant: Player = Player.AnOpponent,
        openingBid: Int? = 1,
        anyWinner: Boolean = false
    ): Effect = OpenLifeBidEffect(onWin, participant, openingBid, anyWinner)

    /**
     * Counter target spell or activated/triggered ability. Used by cards like
     * Teferi's Response that can target either a spell or an ability on the stack.
     */
    fun CounterSpellOrAbility(filter: com.wingedsheep.sdk.scripting.filters.unified.TargetFilter? = null): Effect =
        CounterEffect(target = CounterTarget.SpellOrAbility, filter = filter)

    /**
     * Return target spell to its owner's hand.
     *
     * Distinct from a counter — "this spell can't be countered" does not
     * prevent the bounce. Used by cards like Hullbreaker Horror.
     */
    fun ReturnSpellToOwnersHand(): Effect = ReturnSpellToOwnersHandEffect

    /**
     * Return a single target — a spell on the stack **or** a permanent on the battlefield —
     * to its owner's hand. The executor dispatches on what the resolved target actually is.
     *
     * Pair with `TargetSpellOrPermanent` for cards like Press the Enemy whose one target
     * ("spell or nonland permanent") must go to hand regardless of which it is. Like
     * [ReturnSpellToOwnersHand], bouncing a spell this way is not a counter.
     */
    fun ReturnSpellOrPermanentToOwnersHand(target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.ReturnSpellOrPermanentToOwnersHandEffect(target)

    /**
     * Counter all spells and abilities your opponents control on the stack.
     * "Counter all spells your opponents control and all abilities your opponents control."
     *
     * If [storeCountAs] is set, the countered entity IDs are stored in the pipeline
     * under that name. A subsequent effect can reference the count via
     * `DynamicAmount.VariableReference("${storeCountAs}_count")`.
     *
     * Used by Glen Elendra's Answer for its Faerie-token-per-countered-object rider.
     */
    fun CounterAllOpponentStackObjects(
        spells: Boolean = true,
        abilities: Boolean = true,
        storeCountAs: String? = null
    ): Effect = CounterAllOnStackEffect(
        spells = spells,
        abilities = abilities,
        opponentsOnly = true,
        storeCountAs = storeCountAs
    )

    /** Exile all spells on the stack in scope without countering them. */
    fun ExileSpellsOnStack(
        opponentsOnly: Boolean = false,
        excludeSource: Boolean = true,
    ): Effect = com.wingedsheep.sdk.scripting.effects.ExileSpellsOnStackEffect(
        opponentsOnly = opponentsOnly,
        excludeSource = excludeSource,
    )

    /**
     * Counter all selected stack-object kinds, optionally regardless of controller, narrowed by
     * [filter] when given — "counter all spells with those names" (Grimoire Thief) is
     * `CounterAllStackObjects(abilities = false, filter = TargetFilter.SpellOnStack.sharingNameWithLinkedExile())`.
     * [storeCountAs] records the objects actually countered, as on [CounterAllOpponentStackObjects].
     */
    fun CounterAllStackObjects(
        spells: Boolean = true,
        abilities: Boolean = true,
        opponentsOnly: Boolean = false,
        filter: TargetFilter? = null,
        storeCountAs: String? = null,
    ): Effect = CounterAllOnStackEffect(
        spells = spells,
        abilities = abilities,
        opponentsOnly = opponentsOnly,
        storeCountAs = storeCountAs,
        filter = filter,
    )

    /**
     * Change the target of a spell to another creature.
     */
    fun ChangeSpellTarget(targetMustBeSource: Boolean = false): Effect =
        ChangeSpellTargetEffect(targetMustBeSource)

    /**
     * Change the target of target spell or ability with a single target. Pass [to] for "… to this
     * creature" (Hydroelectric Specimen): the target becomes that object if it's a legal target,
     * with no choice of new target. With [to], a spell or ability with several targets has one of
     * them changed — the controller picks which (Spellskite's "change a target"). Pass
     * [changes] = `ChangedTargets.ALL` beside a `targetsOnly(…)` filter, so a spell that names its
     * one object several times has every target changed (Muck Drubb, Torchling). [newTargetFilter]
     * is "the new target must be a creature" (Silver Wyvern): a permanent on the battlefield matching it.
     */
    fun ChangeTarget(
        newTargetMustBePlayer: Boolean = false,
        onlyIfCurrentTargetIsController: Boolean = false,
        to: EffectTarget? = null,
        spell: EffectTarget = EffectTarget.ContextTarget(0),
        changes: ChangedTargets = ChangedTargets.ONE,
        newTargetFilter: GameObjectFilter? = null,
    ): Effect = ChangeTargetEffect(newTargetMustBePlayer, onlyIfCurrentTargetIsController, to, spell, changes, newTargetFilter)

    /**
     * If the triggering spell or ability has a single target, reselect it at random (Grip of Chaos).
     */
    fun ReselectTargetRandomly(): Effect =
        ReselectTargetRandomlyEffect()

    /**
     * Reselect each target of [spell] at random. The new targets can't be [excluding] or a permanent
     * that player controls (Chef's Kiss).
     */
    fun ReselectTargetsRandomly(spell: EffectTarget, excluding: Player? = null): Effect =
        ReselectTargetRandomlyEffect(spell, everyTarget = true, excluding = excluding)

    /**
     * The player named by [chooser] may change the target or targets of [spell]. The non-random,
     * player-chosen counterpart of [ReselectTargetRandomly]; leave [spell] at its default to
     * retarget the triggering spell/ability (resolve from a trigger on it, e.g. a "whenever a
     * player chooses targets" trigger), or pass an [EffectTarget.ContextTarget] for a spell this
     * effect's own card targeted (Wild Ricochet).
     */
    fun ChangeTriggeringObjectTargets(
        chooser: com.wingedsheep.sdk.scripting.effects.RetargetChooser =
            com.wingedsheep.sdk.scripting.effects.RetargetChooser.Controller,
        spell: EffectTarget = EffectTarget.TriggeringEntity,
        allOrNone: Boolean = false
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.ChangeTriggeringObjectTargetsEffect(chooser, spell, allOrNone)

    /**
     * The owner of the single card in [chooserOwnerOf] may change the targets of [spell]
     * ([com.wingedsheep.sdk.scripting.effects.RetargetChooser.OwnerOfStored]) — Psychic Battle.
     */
    fun ChangeTriggeringObjectTargets(
        chooserOwnerOf: CollectionSlot,
        spell: EffectTarget = EffectTarget.TriggeringEntity
    ): Effect = ChangeTriggeringObjectTargets(
        com.wingedsheep.sdk.scripting.effects.RetargetChooser.OwnerOfStored(chooserOwnerOf.key),
        spell
    )

    /** Set the X of a spell or activated ability without changing its payment. */
    fun SetSpellX(value: Int, target: EffectTarget = EffectTarget.TriggeringEntity): Effect =
        com.wingedsheep.sdk.scripting.effects.ChangeSpellXEffect(target, setTo = value)

    /** Double the X of a spell on the stack. This does not change how much was paid. */
    fun DoubleSpellX(target: EffectTarget = EffectTarget.TriggeringEntity): Effect =
        com.wingedsheep.sdk.scripting.effects.ChangeSpellXEffect(target)

    /**
     * Copy target instant or sorcery spell. You may choose new targets for the copy.
     *
     * If [keywordsForCopy] is non-empty, the copy will also be treated as having those
     * keywords for the duration of its time on the stack (e.g., wither, lifelink).
     *
     * [copies] makes more than one independent copy, each retargetable on its own (CR 707.10c) —
     * "copy it for each other instant and sorcery spell you've cast before it this turn"
     * (Thousand-Year Storm). A count of zero or less makes no copies.
     *
     * `mayChooseNewTargets = false` is the bare "copy that spell" with no retarget clause — each
     * copy keeps the original's targets and modes (CR 707.10), no decision (Reflections of Littjara).
     * Only then can [storeCopiesAs] name the copies for a later step; a pipeline spells it `copySpell(…)`.
     */
    fun CopyTargetSpell(
        target: EffectTarget,
        keywordsForCopy: List<com.wingedsheep.sdk.core.Keyword> = emptyList(),
        removeLegendary: Boolean = false,
        addedTokenKeywords: Set<com.wingedsheep.sdk.core.Keyword> = emptySet(),
        sacrificeTokenAtStep: com.wingedsheep.sdk.core.Step? = null,
        sacrificeTokenOnlyOnControllersTurn: Boolean = false,
        copies: DynamicAmount = DynamicAmount.Fixed(1),
        exceptions: com.wingedsheep.sdk.scripting.effects.CopyExceptions = com.wingedsheep.sdk.scripting.effects.CopyExceptions.None,
        mayChooseNewTargets: Boolean = true,
        copier: com.wingedsheep.sdk.scripting.references.Player = com.wingedsheep.sdk.scripting.references.Player.You,
        storeCopiesAs: String? = null
    ): Effect =
        CopyTargetSpellEffect(
            target,
            keywordsForCopy.map { it.name },
            removeLegendary,
            addedTokenKeywords,
            sacrificeTokenAtStep,
            sacrificeTokenOnlyOnControllersTurn,
            copies,
            exceptions,
            mayChooseNewTargets = mayChooseNewTargets,
            copier = copier,
            storeCopiesAs = storeCopiesAs
        )

    /**
     * Copy each spell targeted by this effect — one copy per targeted spell, with
     * optional retargeting per copy (CR 707.10). Models "Copy any number of target
     * instant and/or sorcery spells. You may choose new targets for the copies."
     */
    fun CopyEachTargetSpell(
        keywordsForCopy: List<com.wingedsheep.sdk.core.Keyword> = emptyList(),
        removeLegendary: Boolean = false
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.CopyEachTargetSpellEffect(
            keywordsForCopy.map { it.name }, removeLegendary
        )

    /** Store the [candidates] that [target] could target but doesn't under [storeAs], without copying anything. */
    fun GatherOtherPossibleTargets(
        candidates: GameObjectFilter, storeAs: String,
        target: EffectTarget = EffectTarget.TriggeringEntity,
    ): Effect = com.wingedsheep.sdk.scripting.effects.CopyForOtherPossibleTargetsEffect(
        target = target, candidates = candidates, storeCandidatesAs = storeAs,
    )

    /** Write to an existing runStoringCollection slot from a choice branch. */
    fun GatherInto(source: CardSource, storeAs: String): Effect =
        com.wingedsheep.sdk.scripting.effects.GatherCardsEffect(source, storeAs)

    /** Record the player accepting an optional action in an existing collection slot. */
    fun StorePlayerIn(storeAs: String, player: Player = Player.You): Effect =
        com.wingedsheep.sdk.scripting.effects.StorePlayerEffect(storeAs, player)

    /**
     * Copy [target] — a spell or an ability on the stack — once for each **other** object matching
     * [candidates] that it could target, giving each copy a distinct one of those objects as its
     * target (CR 707.10d). No retarget decision is made — the copies and their targets both fall out
     * of the board — but the copier orders two or more copies as they go on the stack.
     *
     * Models the Zada family: "copy it for each other creature you control that the spell could
     * target" (Zada, Hedron Grinder), "copy that ability for each other creature you control that
     * ability could target" (Agrus Kos, Eternal Soldier — `target = TargetingSource`), and "that
     * player copies that spell for each other creature they control that the spell could target"
     * (Mirrorwing Dragon — `copier = Player.TriggeringPlayer`). [copier] controls the copies and is
     * the player [candidates] is read relative to. [targetingPlayer] can give the original spell's
     * controller the targeting check even though someone else controls every copy.
     *
     * Contrast [CopyTargetSpell] with `copies`, which is the 707.10c "you may choose new targets"
     * shape and pauses for a decision per copy.
     */
    fun CopyForEachOtherPossibleTarget(
        candidates: GameObjectFilter,
        target: EffectTarget = EffectTarget.TriggeringEntity,
        copier: Player = Player.You,
        includePlayers: Boolean = false,
        among: CollectionSlot? = null,
        targetingPlayer: Player? = null,
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.CopyForOtherPossibleTargetsEffect(
            target = target,
            candidates = candidates,
            copier = copier,
            includePlayers = includePlayers,
            collection = among?.key,
            targetingPlayer = targetingPlayer,
        )

    /**
     * Choose one **other** object matching [candidates] that [target] could target, then copy
     * [target] once with the chosen object filling every target slot (the CR 707.10d legality
     * rules of [CopyForEachOtherPossibleTarget], one copy instead of one per object). The copier is
     * prompted only when more than one object qualifies; none qualifying makes no copy.
     *
     * Models Beamsplitter Mage: "if you control one or more other creatures that spell could
     * target, choose one of those creatures. Copy that spell. The copy targets the chosen
     * creature."
     */
    fun CopyForChosenOtherPossibleTarget(
        candidates: GameObjectFilter,
        target: EffectTarget = EffectTarget.TriggeringEntity,
        copier: Player = Player.You,
        differentController: Boolean = false,
        includePlayers: Boolean = false,
        otherDefender: EffectTarget? = null,
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.CopyForOtherPossibleTargetsEffect(
            target = target,
            differentController = differentController,
            includePlayers = includePlayers,
            otherDefender = otherDefender,
            candidates = candidates,
            copier = copier,
            selection = com.wingedsheep.sdk.scripting.effects.PossibleTargetCopies.ONE_CHOSEN
        )

    /**
     * Copy [target] with a specified new target taken from the pipeline collection [among] (CR
     * 707.10e): the copy's every target slot is that object, no copy is made when it isn't a legal
     * target for each instance of "target", and when the collection holds several legal objects the
     * copier chooses one. Pair it after the step that fills [among].
     *
     * Models Frontline Heroism: "create a 1/1 red Soldier creature token with haste, then copy that
     * spell. The copy targets that token." — `CreateToken(...) then CopyTargetingOneOf(CollectionSlot.CreatedTokens)`.
     */
    fun CopyTargetingOneOf(
        among: CollectionSlot,
        target: EffectTarget = EffectTarget.TriggeringEntity,
        copier: Player = Player.You
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.CopyForOtherPossibleTargetsEffect(
            target = target,
            candidates = GameObjectFilter.Any,
            copier = copier,
            selection = com.wingedsheep.sdk.scripting.effects.PossibleTargetCopies.ONE_CHOSEN,
            collection = among.key
        )

    /**
     * Grant a keyword to a spell or ability on the stack (e.g., wither, lifelink).
     * Lasts while the spell remains on the stack. Used for "that spell gains X"
     * effects on triggered abilities like Spinerock Tyrant.
     *
     * A permanent spell's grant carries onto the permanent it becomes (CR 400.7a) for [duration]:
     * "whenever you cast an Elf spell, it gains haste until end of turn" (Tyvar Kell's emblem) is
     * `duration = Duration.EndOfTurn`.
     */
    fun GrantKeywordToSpell(
        keyword: com.wingedsheep.sdk.core.Keyword,
        target: EffectTarget = EffectTarget.TriggeringEntity,
        duration: com.wingedsheep.sdk.scripting.Duration = com.wingedsheep.sdk.scripting.Duration.Permanent
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.GrantKeywordToSpellEffect(keyword.name, target, duration)

    /**
     * Copy target triggered ability. You may choose new targets for the copy.
     */
    fun CopyTargetTriggeredAbility(target: EffectTarget): Effect =
        CopyTargetTriggeredAbilityEffect(target)

    /**
     * Copy target spell **or** ability. You may choose new targets for the copy. Dispatches at
     * resolution on the chosen object: an instant/sorcery spell copies via the spell-copy path, an
     * activated/triggered ability copies its ability-on-stack component. Pair with a target that
     * permits both (e.g. [com.wingedsheep.sdk.dsl.Targets.InstantSorcerySpellOrAbility]) — the
     * "copy target instant/sorcery spell, activated ability, or triggered ability" clause
     * (Return the Favor).
     *
     * [copies] copies of the chosen object are created; it defaults to a single copy. Pass a
     * [DynamicAmount] (e.g. [DynamicAmount.XValue]) to copy an ability multiple times — "Copy target
     * activated or triggered ability you control X times" (Gogo, Master of Mimicry). New targets may
     * be chosen independently for each copy.
     */
    fun CopyTargetSpellOrAbility(
        target: EffectTarget,
        copies: DynamicAmount = DynamicAmount.Fixed(1)
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.CopyTargetSpellOrAbilityEffect(target, copies)

    /**
     * When you next cast a spell matching [spellFilter] this turn, copy that spell.
     * You may choose new targets for the copies. Defaults to instant or sorcery.
     */
    fun CopyNextSpellCast(
        copies: Int = 1,
        spellFilter: GameObjectFilter = GameObjectFilter.InstantOrSorcery
    ): Effect = CopyNextSpellCastEffect(copies, spellFilter)

    /**
     * Until end of turn, whenever you cast a spell matching [spellFilter], copy it.
     * You may choose new targets for the copies. Defaults to instant or sorcery.
     */
    fun CopyEachSpellCast(
        copies: Int = 1,
        spellFilter: GameObjectFilter = GameObjectFilter.InstantOrSorcery
    ): Effect = CopyEachSpellCastEffect(copies, spellFilter)

    /**
     * "Target spell can't be countered." (Vexing Shusher.) Protects a spell already on the stack
     * for as long as that stack object stays there; see [MakeSpellUncounterableEffect].
     */
    fun MakeSpellUncounterable(
        target: EffectTarget = EffectTarget.ContextTarget(0)
    ): Effect = com.wingedsheep.sdk.scripting.effects.MakeSpellUncounterableEffect(target)

    /**
     * The next spell matching [spellFilter] you cast this turn can't be countered (one-shot).
     * Unlike [GrantSpellsCantBeCountered], which protects every matching spell for a duration,
     * this protects only the next one. Defaults to any spell. Used by Mistrise Village.
     */
    fun MakeNextSpellUncounterable(
        spellFilter: GameObjectFilter = GameObjectFilter.Any
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantNextSpellRiderEffect(
        com.wingedsheep.sdk.scripting.effects.ManaSpellRider.MakesSpellUncounterable(),
        spellFilter
    )

    /**
     * The next spell matching [spellFilter] you cast this turn enters with [count] additional
     * [counterType] counters (one-shot; Savage Summoning: "That creature enters with an additional
     * +1/+1 counter on it."). The counters are owed on the spell and placed as the permanent enters,
     * so counter-placement replacements apply then; a countered spell or a non-permanent spell gets
     * nothing, and the rider is spent either way.
     */
    fun GrantNextSpellEntryCounters(
        spellFilter: GameObjectFilter = GameObjectFilter.Creature,
        counterType: com.wingedsheep.sdk.core.CounterType = com.wingedsheep.sdk.core.CounterType.PLUS_ONE_PLUS_ONE,
        count: Int = 1,
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantNextSpellRiderEffect(
        com.wingedsheep.sdk.scripting.effects.ManaSpellRider.EntersWithCountersWhenSpent(
            GameObjectFilter.Any, counterType, DynamicAmount.Fixed(count)
        ),
        spellFilter
    )

    /**
     * The next spell matching [spellFilter] you cast (from [fromZones], `null` = anywhere) this turn
     * goes to [destination] instead of your graveyard as it resolves (one-shot, no stack). Soulfire
     * Grand Master: `GrantNextSpellResolveDestination(AfterResolveDestination.HAND, InstantOrSorcery,
     * fromZones = setOf(Zone.HAND))`.
     */
    fun GrantNextSpellResolveDestination(
        destination: AfterResolveDestination,
        spellFilter: GameObjectFilter = GameObjectFilter.InstantOrSorcery,
        fromZones: Set<Zone>? = null
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantNextSpellResolveDestinationEffect(
        destination, spellFilter, fromZones
    )

    /**
     * The next spell matching [spellFilter] you cast this turn can be cast without paying its mana
     * cost (World War Hulk I). One-shot: the next matching spell you cast consumes the rider,
     * whether or not you take the free cast — "the next" names a spell, not a discount. Unlike the
     * battlefield static [com.wingedsheep.sdk.scripting.MayCastWithoutPayingManaCost], the
     * permission lives on the game state and survives its source leaving the battlefield.
     */
    fun GrantNextSpellFreeCast(
        spellFilter: GameObjectFilter = GameObjectFilter.Any
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantAlternativeCastThisTurnEffect(spellFilter)

    fun GrantNextSpellAlternativeCost(
        cost: com.wingedsheep.sdk.scripting.AdditionalCost,
        spellFilter: GameObjectFilter = GameObjectFilter.Any,
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantAlternativeCastThisTurnEffect(spellFilter, alternativeCost = cost)

    /**
     * Until end of turn, you may cast spells matching [spellFilter] from [fromZones] without paying
     * their mana costs (Chandra, Flame's Catalyst −8: from your hand). Not consumed — every matching
     * spell cast this turn may be cast free. Like [GrantNextSpellFreeCast], the permission lives on
     * the game state, so it outlives its source; it changes no timing.
     */
    fun GrantFreeCastThisTurn(
        spellFilter: GameObjectFilter = GameObjectFilter.Any,
        fromZones: Set<com.wingedsheep.sdk.core.Zone>? = null
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantAlternativeCastThisTurnEffect(
        spellFilter,
        nextSpellOnly = false,
        fromZones = fromZones
    )

    /**
     * Grant the next [spellFilter] spell you cast this turn affinity for [forType] (Don & Raph).
     * The matched spell costs {1} less per [forType] permanent you control at cast time.
     */
    fun GrantNextSpellAffinity(
        spellFilter: GameObjectFilter = GameObjectFilter.Noncreature,
        forType: com.wingedsheep.sdk.core.CardType = com.wingedsheep.sdk.core.CardType.ARTIFACT
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantNextSpellAffinityEffect(spellFilter, forType)

    /**
     * Grant the next [spellFilter] spell you cast this turn a cost-payment [keyword] — improvise,
     * convoke or delve (Archway of Innovation: "The next spell you cast this turn has improvise.").
     * The rider is consumed by the next matching cast.
     */
    fun GrantNextSpellKeyword(
        keyword: com.wingedsheep.sdk.core.Keyword,
        spellFilter: GameObjectFilter = GameObjectFilter.Any
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantNextSpellKeywordEffect(keyword, spellFilter)

    /**
     * "For one spell this turn, you may spend mana as though it were mana of any type to pay that
     * spell's mana cost" (North Star). Spent by the first [spellFilter] spell whose payment needs it.
     */
    fun SpendAnyManaTypeForOneSpell(
        spellFilter: GameObjectFilter = GameObjectFilter.Any
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantOneSpellAnyManaTypeEffect(spellFilter)

    /**
     * "Spells you cast this turn that match [spellFilter] cost {X} less to cast, where X is
     * [amount]" (Will, Scion of Peace / Rowan, Scion of War); with
     * `duration = Duration.UntilYourNextTurn`, "until your next turn, … spells you cast cost {X}
     * less" (Ral, Leyline Prodigy).
     *
     * [amount] is locked in when this effect resolves and applies to every matching spell until
     * [duration] ends; it reduces only generic mana. Unlike [GrantNextSpellAffinity] the discount
     * is not consumed by the first matching spell. Only `EndOfTurn` and `UntilYourNextTurn` are
     * accepted.
     */
    fun ReduceSpellCosts(
        spellFilter: GameObjectFilter,
        amount: DynamicAmount,
        duration: Duration = Duration.EndOfTurn,
        player: Player = Player.You,
    ): Effect = com.wingedsheep.sdk.scripting.effects.ModifySpellCostsEffect(spellFilter, amount, duration, player)

    /**
     * "The next spell you cast this turn [that matches [spellFilter]] costs {X} less to cast, where
     * X is [amount]" (Peerless Samurai) — the one-shot form of [ReduceSpellCosts]. [amount] is
     * locked in on resolution; the first matching spell cast this turn spends the discount, whether
     * or not it needed it, and an unused one ends with the turn.
     */
    fun ReduceNextSpellCost(
        amount: DynamicAmount,
        spellFilter: GameObjectFilter = GameObjectFilter.Any,
    ): Effect = com.wingedsheep.sdk.scripting.effects.ModifySpellCostsEffect(
        spellFilter, amount, Duration.EndOfTurn, nextSpellOnly = true
    )

    /**
     * "Spells [player] casts this turn that match [spellFilter] cost {X} more to cast, where X is
     * [amount]" — the tax mirror of [ReduceSpellCosts]. Academy Loremaster: "spells they cast this
     * turn cost {2} more", with `player = Player.TriggeringPlayer`.
     *
     * [amount] and [player] are locked in when this effect resolves; the tax outlives its source
     * and adds only generic mana. Only `EndOfTurn` and `UntilYourNextTurn` are accepted; the latter
     * lasts until the *effect controller's* next turn whoever [player] is — Elspeth Conquers Death:
     * "until your next turn, your opponents' noncreature spells cost {2} more to cast".
     */
    fun IncreaseSpellCosts(
        amount: DynamicAmount,
        player: Player = Player.You,
        spellFilter: GameObjectFilter = GameObjectFilter.Any,
        duration: Duration = Duration.EndOfTurn,
    ): Effect = com.wingedsheep.sdk.scripting.effects.ModifySpellCostsEffect(
        spellFilter, amount, duration, player = player, increase = true,
    )

    // =========================================================================
    // Sacrifice Effects
    // =========================================================================

    /**
     * Force a player to sacrifice permanents matching a filter.
     */
    fun Sacrifice(filter: GameObjectFilter, count: Int = 1, target: EffectTarget = EffectTarget.PlayerRef(Player.TargetOpponent)): Effect =
        ForceSacrificeEffect(filter, count, target)

    /**
     * Force a player to sacrifice a [DynamicAmount] of permanents matching a filter — e.g.
     * "sacrifices half the creatures they control, rounded up" (Rush of Dread). The amount is
     * evaluated at resolution against the resolving context, so a per-target player reference
     * (`Player.ContextPlayer(0)` / `Player.TargetOpponent`) counts the chosen player's permanents.
     *
     * [countPerPlayer] evaluates [count] separately for each player [target] names, with
     * [Player.You] bound to that player — "each opponent sacrifices half the creatures they control,
     * rounded up" (Vona's Hunger) is
     * `Sacrifice(Creature, battlefield(Player.You, Creature).count() divRoundedUp 2, EachOpponent, countPerPlayer = true)`.
     * All counts are read first and every player's sacrifice is one simultaneous event (CR 101.4).
     */
    fun Sacrifice(
        filter: GameObjectFilter,
        count: DynamicAmount,
        target: EffectTarget = EffectTarget.PlayerRef(Player.TargetOpponent),
        countPerPlayer: Boolean = false,
    ): Effect =
        ForceSacrificeEffect(filter = filter, target = target, dynamicCount = count, countPerPlayer = countPerPlayer)

    /**
     * "Sacrifice a creature." — the *ability's controller* sacrifices, with no player named.
     *
     * The bare imperative's model, and a different one from [Sacrifice]: `ForceSacrificeEffect`
     * names the player who must sacrifice, which is what "target opponent sacrifices a creature"
     * needs and what this sentence does not say. Writing the bare form as
     * `Sacrifice(filter, 1, EffectTarget.Controller)` says the same thing the long way round, and it
     * is what 56 cards did for want of this factory — Argentum Assay's differential is what
     * reported the split.
     */
    fun SacrificeOwn(filter: GameObjectFilter, count: Int = 1, excludeSource: Boolean = false): Effect =
        com.wingedsheep.sdk.scripting.effects.SacrificeEffect(filter = filter, count = count, excludeSource = excludeSource)

    /**
     * "Sacrifice any number of [filter]" — the resolving player chooses 0 or more of their own
     * permanents matching [filter] to sacrifice. The sacrificed permanents are recorded in the
     * effect context, so a later step in the same composite can read the count via
     * [com.wingedsheep.sdk.dsl.DynamicAmounts.permanentsSacrificedThisWay] (e.g. "where X is the
     * number of lands sacrificed this way" — Hew the Entwood, Scapeshift) or their total power via
     * [com.wingedsheep.sdk.dsl.DynamicAmounts.totalPowerSacrificedThisWay].
     *
     * @param excludeSource keeps the ability's own source off the list — "sacrifice any number of
     *   **other** creatures" (Kylox, Visionary Inventor), which an attack trigger needs so the
     *   attacker can't eat itself.
     */
    fun SacrificeAnyNumber(filter: GameObjectFilter, excludeSource: Boolean = false): Effect =
        com.wingedsheep.sdk.scripting.effects.SacrificeEffect(
            filter = filter,
            any = true,
            excludeSource = excludeSource
        )

    /**
     * Sacrifice a specific permanent identified by target.
     * Used in delayed triggers where the exact permanent was determined at resolution time.
     */
    fun SacrificeTarget(target: EffectTarget, sacrificedByItsController: Boolean = false): Effect =
        SacrificeTargetEffect(target, sacrificedByItsController)

    // =========================================================================
    // Reveal Effects
    // =========================================================================

    /**
     * "You may reveal a [filter] card from your hand" — atomic optional reveal.
     *
     * If the controller has no matching card in hand, no prompt is shown and
     * [otherwise] (if any) runs immediately. If they have one or more matches,
     * they're prompted to pick one to reveal; declining (or confirming with no
     * selection) runs [otherwise]. Revealing emits a `CardsRevealedEvent` and
     * stops there.
     *
     * Compose with [Tap]/[Sacrifice]/etc. via [otherwise] to express "if you
     * don't, X" riders — e.g. SOI shadow lands ("you may reveal a Mountain or
     * Forest from your hand; if you don't, this enters tapped").
     */
    fun MayRevealCardFromHand(
        filter: com.wingedsheep.sdk.scripting.GameObjectFilter,
        otherwise: Effect? = null,
    ): Effect = com.wingedsheep.sdk.scripting.effects.MayRevealCardFromHandEffect(filter, otherwise)

    // =========================================================================
    // Tap/Untap, Door & Phasing Effects
    // =========================================================================

    /**
     * Tap a target.
     */
    fun Tap(target: EffectTarget): Effect =
        TapUntapEffect(target, tap = true)

    /**
     * Untap a target.
     */
    fun Untap(target: EffectTarget): Effect =
        TapUntapEffect(target, tap = false)

    /**
     * "This permanent enters tapped" — the rider of an [com.wingedsheep.sdk.scripting.OnEnterRun]
     * as-enters replacement ("you may reveal a Goblin card from your hand. If you don't, this land
     * enters tapped"). An entry modification, not [Tap]: no "becomes tapped" event, and an
     * "enters untapped" replacement (The Wandering Minstrel) overrides it.
     */
    fun EnterTapped(): Effect =
        com.wingedsheep.sdk.scripting.effects.EnterTappedEffect

    /**
     * Unlock a locked door of a target Room (CR 709.5f) — the resolution-time "unlock" instruction.
     * Pairs with an "up to one target Room you control with a locked door" `TargetObject`
     * (`TargetFilter.…hasLockedDoor()`). Emits the same door-unlock events as the unlock-cost
     * special action, so "When you unlock this door" triggers fire. Used by Ghostly Keybearer.
     */
    fun UnlockDoor(target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.UnlockDoorEffect(target)

    /**
     * Lock an unlocked door of a target Room (CR 709.5g) — the resolution-time "lock" instruction,
     * the twin of [UnlockDoor]. Removes the chosen unlocked half's "unlocked" designation, turning
     * that half's text off. When the Room has more than one unlocked door the controller chooses
     * which to lock at resolution. Emits only a `DoorLockedEvent` — locking is never a trigger
     * source and can't fully unlock a Room (see `LockDoorEffect`).
     */
    fun LockDoor(target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.LockDoorEffect(target)

    /**
     * "Lock or unlock a door of [target] Room" (Keys to the House). The controller chooses lock or
     * unlock as this resolves through [ChooseAction] over [LockDoor] and [UnlockDoor]. This is
     * not a modal ability: its choice is made on resolution. Both options reference the same outer [target], so
     * pair this with a single "target Room you control" `TargetObject` on the ability; the chosen
     * mode then locks/unlocks one of that Room's doors, prompting for which door if the choice is
     * ambiguous.
     */
    fun LockOrUnlockDoor(target: EffectTarget): Effect =
        ChooseAction(listOf(
            EffectChoice("Lock a door", LockDoor(target)),
            EffectChoice("Unlock a door", UnlockDoor(target))
        ))

    /**
     * Tap every creature/permanent chosen as a target ("tap up to N target creatures").
     *
     * Composes [ForEachTargetEffect] over [Effects.Tap], so the number of targets is owned
     * entirely by the spell's `TargetCreature`/`TargetPermanent` (its `count`, `unlimited`, or
     * `dynamicMaxCount`) — not duplicated on the effect. Used by Tidal Surge, Choking Tethers,
     * Eddymurk Crab, Icy Blast.
     */
    fun TapEachTarget(): Effect =
        com.wingedsheep.sdk.scripting.effects.ForEachTargetEffect(
            listOf(TapUntapEffect(EffectTarget.ContextTarget(0), tap = true))
        )

    /**
     * Untap every permanent chosen as a target ("untap each of those creatures"). The untap twin of
     * [TapEachTarget]: composes [ForEachTargetEffect] over [Effects.Untap], so the number of targets is
     * owned entirely by the spell's `TargetCreature`/`TargetPermanent`, not duplicated on the effect.
     */
    fun UntapEachTarget(): Effect =
        com.wingedsheep.sdk.scripting.effects.ForEachTargetEffect(
            listOf(TapUntapEffect(EffectTarget.ContextTarget(0), tap = false))
        )

    /**
     * Phase out a target permanent (Rule 702.26). It's treated as though it
     * doesn't exist until it phases back in before its controller's next untap step.
     *
     * Set [cantPhaseIn] for a window during which it can't phase in; it phases in at its
     * controller's first untap step after the window ends:
     * `Duration.WhileYouControlSource("this Saga")` — "It can't phase in for as long as you control
     * this Saga" (The Phasing of Zhalfir); `Duration.EndOfYourNextTurn` — "Until the end of your
     * next turn, they can't phase in" (Teferi, Timeless Voyager).
     */
    fun PhaseOut(
        target: EffectTarget = EffectTarget.Self,
        cantPhaseIn: Duration? = null,
        untilVisitRollAtMost: Int? = null
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.PhaseOutEffect(target, cantPhaseIn, untilVisitRollAtMost = untilVisitRollAtMost)

    /** Phase out a group simultaneously, including any attachments phasing out indirectly. */
    fun PhaseOutCollection(collection: CollectionSlot, cantPhaseIn: Duration? = null): Effect =
        com.wingedsheep.sdk.scripting.effects.PhaseOutEffect(cantPhaseIn = cantPhaseIn, collectionName = collection.key)

    /** Perform both halves of the phasing event for all permanents matching [filter]. */
    fun PerformPhasing(filter: GameObjectFilter): Effect =
        com.wingedsheep.sdk.scripting.effects.PerformPhasingEffect(filter)

    /**
     * Phase a target permanent out indefinitely, linked to the effect's source — it stays phased
     * out until the source leaves the battlefield, then phases in immediately. The phasing analogue
     * of [MoveUntilSourceLeaves] (Oubliette). Set [tapOnPhaseIn] to tap the permanent as it phases
     * back in, or [returnsByAbility] when the source prints a [PhaseInLinkedToSource] ability instead.
     */
    fun PhaseOutUntilLeaves(
        target: EffectTarget,
        tapOnPhaseIn: Boolean = false,
        returnsByAbility: Boolean = false
    ): Effect =
        com.wingedsheep.sdk.scripting.effects.PhaseOutUntilLeavesEffect(target, tapOnPhaseIn, returnsByAbility)

    /**
     * Phase in everything the effect's source phased out via [PhaseOutUntilLeaves] with
     * `returnsByAbility`, for a source that prints that as an ability (The Pandorica).
     */
    fun PhaseInLinkedToSource(): Effect =
        com.wingedsheep.sdk.scripting.effects.PhaseInLinkedToSourceEffect

    // =========================================================================
    // Combat Restriction & Designation Effects
    // =========================================================================

    /** Players and permanents can't be the targets of these [kinds] of spells and abilities for [duration]. */
    fun ProhibitTargeting(
        vararg kinds: com.wingedsheep.sdk.scripting.effects.TargetingKind,
        duration: Duration = Duration.EndOfTurn
    ): Effect = com.wingedsheep.sdk.scripting.effects.ProhibitTargetingEffect(kinds.toSet(), duration)

    /** All creatures matching a filter can't attack for [duration]. */
    fun CantAttackGroup(
        filter: GroupFilter,
        duration: Duration = Duration.EndOfTurn,
        except: CollectionSlot? = null,
        duringTurnOf: EffectTarget? = null
    ): Effect = CantAttackGroupEffect(filter, duration, except?.key, duringTurnOf)

    /**
     * "[filter] attack each combat if able" for [duration], reaching creatures that arrive later
     * (CR 611.2c) — Kardur, Doomscourge: `MustAttackGroup(GroupFilter.AllCreaturesOpponentsControl,
     * MustAttackDefender.PlayerOtherThanYou, Duration.UntilYourNextTurn)`. See [MustAttackGroupEffect].
     */
    fun MustAttackGroup(
        filter: GroupFilter,
        defender: MustAttackDefender = MustAttackDefender.Any,
        duration: Duration = Duration.EndOfTurn
    ): Effect = MustAttackGroupEffect(filter, defender, duration)

    /** Every creature matching the group during the window must attack the named player if able. */
    fun MustAttackGroup(filter: GroupFilter, defender: EffectTarget, duration: Duration): Effect =
        MustAttackGroupEffect(filter, MustAttackDefender.Source, duration, namedPlayer = defender)

    /**
     * "Attacking doesn't cause [filter] creatures to tap" for [duration], optionally only while
     * [condition] holds (Johan). A rule modification, not vigilance — see [AttacksWithoutTappingGroupEffect].
     */
    fun AttacksWithoutTappingGroup(
        filter: GroupFilter,
        duration: Duration = Duration.EndOfCombat,
        condition: Condition? = null
    ): Effect = AttacksWithoutTappingGroupEffect(filter, duration, condition)

    /**
     * All creatures matching a filter can't block this turn.
     */
    fun CantBlockGroup(filter: GroupFilter, duration: Duration = Duration.EndOfTurn): Effect =
        CantBlockGroupEffect(filter, duration)

    /**
     * "[Filter] block this turn if able." — a floating group requirement that also binds creatures
     * matching [filter] later in the turn (Rule 611.2c). Brutal Hordechief:
     * `MustBlockGroup(GroupFilter.AllCreaturesOpponentsControl)`. [MarkMustBlockThisTurn] is the
     * per-object sibling. See [MustBlockGroupEffect].
     */
    fun MustBlockGroup(filter: GroupFilter, duration: Duration = Duration.EndOfTurn): Effect =
        MustBlockGroupEffect(filter, duration)

    /**
     * "[Filter] can't be blocked this turn." — a floating group restriction that also covers
     * creatures matching [filter] later in the turn (Rule 611.2c). Jace, Arcane Strategist's −7.
     */
    fun CantBeBlockedGroup(filter: GroupFilter, duration: Duration = Duration.EndOfTurn): Effect =
        CantBeBlockedGroupEffect(filter, duration)

    /**
     * Target creature can't attack this turn.
     */
    fun CantAttack(target: EffectTarget, duration: Duration = Duration.EndOfTurn): Effect =
        CantAttackEffect(target, duration)

    /**
     * Target creature can't block this turn.
     *
     * Pass [attacker] for the *pairwise* form — "target creature can't block **this creature**
     * this turn" (Screeching Griffin: `CantBlock(attacker = EffectTarget.Self)`). The target is
     * then free to block anything else; only the named attacker is off limits.
     */
    fun CantBlock(
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn,
        attacker: EffectTarget? = null
    ): Effect = CantBlockEffect(target, duration, attacker)

    /**
     * Target creature can't attack or block this turn.
     */
    fun CantAttackOrBlock(target: EffectTarget, duration: Duration = Duration.EndOfTurn): Effect =
        CompositeEffect(listOf(CantAttackEffect(target, duration), CantBlockEffect(target, duration)))

    /**
     * [target] must be blocked this turn if able — by every creature able to block it
     * ([allCreatures], Lure-style) or by at least one (Gaea's Protector).
     */
    fun MustBeBlocked(
        target: EffectTarget,
        allCreatures: Boolean = true,
        duration: Duration = Duration.EndOfTurn
    ): Effect = com.wingedsheep.sdk.scripting.effects.MustBeBlockedEffect(target, allCreatures, duration)

    /** "During target player's next turn, creatures that player controls attack you if able." (Taunt) */
    fun Taunt(target: EffectTarget): Effect = com.wingedsheep.sdk.scripting.effects.TauntEffect(target)

    /**
     * Creatures matching [filter] can't be blocked this turn except by [canOnlyBeBlockedByColor]
     * creatures (Dread Charge).
     */
    fun GrantCantBeBlockedExceptByColor(
        filter: GroupFilter,
        canOnlyBeBlockedByColor: Color,
        duration: Duration = Duration.EndOfTurn
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantCantBeBlockedExceptByColorEffect(filter, canOnlyBeBlockedByColor, duration)

    /**
     * Goad target creature (CR 701.15). Until the goader's next turn, the creature
     * attacks each combat if able and attacks a player other than the goader if able.
     * The goader is recorded as the controller of the effect at resolution; multiple
     * goaders stack, and a goader re-goading their own already-goaded creature is a
     * no-op (CR 701.15c-d).
     */
    fun Goad(target: EffectTarget, duration: Duration = Duration.UntilYourNextTurn): Effect =
        GoadEffect(target, duration = duration)

    fun RemoveGoad(target: EffectTarget): Effect = GoadEffect(target, remove = true)

    /** Mark a creature as required to attack this turn if able. */
    fun MarkMustAttackThisTurn(target: EffectTarget): Effect =
        MarkMustAttackEffect(target)

    /**
     * "[target] attacks [defender] this turn if able" — the requirement names the player or
     * planeswalker to attack (encore's token copies, CR 702.141a). Bound only while the creature
     * could attack that defender.
     */
    fun MarkMustAttackThisTurn(target: EffectTarget, defender: EffectTarget): Effect =
        MarkMustAttackEffect(target, MustAttackWindow.ThisTurn, defender)

    /**
     * "That creature attacks during its controller's next combat phase if able" (Sizzling
     * Soloist) — the requirement waits for that player's next combat, across turns.
     */
    fun MarkMustAttackNextCombat(target: EffectTarget): Effect =
        MarkMustAttackEffect(target, MustAttackWindow.ControllersNextCombat)

    /**
     * "[target] attacks this combat if able" (Boros Battleshaper) — binds only the combat phase in
     * progress; an extra combat phase later in the turn is free of it.
     */
    fun MarkMustAttackThisCombat(target: EffectTarget, defender: EffectTarget? = null): Effect =
        MarkMustAttackEffect(target, MustAttackWindow.ThisCombat, defender)

    /**
     * "[target] attacks [defender] during its controller's next turn if able" — every combat of
     * that turn (Gideon, Battle-Forged: `MarkMustAttackNextTurn(ContextTarget(0), EffectTarget.Self)`).
     * With no [defender] the creature may attack anyone. The mark waits for the next turn of
     * whoever controls the creature when a turn begins, so it follows a change of control.
     */
    fun MarkMustAttackNextTurn(target: EffectTarget, defender: EffectTarget? = null): Effect =
        MarkMustAttackEffect(target, MustAttackWindow.ControllersNextTurn, defender)

    /** Until the end of your next turn, that creature attacks the given player each combat if able. */
    fun MarkMustAttackThroughYourNextTurn(target: EffectTarget, defender: EffectTarget): Effect =
        MarkMustAttackEffect(target, MustAttackWindow.ThroughYourNextTurn, defender)

    /**
     * Mark a creature as required to block this turn if able ("target creature blocks this turn if
     * able", Culvert Ambusher).
     *
     * Unrestricted counterpart to [ForceBlock], which pins the creature to blocking one *named*
     * attacker: this one is satisfied by blocking any attacker at all. A requirement only — a
     * creature that is tapped or otherwise unable to block just doesn't block (CR 509.1c).
     */
    fun MarkMustBlockThisTurn(target: EffectTarget): Effect =
        MarkMustBlockEffect(target, Duration.EndOfTurn)

    /**
     * "[target] blocks this combat if able" (Boros Battleshaper) — like [MarkMustBlockThisTurn], but
     * the requirement ends with the current combat phase, so an extra combat later in the turn is free.
     */
    fun MarkMustBlockThisCombat(target: EffectTarget): Effect =
        MarkMustBlockEffect(target, Duration.EndOfCombat)

    /**
     * Target creature becomes suspected (CR 701.60) — the named "suspected" designation together
     * with the menace and "can't block" it carries while it stays suspected.
     *
     * One effect, not a composite of three: every gate on becoming suspected — CR 701.60d's
     * "already suspected" no-op and "can't become suspected"
     * ([com.wingedsheep.sdk.core.AbilityFlag.CANT_BECOME_SUSPECTED], Airtight Alibi) — has to stop
     * all three halves or none, and only a single effect gives the engine one place to ask. See
     * [SuspectEffect] for the full argument; the engine still applies the three layer modifications
     * under one timestamp, so Rule 613 treats them as a single application and
     * [NoLongerSuspected] still lifts them as one bundle.
     */
    fun Suspect(target: EffectTarget, duration: Duration = Duration.Permanent): Effect =
        SuspectEffect(target, duration)

    /**
     * Target is no longer suspected (CR 701.60c) — the exact inverse of [Suspect], removing the
     * named status together with the menace and can't-block halves it applied.
     *
     * A single effect rather than a composite of three "remove" effects: the three floating effects
     * [Suspect] creates are one application (they share a timestamp), so they come off as one too.
     * Menace or can't-block a creature has from anywhere else survives.
     */
    fun NoLongerSuspected(target: EffectTarget): Effect =
        RemoveSuspectedEffect(target)

    // =========================================================================
    // Player Restriction & Turn Effects
    // =========================================================================

    /**
     * Target player can't cast spells this turn.
     * Used for cards like Xantid Swarm. [moreAllowed] lets that many more spells through first
     * ("You can cast only one more spell this turn" — Irencrag Feat).
     */
    fun CantCastSpells(
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn,
        spellFilter: GameObjectFilter = GameObjectFilter.Any,
        moreAllowed: Int = 0
    ): Effect = CantCastSpellsEffect(target, duration, spellFilter, moreAllowed)

    /** Prohibit casting matching spells and playing matching lands from any zone. */
    fun CantPlayCards(
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn,
        filter: GameObjectFilter = GameObjectFilter.Any
    ): Effect = CantCastSpellsEffect(target, duration, filter, includesLandPlays = true)

    /**
     * Target player(s) can't search libraries for the duration (default: this turn). Pass
     * `EffectTarget.PlayerRef(Player.Each)` for "Players can't search libraries this turn"
     * (Shadow of Doubt). Blocks gathers marked `search = true`; see [CantSearchLibrariesEffect].
     */
    fun CantSearchLibraries(target: EffectTarget, duration: Duration = Duration.EndOfTurn): Effect =
        CantSearchLibrariesEffect(target, duration)

    /**
     * Target player(s) can't block with more than [maxBlockers] creatures this combat — Mirri,
     * Weatherlight Duelist's "each opponent can't block with more than one creature this combat".
     * The cap stays even if its source leaves; see [BlockerCountLimitThisCombatEffect].
     */
    fun BlockerCountLimitThisCombat(
        maxBlockers: Int,
        target: EffectTarget = EffectTarget.PlayerRef(Player.EachOpponent)
    ): Effect = BlockerCountLimitThisCombatEffect(target, maxBlockers)

    /**
     * Target player can't play cards from their hand for the duration (default: until your
     * next turn). Blocks both casting spells and playing lands, but only from the hand —
     * cards in other zones (exile via a may-play permission, etc.) stay playable. The
     * "they can't play cards from their hand" clause of Memory Vessel.
     *
     * Given a **card in a hand** instead of a player, only that card is locked — "that player …
     * can't play it" (Firestorm Phoenix, with [Duration.UntilAffectedOwnersNextTurn]). The lock
     * ends early if the card leaves the hand (CR 400.7).
     */
    fun CantPlayCardsFromHand(
        target: EffectTarget = EffectTarget.Controller,
        duration: Duration = Duration.UntilYourNextTurn
    ): Effect = CantPlayCardsFromHandEffect(target, duration)

    /**
     * Target player can't cast spells from anywhere other than their hand for the duration
     * (default: until your next turn). Casts from graveyard (flashback/escape), exile
     * (foretell/plot/may-play), library top, or command zone become illegal; ordinary hand
     * casts are untouched. The "your opponents can't cast spells from anywhere other than
     * their hands" clause of Avatar's Wrath. Inverse of [CantPlayCardsFromHand].
     */
    fun CantCastSpellsFromNonHandZones(
        target: EffectTarget,
        duration: Duration = Duration.UntilYourNextTurn
    ): Effect = CantCastSpellsFromNonHandZonesEffect(target, duration)

    /**
     * A player can't play lands for the rest of this turn — a lock that extra land drops
     * (Fastbond, Explore) don't get around.
     * Defaults to the controller (Rock Jockey); pass a target for "target player can't
     * play lands this turn" cards like Turf Wound.
     */
    fun CantPlayLandsThisTurn(target: EffectTarget = EffectTarget.Controller): Effect =
        PreventLandPlaysThisTurnEffect(target)

    /**
     * Target player can't activate planeswalkers' loyalty abilities for the duration.
     * Compose with [CantCastSpells] for cards that forbid both (e.g. Revel in Silence).
     */
    fun CantActivateLoyaltyAbilities(target: EffectTarget, duration: Duration = Duration.EndOfTurn): Effect =
        CantActivateLoyaltyAbilitiesEffect(target, duration)

    /**
     * "[You] may activate loyalty abilities of [planeswalkerFilter] planeswalkers on any player's
     * turn any time you could cast an instant" for [duration] (Jace's Machinations). Lifts only the
     * sorcery-timing half of CR 606.3 — the once-per-turn limit still applies.
     */
    fun InstantSpeedLoyaltyAbilities(
        planeswalkerFilter: com.wingedsheep.sdk.scripting.GameObjectFilter =
            com.wingedsheep.sdk.scripting.GameObjectFilter.Planeswalker.youControl(),
        duration: Duration = Duration.EndOfTurn,
        target: EffectTarget = EffectTarget.Controller,
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantLoyaltyActivationPermissionEffect(
        target = target,
        planeswalkerFilter = planeswalkerFilter,
        instantSpeed = true,
        duration = duration,
    )

    /**
     * "[You] may activate the loyalty abilities of [planeswalkerFilter] planeswalkers [times] times
     * this turn rather than only once" for [duration] (Urza Assembles the Titans III). Lifts only the
     * once-per-turn half of CR 606.3, for every matching planeswalker including ones that arrive
     * later; the largest allowance wins, never a sum. For one named permanent use
     * [AllowLoyaltyActivationsThisTurn]; for a static on a permanent, `LoyaltyActivationPermission`.
     */
    fun ExtraLoyaltyActivations(
        times: Int = 2,
        planeswalkerFilter: com.wingedsheep.sdk.scripting.GameObjectFilter =
            com.wingedsheep.sdk.scripting.GameObjectFilter.Planeswalker.youControl(),
        duration: Duration = Duration.EndOfTurn,
        target: EffectTarget = EffectTarget.Controller,
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantLoyaltyActivationPermissionEffect(
        target = target,
        planeswalkerFilter = planeswalkerFilter,
        times = times,
        duration = duration,
    )

    /**
     * "For each planeswalker you control, you may activate one of its loyalty abilities once this
     * turn as though none of its loyalty abilities have been activated this turn" (The Chain Veil)
     * — [count] more loyalty activations this turn for each planeswalker matching
     * [planeswalkerFilter], including ones that come under your control later. Unlike
     * [ExtraLoyaltyActivations] these add up: each grant is [count] more, on top of the largest
     * "twice rather than once" allowance.
     */
    fun AdditionalLoyaltyActivations(
        count: Int = 1,
        planeswalkerFilter: com.wingedsheep.sdk.scripting.GameObjectFilter =
            com.wingedsheep.sdk.scripting.GameObjectFilter.Planeswalker.youControl(),
        duration: Duration = Duration.EndOfTurn,
        target: EffectTarget = EffectTarget.Controller,
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantLoyaltyActivationPermissionEffect(
        target = target,
        planeswalkerFilter = planeswalkerFilter,
        duration = duration,
        additionalActivations = count,
    )

    /**
     * "[You] may tap [permanentFilter]s you don't control for mana" for [duration]; the mana carries
     * [restriction] (Piracy: `restriction = ManaRestriction.SpellsOnly`). Lifts CR 602.2's
     * controller-only rule for {T} mana abilities alone (CR 106.12); the mana goes to the activator.
     */
    fun TapForManaPermanentsYouDontControl(
        permanentFilter: com.wingedsheep.sdk.scripting.GameObjectFilter =
            com.wingedsheep.sdk.scripting.GameObjectFilter.Land,
        restriction: com.wingedsheep.sdk.scripting.effects.ManaRestriction? = null,
        duration: Duration = Duration.EndOfTurn,
        target: EffectTarget = EffectTarget.Controller,
    ): Effect = com.wingedsheep.sdk.scripting.effects.TapForManaPermanentsYouDontControlEffect(
        target = target,
        permanentFilter = permanentFilter,
        restriction = restriction,
        duration = duration,
    )

    /**
     * Target player skips their next [count] turns (default one).
     * Used for cards like Lethal Vapors (one turn) and Ral Zarek, Guest Lecturer (a coin-flip
     * tally of turns, via [DynamicAmount.VariableReference]).
     */
    fun SkipNextTurn(
        target: EffectTarget = EffectTarget.Controller,
        count: DynamicAmount = DynamicAmount.Fixed(1)
    ): Effect = SkipNextTurnEffect(target, count)

    /**
     * [permanents] [target] player controls don't untap during their next untap step — creatures
     * and lands by default (Exhaustion); `GameObjectFilter.Land` for Mana Vapors,
     * `Artifact or Creature` for Icebreaker Kraken. Matched against what they control at that step,
     * unless [lockedAtResolution]: then only the ones they control as it resolves (Sleep's "those
     * creatures don't untap during that player's next untap step").
     */
    fun SkipUntap(
        target: EffectTarget,
        permanents: com.wingedsheep.sdk.scripting.GameObjectFilter =
            com.wingedsheep.sdk.scripting.GameObjectFilter.Creature or com.wingedsheep.sdk.scripting.GameObjectFilter.Land,
        lockedAtResolution: Boolean = false
    ): Effect = com.wingedsheep.sdk.scripting.effects.SkipUntapEffect(target, permanents, lockedAtResolution)

    /** [target] player skips their combat phases during their next turn (False Peace). */
    fun SkipCombatPhases(target: EffectTarget): Effect = com.wingedsheep.sdk.scripting.effects.SkipCombatPhasesEffect(target)

    /** "You may play [count] additional lands this turn." (Explore, Summer Bloom) */
    fun PlayAdditionalLands(count: Int): Effect = com.wingedsheep.sdk.scripting.effects.PlayAdditionalLandsEffect(count)

    /** "You may play X additional lands this turn." — [count] read as it resolves (Nahiri's Lithoforming). */
    fun PlayAdditionalLands(count: DynamicAmount): Effect = com.wingedsheep.sdk.scripting.effects.PlayAdditionalLandsEffect(count)

    /**
     * "Until end of turn, you may cast creature spells from your graveyard by foraging in addition
     * to paying their other costs" (Osteomancer Adept).
     */
    fun GrantCastCreaturesFromGraveyardWithForage(duration: Duration = Duration.EndOfTurn): Effect =
        com.wingedsheep.sdk.scripting.effects.GrantCastCreaturesFromGraveyardWithForageEffect(duration)

    /**
     * "Starting with you, each player votes for [choices]" (CR 701.38). [voteCounts] maps pipeline
     * number names to the choice each one tallies; in a pipeline prefer `vote(...)`, which hands
     * back one number handle per choice.
     */
    fun Vote(
        choices: List<String>,
        voteCounts: Map<String, String> = emptyMap(),
        storeVoters: Map<String, String> = emptyMap()
    ): Effect = com.wingedsheep.sdk.scripting.effects.VoteEffect(choices, voteCounts, storeVoters = storeVoters)

    fun SecretVote(from: CollectionSlot, storeBallotsAs: String, excludeVoter: Boolean = false): Effect =
        com.wingedsheep.sdk.scripting.effects.VoteEffect(
            emptyList(), from = from.key, storeBallotsAs = storeBallotsAs, secret = true, excludeVoter = excludeVoter
        )

    fun SecretVote(choices: List<String>, storeVoters: Map<String, String>): Effect =
        com.wingedsheep.sdk.scripting.effects.VoteEffect(
            choices, storeVoters = storeVoters, secret = true
        )

    /** Vote on the objects in a public collection, retaining all winners including ties. */
    fun Vote(from: CollectionSlot, storeWinnersAs: String): Effect =
        com.wingedsheep.sdk.scripting.effects.VoteEffect(
            choices = emptyList(), from = from.key, storeWinnersAs = storeWinnersAs
        )

    fun OpenAttraction(): Effect = com.wingedsheep.sdk.scripting.effects.VariantDeckEffect(
        com.wingedsheep.sdk.scripting.effects.VariantDeckEffect.Operation.OPEN_ATTRACTION
    )

    fun ClaimPrize(): Effect = com.wingedsheep.sdk.scripting.effects.VariantDeckEffect(
        com.wingedsheep.sdk.scripting.effects.VariantDeckEffect.Operation.CLAIM_PRIZE
    )

    fun RollToVisit(player: EffectTarget = EffectTarget.Controller): Effect =
        com.wingedsheep.sdk.scripting.effects.RollDiceEffect(player = player, visitAttractions = true)

    fun PutSticker(
        kind: com.wingedsheep.sdk.model.StickerKind? = null,
        recipient: EffectTarget? = null,
        filter: GameObjectFilter = GameObjectFilter.NonlandPermanent,
        zone: Zone = Zone.BATTLEFIELD,
        freeUpTo: DynamicAmount? = null,
        storeVowelsAs: String? = null,
        whenPlaced: Effect? = null,
    ): Effect = com.wingedsheep.sdk.scripting.effects.PutStickerEffect(
        kind, recipient, filter, zone, freeUpTo, storeVowelsAs, whenPlaced
    )

    /** Roll the planar die (CR 901.9). */
    fun RollPlanarDie(): Effect = com.wingedsheep.sdk.scripting.effects.RollDiceEffect(planar = true)

    /**
     * Roll dice and publish named counts of matching results from this batch. [modifier] is added
     * to each die's natural result ("roll a d20 and subtract X" is a negative modifier);
     * [storeTotalAs] records the sum of the results.
     */
    fun RollDice(
        count: DynamicAmount = DynamicAmount.Fixed(1),
        sides: Int = 6,
        player: EffectTarget = EffectTarget.Controller,
        resultCounts: Map<String, Set<Int>> = emptyMap(),
        modifier: DynamicAmount = DynamicAmount.Fixed(0),
        storeTotalAs: String? = null,
        storeResultsAs: List<String> = emptyList(),
        ignoreLowest: Int = 0,
        storeHighestPlayersAs: String? = null,
        keepHighestOnly: Boolean = false,
        storeDistinctAs: String? = null,
        storeOnSource: Boolean = false,
        parityCounts: Map<String, Parity> = emptyMap(),
    ): Effect = com.wingedsheep.sdk.scripting.effects.RollDiceEffect(
        count, sides, player, resultCounts, modifier, storeTotalAs, storeResultsAs, ignoreLowest,
        storeHighestPlayersAs, keepHighestOnly, storeDistinctAs = storeDistinctAs, storeOnSource = storeOnSource,
        parityCounts = parityCounts
    )

    fun RerollStoredDice(): Effect = com.wingedsheep.sdk.scripting.effects.RollDiceEffect(rerollStored = true)

    /**
     * Flip [count] coins and store the number that came up heads under [storeHeadsAs] in the
     * pipeline, so a later sub-effect in the same composite can scale off it via
     * [DynamicAmount.VariableReference]. The general "flip N coins, count heads" primitive
     * (Ral Zarek, Guest Lecturer's ultimate). Nobody wins or loses these flips (CR 705.2).
     */
    fun FlipCoins(count: Int, storeHeadsAs: String = "heads", hasWinner: Boolean = false): Effect =
        com.wingedsheep.sdk.scripting.effects.FlipCoinsEffect(count, storeHeadsAs, hasWinner)

    /** Count successes in a batch whose size is chosen on resolution. */
    fun FlipCoins(count: DynamicAmount, storeHeadsAs: String = "heads", hasWinner: Boolean = false): Effect =
        com.wingedsheep.sdk.scripting.effects.FlipCoinsEffect(0, storeHeadsAs, hasWinner, count)

    /**
     * Flip coins one at a time until you lose a flip or choose to stop, storing the number of flips
     * won under [storeWinsAs] (Fiery Gambit). [FlipCoins]'s open-ended sibling: the run length is
     * discovered rather than given, and a lost flip ends it before the "flip again?" choice is
     * offered. Losing the first flip stores 0, which makes every `GTE 1` payoff gate fall away on its
     * own — no separate "has no effect" branch needed. [mayStop] `false` drops the "flip again?"
     * choice: the run continues until a flip is lost (Mirror March's "flip a coin until you lose a
     * flip").
     */
    fun FlipCoinsUntilLoss(
        storeWinsAs: String = "wins",
        mayStop: Boolean = true,
        maxFlips: DynamicAmount? = null
    ): Effect = com.wingedsheep.sdk.scripting.effects.FlipCoinsUntilLossEffect(storeWinsAs, mayStop, maxFlips)

    /**
     * [target] skips their next [part] — `TurnPart.DRAW_STEP` ("you skip your next draw step":
     * Elfhame Sanctuary, Fasting) or `TurnPart.UNTAP_STEP` ("that player skips their next untap
     * step": Shisato, Whispering Hunter — CR 500.11, 614.10a; nothing untaps or phases, and
     * repeated skips stack). The untap form is wider than [SkipUntap], which only holds creatures
     * and/or lands tapped during an untap step that still happens.
     * `TurnPart.COMBAT_PHASE` is "skips their next combat phase" (Stonehorn Dignitary): the
     * player's next combat phase that would happen, natural or additional — not every combat of
     * their next turn, which is `SkipCombatPhases` (False Peace).
     */
    fun SkipNextStepOrPhase(
        part: com.wingedsheep.sdk.core.TurnPart,
        target: EffectTarget = EffectTarget.Controller
    ): Effect = SkipStepOrPhaseEffect(part, SkipDuration.NEXT, target)

    /**
     * Skip the next [part] this turn, if any. Currently supports [com.wingedsheep.sdk.core.TurnPart.COMBAT_PHASE].
     * A combat phase already in progress continues normally.
     */
    fun SkipNextStepOrPhaseThisTurn(
        part: com.wingedsheep.sdk.core.TurnPart,
        target: EffectTarget = EffectTarget.Controller
    ): Effect = SkipStepOrPhaseEffect(part, SkipDuration.NEXT_THIS_TURN, target)

    /**
     * The target player skips **every** instance of [part] for the rest of this turn — the
     * until-end-of-turn sibling of the one-shot [SkipNextStepOrPhase] / `SkipCombatPhases` markers.
     * A skipped step or phase is proceeded past as though it didn't exist (CR 500.11 / 614.10): no
     * priority in it, and no "at the beginning of ..." trigger for it. Used by Fatespinner.
     */
    fun SkipStepOrPhaseThisTurn(
        part: com.wingedsheep.sdk.core.TurnPart,
        target: EffectTarget = EffectTarget.PlayerRef(com.wingedsheep.sdk.scripting.references.Player.TargetPlayer)
    ): Effect = SkipStepOrPhaseEffect(part, SkipDuration.THIS_TURN, target)

    /**
     * Each player exiles the top card of their library; the player who exiled the greatest mana
     * value is published as the single entry of the pipeline collection [storeWinnerAs], with ties
     * repeating among the tied players only. Open by design — compose the payoff off
     * `EffectTarget.PipelineTarget(storeWinnerAs)`, and gate it on the collection being non-empty
     * because the contest can end with no winner. Used by Timesifter.
     */
    fun ExileTopCardContest(
        storeWinnerAs: String,
        players: com.wingedsheep.sdk.scripting.references.Player =
            com.wingedsheep.sdk.scripting.references.Player.Each,
        storeExiledAs: String = "contestExiledCards"
    ): Effect = com.wingedsheep.sdk.scripting.effects.ExileTopCardContestEffect(
        players = players,
        storeWinnerAs = storeWinnerAs,
        storeExiledAs = storeExiledAs
    )

    /** Control a player only while the captured stack object resolves, including paused decisions. */
    fun ControlPlayerDuringResolution(
        target: EffectTarget,
        resolvingObject: EffectTarget? = null,
    ): Effect = com.wingedsheep.sdk.scripting.effects.ControlPlayerDuringResolutionEffect(target, resolvingObject)

    /**
     * Controller controls the target player during that player's next **turn**
     * (Mindslaver-style). Used by The Dominion Bracelet.
     */
    fun HijackNextTurn(target: EffectTarget = EffectTarget.PlayerRef(com.wingedsheep.sdk.scripting.references.Player.TargetOpponent)): Effect =
        HijackNextTurnEffect(target, com.wingedsheep.sdk.scripting.effects.HijackScope.NextTurn)

    /**
     * Controller controls the target player during that player's next **combat phase** only
     * (Secret of Bloodbending, base mode). Input authority moves for the single combat phase
     * and reverts when it ends; scheduled hijacks wait for a combat phase the player actually
     * takes if the next one is skipped.
     */
    fun HijackNextCombatPhase(target: EffectTarget = EffectTarget.PlayerRef(com.wingedsheep.sdk.scripting.references.Player.TargetOpponent)): Effect =
        HijackNextTurnEffect(target, com.wingedsheep.sdk.scripting.effects.HijackScope.NextCombatPhase)

    /** Replace declarations with optional blocker piles assigned randomly to attackers. */
    fun RandomizedBlockerPiles(duration: Duration = Duration.EndOfTurn): Effect =
        com.wingedsheep.sdk.scripting.effects.RandomizedBlockerPilesEffect(duration)

    /** Restrict blocking by sector for the rest of the turn (Space Beleren). */
    fun RestrictBlockingToSameSector(): Effect =
        com.wingedsheep.sdk.scripting.effects.RestrictBlockingToSameSectorEffect

    /**
     * "You choose which creatures attack this turn. You choose which creatures block this turn and
     * how those creatures block." (Master Warcraft.) Moves every attack and block *declaration* this
     * turn to the controller — nothing else. Pair with
     * `castOnlyIf(Conditions.BeforeAttackersDeclared)` for the card's timing line.
     */
    fun ChooseAttackersAndBlockersThisTurn(): Effect =
        com.wingedsheep.sdk.scripting.effects.ControlCombatDeclarationsEffect()

    /**
     * "You choose how [creatures controlled by [players]] block this turn" — only the block
     * declarations those players owe move to the controller (Brutal Hordechief:
     * `ChooseBlockersThisTurn(Player.EachOpponent)`, usually after `MustBlockGroup`).
     * See [com.wingedsheep.sdk.scripting.effects.ControlCombatDeclarationsEffect].
     */
    fun ChooseBlockersThisTurn(players: Player = Player.Each): Effect =
        com.wingedsheep.sdk.scripting.effects.ControlCombatDeclarationsEffect(
            declarations = setOf(com.wingedsheep.sdk.scripting.effects.CombatDeclaration.BLOCKERS),
            declaringPlayers = players
        )

    /**
     * "You choose which creatures block this combat and how those creatures block" — the block
     * declarations owed by [players] move to the controller for the current (or next) combat phase
     * only, then lapse as it ends (Odric, Master Tactician, off its attack trigger).
     * See [com.wingedsheep.sdk.scripting.effects.ControlCombatDeclarationsEffect].
     */
    fun ChooseBlockersThisCombat(players: Player = Player.Each): Effect =
        com.wingedsheep.sdk.scripting.effects.ControlCombatDeclarationsEffect(
            declarations = setOf(com.wingedsheep.sdk.scripting.effects.CombatDeclaration.BLOCKERS),
            declaringPlayers = players,
            duration = Duration.EndOfCombat
        )

    /**
     * Grant a flat damage bonus to a player's sources this turn.
     * Used for cards like The Flame of Keld (Chapter III).
     */
    fun GrantDamageBonus(
        bonusAmount: Int,
        sourceFilter: GameObjectFilter = GameObjectFilter.Any,
        target: EffectTarget = EffectTarget.Controller,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantDamageBonusEffect(bonusAmount, sourceFilter, target, duration)

    // =========================================================================
    // Combat, Turn-Structure & Prevention Effects
    // =========================================================================

    /**
     * Provoke: untap target creature and force it to block the source creature if able.
     */
    fun Provoke(target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.ProvokeEffect(target)

    /**
     * Force a target creature to block a named attacker this combat if able.
     * Unlike Provoke, does NOT untap the target.
     *
     * [attacker] defaults to the ability's own source — "blocks **it**" on an attack trigger
     * (Avalanche Tusker). Pass [EffectTarget.TriggeringEntity] when the trigger is ANY-bound and
     * the creature that must be blocked is the one that attacked rather than the source
     * (Tolsimir, Midnight's Light: "blocks **that Wolf** this combat if able").
     */
    fun ForceBlock(
        target: EffectTarget,
        attacker: EffectTarget = EffectTarget.Self
    ): Effect = com.wingedsheep.sdk.scripting.effects.ForceBlockEffect(target, attacker)

    /**
     * Insert a single additional combat phase — and *only* a combat phase, no trailing main phase
     * (Aurelia, the Warleader / Combat Celebrant / Fear of Missing Out: "After this phase, there is
     * an additional combat phase"). Compose with [AddMainPhase] for the Aggravated-Assault shape
     * ("an additional combat phase followed by an additional main phase"). CR 500.8.
     */
    val AddCombatPhase: Effect = com.wingedsheep.sdk.scripting.effects.AddCombatPhaseEffect()

    /**
     * Insert a single additional combat phase in which **only creatures matching [attackerRestriction]
     * may be declared as attackers** (Bumi, Unleashed: "there is an additional combat phase. Only land
     * creatures can attack during that combat phase" ⇒
     * `AddCombatPhaseRestrictedTo(GameObjectFilter.Creature and GameObjectFilter.Land)`). Combat only,
     * no trailing main phase; the restriction is scoped to just this added phase (CR 500.8 / 508.1c).
     * The same shape covers Aang, Destined Savior and Bumi, King of Three Trials' sibling. A property
     * and function can't share a name in Kotlin, so the unrestricted atom stays the [AddCombatPhase]
     * value and the restricted variant is this factory.
     */
    fun AddCombatPhaseRestrictedTo(attackerRestriction: com.wingedsheep.sdk.scripting.GameObjectFilter): Effect =
        com.wingedsheep.sdk.scripting.effects.AddCombatPhaseEffect(attackerRestriction)

    /**
     * Insert a single additional combat phase (combat only, no trailing main phase) carrying an
     * "At the beginning of that combat, [atBeginningOfThatCombat]" rider — a delayed trigger linked
     * to exactly this added phase (Moraug, Fury of Akoum: "there's an additional combat phase after
     * this phase. At the beginning of that combat, untap all creatures you control"). The rider
     * never fires at the natural combat phase or another added one. CR 500.8 / 603.7.
     */
    fun AddCombatPhaseWithBeginningTrigger(atBeginningOfThatCombat: Effect): Effect =
        com.wingedsheep.sdk.scripting.effects.AddCombatPhaseEffect(atBeginningOfThatCombat = atBeginningOfThatCombat)

    /**
     * Insert a single additional (postcombat) main phase. The atomic counterpart to [AddCombatPhase];
     * `AddCombatPhase then AddMainPhase` reproduces "an additional combat phase
     * followed by an additional main phase" (Aggravated Assault, All-Out Assault). CR 500.8 / 505.1a.
     */
    val AddMainPhase: Effect = com.wingedsheep.sdk.scripting.effects.AddMainPhaseEffect()

    /**
     * The extra-phase atoms anchored somewhere other than "after this phase" (CR 500.8) — World at
     * War: "After the second main phase this turn, there's an additional combat phase followed by an
     * additional main phase. At the beginning of that combat, …" ⇒
     * `AddCombatPhaseAfter(ExtraPhaseAnchor.MainPhaseOfTurn(2), rider) then AddMainPhaseAfter(ExtraPhaseAnchor.MainPhaseOfTurn(2))`.
     */
    fun AddCombatPhaseAfter(
        after: com.wingedsheep.sdk.scripting.effects.ExtraPhaseAnchor,
        atBeginningOfThatCombat: Effect? = null
    ): Effect = com.wingedsheep.sdk.scripting.effects.AddCombatPhaseEffect(
        atBeginningOfThatCombat = atBeginningOfThatCombat, after = after
    )

    /** An extra main phase anchored like [AddCombatPhaseAfter]; see [com.wingedsheep.sdk.scripting.effects.ExtraPhaseAnchor]. */
    fun AddMainPhaseAfter(after: com.wingedsheep.sdk.scripting.effects.ExtraPhaseAnchor): Effect =
        com.wingedsheep.sdk.scripting.effects.AddMainPhaseEffect(after)

    /**
     * Insert a single additional beginning phase — untap, upkeep and draw — after this phase, still
     * within the current turn (Shadow of the Second Sun). Composes with [AddCombatPhase] /
     * [AddMainPhase]; see [com.wingedsheep.sdk.scripting.effects.AddBeginningPhaseEffect].
     */
    val AddBeginningPhase: Effect = com.wingedsheep.sdk.scripting.effects.AddBeginningPhaseEffect

    /**
     * End the turn (CR 724.1): exile the whole stack (including this source) and any pending
     * triggers, remove creatures from combat, then skip straight to the cleanup step (discard to
     * maximum hand size, damage wears off, "until end of turn" effects end) and begin the next
     * turn. Used for Ultima ("Destroy all artifacts and creatures. End the turn."), Time Stop, etc.
     */
    val EndTheTurn: Effect = com.wingedsheep.sdk.scripting.effects.EndTurnOrPhaseEffect()

    /** End combat, clearing the stack, and advance to the phase following this combat. */
    val EndCombatPhase: Effect = com.wingedsheep.sdk.scripting.effects.EndTurnOrPhaseEffect(
        com.wingedsheep.sdk.scripting.effects.EndingScope.COMBAT_PHASE
    )

    /** Reverse the order of play without moving the players in their seats. */
    val ReverseTurnOrder: Effect = com.wingedsheep.sdk.scripting.effects.ReverseTurnOrderEffect

    /**
     * Give the controller [amount] additional upkeep steps after the current phase
     * (Obeka, Splitter of Seconds). Each is a beginning phase containing only an upkeep step
     * (untap and draw skipped, CR 500.10); they occur after any additional combat phases (CR 500.8).
     * With [afterThisStep], the upkeep steps are inserted directly after the current upkeep step
     * instead (Paradox Haze, CR 500.9) — guard with [Conditions.IsFirstUpkeepStepOfTurn] to avoid looping.
     */
    fun AddAdditionalUpkeepSteps(amount: DynamicAmount, afterThisStep: Boolean = false): Effect =
        com.wingedsheep.sdk.scripting.effects.AddAdditionalUpkeepStepsEffect(amount, afterThisStep)

    /**
     * Give the controller a fixed number of additional upkeep steps after the current phase (or,
     * with [afterThisStep], after the current upkeep step).
     */
    fun AddAdditionalUpkeepSteps(amount: Int, afterThisStep: Boolean = false): Effect =
        com.wingedsheep.sdk.scripting.effects.AddAdditionalUpkeepStepsEffect(DynamicAmount.Fixed(amount), afterThisStep)

    /**
     * Insert [amount] additional end step(s) directly after the current end step (Y'shtola Rhul:
     * "there is an additional end step after this step"). Each is a full end step — priority and
     * "at the beginning of the end step" triggers fire again (CR 500.9 / 513). Always added to the
     * controller's own turn (CR 500.10a). Guard with [Conditions.IsFirstEndStepOfTurn] to avoid looping.
     */
    fun AddAdditionalEndSteps(amount: DynamicAmount): Effect =
        com.wingedsheep.sdk.scripting.effects.AddAdditionalEndStepsEffect(amount)

    /**
     * Insert a fixed number of additional end steps directly after the current end step.
     */
    fun AddAdditionalEndSteps(amount: Int = 1): Effect =
        com.wingedsheep.sdk.scripting.effects.AddAdditionalEndStepsEffect(DynamicAmount.Fixed(amount))

    // -------------------------------------------------------------------------
    // Damage Prevention (unified via PreventDamageEffect)
    // -------------------------------------------------------------------------

    /** Choose a source at resolution, then prevent all but [amountToLeave] of its next damage instance. */
    fun PreventNextDamageLeavingAmount(
        amountToLeave: DynamicAmount,
        target: EffectTarget = EffectTarget.Controller,
        eligibleSource: GameObjectFilter = GameObjectFilter.Any,
        combatOnly: Boolean = false,
        duration: Duration = Duration.EndOfTurn
    ): Effect = com.wingedsheep.sdk.scripting.effects.PreventNextDamageLeavingAmountEffect(
        amountToLeave, target, eligibleSource,
        if (combatOnly) PreventionScope.CombatOnly else PreventionScope.AllDamage, duration
    )

    /**
     * Prevent damage — the one facade over [PreventDamageEffect]. Every parameter mirrors a field of
     * the effect under a name that reads like the Oracle sentence, and every default is the plain
     * "prevent all damage that would be dealt to you this turn" shield, so a call names only the
     * words the card prints:
     *
     * - "Prevent all damage that would be dealt to target creature this turn." →
     *   `PreventDamage(target = creature)`
     * - "Prevent all damage that would be dealt to you and creatures you control this turn by
     *   creatures." → `PreventDamage(toGroup = Creature.youControl(), alsoToYou = true,
     *   sources = Matching(Creature))`
     * - "Prevent all damage that would be dealt by creatures this turn. You gain life equal to the
     *   damage prevented this way." → `PreventDamage(direction = FromTarget,
     *   sources = Matching(Creature), gainLifeFromPrevented = true)`
     * - "The next time an artifact source of your choice would deal damage to you this turn,
     *   prevent that damage." → `PreventDamage(sources = Chosen(Artifact), nextInstanceOnly = true)`
     *
     * @param target The single recipient ([PreventionDirection.ToTarget]) or silenced source
     *   ([PreventionDirection.FromTarget]); ignored when [toGroup] or [alsoToYou] names the recipients.
     * @param direction Damage dealt *to* [target], *by* it, or both.
     * @param sources Which damage sources are covered: every source, those matching a filter, or one
     *   the controller chooses at resolution (see [PreventionSourceFilter]).
     * @param amount "The next N damage"; null prevents all of it.
     * @param combatOnly "Combat damage" rather than all damage.
     * @param toGroup Protect every permanent matching this filter instead of [target] — "to
     *   creatures you control" — re-evaluated whenever damage would be dealt. With [amount] the group
     *   shares one "prevent the next N" pool, split by the protected player over simultaneous damage
     *   (Divine Deflection).
     * @param alsoToYou Add the controller to the recipients: "to **you and** creatures you control",
     *   or, without [toGroup], "to you" alone for a [PreventionSourceFilter.Matching] shield
     *   (Scarecrow, Heavy Fog).
     * @param nextInstanceOnly Prevent only the next instance of damage from a covered source, then
     *   spend the shield (the Circle of Protection family). With `direction = FromTarget` it is "the
     *   next time target creature would deal damage this turn, prevent that damage" (Dazzling
     *   Reflection; Awe Strike adds [onPrevented]).
     * @param halve With [nextInstanceOnly], prevent half that instance, rounded down (Dark Sphere).
     * @param onPrevented "When damage is prevented this way, …" — run with the prevented amount as
     *   [DynamicAmounts.preventedDamage] and the source's controller as
     *   [EffectTarget.ControllerOfTriggeringEntity] (Deflecting Palm, New Way Forward). On a
     *   recipient-side shield ([alsoToYou] / [toGroup]) it runs once per damage instance the shield
     *   prevents, with that instance's amount — "for each 1 damage prevented this way, create a 2/1
     *   Inkling" (Inkshield); damage that can't be prevented (CR 615.12) prevents nothing, so it runs with 0.
     *   On a shield over one [target] it runs once for all the damage prevented at once, with the total —
     *   "for each 1 damage prevented this way, put a +1/+1 counter on that creature" (Brace for Impact).
     * @param stillDealt The damage is dealt anyway and only [onPrevented] reacts (Eye for an Eye).
     * @param gainLifeFromColors Gain life whenever damage from a source of these colors is prevented
     *   this way (Samite Ministration).
     * @param gainLifeFromPrevented Gain life equal to the damage prevented this way (Chant of Vitu-Ghazi).
     * @param toPlayersOnly Only damage that would be dealt to a player — "would deal combat damage to
     *   one or more players" (Ria Ivor, Bane of Bladehold). Needs `direction = FromTarget` plus
     *   [nextInstanceOnly] or [onPrevented].
     * @param dividedAmongTargets Split [amount] among every target as the controller chooses, at
     *   least 1 each, instead of shielding [target] — "prevent the next 5 damage that would be dealt
     *   this turn to any number of targets, divided as you choose" (Angel of Salvation). Cap the
     *   requirement's count at the amount.
     */
    fun PreventDamage(
        target: EffectTarget = EffectTarget.Controller,
        direction: PreventionDirection = PreventionDirection.ToTarget,
        sources: PreventionSourceFilter = PreventionSourceFilter.AnySource,
        amount: DynamicAmount? = null,
        combatOnly: Boolean = false,
        toGroup: GameObjectFilter? = null,
        alsoToYou: Boolean = false,
        nextInstanceOnly: Boolean = false,
        halve: Boolean = false,
        onPrevented: Effect? = null,
        stillDealt: Boolean = false,
        gainLifeFromColors: Set<Color> = emptySet(),
        gainLifeFromPrevented: Boolean = false,
        toPlayersOnly: Boolean = false,
        dividedAmongTargets: Boolean = false,
        duration: Duration = Duration.EndOfTurn
    ): Effect =
        PreventDamageEffect(
            target = target,
            recipientGroup = toGroup,
            recipientGroupIncludesController = alsoToYou,
            amount = amount,
            scope = if (combatOnly) PreventionScope.CombatOnly else PreventionScope.AllDamage,
            direction = direction,
            sourceFilter = sources,
            onPrevented = onPrevented,
            gainLifeFromColors = gainLifeFromColors,
            duration = duration,
            preventDamage = !stillDealt,
            nextInstanceOnly = nextInstanceOnly,
            halvePreventedDamage = halve,
            gainLifeFromPrevented = gainLifeFromPrevented,
            toPlayersOnly = toPlayersOnly,
            dividedAmongTargets = dividedAmongTargets
        )

    /**
     * Prevent the next N damage that would be dealt to target this turn.
     */
    fun PreventNextDamage(amount: DynamicAmount, target: EffectTarget): Effect =
        PreventDamage(target = target, amount = amount)

    /**
     * Prevent the next N damage that would be dealt to target this turn.
     */
    fun PreventNextDamage(amount: Int, target: EffectTarget): Effect =
        PreventDamage(target = target, amount = DynamicAmount.Fixed(amount))

    /**
     * Prevent all combat damage that would be dealt this turn (Fog).
     */
    fun PreventAllCombatDamage(): Effect =
        PreventDamage(combatOnly = true)

    /**
     * Prevent all combat damage that would be dealt by sources matching [source] this turn —
     * "prevent all combat damage that would be dealt by non-Soldier creatures" (Frontline
     * Strategist). The filter is re-evaluated against projected state when damage would be dealt.
     */
    fun PreventCombatDamageFrom(source: GameObjectFilter, duration: Duration = Duration.EndOfTurn): Effect =
        PreventDamage(
            direction = PreventionDirection.FromTarget,
            sources = PreventionSourceFilter.Matching(source),
            combatOnly = true,
            duration = duration
        )

    /**
     * Prevent all combat damage that would be dealt to and dealt by a creature this turn.
     */
    fun PreventCombatDamageToAndBy(target: EffectTarget = EffectTarget.Self): Effect =
        PreventDamage(target = target, direction = PreventionDirection.Both, combatOnly = true)

    /**
     * Prevent all damage [target] would deal for [duration].
     *
     * [scope] narrows *which* damage: the default [PreventionScope.AllDamage] covers combat and
     * noncombat alike, while [PreventionScope.CombatOnly] is what a printed line saying "prevent
     * all **combat** damage that would be dealt by …" actually means (Restrain, Safeguard). An
     * open-ended [duration] such as [Duration.WhileSourceOnBattlefield] gives "for as long as this
     * Saga remains on the battlefield" (Old Fat Spider Can't See Me).
     */
    fun PreventAllDamageDealtBy(
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn,
        scope: PreventionScope = PreventionScope.AllDamage
    ): Effect =
        PreventDamage(
            target = target,
            direction = PreventionDirection.FromTarget,
            combatOnly = scope == PreventionScope.CombatOnly,
            duration = duration
        )

    /**
     * Choose the source during resolution, independently of the ability's targets, and redirect its
     * damage to [protectedTarget] (and every permanent matching [protectedFilter]) to [redirectTo]:
     * its next instance (Beacon of Destiny), with [amount] the next [amount] damage it would deal
     * (Harm's Way, counted once as the shield is made), or with [scope] `CONTINUOUS` all of it for the [duration] (Kor Dirge).
     * A null [protectedTarget] covers any recipient. A null [redirectTo] redirects damage to
     * the chosen source's controller at damage time (Reflect Damage).
     */
    fun RedirectDamageFromChosenSource(
        protectedTarget: EffectTarget?,
        redirectTo: EffectTarget?,
        duration: Duration = Duration.EndOfTurn,
        amount: DynamicAmount? = null,
        protectedFilter: GameObjectFilter? = null,
        scope: com.wingedsheep.sdk.scripting.effects.RedirectScope =
            com.wingedsheep.sdk.scripting.effects.RedirectScope.NEXT_INSTANCE,
    ): Effect = com.wingedsheep.sdk.scripting.effects.RedirectDamageFromChosenSourceEffect(
        protectedTarget, redirectTo, duration, amount, protectedFilter, scope
    )

    /**
     * Redirect damage that would be dealt to [protectedTargets] to [redirectTo] instead — the next
     * [amount] damage, counted once as the shield is made, or all of it under [scope] when null.
     * [fromSource] narrows it to damage dealt by one object (Shimian Night Stalker); with it set, an
     * empty [protectedTargets] covers every recipient (Reverberation). [protectedFilter] protects a
     * class of permanents instead of a list (Blood of the Martyr, Ascent of the Worthy), and
     * [duration] stretches the shield past this turn.
     */
    fun RedirectNextDamage(
        protectedTargets: List<EffectTarget>,
        redirectTo: EffectTarget,
        amount: DynamicAmount? = null,
        scope: com.wingedsheep.sdk.scripting.effects.RedirectScope = com.wingedsheep.sdk.scripting.effects.RedirectScope.NEXT_INSTANCE,
        protectedFilter: com.wingedsheep.sdk.scripting.GameObjectFilter? = null,
        optional: Boolean = false,
        fromSource: EffectTarget? = null,
        duration: com.wingedsheep.sdk.scripting.Duration = com.wingedsheep.sdk.scripting.Duration.EndOfTurn,
        sourceFilter: com.wingedsheep.sdk.scripting.GameObjectFilter? = null,
        damageType: com.wingedsheep.sdk.scripting.events.DamageType = com.wingedsheep.sdk.scripting.events.DamageType.Any
    ): Effect = com.wingedsheep.sdk.scripting.effects.RedirectNextDamageEffect(
        protectedTargets, redirectTo, amount, scope, protectedFilter, optional, fromSource, duration,
        sourceFilter, damageType
    )

    /** [RedirectNextDamage] for a printed number: "the next 1 damage". */
    fun RedirectNextDamage(
        protectedTargets: List<EffectTarget>,
        redirectTo: EffectTarget,
        amount: Int
    ): Effect = RedirectNextDamage(protectedTargets, redirectTo, DynamicAmount.Fixed(amount))

    /** All combat damage [target] would deal this turn is dealt to its controller instead (Goblin Psychopath). */
    fun RedirectCombatDamageToController(target: EffectTarget = EffectTarget.Self): Effect =
        com.wingedsheep.sdk.scripting.effects.RedirectCombatDamageToControllerEffect(target)

    /**
     * Remove all damage marked on [target] immediately — "all damage already dealt to it is healed".
     * The body of a destruction replacement (Dr. McCoy, Surly Surgeon) or a one-shot heal.
     */
    fun HealDamage(target: EffectTarget): Effect = com.wingedsheep.sdk.scripting.effects.HealDamageEffect(target)

    /** Remove a prevention shield previously placed on [target] (Pyramids). */
    fun RemoveDamageShield(target: EffectTarget): Effect = com.wingedsheep.sdk.scripting.effects.RemoveDamageShieldEffect(target)

    /** Exchange the blocking assignments of two targeted blockers or two blocked attackers. */
    fun SwapBlockingAssignments(
        targets: com.wingedsheep.sdk.scripting.effects.CombatDeclaration = com.wingedsheep.sdk.scripting.effects.CombatDeclaration.BLOCKERS
    ): Effect = com.wingedsheep.sdk.scripting.effects.SwapBlockingAssignmentsEffect(targets)

    /**
     * Make a creature block an attacker immediately; declaration restrictions do not apply.
     * [entering] = the creature was just put onto the battlefield blocking (CR 509.4) — it never
     * "blocked", so blocker-side block triggers don't fire.
     */
    fun BecomeBlocking(blocker: EffectTarget, attacker: EffectTarget, entering: Boolean = false): Effect =
        com.wingedsheep.sdk.scripting.effects.BecomeBlockingEffect(blocker, attacker, entering)

    /** Mark an attacker as blocked without a blocking creature (CR 509.1h). */
    fun BecomeBlocked(attacker: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.BecomeBlockedEffect(attacker)

    /**
     * Remove a creature from combat.
     *
     * @param unblockSoleBlockedAttackers If true, attackers the target was sole blocker
     *   of become unblocked (their `BlockedComponent` is cleared). Defaults to false; only
     *   set for cards whose oracle text explicitly says creatures become unblocked, e.g.
     *   Ydwen Efreet's "Creatures it was blocking that had become blocked by only this
     *   creature this combat become unblocked."
     */
    fun RemoveFromCombat(target: EffectTarget, unblockSoleBlockedAttackers: Boolean = false): Effect =
        RemoveFromCombatEffect(target, unblockSoleBlockedAttackers)

    /** Choose a new defender for an existing attacker without declaring a new attack. */
    fun ReselectAttackDefender(
        target: EffectTarget,
        assignment: com.wingedsheep.sdk.scripting.effects.AttackAssignment =
            com.wingedsheep.sdk.scripting.effects.AttackAssignment.RESELECT,
        defender: EffectTarget? = null,
    ): Effect = com.wingedsheep.sdk.scripting.effects.ReselectAttackDefenderEffect(target, assignment, defender)

    /**
     * "Choose land or nonland. An opponent guesses whether the top card of your library is the
     * chosen kind. Reveal that card. If they guessed right, [onGuessedRight]. Otherwise,
     * [onGuessedWrong]." (Gollum, Scheming Guide.)
     *
     * The [chooser] (controller by default) picks the framing kind; the [guesser] (opponent by
     * default) guesses the actual land/nonland kind of the top card of the controller's library;
     * the card is revealed and the guess compared to reality. Both branch effects resolve in the
     * source's original context, so `EffectTarget.Self` inside them refers to this ability's source.
     */
    fun OpponentGuessesTopCardKind(
        onGuessedRight: Effect,
        onGuessedWrong: Effect,
        chooser: Chooser = Chooser.Controller,
        guesser: com.wingedsheep.sdk.scripting.effects.Chooser =
            com.wingedsheep.sdk.scripting.effects.Chooser.Opponent,
    ): Effect = com.wingedsheep.sdk.scripting.effects.OpponentGuessesTopCardKindEffect(
        onGuessedRight = onGuessedRight,
        onGuessedWrong = onGuessedWrong,
        chooser = chooser,
        guesser = guesser,
    )

    /**
     * "[guesser] guesses whether [condition] is true", storing 1 (right) or 0 (wrong) under
     * [storeGuessedRightAs] instead of branching (Liar's Pendulum).
     *
     * [OpponentGuessesTopCardKind]'s open sibling: the proposition is any resolution-time condition
     * and the outcome is a pipeline number, so the card composes what happens next — including steps
     * that sit *between* the guess and the payoff, which a branch-carrying guess can't express. The
     * condition is evaluated only after the answer is in, and nothing is revealed unless the card
     * says so.
     *
     * `{name}` in [prompt] is replaced by the card name stored under [promptNameVariable], so a guess
     * about a named card can name it in the question.
     */
    fun PlayerGuessesCondition(
        condition: com.wingedsheep.sdk.scripting.conditions.Condition,
        prompt: String,
        storeGuessedRightAs: String = "guessedRight",
        guesser: com.wingedsheep.sdk.scripting.effects.Chooser =
            com.wingedsheep.sdk.scripting.effects.Chooser.Opponent,
        promptNameVariable: String? = null,
    ): Effect = com.wingedsheep.sdk.scripting.effects.PlayerGuessesConditionEffect(
        condition = condition,
        prompt = prompt,
        storeGuessedRightAs = storeGuessedRightAs,
        guesser = guesser,
        promptNameVariable = promptNameVariable,
    )

    /** [PlayerGuessesCondition] whose prompt names the card chosen into [promptName] (Liar's Pendulum). */
    fun PlayerGuessesCondition(
        condition: com.wingedsheep.sdk.scripting.conditions.Condition,
        prompt: String,
        promptName: ChosenSlot,
        storeGuessedRightAs: String = "guessedRight",
        guesser: com.wingedsheep.sdk.scripting.effects.Chooser =
            com.wingedsheep.sdk.scripting.effects.Chooser.Opponent,
    ): Effect = PlayerGuessesCondition(condition, prompt, storeGuessedRightAs, guesser, promptName.key)

    /**
     * Let a creature attack this turn as though it didn't have defender (Krotiq Nestguard).
     * The activated/temporary counterpart to the static [com.wingedsheep.sdk.scripting.CanAttackDespiteDefender].
     */
    fun CanAttackDespiteDefenderThisTurn(target: EffectTarget = EffectTarget.Self): Effect =
        com.wingedsheep.sdk.scripting.effects.CanAttackDespiteDefenderThisTurnEffect(target)

    /**
     * Grant a creature "can't attack or block unless its controller pays {X} for each [creature type]
     * on the battlefield" until end of turn.
     */
    fun GrantAttackBlockTaxPerCreatureType(
        target: EffectTarget,
        creatureType: String,
        manaCostPer: String,
        duration: Duration = Duration.EndOfTurn
    ): Effect = com.wingedsheep.sdk.scripting.effects.GrantAttackBlockTaxPerCreatureTypeEffect(
        target, creatureType, manaCostPer, duration
    )

    // =========================================================================
    // Equipment Effects
    // =========================================================================

    /**
     * Attach this equipment to a target creature.
     * Detaches from the currently equipped creature first.
     */
    fun AttachEquipment(target: EffectTarget): Effect =
        com.wingedsheep.sdk.scripting.effects.AttachEquipmentEffect(target)

    /**
     * Attach a targeted Equipment to a targeted creature.
     * Both the Equipment and creature are explicit targets (not the source).
     */
    fun AttachTargetEquipmentToCreature(
        equipmentTarget: EffectTarget,
        creatureTarget: EffectTarget
    ): Effect = com.wingedsheep.sdk.scripting.effects.AttachTargetEquipmentToCreatureEffect(
        equipmentTarget, creatureTarget
    )

    /**
     * Attach an Aura/Equipment already on the battlefield to **another** permanent matching
     * [hostFilter] that the controller chooses at resolution (not targeted), restricted to hosts it
     * can legally be attached to — "Attach target Aura attached to a creature to another creature"
     * (Autumn-Tail, Kitsune Sage; Crown of the Ages). No legal host: nothing happens (CR 701.3b).
     * With [hostZone] the host is a card in that zone instead — "attach this Aura to another instant
     * card in a graveyard" (Spellweaver Volute).
     */
    fun AttachToChosenHost(
        attachment: EffectTarget,
        hostFilter: GameObjectFilter = GameObjectFilter.Creature,
        hostZone: Zone = Zone.BATTLEFIELD,
        playerHosts: Player? = null,
        random: Boolean = false,
        allowCurrentHost: Boolean = false
    ): Effect = com.wingedsheep.sdk.scripting.effects.AttachToChosenHostEffect(
        attachment, hostFilter, hostZone = hostZone, playerHosts = playerHosts, random = random,
        allowCurrentHost = allowCurrentHost
    )

    /**
     * Move every Aura/Equipment in the pipeline collection [from] onto **one** permanent matching
     * [hostFilter], chosen at resolution — one that all of them could legally be attached to, or
     * none of them move. "Attach all Auras enchanting target permanent to another permanent with
     * the same controller" (Glamer Spinners): gather `CardSource.AttachedTo(target, Aura)` first.
     */
    fun AttachAllToChosenHost(
        from: CollectionSlot,
        hostFilter: GameObjectFilter = GameObjectFilter.Creature
    ): Effect = com.wingedsheep.sdk.scripting.effects.AttachToChosenHostEffect(hostFilter = hostFilter, from = from.key)

    /**
     * "It loses its enchant ability and gains 'enchant [filter] put onto the battlefield with this
     * Aura' … attach this Aura to it" — the reanimation-Aura sentence (Animate Dead). Replaces the
     * source Aura's enchant restriction with "the objects in [from] that match [filter]" and attaches
     * it to the first one it legally can. See [com.wingedsheep.sdk.scripting.effects.EnchantPutOntoBattlefieldEffect].
     */
    fun EnchantPutOntoBattlefield(
        from: CollectionSlot,
        filter: GameObjectFilter = GameObjectFilter.Creature,
        keepRestriction: Boolean = false,
    ): Effect = com.wingedsheep.sdk.scripting.effects.EnchantPutOntoBattlefieldEffect(from.key, filter, keepRestriction)

    /**
     * "It becomes an Aura with enchant [enchant] … attach it to [attachTo]" — the source permanent
     * becomes an Aura (keeping its other abilities) and attaches to [attachTo] if it legally can;
     * otherwise it is left an unattached Aura for the state-based action (the Fate Reforged "Form"
     * cycle). See [com.wingedsheep.sdk.scripting.effects.BecomeAuraEffect].
     */
    fun BecomeAura(
        enchant: GameObjectFilter,
        attachTo: EffectTarget? = null,
        endCost: ManaCost? = null
    ): Effect = com.wingedsheep.sdk.scripting.effects.BecomeAuraEffect(enchant, attachTo, endCost)

    /**
     * Unattach an Aura/Equipment from its host without moving zones (CR 701.3d). No-op if [target]
     * isn't currently attached. Inverse of [AttachEquipment] — e.g. Stolen Uniform's "unattach it".
     */
    fun UnattachEquipment(target: EffectTarget = EffectTarget.Self): Effect =
        com.wingedsheep.sdk.scripting.effects.UnattachEquipmentEffect(target)

    /**
     * Put a targeted Aura or Equipment card onto the battlefield attached to a permanent the
     * controller chooses at resolution (default: a creature you control). Works for both
     * Auras and Equipment; the host is chosen, not targeted (One Last Job).
     */
    fun PutOntoBattlefieldAttachedToChosen(
        target: EffectTarget,
        hostFilter: com.wingedsheep.sdk.scripting.GameObjectFilter =
            com.wingedsheep.sdk.scripting.GameObjectFilter.Creature.youControl(),
        chooser: com.wingedsheep.sdk.scripting.effects.Chooser =
            com.wingedsheep.sdk.scripting.effects.Chooser.Controller,
    ): Effect = com.wingedsheep.sdk.scripting.effects.PutOntoBattlefieldAttachedToChosenEffect(
        target, hostFilter, chooser
    )

    // =========================================================================
    // Transform & Face-Down Effects
    // =========================================================================

    /** Transform a double-faced permanent (CR 701.28) — "transform this creature". */
    fun Transform(target: EffectTarget = EffectTarget.Self): Effect = com.wingedsheep.sdk.scripting.effects.TransformEffect(target)

    /** Flip a flip-card permanent (CR 710) — "flip this creature". One-way; keeps mana cost and colour. */
    fun Flip(target: EffectTarget = EffectTarget.Self): Effect = com.wingedsheep.sdk.scripting.effects.FlipEffect(target)

    /**
     * "When this creature dies, return it to the battlefield flipped." The text names no controller, so
     * it enters under the control of the player whose trigger returns it (CR 110.2a), not its owner.
     */
    val ReturnSelfFromGraveyardFlipped: Effect =
        ReturnSelfFromZoneTransformedEffect(flipped = true, controllerOverride = EffectTarget.Controller)

    /** Turn a face-down permanent face up (Break Open). */
    fun TurnFaceUp(target: EffectTarget): Effect = com.wingedsheep.sdk.scripting.effects.TurnFaceUpEffect(target)

    /**
     * Turn a permanent face down (Backslide). [characteristics] are what it has while face down beyond
     * a plain 2/2: "it's a 2/2 Cyberman artifact creature" (Cyber Conversion).
     */
    fun TurnFaceDown(target: EffectTarget, characteristics: com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics? = null): Effect =
        com.wingedsheep.sdk.scripting.effects.TurnFaceDownEffect(target, characteristics)

    // =========================================================================
    // Animate & Become Effects
    // =========================================================================

    /**
     * [target] becomes an artifact with [cardTypes] / [subtypes] / [colors] (each `null` = keep the
     * existing ones), optionally losing all other abilities, renamed to [name], and gaining
     * [grantedAbility] / [grantedStaticAbilities] — "becomes a Treasure artifact with '…' and loses
     * all other card types and abilities" (Ultima, Origin of Oblivion; The Irencrag).
     */
    fun BecomeArtifact(
        target: EffectTarget,
        cardTypes: Set<String>? = setOf("ARTIFACT"),
        subtypes: Set<String>? = emptySet(),
        colors: Set<Color>? = emptySet(),
        loseAllAbilities: Boolean = true,
        name: String? = null,
        grantedAbility: ActivatedAbility? = null,
        grantedStaticAbilities: List<StaticAbility> = emptyList(),
        duration: Duration = Duration.Permanent
    ): Effect = com.wingedsheep.sdk.scripting.effects.BecomeArtifactEffect(
        target, cardTypes, subtypes, colors, loseAllAbilities, name, grantedAbility, grantedStaticAbilities, duration
    )

    /**
     * Target land becomes an X/Y creature until end of turn. It's still a land.
     */
    fun AnimateLand(
        target: EffectTarget,
        power: Int = 1,
        toughness: Int = 1,
        duration: Duration = Duration.EndOfTurn
    ): Effect = AnimateLandEffect(target, power, toughness, duration)

    /**
     * One-shot: animate every permanent matching [filter] into a creature for [duration], setting
     * each one's base power and toughness to [power]/[toughness] (each a [DynamicAmount] evaluated
     * per affected permanent — e.g. `DynamicAmounts.manaValueOf(self)` for "P/T equal to its mana
     * value") and (by default) stripping all of its abilities. The affected set is captured once at
     * resolution (CR 611.2c). Companion to expressing the same effect continuously via group statics
     * — use this for the "this effect continues until end of turn" linger (Titania's Song) when the
     * source permanent leaves.
     */
    fun MassAnimate(
        filter: com.wingedsheep.sdk.scripting.GameObjectFilter,
        power: com.wingedsheep.sdk.scripting.values.DynamicAmount,
        toughness: com.wingedsheep.sdk.scripting.values.DynamicAmount,
        loseAllAbilities: Boolean = true,
        duration: Duration = Duration.EndOfTurn
    ): Effect = com.wingedsheep.sdk.scripting.effects.MassAnimateEffect(
        filter, power, toughness, loseAllAbilities, duration
    )

    /**
     * Earthbend N (TLA keyword action) — target land becomes a 0/0 creature-land
     * with haste, get N +1/+1 counters, and gains a triggered ability:
     * "When this dies or is exiled, return it to the battlefield tapped."
     *
     * Modeled as data — no new keyword. The return clause is a single granted
     * self-trigger on `from = BATTLEFIELD, to = null` (any leave). At resolution,
     * two zone-gated [MoveToZoneEffect]s run in sequence: one tries to move the
     * card from the graveyard back to the battlefield, the other from exile.
     * For non-grave/exile leaves (hand bounce, library shuffle), both branches
     * skip via `MoveToZoneEffect.fromZone` and the trigger resolves as a no-op,
     * matching the printed "When it dies or is exiled" reading in practice.
     *
     * Folding into a single grant keeps the FE active-effects badges quiet —
     * one "Granted Ability" tile while the land is earthbended, not two.
     */
    fun Earthbend(amount: Int, target: EffectTarget): Effect =
        CompositeEffect(listOf(
            AnimateLandEffect(target, 0, 0, Duration.Permanent),
            GrantKeywordEffect(Keyword.HASTE, target, Duration.Permanent),
            AddCountersEffect(CounterType.PLUS_ONE_PLUS_ONE, amount, target),
            GrantTriggeredAbilityEffect(earthbendReturnTapped(), target, Duration.Permanent),
            // CR 701.66b: earthbending fires "whenever you earthbend" once the effect resolves.
            EmitBendEventEffect(BendType.EARTH),
        ))

    /**
     * Earthbend with a dynamic counter count — "Earthbend X, where X is …"
     * (Rockalanche: X = the number of Forests you control). Identical in shape to the
     * fixed [Earthbend], but X is resolved at resolution time from [amount] via
     * [AddDynamicCountersEffect].
     */
    fun Earthbend(amount: DynamicAmount, target: EffectTarget): Effect =
        CompositeEffect(listOf(
            AnimateLandEffect(target, 0, 0, Duration.Permanent),
            GrantKeywordEffect(Keyword.HASTE, target, Duration.Permanent),
            AddDynamicCountersEffect(CounterType.PLUS_ONE_PLUS_ONE, amount, target),
            GrantTriggeredAbilityEffect(earthbendReturnTapped(), target, Duration.Permanent),
            // CR 701.66b: earthbending fires "whenever you earthbend" once the effect resolves.
            EmitBendEventEffect(BendType.EARTH),
        ))

    /**
     * The shared "When this dies or is exiled, return it to the battlefield tapped"
     * self-trigger granted by every earthbend. Single grant on any battlefield-leave,
     * gated to the graveyard then exile zones so non-grave/exile leaves resolve as a
     * no-op (matching the printed "When it dies or is exiled" reading). Keyword-scoped id, like
     * the other keyword-synthesized triggers: every earthbend grants the same ability.
     */
    private fun earthbendReturnTapped(): TriggeredAbility =
        TriggeredAbility.create(
            id = AbilityId("earthbend_return_tapped"),
            trigger = EventPattern.ZoneChangeEvent(from = Zone.BATTLEFIELD, to = null),
            binding = TriggerBinding.SELF,
            effect = CompositeEffect(listOf(
                MoveToZoneEffect(
                    target = EffectTarget.Self,
                    destination = Zone.BATTLEFIELD,
                    placement = ZonePlacement.Tapped,
                    fromZone = Zone.GRAVEYARD
                ),
                MoveToZoneEffect(
                    target = EffectTarget.Self,
                    destination = Zone.BATTLEFIELD,
                    placement = ZonePlacement.Tapped,
                    fromZone = Zone.EXILE
                ),
            )),
            descriptionOverride = "When this dies or is exiled, return it to the battlefield tapped."
        )

    /**
     * Grant Firebending N (Avatar: The Last Airbender, CR 702.189) to a target creature until end
     * of turn (or another [duration]) — "Target creature you control gains firebending 4 until end
     * of turn." (Fire Nation Palace).
     *
     * Firebending has no engine handler: the printed keyword is "display keyword ability + an
     * attack-triggered combat-duration [AddManaEffect]". So the grant reuses that *exact* attack
     * trigger ([firebendingAttackTrigger]) via [GrantTriggeredAbilityEffect] — the granted instance
     * functions identically to the printed one, adding N {R} (kept through combat, discarded when
     * combat ends) whenever the affected creature attacks while the grant is live.
     */
    fun GrantFirebending(
        n: Int,
        target: EffectTarget,
        duration: Duration = Duration.EndOfTurn
    ): Effect = GrantTriggeredAbilityEffect(firebendingAttackTrigger(n), target, duration)

    /**
     * Endure N (CR 701.63) — *"that permanent's controller creates an N/N white Spirit creature
     * token **unless** they put N +1/+1 counters on that permanent."*
     *
     * Modeled as data — no new keyword. "Endure N" never appears in a card's
     * keyword line; it is always the effect of a triggered or activated ability
     * ("Whenever this attacks, endure 2"), so it composes the two existing
     * halves: an [AddDynamicCountersEffect] on the enduring permanent and a
     * single N/N white Spirit [CreateTokenEffect].
     *
     * **A gate, not a modal — and the distinction is load-bearing.** Endure is a keyword *action*
     * (CR 701.63, the 701 series), not a modal ability: its printed rule is "creates a token
     * unless they put counters on it", which is a consent gate whose decision is made **as the
     * effect is applied**, i.e. on resolution. This was a [ModalEffect.chooseOne] until it was
     * found to be wrong: [com.wingedsheep.engine.event.TriggerProcessor] intercepts a *top-level*
     * `ModalEffect` on a triggered ability and runs CR 603.3c mode selection **as the ability is
     * put onto the stack**, which is correct for a genuinely modal ability and wrong here. Every
     * endure card whose ability is a plain `triggeredAbility { effect = Effects.Endure(n) }` was
     * therefore locking the choice in at trigger-announce time — so an opponent who killed the
     * creature in response saw the decision already made, instead of the controller switching to
     * the Spirit. (The activated-ability and nested-effect users were unaffected: a modal nested
     * inside another effect already falls through to the resolution-time picker.)
     *
     * [Fabricate][com.wingedsheep.sdk.scripting.Fabricate] is the same shape for the same reason.
     * The polarity follows the printed rule: the counters are the "may", the Spirit is the
     * "unless".
     *
     * The Spirit carries no `imageUri`: its art comes from the token art registry, keyed by the
     * set the enduring card was printed in (Tarkir: Dragonstorm prints 1/1, 2/2, 3/3 and X/X
     * Spirits), so a reprint mints its own set's token rather than one baked into the SDK.
     *
     * @param amount N — [DynamicAmount.Fixed] for "endure 2",
     *   [DynamicAmount.XValue] for "endures X" (Krumar Initiate), or any other
     *   dynamic value (Warden of the Grove endures "the number of counters on
     *   this creature").
     * @param target the permanent that endures. Defaults to [EffectTarget.Self]
     *   ("it"/"this creature endures"); cards like Warden of the Grove endure the
     *   triggering creature, so pass [EffectTarget.TriggeringEntity].
     */
    fun Endure(
        amount: DynamicAmount,
        target: EffectTarget = EffectTarget.Self
    ): Effect {
        val description = "Put ${amount.description} +1/+1 counter(s) on ${target.description}. " +
            "If you don't, create a ${amount.description}/${amount.description} white Spirit " +
            "creature token."
        val endure = Effects.May(
            effect = AddDynamicCountersEffect(CounterType.PLUS_ONE_PLUS_ONE, amount, target),
            otherwise = CreateTokenEffect(
                templateSource = TokenTemplateSource.NOT_PRINTED,
                count = DynamicAmount.Fixed(1),
                power = 0,
                toughness = 0,
                colors = setOf(Color.WHITE),
                creatureTypes = setOf("Spirit"),
                dynamicPower = amount,
                dynamicToughness = amount
            ),
            choiceLabels = ChoiceLabels(
                prompt = "Endure {n}",
                yes = "{n} +1/+1 counter{s}",
                yesDetail = "on ${target.description}",
                no = "{n}/{n} Spirit token",
                noDetail = "a white Spirit creature",
                amount = amount
            ),
            descriptionOverride = description
        )
        // CR 701.63b — endure 0 does nothing: no counters, no 0/0 Spirit, no question. Only an
        // amount that could come out as 0 at resolution ("endures X") needs the guard.
        if (amount is DynamicAmount.Fixed && amount.amount > 0) return endure
        return If(
            Conditions.CompareAmounts(amount, ComparisonOperator.GT, 0),
            endure,
            descriptionOverride = description
        )
    }

    /** Endure N with a fixed [amount] — sugar for `Endure(DynamicAmount.Fixed(amount), target)`. */
    fun Endure(amount: Int, target: EffectTarget = EffectTarget.Self): Effect =
        Endure(DynamicAmount.Fixed(amount), target)

    /**
     * Target permanent becomes a creature with specified characteristics, with a **dynamic** base
     * power/toughness. More general than AnimateLand — can remove types, grant keywords, set
     * subtypes, change color. The base P/T amounts are evaluated once when the effect resolves
     * (CR 613.4c) — e.g. `DynamicAmount.Add(XValue, Fixed(1))` for Fractalize's "X plus 1" Fractal.
     *
     * Pass [dynamicPower] / [dynamicToughness] (both or neither) when the animated permanent gains a
     * **characteristic-defining P/T that keeps recomputing** rather than a value frozen at
     * resolution — "it gains 'This creature's power and toughness are each equal to the number of
     * lands you control'" (Beorn's Hospitality). Those amounts are re-evaluated at Layer 7b on every
     * projection, with the animating source's controller as `you`; [power]/[toughness] then serve
     * only as the rules-text display. [BecomeCreatureWithManaValueStats] is the pre-baked
     * "equal to its mana value" case.
     */
    fun BecomeCreature(
        target: EffectTarget = EffectTarget.Self,
        power: DynamicAmount,
        toughness: DynamicAmount,
        keywords: Set<Keyword> = emptySet(),
        creatureTypes: Set<String> = emptySet(),
        removeTypes: Set<String> = emptySet(),
        addTypes: Set<String> = emptySet(),
        colors: Set<String>? = null,
        imageUri: String? = null,
        duration: Duration = Duration.EndOfTurn,
        dynamicPower: DynamicAmount? = null,
        dynamicToughness: DynamicAmount? = null,
        removeSubtypes: Set<String> = emptySet()
    ): Effect = BecomeCreatureEffect(
        target, power, toughness, keywords, creatureTypes, removeTypes, addTypes, colors, imageUri,
        duration, dynamicPower, dynamicToughness, removeSubtypes
    )

    /** Fixed-P/T sugar for [BecomeCreature] — Sarkhan's "4/4 Dragon" and similar constant animates. */
    fun BecomeCreature(
        target: EffectTarget = EffectTarget.Self,
        power: Int,
        toughness: Int,
        keywords: Set<Keyword> = emptySet(),
        creatureTypes: Set<String> = emptySet(),
        removeTypes: Set<String> = emptySet(),
        addTypes: Set<String> = emptySet(),
        colors: Set<String>? = null,
        imageUri: String? = null,
        duration: Duration = Duration.EndOfTurn,
        removeSubtypes: Set<String> = emptySet()
    ): Effect = BecomeCreatureEffect(
        target, DynamicAmount.Fixed(power), DynamicAmount.Fixed(toughness),
        keywords, creatureTypes, removeTypes, addTypes, colors, imageUri, duration,
        removeSubtypes = removeSubtypes,
    )

    /**
     * [target] becomes a creature whose base power and toughness are each equal to **its own mana
     * value**, recomputed continuously at projection (Layer 7b dynamic). The single-target,
     * configurable-duration companion to [MassAnimate].
     *
     * Used by Xenic Poltergeist: "Until your next upkeep, target noncreature artifact becomes an
     * artifact creature with power and toughness each equal to its mana value" —
     * `addTypes = setOf("ARTIFACT")`, `duration = Duration.UntilYourNextUpkeep`. The animated
     * permanent keeps its existing types (the artifact stays an artifact); CREATURE is always added.
     */
    fun BecomeCreatureWithManaValueStats(
        target: EffectTarget,
        addTypes: Set<String> = emptySet(),
        keywords: Set<Keyword> = emptySet(),
        creatureTypes: Set<String> = emptySet(),
        duration: Duration = Duration.EndOfTurn
    ): Effect {
        val manaValue = DynamicAmount.EntityProperty(
            entity = com.wingedsheep.sdk.scripting.targets.EffectTarget.AffectedEntity,
            numericProperty = com.wingedsheep.sdk.scripting.values.EntityNumericProperty.ManaValue
        )
        return BecomeCreatureEffect(
            target = target,
            power = DynamicAmount.Fixed(0),
            toughness = DynamicAmount.Fixed(0),
            keywords = keywords,
            creatureTypes = creatureTypes,
            addTypes = addTypes,
            duration = duration,
            dynamicPower = manaValue,
            dynamicToughness = manaValue
        )
    }

    /**
     * Target permanent becomes saddled until end of turn (CR 702.171b) — the resolving effect of
     * a Saddle ability. Defaults to the source, since Saddle always saddles its own permanent.
     */
    fun BecomeSaddled(target: EffectTarget = EffectTarget.Self): Effect =
        BecomeSaddledEffect(target)

    /**
     * [target] becomes solved (CR 719.3b) — the resolving effect of a Case's "To solve" trigger.
     * Defaults to the source, since a Case always solves itself. Authored through
     * [com.wingedsheep.sdk.dsl.CardBuilder.toSolve] rather than called directly on a Case.
     */
    fun BecomeSolved(target: EffectTarget = EffectTarget.Self): Effect =
        BecomeSolvedEffect(target)

    /**
     * "You may activate loyalty abilities of [target] twice this turn rather than only once"
     * (Kaito, Dancing Shadow) — see
     * [com.wingedsheep.sdk.scripting.effects.AllowLoyaltyActivationsThisTurnEffect]. Not additive
     * with a second grant or with Oath of Teferi.
     */
    fun AllowLoyaltyActivationsThisTurn(times: Int = 2, target: EffectTarget = EffectTarget.Self): Effect =
        AllowLoyaltyActivationsThisTurnEffect(target, times)

    /** Add uses of this loyalty ability for its controller, without unlocking other abilities. */
    fun AdditionalUsesOfThisLoyaltyAbility(times: Int): Effect =
        AllowLoyaltyActivationsThisTurnEffect(times = times, additionalUsesOfThisAbility = true)

    /**
     * Target permanent becomes renowned (CR 702.112b) — the designation half of renown. Sticky
     * and one-way; see [com.wingedsheep.sdk.scripting.effects.BecomeRenownedEffect].
     */
    fun BecomeRenowned(target: EffectTarget = EffectTarget.Self): Effect =
        BecomeRenownedEffect(target)

    /**
     * Target permanent becomes monstrous (CR 701.37b). Sticky and one-way; see
     * [com.wingedsheep.sdk.scripting.effects.BecomeMonstrousEffect]. Cards write [Monstrosity].
     * [x] is the "monstrosity X" value its becomes-monstrous triggers read back (CR 701.37c).
     */
    fun BecomeMonstrous(target: EffectTarget = EffectTarget.Self, x: DynamicAmount? = null): Effect =
        BecomeMonstrousEffect(target, x)

    /**
     * "Monstrosity N" (CR 701.37a): "If this permanent isn't monstrous, put N +1/+1 counters on it
     * and it becomes monstrous." The resolving effect of an activated ability such as
     * `{3}{B}{B}: Monstrosity 3.` The monstrous check happens at resolution, so activating it
     * again while the first activation is on the stack does nothing once the first resolves.
     */
    fun Monstrosity(n: Int): Effect = Monstrosity(DynamicAmount.Fixed(n))

    /**
     * "Monstrosity X" — [amount] is usually [DynamicAmount.XValue], the X paid in the ability's
     * cost (Domesticated Hydra). A permanent still becomes monstrous when X is 0. A non-fixed
     * [amount] is also the X the permanent's "when this becomes monstrous" triggers read as their
     * own [DynamicAmount.XValue] (CR 701.37c — Hydra Broodmaster's "create X X/X tokens").
     */
    fun Monstrosity(amount: DynamicAmount): Effect {
        val counters = (amount as? DynamicAmount.Fixed)?.amount
        val counterText = when (counters) {
            null -> "X +1/+1 counters"
            1 -> "a +1/+1 counter"
            else -> "$counters +1/+1 counters"
        }
        return If(
            condition = Conditions.Not(Conditions.SourceIsMonstrous),
            then = AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, amount, EffectTarget.Self) then
                BecomeMonstrous(EffectTarget.Self, x = amount.takeUnless { counters != null }),
            descriptionOverride = "Monstrosity ${counters ?: "X"}. (If this creature isn't monstrous, " +
                "put $counterText on it and it becomes monstrous.)",
        )
    }

    /**
     * [target] becomes prepared (Secrets of Strixhaven). The target must be a PREPARE-layout
     * permanent; becoming prepared creates a castable copy of its prepare spell in exile. A
     * creature that is already prepared does not re-prepare. Defaults to the source.
     */
    fun BecomePrepared(target: EffectTarget = EffectTarget.Self): Effect =
        BecomePreparedEffect(target)

    /**
     * [target] becomes unprepared (Secrets of Strixhaven) — the inverse of [BecomePrepared]. Strips
     * the target's prepared status and removes the cast-from-exile permission for its exile
     * prepare-spell copy. A creature that isn't prepared is unaffected. Defaults to the source.
     */
    fun Unprepare(target: EffectTarget = EffectTarget.Self): Effect =
        UnprepareEffect(target)

    /**
     * Each permanent matching [filter] becomes a copy of [target].
     *
     * Used by Mirrorform ("Each nonland permanent you control becomes a copy of
     * target non-Aura permanent"). Copies printable/copiable characteristics only
     * (Rule 707) — counters, tapped state, and attached auras/equipment stay put.
     *
     * Pass [duration] = [Duration.EndOfTurn] for "until end of turn" copies that revert at
     * cleanup, and [excludeTarget] = true for "each **other** … becomes a copy of that …"
     * wordings where the copy source keeps its own identity (Naga Fleshcrafter's renew).
     *
     * Pass [affected] (another [EffectTarget], e.g. a second `ContextTarget`) for the
     * single-permanent "target permanent A becomes a copy of target permanent B" shape
     * (Fleeting Reflection) — then only that one resolved permanent becomes a copy of [target],
     * and [filter] / [excludeTarget] are ignored.
     *
     * Pass [sourceRead] = [com.wingedsheep.sdk.scripting.effects.CopySourceRead.ANY_ZONE] to let the
     * copy *source* ([target]) live outside the battlefield — its copiable characteristics are read
     * wherever it currently is (Lazav, Familiar Stranger: "become a copy of that [exiled] card"), or
     * [com.wingedsheep.sdk.scripting.effects.CopySourceRead.CARD] for "a copy of that card" naming
     * the card in its new zone rather than the permanent it was (Lazav, Dimir Mastermind).
     *
     * Pass [exceptions] for the "except …" half of the copy (CR 707.9) — name, added or removed
     * types, added keywords, base P/T, colors. See
     * [com.wingedsheep.sdk.scripting.effects.CopyExceptions]; it's the same vocabulary the
     * token-copy path uses.
     */
    fun EachPermanentBecomesCopyOfTarget(
        target: EffectTarget,
        filter: GroupFilter = GroupFilter(
            com.wingedsheep.sdk.scripting.GameObjectFilter.NonlandPermanent.youControl()
        ),
        duration: Duration = Duration.Permanent,
        excludeTarget: Boolean = false,
        affected: EffectTarget? = null,
        sourceRead: com.wingedsheep.sdk.scripting.effects.CopySourceRead =
            com.wingedsheep.sdk.scripting.effects.CopySourceRead.PERMANENT,
        exceptions: com.wingedsheep.sdk.scripting.effects.CopyExceptions =
            com.wingedsheep.sdk.scripting.effects.CopyExceptions.None,
        retainActivatingAbility: Boolean = false,
    ): Effect = EachPermanentBecomesCopyOfTargetEffect(
        target = target,
        filter = filter,
        duration = duration,
        excludeTarget = excludeTarget,
        affected = affected,
        sourceRead = sourceRead,
        exceptions = exceptions,
        retainActivatingAbility = retainActivatingAbility,
    )

    // =========================================================================
    // Pipeline Targeting
    // =========================================================================

    /**
     * Select a target during effect resolution (mid-pipeline).
     * The selected target IDs are stored in a named collection for use by
     * subsequent pipeline effects via [EffectTarget.PipelineTarget].
     */
    fun SelectTarget(requirement: TargetRequirement, storeAs: String = "pipelineTarget"): Effect =
        SelectTargetEffect(requirement, storeAs)

    /**
     * Evaluate a dynamic amount once and store it under [name] in pipeline `storedNumbers`.
     * Later effects in the same composite can read it via
     * [DynamicAmount.VariableReference] — useful when a value (e.g., an X derived from
     * creature powers) must be frozen before sub-effects alter projected state.
     */
    fun StoreNumber(name: String, amount: DynamicAmount): Effect =
        com.wingedsheep.sdk.scripting.effects.StoreNumberEffect(name, amount)

    /**
     * "one of those [spellFilter] spells [caster] cast this turn": the controller picks one, and
     * the damage it dealt this turn is stored as [storeDamageDealtAs] for
     * [DynamicAmount.VariableReference] (Backdraft). See
     * [com.wingedsheep.sdk.scripting.effects.ChooseSpellCastThisTurnEffect].
     */
    fun ChooseSpellCastThisTurn(
        caster: EffectTarget,
        spellFilter: com.wingedsheep.sdk.scripting.GameObjectFilter,
        storeDamageDealtAs: String,
    ): Effect = com.wingedsheep.sdk.scripting.effects.ChooseSpellCastThisTurnEffect(caster, spellFilter, storeDamageDealtAs)

    /**
     * Generic pipeline step: choose an option from a set (creature type, color, etc.)
     * and store the result in EffectContext.chosenValues[storeAs].
     */
    fun ChooseOption(
        optionType: OptionType,
        storeAs: String = "chosenOption",
        prompt: String? = null,
        excludedOptions: List<String> = emptyList()
    ): Effect = ChooseOptionEffect(optionType, storeAs, prompt, excludedOptions)

    /**
     * "Note a creature type that hasn't been noted for this <source>."
     *
     * Pairs the choice (creature type, source's already-noted types excluded) with persistence
     * on the source permanent. After resolution: chosen type is in `chosenValues[storeAs]` for
     * downstream pipeline steps AND appended to the source's `NotedCreatureTypesComponent`.
     */
    fun NoteCreatureType(
        storeAs: String = "notedType",
        prompt: String? = null,
        options: List<String> = emptyList(),
        amongTypesOf: EffectTarget.SingleEntity? = null,
    ): Effect = NoteCreatureTypeEffect(storeAs, prompt, options, amongTypesOf = amongTypesOf)

    /**
     * "Secretly choose Human, Merfolk, or Goblin." (A Killer Among Us)
     *
     * The hidden-information sibling of [NoteCreatureType]: the chosen type is noted on the source
     * permanent the same way, but only the player who chose it can see it, and only they can later
     * publish it by paying [Costs.RevealNotedCreatureType]. Pass [options] to narrow the choice to
     * a named handful; leave it empty for "secretly choose a creature type".
     */
    fun SecretlyChooseCreatureType(
        options: List<String> = emptyList(),
        storeAs: String = "notedType",
        prompt: String? = null
    ): Effect = NoteCreatureTypeEffect(storeAs, prompt, options, secret = true)

    /** The five basic land card names, excluded by "name a card other than a basic land card name" effects. */
    private val BASIC_LAND_CARD_NAMES = listOf("Plains", "Island", "Swamp", "Mountain", "Forest")

    /**
     * Name a card. The chosen name is stored in `chosenValues[storeAs]`; match cards
     * against it later with [com.wingedsheep.sdk.scripting.filters.unified.GameObjectFilter.namedFromVariable].
     * Used by "name a card …" effects (Desperate Research).
     *
     * @param excludeBasicLandNames When true, the five basic land card names are not
     *   offered ("other than a basic land card name").
     * @param pool Which registered names are offered — [CardNamePool.NONLAND] for "choose a
     *   nonland card name" (Cranial Extraction), [CardNamePool.LAND] for "a land card name".
     * @param chooser Who names the card — the controller, or e.g.
     *   [Chooser.TargetPlayer] for "target player chooses a
     *   card name" (Petra Sphinx).
     */
    fun ChooseCardName(
        storeAs: String = "chosenCardName",
        prompt: String? = null,
        excludeBasicLandNames: Boolean = false,
        pool: CardNamePool = CardNamePool.ANY,
        chooser: Chooser = Chooser.Controller,
        recordOnSource: Boolean = false,
        sourceSlot: com.wingedsheep.sdk.scripting.ChoiceSlot? = null
    ): Effect = ChooseOptionEffect(
        sourceSlot = sourceSlot,
        optionType = OptionType.CARD_NAME,
        storeAs = storeAs,
        prompt = prompt,
        excludedOptions = if (excludeBasicLandNames) BASIC_LAND_CARD_NAMES else emptyList(),
        cardNamePool = pool,
        chooser = chooser,
        recordOnSource = recordOnSource
    )

    /**
     * Capture the name of the first card in stored collection [from] into
     * `chosenValues[storeAs]`. The "choose a card, then act on cards with that name"
     * counterpart to [ChooseCardName] (Lobotomy).
     */
    fun StoreCardName(from: String, storeAs: String = "chosenCardName"): Effect =
        com.wingedsheep.sdk.scripting.effects.StoreCardNameEffect(from, storeAs)

    /**
     * Choose a creature type. Creatures of the chosen type get +X/+Y until end of turn,
     * optionally gaining a keyword.
     */
    fun ChooseCreatureTypeModifyStats(
        powerModifier: DynamicAmount,
        toughnessModifier: DynamicAmount,
        duration: Duration = Duration.EndOfTurn,
        grantKeyword: Keyword? = null
    ): Effect = CreatureTypePatterns.chooseCreatureTypeModifyStats(powerModifier, toughnessModifier, duration, grantKeyword)

    /**
     * Choose a creature type. Creatures of the chosen type get +X/+Y until end of turn,
     * optionally gaining a keyword. Convenience overload with Int values.
     */
    fun ChooseCreatureTypeModifyStats(
        powerModifier: Int,
        toughnessModifier: Int,
        duration: Duration = Duration.EndOfTurn,
        grantKeyword: Keyword? = null
    ): Effect = CreatureTypePatterns.chooseCreatureTypeModifyStats(
        DynamicAmount.Fixed(powerModifier), DynamicAmount.Fixed(toughnessModifier), duration, grantKeyword
    )

    // =========================================================================
    // Chain Copy Effects
    // =========================================================================

    /**
     * "[action]. Then [offerTo] may [copyCost] to copy this spell and may choose a new target for
     * that copy." — Onslaught's Chain of X cycle. The copy offered is a real copy of the resolving
     * spell (it chains again), targeted by [copyTarget].
     *
     * ```kotlin
     * val t = target(TargetFilter.NoncreaturePermanent)
     * effect = Effects.ChainCopy(Effects.Destroy(t), t, CopyRecipient.TARGET_CONTROLLER, copyTarget = permanent)
     * ```
     */
    fun ChainCopy(
        action: Effect,
        target: EffectTarget,
        offerTo: CopyRecipient,
        copyTarget: TargetRequirement,
        copyCost: PayCost? = null
    ): Effect = ChainCopyEffect(
        action = action,
        target = target,
        copyRecipient = offerTo,
        copyCost = copyCost,
        copyTargetRequirement = copyTarget
    )

    // =========================================================================
    // Forage
    // =========================================================================

    /**
     * Signal that a forage was taken (CR 701.59a) so "Whenever you forage" triggers fire.
     *
     * `Patterns.Mechanic.forage` already appends this to each of its modes — a card writing the
     * keyword action through that facade needs nothing. Reach for it directly only when spelling a
     * forage some other way.
     */
    fun Foraged(): Effect = ForagedEffect

    // =========================================================================
    // Spell Keyword Grants
    // =========================================================================

    /**
     * Grant a keyword to spells of a certain type that the controller casts.
     * Used for emblems like "Instant and sorcery spells you cast have storm."
     */
    fun GrantSpellKeyword(
        keyword: com.wingedsheep.sdk.core.Keyword,
        spellFilter: com.wingedsheep.sdk.scripting.GameObjectFilter
    ): Effect = GrantSpellKeywordEffect(keyword, spellFilter)

    /**
     * Spells matching [spellFilter] that [target] casts can't be countered for [duration].
     * Used for Domri, Anarch of Bolas's +1 ("Creature spells you cast this turn can't be countered.").
     * With [counteredBy], only counters from spells matching it are stopped — Autumn's Veil's
     * "can't be countered by blue or black spells this turn".
     */
    fun GrantSpellsCantBeCountered(
        target: com.wingedsheep.sdk.scripting.targets.EffectTarget = com.wingedsheep.sdk.scripting.targets.EffectTarget.Controller,
        spellFilter: com.wingedsheep.sdk.scripting.GameObjectFilter = com.wingedsheep.sdk.scripting.GameObjectFilter.Creature,
        duration: com.wingedsheep.sdk.scripting.Duration = com.wingedsheep.sdk.scripting.Duration.EndOfTurn,
        counteredBy: com.wingedsheep.sdk.scripting.GameObjectFilter? = null
    ): Effect = GrantSpellsCantBeCounteredEffect(target, spellFilter, duration, counteredBy)

    /**
     * [target] may cast spells matching [spellFilter] as though they had flash for [duration].
     * Used for Borne Upon a Wind ("You may cast spells this turn as though they had flash.").
     * Sibling of the permanent-static [com.wingedsheep.sdk.scripting.GrantFlashToSpellType], which
     * lives on a battlefield permanent. Both are read by the cast-legality check; this Effect
     * survives the source spell leaving the stack and the static survives its source's static lifetime.
     */
    fun GrantFlashToSpells(
        target: com.wingedsheep.sdk.scripting.targets.EffectTarget = com.wingedsheep.sdk.scripting.targets.EffectTarget.Controller,
        spellFilter: com.wingedsheep.sdk.scripting.GameObjectFilter = com.wingedsheep.sdk.scripting.GameObjectFilter.Any,
        duration: com.wingedsheep.sdk.scripting.Duration = com.wingedsheep.sdk.scripting.Duration.EndOfTurn
    ): Effect = GrantFlashToSpellsEffect(target, spellFilter, duration)

    /**
     * "The next [spellFilter] spell you cast this turn can be cast as though it had flash" (Quicken,
     * Savage Summoning) — a one-shot [GrantFlashToSpellsEffect] (`Duration.NextUse`) spent by the
     * next matching spell you cast this turn, whether or not that spell needed flash.
     */
    fun GrantFlashToNextSpell(
        spellFilter: com.wingedsheep.sdk.scripting.GameObjectFilter = com.wingedsheep.sdk.scripting.GameObjectFilter.Any
    ): Effect = flashForNext(spellFilter, com.wingedsheep.sdk.scripting.effects.FlashGrantScope.SPELLS_CAST)

    /**
     * "The next [cardFilter] card you play this turn can be played as though it had flash" (Scout's
     * Warning) — [GrantFlashToNextSpell] for cards *played*: a matching land (Dryad Arbor) may also be
     * played at instant speed on your own turn, and playing or casting a matching card spends it.
     */
    fun GrantFlashToNextCardPlayed(
        cardFilter: com.wingedsheep.sdk.scripting.GameObjectFilter = com.wingedsheep.sdk.scripting.GameObjectFilter.Any
    ): Effect = flashForNext(cardFilter, com.wingedsheep.sdk.scripting.effects.FlashGrantScope.CARDS_PLAYED)

    private fun flashForNext(
        filter: com.wingedsheep.sdk.scripting.GameObjectFilter,
        scope: com.wingedsheep.sdk.scripting.effects.FlashGrantScope
    ): Effect = GrantFlashToSpellsEffect(
        spellFilter = filter,
        duration = com.wingedsheep.sdk.scripting.Duration.NextUse(
            if (filter == com.wingedsheep.sdk.scripting.GameObjectFilter.Any) "you ${scope.verb} a ${scope.noun}"
            else filter.description.let { d ->
                "you ${scope.verb} ${if (d.first().lowercaseChar() in "aeiou") "an" else "a"} $d ${scope.noun}"
            }
        ),
        scope = scope
    )
}
