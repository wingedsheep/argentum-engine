package com.wingedsheep.ai.engine.knowledge

import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.effects.BecomeArtifactEffect
import com.wingedsheep.sdk.scripting.effects.ConniveEffect
import com.wingedsheep.sdk.scripting.effects.CopyCollectionIntoCollectionEffect
import com.wingedsheep.sdk.scripting.effects.GrantSuspendEffect
import com.wingedsheep.sdk.scripting.effects.ShufflePileEffect
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.effects.BecomeAuraEffect
import com.wingedsheep.sdk.scripting.Goaded
import com.wingedsheep.sdk.scripting.conditions.AllConditions
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.conditions.AnyCondition
import com.wingedsheep.sdk.scripting.conditions.PlayerIs
import com.wingedsheep.sdk.scripting.effects.AddManaEffect
import com.wingedsheep.sdk.scripting.effects.AddManaEqualToManaCostEffect
import com.wingedsheep.sdk.scripting.effects.EmitBendEventEffect
import com.wingedsheep.sdk.scripting.effects.CopyForOtherPossibleTargetsEffect
import com.wingedsheep.sdk.scripting.effects.GrantPlayerProtectionEffect
import com.wingedsheep.sdk.scripting.effects.StorePlayerEffect
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.effects.AnimateLandEffect
import com.wingedsheep.sdk.scripting.effects.PayDynamicManaCostEffect
import com.wingedsheep.sdk.scripting.effects.SwapBlockingAssignmentsEffect
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.conditions.Compare
import com.wingedsheep.sdk.scripting.ReplaceDamageWith
import com.wingedsheep.sdk.scripting.effects.GrantReplacementEffectEffect
import com.wingedsheep.sdk.scripting.effects.Gate
import com.wingedsheep.sdk.scripting.effects.OpenLifeBidEffect
import com.wingedsheep.sdk.scripting.effects.ChangeSpellTargetEffect
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.AnimateLandGroup
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.AdditionalManaOnTap
import com.wingedsheep.sdk.scripting.AdditionalSourceTriggers
import com.wingedsheep.sdk.scripting.CanAttackDespiteDefender
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.conditions.EntityMatches
import com.wingedsheep.sdk.scripting.conditions.NotCondition
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.GrantProtectionFromCardType
import com.wingedsheep.sdk.scripting.GrantProtectionFromChosenColorToGroup
import com.wingedsheep.sdk.scripting.GrantProtectionFromControlledColors
import com.wingedsheep.sdk.scripting.GrantProtectionFromToGroup
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.SetEnchantedLandType
import com.wingedsheep.sdk.scripting.SetEnchantedLandTypeFromChosen
import com.wingedsheep.sdk.scripting.SetLandTypesForGroup
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantAttackOrBlockUnlessPay
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.MustBlockEachAttacker
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.SuppressTargetingKeywordForGroup
import com.wingedsheep.sdk.scripting.effects.ChainCopyEffect
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.RemoveKeywordStatic
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessDynamicStatic
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.PlayersCantActivateAbilities
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.RestrictSpellsCastPerTurn
import com.wingedsheep.sdk.scripting.GrantLandwalkOfChosenType
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.GrantStaticAbility
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.UntapSelfDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.RedirectDamage
import com.wingedsheep.sdk.scripting.RedirectZoneChange
import com.wingedsheep.sdk.scripting.RedirectZoneChangeWith
import com.wingedsheep.sdk.scripting.ReplacementEffect
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.BecomeCreatureEffect
import com.wingedsheep.sdk.scripting.effects.ChangeTargetEffect
import com.wingedsheep.sdk.scripting.effects.PutOntoBattlefieldAttachedToChosenEffect
import com.wingedsheep.sdk.scripting.effects.ChangeTriggeringObjectTargetsEffect
import com.wingedsheep.sdk.scripting.effects.ChooseActionEffect
import com.wingedsheep.sdk.scripting.effects.CompositeEffect
import com.wingedsheep.sdk.scripting.effects.ChoosePileEffect
import com.wingedsheep.sdk.scripting.effects.Chooser
import com.wingedsheep.sdk.scripting.effects.DrainLifeEffect
import com.wingedsheep.sdk.scripting.effects.DrawCardsEffect
import com.wingedsheep.sdk.scripting.effects.ForEachEffect
import com.wingedsheep.sdk.scripting.effects.GrantCantBeBlockedExceptByEffect
import com.wingedsheep.sdk.scripting.effects.GrantCantBeBlockedByChosenColorEffect
import com.wingedsheep.sdk.scripting.effects.SelectTargetEffect
import com.wingedsheep.sdk.scripting.effects.ConditionalOnCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SelectFromCollectionEffect
import com.wingedsheep.sdk.scripting.effects.ChooseOpponentForSourceEffect
import com.wingedsheep.sdk.scripting.effects.SelectionMode
import com.wingedsheep.sdk.scripting.effects.RemoveFromCombatEffect
import com.wingedsheep.sdk.scripting.effects.ReselectAttackDefenderEffect
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.effects.CantCastSpellsEffect
import com.wingedsheep.sdk.scripting.effects.ExchangeLifeAndStatEffect
import com.wingedsheep.sdk.scripting.effects.ExchangeLifeTotalsEffect
import com.wingedsheep.sdk.scripting.effects.SetLifeTotalEffect
import com.wingedsheep.sdk.scripting.effects.FlipCoinEffect
import com.wingedsheep.sdk.scripting.effects.GainLifeEffect
import com.wingedsheep.sdk.scripting.effects.LookAtTargetHandEffect
import com.wingedsheep.sdk.scripting.effects.LoseAllCreatureTypesEffect
import com.wingedsheep.sdk.scripting.effects.BecomeCreatureTypeEffect
import com.wingedsheep.sdk.scripting.effects.SetCreatureSubtypesEffect
import com.wingedsheep.sdk.scripting.effects.SetLandTypeEffect
import com.wingedsheep.sdk.scripting.effects.AddColorEffect
import com.wingedsheep.sdk.scripting.effects.AddSubtypeEffect
import com.wingedsheep.sdk.scripting.effects.AddCardTypeEffect
import com.wingedsheep.sdk.scripting.effects.AddCreatureTypeEffect
import com.wingedsheep.sdk.scripting.effects.ChangeColorEffect
import com.wingedsheep.sdk.scripting.effects.ChangeColorToChosenEffect
import com.wingedsheep.sdk.scripting.effects.SwitchPowerToughnessEffect
import com.wingedsheep.sdk.scripting.effects.LoseGameEffect
import com.wingedsheep.sdk.scripting.effects.LoseLifeEffect
import com.wingedsheep.sdk.scripting.effects.AnyPlayerMayPayEffect
import com.wingedsheep.sdk.scripting.effects.PayOrSufferEffect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.effects.AdaptAsThoughNoCountersEffect
import com.wingedsheep.sdk.scripting.effects.AdaptEffect
import com.wingedsheep.sdk.scripting.effects.AddCountersEffect
import com.wingedsheep.sdk.scripting.effects.AmplifyDamageThisTurnEffect
import com.wingedsheep.sdk.scripting.effects.AddCountersOfChosenKindEffect
import com.wingedsheep.sdk.scripting.effects.CounterKindSource
import com.wingedsheep.sdk.scripting.effects.AddCountersToCollectionEffect
import com.wingedsheep.sdk.scripting.effects.AddDynamicCountersEffect
import com.wingedsheep.sdk.scripting.effects.AttachEquipmentEffect
import com.wingedsheep.sdk.scripting.effects.ReturnSelfToBattlefieldAttachedEffect
import com.wingedsheep.sdk.scripting.effects.AttachTargetEquipmentToCreatureEffect
import com.wingedsheep.sdk.scripting.effects.AttachToChosenHostEffect
import com.wingedsheep.sdk.scripting.effects.CopyCardIntoCollectionEffect
import com.wingedsheep.sdk.scripting.effects.BecomePreparedEffect
import com.wingedsheep.sdk.scripting.effects.TakeDesignationEffect
import com.wingedsheep.sdk.scripting.effects.TakeExtraTurnEffect
import com.wingedsheep.sdk.scripting.effects.UnattachEquipmentEffect
import com.wingedsheep.sdk.scripting.effects.UnprepareEffect
import com.wingedsheep.sdk.scripting.effects.CantBeRegeneratedEffect
import com.wingedsheep.sdk.scripting.effects.CantAttackEffect
import com.wingedsheep.sdk.scripting.effects.CantBlockEffect
import com.wingedsheep.sdk.scripting.effects.CantBlockGroupEffect
import com.wingedsheep.sdk.scripting.effects.CanAttackDespiteDefenderThisTurnEffect
import com.wingedsheep.sdk.scripting.effects.CopyTargetSpellEffect
import com.wingedsheep.sdk.scripting.effects.CopyTargetSpellOrAbilityEffect
import com.wingedsheep.sdk.scripting.effects.CopyTargetTriggeredAbilityEffect
import com.wingedsheep.sdk.scripting.effects.CounterEffect
import com.wingedsheep.sdk.scripting.effects.CreatePredefinedTokenEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenEffect
import com.wingedsheep.sdk.scripting.effects.InvestigateEffect
import com.wingedsheep.sdk.scripting.effects.CreateDelayedTriggerEffect
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.TriggerBinding
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.effects.ReflexiveTriggerEffect
import com.wingedsheep.sdk.scripting.effects.ReplaceNextDrawWithEffect
import com.wingedsheep.sdk.scripting.effects.CounterTargetSource
import com.wingedsheep.sdk.scripting.effects.CreateAuraTokenEffect
import com.wingedsheep.sdk.scripting.effects.ChangeWordInTextEffect
import com.wingedsheep.sdk.scripting.effects.CreateTokenCopyOfTargetEffect
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.effects.StoreCardNameEffect
import com.wingedsheep.sdk.scripting.effects.DealDamageEffect
import com.wingedsheep.sdk.scripting.effects.DividedDamageEffect
import com.wingedsheep.sdk.scripting.effects.DistributeCountersAmongTargetsEffect
import com.wingedsheep.sdk.scripting.effects.DoubleCountersEffect
import com.wingedsheep.sdk.scripting.effects.SkipStepOrPhaseEffect
import com.wingedsheep.sdk.scripting.effects.SkipUntapEffect
import com.wingedsheep.sdk.scripting.effects.EachPermanentBecomesCopyOfTargetEffect
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.effects.ExileTargetSpellEffect
import com.wingedsheep.sdk.scripting.effects.ExileUntilLeavesEffect
import com.wingedsheep.sdk.scripting.effects.ExploreEffect
import com.wingedsheep.sdk.scripting.effects.ExchangeControlEffect
import com.wingedsheep.sdk.scripting.effects.GainControlEffect
import com.wingedsheep.sdk.scripting.effects.GiveControlToTargetPlayerEffect
import com.wingedsheep.sdk.scripting.effects.GrantEvasionKeywordEffect
import com.wingedsheep.sdk.scripting.effects.GrantHexproofFromChosenColorEffect
import com.wingedsheep.sdk.scripting.effects.GrantKeywordEffect
import com.wingedsheep.sdk.scripting.effects.LockPlayerCountersEffect
import com.wingedsheep.sdk.scripting.effects.GrantProtectionFromChosenColorEffect
import com.wingedsheep.sdk.scripting.effects.GrantProtectionFromColorlessOrChosenColorEffect
import com.wingedsheep.sdk.scripting.effects.HijackNextTurnEffect
import com.wingedsheep.sdk.scripting.effects.GrantStaticAbilityEffect
import com.wingedsheep.sdk.scripting.effects.GrantFlashbackEffect
import com.wingedsheep.sdk.scripting.effects.GrantActivatedAbilityEffect
import com.wingedsheep.sdk.scripting.effects.GrantTriggeredAbilityEffect
import com.wingedsheep.sdk.scripting.effects.MarkExileOnDeathEffect
import com.wingedsheep.sdk.scripting.effects.BecomeBlockedEffect
import com.wingedsheep.sdk.scripting.effects.BecomeBlockingEffect
import com.wingedsheep.sdk.scripting.effects.MustBeBlockedEffect
import com.wingedsheep.sdk.scripting.effects.GoadEffect
import com.wingedsheep.sdk.scripting.effects.MarkMustAttackEffect
import com.wingedsheep.sdk.scripting.effects.MustAttackGroupEffect
import com.wingedsheep.sdk.scripting.effects.MarkMustBlockEffect
import com.wingedsheep.sdk.scripting.effects.ForceBlockEffect
import com.wingedsheep.sdk.scripting.effects.ProvokeEffect
import com.wingedsheep.sdk.scripting.effects.TransformEffect
import com.wingedsheep.sdk.scripting.effects.TurnFaceDownEffect
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.effects.ModifyStatsEffect
import com.wingedsheep.sdk.scripting.effects.SetBaseStatsEffect
import com.wingedsheep.sdk.scripting.effects.FightEffect
import com.wingedsheep.sdk.scripting.effects.MutualDamageEffect
import com.wingedsheep.sdk.scripting.effects.GatedEffect
import com.wingedsheep.sdk.scripting.effects.ForceSacrificeEffect
import com.wingedsheep.sdk.scripting.effects.SacrificeTargetEffect
import com.wingedsheep.sdk.scripting.effects.MoveAllCountersEffect
import com.wingedsheep.sdk.scripting.effects.PutSameCountersEffect
import com.wingedsheep.sdk.scripting.effects.MoveCountersEachKindMissingEffect
import com.wingedsheep.sdk.scripting.effects.MoveChosenCountersToTargetEffect
import com.wingedsheep.sdk.scripting.effects.MoveCountersEffect
import com.wingedsheep.sdk.scripting.effects.MoveToZoneEffect
import com.wingedsheep.sdk.scripting.effects.PutOnLibraryPositionOfChoiceEffect
import com.wingedsheep.sdk.scripting.effects.ReturnSpellOrPermanentToOwnersHandEffect
import com.wingedsheep.sdk.scripting.effects.ReturnSpellToOwnersHandEffect
import com.wingedsheep.sdk.scripting.effects.RemoveAllAbilitiesEffect
import com.wingedsheep.sdk.scripting.effects.RemoveKeywordEffect
import com.wingedsheep.sdk.scripting.effects.RemoveAllCountersEffect
import com.wingedsheep.sdk.scripting.effects.RemoveAnyNumberOfCountersEffect
import com.wingedsheep.sdk.scripting.effects.RemoveAllCountersOfTypeEffect
import com.wingedsheep.sdk.scripting.effects.RemoveCountersEffect
import com.wingedsheep.sdk.scripting.effects.MoveUntilSourceLeavesEffect
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.PhaseOutEffect
import com.wingedsheep.sdk.scripting.effects.PreventDamageEffect
import com.wingedsheep.sdk.scripting.effects.PreventionSourceFilter
import com.wingedsheep.sdk.scripting.effects.ProliferateEffect
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.effects.HealDamageEffect
import com.wingedsheep.sdk.scripting.effects.RegenerateEffect
import com.wingedsheep.sdk.scripting.effects.ShuffleLibraryEffect
import com.wingedsheep.sdk.scripting.effects.RedirectDamageFromChosenSourceEffect
import com.wingedsheep.sdk.scripting.effects.RedirectNextDamageEffect
import com.wingedsheep.sdk.scripting.effects.TapUntapCollectionEffect
import com.wingedsheep.sdk.scripting.effects.TapUntapEffect
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.FilterCollectionEffect
import com.wingedsheep.sdk.scripting.effects.CastAnyNumberFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.CastFromCollectionWithoutPayingCostEffect
import com.wingedsheep.sdk.scripting.effects.GatherCardsEffect
import com.wingedsheep.sdk.scripting.effects.SurveilEffect
import com.wingedsheep.sdk.scripting.effects.ScryEffect
import com.wingedsheep.sdk.scripting.effects.GatherUntilMatchEffect
import com.wingedsheep.sdk.scripting.effects.GrantMayPlayFromExileEffect
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.MoveCollectionEffect
import com.wingedsheep.sdk.scripting.effects.SecretChoiceEffect
import com.wingedsheep.sdk.scripting.effects.MoveType
import com.wingedsheep.sdk.scripting.effects.RevealCollectionEffect
import com.wingedsheep.sdk.scripting.effects.RevealHandEffect
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther
import com.wingedsheep.sdk.scripting.targets.TargetPlayer
import com.wingedsheep.sdk.scripting.targets.TargetOpponent
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.targets.TargetSpellOrPermanent
import com.wingedsheep.sdk.scripting.values.Aggregation
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import java.util.concurrent.ConcurrentHashMap

/**
 * Which side of the table a target slot wants: whether what the effect does to the object it
 * targets is **good for that object's controller** or **bad for it**.
 *
 * Not "removal vs pump" — a property of the effect read structurally, so it covers every card the
 * engine can load rather than the one shape [com.wingedsheep.ai.engine.TargetSelection.ranker]
 * used to special-case (a fixed, non-negative `ModifyStatsEffect` on an activated ability). Before
 * this, everything else ranked targets as removal: a Daru Healer's "prevent the next 1 damage to
 * any target" went on the opponent's flier, because an opponent's permanent is the best *removal*
 * target there is.
 */
/** Looks a token's definition up by name — a Role token, in practice. */
typealias CardLookup = (String) -> CardDefinition?

enum class TargetPolarity {
    /** Bad for the target's controller — destroy, damage, tap, counter, steal, a Pacifism. */
    HARMFUL,

    /** Good for the target's controller — a pump, a damage shield, an evasion-granting Aura. */
    BENEFICIAL,

    /**
     * Understood, but useful on either side: bounce can rescue our creature and blink can
     * remove their token. Keep both sides eligible and let simulation choose the target.
     */
    FLEXIBLE,

    /**
     * Mixed or unread. Every consumer keeps its pre-polarity behaviour on this, which is the
     * "no better than before, never confidently wrong" contract [CardIntentAnalyzer] keeps.
     */
    UNKNOWN,
}

/**
 * An Aura whose gift or curse turns on what it enchants — the creature type (Sea Legs' "+0/+2 as
 * long as it's a Pirate. Otherwise, it gets -2/-0", Gift of Fangs' Vampire, Bonds of Faith's Human)
 * or the card type (Armament of Nyx's "double strike as long as it's an enchantment. Otherwise,
 * prevent all damage that would be dealt by enchanted creature") or its color (Serra's Boon's "+1/+2 as
 * long as it's white. Otherwise, it gets -2/-1").
 * Its enchant slot is [TargetPolarity.FLEXIBLE] as a whole, but each candidate has one side:
 * [whenIs] for a creature that has [trait], [otherwise] for one that doesn't.
 */
data class HostSplit(val trait: HostTrait, val whenIs: TargetPolarity, val otherwise: TargetPolarity) {
    fun polarityFor(hostHasTrait: Boolean): TargetPolarity = if (hostHasTrait) whenIs else otherwise
}

/**
 * Which hosts an Aura that raises a body on its host ([TargetPolarityAnalyzer.animatesHost]) does
 * something for. Animate Artifact's "as long as enchanted artifact isn't a creature" [skipsCreatures],
 * and a body "equal to its mana value" ([sizedByManaValue]) kills a host with mana value 0.
 */
data class HostAnimation(val skipsCreatures: Boolean, val sizedByManaValue: Boolean) {
    fun raisesBody(projected: ProjectedState, entityId: EntityId, manaValue: Int): Boolean =
        !(skipsCreatures && projected.isCreature(entityId)) && !(sizedByManaValue && manaValue == 0)
}

/** What a [HostSplit] asks of a candidate host, read off its projected characteristics. */
sealed interface HostTrait {
    fun of(projected: ProjectedState, entityId: EntityId): Boolean

    /** "As long as enchanted creature is a Pirate." */
    data class CreatureType(val subtype: Subtype) : HostTrait {
        override fun of(projected: ProjectedState, entityId: EntityId) = projected.hasSubtype(entityId, subtype.value)
    }

    /** "As long as it's an enchantment" — [type] as [ProjectedState.hasType] spells it ("ENCHANTMENT"). */
    data class CardType(val type: String) : HostTrait {
        override fun of(projected: ProjectedState, entityId: EntityId) = projected.hasType(entityId, type)
    }

    /** "As long as it's white." */
    data class Colored(val color: Color) : HostTrait {
        override fun of(projected: ProjectedState, entityId: EntityId) = projected.hasColor(entityId, color)
    }
}

/**
 * Derives [TargetPolarity] per target requirement from a card's effect tree.
 *
 * ## How a leaf is matched to a slot
 *
 * A leaf names the object it acts on through an [EffectTarget]. A
 * [EffectTarget.BoundVariable] matches the requirement with that `id` (the DSL's `target(...)`
 * handle); an [EffectTarget.ContextTarget] matches by position. Three leaves act on "the target"
 * without naming it — a [CounterEffect], [ExileTargetSpellEffect] or [ChangeTargetEffect] whose spell
 * is the chosen one — and are attributed only when there is exactly one requirement for them to mean.
 *
 * A slot whose matched leaves all agree takes that polarity. A flexible step alongside other
 * understood steps remains flexible; opposing one-sided readings, any unread matched leaf, or
 * no matched leaf at all reads [TargetPolarity.UNKNOWN]. That makes the
 * classification table below an allow-list of *confident* readings, not a list of special cases:
 * an effect missing from it degrades to the old behaviour rather than to a wrong one.
 * A recognized two-sided effect reads [TargetPolarity.FLEXIBLE]: unlike UNKNOWN it is understood,
 * but neither polarity may prune candidates. Ranking retains the offensive default, bounded
 * simulation includes candidates from both sides, and optional slots may still be left empty.
 *
 * ## Auras
 *
 * An Aura's target is the creature it will enchant, and what it does to that creature lives in its
 * static abilities (scoped to [Scope.AttachedTo]) and in triggers aimed at
 * [EffectTarget.EnchantedCreature] — Blossombind's "tap enchanted creature" — or at the "it" of a
 * trigger about that creature. Those are read the
 * same way and combined the same way. Land Auras count too: Overgrowth's "whenever enchanted land
 * is tapped for mana, its controller adds an additional {G}{G}" is ramp for whoever's land it
 * enchants. "Enchant creature or Vehicle" Auras name their host as [EffectTarget.EnchantedPermanent]
 * (Flood the Engine's "tap enchanted permanent"), which reads like "enchanted creature".
 *
 * An Aura whose slot still reads [TargetPolarity.UNKNOWN] keeps the removal ranking on purpose:
 * the unread Auras are curses (Imprison, Brainwash) as often as gifts (Curiosity, Spirit Link), so
 * neither side of the table is the safer default.
 *
 * An Aura whose only harm to its host is damage beside a lasting gift (Tilonalli's Crown's "deals 1
 * damage to enchanted creature" and "+3/+0 and trample") reads [TargetPolarity.FLEXIBLE]: a buff on
 * a creature that survives the damage, removal on one that doesn't, which the simulation compares.
 * A -1/-1 counter its own ability puts on the host (Glistening Oil's "infect" and "put a -1/-1
 * counter on enchanted creature", Unstable Mutation) is the same wear, read the same way.
 *
 * An Aura whose statics turn on the enchanted creature's type ("as long as it's a Pirate …
 * Otherwise, …"), or on its card type ("double strike as long as it's an enchantment. Otherwise,
 * prevent all damage it would deal" — Armament of Nyx), is read twice, once for a host of that type and once for any other host. Two
 * opposite one-sided readings make the slot [TargetPolarity.FLEXIBLE] and give it a [HostSplit],
 * which the target selector resolves per candidate; a world in which nothing applies ("+2/+2 as
 * long as it's a Vampire", no otherwise) reads as the other world.
 *
 * An Aura's own activated abilities aimed at the creature it enchants count too: Strands of
 * Undeath's "{B}: Regenerate enchanted creature" can only be paid by the Aura's controller, so it
 * is a reason to enchant a creature of ours.
 *
 * ## Equipment
 *
 * Equip (and fortify, and reconfigure) is "attach this permanent to target creature you control",
 * so its slot reads exactly like an Aura's enchant target: whatever the Equipment does to the
 * creature it equips — +2 Mace's "+2/+2" is a gift. The attach names no effect of its own, so the
 * reading needs the card the ability is printed on, which [forAbility] has and a bare effect does
 * not. Unread, the slot took the removal ranking, which orders our own creatures worst first.
 *
 * ## Role tokens
 *
 * "Create a Young Hero Role token attached to target creature" does to that creature whatever the
 * Role does to the creature it enchants, so the slot reads as the Role's own Aura polarity — a
 * Monster Role's +1/+1 and trample is a gift, a Cursed Role's base 1/1 a curse. The Role is a
 * token, so reading it needs its definition: the analyzer takes a [CardLookup] lookup (the card
 * registry, in play) and leaves the slot unread without one.
 *
 * Memoized by card name and ability id, like the intent analysis: the answer is a pure function of
 * the definition (and of whether token definitions could be looked up).
 */
object TargetPolarityAnalyzer {

    /** No token definitions: a Role-creating slot stays unread. */
    val NO_DEFINITIONS: CardLookup = { null }

    private val spellCache = ConcurrentHashMap<Pair<String, Boolean>, List<TargetPolarity>>()
    private val abilityCache = ConcurrentHashMap<Triple<String, String, Boolean>, List<TargetPolarity>>()
    private val hostSplitCache = ConcurrentHashMap<Pair<String, Boolean>, List<HostSplit>>()
    private val modeCache = ConcurrentHashMap<Triple<String, List<Int>, Boolean>, List<TargetPolarity>>()

    /**
     * Polarity of each target slot of [card] cast as a spell, in requirement order — or an empty
     * list when the card's targeting cannot be read as one script (a split card, an Adventure, a
     * modal DFC: which face is being cast is not something this reading can know).
     */
    fun forSpell(card: CardDefinition, definitions: CardLookup = NO_DEFINITIONS): List<TargetPolarity> =
        spellCache.getOrPut(card.name to (definitions !== NO_DEFINITIONS)) {
            if (card.cardFaces.isNotEmpty()) return@getOrPut emptyList()
            val script = card.script
            val aura = script.auraTarget
            when {
                copiesEnchantedGraveyardCard(card) -> listOf(TargetPolarity.BENEFICIAL)
                aura != null && script.targetRequirements.isEmpty() -> listOf(attachmentPolarity(card, definitions))
                script.targetRequirements.isNotEmpty() ->
                    forRequirements(script.spellEffect, script.targetRequirements, definitions)
                else -> emptyList()
            }
        }

    /**
     * The per-candidate reading of an Aura whose enchant slot reads [TargetPolarity.FLEXIBLE]
     * because what it does turns on the host's creature type or card type — see [HostSplit]. Null for every
     * other card.
     */
    fun hostSplit(card: CardDefinition, definitions: CardLookup = NO_DEFINITIONS): HostSplit? =
        hostSplitCache.getOrPut(card.name to (definitions !== NO_DEFINITIONS)) {
            val script = card.script
            if (card.cardFaces.isNotEmpty() || script.auraTarget == null || script.targetRequirements.isNotEmpty()) {
                return@getOrPut emptyList()
            }
            val trait = hostTrait(card) ?: return@getOrPut emptyList()
            val (whenIs, otherwise) = hostWorlds(card, definitions)
            val oneSided = setOf(TargetPolarity.BENEFICIAL, TargetPolarity.HARMFUL)
            if (whenIs in oneSided && otherwise in oneSided && whenIs != otherwise) {
                listOf(HostSplit(trait, whenIs!!, otherwise!!))
            } else emptyList()
        }.singleOrNull()

    /**
     * Polarity of each target slot of the modes [modeIndices] of [card]'s modal spell — a
     * choose-one spell is offered once per mode, and a tiered spell is a choose-one whose modes
     * carry costs — in the order the chosen modes' requirements are surfaced. Empty when the card
     * is not a plain modal spell (its targets are not the modes'), or an index is out of range.
     */
    fun forSpellModes(
        card: CardDefinition,
        modeIndices: List<Int>,
        definitions: CardLookup = NO_DEFINITIONS,
    ): List<TargetPolarity> = modeCache.getOrPut(Triple(card.name, modeIndices, definitions !== NO_DEFINITIONS)) {
        if (card.cardFaces.isNotEmpty() || card.script.targetRequirements.isNotEmpty()) return@getOrPut emptyList()
        val modal = card.script.spellEffect as? ModalEffect ?: return@getOrPut emptyList()
        val modes = modeIndices.map { modal.modes.getOrNull(it) ?: return@getOrPut emptyList() }
        modes.flatMap { forMode(it, definitions) }
    }

    /** Polarity of each target slot of one [mode] of a modal spell or triggered ability. */
    fun forMode(
        mode: Mode,
        definitions: CardLookup = NO_DEFINITIONS,
        source: CardDefinition? = null,
    ): List<TargetPolarity> =
        forRequirements(mode.effect, mode.targetRequirements, definitions, source = source)

    /** Polarity of each target slot of the activated [ability] printed on [card]. */
    fun forAbility(
        card: CardDefinition,
        ability: ActivatedAbility,
        definitions: CardLookup = NO_DEFINITIONS,
    ): List<TargetPolarity> =
        abilityCache.getOrPut(Triple(card.name, ability.id.value, definitions !== NO_DEFINITIONS)) {
            forRequirements(ability.effect, ability.targetRequirements, definitions, source = card)
        }

    /**
     * What [effect] does to the permanent its source is attached to — "regenerate enchanted
     * creature", "tap equipped creature" — read like a target slot over the leaves aimed at the
     * host. [TargetPolarity.UNKNOWN] when nothing in it acts on the host, or its leaves disagree.
     */
    fun forAttachedHost(effect: Effect, definitions: CardLookup = NO_DEFINITIONS): TargetPolarity {
        val readings = EffectWalker.payoffLeaves(effect).flatMap { leaf ->
            classify(leaf, definitions).filter { (target, _) -> target in HOST_TARGETS }.map { it.second }
        }
        return combine(readings)
    }

    /**
     * The slots of [requirements] whose card [effect] takes out of **any** graveyard and puts onto
     * the battlefield under our control — "put target creature card from a graveyard onto the
     * battlefield under your control" (Rise from the Grave), or Boneyard Parley's chosen targets,
     * however its piles split them. Such a card is ours once the effect resolves, whoever owns it,
     * so a [TargetPolarity.BENEFICIAL] reading of the slot ("good for the card's owner") must not
     * keep it on its owner's side: an opponent's best creature card is the best one to name. A card
     * we cast out of an opponent's graveyard ([castGraveyardSlots], Tinybones) is taken the same way.
     *
     * A move that leaves the card under its owner's control (a return to its owner's hand, a
     * reanimation without "under your control"), or one only out of our own graveyard, takes
     * nothing; every slot of an unreadable effect is left out.
     */
    fun takenSlots(effect: Effect?, requirements: List<TargetRequirement>): Set<Int> {
        if (effect == null || requirements.isEmpty()) return emptySet()
        if (CardIntentAnalyzer.reanimatesChosenGraveyardTargets(effect, requirements) ||
            CardIntentAnalyzer.takesGraveyardTargetsFaceDown(effect, requirements)
        ) {
            return requirements.indices.filterTo(HashSet()) { !ownGraveyardOnly(objectFilter(requirements[it])) }
        }
        // A card we cast out of a graveyard is ours on the stack and on the battlefield (Tinybones).
        castGraveyardSlots(effect, requirements).filterNot { ownGraveyardOnly(objectFilter(requirements[it])) }
            .takeIf { it.isNotEmpty() }?.let { return it.toSet() }
        return EffectWalker.leaves(effect).mapNotNullTo(HashSet()) { leaf ->
            val move = leaf as? MoveToZoneEffect ?: return@mapNotNullTo null
            if (move.destination != Zone.BATTLEFIELD || move.faceDown != null) return@mapNotNullTo null
            if (move.controllerOverride != EffectTarget.Controller) return@mapNotNullTo null
            val slot = slotOf(move.target, requirements) ?: return@mapNotNullTo null
            val filter = objectFilter(requirements[slot])
            val fromGraveyard = move.fromZone == Zone.GRAVEYARD || (move.fromZone == null && filter?.zone == Zone.GRAVEYARD)
            slot.takeIf { (fromGraveyard || takesExiledCard(move, requirements)) && !ownGraveyardOnly(filter) }
        }
    }

    /**
     * The slots of [requirements] whose creature [effect] only makes block ("blocks this turn if able",
     * Feral Contest) or only taps (Haazda Snare Squad). On our own attack such a slot does nothing to a
     * creature that could not have blocked it, however good that creature is.
     *
     * A slot something else also happens to is left out: that part works on any creature. A tap counts
     * only when it is all the effect does, because what follows one ("it doesn't untap during its
     * controller's next untap step", a stun counter) usually outlasts the combat.
     */
    fun blockerSlots(effect: Effect?, requirements: List<TargetRequirement>): Set<Int> {
        if (effect == null || requirements.isEmpty()) return emptySet()
        val leaves = EffectWalker.payoffLeaves(effect)
        if (leaves.all { it is TapUntapEffect && it.tap }) {
            return leaves.mapNotNullTo(HashSet()) { slotOf((it as TapUntapEffect).target, requirements) }
        }
        val (forced, rest) = leaves.partition { it is ForceBlockEffect || it is MarkMustBlockEffect }
        if (forced.isEmpty()) return emptySet()
        val touched = rest.flatMap { classify(it) }.mapNotNullTo(HashSet()) { (target, _) -> slotOf(target, requirements) }
        return forced.flatMap { classify(it) }.mapNotNullTo(HashSet()) { (target, _) -> slotOf(target, requirements) } - touched
    }

    /** [takenSlots] of [card] cast as a spell; empty for a card with faces, as [forSpell] is. */
    fun takenSlotsForSpell(card: CardDefinition): Set<Int> =
        if (card.cardFaces.isNotEmpty()) emptySet()
        else if (copiesEnchantedGraveyardCard(card)) setOf(0)
        else takenSlots(card.script.spellEffect, card.script.targetRequirements)

    /**
     * Whether [card] is an Aura on a card in a graveyard whose trigger copies that card for us to cast
     * (Spellweaver Volute). The copy is ours whoever owns the card, so the enchant slot wants the best
     * card in any graveyard, as a [takenSlots] slot does.
     */
    private fun copiesEnchantedGraveyardCard(card: CardDefinition): Boolean {
        val script = card.script
        val host = script.auraTarget?.let(::objectFilter) ?: return false
        return host.zone == Zone.GRAVEYARD && script.targetRequirements.isEmpty() &&
            script.triggeredAbilities.any { trigger ->
                EffectWalker.leaves(trigger.effect).any { it is CopyCardIntoCollectionEffect && it.source in HOST_TARGETS }
            }
    }

    internal fun objectFilter(requirement: TargetRequirement) =
        (((requirement as? TargetOther)?.baseRequirement ?: requirement) as? TargetObject)?.filter

    /**
     * The graveyard slots of [requirements] whose card [effect] lets us cast or play — "you may cast
     * target Zombie creature card from your graveyard this turn" (Zul Ashur), "you may cast target
     * instant card from your graveyard without paying its mana cost" (Torrential Gearhulk), "… from
     * that player's graveyard" (Tinybones): a pipeline that gathers its chosen targets and casts them
     * on resolution ([CastFromCollectionWithoutPayingCostEffect], paid or free, or several of them
     * at once — Diluvian Primordial's [CastAnyNumberFromCollectionWithoutPayingCostEffect]) or grants the cast
     * ([GrantMayPlayFromExileEffect]). The card named is the one we get to cast — recursion through
     * the stack — so the best card is the one to name, whoever's graveyard holds it. A grant to the
     * card's owner (airbend's [GrantMayPlayFromExileEffect.ownerControls]) is not ours, and a gather
     * that mixes in a battlefield slot names no graveyard card alone, so both read nothing here.
     * Like [CardIntentAnalyzer.reanimatesChosenGraveyardTargets], a cast of only a selected or
     * filtered part of the chosen cards still reads every graveyard slot: each is a card we may cast.
     */
    internal fun castGraveyardSlots(
        effect: Effect,
        requirements: List<TargetRequirement>,
        includeCopies: Boolean = false,
    ): List<Int> {
        val slots = objectSlots(requirements)
        if (slots.isEmpty() || slots.any { objectFilter(requirements[it])?.zone != Zone.GRAVEYARD }) return emptyList()
        // The cast is often the action of its own "if you do" (Ogre Battlecaster), which the plain walk stops at.
        val leaves = CardIntentAnalyzer.gateInteriorLeaves(effect)
        fun casts(seeds: MutableSet<String>): Boolean {
            if (seeds.isEmpty()) return false
            val chosen = CardIntentAnalyzer.expandDerivedCollections(leaves, seeds, includeCopies)
            return leaves.any { leaf ->
                (leaf is CastFromCollectionWithoutPayingCostEffect && leaf.from in chosen) ||
                    (leaf is CastAnyNumberFromCollectionWithoutPayingCostEffect && leaf.from in chosen) ||
                    (leaf is GrantMayPlayFromExileEffect && !leaf.ownerControls && leaf.from in chosen)
            }
        }
        if (casts(allChosenTargets(effect).toMutableSet())) return slots
        // A gather can instead name a single target. Only that slot gets the permission.
        return leaves.filterIsInstance<GatherCardsEffect>().mapNotNull { gather ->
            val entity = (gather.source as? CardSource.Entity)?.entity ?: return@mapNotNull null
            slotOf(entity, requirements)?.takeIf { it in slots && casts(hashSetOf(gather.storeAs)) }
        }.distinct()
    }

    /**
     * Polarity of each of [requirements], read off [effect]. Not memoized — see the callers.
     *
     * [source] is the card the effect is printed on, when the caller knows it: "attach this
     * Equipment to target creature" is read off what that card does to the creature it equips, so
     * without it the attach's slot stays unread.
     */
    fun forRequirements(
        effect: Effect?,
        requirements: List<TargetRequirement>,
        definitions: CardLookup = NO_DEFINITIONS,
        source: CardDefinition? = null,
    ): List<TargetPolarity> {
        if (requirements.isEmpty()) return emptyList()
        if (effect == null) return requirements.map { TargetPolarity.UNKNOWN }
        val perSlot = List(requirements.size) { mutableListOf<TargetPolarity>() }
        // A haunted creature on either side can supply the death trigger.
        EffectWalker.hauntHost(effect)?.let { host ->
            slotOf(host, requirements)?.let { perSlot[it] += TargetPolarity.FLEXIBLE }
        }
        // A tutor for a namesake uses the target as a reference, without changing it.
        for (gather in EffectWalker.leaves(effect).filterIsInstance<GatherCardsEffect>()) {
            val library = gather.source as? CardSource.FromZone ?: continue
            if (library.zone != Zone.LIBRARY) continue
            for (same in library.filter.cardPredicates.filterIsInstance<CardPredicate.SharesNameWith>()) {
                slotOf(same.entity, requirements)?.let { perSlot[it] += TargetPolarity.FLEXIBLE }
            }
        }
        // The normal leaf walk opens optional branches and loses who was offered
        // the choice. Soul Echo names an opponent only to choose a replacement.
        if (effect is GatedEffect) {
            replacementDecider(effect)?.let { slotOf(it, requirements) }
                ?.takeIf { requirements[it] is TargetOpponent }
                ?.let { perSlot[it] += TargetPolarity.FLEXIBLE }
        }
        val recursions = mutableSetOf<Int>()
        val stored = storedAmounts(effect)
        val blinks = EffectWalker.blinkMoves(effect) + EffectWalker.delayedBlinks(targetLeaves(effect))
        for (move in blinks.filterIsInstance<MoveToZoneEffect>()) slotOf(move.target, requirements)?.let { slot ->
            // An unrestricted blink can remove their token or recover a stolen permanent.
            // Only an own-side requirement makes protection a safe target-side restriction.
            perSlot[slot] += if (isOwnSide(requirements[slot])) TargetPolarity.BENEFICIAL
                else TargetPolarity.FLEXIBLE
        }
        // Only an unconditional sequence proves the creature is ours before its follow-up gifts.
        // Do not flatten conditionals: a theft in one branch cannot justify a gift in another.
        val stolenOnto = mutableSetOf<EffectTarget>()
        val stolen = mutableSetOf<EffectTarget>()
        fun theftFollowUps(node: Effect): List<Effect> {
            val gifts = mutableListOf<Effect>()
            fun visit(part: Effect) {
                when (part) {
                    is com.wingedsheep.sdk.scripting.effects.CompositeEffect -> {
                        // "Untap target creature and gain control of it until end of turn"
                        // (Threaten) untaps before it steals: an unconditional theft anywhere in
                        // the sequence makes the whole sequence's untap and haste part of it.
                        stolen += part.effects.filterIsInstance<GainControlEffect>().map { it.target }
                        part.effects.forEach(::visit)
                        // "You may untap ... and gain control of it. That creature gains haste."
                        // We choose whether to take the creature after targeting. Aim the haste at
                        // the same theft target without carrying control into unrelated branches.
                        val choice = part.effects.firstOrNull() as? GatedEffect
                        val haste = part.effects.getOrNull(1) as? GrantKeywordEffect
                        if (choice?.gate is Gate.MayDecide && choice.decisionMaker == null &&
                            choice.otherwise == null && haste?.keyword == Keyword.HASTE.name &&
                            (choice.then as? CompositeEffect)?.effects.orEmpty().any {
                                it is GainControlEffect && it.target == haste.target
                            }
                        ) gifts += haste
                    }
                    is GainControlEffect -> stolen += part.target
                    is TapUntapEffect -> if (!part.tap && part.target in stolen) gifts += part else stolen.clear()
                    // Haste to attack with it, and the trample or lifelink some thefts add (Traitorous
                    // Blood, Zidane) — every keyword but a drawback goes to the creature we took.
                    is GrantKeywordEffect -> if (part.keyword != Keyword.DEFENDER.name && part.target in stolen) gifts += part else stolen.clear()
                    // "If that creature is a Goat, it also gets +3/+0 until end of turn" (Goatnap):
                    // a boost to the creature we took is ours to attack with, part of the theft.
                    is ModifyStatsEffect ->
                        if (part.target in stolen && raisesOnly(part)) gifts += part else stolen.clear()
                    // "Put a +1/+1 counter on it and untap it" (Mark of Mutiny): a counter that only
                    // grows the creature we took is ours to attack with, part of the theft.
                    is AddCountersEffect ->
                        if (part.target in stolen && counterPolarity(part.counterType) == TargetPolarity.BENEFICIAL) gifts += part
                        // A marker for a later theft still leaves this creature under our control
                        // for any following haste grant. Keep the marker's own harmful reading.
                        else if (part.target !in stolen || markerCounterPolarity(source, part.counterType, definitions) != TargetPolarity.HARMFUL) {
                            stolen.clear()
                        }
                    // "You may attach an Equipment you control to that creature" (Unexpected Request):
                    // the Equipment rides the stolen creature into the attack, part of the theft.
                    // "If that artifact is an Equipment, attach it to this creature" (Thieving
                    // Skydiver) moves the stolen Equipment itself: the theft's own follow-up too.
                    is AttachTargetEquipmentToCreatureEffect -> when {
                        part.creatureTarget in stolen -> { gifts += part; stolenOnto += part.creatureTarget }
                        part.equipmentTarget in stolen -> gifts += part
                        else -> stolen.clear()
                    }
                    // A gate nobody else decides, with nothing on its other branch, runs its follow-ups
                    // on the theft before it; a theft inside it justifies nothing after the gate.
                    is com.wingedsheep.sdk.scripting.effects.GatedEffect -> {
                        if (part.decisionMaker == null && part.otherwise == null) visit(part.then)
                        stolen.clear()
                    }
                    else -> stolen.clear()
                }
            }
            visit(node)
            return gifts
        }
        val theftGifts = theftFollowUps(effect)
        val biteSources = mutableSetOf<Int>()
        // What the effect does to "its controller" — the controller of the first target.
        val controllerReadings = mutableListOf<TargetPolarity>()
        // "That player shuffles, then draws a card for each card exiled from their hand this way"
        // (Lost Legacy): the refund is the price of the hand stripped, not a gift that would aim
        // the spell at us. [lossSlots] reads the slot.
        val refunds = CardIntentAnalyzer.handRefundDraws(effect)
        // "Target creature blocks this turn if able. You may have it gain reach until end of turn"
        // (Academic Dispute): the reach lets the forced blocker meet our flier — part of dragging it
        // into the block, not a gift to it. So is untapping it (Mark for Death: "blocks this turn if
        // able. Untap that creature") — a tapped creature can't be made to block.
        val forcedBlockers = targetLeaves(effect).filterIsInstance<MarkMustBlockEffect>().mapTo(HashSet()) { it.target }
        // "Put an awakening counter on each of them. Each of those lands is an 8/8 … for as long as
        // it has an awakening counter on it" (Liege of the Tangle): a counter an animation of the
        // same target lasts as long as ([Duration.WhileAffectedHasCounter]) is that animation's
        // lease, not a second thing done to the target — the animation alone reads the slot. So is a
        // base P/T or keyword the target keeps while it bears the counter ("put a feather counter on
        // target creature … that creature has base power and toughness 3/1 and has flying for as long
        // as it has a feather counter on it", Aven Mimeomancer): what the counter leases reads the slot.
        val leases = counterLeases(effect)
        // "Target creature … can block any number of creatures this turn. It blocks each attacking
        // creature this turn if able" (Blaze of Glory): the extra blocks only widen the forced one. Our
        // attack drags their creature into every fight, their attack runs into our wall: either side.
        val forcedIntoEveryBlock = targetLeaves(effect).filterIsInstance<GrantStaticAbilityEffect>()
            .filter { it.ability is MustBlockEachAttacker }.mapTo(HashSet()) { it.target }
        for (leaf in targetLeaves(effect)) {
            if (blinks.any { it === leaf }) continue
            if (leaf is GrantStaticAbilityEffect && leaf.target in forcedIntoEveryBlock) {
                slotOf(leaf.target, requirements)?.let { perSlot[it] += TargetPolarity.FLEXIBLE }
                continue
            }
            if (leaf is AddCountersEffect && (leaf.counterType to leaf.target) in leases) continue
            if (leaf is GrantKeywordEffect && leaf.keyword == Keyword.REACH.name && leaf.target in forcedBlockers) continue
            if (leaf is TapUntapEffect && !leaf.tap && leaf.target in forcedBlockers) continue
            if (leaf is DrawCardsEffect && leaf in refunds) continue
            if (theftGifts.any { it === leaf }) {
                // Stolen Uniform attaches the Equipment it took to a creature of ours: the Equipment
                // slot reads as the theft, the creature slot still as the gift it is.
                if (leaf is AttachTargetEquipmentToCreatureEffect && leaf.creatureTarget !in stolenOnto) {
                    slotOf(leaf.creatureTarget, requirements)?.let { perSlot[it] += TargetPolarity.BENEFICIAL }
                }
                continue
            }
            // "Destroy up to two target artifacts and/or enchantments" (Force of Vigor) runs its
            // body once per target, each seeing its target as `ContextTarget(0)`. With one slot
            // that is every target of that slot, so the body reads as the slot's; with several,
            // `ContextTarget(0)` walks every target of every slot in turn, so each slot reads as the
            // body reads on that slot alone. "Return up to two target creatures your opponents
            // control … Target player draws two cards" (Roiling Waters) bounces each creature and
            // can't move the player: a body of object effects says nothing about a player slot
            // (Homesickness guards its tap with "if it's a creature"), so only object slots take its
            // reading and the rest are left to their other steps.
            if (leaf is ForEachEffect && leaf.space == IterationSpace.Targets) {
                if (requirements.size == 1) {
                    // A one-way offer to advance any of our Sagas benefits the ones we pick.
                    // Lore in general is not a buff: removing it can repeat a chapter too.
                    val counters = leaf.body as? AddCountersEffect
                    if (counters?.counterType == CounterType.LORE &&
                        counters.target == EffectTarget.ContextTarget(0) && isOwnSide(requirements.single())
                    ) {
                        perSlot[0] += TargetPolarity.BENEFICIAL
                        continue
                    }
                    // A return blow from each creature we just damaged is part of the fight.
                    // It doesn't make those creatures desirable sources on our own side.
                    if (targetLeaves(effect).any { it is DividedDamageEffect } &&
                        (targetLeaves(leaf.body).singleOrNull() as? DealDamageEffect)?.let {
                            it.target == EffectTarget.Self && it.damageSource == EffectTarget.ContextTarget(0)
                        } == true
                    ) continue
                    // A bounce can save our creature from removal even when the spell can
                    // choose several targets. Preserve the body's either-way reading so target
                    // simulation can compare rescue against offensive tempo.
                    perSlot[0] += forRequirements(leaf.body, requirements, definitions, source)
                } else {
                    for (slot in objectSlots(requirements)) {
                        val reading = forRequirements(leaf.body, listOf(requirements[slot]), definitions, source).single()
                        if (reading != TargetPolarity.UNKNOWN) perSlot[slot] += reading
                    }
                }
                continue
            }
            // A gate another player decides (Clash of Elements: "its owner may put it on top of
            // their library … if they didn't, they put it on the bottom") is their call, so neither
            // branch alone is what the card does to a slot. What both branches do to it happens
            // either way, so a slot both read the same way reads that way.
            if (leaf is OpenLifeBidEffect && leaf.onWin is GainControlEffect) {
                // Start an auction on someone else's creature. We might not win it.
                slotOf((leaf.onWin as GainControlEffect).target, requirements)?.let { perSlot[it] += TargetPolarity.HARMFUL }
            }
            // A step trigger can retain a spell or ability's original target until it destroys it.
            if (leaf is CreateDelayedTriggerEffect && leaf.step != null && leaf.trigger == null && leaf == effect) {
                val destroy = leaf.effect as? MoveToZoneEffect
                if (destroy != null && destroy.byDestruction) {
                    slotOf(destroy.target, requirements)?.let { perSlot[it] += TargetPolarity.HARMFUL }
                }
            }
            if (leaf is CreateDelayedTriggerEffect && leaf.effect is DrawCardsEffect) {
                slotOf((leaf.effect as DrawCardsEffect).target, requirements)?.let { perSlot[it] += TargetPolarity.BENEFICIAL }
            }
            if (leaf is GatedEffect && leaf.gate is Gate.DoAction) {
                exilePriceTarget((leaf.gate as Gate.DoAction).action)?.let { slotOf(it, requirements) }?.let { slot ->
                    perSlot[slot] += if (isOwnSide(requirements[slot])) TargetPolarity.FLEXIBLE else TargetPolarity.HARMFUL
                }
            }
            if (leaf is GatedEffect && leaf.decisionMaker != null) {
                val otherwise = leaf.otherwise ?: continue
                val taken = forRequirements(leaf.then, requirements, definitions, source)
                val declined = forRequirements(otherwise, requirements, definitions, source)
                // A gate the targeted player decides themselves — the punisher: "target opponent may
                // have you draw three cards. If the player doesn't, … deals damage to that player"
                // (Combustible Gearhulk, Risk Factor, Palantír of Orthanc) — has one branch about
                // that player and one about us. The branch that says nothing of the slot is the
                // price they let us have, so the slot reads as the branch that does.
                // The controller of a targeted spell can make the same bargain (Brazen Bluff).
                val decider = when (leaf.decisionMaker) {
                    EffectTarget.TargetController ->
                        requirements.indices.singleOrNull { objectFilter(requirements[it])?.zone == Zone.STACK }
                    // The active player can buy off an effect on the creature they control (Arcum's Whistle).
                    EffectTarget.PlayerRef(Player.ActivePlayer) -> requirements.indices.singleOrNull {
                        objectFilter(requirements[it])?.baseFilter?.controllerPredicate == ControllerPredicate.ControlledByActivePlayer
                    }
                    // A permanent's controller may take damage to save that permanent (Dwarven Driller).
                    // The choice belongs to the slot named by ControllerOf, even when it isn't slot zero.
                    is EffectTarget.PlayerRef -> ((leaf.decisionMaker as EffectTarget.PlayerRef).player as? Player.ControllerOf)
                        ?.let { slotOf(it.entity, requirements) }
                    else -> leaf.decisionMaker?.let { slotOf(it, requirements) }
                }
                for (slot in requirements.indices) {
                    val reading = taken[slot]
                    if (reading != TargetPolarity.UNKNOWN && reading == declined[slot]) perSlot[slot] += reading
                    else if (slot == decider && (reading == TargetPolarity.UNKNOWN) != (declined[slot] == TargetPolarity.UNKNOWN)) {
                        perSlot[slot] += if (reading == TargetPolarity.UNKNOWN) declined[slot] else reading
                    }
                }
                continue
            }
            // "… to each of X target creatures" (Spinning Wheel Kick) visits one declaration's
            // targets as `IterationEntity`; the body's other references keep their own slots.
            val space = (leaf as? ForEachEffect)?.space
            // "Counter target spell unless its controller pays {1} and 1 life" (Mundungu): asked of the
            // spell's controller, so what happens to the target is the branch they didn't buy off.
            if (space is IterationSpace.Players && space.players is Player.ControllerOf) {
                // The controller of the template is the one player *not* getting a copy
                // (Glimmervoid Basin). Choosing an opposing creature gives us its copy.
                val body = (leaf as ForEachEffect).body
                val copies = body as? ForEachEffect
                val copy = copies?.body as? CreateTokenCopyOfTargetEffect
                if (copies?.space == IterationSpace.Players(Player.EachOtherPlayer) &&
                    copy != null && copy.controller == null && copy.target == (space.players as Player.ControllerOf).entity
                ) {
                    slotOf(copy.target, requirements)?.let { perSlot[it] += TargetPolarity.HARMFUL }
                    continue
                }
                val offer = body as? GatedEffect
                val unpaid = offer?.otherwise
                if (unpaid != null && EffectWalker.payoffLeaves(offer.then).isEmpty()) {
                    forRequirements(unpaid, requirements, definitions, source).forEachIndexed { slot, reading ->
                        if (reading != TargetPolarity.UNKNOWN) perSlot[slot] += reading
                    }
                    continue
                }
            }
            // "Target creature gains protection from each of the chosen colors" (Floating Shield): the
            // body repeats per color on the same targets, so each slot reads as the body does.
            if (space is IterationSpace.ChosenColorsOf || space is IterationSpace.ColorsOf) {
                // Samite Elder uses our permanent only as a color reference.
                if (space is IterationSpace.ColorsOf) {
                    ownSideSlot(space.source, requirements)?.let { perSlot[it] += TargetPolarity.FLEXIBLE }
                }
                forRequirements((leaf as ForEachEffect).body, requirements, definitions, source).forEachIndexed { slot, reading ->
                    if (reading != TargetPolarity.UNKNOWN) perSlot[slot] += reading
                }
                continue
            }
            if (space is IterationSpace.TargetsOf) {
                val iterated = requirements.indexOfFirst { it.id == space.group }
                // A counter in a named loop acts on this group, not the spell's other targets.
                if (iterated >= 0 && leaf.body is CounterEffect) {
                    implicitTargetPolarity(leaf.body)?.let { perSlot[iterated] += it }
                }
                // "Target player shuffles up to three target cards from their graveyard into their
                // library" (Memory's Journey, Loaming Shaman, Quandrix Command): whose graveyard is
                // the player slot's call — our own to recycle what we want to draw again, or theirs
                // to take back what their recursion wants. Either way, so the board decides; and
                // the player named is the same choice.
                // A group exiled from a graveyard (Rapid Decay) denies those cards to their owner.
                val move = leaf.body as? MoveToZoneEffect
                if (iterated >= 0 && move?.target == EffectTarget.IterationEntity &&
                    move.fromZone == Zone.GRAVEYARD && move.destination == Zone.EXILE
                ) {
                    perSlot[iterated] += TargetPolarity.HARMFUL
                    continue
                }
                val recycled = iterated.takeIf { it >= 0 }?.let { recycledGraveyardOfTargetPlayer(leaf.body, requirements, it) }
                if (recycled != null) {
                    perSlot[iterated] += TargetPolarity.FLEXIBLE
                    perSlot[recycled] += TargetPolarity.FLEXIBLE
                    continue
                }
                for (inner in EffectWalker.payoffLeaves(leaf.body)) {
                    // The chosen defender receives the attacks. The attacker slot can
                    // redirect either our own attackers or an opposing army.
                    if (inner is ReselectAttackDefenderEffect) {
                        inner.defender?.let { defender ->
                            slotOf(defender, requirements)?.let { perSlot[it] += TargetPolarity.HARMFUL }
                        }
                    }
                    // A group of our team's creatures can lend their power to one bite (Combo
                    // Attack). The victim is still the separate slot named by the damage effect.
                    if (iterated >= 0 && inner is DealDamageEffect && inner.damageSource == EffectTarget.IterationEntity) {
                        val filter = objectFilter(requirements[iterated])
                        if (filter != null && filter.alternatives.isEmpty() &&
                            (isOwnSide(requirements[iterated]) ||
                                filter.baseFilter.controllerPredicate == ControllerPredicate.Not(ControllerPredicate.ControlledByOpponent))
                        ) biteSources += iterated
                    }
                    // A group of returns benefits the owner of the cards just as a single return
                    // does. Bind the iterated card to its own requirement for the zone check.
                    if (inner is MoveToZoneEffect && inner.target == EffectTarget.IterationEntity && iterated >= 0 &&
                        recursionSlot(inner.copy(target = EffectTarget.ContextTarget(iterated)), requirements) != null
                    ) {
                        recursions += iterated
                        continue
                    }
                    for ((target, polarity) in classify(inner, definitions, source)) {
                        val slot = if (target == EffectTarget.IterationEntity) iterated.takeIf { it >= 0 }
                            else slotOf(target, requirements)
                        slot?.let { perSlot[it] += polarity }
                    }
                }
                continue
            }
            // "One or two target creatures you control each deal damage equal to their power to
            // target creature an opponent controls" (Common Goal): the pipeline gathers its own
            // chosen targets and loops over them, so `IterationEntity` spans several slots and names
            // none. The body's other references keep their own slots (the victim); a bite drawing
            // its damage from the iterated creature lends the power of every own-side slot.
            // A loop over a collection the pipeline gathered without targeting — "attach any number
            // of Equipment you control to target creature you control" (Beatrix, Loyal General) —
            // visits untargeted objects as `IterationEntity`, which names no slot either; the body's
            // other references (the creature) keep theirs.
            // "For each kind of counter on target permanent, put another counter of that kind on it
            // or remove one from it" (Dramatist's Puppet, Quarry Hauler): which kinds are there is
            // only known on resolution, and each is ours to grow or strip — more +1/+1 or loyalty on
            // our own, a -1/-1 or stun taken off it, the reverse on theirs. Either side, as bounce is.
            if (space is IterationSpace.CounterKindsOn && readsPerCounterKind((leaf as ForEachEffect).body)) {
                slotOf(space.entity, requirements)?.let { perSlot[it] += TargetPolarity.FLEXIBLE }
                continue
            }
            if (space is IterationSpace.Collection) {
                val chosenTargets = space.collection in chosenTargetCollections(effect)
                val everyTarget = space.collection in allChosenTargets(effect)
                // "For each permanent chosen this way, its controller may exile it" (Disorienting Choice):
                // the loop collects the ones given up, and a later step exiles them together.
                val collected = (leaf as ForEachEffect).collectCollections.values
                if (everyTarget && EffectWalker.leaves(effect).any {
                        it is MoveCollectionEffect && it.from in collected &&
                            (it.destination as? CardDestination.ToZone)?.zone == Zone.EXILE
                    }) for (slot in permanentSlots(requirements)) perSlot[slot] += TargetPolarity.HARMFUL
                for (inner in EffectWalker.payoffLeaves(leaf.body)) {
                    for ((target, polarity) in classify(inner, definitions, source)) {
                        slotOf(target, requirements)?.let { perSlot[it] += polarity }
                    }
                    // "Any number of target creatures you control each become a copy of that
                    // creature until end of turn" (Polymorphous Rush): every chosen target becomes
                    // the copy. Which of ours is worth turning into it — a weak body made big, not
                    // a big one made small — is the board's question, as the copy reading below
                    // makes it for a declared `affected` slot: either way.
                    if (everyTarget && inner is BecomeBlockedEffect && inner.attacker == EffectTarget.IterationEntity) {
                        for (slot in permanentSlots(requirements)) perSlot[slot] += TargetPolarity.HARMFUL
                    }
                    // A token copy of each chosen permanent values the original as a template,
                    // just as CreateTokenCopyOfTargetEffect on a declared slot does.
                    if (everyTarget && inner is CreateTokenCopyOfTargetEffect &&
                        inner.controller == null && inner.target == EffectTarget.IterationEntity
                    ) {
                        for (slot in permanentSlots(requirements)) perSlot[slot] += TargetPolarity.FLEXIBLE
                    }
                    if (everyTarget && inner is EachPermanentBecomesCopyOfTargetEffect && inner.affected == EffectTarget.IterationEntity) {
                        for (slot in permanentSlots(requirements)) perSlot[slot] += TargetPolarity.FLEXIBLE
                    }
                    if (chosenTargets && inner is DealDamageEffect && inner.damageSource == EffectTarget.IterationEntity) {
                        biteSources += requirements.indices.filter { isOwnSide(requirements[it]) }
                    }
                }
                continue
            }
            // "Creatures target player controls get +3/+3" / "… deals 2 damage to each creature
            // target player controls" (the Lorwyn Eclipsed Commands): the group is that player's
            // creatures, so whatever the body does to each of them it does to the player's side.
            // The pump wants us, the sweep wants them. The body's other references keep their slots.
            // A group no target player owns ("each creature you control with a +1/+1 counter on it
            // deals damage equal to its power to that creature", Nissa's Judgment) names no slot
            // for `IterationEntity`, but the victim its body bites is still the slot it names.
            if (space is IterationSpace.Group) {
                val groupOwner = groupOwnerSlot(space, requirements)
                // The target and its attachments form a group, but the return or removal
                // still acts on the chosen object itself (Word of Undoing).
                val members = namedMembers(space.filter.baseFilter, requirements)
                for (inner in EffectWalker.payoffLeaves(leaf.body)) {
                    // "Target creature you control deals damage to each other creature" (Waltz
                    // of Rage). Only the first target is excluded, so only it lends power safely.
                    if (space.filter.excludeTarget && inner is DealDamageEffect &&
                        inner.target == EffectTarget.IterationEntity && biteSourceSlot(inner, requirements) == 0
                    ) biteSources += 0
                    // Returning a player's commanders to the command zone removes them from that player's board.
                    // A bare move to the command zone says nothing about the origin or the card.
                    val readings = if (inner is MoveToZoneEffect && inner.target == EffectTarget.IterationEntity &&
                        inner.destination == Zone.COMMAND && (inner.fromZone == null || inner.fromZone == Zone.BATTLEFIELD) &&
                        StatePredicate.IsCommander in space.filter.baseFilter.statePredicates
                    ) listOf(inner.target to TargetPolarity.HARMFUL)
                    // "All lands target player controls become 3/3 creatures until end of turn"
                    // (Jolrael, Empress of Beasts): a board of bodies for that player, the group
                    // form of the single land's animate ([animateSlots]).
                    else if (inner is BecomeCreatureEffect && inner.target == EffectTarget.IterationEntity &&
                        baseStatsPolarity(inner.power, inner.toughness) == null && excludesCreatures(space.filter.baseFilter)
                    ) listOf(inner.target to TargetPolarity.BENEFICIAL)
                    else classify(inner, definitions, source)
                    for ((target, polarity) in readings) {
                        if (target == EffectTarget.IterationEntity) {
                            for (member in members) perSlot[member] += polarity
                        }
                        val slot = if (target == EffectTarget.IterationEntity) groupOwner else slotOf(target, requirements)
                        slot?.let { perSlot[it] += polarity }
                    }
                }
                continue
            }
            if (leaf is GatherCardsEffect) {
                attachmentRemovalSlot(leaf, effect, requirements)?.let { perSlot[it] += TargetPolarity.HARMFUL }
                rehostedAttachmentSlot(leaf, effect, requirements)?.let { perSlot[it] += TargetPolarity.FLEXIBLE }
                val top = leaf.source as? CardSource.TopOfLibrary
                if (top != null) {
                    val slot = playerSlotOf(top.player, requirements)
                    // "Look at the top three cards of target player's library, then put them back in
                    // any order" (Architects of Will, Natural Selection): nothing changes zone, the
                    // library is only arranged — our draws set up, or an opponent's buried. Either side.
                    if (CardIntentAnalyzer.reordersTargetLibraryTop(EffectWalker.payoffLeaves(effect))) {
                        slot?.let { perSlot[it] += TargetPolarity.FLEXIBLE }
                        continue
                    }
                    // "Look at the top card of target player's library" (Merfolk Observer, Mishra's
                    // Bauble) moves nothing: information, read like a look at their hand — only
                    // worth having about someone else.
                    val reading = if (top.isMill) TargetPolarity.HARMFUL else libraryTopPolarity(
                        setOf(leaf.storeAs), effect,
                        unmoved = TargetPolarity.HARMFUL.takeIf { !top.isScry && !top.isSurveil },
                    )
                    if (reading != null) slot?.let { perSlot[it] += reading }
                }
            }
            // "Target player reveals cards from the top of their library until they reveal a land
            // card, then puts those cards into their graveyard" (Balustrade Spy): a dig of unknown
            // depth off that player's top, read as the fixed-count gather above — binned, it is a mill.
            // "Search your library for a Curse card, put it onto the battlefield attached to target
            // player" (Bitterheart Witch): the player gets the Curse it is made to wear, and every
            // Curse is an Aura aimed at its player's harm — the reading the enchanted-player move of
            // Curse of Misfortunes gets ([enchantedPlayerCurseMoves]).
            if (leaf is MoveCollectionEffect && leaf.from in curseGatherKeys(effect)) {
                leaf.attachTo?.let { slotOf(it, requirements) }?.let { perSlot[it] += TargetPolarity.HARMFUL }
            }
            // "Search your graveyard and/or library for a card named Arachnus Web and put it onto the
            // battlefield attached to target creature" (Arachnus Spinner): the named Aura is known, so
            // the target reads as wearing it would — the enchant reading the cast Aura gets.
            if (leaf is MoveCollectionEffect && leaf.attachTo != null) {
                namedAuraGathers(effect, definitions)[leaf.from]?.let { aura ->
                    slotOf(leaf.attachTo!!, requirements)?.let { perSlot[it] += attachmentPolarity(aura, definitions) }
                }
            }
            if (leaf is GatherUntilMatchEffect) {
                val reading = libraryTopPolarity(setOf(leaf.storeMatch, leaf.storeRevealed), effect)
                    ?: TargetPolarity.FLEXIBLE.takeIf { copiesLibraryMatch(leaf, effect) }
                if (reading != null) playerSlotOf(leaf.player, requirements)?.let { perSlot[it] += reading }
            }
            // The muzzled player's slot reads here; the shield's own recipient (if it targets
            // one) still reads through the classification below.
            preventionSourceOwnerSlot(leaf, requirements)?.let { perSlot[it] += TargetPolarity.HARMFUL }
            preventionSparedSlot(leaf, requirements)?.let { perSlot[it] += TargetPolarity.BENEFICIAL }
            // "During target opponent's next turn, creatures that player controls attack Gideon Jura
            // if able" (Gideon Jura): a group attack requirement over a target player's creatures
            // takes that player's attack choice away — the group mirror of MarkMustAttackEffect.
            // Preventing that player's creatures from blocking also takes a combat choice away.
            val restrictedGroup = when (leaf) {
                is MustAttackGroupEffect -> leaf.filter
                is CantBlockGroupEffect -> leaf.filter
                else -> null
            }
            if (restrictedGroup != null) {
                controllingPlayerSlot(restrictedGroup.baseFilter, requirements)?.let { perSlot[it] += TargetPolarity.HARMFUL }
            }
            val protectedCombatant = combatPartnerSweepSlot(leaf, requirements)
            if (protectedCombatant != null) {
                perSlot[protectedCombatant] += TargetPolarity.BENEFICIAL
                continue
            }
            val offenceWatch = offenceWatchSlot(leaf, requirements)
            if (offenceWatch != null) {
                perSlot[offenceWatch] += TargetPolarity.BENEFICIAL
                continue
            }
            val deathWatch = deathShieldSlot(leaf, requirements)
            if (deathWatch != null) {
                perSlot[deathWatch] += TargetPolarity.BENEFICIAL
                continue
            }
            val damageWatch = damageWatchSlot(leaf, requirements)
            if (damageWatch != null) {
                perSlot[damageWatch] += TargetPolarity.FLEXIBLE
                continue
            }
            if (leaf is DealDamageEffect) {
                // A player counted to size damage to a different target is a reference only.
                damageCountedPlayers(leaf.amount).mapNotNull { playerSlotOf(it, requirements) }
                    .filter { it != slotOf(leaf.target, requirements) }
                    .forEach { perSlot[it] += TargetPolarity.FLEXIBLE }
            }
            val measured = measuredPlayerSlots(leaf, requirements, stored)
            if (measured.isNotEmpty()) {
                measured.forEach { perSlot[it] += TargetPolarity.FLEXIBLE }
                continue
            }
            val recursion = recursionSlot(leaf, requirements)
            val copy = ownCopySlot(leaf, requirements)
            val gift = tokenGiftSlot(leaf, requirements)
            val exchange = exchangeSlots(leaf, requirements)
            // A card exiled or tucked out of a graveyard that may be an opponent's (Scavenging Ooze,
            // Junktroller): graveyard hate, aimed at the card a recursion would want back. Exiled to
            // be used (The Scarab God's token copy, Dimir Doppelganger) it is the best card on
            // either side: the slot reads as the recursion it is.
            val graveyardSlot = (leaf as? MoveToZoneEffect)
                ?.takeIf { CardIntentAnalyzer.graveyardMoveOf(it, requirements) == CardIntentAnalyzer.GraveyardMove.HATE }
                ?.let { slotOf(it.target, requirements) }
            val reused = graveyardSlot != null && CardIntentAnalyzer.usesTheExiledCard(EffectWalker.payoffLeaves(effect))
            val hate = graveyardSlot.takeIf { !reused }
            if (reused) recursions += graveyardSlot!!
            if (recursion != null) {
                recursions += recursion
            } else if (hate != null) {
                perSlot[hate] += TargetPolarity.HARMFUL
            } else if (copy != null) {
                perSlot[copy] += TargetPolarity.BENEFICIAL
                // What becomes the copy of our best permanent is still the board's question.
                if (leaf is EachPermanentBecomesCopyOfTargetEffect) {
                    leaf.affected?.let { slotOf(it, requirements) }?.let { perSlot[it] += TargetPolarity.FLEXIBLE }
                }
            } else if (gift != null) {
                perSlot[gift.first] += gift.second
            } else if (exchange != null) {
                for ((slot, polarity) in exchange) perSlot[slot] += polarity
            } else {
                for ((target, polarity) in classify(withStoredNumbers(withRequirementZone(leaf, requirements), stored), definitions, source)) {
                    // "Target spell's controller" may name the spell through its declared binding.
                    val controller = (target as? EffectTarget.PlayerRef)?.player as? Player.ControllerOf
                    if (target == EffectTarget.TargetController || controller?.entity?.let { slotOf(it, requirements) } == 0) {
                        controllerReadings += polarity
                    }
                    val slot = slotOf(target, requirements) ?: continue
                    perSlot[slot] += polarity
                }
                biteSourceSlot(leaf, requirements)?.let { biteSources += it }
                biteSources += damageMeasureSlots(leaf, requirements)
            }
            if (requirements.size == 1) implicitTargetPolarity(leaf)?.let { perSlot[0] += it }
            // "Counter target spell. You may shuffle up to one target card from your graveyard into
            // your library" (Put Away): beside other targets, a stack leaf still acts on the one
            // slot that chooses a spell — the divided-damage leaf reads its own slots below.
            else if (leaf !is DividedDamageEffect) implicitTargetPolarity(leaf)?.let { polarity ->
                requirements.indices.singleOrNull { objectFilter(requirements[it])?.zone == Zone.STACK }
                    ?.let { perSlot[it] += polarity }
            }
            // "Untap up to two target creatures and up to two target lands" (Nissa, Genesis Mage)
            // gathers every chosen target and taps or untaps the lot: each object slot gets what the
            // single-target [TapUntapEffect] gives its one — an untap helps, a tap hurts.
            if (leaf is TapUntapCollectionEffect) {
                for (gather in targetLeaves(effect).filterIsInstance<GatherCardsEffect>()) {
                    val holder = when (val source = gather.source) {
                        is CardSource.BattlefieldMatching -> source.player
                        is CardSource.ControlledPermanents -> source.player
                        else -> continue
                    }
                    if (leaf.collectionName != gather.storeAs) continue
                    playerSlotOf(holder, requirements)?.let {
                        // The caster can choose either direction for this group (Turnabout).
                        val flexible = targetLeaves(effect).filterIsInstance<TapUntapCollectionEffect>()
                            .any { other -> other.collectionName == leaf.collectionName && other.tap != leaf.tap }
                        perSlot[it] += when {
                            flexible -> TargetPolarity.FLEXIBLE
                            leaf.tap -> TargetPolarity.HARMFUL
                            else -> TargetPolarity.BENEFICIAL
                        }
                    }
                }
            }
            if (leaf is TapUntapCollectionEffect && leaf.collectionName in allChosenTargets(effect)) {
                val polarity = if (leaf.tap) TargetPolarity.HARMFUL else TargetPolarity.BENEFICIAL
                for (slot in objectSlots(requirements)) perSlot[slot] += polarity
            }
            // "You may destroy another target creature. If a creature is destroyed this way, you gain
            // life equal to its toughness" (Noxious Gearhulk) gathers its chosen targets and moves
            // them to a graveyard or exile itself, to track what left: the single-target destroy or
            // exile it is, on every permanent slot. A blink that brings them back is not this.
            if (leaf is MoveCollectionEffect && removesChosenTargets(leaf, effect)) {
                val polarity = if (remainderCounters(leaf, effect) == TargetPolarity.BENEFICIAL) {
                    TargetPolarity.FLEXIBLE
                } else TargetPolarity.HARMFUL
                for (slot in permanentSlots(requirements)) perSlot[slot] += polarity
            }
            // "Destroy target nonland permanent and all other permanents with the same name" (Maelstrom
            // Pulse, Sever the Bloodline) gathers the target and its namesakes in one board sweep.
            if (leaf is MoveCollectionEffect && removesForGood(leaf, effect)) {
                for ((slot, polarity) in sweptTargetSlots(leaf.from, effect, requirements)) perSlot[slot] += polarity
            }
            // "Exile X target cards from target player's graveyard. For each card exiled this way …"
            // (Suffer the Past) gathers its chosen graveyard cards and exiles them, to count what
            // left: the single-card graveyard hate above ([CardIntentAnalyzer.graveyardMoveOf]) on
            // every graveyard slot that may hold an opponent's card — unless the exiled cards are
            // then put to use, which makes them the best cards on either side instead.
            if (leaf is MoveCollectionEffect && leaf.from in allChosenTargets(effect) &&
                (leaf.destination as? CardDestination.ToZone)?.zone == Zone.EXILE &&
                !CardIntentAnalyzer.usesTheExiledCard(EffectWalker.payoffLeaves(effect))
            ) {
                for (slot in hateGraveyardSlots(requirements)) perSlot[slot] += TargetPolarity.HARMFUL
                // "Exile X target creature cards from your graveyard. For each creature card exiled
                // this way, create a 2/2 black Zombie" (Midnight Ritual): confined to our own
                // graveyard, the exile is the price of what it counts — the single-card exile from
                // our own graveyard (Patchwork Crawler) on every slot, so our worst cards pay it. A
                // slot whose name the effect then tutors for (Secret Salvage) is our pick instead.
                val namedTutor = namedTutorSlots(effect, requirements)
                for (slot in ownGraveyardSlots(requirements) - namedTutor.toSet()) {
                    perSlot[slot] += TargetPolarity.HARMFUL
                }
            }
            // "Return any number of target nonland, nontoken permanents you control to their owners'
            // hands. Draw a card for each card returned to your hand this way" (Paradoxical Outcome)
            // gathers its chosen targets and bounces the lot, to count what reached a hand: the
            // single-target bounce ([classify]'s move to hand) on every permanent slot. Even kept on
            // our own side it stays two-sided: a save and an ETB re-buy, but one paid for in tempo,
            // so which of ours are worth the card is the simulation's question, not "our best first".
            if (leaf is MoveCollectionEffect && (leaf.destination as? CardDestination.ToZone)?.zone == Zone.HAND) {
                for (slot in bouncedSlots(leaf, effect, requirements)) perSlot[slot] += TargetPolarity.FLEXIBLE
            }
            // "N damage divided as you choose among …" across several requirements (the single-slot
            // case is [implicitTargetPolarity]'s): damage to every target of the requirement it is
            // scoped to (Magma Opus's `among`), or to every target of the ability when unscoped.
            if (leaf is DividedDamageEffect && requirements.size > 1) {
                val scoped = leaf.among?.let { id -> requirements.indices.filter { requirements[it].id == id } }
                for (slot in scoped ?: requirements.indices.toList()) perSlot[slot] += TargetPolarity.HARMFUL
            }
            // "Prevent the next 5 damage … to any number of targets, divided as you choose" (Angel of
            // Salvation, Remedy) names no target either: every one of them gets a shield.
            if (leaf is PreventDamageEffect && leaf.dividedAmongTargets) {
                requirements.indices.forEach { perSlot[it] += TargetPolarity.BENEFICIAL }
            }
            // "Distribute N counters among …" names no target either: the counter it divides is what
            // each target gets (Biogenic Upgrade's +1/+1, Armament Corps' +1/+1 among ours).
            if (leaf is DistributeCountersAmongTargetsEffect) {
                val scoped = leaf.among?.let { id -> requirements.indices.filter { requirements[it].id == id } }
                counterPolarity(leaf.counterType)?.let { polarity ->
                    (scoped ?: requirements.indices.toList()).forEach { perSlot[it] += polarity }
                }
            }
        }
        // Getting a card back is the point of a recursion slot: a finality or -1/-1 counter it
        // comes back with (Rite of the Moth, Soulcoil Viper) is the price, not the other side of it.
        // A bite's source only lends its power while nothing else touches it: Self-Destruct deals
        // the damage back to it and Burn Together sacrifices it — a price, not a free lend. An
        // unread leaf counts too: it leaves no reading in the slot, but it still names it.
        val leaves = targetLeaves(effect)
        // Goad beside a pump or evasion can arm an opposing creature against a third player.
        // The value of the gift and the forced attack depends on the board.
        for (goad in leaves.filterIsInstance<com.wingedsheep.sdk.scripting.effects.GoadEffect>()) {
            val slot = slotOf(goad.target, requirements) ?: continue
            if (TargetPolarity.BENEFICIAL in perSlot[slot] && TargetPolarity.HARMFUL in perSlot[slot]) {
                perSlot[slot].clear()
                perSlot[slot] += TargetPolarity.FLEXIBLE
            }
        }
        // A delayed blink can shelter our creature or remove an opponent's blocker.
        for (target in CardIntentAnalyzer.trackedBlinkTargets(effect)) {
            val slot = slotOf(target, requirements) ?: continue
            if (perSlot[slot].isEmpty()) perSlot[slot] += TargetPolarity.FLEXIBLE
        }
        if (requirements.size == 1 && perSlot[0].isEmpty()) {
            val filter = objectFilter(requirements.single())?.baseFilter
            when {
                // We can shuffle away a bad top card or disrupt an opponent's tutor.
                leaves.singleOrNull() is ShuffleLibraryEffect && requirements.single() is TargetPlayer ->
                    perSlot[0] += TargetPolarity.FLEXIBLE
                requirements.single() is TargetOpponent && leaves.filterIsInstance<RegenerateEffect>().any { shield ->
                    shield.whenRegenerated?.let { draw -> EffectWalker.payoffLeaves(draw).any { it is DrawCardsEffect } } == true
                } -> perSlot[0] += TargetPolarity.BENEFICIAL
                // The target supplies the opposing combat stats for a defensive adjustment.
                filter?.statePredicates?.contains(StatePredicate.IsCombatPairedWithSource) == true &&
                    leaves.any { it is SetBaseStatsEffect && it.target == EffectTarget.Self } ->
                    perSlot[0] += TargetPolarity.HARMFUL
                filter?.controllerPredicate == ControllerPredicate.OwnedByYou &&
                    leaves.filterIsInstance<GatherCardsEffect>().any { gather ->
                        gather.source is CardSource.AttachedTo && leaves.any { it is MoveCollectionEffect &&
                            it.from == gather.storeAs && (it.destination as? CardDestination.ToZone)?.zone == Zone.HAND }
                    } -> perSlot[0] += TargetPolarity.BENEFICIAL
                CardIntentAnalyzer.recyclesChosenGraveyardTargets(effect, requirements) ->
                    perSlot[0] += if (filter?.controllerPredicate == ControllerPredicate.OwnedByOpponent)
                        TargetPolarity.HARMFUL else TargetPolarity.BENEFICIAL
            }
        }
        // "Target opponent looks at the top four cards of your library and separates them into a
        // face-down pile and a face-up pile" (Fortune's Favor, Sauron's Ransom), "target opponent
        // chooses two of those cards" (Gifts Ungiven): the slot only names who decides a split of our
        // cards ([Chooser.TargetPlayer]). The decider works against us, so it is the opponent's side
        // — and an opponent slot can't name anyone else. Only when nothing else reads the slot.
        // A target opponent who secretly chooses a number against us (Expert-Level Safe) is the same,
        // as is one who decides a punisher gate whose branches both pay us (Covenant of Minds).
        if (perSlot[0].isEmpty() && (decidedByTargetOpponent(leaves, requirements) || secretlyChoosesAgainstUs(effect, requirements))) {
            perSlot[0] += TargetPolarity.HARMFUL
        }
        // A player whose board sets a subsequent group's size (Reap) is a reference,
        // not a recipient of the returned cards. Compare the legal choices by simulation.
        for ((index, req) in requirements.withIndex()) {
            if (req !is TargetOpponent || req.id == null || perSlot[index].isNotEmpty()) continue
            if (requirements.drop(index + 1).any {
                    val count = it.dynamicMaxCount as? DynamicAmount.AggregateBattlefield
                    (count?.player as? Player.BoundVariable)?.name == req.id
                }) perSlot[index] += TargetPolarity.FLEXIBLE
        }
        // "Target opponent gets an emblem with 'Whenever a player draws a card, you lose 2 life'"
        // (Ob Nixilis Reignited's −8): inside an iteration over the targeted player, `you` is that
        // player, so the life the body costs them is harm aimed at the slot — as is an emblem that
        // pumps each creature attacking them (Garruk, Apex Predator's −8). Only when nothing else
        // reads it.
        for (each in leaves.filterIsInstance<ForEachEffect>()) {
            val players = (each.space as? IterationSpace.Players)?.players ?: continue
            for ((slot, reading) in playerLoopReadings(players, each, leaves, requirements)) {
                if (perSlot[slot].isEmpty()) perSlot[slot] += reading
            }
            // Each targeted player trades cards in hand for bodies. Either side can be
            // useful, especially when our draw scales with the total number manifested.
            if (players == Player.EachTargetedPlayer && CardIntentAnalyzer.manifestsFromHand(each.body)) {
                for (slot in requirements.indices) {
                    if (requirements[slot] is TargetPlayer && perSlot[slot].isEmpty()) perSlot[slot] += TargetPolarity.FLEXIBLE
                }
            }
            if (players != Player.TargetPlayer && players != Player.TargetOpponent) continue
            val slot = requirements.indices.filter { requirements[it] is TargetPlayer || requirements[it] is TargetOpponent }.singleOrNull() ?: continue
            if (perSlot[slot].isEmpty() && (CardIntentAnalyzer.visitedPlayerLosesLife(each.body) ||
                    CardIntentAnalyzer.visitedPlayerDiscardsIndividually(each.body) ||
                    CardIntentAnalyzer.visitedPlayerArmsTheirAttackers(each.body))
            ) perSlot[slot] += TargetPolarity.HARMFUL
        }
        // "Deals damage to target spell's controller equal to that spell's mana value" (Refuse),
        // "that creature deals damage equal to its power to its controller" (Backlash): harm aimed
        // at the first target's controller is harm to that object's side, so the object to name is
        // an opponent's. Only when nothing else reads the slot and the harm is all there is — a
        // gift to the controller beside removal ("its controller gains life") is the price.
        if (perSlot[0].isEmpty() && controllerReadings.isNotEmpty() &&
            controllerReadings.all { it == TargetPolarity.HARMFUL } &&
            requirements[0].let { it !is TargetPlayer && it !is TargetOpponent }
        ) perSlot[0] += TargetPolarity.HARMFUL
        // Graveyard cards a pipeline brings onto our battlefield, however it splits them first
        // (Boneyard Parley's piles): the best creature card in any graveyard is the one to name.
        if (CardIntentAnalyzer.reanimatesChosenGraveyardTargets(effect, requirements) ||
            CardIntentAnalyzer.takesGraveyardTargetsFaceDown(effect, requirements)
        ) recursions += requirements.indices
        // Graveyard cards a pipeline exiles to use — "exile X target creature cards from your
        // graveyard; for each, create a token that's a copy of it" (Hour of Eternity): the single-card
        // exile-and-copy above (The Scarab God), as a pipeline. The best card is the one to name.
        if (CardIntentAnalyzer.exilesChosenGraveyardTargetsToUse(effect, requirements)) recursions += requirements.indices
        if (CardIntentAnalyzer.exiledCardHitsSource(effect, requirements)) perSlot.single() += TargetPolarity.HARMFUL
        // Graveyard cards a pipeline returns to our hand (Wildest Dreams): the best card is the one to name.
        if (CardIntentAnalyzer.returnsChosenGraveyardTargetsToHand(effect, requirements)) recursions += requirements.indices
        // A single graveyard target a pipeline returns (Foul Renewal), or graveyard targets it puts
        // back on top of our library (Gravepurge): the single-card recursion as gather + move.
        recursions += pipelineGraveyardReturnSlots(effect, requirements)
        // Graveyard cards a pipeline lets us cast (Zul Ashur, Torrential Gearhulk): recursion by way of the stack.
        recursions += castGraveyardSlots(effect, requirements)
        for (slot in ownerRecastSlots(effect, requirements)) perSlot[slot] += TargetPolarity.FLEXIBLE
        if (ownersPutTargetsOnTop(effect)) for (slot in permanentSlots(requirements)) perSlot[slot] += TargetPolarity.HARMFUL
        // "Exile up to two target creatures you control, then return those cards to the battlefield"
        // (Illusionist's Stratagem) as a pipeline: the blink [EffectWalker.blinkMoves] reads in its
        // single-move spelling — a save and an ETB re-buy on ours, either way on anyone's.
        for (slot in pipelineBlinkSlots(effect, requirements)) {
            perSlot[slot] += if (isOwnSide(requirements[slot])) TargetPolarity.BENEFICIAL else TargetPolarity.FLEXIBLE
        }
        // "Exile target nonland card from your graveyard. Search your library for any number of cards
        // with the same name as that card … put them into your hand" (Secret Salvage): a tutor keyed on
        // a card of ours, so the slot is our own pick — the name with copies left to find.
        for (slot in namedTutorSlots(effect, requirements)) perSlot[slot] += TargetPolarity.BENEFICIAL
        flashbackTutorSlot(leaves, requirements)?.let { perSlot[it] += TargetPolarity.BENEFICIAL }
        for (slot in pipelineRemovalSlots(effect, requirements)) perSlot[slot] += TargetPolarity.HARMFUL
        // "Any number of target players each discard their hands ... if you discarded a card
        // this way, draw seven cards": include ourselves for a refill as well as opponents
        // for disruption. Simulation can compare the two uses of the one multi-player slot.
        if (requirements.singleOrNull() is TargetPlayer && perSlot[0].isEmpty() && groupDiscardRefillsUs(effect, leaves)) {
            perSlot[0] += TargetPolarity.FLEXIBLE
        }
        for (slot in lossSlots(leaves, requirements)) {
            if (TargetPolarity.BENEFICIAL !in perSlot[slot]) perSlot[slot] += TargetPolarity.HARMFUL
        }
        // "Target player discards their hand unless they pay 7 life" (Tyrannize): a punisher whose
        // suffer strips the payer's own cards as a pipeline, which [punisherReading]'s per-leaf
        // reading can't see. Paid or not, the slot loses something — its cards or the payment —
        // so it reads as the loss the suffer is, read through [lossSlots] as a bare discard would be.
        for (punisher in leaves.filterIsInstance<PayOrSufferEffect>()) {
            val slot = slotOf(punisher.player, requirements) ?: continue
            if (slot in lossSlots(targetLeaves(punisher.suffer), requirements) && TargetPolarity.BENEFICIAL !in perSlot[slot]) {
                perSlot[slot] += TargetPolarity.HARMFUL
            }
        }
        for (slot in refillSlots(leaves, requirements)) {
            if (perSlot[slot].isEmpty()) perSlot[slot] += TargetPolarity.BENEFICIAL
        }
        // "Put the top card of target player's graveyard on top of their library" (Guiding Spirit): a
        // redraw for us, or a dead draw for them. "Target player shuffles up to four target cards from
        // their graveyard into their library" (Rite of Renewal): our cards recycled, or their graveyard
        // emptied. Either side, so the board decides.
        for (slot in graveyardToLibrarySlots(leaves, requirements)) perSlot[slot] += TargetPolarity.FLEXIBLE
        for (slot in measuredGainSlots(leaves, requirements)) {
            if (perSlot[slot].isEmpty()) {
                perSlot[slot] += if (isOwnSide(requirements[slot])) TargetPolarity.BENEFICIAL else TargetPolarity.FLEXIBLE
            }
        }
        // A creature type set beside the base ("becomes a Frog with base power and toughness 3/3" —
        // Omnibian) changes no side, unless [TypeEvasion] already read it.
        for (slot in largeBaseSlots(leaves, requirements)) {
            val alone = perSlot[slot].isEmpty() &&
                leaves.none { it !is SetBaseStatsEffect && it !is SetCreatureSubtypesEffect && touchesOtherwise(it, requirements[slot], slot, definitions, source) }
            if (alone) perSlot[slot] += TargetPolarity.FLEXIBLE
        }
        // "Target permanent becomes an artifact in addition to its other types until end of turn"
        // (Argent Mutation, Liquimetal Coating): a type on its own fights nothing. Its worth is what
        // the new type exposes — their land turned into an artifact our removal now reaches — or
        // enables — our creature counted by an artifact payoff — so neither side is fixed. Only when
        // nothing else reads the slot: beside a lock (Xathrid Gorgon's petrify) the lock decides.
        // A creature type added to the same target (Mech Hangar's "becomes an artifact creature")
        // is an animation, not a bare type, so that slot isn't read here.
        val addsType = leaves.filterIsInstance<AddCardTypeEffect>()
        val animated = addsType.filter { it.cardType.equals("CREATURE", ignoreCase = true) }
            .mapNotNull { slotOf(it.target, requirements) }.toSet()
        for (leaf in addsType) {
            val slot = slotOf(leaf.target, requirements) ?: continue
            if (slot in animated) continue
            if (perSlot[slot].isEmpty()) perSlot[slot] += TargetPolarity.FLEXIBLE
        }
        // "Target spell or permanent becomes red" (Chaoslace), "target artifact creature becomes
        // blue until end of turn" (Grand Architect): a colour fights nothing of its own. What it
        // slips (a protection from its old colour) or exposes (a colour-hate answer) is a matter of
        // the board, so neither side is fixed — unless the source itself pays off that colour on
        // its controller's side: Grand Architect's "other blue creatures you control get +1/+1" and
        // its "tap an untapped blue creature you control" mana ability want our creature blue.
        // Only when nothing else reads the slot: beside haste (Crimson Wisps) the haste decides.
        for (leaf in leaves.filterIsInstance<ChangeColorEffect>()) {
            val slot = slotOf(leaf.target, requirements) ?: continue
            if (perSlot[slot].isNotEmpty()) continue
            perSlot[slot] += if (rewardsColour(source, leaf.colors)) TargetPolarity.BENEFICIAL else TargetPolarity.FLEXIBLE
        }
        // "Target permanent becomes blue in addition to its other colors until end of turn" (Indigo
        // Faerie, Unctus): the added colour reads the same way — nothing of its own, so open to
        // either side unless the source rewards that colour on its controller's side.
        for (leaf in leaves.filterIsInstance<AddColorEffect>()) {
            val slot = slotOf(leaf.target, requirements) ?: continue
            if (perSlot[slot].isNotEmpty()) continue
            perSlot[slot] += if (rewardsColour(source, leaf.colors)) TargetPolarity.BENEFICIAL else TargetPolarity.FLEXIBLE
        }
        // "Target creature you control becomes the color or colors of your choice until end of turn"
        // (Swirling Spriggan, Scuttlemutt): the colours are picked on resolution, so nothing is known
        // to reward on either side — open to the simulation. Only when nothing else reads the slot.
        for (leaf in leaves.filterIsInstance<ChangeColorToChosenEffect>()) {
            val slot = slotOf(leaf.target, requirements) ?: continue
            if (perSlot[slot].isEmpty()) perSlot[slot] += TargetPolarity.FLEXIBLE
        }
        // "Switch target creature's power and toughness until end of turn" (Twisted Image, Strange
        // Inversion): a 0/4 wall of ours swings for four, an opposing 3/1 shrinks to a 1/3, and an
        // opposing 0/3 dies as a 3/0 — both sides can want it, so the simulation picks the creature.
        // Only when nothing else reads the slot.
        for (leaf in leaves.filterIsInstance<SwitchPowerToughnessEffect>()) {
            val slot = slotOf(leaf.target, requirements) ?: continue
            if (perSlot[slot].isEmpty()) perSlot[slot] += TargetPolarity.FLEXIBLE
        }
        // A creature type added to the animated permanent (Balduvian Frostwaker's Elemental) changes no side.
        for (slot in animateSlots(leaves, requirements)) {
            val alone = perSlot[slot].isEmpty() &&
                leaves.none { it !is BecomeCreatureEffect && it !is AddCreatureTypeEffect && touchesOtherwise(it, requirements[slot], slot, definitions, source) }
            if (alone) perSlot[slot] += if (animatesNoncreature(requirements[slot])) TargetPolarity.BENEFICIAL else TargetPolarity.FLEXIBLE
        }
        for (slot in biteSources) {
            val untouched = perSlot[slot].isEmpty() &&
                leaves.none { touchesOtherwise(it, requirements[slot], slot, definitions, source) }
            if (untouched) perSlot[slot] += TargetPolarity.BENEFICIAL
        }
        // Equip reaches only its controller's creatures (CR 702.6a), so even an Equipment whose bonus
        // can't be read one-sidedly — Blade of Shared Souls' copy trigger, a mixed +N/-N — is a
        // question of which of our creatures wears it best: open for the simulation, which sees each
        // candidate wearing it. Only when nothing else reads the slot, so a sibling leaf's reading wins.
        // A source that takes control of its host ("you control enchanted creature") attached to a
        // target steals it — Soul Seizer transforming into Ghastly Haunting onto the damaged
        // player's creature: removal for the target's side, whoever it may belong to.
        // The attach may be the payoff of an "if you do" gate ("you may transform it. If you do, attach it …").
        for (equip in EffectWalker.payoffLeaves(effect).filterIsInstance<AttachEquipmentEffect>()) {
            val slot = slotOf(equip.target, requirements) ?: continue
            if (perSlot[slot].isEmpty() && CardIntentAnalyzer.stealsItsHost(source, effect)) {
                perSlot[slot] += TargetPolarity.HARMFUL
            } else if (source != null && perSlot[slot].isEmpty() && isOwnSide(requirements[slot])) {
                perSlot[slot] += TargetPolarity.FLEXIBLE
            }
        }
        // An Aura returned attached to a target whose effect on its host can't be read one-sidedly
        // — Radiant Restraints' "creatures enchanted player controls enter tapped" is a replacement
        // effect, a veto on the Aura reading — is still aimed by the side its slot is confined to:
        // "target opponent" or "target creature an opponent controls" is a curse's victim. On our own
        // side ("target creature you control") it is, like Equip above, a question of which of our
        // creatures wears it best: open for the simulation. Only when nothing else reads the slot.
        for (aura in leaves.filterIsInstance<ReturnSelfToBattlefieldAttachedEffect>()) {
            val slot = slotOf(aura.target, requirements) ?: continue
            if (perSlot[slot].isNotEmpty()) continue
            val requirement = requirements[slot]
            when {
                requirement is TargetOpponent || isOpponentSide(requirement) -> perSlot[slot] += TargetPolarity.HARMFUL
                isOwnSide(requirement) -> perSlot[slot] += TargetPolarity.FLEXIBLE
            }
        }
        // "Remove all counters from target creature" (Perfect Intimidation) strips an opponent's
        // +1/+1 counters or frees our creature of its -1/-1 counters (blight): which side it helps is
        // the counters on the board, so both stay open for the simulation. Only when nothing else
        // reads the slot: Suncleanser's "target opponent loses all counters" is read by its lock.
        for (strip in leaves.filterIsInstance<RemoveAllCountersEffect>()) {
            val slot = slotOf(strip.target, requirements) ?: continue
            if (perSlot[slot].isEmpty()) perSlot[slot] += TargetPolarity.FLEXIBLE
        }
        // "Target opponent reveals their hand. Create two 1/1 Saprolings for each card of the chosen type
        // revealed this way" (Fertile Imagination): their hand is shown and counted, and nothing in it
        // moves. Seeing a hand is worth having about someone else, as a look at a library top is above.
        // Only when nothing else reads the slot (Blood Oath's damage reads it).
        for (gather in leaves.filterIsInstance<GatherCardsEffect>()) {
            val hand = (gather.source as? CardSource.FromZone)?.takeIf { gather.revealed && it.zone == Zone.HAND } ?: continue
            val slot = playerSlotOf(hand.player, requirements) ?: continue
            val alone = requirements[slot] is TargetOpponent && perSlot[slot].isEmpty() &&
                leaves.none { it !is GatherCardsEffect && touchesOtherwise(it, requirements[slot], slot, definitions, source) }
            if (alone) perSlot[slot] += TargetPolarity.HARMFUL
        }
        return perSlot.mapIndexed { slot, readings ->
            // A Keeper can require an opponent to be ahead without doing anything to
            // that player. Preserve the actual effect's reading when it has one.
            val comparison = (requirements[slot] as? TargetOpponent)?.restriction as? Compare
            when {
                readings.isEmpty() && comparison != null && Player.Candidate in measuredPlayers(comparison.left) &&
                    Player.You in measuredPlayers(comparison.right) -> TargetPolarity.FLEXIBLE
                slot in recursions -> TargetPolarity.BENEFICIAL
                // A damage shield on our own creature buys protection at the price of tapping it.
                isOwnSide(requirements[slot]) && leaves.any {
                    it is PreventDamageEffect && it.preventDamage && it.direction == PreventionDirection.ToTarget &&
                        slotOf(it.target, requirements) == slot
                } && leaves.any { it is TapUntapEffect && it.tap && slotOf(it.target, requirements) == slot } ->
                    TargetPolarity.BENEFICIAL
                // "Tap target creature and put a +1/+1 counter on it" (Evolution Vat): the tap is gone at
                // the next untap step and the counter stays, so it is growth at the price of a tap, which the
                // opponent's end step makes free ([SelfTapGrowthWindow]). Tapping their blocker with it
                // pays them a counter for good.
                tapsForLastingGrowth(slot, readings, leaves, requirements, definitions, source) -> TargetPolarity.BENEFICIAL
                // Removing poison trades one loss condition for damage. Either side can be right.
                leaves.any { it is RemoveAllCountersOfTypeEffect && it.counterType == CounterType.POISON &&
                    slotOf(it.target, requirements) == slot } &&
                    leaves.any { it is DealDamageEffect && slotOf(it.target, requirements) == slot } ->
                    TargetPolarity.FLEXIBLE
                // Goad coupled with a counter or evasion (Bhaal, Sly Instigator) gives a
                // stronger attacker to the player we force to attack. Simulate that trade.
                readings.toSet() == setOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL) &&
                    leaves.filter { leaf -> classify(leaf, definitions, source).any { (target, polarity) ->
                        slotOf(target, requirements) == slot && polarity == TargetPolarity.HARMFUL
                    } }.let { harmful -> harmful.isNotEmpty() && harmful.all { it is GoadEffect } } ->
                    TargetPolarity.FLEXIBLE
                // Damage paid on our own creature alongside a gift is understood, but still
                // costs toughness. Simulation must compare survival instead of assuming a boon.
                isOwnSide(requirements[slot]) &&
                    readings.toSet() == setOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL) &&
                    leaves.filter { leaf -> classify(leaf, definitions, source).any { (target, polarity) ->
                        slotOf(target, requirements) == slot && polarity == TargetPolarity.HARMFUL
                    } }.let { harmful -> harmful.isNotEmpty() && harmful.all { it is DealDamageEffect } } ->
                    TargetPolarity.FLEXIBLE
                // "Loses all abilities. Put a flying, first strike and lifelink counter on it"
                // (Abigale): a vanilla creature only gains, a bomb mostly loses — the trade is the
                // creature's own abilities, which only the board shows, so both sides stay open.
                readings.toSet() == setOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL) &&
                    leaves.filter { leaf -> classify(leaf, definitions, source).any { (target, polarity) ->
                        slotOf(target, requirements) == slot && polarity == TargetPolarity.HARMFUL
                    } }.let { harmful -> harmful.isNotEmpty() && harmful.all { it is RemoveAllAbilitiesEffect } } ->
                    TargetPolarity.FLEXIBLE
                // "Put a -1/-1 counter on target creature. Then if its toughness is 1 or greater,
                // regenerate it" (Gore Vassal): the counter kills a small opposing creature, or is
                // the toll for shielding one of ours from destruction. Which side it serves is the
                // creature's toughness and the board's threats, so both stay open for the simulation.
                readings.toSet() == setOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL) &&
                    leaves.filter { leaf -> classify(leaf, definitions, source).any { (target, _) -> slotOf(target, requirements) == slot } }
                        .let { acting ->
                            acting.any { it is RegenerateEffect } &&
                                acting.all { it is RegenerateEffect || (it is AddCountersEffect && (it.counterType.ptDelta?.second ?: 0) < 0) }
                        } ->
                    TargetPolarity.FLEXIBLE
                // "Target player sacrifices a creature, then gains life equal to its toughness"
                // (Devour Flesh), or "if a Goblin is sacrificed this way, that player creates two
                // 1/1 Goblin tokens" (Warren Weirding): an edict on an opponent, or a creature we no
                // longer need cashed in for life or bodies on ourselves — which side it serves is the
                // board's to say.
                sacrificeRepaid(slot, readings, leaves, requirements, definitions, source) -> TargetPolarity.FLEXIBLE
                // "You gain control of target opponent during that player's next turn. After that
                // turn, that player takes an extra turn" (Emrakul, the Promised End): the extra turn
                // only gives back the turn the hijack took, so the slot is the hijack's victim.
                readings.toSet() == setOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL) &&
                    leaves.filter { leaf -> classify(leaf, definitions, source).any { (target, _) -> slotOf(target, requirements) == slot } }
                        .let { acting ->
                            acting.any { it is HijackNextTurnEffect } &&
                                acting.all { it is HijackNextTurnEffect || it is TakeExtraTurnEffect }
                        } ->
                    TargetPolarity.HARMFUL
                // "Prevent all damage that would be dealt to and dealt by target permanent an opponent
                // controls" (Kiora, the Crashing Wave; Dovin's −1): shielding a permanent and silencing
                // it takes it out of combat altogether. Which side that helps is the board's to say —
                // unless the slot is confined to one side: the opponent's threat disarmed, or our own
                // creature kept safe. Only where the steps otherwise disagree (Maze of Ith's untap
                // already reads the slot).
                combine(readings) == TargetPolarity.UNKNOWN && shieldsAndSilences(slot, leaves, requirements) -> when {
                    isOpponentSide(requirements[slot]) -> TargetPolarity.HARMFUL
                    isOwnSide(requirements[slot]) -> TargetPolarity.BENEFICIAL
                    else -> TargetPolarity.FLEXIBLE
                }
                // Trading toughness for flying is a legal evasion play on our own creatures.
                isOwnSide(requirements[slot]) && leaves.size == 2 &&
                    leaves.any { it is GrantKeywordEffect && it.keyword == Keyword.FLYING.name && slotOf(it.target, requirements) == slot } &&
                    leaves.any { it is SetBaseStatsEffect && it.power == null && slotOf(it.target, requirements) == slot } ->
                    TargetPolarity.BENEFICIAL
                isOwnSide(requirements[slot]) && leaves.size == 1 &&
                    leaves.any { it is MoveToZoneEffect && it.destination == Zone.LIBRARY && slotOf(it.target, requirements) == slot } ->
                    TargetPolarity.FLEXIBLE
                else -> drawPricePolarity(slot, readings, leaves, requirements, definitions, source)
                    ?: combine(readings).takeUnless { it == TargetPolarity.UNKNOWN }
                    ?: linkedTargetPolarity(effect, requirements, slot)
            }
        }
    }

    /** Follow a target through a handoff, payment or collection when its direct effects disagree
     * or the payoff never names it directly. Only read the slot that supplies that resource. */
    private fun linkedTargetPolarity(
        effect: Effect,
        requirements: List<TargetRequirement>,
        slot: Int,
    ): TargetPolarity {
        val requirement = requirements[slot]
        val filter = objectFilter(requirement)
        fun binds(target: EffectTarget) = slotOf(target, requirements) == slot
        fun playerBound(player: Player) = playerSlotOf(player, requirements) == slot
        val leaves = CardIntentAnalyzer.gateInteriorLeaves(effect)
        val moves = leaves.filterIsInstance<MoveCollectionEffect>()
        fun MoveCollectionEffect.to(zone: Zone) = (destination as? CardDestination.ToZone)?.zone == zone

        // The creature gets the bonuses after changing hands. A donation depends on the
        // creature given away, while the stat increase on a stolen creature works for us.
        for (gift in leaves.filterIsInstance<GiveControlToTargetPlayerEffect>()) {
            val recipient = gift.newController as? EffectTarget.PlayerRef
            if (binds(gift.permanent) || recipient != null && playerBound(recipient.player)) {
                return TargetPolarity.FLEXIBLE
            }
        }
        if (leaves.any { it is SetBaseStatsEffect && binds(it.target) }) {
            if (leaves.any { it is GainControlEffect && binds(it.target) }) return TargetPolarity.HARMFUL
            // Replacing a creature with a vanilla body can shrink a threat or grow a small body.
            if (leaves.any { it is BecomeArtifactEffect && it.loseAllAbilities && binds(it.target) }) {
                return TargetPolarity.FLEXIBLE
            }
            // A Vehicle that keeps its text and gains crew can put an otherwise idle permanent
            // into combat. The same slot supplies its size and receives the crew ability.
            if (isOwnSide(requirement) && leaves.any {
                    it is BecomeArtifactEffect && !it.loseAllAbilities &&
                        Subtype.VEHICLE.value in it.subtypes.orEmpty() && binds(it.target)
                } && leaves.any { it is GrantKeywordEffect && it.keyword.startsWith("CREW_") && binds(it.target) }
            ) return TargetPolarity.BENEFICIAL
        }
        for (copy in leaves.filterIsInstance<EachPermanentBecomesCopyOfTargetEffect>()) {
            if (isOwnSide(requirement) && binds(copy.target) && copy.affected == EffectTarget.Self &&
                leaves.any { it is MarkMustAttackEffect && binds(it.target) } &&
                leaves.any { it is ModifyStatsEffect && binds(it.target) && raisesOnly(it) }
            ) return TargetPolarity.BENEFICIAL
            if (copy.target == EffectTarget.Self &&
                copy.filter.baseFilter.statePredicates.any { it is StatePredicate.IsEntity && binds(it.reference) }
            ) return TargetPolarity.FLEXIBLE
        }
        // A fight between two named creatures can take place entirely on the opposing side.
        if (leaves.any { it is FightEffect && binds(it.target1) && slotOf(it.target2, requirements) != null }) {
            return TargetPolarity.FLEXIBLE
        }
        if ((requirement is TargetOpponent || isOpponentSide(requirement)) &&
            leaves.any { it is CreateAuraTokenEffect && binds(it.target) }
        ) return TargetPolarity.HARMFUL
        if (leaves.any { it is CopyTargetSpellEffect && playerBound(it.copier) }) {
            return if (requirement is TargetOpponent) TargetPolarity.FLEXIBLE else TargetPolarity.BENEFICIAL
        }

        val chosen = allChosenTargets(effect)
        for (loop in leaves.filterIsInstance<ForEachEffect>()) {
            when (val space = loop.space) {
                is IterationSpace.Collection -> if (space.collection in chosen && requirements.size == 1) {
                    // A controller may give up the chosen permanent to deny the caster a reward.
                    if (isOpponentSide(requirement) && CardIntentAnalyzer.gateInteriorLeaves(loop.body).any {
                            it is MoveToZoneEffect && it.target == EffectTarget.IterationEntity && it.destination == Zone.EXILE
                        }
                    ) return TargetPolarity.HARMFUL
                    if (isOwnSide(requirement) && loop.body is ConniveEffect) {
                        val derived = CardIntentAnalyzer.expandDerivedCollections(leaves, mutableSetOf(space.collection))
                        if (leaves.any { it is PhaseOutEffect && it.collectionName in derived }) return TargetPolarity.BENEFICIAL
                    }
                }
                is IterationSpace.Players -> if (playerBound(space.players) &&
                    EffectWalker.payoffLeaves(loop.body).any { it is GrantSuspendEffect }
                ) return TargetPolarity.FLEXIBLE
                IterationSpace.Targets -> {
                    val body = CardIntentAnalyzer.gateInteriorLeaves(loop.body)
                    if (body.any { it is MoveToZoneEffect && it.destination == Zone.GRAVEYARD } &&
                        body.any { it is CreateTokenEffect && it.controller == EffectTarget.TargetController }
                    ) return TargetPolarity.FLEXIBLE
                }
                else -> Unit
            }
        }
        for (gather in leaves.filterIsInstance<GatherCardsEffect>()) {
            val zone = gather.source as? CardSource.FromZone ?: continue
            if (zone.zone != Zone.GRAVEYARD || !playerBound(zone.player)) continue
            val derived = CardIntentAnalyzer.expandDerivedCollections(leaves, mutableSetOf(gather.storeAs))
            if (moves.any { move ->
                    val to = move.destination as? CardDestination.ToZone
                    move.from in derived && to != null && to.zone == Zone.HAND && playerBound(to.player)
                }
            ) return TargetPolarity.BENEFICIAL
        }
        if (filter?.zone == Zone.GRAVEYARD) {
            if (ownGraveyardOnly(filter)) {
                if (leaves.any { it is GrantActivatedAbilityEffect && binds(it.target) && it.ability.activateFromZone == Zone.GRAVEYARD }) {
                    return TargetPolarity.BENEFICIAL
                }
                // An exiled spell copied for casting is a resource in our graveyard.
                for (gather in leaves.filterIsInstance<GatherCardsEffect>()) {
                    val card = gather.source as? CardSource.Entity ?: continue
                    if (!binds(card.entity)) continue
                    val exiled = moves.filter { it.from == gather.storeAs && it.to(Zone.EXILE) }.mapNotNull { it.storeMovedAs }
                    if (leaves.any { it is CopyCollectionIntoCollectionEffect && it.from in exiled }) return TargetPolarity.BENEFICIAL
                }
            }
            if (filter.baseFilter.controllerPredicate == ControllerPredicate.OwnedByOpponent &&
                leaves.any { it is MoveToZoneEffect && binds(it.target) && it.destination == Zone.EXILE } &&
                leaves.any { it is CreateTokenCopyOfTargetEffect && it.target == EffectTarget.Self }
            ) return TargetPolarity.HARMFUL
            // Giving a card back to an opponent can buy a reanimation or draw cards.
            if (leaves.any { it is MoveToZoneEffect && binds(it.target) && it.destination == Zone.HAND } &&
                moves.any { it.to(Zone.BATTLEFIELD) }
            ) return TargetPolarity.FLEXIBLE
            if (requirements.size == 1 && moves.any { it.from in chosen && it.underOwnersControl && it.to(Zone.BATTLEFIELD) } &&
                leaves.any { it is DrawCardsEffect }
            ) return TargetPolarity.FLEXIBLE
        }
        return TargetPolarity.UNKNOWN
    }

    /**
     * "Target player draws N cards and loses N life" (Sign in Blood, Vault Plunderer, Blood Pact):
     * the life is the price of the cards, as the discard is a loot's ([lossSlots]), so the slot is a
     * gift aimed at ourselves. Read two-sided, a triggered draw — scored with the ability still on
     * the stack, both seats alike — fell to the removal tie-break and handed the opponent the cards.
     *
     * Poison among the price ("draws three cards, loses 3 life, and gets three poison counters",
     * Caress of Phyrexia) doesn't heal like life does and can kill outright, so the same spell is
     * cards for us or the finish on a poisoned opponent: FLEXIBLE, and the simulation sees which.
     * Only a draw beside nothing but these qualifies (null otherwise); any other harm keeps the
     * slot mixed.
     */
    private fun drawPricePolarity(
        slot: Int,
        readings: List<TargetPolarity>,
        leaves: List<Effect>,
        requirements: List<TargetRequirement>,
        definitions: CardLookup,
        source: CardDefinition?,
    ): TargetPolarity? {
        if (readings.toSet() != setOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL)) return null
        val onSlot = leaves.mapNotNull { leaf ->
            classify(leaf, definitions, source)
                .filter { (target, _) -> slotOf(target, requirements) == slot }
                .takeIf { it.isNotEmpty() }
                ?.let { leaf to it.map { (_, polarity) -> polarity } }
        }
        val beneficial = onSlot.filter { (_, polarities) -> TargetPolarity.BENEFICIAL in polarities }.map { it.first }
        val harmful = onSlot.filter { (_, polarities) -> TargetPolarity.HARMFUL in polarities }.map { it.first }
        if (beneficial.isEmpty() || !beneficial.all { it is DrawCardsEffect } || harmful.isEmpty()) return null
        return when {
            harmful.all { it is LoseLifeEffect } -> TargetPolarity.BENEFICIAL
            // Cerebral Vortex can refill our hand or punish an opponent who has drawn many cards.
            harmful.all { it is DealDamageEffect } -> TargetPolarity.FLEXIBLE
            harmful.all { it is LoseLifeEffect || (it is AddCountersEffect && it.counterType == CounterType.POISON) } ->
                TargetPolarity.FLEXIBLE
            else -> null
        }
    }

    /**
     * A permanent slot whose only harm is being tapped, and which also gets stat-raising counters
     * that outlive the tap (Evolution Vat).
     */
    private fun tapsForLastingGrowth(
        slot: Int,
        readings: List<TargetPolarity>,
        leaves: List<Effect>,
        requirements: List<TargetRequirement>,
        definitions: CardLookup,
        source: CardDefinition?,
    ): Boolean {
        if (readings.toSet() != setOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL)) return false
        fun acting(polarity: TargetPolarity) = leaves.filter { leaf ->
            classify(leaf, definitions, source).any { (target, reading) -> reading == polarity && slotOf(target, requirements) == slot }
        }
        return acting(TargetPolarity.HARMFUL).let { harm -> harm.isNotEmpty() && harm.all { it is TapUntapEffect && it.tap } } &&
            acting(TargetPolarity.BENEFICIAL).any { it is AddCountersEffect && it.counterType.ptDelta != null }
    }

    /**
     * A player slot whose only harm is a forced sacrifice and whose only help is life the same
     * player gains (Devour Flesh) or tokens the same player creates (Warren Weirding): open, since
     * the sacrificed creature is the whole price.
     */
    private fun sacrificeRepaid(
        slot: Int,
        readings: List<TargetPolarity>,
        leaves: List<Effect>,
        requirements: List<TargetRequirement>,
        definitions: CardLookup,
        source: CardDefinition?,
    ): Boolean {
        if (readings.toSet() != setOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL)) return false
        val onSlot = leaves.mapNotNull { leaf ->
            classify(leaf, definitions, source)
                .filter { (target, _) -> slotOf(target, requirements) == slot }
                .takeIf { it.isNotEmpty() }
                ?.let { leaf to it.map { (_, polarity) -> polarity } }
        }
        // A token gift reaches its player slot through [tokenGiftSlot], not [classify].
        val gifts = leaves.filter { it is CreateTokenEffect && tokenGiftSlot(it, requirements)?.first == slot }
        val beneficial = onSlot.filter { (_, polarities) -> TargetPolarity.BENEFICIAL in polarities }.map { it.first } + gifts
        val harmful = onSlot.filter { (_, polarities) -> TargetPolarity.HARMFUL in polarities }.map { it.first }
        return beneficial.isNotEmpty() && beneficial.all { it is GainLifeEffect || it is CreateTokenEffect } &&
            harmful.isNotEmpty() && harmful.all { it is ForceSacrificeEffect }
    }

    /** A stat change that only adds: "+3/+0", never "+2/-1" or an unread "+X". */
    private fun raisesOnly(effect: ModifyStatsEffect): Boolean {
        val signs = listOf(AmountSign.of(effect.powerModifier), AmountSign.of(effect.toughnessModifier))
        return AmountSign.GAIN in signs && signs.all { it == AmountSign.GAIN || it == AmountSign.ZERO }
    }

    /**
     * [EffectWalker.payoffLeaves], except that a known two-way tap-or-untap choice stays one
     * operation instead of splitting into its mutually exclusive leaves.
     */
    private fun targetLeaves(effect: Effect): List<Effect> = EffectWalker.leaves(effect).flatMap { leaf ->
        when {
            leaf is AnyPlayerMayPayEffect ->
                CardIntentAnalyzer.unlessManaPaid(leaf)?.let(::targetLeaves) ?: listOf(leaf)
            tapOrUntapTargets(leaf).isNotEmpty() -> listOf(leaf)
            // Apply the original action to the chosen target. Each copy can pick a new one.
            leaf is ChainCopyEffect -> targetLeaves(leaf.action)
            // Damage scheduled for a later step still uses the original target. Exclude
            // triggers that choose their own targets or watch for another event.
            leaf is CreateDelayedTriggerEffect && leaf.step != null && leaf.trigger == null &&
                leaf.targetRequirement == null && leaf.additionalTargetRequirements.isEmpty() &&
                leaf.effect is DealDamageEffect -> listOf(leaf, leaf.effect)
            leaf is com.wingedsheep.sdk.scripting.effects.ConditionalOnCollectionEffect ->
                listOfNotNull(leaf.ifNotEmpty, leaf.ifEmpty).flatMap(::targetLeaves)
            leaf is com.wingedsheep.sdk.scripting.effects.RepeatDynamicTimesEffect -> targetLeaves(leaf.body)
            leaf is com.wingedsheep.sdk.scripting.effects.RepeatWhileEffect -> targetLeaves(leaf.body)
            // "Flip a coin. If you win the flip, this creature deals 2 damage to any target"
            // (Goblin Bangchuckers): the coin only picks which branch happens, so a slot is read
            // from the branches that name it, as [EffectWalker.payoffLeaves] opens the flip.
            leaf is FlipCoinEffect -> listOf(leaf) +
                listOfNotNull(leaf.wonEffect, leaf.lostEffect).flatMap(::targetLeaves)
            leaf is ChooseActionEffect && EffectWalker.choosesOwnBranch(leaf) ->
                leaf.choices.flatMap { targetLeaves(it.effect) }
            // "Target creature gains your choice of double strike or lifelink" (Practiced Offense,
            // Manifold Mouse): modes that declare no targets of their own all act on a slot the
            // ability declared, so whichever is chosen, the slot reads as the modes agree — the
            // controller-chosen branch shape above.
            leaf is ModalEffect && sharesAbilityTargets(leaf) -> leaf.modes.flatMap { targetLeaves(it.effect) }
            // "Return target creature card from your graveyard to the battlefield. When you do, it
            // fights …" (Back for More, Curse of the Werefox): the action runs against the ability's
            // own slots, so it is what the ability does to them. The reflexive half chooses its own
            // targets later and is read against those.
            leaf is ReflexiveTriggerEffect -> listOf(leaf) + targetLeaves(leaf.action)
            leaf !is com.wingedsheep.sdk.scripting.effects.GatedEffect || leaf.decisionMaker != null -> listOf(leaf)
            else -> gateTargetActions(leaf) + EffectWalker.exchangeInGate(leaf) + listOfNotNull(leaf.then, leaf.otherwise).flatMap(::targetLeaves)
        }
    }

    /** A single exile, including a gather followed by a move so the gate can check success. */
    private fun exilePriceTarget(action: Effect): EffectTarget? {
        if (action is MoveToZoneEffect) return action.target.takeIf { action.destination == Zone.EXILE }
        val steps = (action as? com.wingedsheep.sdk.scripting.effects.CompositeEffect)?.effects ?: return null
        if (steps.size != 2) return null
        val gather = steps[0] as? GatherCardsEffect ?: return null
        val move = steps[1] as? MoveCollectionEffect ?: return null
        if (move.from != gather.storeAs || (move.destination as? CardDestination.ToZone)?.zone != Zone.EXILE) return null
        return (gather.source as? CardSource.Entity)?.entity
    }

    /**
     * "Remove a -1/-1 counter from target creature. If you do, you gain 2 life" (Woeleecher): the
     * gate's action is aimed at a chosen target, so it is what the ability does to that target —
     * not a price paid with our own things, which is why [EffectWalker.payoffLeaves] leaves a gate's
     * action out. A permanent exiled to put a replacement from the library onto
     * the battlefield is a price too. Keep an own-side trade eligible for simulation.
     */
    private fun gateTargetActions(gated: GatedEffect): List<Effect> {
        val action = (gated.gate as? Gate.DoAction)?.action ?: return emptyList()
        // A sacrifice imposed on a chosen player is still an edict when our reward
        // depends on whether they sacrificed anything (The Wilds).
        val removals = EffectWalker.leaves(action).filter {
            it is RemoveCountersEffect || it is RemoveAllCountersOfTypeEffect ||
                (it is ForceSacrificeEffect && it.target.isSlot())
        }
        if (exilePriceTarget(action)?.isSlot() != true) return removals
        val leaves = EffectWalker.payoffLeaves(gated.then)
        val found = leaves.filterIsInstance<GatherUntilMatchEffect>().filter { it.player == Player.You }.map { it.storeMatch }
        return if (leaves.any { it is MoveCollectionEffect && it.from in found &&
                (it.destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD }) listOf(gated) else removals
    }

    /**
     * The punisher on a chosen player — "target opponent loses 3 life unless they sacrifice a
     * nonland permanent or discard a card" — written as an unless-clause that player pays
     * ([PayOrSufferEffect], Starseer Mentor) or as a choice of branches that player makes
     * ([ChooseActionEffect], Thornplate Intimidator). Every way out costs them something: a payment
     * is a loss, so the slot is harmful whenever what they suffer for not paying is, or when the
     * suffer is only a gift to our controller (Indulgent Tormentor's draw); a branch choice
     * is harmful when every branch read on that player hurts them (an unread branch — a discard
     * pipeline — doesn't make it a gift). An unless-clause an opponent named without a slot pays
     * ("unless an opponent pays {2}", Scarwood Bandits) is a tax on our payoff: its slots read as the
     * suffer reads them. Null when the shape isn't one, or its reading isn't known.
     */
    private fun punisherReading(
        leaf: Effect,
        definitions: CardLookup,
        source: CardDefinition?,
    ): List<Pair<EffectTarget, TargetPolarity>>? {
        fun readings(effect: Effect) = targetLeaves(effect).flatMap { classify(it, definitions, source) }
        fun hurts(on: List<Pair<EffectTarget, TargetPolarity>>, player: EffectTarget) =
            on.filter { it.first == player }.let { mine -> mine.isNotEmpty() && mine.all { it.second == TargetPolarity.HARMFUL } }
        return when {
            leaf is PayOrSufferEffect && leaf.player.isSlot() -> readings(leaf.suffer).let { suffer ->
                when {
                    hurts(suffer, leaf.player) -> suffer
                    // "Draw a card unless target opponent sacrifices a creature or pays 3 life"
                    // (Indulgent Tormentor): the suffer never touches the payer — it is a gift to
                    // our controller — so either way out is theirs to lose: a payment, or our card.
                    suffer.none { it.first == leaf.player } && servesController(leaf.suffer) ->
                        suffer + (leaf.player to TargetPolarity.HARMFUL)
                    else -> null
                }
            }
            // "Unless an opponent pays {2}, gain control of target artifact" (Scarwood Bandits): an
            // opponent's tax on our payoff. Paid or not, the slots are the suffer's, read as it reads them.
            leaf is PayOrSufferEffect && leaf.player.isAnOpponent() -> readings(leaf.suffer).takeIf { it.isNotEmpty() }
            // "Tap target creature unless its controller pays 2 life" (Vectis Dominator), "counter
            // target black spell unless its controller pays {B} or {3}" (Thrull Wizard): the target's
            // controller buys the target out of the suffer, so paid or not the suffer is what is done
            // to the target — its slots read as the suffer reads them.
            leaf is PayOrSufferEffect && CardIntentAnalyzer.controllerCanPay(leaf) -> readings(leaf.suffer).takeIf { it.isNotEmpty() }
            // "You may pay {U}. If you don't, destroy target Knight" (Knight of the Mists).
            leaf is PayOrSufferEffect && CardIntentAnalyzer.sparesAChosenPermanent(leaf) -> readings(leaf.suffer).takeIf { it.isNotEmpty() }
            leaf is ChooseActionEffect && !EffectWalker.choosesOwnBranch(leaf) && leaf.player.isSlot() ->
                leaf.choices.flatMap { readings(it.effect) }.takeIf { hurts(it, leaf.player) }
            else -> null
        }
    }

    /** An opponent named without a target slot: "an opponent", "that creature's controller" off an opponent's trigger. */
    private fun EffectTarget.isAnOpponent(): Boolean =
        this == EffectTarget.ControllerOfTriggeringEntity ||
            (this is EffectTarget.PlayerRef && (player in CardIntentAnalyzer.OPPONENT_PLAYERS || player == Player.ControllerOfTriggeringEntity))

    /** Whether every payoff leaf of [effect] is a known gift to the ability's controller ([controllerPolarity]). */
    private fun servesController(effect: Effect): Boolean =
        EffectWalker.payoffLeaves(effect).let { leaves ->
            leaves.isNotEmpty() && leaves.all { controllerPolarity(it) == TargetPolarity.BENEFICIAL }
        }

    /** A choose-one the controller makes whose modes declare no targets: they all act on the ability's own slots. */
    private fun sharesAbilityTargets(effect: ModalEffect): Boolean =
        effect.chooseCount == 1 && !effect.chooseAtRandom && !effect.chooseAllIfBlightPaid &&
            effect.dynamicChooseCount == null && effect.modes.all { it.targetRequirements.isEmpty() }

    internal fun isTapOrUntapChoice(effect: Effect): Boolean =
        targetLeaves(effect).singleOrNull()?.let { tapOrUntapTargets(it).isNotEmpty() } == true

    /** A controller-chosen tap/untap pair can help either side; sequential tap then untap cannot. */
    private fun tapOrUntapTargets(effect: Effect): List<EffectTarget> {
        val branches = when (effect) {
            is ChooseActionEffect -> if (EffectWalker.choosesOwnBranch(effect)) effect.choices.map { it.effect } else return emptyList()
            is ModalEffect -> if (effect.chooseCount == 1 && !effect.chooseAtRandom && !effect.chooseAllIfBlightPaid &&
                effect.dynamicChooseCount == null && effect.modes.all { it.targetRequirements.isEmpty() })
                effect.modes.map { it.effect } else return emptyList()
            else -> return emptyList()
        }
        // "You may tap or untap" also offers doing nothing, encoded as an empty composite.
        val taps = branches.filterNot { it is CompositeEffect && it.effects.isEmpty() }
            .map { it as? TapUntapEffect ?: return emptyList() }
        return if (taps.size == 2 && taps[0].target == taps[1].target && taps[0].tap != taps[1].tap)
            listOf(taps[0].target) else emptyList()
    }

    /**
     * Whether [slot] is both shielded from damage and stopped from dealing it: one
     * [PreventionDirection.Both] shield, or a [PreventionDirection.ToTarget] and a
     * [PreventionDirection.FromTarget] shield on the same target.
     */
    private fun shieldsAndSilences(slot: Int, leaves: List<Effect>, requirements: List<TargetRequirement>): Boolean {
        val directions = leaves.filterIsInstance<PreventDamageEffect>()
            .filter { it.preventDamage && slotOf(it.target, requirements) == slot }
            .map { it.direction }.toSet()
        return PreventionDirection.Both in directions ||
            (PreventionDirection.ToTarget in directions && PreventionDirection.FromTarget in directions)
    }

    /** One polarity for a slot, from every leaf that acts on it. */
    private fun combine(readings: List<TargetPolarity>): TargetPolarity = when {
        // Flexible is a known two-sided operation, not an unread one. Adding a known boon or
        // harm still needs both sides compared; it cannot make the slot safely one-sided.
        // An unread step must stay unread, even beside an understood flexible operation.
        readings.isEmpty() || TargetPolarity.UNKNOWN in readings -> TargetPolarity.UNKNOWN
        TargetPolarity.FLEXIBLE in readings -> TargetPolarity.FLEXIBLE
        else -> readings.distinct().singleOrNull() ?: TargetPolarity.UNKNOWN
    }

    /** Whether two bound handles are picks of the same count-N requirement (`t0[0]` and `t0[1]`). */
    private fun sameRequirement(a: EffectTarget, b: EffectTarget): Boolean =
        a is EffectTarget.BoundVariable && b is EffectTarget.BoundVariable &&
            a.name.substringBefore('[') == b.name.substringBefore('[')

    /** A fixed draw this large can empty a Limited library: a mill-out threat, not only card advantage. */
    private const val DECKING_DRAW = 10

    /** Whether [this] names a chosen target rather than a fixed player or object. */
    private fun EffectTarget.isSlot(): Boolean = this is EffectTarget.BoundVariable || this is EffectTarget.ContextTarget

    /**
     * The slot this player reference names, spelled as a slot: itself when it is one, and
     * `ContextTarget(i)` for `PlayerRef(ContextPlayer(i))` — the player spelling a loop over the
     * targets uses ("any number of target players each gain 6 life", Hunters' Feast).
     */
    private fun EffectTarget.asPlayerSlot(): EffectTarget? = when {
        isSlot() -> this
        else -> ((this as? EffectTarget.PlayerRef)?.player as? Player.ContextPlayer)?.let { EffectTarget.ContextTarget(it.index) }
    }

    /**
     * A body over [IterationSpace.CounterKindsOn] that only adds or removes one counter of the
     * iterated kind — or lets its controller choose between the two. Shared with
     * [CardIntentAnalyzer], which reads it as the counter manipulation it is.
     */
    internal fun readsPerCounterKind(body: Effect): Boolean {
        // [targetLeaves] opens a choice its controller makes onto every branch.
        val leaves = targetLeaves(body)
        return leaves.isNotEmpty() && leaves.all {
            (it is com.wingedsheep.sdk.scripting.effects.AddCountersOfChosenKindEffect &&
                it.kindFrom == com.wingedsheep.sdk.scripting.effects.CounterKindSource.ITERATION) ||
                it is com.wingedsheep.sdk.scripting.effects.RemoveCountersOfIteratedKindEffect
        }
    }

    /** Which of [requirements] the handle [target] was chosen for, or null when it names no chosen target. */
    internal fun slotOf(target: EffectTarget, requirements: List<TargetRequirement>): Int? = when (target) {
        // A count-N requirement's handles are `id[0]`, `id[1]`, … (the DSL's destructured
        // `targets(TargetPlayer(count = 2))`): each one is a pick of that requirement's slot.
        is EffectTarget.BoundVariable -> target.name.substringBefore('[')
            .let { id -> requirements.indexOfFirst { it.id == id } }.takeIf { it >= 0 }
        is EffectTarget.ContextTarget -> target.index.takeIf { it in requirements.indices }
        else -> null
    }

    /**
     * The slot a **recursion** names — a card moved out of a graveyard into a hand or onto the
     * battlefield, or back into its library — or null.
     *
     * Read here rather than in [classify] because the move alone often cannot say where the card
     * comes from: `Effects.ReturnToHand` leaves `fromZone` unset and the *requirement* is what puts
     * the target in a graveyard. Getting a card back is good for whoever gets it — the polarity's
     * "controller" of a card in a graveyard is its owner — so the slot reads beneficial and the
     * best card is the one to return. Unread, the removal ranking ranked a card that is no
     * opponent's permanent by its negated value, and returned the worst one.
     */
    private fun recursionSlot(leaf: Effect, requirements: List<TargetRequirement>): Int? {
        // "Return target Aura or Equipment card from your graveyard to the battlefield attached to
        // a creature you control" (One Last Job): the same return to the battlefield, host chosen later.
        if (leaf is PutOntoBattlefieldAttachedToChosenEffect) {
            val slot = slotOf(leaf.target, requirements) ?: return null
            return slot.takeIf { (requirements[slot] as? TargetObject)?.filter?.zone == Zone.GRAVEYARD }
        }
        if (leaf !is MoveToZoneEffect) return null
        // A face-down body normally loses the value of the card it covers. When its own
        // trigger can use the noted name, the best spell is still the best recursion target.
        if (leaf.faceDown != null && (leaf.destination != Zone.BATTLEFIELD ||
                leaf.controllerOverride != EffectTarget.Controller || leaf.entersWith?.noteNameAs == null ||
                leaf.entersWith?.faceDownTriggers.isNullOrEmpty())
        ) return null
        if (leaf.destination != Zone.HAND && leaf.destination != Zone.BATTLEFIELD && leaf.destination != Zone.LIBRARY) return null
        val slot = slotOf(leaf.target, requirements) ?: return null
        val filter = (requirements[slot] as? TargetObject)?.filter
        if (takesExiledCard(leaf, requirements)) return slot
        val fromGraveyard = leaf.fromZone == Zone.GRAVEYARD ||
            (leaf.fromZone == null && filter?.zone == Zone.GRAVEYARD)
        // Into a library is recursion only out of our own graveyard (Mortuary Mire); from any
        // graveyard it is graveyard hate (Junktroller, Sundering Archaic) that may hit either side.
        if (leaf.destination == Zone.LIBRARY && !ownGraveyardOnly(filter)) return null
        return slot.takeIf { fromGraveyard }
    }

    /**
     * "Put target creature card exiled with Shelob onto the battlefield under your control": a card
     * aimed at in exile becomes ours whoever owns it, so the slot wants the best card on offer.
     */
    internal fun takesExiledCard(move: MoveToZoneEffect, requirements: List<TargetRequirement>): Boolean {
        if (move.destination != Zone.BATTLEFIELD || move.faceDown != null) return false
        if (move.controllerOverride != EffectTarget.Controller) return false
        val slot = slotOf(move.target, requirements) ?: return false
        return objectFilter(requirements[slot])?.zone == Zone.EXILE && (move.fromZone == null || move.fromZone == Zone.EXILE)
    }

    /**
     * The player slot whose graveyard [body] — run once per target of the graveyard slot
     * [iterated] — puts into that player's library, or null: "target player shuffles up to three
     * target cards from their graveyard into their library" (Memory's Journey). The card slot is
     * confined to the player slot's graveyard (`ownedByTargetPlayer`), so the two are one choice:
     * our own graveyard recycled, or theirs emptied of what their recursion wants.
     */
    internal fun recycledGraveyardOfTargetPlayer(body: Effect, requirements: List<TargetRequirement>, iterated: Int): Int? {
        val filter = objectFilter(requirements[iterated]) ?: return null
        if (filter.zone != Zone.GRAVEYARD || filter.baseFilter.controllerPredicate != ControllerPredicate.OwnedByTargetPlayer) return null
        val leaves = EffectWalker.payoffLeaves(body)
        if (leaves.isEmpty() || leaves.any { it !is MoveToZoneEffect || it.target != EffectTarget.IterationEntity || it.destination != Zone.LIBRARY }) return null
        return requirements.indices.singleOrNull { requirements[it] is TargetPlayer }
    }

    internal fun ownGraveyardOnly(filter: com.wingedsheep.sdk.scripting.filters.unified.TargetFilter?): Boolean =
        filter?.baseFilter?.controllerPredicate.let {
            it == ControllerPredicate.OwnedByYou || it == ControllerPredicate.ControlledByYou
        }

    /**
     * The player slots a **token count sized by target players** reads — "choose any number of
     * target opponents. Create X 1/1 Soldiers, where X is the number of creatures those opponents
     * control" (Call the Coppercoats), "investigate X times, where X is the total number of
     * creatures those players control" (Officious Interrogation) — or none.
     *
     * The tokens are the controller's; the targeted players are only counted, not acted on, as a
     * draw sized by a target opponent's damage is (Knollspine Dragon). So each slot reads
     * [TargetPolarity.FLEXIBLE]: understood, and the simulation weighs who has the most to count.
     * A token handed *to* a target player is [tokenGiftSlot]'s, not this. A draw for the controller
     * sized by a target player's zone count, or by their per-turn tally, reads the same way.
     */
    private fun measuredPlayerSlots(
        leaf: Effect,
        requirements: List<TargetRequirement>,
        stored: Map<String, DynamicAmount>,
    ): List<Int> {
        val (controller, count) = when (leaf) {
            is CreateTokenEffect -> leaf.controller to leaf.count
            is CreatePredefinedTokenEffect -> leaf.controller to (leaf.dynamicCount ?: return emptyList())
            is InvestigateEffect -> leaf.controller to leaf.count
            // "Draw cards equal to the number of cards in target opponent's hand" (Recurring
            // Insight): the controller draws, sized by the player it counts.
            is DrawCardsEffect -> leaf.target to resolveStored(leaf.count, stored)
            // An opponent's hand can size a loss of counters from our permanent. Only
            // the permanent changes, so compare the players by the resulting board.
            is RemoveCountersEffect -> leaf.target to resolveStored(leaf.count, stored)
            is AddManaEffect -> EffectTarget.Controller to leaf.amount
            else -> return emptyList()
        }
        if (controller?.isSlot() == true) return emptyList()
        // "Draw cards equal to the number of cards target opponent discarded this turn" (Dream
        // Salvage): a per-turn tally of the player it names counts that player the same way.
        val player = (count as? DynamicAmount.Aggregate)?.takeIf { it.aggregation == Aggregation.COUNT }?.player
            ?: (count as? DynamicAmount.TurnTracking)?.player
            ?: return emptyList()
        return when (player) {
            Player.EachTargetedPlayer -> requirements.indices.filter {
                requirements[it] is TargetPlayer || requirements[it] is TargetOpponent
            }
            else -> listOfNotNull(playerSlotOf(player, requirements))
        }
    }

    /**
     * The player slots a pipeline moves cards of the graveyard of into that same player's library: on top,
     * or some chosen ones shuffled in. The whole graveyard shuffled in is [refillSlots]'.
     */
    private fun graveyardToLibrarySlots(leaves: List<Effect>, requirements: List<TargetRequirement>): Set<Int> {
        val (slotOfHand, graveyards) = heldCards(leaves, requirements)
        val whole = leaves.filterIsInstance<GatherCardsEffect>().mapTo(HashSet()) { it.storeAs }
        return leaves.mapNotNullTo(HashSet()) { leaf ->
            val move = (leaf as? MoveCollectionEffect)?.takeIf { it.from in graveyards } ?: return@mapNotNullTo null
            val to = move.destination as? CardDestination.ToZone ?: return@mapNotNullTo null
            slotOfHand[move.from]?.takeIf {
                to.zone == Zone.LIBRARY && playerSlotOf(to.player, requirements) == it &&
                    (to.placement == ZonePlacement.Top || move.from !in whole)
            }
        }
    }

    /** Whether damage headed for [replacement]'s holder takes that permanent off the battlefield instead. */
    internal fun removesWhatWouldBeDamaged(replacement: ReplacementEffect): Boolean {
        val instead = replacement as? ReplaceDamageWith ?: return false
        if ((instead.appliesTo as? EventPattern.DamageEvent)?.recipient != Recipient.Self) return false
        return EffectWalker.leaves(instead.replacementEffect).any {
            it is MoveToZoneEffect && it.destination != Zone.BATTLEFIELD &&
                (it.target == EffectTarget.TriggeringEntity || it.target == EffectTarget.Self)
        }
    }

    private fun replacementDecider(gate: GatedEffect): EffectTarget? {
        val granted = gate.then as? GrantReplacementEffectEffect
        if (gate.gate is Gate.MayDecide && granted?.replacement is ReplaceDamageWith) return gate.decisionMaker
        return (gate.then as? GatedEffect)?.let(::replacementDecider)
    }

    private fun damageCountedPlayers(amount: DynamicAmount): List<Player> = when (amount) {
        is DynamicAmount.Subtract -> measuredPlayers(amount.left) + measuredPlayers(amount.right)
        is DynamicAmount.Max -> damageCountedPlayers(amount.left) + damageCountedPlayers(amount.right)
        else -> measuredPlayers(amount)
    }

    /** The players whose life or cards [amount] counts, through its arithmetic. */
    private fun measuredPlayers(amount: DynamicAmount): List<Player> = when (amount) {
        is DynamicAmount.Aggregate -> listOf(amount.player)
        is DynamicAmount.LifeTotal -> listOf(amount.player)
        is DynamicAmount.Add -> measuredPlayers(amount.left) + measuredPlayers(amount.right)
        is DynamicAmount.Multiply -> if (amount.multiplier > 0) measuredPlayers(amount.amount) else emptyList()
        is DynamicAmount.Max -> measuredPlayers(amount.left) + measuredPlayers(amount.right)
        is DynamicAmount.Min -> measuredPlayers(amount.left) + measuredPlayers(amount.right)
        is DynamicAmount.Divide -> measuredPlayers(amount.numerator)
        is DynamicAmount.Conditional -> measuredPlayers(amount.ifTrue) + measuredPlayers(amount.ifFalse) +
            ((amount.condition as? Compare)?.let { measuredPlayers(it.left) + measuredPlayers(it.right) }.orEmpty())
        else -> emptyList()
    }

    /**
     * The player slot a **token for a target player** names — "target player creates a 1/1 …
     * creature token" (Emeritus of Truce, Verdant Command) — with its reading, or null.
     *
     * A creature is a body on its controller's side of the table, so a slot that may be either
     * player is [TargetPolarity.BENEFICIAL]: the token is ours to take. A slot only an opponent can
     * fill ("target opponent creates a 3/3 Dinosaur", Baffling End, Necromentia, the Hunted cycle)
     * is the card's price, not a side to pick — it reads [TargetPolarity.FLEXIBLE], which is
     * understood but prunes nothing. Read as a gift, it would veto casting a spell whose every legal
     * target is an opponent ([com.wingedsheep.ai.engine.TargetSelection.aimsOnlyAtTheWrongSide]).
     */
    private fun tokenGiftSlot(leaf: Effect, requirements: List<TargetRequirement>): Pair<Int, TargetPolarity>? {
        val slot = when (leaf) {
            is CreateTokenEffect -> leaf.controller?.takeIf { it.isSlot() }?.let { slotOf(it, requirements) }
            // The recipient is a separate slot from the template. A restriction may leave only
            // opposing recipients (Lucy MacLean), so simulation must be free to give the copy away.
            is CreateTokenCopyOfTargetEffect -> {
                val recipient = leaf.controller?.takeIf { it.isSlot() }?.let { slotOf(it, requirements) }
                    ?: return null
                if ((requirements[recipient] as? TargetPlayer)?.restriction != null) {
                    return recipient to TargetPolarity.FLEXIBLE
                }
                recipient
            }
            // A card put onto the battlefield under a target player's control is the same body on
            // their side: "Target opponent may choose one of the exiled cards and put it onto the
            // battlefield under their control" (Dubious Challenge), "search your library for a Forest
            // card, put it onto the battlefield tapped under target player's control" (Yavimaya Dryad).
            is MoveCollectionEffect -> (leaf.destination as? CardDestination.ToZone)
                ?.takeIf { it.zone == Zone.BATTLEFIELD }
                ?.player?.takeIf { it is Player.BoundVariable || it is Player.ContextPlayer || it == Player.TargetPlayer }
                ?.let { playerSlotOf(it, requirements) }
            else -> null
        } ?: return null
        return slot to if (requirements[slot] is TargetOpponent) TargetPolarity.FLEXIBLE else TargetPolarity.BENEFICIAL
    }

    /** In a player loop "you" is the player being visited. Keep the original target
     * handles for choices made outside the loop, including a pair from one declaration. */
    private fun playerLoopReadings(
        players: Player,
        each: ForEachEffect,
        leaves: List<Effect>,
        requirements: List<TargetRequirement>,
    ): List<Pair<Int, TargetPolarity>> {
        val slot = playerSlotOf(players, requirements)
        val body = targetLeaves(each.body)
        if (slot != null) {
            if (CardIntentAnalyzer.disruptsVisitedHand(each.body) ||
                CardIntentAnalyzer.visitedPlayerLosesLifeOrPermanents(each.body)
            ) return listOf(slot to TargetPolarity.HARMFUL)
            // The visited player searches their own library and gets the result.
            val found = body.filterIsInstance<GatherCardsEffect>().filter {
                val source = it.source as? CardSource.FromZone
                it.search && it.searcher == Player.You && source?.player == Player.You && source.zone == Zone.LIBRARY
            }.mapTo(HashSet()) { it.storeAs }
            CardIntentAnalyzer.expandDerivedCollections(body, found)
            if (body.any { it is MoveCollectionEffect && it.from in found &&
                    it.destination == CardDestination.ToZone(Zone.HAND, Player.You) }) {
                return listOf(slot to TargetPolarity.BENEFICIAL)
            }
            // In a mutual turn exchange every player picked both takes and loses a turn.
            val victim = body.singleOrNull() as? HijackNextTurnEffect
            if (victim != null && slotOf(victim.target, requirements) == slot &&
                players is Player.BoundVariable && victim.target != EffectTarget.BoundVariable(players.name)
            ) return listOf(slot to TargetPolarity.FLEXIBLE)
        }
        // Offering another player control of one of our permanents is a cost of the
        // accompanying benefit. The player may decline. Simulate the trade rather than
        // filtering out every target on our side as a hostile takeover.
        if (players is Player.InCollection) {
            val offer = each.body as? GatedEffect
            val take = offer?.then as? GainControlEffect
            if (take != null && offer.gate is Gate.MayDecide && offer.otherwise == null) {
                ownSideSlot(take.target, requirements)?.let { return listOf(it to TargetPolarity.FLEXIBLE) }
            }
        }
        // "You and target opponent each draw" visits players in turn order. The opponent's
        // draw is the price of our own draw and should never veto an activation (Irulan).
        if (players == Player.ActivePlayerFirst) {
            val gate = each.body as? GatedEffect
            val draw = gate?.then as? DrawCardsEffect
            val recipients = (gate?.gate as? Gate.WhenCondition)?.condition as? AnyCondition
            if (draw?.target == EffectTarget.Controller && gate.otherwise == null && recipients != null) {
                val playersToDraw = recipients.conditions.filterIsInstance<PlayerIs>()
                    .filter { it.subject == Player.You && !it.opponentOf }.map { it.player }
                if (Player.ControllerOfSource in playersToDraw) {
                    return playersToDraw.mapNotNull { playerSlotOf(it, requirements) }
                        .map { it to if (requirements[it] is TargetOpponent) TargetPolarity.FLEXIBLE else TargetPolarity.BENEFICIAL }
                }
            }
        }
        // Huddle Up stores the targeted players, then visits that same collection in turn order.
        // The payoff is for each player in the original declaration, regardless of pick order.
        if (players == Player.EachTargetedPlayer) {
            // The loop rebinds "you" to each selected player. A separate creature
            // requirement (for example, creatures to tap) is unaffected by the draw.
            val draw = each.body as? DrawCardsEffect
            if (draw?.target == EffectTarget.Controller || draw?.target == EffectTarget.PlayerRef(Player.You)) {
                return requirements.indices.filter { requirements[it] is TargetPlayer || requirements[it] is TargetOpponent }
                    .map { it to TargetPolarity.BENEFICIAL }
            }
            val stored = each.body as? StorePlayerEffect
            if (stored?.player == Player.You) {
                val collection = each.collectCollections[stored.storeAs] ?: return emptyList()
                val readings = leaves.filterIsInstance<ForEachEffect>().filter {
                    (it.space as? IterationSpace.Players)?.players == Player.InCollection(collection)
                }.map { controllerPolarity(it.body) ?: TargetPolarity.UNKNOWN }
                val polarity = combine(readings)
                if (polarity != TargetPolarity.UNKNOWN) {
                    return requirements.indices.filter { requirements[it] is TargetPlayer }.map { it to polarity }
                }
            }
        }

        if (players == Player.TriggeringPlayer) {
            return body.flatMap { tapOrUntapTargets(it) }.mapNotNull { target ->
                slotOf(target, requirements)?.let { it to TargetPolarity.FLEXIBLE }
            }
        }
        if (players == Player.ActivePlayer && requirements.size == 1) {
            // Oaths compare the active player with an opponent. Only a payoff that
            // actually hits that opponent makes the comparison target hostile.
            val req = requirements.single() as? TargetPlayer
            val conditions = (req?.restriction as? AllConditions)?.conditions.orEmpty()
            if (req?.chooser == TargetChooser.TriggeringPlayer &&
                PlayerIs(Player.Candidate, Player.ActivePlayer, opponentOf = true) in conditions &&
                conditions.any { it is Compare && Player.Candidate in measuredPlayers(it.left) &&
                    Player.ActivePlayer in measuredPlayers(it.right) }
            ) {
                val hit = body.any { it is DealDamageEffect && slotOf(it.target, requirements) == 0 }
                return listOf(0 to if (hit) TargetPolarity.HARMFUL else TargetPolarity.FLEXIBLE)
            }
        }
        // A filtered player set collects everyone except the target. The one player
        // excluded from the reward is the opponent we want to leave empty-handed.
        if (players == Player.ActivePlayerFirst && each.collectCollections.isNotEmpty()) {
            val gate = each.body as? GatedEffect ?: return emptyList()
            val skip = (gate.gate as? Gate.WhenCondition)?.condition as? NotCondition ?: return emptyList()
            val test = skip.condition as? PlayerIs ?: return emptyList()
            val stored = gate.then as? StorePlayerEffect ?: return emptyList()
            if (test.subject != Player.You || test.opponentOf || stored.player != Player.You) return emptyList()
            val omitted = playerSlotOf(test.player, requirements) ?: return emptyList()
            val others = each.collectCollections[stored.storeAs] ?: return emptyList()
            if (leaves.filterIsInstance<ForEachEffect>().any { reward ->
                    (reward.space as? IterationSpace.Players)?.players == Player.InCollection(others) &&
                        controllerPolarity(reward.body) == TargetPolarity.BENEFICIAL
                }) return listOf(omitted to TargetPolarity.HARMFUL)
        }
        return emptyList()
    }

    /** A search that puts flashback cards into their owner's graveyard gives that player spells to cast. */
    internal fun flashbackTutorSlot(leaves: List<Effect>, requirements: List<TargetRequirement>): Int? {
        if (requirements.none { it is TargetPlayer }) return null
        val gather = leaves.filterIsInstance<GatherCardsEffect>().singleOrNull() ?: return null
        val library = gather.source as? CardSource.FromZone ?: return null
        if (!gather.search || gather.searcher != Player.You || library.zone != Zone.LIBRARY) return null
        val slot = playerSlotOf(library.player, requirements) ?: return null
        val player = requirements[slot] as? TargetPlayer ?: return null
        if (player.restriction != null || player.chooser != TargetChooser.Controller) return null
        val pick = leaves.filterIsInstance<SelectFromCollectionEffect>().singleOrNull() ?: return null
        if (pick.from != gather.storeAs || pick.chooser != Chooser.Controller ||
            CardPredicate.HasKeyword(Keyword.FLASHBACK) !in pick.filter.cardPredicates
        ) return null
        val move = leaves.filterIsInstance<MoveCollectionEffect>().singleOrNull() ?: return null
        val to = move.destination as? CardDestination.ToZone ?: return null
        return slot.takeIf { move.from == pick.storeSelected && to.zone == Zone.GRAVEYARD && to.player == library.player }
    }

    /** The player slot [player] names among [requirements] — a bound or indexed target player — or null. */
    private fun playerSlotOf(player: Player, requirements: List<TargetRequirement>): Int? = when (player) {
        Player.TargetPlayer, Player.TargetOpponent -> requirements.indices.filter {
            requirements[it] is TargetPlayer || requirements[it] is TargetOpponent
        }.singleOrNull()
        is Player.ContextPlayer -> player.index.takeIf { it in requirements.indices }
        is Player.BoundVariable -> slotOf(EffectTarget.BoundVariable(player.name), requirements)
        else -> null
    }

    /**
     * The slots an **exchange of control** names — "exchange control of target artifact you control
     * and target artifact or creature you don't control" (Shrewd Negotiation, Chromeshell Crab,
     * Spawnbroker) — with their readings, or null.
     *
     * The permanent taken from a side only an opponent's permanent can fill is a steal,
     * [TargetPolarity.HARMFUL], as [GainControlEffect] is: their best is the one to take. The
     * permanent handed over is the price of it, not a side to pick, so it reads
     * [TargetPolarity.FLEXIBLE] — understood, but pruning nothing — and the removal ranking still
     * gives away our worst. Read harmful, a slot only our own permanents fill would veto the cast
     * ([com.wingedsheep.ai.engine.TargetSelection.aimsOnlyAtTheWrongSide]). An exchange of two
     * permanents either side may hold (Switcheroo's "two target creatures") is flexible on both.
     */
    private fun exchangeSlots(leaf: Effect, requirements: List<TargetRequirement>): List<Pair<Int, TargetPolarity>>? {
        // A text exchange can take an opposing creature's abilities or pass on a
        // drawback. Neither creature's owner fixes which way the swap helps.
        if (leaf is com.wingedsheep.sdk.scripting.effects.ExchangeTextBoxesEffect) {
            return listOf(leaf.first, leaf.second).mapNotNull { target ->
                slotOf(target, requirements)?.let { it to TargetPolarity.FLEXIBLE }
            }
        }
        if (leaf !is ExchangeControlEffect) return null
        if (leaf.exchangeCollections) {
            return requirements.indices.filter { requirements[it] is TargetPlayer }.map { it to TargetPolarity.FLEXIBLE }
        }
        return listOf(leaf.target1, leaf.target2).mapNotNull { target ->
            val slot = slotOf(target, requirements) ?: return@mapNotNull null
            slot to if (theirsOnly(requirements[slot])) TargetPolarity.HARMFUL else TargetPolarity.FLEXIBLE
        }
    }

    /** Whether [requirement]'s filter keeps its target off our side ("… you don't control", "… an opponent controls"). */
    private fun theirsOnly(requirement: TargetRequirement): Boolean {
        val filter = objectFilter(requirement) ?: return false
        return filter.alternatives.isEmpty() && CardIntentAnalyzer.opponentsOnly(filter.baseFilter.controllerPredicate)
    }

    /**
     * The slot a **copy of our own permanent** names — "create a token that's a copy of target
     * creature you control" (Electroduplicate, Kiki-Jiki) — or null.
     *
     * A copy does nothing to the object it copies; it hands a second one to the effect's
     * controller. Where the slot's filter keeps it on that controller's side, the copied object's
     * controller is the one gaining it, so the slot reads beneficial and the best permanent is the
     * one to copy — unless the leaf hands the token to someone else ([CreateTokenCopyOfTargetEffect.controller]). Unread, the removal ranking ordered our own creatures worst first. A copy of
     * *any* creature reads [TargetPolarity.FLEXIBLE] in [classify]: the best copy may be an
     * opponent's, which is a board question the two-sided simulation answers. Read off the requirement, not the leaf, as
     * [recursionSlot] does — the leaf names only the slot.
     */
    private fun ownCopySlot(leaf: Effect, requirements: List<TargetRequirement>): Int? = when {
        // "Target player creates a copy" (Echocasting Symposium): the copy is not ours to gain.
        leaf is CreateTokenCopyOfTargetEffect && leaf.controller == null -> ownSideSlot(leaf.target, requirements)
        // "Equipped creature becomes a copy of up to one other target creature you control" (Blade of
        // Shared Souls), "each other creature you control becomes a copy of target creature you
        // control" (Naga Fleshcrafter): the same gain without a token — the best of ours to copy.
        leaf is EachPermanentBecomesCopyOfTargetEffect -> ownSideSlot(leaf.target, requirements)
        else -> null
    }

    /**
     * The slot a one-sided **bite** draws its damage from — "target creature you control deals
     * damage equal to its power to target creature you don't control" (Rabid Bite, Chandra's
     * Ignition) — or null.
     *
     * The source only lends its power, so the best creature is the one to bite with and the slot
     * reads beneficial — when no other leaf names it ([forRequirements] applies that last).
     * Unread, the removal ranking ordered our own creatures worst first and bit with the weakest.
     * Only a source whose filter keeps it on our side: Breaking of the Fellowship turns an
     * opponent's creature on its teammate, where which one is a board question.
     *
     * A fight's fighter ([FightEffect.target1]: "target creature you control fights …", Prey Upon,
     * Yoshimaru) lends its power the same way. It is dealt damage back, but that is the fight's
     * own price, and the creature that hits hardest is also the one likeliest to survive it — the
     * weakest, which the removal ranking put first, dies for nothing. A fighter any player's
     * creature can be stays unread.
     */
    private fun biteSourceSlot(leaf: Effect, requirements: List<TargetRequirement>): Int? = when (leaf) {
        is DealDamageEffect -> leaf.damageSource?.takeIf { it.isSlot() }?.let { ownSideSlot(it, requirements) }
        is FightEffect -> ownSideSlot(leaf.target1, requirements)
        // Grim Contest lends its creature's toughness the same way a fighter lends its power.
        is MutualDamageEffect -> ownSideSlot(leaf.target1, requirements)
        // "Target creature blocks target creature this turn if able" (Hunt Down, Rimehorn Aurochs):
        // the forced blocker is the opponent's, and a creature can't block its own side's attacker,
        // so the attacker it must meet is ours, the one that wins the fight best.
        is ForceBlockEffect -> leaf.attacker.takeIf { it.isSlot() }?.let { slotOf(it, requirements) }
            ?.takeIf { !isOpponentSide(requirements[it]) }
        else -> null
    }

    /**
     * The slots of ours a damage leaf only *measures* — "deals damage equal to that card's power to
     * target creature", where "that card" is a target creature card from our graveyard (Dead
     * Reckoning) or a target creature we control: the slot lends its size to the damage as a
     * bite's source lends its power ([biteSourceSlot]), so our biggest is the one to name. Only a
     * slot kept on our side (controlled, or a card in our own graveyard) and not the damage's own
     * target; [forRequirements] applies it only when nothing else touches the slot.
     */
    private fun damageMeasureSlots(leaf: Effect, requirements: List<TargetRequirement>): List<Int> {
        if (leaf !is DealDamageEffect) return emptyList()
        val hit = slotOf(leaf.target, requirements)
        return measuredEntities(leaf.amount).mapNotNull { slotOf(it, requirements) }.filter { slot ->
            slot != hit && (isOwnSide(requirements[slot]) ||
                objectFilter(requirements[slot]).let { it?.zone == Zone.GRAVEYARD && ownGraveyardOnly(it) })
        }
    }

    /**
     * The slots only *measured* by a gain for the ability's controller — "choose target creature you
     * control. You gain life equal to that creature's power plus its toughness" (Predator's Rapport),
     * "draw cards equal to target creature's power": the gain is the controller's, so the slot is
     * neither helped nor hurt, just read for its size. Named from our own side it is our biggest
     * object to pick, as a recursion slot is our best card; named from anyone's the simulation
     * weighs which board holds the biggest. A player slot whose zone or battlefield the gain
     * counts reads the same way — "you gain 1 life for each black and/or red permanent target
     * opponent controls" (Kithkin Zealot): the opponent is only counted, not acted on. Only when
     * nothing else reads the slot.
     */
    private fun measuredGainSlots(leaves: List<Effect>, requirements: List<TargetRequirement>): Set<Int> {
        fun isController(target: EffectTarget) =
            target == EffectTarget.Controller || target == EffectTarget.PlayerRef(Player.You)
        val ownLibrary = leaves.mapNotNullTo(HashSet()) { leaf ->
            val from = (leaf as? GatherCardsEffect)?.source as? CardSource.FromZone
            leaf.takeIf { from?.zone == Zone.LIBRARY && from.player == Player.You }?.let { (it as GatherCardsEffect).storeAs }
        }
        val amounts = leaves.mapNotNull { leaf ->
            when (leaf) {
                is GainLifeEffect -> leaf.amount.takeIf { isController(leaf.target) }
                is DrawCardsEffect -> leaf.count.takeIf { isController(leaf.target) }
                // How many cards our own library search finds ("if target opponent controls more
                // lands than you, … an additional Plains card", Tithe).
                is SelectFromCollectionEffect -> leaf.takeIf { it.from in ownLibrary }?.let {
                    when (val mode = it.selection) {
                        is SelectionMode.ChooseUpTo -> mode.count
                        is SelectionMode.ChooseExactly -> mode.count
                        else -> null
                    }
                }
                else -> null
            }
        }
        return amounts.flatMap(::measuredEntities).mapNotNullTo(HashSet()) { slotOf(it, requirements) } +
            amounts.flatMap(::measuredPlayers).mapNotNull { playerSlotOf(it, requirements) }
    }

    /** The entities [amount] reads a numeric property of, through its arithmetic. */
    private fun measuredEntities(amount: DynamicAmount): List<EffectTarget> = when (amount) {
        is DynamicAmount.EntityProperty -> listOf(amount.entity)
        is DynamicAmount.Add -> measuredEntities(amount.left) + measuredEntities(amount.right)
        is DynamicAmount.Subtract -> measuredEntities(amount.left)
        is DynamicAmount.Multiply -> if (amount.multiplier > 0) measuredEntities(amount.amount) else emptyList()
        is DynamicAmount.Max -> measuredEntities(amount.left) + measuredEntities(amount.right)
        is DynamicAmount.Min -> measuredEntities(amount.left) + measuredEntities(amount.right)
        is DynamicAmount.Divide -> measuredEntities(amount.numerator)
        else -> emptyList()
    }

    /**
     * The player slots whose graveyard a pipeline shuffles in whole or in part into their own library —
     * "target player shuffles their graveyard into their library" (Clear the Mind, Learn from the
     * Past). It is the refill [lossSlots] leaves out, Feldon's Cane's and Elixir of Immortality's
     * own-graveyard shuffle given a target: spent cards to draw again and a deck-out staved off,
     * so the slot reads beneficial and our own graveyard is the one to name. Every-player shuffles
     * (Survive) name no slot and stay the graveyard hate the intent reader calls them. Only when
     * nothing else reads the slot.
     */
    private fun refillSlots(leaves: List<Effect>, requirements: List<TargetRequirement>): Set<Int> {
        val graveyardOf = HashMap<String, Player>()
        for (leaf in leaves) {
            val source = (leaf as? GatherCardsEffect)?.source as? CardSource.FromZone ?: continue
            if (source.zone == Zone.GRAVEYARD) graveyardOf[leaf.storeAs] = source.player
        }
        if (graveyardOf.isEmpty()) return emptySet()
        return leaves.mapNotNullTo(HashSet()) { leaf ->
            val move = leaf as? MoveCollectionEffect ?: return@mapNotNullTo null
            val player = graveyardOf[move.from] ?: return@mapNotNullTo null
            val to = move.destination as? CardDestination.ToZone ?: return@mapNotNullTo null
            if (to.zone == Zone.LIBRARY && to.player == player) playerSlotOf(player, requirements) else null
        }
    }

    private fun groupDiscardRefillsUs(effect: Effect, leaves: List<Effect>): Boolean {
        for (gather in leaves.filterIsInstance<GatherCardsEffect>()) {
            val source = gather.source as? CardSource.FromZone ?: continue
            if (source.zone != Zone.HAND || source.player != Player.EachTargetedPlayer) continue
            if (leaves.none { it is MoveCollectionEffect && it.moveType == MoveType.Discard && it.from == gather.storeAs }) continue
            return EffectWalker.leaves(effect).any { condition ->
                condition is ConditionalOnCollectionEffect && condition.collection == gather.storeAs &&
                    condition.filter.controllerPredicate == ControllerPredicate.OwnedByYou &&
                    EffectWalker.leaves(condition.ifNotEmpty).any { draw ->
                        draw is DrawCardsEffect && (draw.target == EffectTarget.Controller || draw.target == EffectTarget.PlayerRef(Player.You))
                    }
            }
        }
        return false
    }

    /**
     * The player slots whose **hand** or **permanents** a pipeline among [leaves] takes cards out
     * of — "target player discards two cards" (Mind Rot), "target opponent reveals their hand; you
     * choose a nonland card from it; exile that card" (Null Summoner), "target opponent sacrifices a
     * creature or planeswalker with the greatest mana value" (Break Under Pressure), Liliana of the
     * Veil's piles, "target opponent exiles a creature they control" (Debt to the Kami, Doomfall —
     * a gather from that player's battlefield zone): a gather from the slot's hand, or from the permanents the slot controls, whose
     * cards, or the ones picked from among them, go to a graveyard, exile or a library. Losing cards
     * from hand or permanents from the battlefield is bad for the player who held them, so the slot
     * reads harmful.
     *
     * A slot's **graveyard** exiled — "exile target player's graveyard" (Tormod's Crypt, Bojuka
     * Bog) — is the same loss: the cards a recursion or flashback would have used. Only exile
     * counts there; a graveyard shuffled back into its library (Elixir of Immortality's kin) is
     * a refill, not hate.
     *
     * A slot's **library** searched and its cards put into the graveyard or exiled (Supreme
     * Inquisitor, Life's Finale) is that loss too: the caster picks the best cards out of the deck.
     * From a target opponent's library it is their loss even when we go on to play the card
     * (Praetor's Grasp), and so is a card cast straight out of it (Knowledge Exploitation) or put
     * from it onto our battlefield (Dichotomancy).
     *
     * The player may also be named off an object slot: "search its owner's graveyard, hand, and
     * library for … and exile them" (Surgical Extraction) strips the owner of the target card, so
     * the card to name is an opponent's.
     *
     * A slot that also draws keeps its draw's reading ([forRequirements] adds this only when it has
     * none): "target player draws three cards, then discards a card" is a loot aimed at ourselves,
     * and calling it two-sided would undo what the draw already reads right.
     */
    private fun lossSlots(leaves: List<Effect>, requirements: List<TargetRequirement>): Set<Int> {
        val (slotOfHand, graveyards, libraries, permanents) = heldCards(leaves, requirements)
        if (slotOfHand.isEmpty()) return emptySet()
        return leaves.mapNotNullTo(HashSet()) { leaf ->
            // "For each land target player controls in excess of the number you control, choose a land
            // that player controls, then the chosen permanents phase out" (Equipoise).
            if (leaf is PhaseOutEffect) return@mapNotNullTo slotOfHand[leaf.collectionName]
            // Revealing even one random card from a targeted opponent's hand gives us information.
            if (leaf is RevealCollectionEffect && !leaf.turnFaceUp &&
                leaf.from !in graveyards && leaf.from !in libraries && leaf.from !in permanents
            ) return@mapNotNullTo slotOfHand[leaf.from]?.takeIf { requirements[it] is TargetOpponent }
            // "Target opponent blights 2" (Champion of the Weird): a -1/-1 counter on a creature
            // that player controls is theirs to lose, as a sacrifice from among them would be.
            if (leaf is AddCountersToCollectionEffect) {
                return@mapNotNullTo slotOfHand[leaf.collectionName]
                    ?.takeIf { counterPolarity(leaf.counterType) == TargetPolarity.HARMFUL }
            }
            // "Search target opponent's library for an instant or sorcery card. You may cast that
            // card without paying its mana cost" (Knowledge Exploitation): the spell is theirs, cast by us.
            if (leaf is CastFromCollectionWithoutPayingCostEffect) {
                return@mapNotNullTo slotOfHand[leaf.from]
                    ?.takeIf { leaf.from in libraries && requirements[it] is TargetOpponent }
            }
            val move = leaf as? MoveCollectionEffect ?: return@mapNotNullTo null
            val zone = (move.destination as? CardDestination.ToZone)?.zone
            slotOfHand[move.from]?.takeIf {
                // Exiled to be cast (Mnemonic Betrayal's kin) is a theft, not a loss to read here.
                when (move.from) {
                    in graveyards -> (zone == Zone.EXILE && !CardIntentAnalyzer.usesTheExiledCard(leaves)) ||
                        (zone == Zone.BATTLEFIELD && requirements[it] is TargetOpponent &&
                            (move.destination as CardDestination.ToZone).player == Player.You && !move.underOwnersControl)
                    in libraries -> zone == Zone.GRAVEYARD || (zone == Zone.EXILE &&
                        (requirements[it] is TargetOpponent || !CardIntentAnalyzer.usesTheExiledCard(leaves))) ||
                        // "Put those cards onto the battlefield under your control" (Dichotomancy):
                        // the best of their deck, played by us.
                        (zone == Zone.BATTLEFIELD && requirements[it] is TargetOpponent &&
                            (move.destination as CardDestination.ToZone).player == Player.You && !move.underOwnersControl)
                    // "Target player returns a creature they control to its owner's hand, then
                    // repeats this process for an artifact, an enchantment, and a land" (Linessa,
                    // Zephyr Mage's grandeur): permanents bounced off a target player's own board
                    // are their tempo lost, recast at full price — aimed at an opponent.
                    in permanents -> zone == Zone.GRAVEYARD || zone == Zone.EXILE || zone == Zone.LIBRARY ||
                        (zone == Zone.HAND && requirements[it].let { r -> r is TargetPlayer || r is TargetOpponent })
                    else -> zone == Zone.GRAVEYARD || zone == Zone.EXILE || zone == Zone.LIBRARY
                }
            }
        }
    }

    /**
     * The collections of cards a player slot holds, by slot, and which came from a graveyard, a
     * library, or the battlefield (a player's permanents).
     */
    private data class HeldCards(
        val slots: MutableMap<String, Int> = HashMap(),
        val graveyards: MutableSet<String> = HashSet(),
        val libraries: MutableSet<String> = HashSet(),
        val permanents: MutableSet<String> = HashSet(),
    )

    /**
     * What [lossSlots] follows: every collection gathered from a player slot's zones or permanents, and
     * every one picked from those. A loop over permanents that hands its finds out
     * ([ForEachEffect.collectCollections]) hands these out too (Dichotomancy searches a target
     * opponent's library once per permanent); a loop over players or targets rebinds the slots its
     * body names, so it isn't followed.
     */
    private fun heldCards(leaves: List<Effect>, requirements: List<TargetRequirement>): HeldCards {
        val held = HeldCards()
        val (slotOfHand, graveyards, libraries, permanents) = held
        for (leaf in leaves) {
            if (leaf is ForEachEffect && leaf.collectCollections.isNotEmpty() &&
                (leaf.space is IterationSpace.Group || leaf.space is IterationSpace.Collection)
            ) {
                val inner = heldCards(targetLeaves(leaf.body), requirements)
                for ((each, all) in leaf.collectCollections) {
                    slotOfHand[all] = inner.slots[each] ?: continue
                    if (each in inner.graveyards) graveyards += all
                    if (each in inner.libraries) libraries += all
                    if (each in inner.permanents) permanents += all
                }
                continue
            }
            if (leaf !is GatherCardsEffect) continue
            // "Exile target creature and all other creatures its controller controls with the same
            // name" (Declaration in Stone) as a pipeline: the stored target permanent, and the
            // permanents its controller controls, are that player's to lose. `ControllerOf` names the
            // controller of the effect's first chosen target.
            fun permanentSlot(slot: Int?) = slot?.takeIf { requirements.getOrNull(it)?.let(::objectFilter)?.zone == Zone.BATTLEFIELD }
            val entitySlot = when (val source = leaf.source) {
                is CardSource.Entity -> permanentSlot(slotOf(source.entity, requirements))
                is CardSource.ControlledPermanents -> permanentSlot(0.takeIf { (source.player as? Player.ControllerOf)?.entity is EffectTarget.ContextTarget })
                else -> null
            }
            if (entitySlot != null) {
                slotOfHand[leaf.storeAs] = entitySlot
                continue
            }
            // "Destroy all lands target player controls" (Ajani Vengeant's −7): the battlefield is
            // matched across every player, but the filter's controller confines it to the target
            // player's board — theirs to lose, as a per-player `BattlefieldMatching` is below.
            val boardSlot = (leaf.source as? CardSource.BattlefieldMatching)?.let { controllingPlayerSlot(it.filter, requirements) }
            if (boardSlot != null) {
                slotOfHand[leaf.storeAs] = boardSlot
                continue
            }
            val player = when (val source = leaf.source) {
                is CardSource.FromZone -> source.player.takeIf {
                    source.zone == Zone.HAND || source.zone == Zone.GRAVEYARD || source.zone == Zone.BATTLEFIELD ||
                        source.zone == Zone.LIBRARY
                }
                is CardSource.ControlledPermanents -> source.player
                // "Exile all nonland permanents target player controls" (Sudden Disappearance): the
                // battlefield matched for one player is that player's board to lose — removed for
                // good, or only until the next end step, it is their tempo spent either way.
                is CardSource.BattlefieldMatching -> source.player
                // "Search target player's graveyard, hand, and library for all cards with that name
                // and exile them" (Cranial Extraction, Dispossess): the hand and graveyard it reaches
                // are that player's to lose.
                is CardSource.FromMultipleZones -> source.player.takeIf { Zone.HAND in source.zones || Zone.GRAVEYARD in source.zones }
                else -> null
            } ?: continue
            val slot = when (player) {
                is Player.ContextPlayer -> player.index.takeIf { it in requirements.indices }
                is Player.BoundVariable -> requirements.indexOfFirst { it.id == player.name }.takeIf { it >= 0 }
                Player.TargetPlayer, Player.TargetOpponent ->
                    requirements.indices.filter { requirements[it] is TargetPlayer || requirements[it] is TargetOpponent }.singleOrNull()
                // The owner of the effect's first chosen target. A card only our own graveyard can
                // hold is our own pick, whatever the search then costs us.
                is Player.OwnerOf -> objectSlots(requirements).firstOrNull()
                    ?.takeIf { player.entity is EffectTarget.ContextTarget }
                    ?.takeIf { it == 0 && !isOwnSide(requirements[it]) && !ownGraveyardOnly(objectFilter(requirements[it])) }
                else -> null
            } ?: continue
            slotOfHand[leaf.storeAs] = slot
            when ((leaf.source as? CardSource.FromZone)?.zone) {
                Zone.GRAVEYARD -> graveyards += leaf.storeAs
                Zone.LIBRARY -> libraries += leaf.storeAs
                Zone.BATTLEFIELD -> permanents += leaf.storeAs
                else -> Unit
            }
            if (leaf.source is CardSource.ControlledPermanents || leaf.source is CardSource.BattlefieldMatching) {
                permanents += leaf.storeAs
            }
        }
        if (slotOfHand.isEmpty()) return held
        do {
            val before = slotOfHand.size
            for (leaf in leaves) {
                for ((name, slot) in slotOfHand.toList()) {
                    CardIntentAnalyzer.derivedCollections(leaf, setOf(name)).forEach {
                        if (slotOfHand.putIfAbsent(it, slot) == null) {
                            if (name in graveyards) graveyards += it
                            if (name in libraries) libraries += it
                            if (name in permanents) permanents += it
                        }
                    }
                }
            }
        } while (slotOfHand.size != before)
        return held
    }

    /**
     * Whether [leaf] does something to slot [index] that [classify] cannot read — any mention
     * other than a bite drawing its damage from it. A loop is read through its body.
     */
    private fun touchesOtherwise(
        leaf: Effect,
        requirement: TargetRequirement,
        index: Int,
        definitions: CardLookup,
        source: CardDefinition?,
    ): Boolean = when {
        leaf is ForEachEffect -> EffectWalker.payoffLeaves(leaf.body)
            .any { touchesOtherwise(it, requirement, index, definitions, source) }
        leaf is DealDamageEffect -> namesSlot(leaf.target.toString(), requirement, index)
        else -> classify(leaf, definitions, source).isEmpty() && namesSlot(leaf.toString(), requirement, index)
    }

    /** Whether an effect's rendered form names slot [index] (the reading audit's own test). */
    private fun namesSlot(text: String, requirement: TargetRequirement, index: Int): Boolean =
        (requirement.id != null && "BoundVariable(name=${requirement.id})" in text) ||
            "ContextTarget(index=$index)" in text

    /**
     * The target-player slot whose permanents [space] iterates — "each creature target player
     * controls" — or null. An explicit reference names its slot; the implicit "target player"
     * predicate is the spell's player target, read only when there is exactly one.
     */
    private fun groupOwnerSlot(space: IterationSpace.Group, requirements: List<TargetRequirement>): Int? =
        controllingPlayerSlot(space.filter.baseFilter, requirements)

    /**
     * "Prevent all combat damage that would be dealt this turn by creatures target opponent
     * controls" (Encircling Fissure): a shield over the sources a target player controls muzzles
     * that player's side, so the player slot it names reads harmful. "Prevent all damage that
     * would be dealt to this creature by target creature this turn" (Stonewise Fortifier,
     * `PreventionSourceFilter.Specific`) muzzles the targeted creature itself, so that object
     * slot reads harmful too. Null when the shield names no slot through its source filter.
     */
    private fun preventionSourceOwnerSlot(leaf: Effect, requirements: List<TargetRequirement>): Int? {
        if (leaf !is PreventDamageEffect || !leaf.preventDamage) return null
        return when (val sources = leaf.sourceFilter) {
            is PreventionSourceFilter.Matching -> controllingPlayerSlot(sources.filter, requirements)
            is PreventionSourceFilter.Specific -> slotOf(sources.source, requirements)
            PreventionSourceFilter.AnySource, is PreventionSourceFilter.Chosen,
            PreventionSourceFilter.TargetingRecipient -> null
        }
    }

    /**
     * "Prevent all combat damage that would be dealt by creatures other than target creature this
     * turn" (Terrifying Presence): the shield muzzles every source except the one the slot names,
     * so that creature alone keeps its damage — a slot meant for our own best attacker or blocker.
     * Null when the shield's source filter excludes no target slot.
     */
    private fun preventionSparedSlot(leaf: Effect, requirements: List<TargetRequirement>): Int? {
        if (leaf !is PreventDamageEffect || !leaf.preventDamage) return null
        val filter = (leaf.sourceFilter as? PreventionSourceFilter.Matching)?.filter ?: return null
        return filter.statePredicates.firstNotNullOfOrNull { predicate ->
            ((predicate as? StatePredicate.Not)?.predicate as? StatePredicate.IsEntity)
                ?.let { slotOf(it.reference, requirements) }
        }
    }

    /** The target-player slot whose permanents [filter] confines itself to, or null. */
    private fun controllingPlayerSlot(filter: GameObjectFilter, requirements: List<TargetRequirement>): Int? {
        if (filter.anyOf.isNotEmpty()) return null
        return when (val controller = filter.controllerPredicate) {
            is ControllerPredicate.ControlledByReferencedPlayer -> slotOf(controller.target, requirements)
                ?.takeIf { (requirements[it] is TargetPlayer || requirements[it] is TargetOpponent) }
            ControllerPredicate.ControlledByTargetPlayer, ControllerPredicate.ControlledByTargetOpponent ->
                requirements.indices.filter { (requirements[it] is TargetPlayer || requirements[it] is TargetOpponent) }.singleOrNull()
            else -> null
        }
    }

    /** The slot [target] names when its requirement's filter keeps it on our side of the table. */
    private fun ownSideSlot(target: EffectTarget, requirements: List<TargetRequirement>): Int? {
        val slot = slotOf(target, requirements) ?: return null
        return slot.takeIf { isOwnSide(requirements[slot]) }
    }

    /** The declared slot confines this target to our own permanents. */
    internal fun targetsOwnSide(target: EffectTarget, requirements: List<TargetRequirement>): Boolean =
        slotOf(target, requirements)?.let { isOwnSide(requirements[it]) } == true

    /**
     * Whether [target] is a chosen slot our own permanents can fill — any slot not kept on an
     * opponent's side ("target creature", "another target permanent"). A beneficial leaf on such a
     * slot is aimed at our side, as one confined there ([targetsOwnSide]) is.
     */
    internal fun ownSideCanFill(target: EffectTarget, requirements: List<TargetRequirement>): Boolean =
        slotOf(target, requirements)?.let { slot ->
            val requirement = (requirements[slot] as? TargetOther)?.baseRequirement ?: requirements[slot]
            requirement is TargetObject && !isOpponentSide(requirement)
        } == true

    /** Whether [requirement]'s filter keeps its target on our side of the table ("… you control"). */
    internal fun isOwnSide(requirement: TargetRequirement): Boolean {
        val filter = (((requirement as? TargetOther)?.baseRequirement ?: requirement) as? TargetObject)?.filter
            ?: return false
        return filter.alternatives.isEmpty() &&
            filter.baseFilter.controllerPredicate == ControllerPredicate.ControlledByYou
    }

    /**
     * Whether a permanent [requirement] can name goes back to *our* hand when it is returned: one
     * on our side ([isOwnSide]), or "target creature you own" (The Eagles Are Coming!), which is our
     * card even while someone else controls it.
     */
    internal fun returnsToOurHand(requirement: TargetRequirement): Boolean = isOwnSide(requirement) ||
        objectFilter(requirement)?.let {
            it.zone == Zone.BATTLEFIELD && it.alternatives.isEmpty() &&
                it.baseFilter.controllerPredicate == ControllerPredicate.OwnedByYou
        } == true

    /**
     * A move onto a library that leaves its starting zone unsaid, with that zone filled in from its
     * target's requirement: `Effects.PutOnTopOfLibrary(target)` over "target nonland permanent" is a
     * tuck off the battlefield, over "target card in your graveyard" a recursion. Only a library move
     * is filled in: a move to exile or a graveyard already reads as removal from any zone. A tuck
     * kept on our own side ("put target creature you control on top of its owner's library",
     * Sunscape Apprentice) is a re-buy, not removal, and stays unread.
     */
    private fun withRequirementZone(leaf: Effect, requirements: List<TargetRequirement>): Effect {
        if (leaf !is MoveToZoneEffect || leaf.fromZone != null || leaf.destination != Zone.LIBRARY) return leaf
        val slot = slotOf(leaf.target, requirements) ?: return leaf
        if (isOwnSide(requirements[slot])) return leaf
        val requirement = (requirements[slot] as? TargetOther)?.baseRequirement ?: requirements[slot]
        // "Put target spell or nonland permanent into its owner's library second from the top"
        // (Commit): off the battlefield it is the tuck above, and off the stack the spell never
        // resolves — a counterspell that hands the card back a draw later. Both are removal.
        if (requirement is TargetSpellOrPermanent) return leaf.copy(fromZone = Zone.BATTLEFIELD)
        val zone = (requirement as? TargetObject)?.filter?.zone ?: return leaf
        return leaf.copy(fromZone = zone)
    }

    /**
     * [leaf] with a "+X/+X" whose X is a number the pipeline stored earlier read as that number's
     * own amount: "the chosen creatures get +X/+X, where X is the difference between their powers"
     * (Spry and Mighty) stores X once and pumps by it, and a bare variable reads as either sign.
     * Through arithmetic too: "-1/-1 for each {E} paid this way" (Die Young) is the negated count
     * of energy paid — see [storedAmounts].
     */
    private fun withStoredNumbers(leaf: Effect, stored: Map<String, DynamicAmount>): Effect {
        if (leaf !is ModifyStatsEffect || stored.isEmpty()) return leaf
        return leaf.copy(
            powerModifier = resolveStored(leaf.powerModifier, stored),
            toughnessModifier = resolveStored(leaf.toughnessModifier, stored),
        )
    }

    /**
     * What the cards gathered off a target player's library top into [collections] do to that player,
     * when the gather is no mill of its own: "target player mills five cards, then puts each Goblin
     * card milled this way into their hand" (Grub's Command), "exile the top two cards of target
     * opponent's library" (Maralen, Fae Ascendant). Cards that only leave for a graveyard, exile or
     * our hand are their loss, [TargetPolarity.HARMFUL]; some of them handed back to their own hand
     * makes it [TargetPolarity.FLEXIBLE] — which library it is worth digging depends on the cards.
     * Null when nothing moves them out (a reorder). Cards moved nowhere at all — "look at the top
     * card of target player's library" (Merfolk Observer, Mishra's Bauble) — read as [unmoved]:
     * the caller passes [TargetPolarity.HARMFUL] for a plain look, information only worth having
     * about someone else, as a look at their hand ([LookAtTargetHandEffect]) is. The moves are read through gates
     * ([EffectWalker.payoffLeaves]): Tunnel Vision bins the pile only "if a card with the chosen
     * name is revealed this way".
     */
    private fun libraryTopPolarity(
        collections: Set<String>,
        effect: Effect,
        unmoved: TargetPolarity? = null,
    ): TargetPolarity? {
        val leaves = EffectWalker.payoffLeaves(effect)
        val names = HashSet(collections)
        CardIntentAnalyzer.expandDerivedCollections(leaves, names)
        var taken = false
        var handedBack = false
        val moves = leaves.filterIsInstance<MoveCollectionEffect>().filter { it.from in names }
        // Gathered and moved nowhere: only looked at. [unmoved] is the caller's reading of that.
        if (moves.isEmpty()) return unmoved
        for (move in moves) {
            val to = move.destination as? CardDestination.ToZone ?: continue
            when {
                to.zone == Zone.GRAVEYARD || to.zone == Zone.EXILE -> taken = true
                to.zone == Zone.HAND && to.player == Player.You -> taken = true
                to.zone == Zone.BATTLEFIELD && to.player == Player.You && !move.underOwnersControl -> taken = true
                to.zone == Zone.HAND -> handedBack = true
            }
        }
        return when {
            taken && handedBack -> TargetPolarity.FLEXIBLE
            taken -> TargetPolarity.HARMFUL
            else -> null
        }
    }

    // The revealed card is a copy template, then goes back to the same library.
    // Which library supplies the best creature depends on the decks.
    private fun copiesLibraryMatch(walk: GatherUntilMatchEffect, effect: Effect): Boolean {
        val payoff = EffectWalker.payoffLeaves(effect)
        return payoff.any { it is EachPermanentBecomesCopyOfTargetEffect && it.affected == EffectTarget.Self &&
            (it.target as? EffectTarget.PipelineTarget)?.collectionName == walk.storeMatch } &&
            payoff.any { it is MoveCollectionEffect && it.from == walk.storeRevealed &&
                it.destination == CardDestination.ToZone(Zone.LIBRARY, walk.player, ZonePlacement.Bottom) }
    }

    /** Whether [requirement]'s filter keeps its target on an opponent's side ("… an opponent controls"). */
    private fun isOpponentSide(requirement: TargetRequirement): Boolean {
        val filter = (((requirement as? TargetOther)?.baseRequirement ?: requirement) as? TargetObject)?.filter
            ?: return false
        return filter.alternatives.isEmpty() &&
            CardIntentAnalyzer.someoneElses(filter.baseFilter.controllerPredicate)
    }

    /**
     * The pipeline collections of [effect] that hold its own chosen targets: gathered from
     * [CardSource.ChosenTargets], or filtered out of such a collection.
     */
    private fun chosenTargetCollections(effect: Effect): Set<String> {
        val leaves = EffectWalker.leaves(effect)
        val names = leaves.filterIsInstance<GatherCardsEffect>()
            .filter { it.source == CardSource.ChosenTargets }.mapTo(HashSet()) { it.storeAs }
        val filters = leaves.filterIsInstance<FilterCollectionEffect>()
        do {
            val grown = filters.filter { it.from in names }
                .flatMap { listOfNotNull(it.storeMatching, it.storeNonMatching) }
        } while (names.addAll(grown))
        return names
    }

    /**
     * The pipeline collections of [effect] gathered straight from [CardSource.ChosenTargets] — every
     * chosen target of every slot, unnarrowed. (A filtered one, in [chosenTargetCollections], may
     * hold only some slots' targets, so it names no slot by itself.)
     */
    internal fun allChosenTargets(effect: Effect): Set<String> =
        EffectWalker.payoffLeaves(effect).filterIsInstance<GatherCardsEffect>()
            .filter { it.source == CardSource.ChosenTargets }.mapTo(HashSet()) { it.storeAs }

    /** The slots of [requirements] that choose an object rather than a player. */
    private fun objectSlots(requirements: List<TargetRequirement>): List<Int> = requirements.indices.filter {
        val requirement = (requirements[it] as? TargetOther)?.baseRequirement ?: requirements[it]
        requirement !is TargetPlayer && requirement !is TargetOpponent
    }

    /**
     * Whether [effect] exiles its own chosen targets and lets each card's **owner** cast it from
     * exile again — Airbend ("its owner may cast it for {2}"), Release to the Wind ("its owner may
     * cast it without paying its mana cost"), Suspend Aggression. The recast is a bounce that skips
     * the hand: tempo removal on their permanent, a save or an ETB re-buy on ours. A grant to the
     * caster instead ("exile target … you may cast that card", Abstruse Appropriation) is a steal,
     * not this, and stays unread. Riders on the same cards (a mana-cost waiver, a fixed or taxed
     * recast cost) only change the price of the recast.
     */
    internal fun ownerRecastsChosenTargets(effect: Effect): Boolean {
        val leaves = EffectWalker.payoffLeaves(effect)
        val chosen = chosenTargetCollections(effect)
        val exiled = leaves.filterIsInstance<MoveCollectionEffect>()
            .filter { it.from in chosen && (it.destination as? CardDestination.ToZone)?.zone == Zone.EXILE }
            .flatMapTo(HashSet()) { listOfNotNull(it.from, it.storeMovedAs) }
        return exiled.isNotEmpty() && leaves.any {
            it is GrantMayPlayFromExileEffect && it.ownerControls && it.from in exiled
        }
    }

    /**
     * Whether [move] puts [effect]'s own chosen targets into a graveyard or exile for good — no
     * owner recast ([ownerRecastsChosenTargets]) and no later step, now or in a delayed trigger,
     * returning what it moved to the battlefield (a pipeline blink).
     */
    internal fun removesChosenTargets(move: MoveCollectionEffect, effect: Effect): Boolean =
        (move.from in allChosenTargets(effect) || move.from in randomPicksOfChosenTargets(effect) ||
            remainderCounters(move, effect) != null) && removesForGood(move, effect)

    // Retribution hurts both piles. Cannibalize grows the survivor, so either side can be worth targeting.
    private fun remainderCounters(move: MoveCollectionEffect, effect: Effect): TargetPolarity? {
        val leaves = EffectWalker.leaves(effect)
        val split = leaves.filterIsInstance<SelectFromCollectionEffect>().firstOrNull {
            it.storeSelected == move.from && it.storeRemainder != null && it.from in allChosenTargets(effect)
        } ?: return null
        return leaves.filterIsInstance<AddCountersToCollectionEffect>()
            .firstOrNull { it.collectionName == split.storeRemainder }
            ?.let { counterPolarity(it.counterType) }
            ?.takeIf { it == TargetPolarity.BENEFICIAL || it == TargetPolarity.HARMFUL }
    }

    /**
     * The slots whose target the board sweep gathered as [collection] names outright — one
     * alternative of its filter is the target itself ([StatePredicate.IsEntity]), beside what else
     * the sweep takes along ("… and all other creatures with the same name as that creature").
     */
    private fun sweptTargetSlots(
        collection: String, effect: Effect, requirements: List<TargetRequirement>,
    ): List<Pair<Int, TargetPolarity>> =
        EffectWalker.leaves(effect).filterIsInstance<GatherCardsEffect>()
            .filter { it.storeAs == collection }
            .flatMap { gather ->
                when (val pool = gather.source) {
                    is CardSource.BattlefieldMatching -> {
                        val filter = pool.filter
                        // The target creature is also in the group of all creatures sharing its
                        // name (Isle of Vesuva), unless the effect explicitly spares the target.
                        val same = filter.cardPredicates.filterIsInstance<CardPredicate.SharesNameWith>().singleOrNull()
                        val slots = if (same != null && pool.player == Player.Each && !pool.excludeChosenTargets &&
                            !pool.group.excludeTarget && filter == GameObjectFilter.Creature.sharingNameWith(same.entity)
                        ) {
                            listOfNotNull(slotOf(same.entity, requirements)?.takeIf {
                                objectFilter(requirements[it])?.baseFilter == GameObjectFilter.Creature
                            })
                        } else namedMembers(filter, requirements)
                        slots.map { it to TargetPolarity.HARMFUL }
                    }
                    // A name supplied by our own graveyard card can remove an opposing permanent.
                    // Leave both graveyards open for simulation when the sweep reaches the battlefield.
                    is CardSource.FromMultipleZones -> {
                        if (pool.player != Player.Each || Zone.GRAVEYARD !in pool.zones) return@flatMap emptyList()
                        val same = pool.filter.cardPredicates.singleOrNull() as? CardPredicate.SharesNameWith
                            ?: return@flatMap emptyList()
                        if (pool.filter != GameObjectFilter.Any.sharingNameWith(same.entity)) return@flatMap emptyList()
                        val slot = slotOf(same.entity, requirements) ?: return@flatMap emptyList()
                        if (slot !in hateGraveyardSlots(requirements)) return@flatMap emptyList()
                        val polarity = if (Zone.BATTLEFIELD in pool.zones) TargetPolarity.FLEXIBLE else TargetPolarity.HARMFUL
                        listOf(slot to polarity)
                    }
                    else -> emptyList()
                }
            }
            .distinct()

    private fun bouncedSlots(
        move: MoveCollectionEffect,
        effect: Effect,
        requirements: List<TargetRequirement>,
    ): List<Int> {
        if (move.from in allChosenTargets(effect)) return permanentSlots(requirements)
        // Filtering out the creatures their controllers spared is still a bounce of
        // chosen targets. With one declaration every surviving member has the same slot.
        if (requirements.size == 1 && move.from in chosenTargetCollections(effect)) return permanentSlots(requirements)
        // A name sweep also includes the original, unless the gather excludes it.
        return EffectWalker.leaves(effect).filterIsInstance<GatherCardsEffect>().mapNotNull { gather ->
            if (gather.storeAs != move.from) return@mapNotNull null
            val source = gather.source as? CardSource.BattlefieldMatching ?: return@mapNotNull null
            if (source.excludeChosenTargets || source.group.excludeTarget || source.player != Player.Each) return@mapNotNull null
            // Returning the target's combat partners saves one side and costs the other
            // tempo. A bounce can also rescue our creatures by naming the one fighting them.
            val combat = source.filter.statePredicates.filterIsInstance<StatePredicate.IsBlockingEntity>().singleOrNull()
            if (combat != null && combat.eitherDirection) return@mapNotNull slotOf(combat.reference, requirements)
            // The explicit target branch also picks a nameless permanent (Echoing Truth).
            namedMembers(source.filter, requirements).singleOrNull()?.let { return@mapNotNull it }
            val same = source.filter.cardPredicates.filterIsInstance<CardPredicate.SharesNameWith>().singleOrNull()
                ?: return@mapNotNull null
            if (source.filter != GameObjectFilter.Permanent.sharingNameWith(same.entity)) return@mapNotNull null
            slotOf(same.entity, requirements)
        }
    }

    private fun namedMembers(filter: GameObjectFilter, requirements: List<TargetRequirement>): List<Int> =
        filter.anyOf.ifEmpty { listOf(filter) }
            .flatMap { it.statePredicates }
            .mapNotNull { predicate -> (predicate as? StatePredicate.IsEntity)?.let { slotOf(it.reference, requirements) } }
            .distinct()

    /**
     * The collections [effect] picks **at random** out of its own chosen targets — "choose target
     * nonland permanent you control and up to two target nonland permanents you don't control.
     * Destroy one of them at random" (Capricious Efreet). No player picks among them, so every
     * chosen target may be the one moved: each slot is acted on as if the move named it alone.
     */
    private fun randomPicksOfChosenTargets(effect: Effect): Set<String> {
        val chosen = allChosenTargets(effect)
        if (chosen.isEmpty()) return emptySet()
        return EffectWalker.leaves(effect).filterIsInstance<SelectFromCollectionEffect>()
            .filter { it.from in chosen && it.selection is SelectionMode.Random }
            .mapTo(HashSet()) { it.storeSelected }
    }

    /**
     * "Destroy all Auras attached to target land" (Street Sweeper): [gather] collects what is
     * attached to a target ([CardSource.AttachedTo]) and a later step puts that collection into a
     * graveyard or exile for good. The target itself is untouched, but the Auras and Equipment on a
     * permanent are overwhelmingly its controller's own — Wild Growth on their land, a pump on
     * their creature — so stripping them is aimed at an opponent's permanent, the slot reading
     * [TargetPolarity.HARMFUL]. A slot only our own permanents fill is left alone (there the strip is
     * the price of something else), as is an attachment filter confined to our own.
     *
     * "Unattach all Equipment from target creature" (Disarm, Fulgent Distraction) strips the same
     * gear without destroying it: a loop over the gathered collection whose body only unattaches each
     * one ([UnattachEquipmentEffect] on `IterationEntity`). The Equipment stays on the battlefield to
     * be re-equipped at sorcery speed, but this turn the creature fights without it — the same harm.
     */
    private fun attachmentRemovalSlot(
        gather: GatherCardsEffect,
        effect: Effect,
        requirements: List<TargetRequirement>,
    ): Int? {
        val source = gather.source as? CardSource.AttachedTo ?: return null
        if (source.zone != Zone.BATTLEFIELD) return null
        if (source.filter.controllerPredicate == ControllerPredicate.ControlledByYou) return null
        val slot = slotOf(source.host, requirements) ?: return null
        if (isOwnSide(requirements[slot])) return null
        val removed = EffectWalker.leaves(effect).any {
            (it is MoveCollectionEffect && it.from == gather.storeAs && removesForGood(it, effect)) ||
                (it is ForEachEffect && it.space == IterationSpace.Collection(gather.storeAs) &&
                    EffectWalker.leaves(it.body).let { body ->
                        body.isNotEmpty() && body.all { leaf -> leaf is UnattachEquipmentEffect && leaf.target == EffectTarget.IterationEntity }
                    })
        }
        return slot.takeIf { removed }
    }

    /**
     * "Attach all Auras enchanting target permanent to another permanent with the same controller"
     * (Glamer Spinners): [gather] collects what is attached to a target ([CardSource.AttachedTo])
     * and an [AttachToChosenHostEffect] moves that collection onto one host picked at resolution.
     * Nothing leaves play: their buff Auras shifted off their best attacker, our Pacifism shifted
     * onto their better creature, or our own Auras rescued from a host about to die — the slot can
     * be either side's, so it reads [TargetPolarity.FLEXIBLE] and the simulation weighs the board.
     */
    private fun rehostedAttachmentSlot(
        gather: GatherCardsEffect,
        effect: Effect,
        requirements: List<TargetRequirement>,
    ): Int? {
        val source = gather.source as? CardSource.AttachedTo ?: return null
        if (source.zone != Zone.BATTLEFIELD) return null
        val rehosted = EffectWalker.leaves(effect).any { it is AttachToChosenHostEffect && it.from == gather.storeAs }
        return if (rehosted) slotOf(source.host, requirements) else null
    }

    /**
     * Whether [move] puts what it moves into a graveyard or exile for good — [removesChosenTargets]
     * without asking where the moved collection came from.
     */
    private fun removesForGood(move: MoveCollectionEffect, effect: Effect): Boolean {
        val zone = (move.destination as? CardDestination.ToZone)?.zone
        if (zone != Zone.GRAVEYARD && zone != Zone.EXILE) return false
        if (zone == Zone.EXILE && ownerRecastsChosenTargets(effect)) return false
        // The return may read the moved cards back by the original collection's name, and sit in a
        // delayed trigger or an "if any were moved" branch (Phelia, Exuberant Shepherd's end-step return).
        fun deep(e: Effect): List<Effect> = EffectWalker.payoffLeaves(e).flatMap { leaf ->
            if (leaf is CreateDelayedTriggerEffect) listOf(leaf) + deep(leaf.effect) else listOf(leaf)
        }
        val leaves = deep(effect)
        val moved = listOfNotNull(move.from, move.storeMovedAs).toHashSet()
        // An exile linked to the source comes back as its linked-exile pile (Illusionist's Stratagem).
        if (move.linkToSource) {
            leaves.filterIsInstance<GatherCardsEffect>()
                .filter { it.source is CardSource.FromLinkedExile }.mapTo(moved) { it.storeAs }
        }
        CardIntentAnalyzer.expandDerivedCollections(leaves, moved)
        // "Destroy up to three target creatures … Return each card put into a graveyard this way to
        // the battlefield under your control" (Sorin, Lord of Innistrad): a destruction whose cards
        // come back under the caster's control is not a blink but a steal — still removal for the
        // target's controller. Only a return under the owner's control undoes it.
        val stolen = move.moveType == MoveType.Destroy
        return leaves.none {
            it is MoveCollectionEffect && it.from in moved &&
                (it.destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD &&
                !(stolen && !it.underOwnersControl && (it.destination as CardDestination.ToZone).player == Player.You)
        }
    }

    /** The graveyard-card slots of [requirements] not confined to our own graveyard. */
    private fun hateGraveyardSlots(requirements: List<TargetRequirement>): List<Int> = requirements.indices.filter { slot ->
        val filter = objectFilter(requirements[slot])
        filter?.zone == Zone.GRAVEYARD && !ownGraveyardOnly(filter)
    }

    /** The graveyard-card slots of [requirements] confined to our own graveyard. */
    private fun ownGraveyardSlots(requirements: List<TargetRequirement>): List<Int> = requirements.indices.filter { slot ->
        val filter = objectFilter(requirements[slot])
        filter?.zone == Zone.GRAVEYARD && ownGraveyardOnly(filter)
    }

    /** The slots of [requirements] that choose a permanent: no player, and no card in another zone. */
    internal fun permanentSlots(requirements: List<TargetRequirement>): List<Int> = requirements.indices.filter { slot ->
        val requirement = (requirements[slot] as? TargetOther)?.baseRequirement ?: requirements[slot]
        when (requirement) {
            is TargetPlayer, is TargetOpponent -> false
            is TargetObject -> requirement.filter.zone.let { it == null || it == Zone.BATTLEFIELD }
            else -> true
        }
    }

    /**
     * The slots an [ownerRecastsChosenTargets] pipeline acts on: every permanent slot, read
     * [TargetPolarity.FLEXIBLE] as a bounce is ([classify]'s move to hand). A slot whose card sits in
     * another zone (a graveyard card exiled beside it) is not bounced, and a player slot is no card.
     */
    private fun ownerRecastSlots(effect: Effect, requirements: List<TargetRequirement>): List<Int> {
        if (!ownerRecastsChosenTargets(effect)) return emptyList()
        return permanentSlots(requirements)
    }

    /** Each owner orders their own targets on top (Plow Under). All targets leave play. */
    internal fun ownersPutTargetsOnTop(effect: Effect): Boolean {
        val steps = (effect as? CompositeEffect)?.effects ?: return false
        val chosen = steps.firstOrNull() as? GatherCardsEffect ?: return false
        if (chosen.source != CardSource.ChosenTargets) return false
        val loop = steps.getOrNull(1) as? ForEachEffect ?: return false
        if ((loop.space as? IterationSpace.Players)?.players != Player.ActivePlayerFirst) return false
        val body = (loop.body as? CompositeEffect)?.effects ?: return false
        val own = body.firstOrNull() as? FilterCollectionEffect ?: return false
        val move = body.getOrNull(1) as? MoveCollectionEffect ?: return false
        return own.from == chosen.storeAs && own.filter == GameObjectFilter.Any.ownedByYou() &&
            move.from == own.storeMatching && move.destination == CardDestination.ToZone(Zone.LIBRARY, Player.You, ZonePlacement.Top)
    }

    /**
     * Whether [effect] is a pipeline blink: it exiles its own chosen targets and, in the same
     * resolution, moves them — the exiled collection, or the source's linked-exile pile it filled —
     * back onto the battlefield (Displace, Ghostly Flicker, Illusionist's Stratagem). A move behind a
     * condition is still a leaf here, so this reads the card's plan, as [EffectWalker.blinkMoves]
     * does for "exile it, then return it".
     */
    internal fun blinksChosenTargets(effect: Effect): Boolean =
        blinksCollections(effect, chosenTargetCollections(effect)) || blinkedEntities(effect).isNotEmpty()

    private fun blinkedEntities(effect: Effect): List<EffectTarget> =
        EffectWalker.leaves(effect).filterIsInstance<GatherCardsEffect>().mapNotNull { gather ->
            val entity = (gather.source as? CardSource.Entity)?.entity ?: return@mapNotNull null
            entity.takeIf { it.isSlot() && blinksCollections(effect, setOf(gather.storeAs)) }
        }

    private fun blinksCollections(effect: Effect, chosen: Set<String>): Boolean {
        val leaves = EffectWalker.leaves(effect)
        if (chosen.isEmpty()) return false
        val exiles = leaves.filterIsInstance<MoveCollectionEffect>()
            .filter { it.from in chosen && (it.destination as? CardDestination.ToZone)?.zone == Zone.EXILE }
        if (exiles.isEmpty()) return false
        val exiled = exiles.flatMapTo(HashSet()) { listOfNotNull(it.from, it.storeMovedAs) }
        if (exiles.any { it.linkToSource }) {
            leaves.filterIsInstance<GatherCardsEffect>()
                .filter { it.source is CardSource.FromLinkedExile }.mapTo(exiled) { it.storeAs }
        }
        // A shuffled pile can bring the exiled cards back together with a library search.
        for (pile in leaves.filterIsInstance<ShufflePileEffect>()) {
            if (pile.from.any { it in exiled }) exiled += pile.storeAs
        }
        return leaves.any {
            it is MoveCollectionEffect && it.from in exiled &&
                (it.destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD
        }
    }

    /**
     * The graveyard slots a pipeline gathers and brings back — [recursionSlot]'s single-card move,
     * spelled as `gather` + `move`. "Return target creature card from your graveyard to your hand"
     * as `moveTracked(gather(CardSource.Entity(t)), ToZone(HAND))`, to read what came back (Foul
     * Renewal), and "put any number of target creature cards from your graveyard on top of your
     * library" as `toLibraryTop(gather(ChosenTargets))` (Gravepurge, Forever Young): the card comes
     * back to us, so the best card is the one to name. As with the single move, onto our own
     * battlefield or into our hand from any graveyard, into the library only out of our own — from
     * anyone's graveyard a tuck is graveyard hate. A `ChosenTargets` gather reads only when every
     * slot is a graveyard card, so a battlefield slot beside it keeps its own reading.
     */
    private fun pipelineGraveyardReturnSlots(effect: Effect, requirements: List<TargetRequirement>): Set<Int> {
        fun inGraveyard(slot: Int) = objectFilter(requirements[slot])?.zone == Zone.GRAVEYARD
        // The return may sit in a delayed trigger carrying the gathered card ("return that card …
        // at the beginning of your next upkeep", Rescue from the Underworld).
        val leaves = EffectWalker.leavesThroughDelayed(effect)
        val returned = mutableSetOf<Int>()
        for (gather in leaves.filterIsInstance<GatherCardsEffect>()) {
            val slots = when (val source = gather.source) {
                is CardSource.ChosenTargets ->
                    requirements.indices.toList().takeIf { it.isNotEmpty() && it.all(::inGraveyard) }
                is CardSource.Entity -> slotOf(source.entity, requirements)?.takeIf(::inGraveyard)?.let(::listOf)
                // A sweep may explicitly select the target alongside all of its namesakes.
                is CardSource.FromZone -> if (source.zone == Zone.GRAVEYARD && source.player == Player.You) {
                    namedMembers(source.filter, requirements)
                        .filter { inGraveyard(it) && ownGraveyardOnly(objectFilter(requirements[it])) }
                        .takeIf { it.isNotEmpty() }
                } else null
                else -> null
            } ?: continue
            val collections = hashSetOf(gather.storeAs)
            CardIntentAnalyzer.expandDerivedCollections(leaves, collections)
            val comesBack = leaves.any { leaf ->
                val move = leaf as? MoveCollectionEffect ?: return@any false
                val to = move.destination as? CardDestination.ToZone ?: return@any false
                move.from in collections && move.faceDown == null && to.player == Player.You && when (to.zone) {
                    Zone.HAND -> true
                    Zone.BATTLEFIELD -> !move.underOwnersControl
                    Zone.LIBRARY -> slots.all { ownGraveyardOnly(objectFilter(requirements[it])) }
                    else -> false
                }
            }
            // An exiled card used as the template for our token copy is also worth
            // picking for its power. Follow the specific move's output through its gate.
            val copied = slots.all { ownGraveyardOnly(objectFilter(requirements[it])) } &&
                leaves.filterIsInstance<MoveCollectionEffect>().any { move ->
                    move.from in collections && move.storeMovedAs != null &&
                        (move.destination as? CardDestination.ToZone)?.zone == Zone.EXILE &&
                        EffectWalker.payoffLeaves(effect).any { it is CreateTokenCopyOfTargetEffect &&
                            it.controller == null && (it.target as? EffectTarget.PipelineTarget)?.collectionName == move.storeMovedAs }
                }
            if (comesBack || copied) returned += slots
        }
        return returned
    }

    /**
     * The permanent slots a pipeline gathers one at a time and removes for good — "exile any number
     * of target creatures. For each creature exiled this way, its controller creates a 4/4 Sphinx"
     * (Hour of Need) as `IfYouDo(moveTracked(gather(CardSource.Entity(t)), ToZone(EXILE)), then = …)`
     * per target: the single-target exile it is, spelled as gather + tracked move so the payoff can
     * ask what left. The move usually sits in an "if you do" gate's action, which the payoff walk
     * leaves out as a price; here it is the card's removal, not a cost paid with our own things,
     * so the gate's interior is read too ([CardIntentAnalyzer.gateInteriorLeaves]). A slot that
     * can only hold our own permanents is skipped: exiling our own thing is a price, not removal.
     */
    private fun pipelineRemovalSlots(effect: Effect, requirements: List<TargetRequirement>): Set<Int> =
        pipelineRemovals(effect, requirements).mapTo(HashSet()) { it.first }

    /**
     * Each [pipelineRemovalSlots] slot with the move that removes it — what the intent reader
     * ([CardIntentAnalyzer]) reads as the single-target destroy or exile it amounts to.
     */
    internal fun pipelineRemovals(effect: Effect, requirements: List<TargetRequirement>): List<Pair<Int, MoveCollectionEffect>> {
        val permanent = permanentSlots(requirements).toSet()
        val leaves = CardIntentAnalyzer.gateInteriorLeaves(effect)
        val removed = mutableListOf<Pair<Int, MoveCollectionEffect>>()
        for (gather in leaves.filterIsInstance<GatherCardsEffect>()) {
            val entity = (gather.source as? CardSource.Entity)?.entity ?: continue
            val slot = slotOf(entity, requirements)?.takeIf { it in permanent && !isOwnSide(requirements[it]) } ?: continue
            leaves.firstOrNull { it is MoveCollectionEffect && it.from == gather.storeAs && removesForGood(it, effect) }
                ?.let { removed += slot to (it as MoveCollectionEffect) }
        }
        return removed
    }

    /** The permanent slots a pipeline blinks ([blinksChosenTargets]). */
    private fun pipelineBlinkSlots(effect: Effect, requirements: List<TargetRequirement>): List<Int> {
        if (!blinksCollections(effect, chosenTargetCollections(effect))) {
            return blinkedEntities(effect).mapNotNull { slotOf(it, requirements) }.filter { it in permanentSlots(requirements) }
        }
        return requirements.indices.filter { slot ->
            val requirement = (requirements[slot] as? TargetOther)?.baseRequirement ?: requirements[slot]
            requirement is TargetObject && requirement.filter.zone.let { it == null || it == Zone.BATTLEFIELD }
        }
    }

    /**
     * Whether [requirements]' first slot is a target opponent and some step of [leaves] has that
     * player make the selection ([Chooser.TargetPlayer] resolves to the first target) — or decide a
     * punisher gate between two payoffs of ours ("target opponent may choose to put those cards into
     * your hand. If they don't, … draw five cards", Covenant of Minds), when neither branch names
     * the slot itself.
     */
    private fun decidedByTargetOpponent(leaves: List<Effect>, requirements: List<TargetRequirement>): Boolean {
        val first = requirements.firstOrNull()?.let { (it as? TargetOther)?.baseRequirement ?: it }
        if (first !is TargetOpponent) return false
        return leaves.any {
            (it is SelectFromCollectionEffect && it.chooser == Chooser.TargetPlayer) ||
                // A targeted opponent can also make a non-targeting choice in their own
                // player frame. Their selection is collected for a later step.
                (it is ForEachEffect && (it.space as? IterationSpace.Players)?.players == Player.TargetOpponent &&
                    EffectWalker.leaves(it.body).any { pick ->
                        pick is SelectTargetEffect && pick.nonTargeting && !pick.atRandom && pick.storeAs in it.collectCollections
                    }) ||
                (it is ChoosePileEffect && it.chooser == Chooser.TargetPlayer) ||
                (it is GatedEffect && it.otherwise != null && it.decisionMaker?.let { decider -> slotOf(decider, requirements) } == 0)
        }
    }

    /** Whether [requirements]' first slot is a target opponent taking part in a secret choice of [effect]'s. */
    private fun secretlyChoosesAgainstUs(effect: Effect, requirements: List<TargetRequirement>): Boolean =
        requirements.firstOrNull() is TargetOpponent && EffectWalker.leaves(effect).any { leaf ->
            leaf is SecretChoiceEffect && leaf.participants.any { playerSlotOf(it, requirements) == 0 }
        }

    /**
     * The own-graveyard slots of [requirements] whose card's name [effect] notes
     * ([StoreCardNameEffect], neutral bookkeeping on its own) to search our own library for cards
     * of that name ([CardPredicate.NameEqualsChosen]) and put them into our hand: the slot names
     * what we tutor for. Searching an opponent's library for the name (Lobotomy, Cranial
     * Extraction) is disruption and reads nothing here.
     */
    private fun namedTutorSlots(effect: Effect, requirements: List<TargetRequirement>): List<Int> {
        val leaves = EffectWalker.leaves(effect)
        val chosen = allChosenTargets(effect)
        val names = leaves.filterIsInstance<StoreCardNameEffect>().filter { it.from in chosen }.mapTo(HashSet()) { it.storeAs }
        if (names.isEmpty()) return emptyList()
        val found = leaves.filterIsInstance<GatherCardsEffect>().filter { gather ->
            val source = gather.source as? CardSource.FromZone ?: return@filter false
            source.zone == Zone.LIBRARY && source.player == Player.You &&
                source.filter.cardPredicates.any { it is CardPredicate.NameEqualsChosen && it.variableName in names }
        }.mapTo(HashSet()) { it.storeAs }
        if (found.isEmpty()) return emptyList()
        CardIntentAnalyzer.expandDerivedCollections(leaves, found)
        val toHand = leaves.any { leaf ->
            val to = (leaf as? MoveCollectionEffect)?.destination as? CardDestination.ToZone
            leaf is MoveCollectionEffect && leaf.from in found && to?.zone == Zone.HAND && to.player == Player.You
        }
        if (!toHand) return emptyList()
        return requirements.indices.filter { slot ->
            val filter = objectFilter(requirements[slot])
            filter?.zone == Zone.GRAVEYARD && ownGraveyardOnly(filter)
        }
    }

    /**
     * The leaves that act on their target without naming it: the counter, the spell-exile and the
     * redirect on "target spell", and damage divided among the chosen targets.
     * Only "counter *target* spell" — one that counters the triggering spell aims at nothing chosen.
     */
    private fun implicitTargetPolarity(leaf: Effect): TargetPolarity? = when (leaf) {
        // "Deals 2 damage divided as you choose among one or two targets" (Samut, the Tested,
        // Electrolyze, Arc Lightning): damage to each target the requirement chose, like the
        // named [DealDamageEffect] — the leaf carries no target of its own, so the slot is read here.
        is DividedDamageEffect -> TargetPolarity.HARMFUL
        is SwapBlockingAssignmentsEffect, is ChangeSpellTargetEffect -> TargetPolarity.FLEXIBLE
        is CounterEffect ->
            if (leaf.targetSource == CounterTargetSource.Chosen) TargetPolarity.HARMFUL else null
        is ExileTargetSpellEffect -> TargetPolarity.HARMFUL
        // "Counter target black spell unless its controller pays {B} or {3}" (Thrull Wizard): the
        // spell's controller buys it out of the suffer, so the slot reads as the suffer's own does.
        is PayOrSufferEffect -> if (leaf.player != EffectTarget.TargetController) null else
            targetLeaves(leaf.suffer).mapNotNull { penalty ->
                // The controller may pay to avoid destruction later in combat (Winter's Chill).
                if (penalty is CreateDelayedTriggerEffect && EffectWalker.firedLeaves(penalty).any {
                        it is MoveToZoneEffect && it.byDestruction && it.target == EffectTarget.ContextTarget(0)
                    }) TargetPolarity.HARMFUL
                else implicitTargetPolarity(penalty)
            }.distinct().singleOrNull()
        // "Return target spell to its owner's hand" (Failure, Reprieve, Hullbreaker Horror): the
        // spell is undone and its mana spent for nothing — a tempo counter, only worth aiming at
        // an opposing spell.
        is ReturnSpellToOwnersHandEffect -> TargetPolarity.HARMFUL
        else -> null
    }

    /**
     * Whether [effect] leaves its permanent neither a creature nor its abilities. One that keeps its
     * text (Captain Rex Nebula's Vehicles) or becomes another creature (Oko's Elk) is not shut off.
     */
    internal fun stripsToNoncreature(effect: BecomeArtifactEffect): Boolean =
        effect.loseAllAbilities && effect.cardTypes?.let { CardType.CREATURE.name !in it } == true

    /**
     * What [leaf] does to each object it names. Effects absent from this table name nothing, which
     * leaves their slot unattributed — and a slot with no attributed leaf is [TargetPolarity.UNKNOWN].
     */
    private fun classify(
        leaf: Effect,
        definitions: CardLookup = NO_DEFINITIONS,
        source: CardDefinition? = null,
    ): List<Pair<EffectTarget, TargetPolarity>> {
        // "If damage is prevented this way, you may have Channel Harm deal that much damage to
        // target creature": the shield's reaction can name the spell's own targets, read as the
        // reaction's leaves are anywhere else — a damage reaction aims at their side.
        // Opposite outcomes of a flip never happen together. The same amount of life
        // won or lost by a target (Game of Chaos) makes it a gamble on either side.
        if (leaf is FlipCoinEffect) {
            fun swings(gain: Effect?, loss: Effect?): List<EffectTarget> {
                if (gain == null || loss == null) return emptyList()
                val losses = EffectWalker.payoffLeaves(loss).filterIsInstance<LoseLifeEffect>()
                return EffectWalker.payoffLeaves(gain).filterIsInstance<GainLifeEffect>().mapNotNull { win ->
                    win.target.takeIf { target -> losses.any { it.target == target && it.amount == win.amount } }
                }
            }
            return (swings(leaf.wonEffect, leaf.lostEffect) + swings(leaf.lostEffect, leaf.wonEffect))
                .map { it to TargetPolarity.FLEXIBLE }
        }
        val reaction = (leaf as? PreventDamageEffect)?.onPrevented
        if (leaf is PreventDamageEffect && reaction != null) {
            return classify(leaf.copy(onPrevented = null), definitions, source) +
                EffectWalker.leaves(reaction).flatMap { classify(it, definitions, source) }
        }
        val tapChoices = tapOrUntapTargets(leaf)
        if (tapChoices.isNotEmpty()) return tapChoices.map { it to TargetPolarity.FLEXIBLE }
        // Counters moved or removed whatever their kind — "move all counters from The Ozolith onto
        // target creature", "put its counters on target creature you control", "remove a counter
        // from target permanent" (Etched Slith): the counters carry the meaning, and they are only
        // known on the board. +1/+1, loyalty or keyword counters are a gift where they land and a
        // loss where they leave; -1/-1, stun or time counters the reverse. Neither side is fixed,
        // so both stay open and the simulation weighs the counters each candidate holds.
        val move = when (leaf) {
            is MoveAllCountersEffect -> leaf.source to leaf.destination
            is MoveCountersEffect -> leaf.source to leaf.destination
            is MoveChosenCountersToTargetEffect -> leaf.source to leaf.destination
            is MoveCountersEachKindMissingEffect -> leaf.source to leaf.destination
            else -> null
        }
        if (move != null) {
            return listOf(move.first to TargetPolarity.FLEXIBLE, move.second to TargetPolarity.FLEXIBLE)
        }
        // "Copy target spell" / "copy target spell or ability" (Twincast, Return the Favor,
        // Lithoform Engine): the copy is ours
        // whichever side the original belongs to, and it is worth what that object does, which
        // only the stack shows — so both sides stay open, as a copied permanent's source does.
        if (leaf is com.wingedsheep.sdk.scripting.effects.ChangeSpellXEffect)
            return listOf(leaf.target to TargetPolarity.BENEFICIAL)
        if (leaf is CopyTargetSpellOrAbilityEffect) return listOf(leaf.target to TargetPolarity.FLEXIBLE)
        if (leaf is CopyForOtherPossibleTargetsEffect) return listOf(leaf.target to TargetPolarity.FLEXIBLE)
        if (leaf is TakeDesignationEffect) return listOf(leaf.target to TargetPolarity.BENEFICIAL)
        if (leaf is GrantPlayerProtectionEffect) return listOfNotNull(
            leaf.target to TargetPolarity.BENEFICIAL,
            // The chosen player supplies the protection quality. They can also be
            // getting an extra turn, so choosing the threat depends on the position.
            leaf.fromPlayer?.let { it to TargetPolarity.FLEXIBLE },
        )
        // A forced attack constrains the attacker and threatens the named defender.
        if (leaf is GoadEffect) return listOf(
            leaf.target to if (leaf.remove) TargetPolarity.BENEFICIAL else TargetPolarity.HARMFUL,
        )
        if (leaf is MarkMustAttackEffect) return listOfNotNull(
            leaf.target to TargetPolarity.HARMFUL,
            leaf.defender?.let { it to TargetPolarity.HARMFUL },
        )
        // "The controller of target spell copies it" (Meletis Charlatan) hands the copy to the
        // spell's own controller, so it is a gift to that side: aim it at our own spells.
        if (leaf is CopyTargetSpellEffect) {
            val polarity = if (leaf.copier is Player.ControllerOf) TargetPolarity.BENEFICIAL else TargetPolarity.FLEXIBLE
            return listOf(leaf.target to polarity)
        }
        if (leaf is CopyTargetTriggeredAbilityEffect) return listOf(leaf.target to TargetPolarity.FLEXIBLE)
        // "Create a token that's a copy of target artifact" (Saheeli's Artistry, Cackling
        // Counterpart's any-side kin): the token is ours whichever side the original sits on, as a
        // copied spell is. A copy of our own permanent is [ownCopySlot]'s gift; one any side can
        // fill is the best permanent on the board, which only the simulation sees. A targeted recipient
        // of the copy is read by [tokenGiftSlot]. A copy of the holder itself aims at nothing; it is
        // its controller's gain ([controllerPolarity]).
        if (leaf is CreateTokenCopyOfTargetEffect && leaf.controller == null && leaf.target != EffectTarget.Self) {
            return listOf(leaf.target to TargetPolarity.FLEXIBLE)
        }
        // "You may choose new targets for target spell" (Insidious Will, Wild Ricochet): the
        // all-targets redirect, read as the unrestricted single-target [ChangeTargetEffect] is — an
        // opposing spell turned away from what it aimed at, or one of ours re-aimed after its
        // target went bad. Where the targets go is the decision's question.
        if (leaf is ChangeTriggeringObjectTargetsEffect) return listOf(leaf.spell to TargetPolarity.FLEXIBLE)
        // "Target opponent loses 1 life for each attacking creature you control. You gain that much
        // life" (Foul-Tongue Shriek, Bloodhunter Bat's "target player"): the single LoseLife and
        // GainLife above in one step — the player who loses is hurt, the one who gains is helped.
        if (leaf is DrainLifeEffect) return listOfNotNull(
            leaf.from.takeIf { it.isSlot() }?.let { it to TargetPolarity.HARMFUL },
            leaf.to.takeIf { it.isSlot() }?.let { it to TargetPolarity.BENEFICIAL },
        )
        // A redirection shield: what it protects is helped, where the damage lands is hurt — "the
        // next 2 damage that a source of your choice would deal to you and/or permanents you control
        // this turn is dealt to any target instead" (Harm's Way), "the next time a source of your
        // choice would deal damage to target creature this turn, that damage is dealt to you
        // instead" (Jade Monolith), "the next 1 damage that would be dealt to this creature this turn
        // is dealt to target creature instead" (Zealous Inquisitor). A shield keyed to
        // one targeted source ("by target attacking creature", Shimian Night Stalker; "by target
        // sorcery spell", Reverberation) is aimed at a threat: theirs.
        if (leaf is RedirectDamageFromChosenSourceEffect) return listOfNotNull(
            leaf.protectedTarget?.takeIf { it.isSlot() }?.let { it to TargetPolarity.BENEFICIAL },
            leaf.redirectTo?.takeIf { it.isSlot() }?.let { it to TargetPolarity.HARMFUL },
        )
        if (leaf is RedirectNextDamageEffect) return listOfNotNull(
            *leaf.protectedTargets.filter { it.isSlot() || it in HOST_TARGETS }.map { it to TargetPolarity.BENEFICIAL }.toTypedArray(),
            leaf.redirectTo.takeIf { it.isSlot() }?.let { it to TargetPolarity.HARMFUL },
            leaf.fromSource?.takeIf { it.isSlot() }?.let { it to TargetPolarity.HARMFUL },
        )
        // "Target opponent gains control of this Equipment" (Avarice Amulet, Jinxed Idol), "target
        // opponent gains control of target permanent you control" (Harmless Offering): a hand-off
        // whose worth to the receiver is the permanent's — a gift when it is an Equipment, a curse
        // when it is Jinxed Idol — so the player slot is the simulation's to price. The permanent
        // handed over is the price of it, read as an exchange's own side is: understood, pruning
        // nothing, and the removal ranking still gives away our worst.
        if (leaf is GiveControlToTargetPlayerEffect) return listOfNotNull(
            leaf.permanent.takeIf { it.isSlot() || it == EffectTarget.IterationEntity }?.let { it to TargetPolarity.FLEXIBLE },
            leaf.newController.takeIf { it.isSlot() }?.let { it to TargetPolarity.FLEXIBLE },
        )
        // "Exile target creature or enchantment you don't control until target enchantment you control
        // leaves the battlefield" (Calix, Destiny's Hand): the exile holds only while the anchor
        // stays, so the anchor goes on a permanent of ours.
        if (leaf is MoveUntilSourceLeavesEffect && leaf.anchor.isSlot()) return listOfNotNull(
            leaf.target.takeIf { it.isSlot() }?.let { it to TargetPolarity.HARMFUL },
            leaf.anchor to TargetPolarity.BENEFICIAL,
        )
        punisherReading(leaf, definitions, source)?.let { return it }
        val polarity: Pair<EffectTarget, TargetPolarity?> = when (leaf) {
            // Off the battlefield to a graveyard or exile is removal, and so is a tuck onto a
            // library (Expel from Orazca's "on top of its owner's library instead", Chaos Warp): it
            // costs its owner the draw that gets it back, a worse bounce. A tuck counts only when the
            // move is known to start on the battlefield ([withRequirementZone], or the permanent an
            // Aura enchants: Dramatic Accusation's "shuffle enchanted creature into its owner's
            // library") — "put target card
            // from your graveyard on top of your library" (Academy Ruins) is a recursion. To hand is
            // flexible: bouncing your own creature in response to removal is a real play
            // (`lastchance-05`). A move onto the battlefield or out of a graveyard is
            // recursion, whose polarity is about the card's owner rather than a controller.
            // "Choose target face-up exiled card. Its owner shuffles it into their library"
            // (Riftsweeper): a face-up card left in exile is one its owner still has a use for —
            // a suspended spell counting down, an adventurer, a plotted or impulse-drawn card, a
            // creature held until a source leaves — and the shuffle takes that use away, as
            // exiling a card out of a graveyard takes away its recursion. Aimed at an opponent's.
            is MoveToZoneEffect -> leaf.target to when {
                leaf.fromZone == Zone.EXILE && leaf.destination == Zone.LIBRARY && leaf.target.isSlot() ->
                    TargetPolarity.HARMFUL
                leaf.fromZone != null && leaf.fromZone != Zone.BATTLEFIELD -> null
                leaf.destination == Zone.GRAVEYARD || leaf.destination == Zone.EXILE -> TargetPolarity.HARMFUL
                leaf.destination == Zone.LIBRARY &&
                    (leaf.fromZone == Zone.BATTLEFIELD || leaf.target in HOST_TARGETS) -> TargetPolarity.HARMFUL
                leaf.destination == Zone.HAND -> TargetPolarity.FLEXIBLE
                else -> null
            }
            is MoveUntilSourceLeavesEffect -> leaf.target to TargetPolarity.HARMFUL
            // "Return target spell or creature to its owner's hand" (Fatehold Charm, Unsubstantiate):
            // the bounce above, reaching the stack too — it rescues our creature from removal as
            // readily as it sets back their spell or blocker.
            is ReturnSpellOrPermanentToOwnersHandEffect -> leaf.target to TargetPolarity.FLEXIBLE
            // "Its owner puts it on their choice of the top or bottom of their library" (Dire
            // Downdraft, Aether Gust, Plan for All Outcomes): the owner picks the position, so at
            // best they draw it again in place of a fresh card — the tuck above, a worse bounce.
            is PutOnLibraryPositionOfChoiceEffect -> leaf.target to TargetPolarity.HARMFUL
            is ExileUntilLeavesEffect -> leaf.target to TargetPolarity.HARMFUL
            is DealDamageEffect -> leaf.target to TargetPolarity.HARMFUL
            is GainControlEffect -> leaf.target to TargetPolarity.HARMFUL
            is CantBlockEffect -> leaf.target to TargetPolarity.HARMFUL
            // "Target creature can't attack" (detain, Inaction Injunction): an attacker benched.
            is CantAttackEffect -> leaf.target to TargetPolarity.HARMFUL
            // "Creatures target opponent controls don't untap during their next untap step"
            // (Imaginary Threats, Exhaustion, Mana Vapors): the target player's permanents stay
            // tapped through a turn — a tapper's lock on that player, never a gift.
            is SkipUntapEffect -> leaf.target to TargetPolarity.HARMFUL
            // "Target opponent skips their next combat phase" (Stonehorn Dignitary) and its kin: a
            // part of the target player's turn taken away — aimed at ourselves it only costs us.
            is SkipStepOrPhaseEffect -> leaf.target to TargetPolarity.HARMFUL
            // "You control target player during that player's next turn" (Mindslaver, Worst Fears):
            // their turn is played against them; aimed at ourselves it does nothing.
            is HijackNextTurnEffect -> leaf.target to TargetPolarity.HARMFUL
            // Forcing a block can trade the target into a blocker or draw blockers away from its
            // teammates. Neither the one-blocker nor the all-blockers form fixes a target side;
            // keep both sides available to simulation, including beside a pump (Emergent Growth).
            is MustBeBlockedEffect -> leaf.target to TargetPolarity.FLEXIBLE
            // Making an unblocked attacker blocked stops it hitting the defender (Dazzling Beauty).
            is BecomeBlockedEffect -> leaf.attacker to TargetPolarity.HARMFUL
            // "Remove target attacking or blocking creature from combat" (Hollowhenge Spirit,
            // Reconnaissance, Gustcloak Sentinel's kin): an opposing attacker that deals no damage,
            // or a blocker pulled off our attacker — but also our own blocked attacker or doomed
            // blocker saved from the fight. Both sides are real plays, and which one wins is the
            // board's question, so the slot stays open for the simulation.
            is RemoveFromCombatEffect -> leaf.target to TargetPolarity.FLEXIBLE
            is ReselectAttackDefenderEffect -> leaf.target to TargetPolarity.FLEXIBLE
            // "Change the text of target spell or permanent by replacing all instances of one color
            // word with another" (Sleight of Mind, Trait Doctoring, Crystal Spray's basic land type):
            // its worth is the words the target carries — our creature's "protection from white"
            // turned to the opponent's colour, or their "islandwalk" turned to a land we don't
            // control — and the words are chosen on resolution. Neither side is fixed, so both stay
            // open and the simulation weighs what each candidate's rewritten text does.
            is ChangeWordInTextEffect -> leaf.target to TargetPolarity.FLEXIBLE
            // A redirect takes the spell or ability away from what its controller aimed it at. Pulled
            // onto this creature (Spellskite, Hydroelectric Specimen) or off ourselves (Reflecting
            // Mirror), it is only ever worth doing to an opposing object. An unrestricted "change the
            // target" (Bolt Bend, Misdirection) can also re-aim one of ours whose target went bad, so
            // its slot stays open to both sides; where it points is the decision's question.
            // A redirect of a spell named by reference (the triggering spell) aims at nothing chosen.
            is ChangeTargetEffect -> leaf.spell to
                if (leaf.newTarget != null || leaf.onlyIfCurrentTargetIsController) TargetPolarity.HARMFUL
                else TargetPolarity.FLEXIBLE
            is AnimateLandEffect -> leaf.target to if (leaf.power <= 1 && leaf.toughness <= 1)
                TargetPolarity.FLEXIBLE else TargetPolarity.BENEFICIAL
            // "Target land becomes a 3/3 Elemental creature with haste until end of turn" (Embodiment
            // of Fury): a body-sized animate names nothing here, like a large base above, and alone it
            // reads as a gift ([animateSlots]). Beside an effect that reads the slot one way (Lizard,
            // Connors's Curse strips abilities as it rebases to 4/4) that effect decides. A body too
            // small to fight with (a 0/1 or 1/1) is as often the setup for killing it: either side.
            is BecomeCreatureEffect -> if (baseStatsPolarity(leaf.power, leaf.toughness) != null)
                leaf.target to TargetPolarity.FLEXIBLE else return emptyList()
            // "Target land you control becomes the basic land type of your choice until end of turn"
            // (Grixis Illusionist, Dream Thrush): fixing our own colours, or rewriting theirs so it
            // taps for the wrong one or opens a landwalk (Slimy Kavu's Swamp). The land loses its
            // old type's mana ability and gains the new one's (CR 305.7); which side that helps is
            // the board's to say.
            is SetLandTypeEffect -> leaf.target to TargetPolarity.FLEXIBLE
            // "Target creature blocks this turn if able" (Peema Aether-Seer, Culvert Ambusher):
            // takes the block choice away from its controller, dragging the creature into a block
            // it would not have made — the opponent's creature, like "can't block" above.
            is MarkMustBlockEffect -> leaf.target to TargetPolarity.HARMFUL
            // "Up to one target creature defending player controls blocks it this combat if able"
            // (Impetuous Devils, Avalanche Tusker): the same forced block, pinned to the attacker
            // that names it — a blocker dragged off the rest of the defence or into a bad trade.
            is ForceBlockEffect -> leaf.target to TargetPolarity.HARMFUL
            // Provoke is that forced block with an untap that only exists to make it possible.
            is ProvokeEffect -> leaf.target to TargetPolarity.HARMFUL
            // "Transform target Werewolf you control" (Waxing Moon), "transform target Incubator
            // token you control" (Elvish Vatkeeper, Seedpod Caretaker): the cards that aim a
            // transform aim it at their controller's own double-faced permanent, whose other face
            // is the one they want — a gift. A permanent transforming itself names no slot.
            is TransformEffect -> leaf.target to TargetPolarity.BENEFICIAL
            is CantBeRegeneratedEffect -> leaf.target to TargetPolarity.HARMFUL
            // "Target creature loses all abilities" strips its holder — the static LoseAllAbilities
            // an Aura grants reads the same. A drawback-only creature gains from it, but that is a
            // board fact the cards that aim it (Lizard, Connors's Curse; Azure Beastbinder) don't rely on.
            is RemoveAllAbilitiesEffect -> leaf.target to TargetPolarity.HARMFUL
            // "Becomes a Treasure artifact … and loses all other card types and abilities" (Kitesail
            // Larcenist, Vraska, Betrayal's Sting): the creature is gone but for a mana rock.
            is BecomeArtifactEffect ->
                if (stripsToNoncreature(leaf)) leaf.target to TargetPolarity.HARMFUL else return emptyList()
            // "Turn target creature with a morph ability face down" (Backslide, Master of the Veil):
            // its holder is left a nameless 2/2 with no abilities until it pays the morph cost again —
            // the same strip as losing all abilities, aimed at an opponent's creature.
            is TurnFaceDownEffect -> leaf.target to TargetPolarity.HARMFUL
            // "That player can't get counters" (Suncleanser): a prohibition on the player — the
            // energy, experience and other counters they build toward stop coming. Locking out
            // poison would help them, but the cards aim it at an opponent to shut off their engine.
            is LockPlayerCountersEffect -> leaf.target to TargetPolarity.HARMFUL
            is MarkExileOnDeathEffect -> leaf.target to TargetPolarity.HARMFUL
            // "The next time damage would be dealt to target creature this turn, destroy that creature
            // instead" (Kill-Suit Cultist): any damage at all is lethal to it. Other results name nothing.
            is GrantReplacementEffectEffect ->
                if (removesWhatWouldBeDamaged(leaf.replacement)) leaf.target to TargetPolarity.HARMFUL else return emptyList()
            // "Create a 1/1 Saproling creature token that's blocking target creature attacking you" (Flash
            // Foliage): the attacker is stopped and fought by a body it didn't have to face, so it is
            // theirs to name. The blocker's half names nothing here: being sent into that fight can save
            // it or spend it (Balduvian Warlord), which its other steps or the board decide.
            is BecomeBlockingEffect -> leaf.attacker to TargetPolarity.HARMFUL
            is TapUntapEffect -> leaf.target to
                if (leaf.tap) TargetPolarity.HARMFUL else TargetPolarity.BENEFICIAL
            is ModifyStatsEffect -> leaf.target to oneShotStatsPolarity(leaf.powerModifier, leaf.toughnessModifier)
            // "Target creature has base power and toughness 0/0" (Multiply by Zero) is removal. A
            // larger fixed base names nothing here, so the slot's other effects decide it (Taranika's
            // 4/4 + indestructible), and alone it reads flexible ([largeBaseSlots]). A dynamic base (Exuberant Wolfbear copies its own power) can
            // grow or shrink the target, so both sides stay open.
            is SetBaseStatsEffect -> leaf.target to (baseStatsPolarity(leaf.power, leaf.toughness)
                ?: (if (listOfNotNull(leaf.power, leaf.toughness).any { it !is DynamicAmount.Fixed })
                    TargetPolarity.FLEXIBLE else return emptyList()))
            // "<fighter> fights target creature": the creature fought is dealt damage, the victim's
            // half of the fight. The fighter's half names nothing here: its power is the weapon and
            // the damage dealt back is the price. A fighter kept on our side reads like a bite's
            // source ([biteSourceSlot]).
            is FightEffect -> leaf.target2 to TargetPolarity.HARMFUL
            is MutualDamageEffect -> leaf.target2 to TargetPolarity.HARMFUL
            is PhaseOutEffect -> leaf.target to when {
                leaf.collectionName != null -> null
                leaf.cantPhaseIn != null || leaf.untilVisitRollAtMost != null -> TargetPolarity.HARMFUL
                leaf.target == EffectTarget.Self || leaf.target == EffectTarget.EnchantedCreature ->
                    TargetPolarity.BENEFICIAL
                else -> TargetPolarity.FLEXIBLE
            }
            is RegenerateEffect -> leaf.target to TargetPolarity.BENEFICIAL
            // "Target creature with defender can attack this turn as though it didn't have defender"
            // (Assault Formation): lifting a wall's defender only ever turns our own blocker into an attacker.
            is CanAttackDespiteDefenderThisTurnEffect -> leaf.target to TargetPolarity.BENEFICIAL
            is HealDamageEffect -> leaf.target to TargetPolarity.BENEFICIAL
            // "Target spell can't be countered" (Vexing Shusher): a shield over a spell on the stack,
            // only worth raising over our own.
            is com.wingedsheep.sdk.scripting.effects.MakeSpellUncounterableEffect -> leaf.target to TargetPolarity.BENEFICIAL
            // Increasing a source's outgoing damage benefits its controller. A global
            // multiplier has no source slot, even when the spell has another target.
            is AmplifyDamageThisTurnEffect -> {
                val sourceTarget = leaf.onlyFromSource ?: leaf.nextInstanceOf ?: return emptyList()
                if (leaf.appliesTo.recipient != Recipient.Any) return emptyList()
                if (leaf.multiplier <= 1 && AmountSign.of(leaf.bonus) != AmountSign.GAIN) return emptyList()
                sourceTarget to TargetPolarity.BENEFICIAL
            }
            is PreventDamageEffect -> leaf.target to when {
                !leaf.preventDamage -> null
                leaf.direction == PreventionDirection.ToTarget -> TargetPolarity.BENEFICIAL
                leaf.direction == PreventionDirection.FromTarget -> TargetPolarity.HARMFUL
                else -> null
            }
            is GrantKeywordEffect -> leaf.target to keywordPolarity(leaf.keyword)
            is com.wingedsheep.sdk.scripting.effects.GoadEffect -> leaf.target to TargetPolarity.HARMFUL
            // "Target creature loses flying until end of turn" (Kinscaer Harpoonist): stripping a
            // keyword is the grant's mirror — losing a gift hurts, losing defender frees it.
            is RemoveKeywordEffect -> leaf.target to keywordPolarity(leaf.keyword)?.let(::opposite)
            is GrantEvasionKeywordEffect -> leaf.target to TargetPolarity.BENEFICIAL
            is GrantCantBeBlockedByChosenColorEffect -> leaf.target to TargetPolarity.BENEFICIAL
            // "Target creature can't be blocked this turn except by artifact creatures and/or red
            // creatures" (Firefright Mage, Tatsunari): the same evasion, its blockers named by a filter.
            is GrantCantBeBlockedExceptByEffect -> leaf.target to TargetPolarity.BENEFICIAL
            is GrantProtectionFromChosenColorEffect -> leaf.target to TargetPolarity.BENEFICIAL
            is GrantProtectionFromColorlessOrChosenColorEffect -> leaf.target to TargetPolarity.BENEFICIAL
            is GrantHexproofFromChosenColorEffect -> leaf.target to TargetPolarity.BENEFICIAL
            // A marker counter with no rule of its own (fate) means what the card that places it
            // does to what bears one — see [markerCounterPolarity].
            is AddCountersEffect -> leaf.target to
                (counterPolarity(leaf.counterType) ?: markerCounterPolarity(source, leaf.counterType, definitions))
            is AdaptEffect -> leaf.target to TargetPolarity.BENEFICIAL
            // "Target creature you control explores" (Enter the Unknown): the explorer gets a +1/+1
            // counter, or its controller the revealed land in hand — either way a gift to that side.
            is ExploreEffect -> leaf.target to TargetPolarity.BENEFICIAL
            is AdaptAsThoughNoCountersEffect -> leaf.target to TargetPolarity.BENEFICIAL
            is AddDynamicCountersEffect -> leaf.target to counterPolarity(leaf.counterType)
            // "Double the number of +1/+1 counters on …" (Biogenic Upgrade, Deepglow Skate): more of
            // what it already holds, so the counter decides the side; every kind at once is open.
            is DoubleCountersEffect -> leaf.target to (leaf.counterType?.let(::counterPolarity) ?: TargetPolarity.FLEXIBLE)
            // "For each kind of counter on target permanent or player, give that permanent or player
            // another counter of that kind" (Skyship Plunderer, Powerful Broker): one more of
            // whatever it holds — a +1/+1, loyalty or energy for our side, a -1/-1, poison or time
            // counter for theirs. Which kinds are there only the board shows, as doubling every kind.
            is ProliferateEffect -> (leaf.target ?: return emptyList()) to TargetPolarity.FLEXIBLE
            // "Choose a counter on target permanent or player. Give that permanent or player another
            // counter of that kind" (Animation Module, Clockspinning): the one-kind form of the line
            // above — its controller picks the kind on resolution, so a +1/+1 or loyalty counter for
            // our side and a -1/-1, poison or time counter for theirs. "A kind it doesn't have, from
            // among …" (Crystalline Giant) reads by the listed kinds when they agree; listed kinds
            // that pull opposite ways (or that have no side) leave it open, so FLEXIBLE. The iterated kind belongs
            // to its loop ([readsPerCounterKind]).
            is AddCountersOfChosenKindEffect -> leaf.target to when (leaf.kindFrom) {
                CounterKindSource.RECIPIENT -> TargetPolarity.FLEXIBLE
                CounterKindSource.LISTED_ABSENT ->
                    leaf.kinds.map(::counterPolarity).distinct().singleOrNull() ?: TargetPolarity.FLEXIBLE
                CounterKindSource.ITERATION -> return emptyList()
            }
            is PutSameCountersEffect -> leaf.target to TargetPolarity.FLEXIBLE
            is RemoveAnyNumberOfCountersEffect -> leaf.target to TargetPolarity.FLEXIBLE
            // "Remove a -1/-1 counter from another target creature you control" (Defiant Greatmaw,
            // Hapatra's Mark): taking a counter away does to its holder the opposite of putting it on,
            // so a -1/-1 or stun counter removed is a gift and a +1/+1 or loyalty counter a blow.
            is RemoveCountersEffect -> leaf.target to (counterPolarity(leaf.counterType)?.let(::opposite) ?: return emptyList())
            is RemoveAllCountersOfTypeEffect -> leaf.target to (counterPolarity(leaf.counterType)?.let(::opposite) ?: return emptyList())
            // Turning into an Aura puts the same benefits or costs on the chosen host as casting it.
            is BecomeAuraEffect -> source?.let { attachmentPolarity(it, definitions) }
                ?.takeIf { it != TargetPolarity.UNKNOWN }
                ?.let { (leaf.attachTo ?: return emptyList()) to it } ?: return emptyList()
            // Equip, fortify, reconfigure: "attach this permanent to target creature" does to that
            // creature whatever this Equipment does to the creature it equips — the same reading an
            // Aura's enchant target gets. When that can't be read (no source card, see
            // [forRequirements], or an Equipment whose bonus is mixed) the attach names nothing, so
            // a sibling leaf can still read the slot — The Aetherspark's "+1/+1 counter on that creature".
            is AttachEquipmentEffect -> source?.let { attachmentPolarity(it, definitions) }
                ?.takeIf { it != TargetPolarity.UNKNOWN }
                ?.let { leaf.target to it } ?: return emptyList()
            // "Return this card to the battlefield transformed attached to target opponent" (Accursed
            // Witch's Infectious Curse), "… attached to target creature" (Gryff's Boon): the target
            // gets whatever the returned Aura — the back face when it returns transformed — does to
            // what it enchants, the same reading the Aura's own enchant target gets. Unread (no
            // source card, or an Aura that reads mixed) it names nothing here, and
            // [forRequirements] falls back on the side the target is confined to.
            is ReturnSelfToBattlefieldAttachedEffect -> source
                ?.let { if (leaf.transformed) it.backFace else it }
                ?.let { attachmentPolarity(it, definitions) }
                ?.takeIf { it != TargetPolarity.UNKNOWN }
                ?.let { leaf.target to it } ?: return emptyList()
            // "Attach target Equipment you control to target creature you control" (Halvar, Kemba,
            // Weapons Vendor, Beatrix's "any number of Equipment"): the creature gets whatever the
            // Equipment does to the creature it equips, and Equipment is built to be worn by its
            // controller's best creature — so the creature slot is a gift. Which Equipment to move is
            // the board's question (it may already sit on the creature that wants it most), so that
            // slot stays open for the simulation. Attaching what a theft just took, or onto what it took,
            // is the theft's follow-up (see theftFollowUps), so the stolen slot reads as the theft.
            is AttachTargetEquipmentToCreatureEffect -> return listOf(
                leaf.creatureTarget to TargetPolarity.BENEFICIAL,
                leaf.equipmentTarget to TargetPolarity.FLEXIBLE,
            )
            // "Move target Aura attached to a creature onto another creature" (Autumn-Tail, Kitsune
            // Sage), "attach target Aura to another permanent" (Enchantment Alteration): the Aura
            // carries the meaning, and it may be a gift or a curse on either side — our Pacifism moved
            // onto their better creature, their pump moved off their attacker, our own Aura rescued
            // from a doomed host. The new host is picked at resolution, so the slot stays open for
            // the simulation. The collection form ("attach all Auras enchanting target permanent …",
            // Glamer Spinners) names no target of its own: its host slot is the gather's
            // ([rehostedAttachmentSlot]).
            is AttachToChosenHostEffect ->
                return if (leaf.from != null) emptyList() else listOf(leaf.attachment to TargetPolarity.FLEXIBLE)
            // "This becomes a copy of target creature" (Vesuvan Doppelganger), "target artifact or
            // creature becomes a copy of another target artifact or creature" (True Polymorph): the
            // copy does nothing to what it copies, and the best thing to copy may sit on either side
            // of the table — as may the permanent that is best turned into it (ours into a bomb,
            // theirs into a 1/1). Both slots are open for the simulation, which sees the copied
            // characteristics on the receiving permanent. A copy source our filter keeps on our side
            // is [ownCopySlot]'s gift.
            is EachPermanentBecomesCopyOfTargetEffect -> return listOfNotNull(
                leaf.target to TargetPolarity.FLEXIBLE,
                leaf.affected?.let { it to TargetPolarity.FLEXIBLE },
            )
            // The Aura token does to its object what any Aura does to the one it enchants.
            is CreateAuraTokenEffect -> leaf.target to definitions(leaf.tokenName)
                ?.let { attachmentPolarity(it, definitions) }
                ?.takeIf { it != TargetPolarity.UNKNOWN }
            // "Target creature gains '<trigger>' until end of turn" (Sygg, Wanderwine Wisdom): the
            // granted ability is controlled by the creature's controller, so it reads exactly like
            // the same trigger granted by an Aura.
            is GrantTriggeredAbilityEffect -> leaf.target to grantedTriggerPolarity(leaf.ability)
            // "Target creature loses all creature types" (Nameless Inversion, Amoeboid Changeling): its
            // lords, its typal payoffs and the spells that name its type stop seeing it. What a
            // creature gains by losing its types is dodging a typal sweeper — rare enough that the
            // loss is the curse it reads as.
            is LoseAllCreatureTypesEffect -> leaf.target to TargetPolarity.HARMFUL
                .takeIf { it != TargetPolarity.UNKNOWN }
            // Choosing the type can enable our tribal bonus or break theirs.
            is BecomeCreatureTypeEffect -> leaf.target to TargetPolarity.FLEXIBLE
            // "Target creature becomes a Coward" / "becomes a Warrior" on a card whose own "Cowards
            // can't block Warriors" names the type: the blocker type takes the creature's blocks
            // away, the protected type makes it evade them — see [TypeEvasion]. A type change the
            // card's statics don't name stays unread: what it is for is the board's question.
            is SetCreatureSubtypesEffect -> TypeEvasion.of(source, leaf)?.let { leaf.target to it.polarity }
                ?: return emptyList()
            // "Target land becomes an Island in addition to its other types" on a card whose own
            // attack names Islands (Sealock Monster's "can't attack unless defending player controls
            // an Island", or islandwalk): the type is handed to the defending player's land to open
            // that attack, so the slot is aimed at an opponent's land — see [LandTypeAttackEnabler].
            // The mana ability the type brings them is the price. A type leased to a counter the card
            // itself cares about (Eluge's flood counters) goes where that counter is wanted. Any other
            // added basic land type (Aquitect's Will) fixes our colours or opens a landwalk on theirs:
            // either side, as [SetLandTypeEffect]. Any other added type stays unread.
            is AddSubtypeEffect -> leaf.target to when {
                LandTypeAttackEnabler.of(source, leaf) -> TargetPolarity.HARMFUL
                leaf.subtype !in Subtype.ALL_BASIC_LAND_TYPES -> return emptyList()
                else -> (leaf.duration as? Duration.WhileAffectedHasCounter)
                    ?.let { markerCounterPolarity(source, it.counterType, definitions) }
                    ?: TargetPolarity.FLEXIBLE
            }
            // "If a triggered ability of that creature triggers, it triggers an additional time"
            // (Lwaxana Troi, Charming Guest): a doubler only ever repeats its holder's controller's
            // own triggers, so it is aimed at a creature of yours.
            // "Its activated abilities can't be activated" handed to the target itself (detain's
            // second half): a lock on what it holds, aimed at the opponent's permanent.
            // "Target creature can't be the target of spells or abilities your opponents control
            // this turn" (Vines of Vastwood): a lock the caster holds, pinned to the slot it names
            // — a shield for that creature, like a one-turn hexproof.
            is GrantStaticAbilityEffect -> {
                if (leaf.ability is SuppressTargetingKeywordForGroup) return listOf(leaf.target to TargetPolarity.BENEFICIAL)
                val shielded = pinnedTargetLockSlot(leaf.ability)
                when {
                    // The grantor can keep a good result for us or discard an opponent's best roll.
                    (leaf.ability as? com.wingedsheep.sdk.scripting.RollAdditionalDice)?.nextRollChosenByGrantor == true ->
                        leaf.target to TargetPolarity.FLEXIBLE
                    leaf.ability is AdditionalSourceTriggers ||
                    leaf.ability is com.wingedsheep.sdk.scripting.CanBlockAnyNumber -> leaf.target to TargetPolarity.BENEFICIAL
                    leaf.ability is com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked ->
                        leaf.target to TargetPolarity.BENEFICIAL
                    leaf.ability is CantBeBlockedIfDefenderControls -> leaf.target to TargetPolarity.BENEFICIAL
                    // "Target creature can block any number of creatures this turn" (Valor Made Real),
                    // "… an additional creature": blocks its controller may make and need not.
                    IntentTag.EXTRA_BLOCKING in CardIntentAnalyzer.staticTags(leaf.ability) ->
                        leaf.target to TargetPolarity.BENEFICIAL
                    leaf.ability is RemoveCardType -> leaf.target to TargetPolarity.FLEXIBLE
                    shielded != null -> shielded to TargetPolarity.BENEFICIAL
                    (leaf.ability as? PreventActivatedAbilities)?.filter?.statePredicates?.contains(StatePredicate.IsSource) == true ->
                        leaf.target to TargetPolarity.HARMFUL
                    else -> return emptyList()
                }
            }
            // Only a creature with a prepare spell can become prepared, and its controller is the
            // one who may cast that spell (Hexhaven Dueling Arena); unpreparing takes it away.
            is BecomePreparedEffect -> leaf.target to TargetPolarity.BENEFICIAL
            is UnprepareEffect -> leaf.target to TargetPolarity.HARMFUL
            // "Target instant or sorcery card in your graveyard gains flashback": its owner may cast
            // it again, so the best card is the one to give it to — a recursion slot.
            is GrantFlashbackEffect -> leaf.target to TargetPolarity.BENEFICIAL
            // Harmonize and escape granted the same way (Songcrafter Mage, Desdemona).
            is com.wingedsheep.sdk.scripting.effects.GrantHarmonizeEffect -> leaf.target to TargetPolarity.BENEFICIAL
            is com.wingedsheep.sdk.scripting.effects.GrantEscapeEffect -> leaf.target to TargetPolarity.BENEFICIAL
            // "Target land gains '{T}: Add {C}{C}'": the mana is its controller's to spend. Any
            // other granted ability is activated by the holder's controller too, so it reads as
            // that ability's effect would for them (Quicksmith Spy's "{T}: Draw a card").
            is GrantActivatedAbilityEffect -> leaf.target to grantedActivatedPolarity(leaf.ability)
            // "Target player draws / gains / loses …" (Inspiration, Sign in Blood). Only a slot is
            // read here: a draw for "you" is not a target, and [grantedTriggerPolarity] reads it
            // through [controllerPolarity] instead. Sign in Blood's draw and life loss disagree
            // and combine to UNKNOWN, which is right — it is aimed at either side.
            // A draw that is *sized by* a slot's player rather than aimed at them — "draw cards equal
            // to the damage dealt to target opponent this turn" (Knollspine Dragon): the controller
            // draws, so the draw is no gift or curse to the player the amount measures. The slot is
            // read, not acted on, so both sides stay open and the simulation weighs the candidates.
            // "Any number of target players each draw twenty cards" (Jace, Memory Adept's −7): a draw
            // big enough to empty a library is a mill-out on an opponent as much as card advantage
            // for whoever can survive it, so the slot reads either way and the simulation weighs
            // each player's library. A loop over the targets names each one as
            // `PlayerRef(ContextPlayer(i))`, the player spelling of `ContextTarget(i)`.
            is DrawCardsEffect -> when (val slot = leaf.target.asPlayerSlot()) {
                null -> ((leaf.count as? DynamicAmount.TurnTracking)?.player as? Player.ContextPlayer)
                    ?.let { EffectTarget.ContextTarget(it.index) to TargetPolarity.FLEXIBLE }
                    ?: return emptyList()
                else -> {
                    val decks = ((leaf.count as? DynamicAmount.Fixed)?.amount ?: 0) >= DECKING_DRAW
                    slot to if (decks) TargetPolarity.FLEXIBLE else TargetPolarity.BENEFICIAL
                }
            }
            // "Until end of turn, if target player would draw a card, instead that player skips that
            // draw and you draw a card" (Plagiarize): a draw replacement aimed at a player takes their
            // draws away — whatever happens instead is the caster's — so it is a curse on the slot.
            is ReplaceNextDrawWithEffect -> leaf.player.asPlayerSlot()?.let { it to TargetPolarity.HARMFUL } ?: return emptyList()
            // "Any number of target players each gain 6 life" (Hunters' Feast) names each target as
            // `PlayerRef(ContextPlayer(i))` inside its loop: the same gift (or curse) as a slot.
            is GainLifeEffect -> leaf.target.asPlayerSlot()?.let { it to TargetPolarity.BENEFICIAL } ?: return emptyList()
            is LoseLifeEffect -> leaf.target.asPlayerSlot()?.let { it to TargetPolarity.HARMFUL } ?: return emptyList()
            // "Target player takes an extra turn after this one" (Time Warp, Walk the Aeons): a whole
            // extra turn is the biggest gift a slot can get, so it goes to the caster's side.
            is TakeExtraTurnEffect -> leaf.target.asPlayerSlot()?.let { it to TargetPolarity.BENEFICIAL } ?: return emptyList()
            // "Target player loses the game" (Door to Nothingness): only ever aimed at an opponent.
            is LoseGameEffect -> if (leaf.target.isSlot()) leaf.target to TargetPolarity.HARMFUL else return emptyList()
            // "Target player can't cast spells this turn" (Orim's Chant, Xanathar): a ban is only ever
            // worth putting on someone else.
            is CantCastSpellsEffect -> if (leaf.target.isSlot()) leaf.target to TargetPolarity.HARMFUL else return emptyList()
            // "Target player can't play lands this turn" (Turf Wound, Moonhold): a land drop denied.
            is com.wingedsheep.sdk.scripting.effects.PreventLandPlaysThisTurnEffect ->
                if (leaf.target.isSlot()) leaf.target to TargetPolarity.HARMFUL else return emptyList()
            // "Enchanted creature's controller sacrifices it" (Parasitic Implant), "target permanent's
            // controller sacrifices it" (Reweave): removal its controller carries out. Sacrificed by
            // *us* — Thirsting Axe's host, a stolen creature — it is a price or a drawback, not this.
            is SacrificeTargetEffect ->
                if (leaf.sacrificedByItsController && (leaf.target.isSlot() || leaf.target in HOST_TARGETS)) {
                    leaf.target to TargetPolarity.HARMFUL
                } else return emptyList()
            // "Target player sacrifices a creature" (Diabolic Edict, Liliana of the Veil's −2): an
            // edict costs the player it names a permanent, whichever one they pick.
            is ForceSacrificeEffect -> if (leaf.target.isSlot()) leaf.target to TargetPolarity.HARMFUL else return emptyList()
            // "Exchange life totals with target player" (Psychic Transfer, Mister Negative): swapping
            // with yourself does nothing, so the slot is the opponent the controller trades with.
            // "Two target players exchange life totals" only pays its controller off when they are
            // one of the two, so the player side is theirs and the other side an opponent's. When
            // both sides are picks of one count-2 requirement (Axis of Mortality's `t0[0]`/`t0[1]`)
            // they share a slot, and it reads as the player side: the controller picks itself first.
            is ExchangeLifeTotalsEffect -> return when {
                leaf.player.isSlot() && leaf.target.isSlot() ->
                    if (sameRequirement(leaf.player, leaf.target)) listOf(leaf.player to TargetPolarity.BENEFICIAL)
                    else listOf(leaf.player to TargetPolarity.BENEFICIAL, leaf.target to TargetPolarity.HARMFUL)
                leaf.player.isSlot() -> listOf(leaf.player to TargetPolarity.BENEFICIAL)
                leaf.target.isSlot() -> listOf(leaf.target to TargetPolarity.HARMFUL)
                else -> emptyList()
            }
            // "Exchange target opponent's life total with this creature's toughness" (Tree of
            // Perdition): the swap is only worth aiming at a player whose total it drops, so the
            // life side is the opponent's. The creature whose stat is traded stays the board's call.
            is ExchangeLifeAndStatEffect -> return buildList {
                if (leaf.player.isSlot()) add(leaf.player to TargetPolarity.HARMFUL)
                if (leaf.target.isSlot()) add(leaf.target to TargetPolarity.FLEXIBLE)
            }
            // "Target player's life total becomes 1" (Vraska, Relic Seeker's −10):
            // a total set low is a loss for whoever holds it, and set high (20 or more) a gain. A
            // total in between, or one that depends on the board, could go either way for either
            // player, so the slot stays open and the simulation prices the new total.
            is SetLifeTotalEffect -> if (leaf.target.isSlot()) leaf.target to when (val amount = leaf.amount) {
                is DynamicAmount.Fixed -> when {
                    amount.amount <= 10 -> TargetPolarity.HARMFUL
                    amount.amount >= 20 -> TargetPolarity.BENEFICIAL
                    else -> TargetPolarity.FLEXIBLE
                }
                else -> TargetPolarity.FLEXIBLE
            } else return emptyList()
            // "Look at target player's hand" reveals what it holds — information only worth having
            // about someone else. Beside a "that player draws" (Vendilion Clique, Oildeep Gearhulk)
            // the two disagree and the slot stays two-sided, as Sign in Blood's does.
            is LookAtTargetHandEffect -> if (leaf.target.isSlot()) leaf.target to TargetPolarity.HARMFUL else return emptyList()
            // "Target opponent reveals their hand" (Null Summoner, Solve for Disappointment): the
            // same information, shown to everyone — worth having only about someone else.
            is RevealHandEffect -> if (leaf.target.isSlot()) leaf.target to TargetPolarity.HARMFUL else return emptyList()
            // "Target player creates two Treasure tokens" (Ashling's Command): a Treasure, Food,
            // Clue or Gold is the controller's to use, and the board evaluator does not price one —
            // so without this the slot is a coin toss between giving it to us or to them.
            is CreatePredefinedTokenEffect -> leaf.controller?.takeIf { it.isSlot() }
                ?.let { it to TargetPolarity.BENEFICIAL } ?: return emptyList()
            else -> return emptyList()
        }
        val (target, reading) = polarity
        // An effect we recognise but cannot call either way still *names* the slot, and says so:
        // a slot touched by a bounce and a pump is not a pump slot.
        return listOf(target to (reading ?: TargetPolarity.UNKNOWN))
    }

    /**
     * The slots a fixed base-P/T change larger than [baseStatsPolarity]'s curse line names. Such a
     * base grows a small creature and shrinks a big one (Square Up's 4/4, Perfected Theory's 4/5),
     * so on its own the slot reads [TargetPolarity.FLEXIBLE] and the simulation compares the
     * sides. Beside an effect that reads the slot one way (Taranika's indestructible) that effect
     * decides, which is why [classify] leaves the leaf unattributed and this is applied last.
     */
    private fun largeBaseSlots(leaves: List<Effect>, requirements: List<TargetRequirement>): Set<Int> =
        leaves.filterIsInstance<SetBaseStatsEffect>()
            .filter { leaf ->
                val set = listOfNotNull(leaf.power, leaf.toughness)
                set.isNotEmpty() && set.all { it is DynamicAmount.Fixed } && baseStatsPolarity(leaf.power, leaf.toughness) == null
            }
            .mapNotNullTo(HashSet()) { slotOf(it.target, requirements) }

    /**
     * Whether [source] cashes in its own controller's permanents of one of [colours] — a lord over
     * them, a cost that taps one ([CardAsks]: the filters a payoff asks its deck for).
     */
    private fun rewardsColour(source: CardDefinition?, colours: Set<String>): Boolean =
        source != null && CardAsks.of(source).any { ask ->
            ask.filter.cardPredicates.any { it is CardPredicate.HasColor && it.color.name in colours }
        }

    /**
     * The slots a body-sized "becomes an N/N creature" names (Embodiment of Fury's landfall
     * animate). Animating a land or noncreature artifact hands its controller an attacker or
     * blocker for the duration, so on its own that slot is a gift ([animatesNoncreature]); on a
     * slot that can already hold a creature (Suit Up) it is a base-P/T set
     * like [largeBaseSlots], growing a small creature and shrinking a big one, so it reads either
     * way. Beside an effect that reads the slot one way, that effect decides, which is why
     * [classify] leaves the leaf unattributed and this is applied last.
     */
    /** Whether [requirement] only reaches permanents that aren't creatures yet: "target land", "target noncreature artifact". */
    private fun animatesNoncreature(requirement: TargetRequirement): Boolean {
        val filter = (((requirement as? TargetOther)?.baseRequirement ?: requirement) as? TargetObject)?.filter
            ?: return false
        return filter.alternatives.isEmpty() && excludesCreatures(filter.baseFilter)
    }

    /** Whether [filter] asks for lands or noncreature permanents rather than creatures. */
    private fun excludesCreatures(filter: GameObjectFilter): Boolean {
        if (filter.anyOf.isNotEmpty()) return false
        val predicates = filter.cardPredicates
        return CardPredicate.IsCreature !in predicates &&
            (CardPredicate.IsNoncreature in predicates || CardPredicate.IsLand in predicates)
    }

    private fun animateSlots(leaves: List<Effect>, requirements: List<TargetRequirement>): Set<Int> =
        leaves.filterIsInstance<BecomeCreatureEffect>()
            .filter { baseStatsPolarity(it.power, it.toughness) == null }
            .mapNotNullTo(HashSet()) { slotOf(it.target, requirements) }

    /**
     * A base-P/T change by what it is set to: a 1/1 or smaller shrinks nearly anything it lands on
     * — the same line [staticPolarity] draws for the Cursed Role's static. A larger fixed base is a
     * gift or a curse depending on the creature ([largeBaseSlots]), and a dynamic one depends on the
     * board, so neither has a side here. A side left null is unchanged.
     */
    private fun baseStatsPolarity(power: DynamicAmount?, toughness: DynamicAmount?): TargetPolarity? {
        val set = listOfNotNull(power, toughness)
        if (set.isEmpty()) return null
        val small = set.all { (it as? DynamicAmount.Fixed)?.amount?.let { amount -> amount <= 1 } == true }
        // A base with no power left and little toughness (Sorceress Queen's and Rowan's 0/2) takes
        // away everything the creature does in combat but block a 2/2 — the same curse.
        val toothless = (power as? DynamicAmount.Fixed)?.amount == 0 &&
            (toughness as? DynamicAmount.Fixed)?.amount?.let { it <= 2 } == true
        return if (small || toothless) TargetPolarity.HARMFUL else null
    }

    private fun statsPolarity(power: DynamicAmount, toughness: DynamicAmount): TargetPolarity? {
        // A dynamic "+X/+X" reads like a fixed one when X cannot go negative — see [AmountSign].
        return when (statsSign(power, toughness)) {
            AmountSign.GAIN -> TargetPolarity.BENEFICIAL
            AmountSign.LOSS -> TargetPolarity.HARMFUL
            // +N/-N and friends: depends on the board.
            AmountSign.ZERO, AmountSign.UNKNOWN -> null
        }
    }

    /**
     * A one-shot "+X/-X" whose toughness loss is a count that grows with the board — "where X is the
     * number of artifacts you control" (Tezzeret the Schemer), "sacrifice X Squirrels" (Chatterfang)
     * — is removal: X is sized to kill, and whatever the power side adds dies with the creature. A
     * fixed trade — "+3/-3 until end of turn" (Spatial Contortion), "+2/-1" — kills a small creature
     * of theirs as often as it turns a sturdy one of ours into a bigger attacker, so like the lasting
     * form ([lastingTradePolarity]) it reads [TargetPolarity.FLEXIBLE] and the simulation compares
     * the candidates.
     */
    private fun oneShotStatsPolarity(power: DynamicAmount, toughness: DynamicAmount): TargetPolarity? =
        statsPolarity(power, toughness)
            ?: TargetPolarity.FLEXIBLE.takeIf {
                toughness == DynamicAmount.XValue && power == DynamicAmount.Multiply(toughness, -1)
            }
            ?: TargetPolarity.HARMFUL.takeIf { toughness !is DynamicAmount.Fixed && AmountSign.of(toughness) == AmountSign.LOSS }
            ?: if (power is DynamicAmount.Fixed && toughness is DynamicAmount.Fixed) {
                lastingTradePolarity(power.amount, toughness.amount)
            } else null

    /**
     * A lasting "+N/-M" or "-N/+M" on the host (Boon of Emrakul's "+3/-3", Maggot Therapy's "+2/-2",
     * Twisted Experiment's "+3/-1") trades one stat for the other for as long as it stays attached:
     * it kills a small creature of theirs and turns a sturdy one of ours into a bigger attacker.
     * Which side it belongs on is the board's call, so it reads [TargetPolarity.FLEXIBLE] and the
     * simulation compares the candidates. Null unless the two signs really differ.
     */
    private fun lastingTradePolarity(power: Int, toughness: Int): TargetPolarity? =
        TargetPolarity.FLEXIBLE.takeIf { (power > 0 && toughness < 0) || (power < 0 && toughness > 0) }

    /** The side a counter's removal favours: the other one than its placement's. */
    private fun opposite(polarity: TargetPolarity): TargetPolarity? = when (polarity) {
        TargetPolarity.BENEFICIAL -> TargetPolarity.HARMFUL
        TargetPolarity.HARMFUL -> TargetPolarity.BENEFICIAL
        // A two-sided counter ([TWO_SIDED_COUNTERS]) is two-sided coming off too.
        TargetPolarity.FLEXIBLE -> TargetPolarity.FLEXIBLE
        else -> null
    }

    /**
     * A counter kind's polarity for the permanent or player it lands on. Stat counters read by their
     * sign, a shield or keyword counter is a gift, and a stun, finality, poison or rad counter is a curse.
     * A time counter is either ([TWO_SIDED_COUNTERS]), so it reads [TargetPolarity.FLEXIBLE]. Every
     * other kind — the bespoke ones — means whatever its card makes of it, and stays unread.
     */
    fun counterPolarity(type: CounterType): TargetPolarity? {
        type.ptDelta?.let { (power, toughness) ->
            return when {
                power >= 0 && toughness >= 0 -> TargetPolarity.BENEFICIAL
                power <= 0 && toughness <= 0 -> TargetPolarity.HARMFUL
                else -> null
            }
        }
        return when (type) {
            in BENEFICIAL_COUNTERS -> TargetPolarity.BENEFICIAL
            in HARMFUL_COUNTERS -> TargetPolarity.HARMFUL
            in TWO_SIDED_COUNTERS -> TargetPolarity.FLEXIBLE
            else -> null
        }
    }

    /**
     * A counter kind [counterPolarity] leaves unread, put by [source] — what the card's own other
     * abilities do to a target that must bear one. Triad of Fates' fate counter is the price of
     * its "exile target creature that has a fate counter on it": marking a creature is the
     * targeting half of that removal, so it goes on theirs. A blink beside the removal (its
     * other fate ability) is a choice either side can use and doesn't overturn it; a card whose
     * keyed abilities only help or only disagree reads that way. Null when no ability of
     * [source] keys a target on the counter and no static of it does either
     * ([counterCarrierPolarity]), nor does a trigger of it remove the permanents bearing one (Haphazard
     * Bombardment's aim counter). The keyed abilities are read without [source], so
     * a marker reading never recurses into another.
     */
    internal fun markerCounterPolarity(source: CardDefinition?, type: CounterType, definitions: CardLookup): TargetPolarity? {
        if (source == null) return null
        if (CardIntentAnalyzer.rewardsMarkedDeath(source, type)) return TargetPolarity.FLEXIBLE
        val readings = source.script.activatedAbilities.flatMap { ability ->
            val reqs = ability.targetRequirements
            val keyed = reqs.indices.filter { slot ->
                objectFilter(reqs[slot])?.baseFilter?.statePredicates
                    ?.any { it is StatePredicate.HasCounter && it.counterType == type } == true
            }
            if (keyed.isEmpty()) return@flatMap emptyList()
            val slots = forRequirements(ability.effect, reqs, definitions)
            keyed.mapNotNull { slots.getOrNull(it) }
        }.filter { it != TargetPolarity.UNKNOWN }.toSet()
        return when {
            readings.isEmpty() -> counterCarrierPolarity(source, type) ?: TargetPolarity.HARMFUL.takeIf {
                source.script.triggeredAbilities.any { CardIntentAnalyzer.removesGatheredBearers(it.effect, type) } ||
                    source.script.activatedAbilities.any { CardIntentAnalyzer.removesGatheredBearers(it.effect, type) }
            }
            TargetPolarity.HARMFUL in readings && TargetPolarity.BENEFICIAL !in readings -> TargetPolarity.HARMFUL
            readings.size == 1 -> readings.single()
            else -> TargetPolarity.FLEXIBLE
        }
    }

    /**
     * What [source]'s static abilities do to a permanent that carries a [type] counter. "Each creature
     * with a gold counter on it … has defender" (Aurification) locks it down; a discount "for each land
     * you control with a flood counter on it" (Eluge) wants the counter on our own side. "-1/-1 for
     * each slime counter on them" (Toxrill) makes the marker the -1/-1 counter it stands for.
     */
    internal fun counterCarrierPolarity(source: CardDefinition, type: CounterType): TargetPolarity? {
        fun reading(static: StaticAbility): List<TargetPolarity> = when (static) {
            is CompositeStaticAbility -> static.abilities.flatMap(::reading)
            is ConditionalStaticAbility -> reading(static.ability)
            is GrantKeyword -> listOfNotNull(
                keywordPolarity(static.keyword).takeIf {
                    static.filter.baseFilter.statePredicates.any { p -> p is StatePredicate.HasCounter && p.counterType == type }
                }
            )
            is ModifySpellCost -> {
                val counted = when (val modification = static.modification) {
                    is CostModification.ReduceGenericBy -> modification.source
                    is CostModification.ReduceColoredPerUnit -> modification.countSource
                    else -> null
                }
                listOfNotNull(TargetPolarity.BENEFICIAL.takeIf {
                    counted is CostReductionSource.PermanentsWithCounterYouControl && counted.counterType == type
                })
            }
            // "Permanents with ice counters on them are snow" (Rimefeather Owl): being snow neither helps
            // nor hurts the bearer, so either side's permanent can carry it.
            is com.wingedsheep.sdk.scripting.GrantSupertype -> listOfNotNull(
                TargetPolarity.FLEXIBLE.takeIf {
                    static.supertype.equals("SNOW", ignoreCase = true) && static.filter.baseFilter.statePredicates.any { p -> p is StatePredicate.HasCounter && p.counterType == type }
                }
            )
            is GrantDynamicStats -> listOfNotNull(
                when (carrierStatsSign(static, type)) {
                    AmountSign.GAIN -> TargetPolarity.BENEFICIAL
                    AmountSign.LOSS -> TargetPolarity.HARMFUL
                    else -> null
                }
            )
            else -> emptyList()
        }
        return source.script.staticAbilities.flatMap(::reading).toSet().singleOrNull()
    }

    /** Whether a static of [source] shrinks each permanent by the [type] counters on it (Toxrill's slime). */
    internal fun counterShrinksCarrier(source: CardDefinition, type: CounterType): Boolean =
        source.script.staticAbilities.any { it is GrantDynamicStats && carrierStatsSign(it, type) == AmountSign.LOSS }

    /** Whether a static of [source] grows each permanent by the [type] counters on it (Thelon of Havenwood's spores). */
    internal fun counterGrowsCarrier(source: CardDefinition, type: CounterType): Boolean =
        source.script.staticAbilities.any { it is GrantDynamicStats && carrierStatsSign(it, type) == AmountSign.GAIN }

    /** The sign of a bonus [static] sizes by the [type] counters on the creature it lands on; null when it counts something else. */
    private fun carrierStatsSign(static: GrantDynamicStats, type: CounterType): AmountSign? {
        fun countsCarrier(amount: DynamicAmount): Boolean = when (amount) {
            is DynamicAmount.Multiply -> countsCarrier(amount.amount)
            is DynamicAmount.EntityProperty ->
                amount.entity == EffectTarget.AffectedEntity && amount.numericProperty == EntityNumericProperty.CounterCount(type)
            else -> false
        }
        if (!countsCarrier(static.powerBonus) && !countsCarrier(static.toughnessBonus)) return null
        return statsSign(static.powerBonus, static.toughnessBonus)
    }

    /**
     * The (counter, target) pairs in [effect] whose counter only times another effect on the same
     * target ("… for as long as it has a flood counter on it", [Duration.WhileAffectedHasCounter]).
     */
    internal fun counterLeases(effect: Effect): Set<Pair<CounterType, EffectTarget>> =
        targetLeaves(effect).mapNotNullTo(HashSet()) { leaf ->
            // A marker that sets the price of a granted upkeep tax (Musician) takes its
            // meaning from that tax just as a duration marker takes it from the grant.
            if (leaf is GrantTriggeredAbilityEffect) {
                val gate = (leaf.ability.effect as? GatedEffect)?.gate as? Gate.MayPay
                val amount = (gate?.cost as? PayDynamicManaCostEffect)?.amount as? DynamicAmount.EntityProperty
                val counter = (amount?.numericProperty as? EntityNumericProperty.CounterCount)?.counterType
                if (counter != null && amount.entity == EffectTarget.Self) return@mapNotNullTo counter to leaf.target
            }
            val (duration, leased) = when (leaf) {
                is BecomeCreatureEffect -> leaf.duration to leaf.target
                is SetBaseStatsEffect -> leaf.duration to leaf.target
                is GrantKeywordEffect -> leaf.duration to leaf.target
                is GrantTriggeredAbilityEffect -> leaf.duration to leaf.target
                is SetLandTypeEffect -> leaf.duration to leaf.target
                is AddSubtypeEffect -> leaf.duration to leaf.target
                else -> return@mapNotNullTo null
            }
            (duration as? Duration.WhileAffectedHasCounter)?.let { it.counterType to leased }
        }

    /**
     * Counter kinds whose worth turns on what holds them, so neither side can be read off the kind.
     * A time counter on a suspended card or an impending permanent is a turn of delay — one more on
     * the opponent's is a blow, one fewer on ours a gift — but on a vanishing permanent it is a turn
     * of life, the other way round. Adding or removing them on a target (Timebender's two modes)
     * reads [TargetPolarity.FLEXIBLE]: both sides stay eligible and the simulation picks, where the
     * [com.wingedsheep.ai.engine.evaluation.SuspendedCards] term prices a suspended card's pile in
     * exactly that direction.
     */
    // A magnet can pull an opposing blocker into combat or force our creatures to attack together.
    private val TWO_SIDED_COUNTERS = setOf(CounterType.TIME, CounterType.MAGNET)

    /** The flags that keep a tapped host tapped through its controller's untap step — see [attachmentReadings]. */
    private val UNTAP_LOCK_FLAGS = setOf(AbilityFlag.DOESNT_UNTAP.name, AbilityFlag.CANT_BECOME_UNTAPPED.name)

    private val BENEFICIAL_COUNTERS = setOf(
        // Loyalty is what a planeswalker spends and what damage takes away: more is always better
        // for its controller (Teyo's "put a loyalty counter on it if it's a planeswalker").
        CounterType.SHIELD, CounterType.LOYALTY,
        // A charge counter is fuel its permanent's own abilities spend (Surge Node's "put a charge
        // counter on target artifact" topping up a Trigon): more is better for its controller.
        CounterType.CHARGE,
        CounterType.FLYING, CounterType.FIRST_STRIKE, CounterType.DOUBLE_STRIKE, CounterType.VIGILANCE,
        CounterType.LIFELINK, CounterType.INDESTRUCTIBLE, CounterType.DEATHTOUCH, CounterType.TRAMPLE,
        CounterType.HEXPROOF, CounterType.REACH, CounterType.HASTE, CounterType.MENACE, CounterType.SHADOW,
    )

    private val HARMFUL_COUNTERS = setOf(
        // Petrification marks a creature Xathrid Gorgon has locked down (defender, no activations):
        // the counter itself does nothing, but it is only ever placed as part of that lock.
        CounterType.STUN, CounterType.FINALITY, CounterType.PETRIFICATION,
        // A bribery counter is Gwafa Hazid's lock: "creatures with bribery counters on them can't
        // attack or block". The draw handed to its controller is the price, not the payoff.
        CounterType.BRIBERY,
        // Only ever put on a player, as a clock: "target opponent gets a poison counter".
        CounterType.POISON,
        // Rad counters mill their player and cost them life each turn (CR 729.1).
        CounterType.RAD,
        // A blaze counter put on another permanent marks it to burn its controller each upkeep
        // (Obsidian Fireheart's lands). Five-Alarm Fire's blaze counters go on itself as fuel, but a
        // counter on its own source never reaches a target slot, so the harmful reading only aims slots.
        CounterType.BLAZE,
    ) + CardIntentAnalyzer.MARKED_FOR_REMOVAL_COUNTERS

    /**
     * A keyword or ability flag's polarity. Evasion, combat and protective keywords are good for
     * their holder; "doesn't untap", "can't become untapped" and DEFENDER are the Aura-lock shapes
     * and are bad. Anything else — flash, a casting keyword, an unrecognised flag — is unread.
     */
    internal fun keywordPolarity(name: String): TargetPolarity? {
        // "Gains protection from red" (Crimson Acolyte) is granted as `PROTECTION_FROM_RED`, the
        // scoped form of [Keyword.PROTECTION] — the same gift.
        if (name.uppercase().startsWith("PROTECTION_FROM_")) return TargetPolarity.BENEFICIAL
        // "Gains toxic 1" (Skrelv, Defector Mite) is granted as `TOXIC_<n>`, the counted form of
        // [Keyword.TOXIC]: its combat damage also poisons — good for the attacker holding it.
        if (name.uppercase().startsWith("TOXIC_")) return TargetPolarity.BENEFICIAL
        CardIntentAnalyzer.grantedKeyword(name)?.let { keyword ->
            return when (keyword) {
                Keyword.PHASING -> TargetPolarity.FLEXIBLE
                in BENEFICIAL_KEYWORDS -> TargetPolarity.BENEFICIAL
                Keyword.DEFENDER, Keyword.CUMULATIVE_UPKEEP -> TargetPolarity.HARMFUL
                else -> null
            }
        }
        return when (runCatching { AbilityFlag.valueOf(name.uppercase()) }.getOrNull()) {
            AbilityFlag.CANT_PHASE_OUT -> TargetPolarity.FLEXIBLE
            AbilityFlag.CANT_BE_BLOCKED -> TargetPolarity.BENEFICIAL
            // "Assigns combat damage equal to its toughness rather than its power" (Plagon, Bill the
            // Pony): granted to our own high-toughness creatures to turn them into attackers.
            AbilityFlag.ASSIGNS_COMBAT_DAMAGE_AS_TOUGHNESS -> TargetPolarity.BENEFICIAL
            AbilityFlag.DOESNT_UNTAP, AbilityFlag.CANT_BECOME_UNTAPPED,
            AbilityFlag.CANT_TAP_EXCEPT_TO_ATTACK, AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE -> TargetPolarity.HARMFUL
            else -> null
        }
    }

    /**
     * What an Aura or Equipment does to the permanent it is attached to: its [Scope.AttachedTo]
     * statics plus every triggered or activated effect aimed at its host ([HOST_TARGETS] —
     * "enchanted creature", "equipped creature"), combined like any other slot. An activated one
     * counts because the attachment's controller is who can activate it.
     */
    private fun attachmentPolarity(card: CardDefinition, definitions: CardLookup): TargetPolarity {
        val reading = hostReading(card, definitions)
        if (reading == TargetPolarity.UNKNOWN && card.script.auraTarget != null) {
            linkedAuraPolarity(card)?.let { return it }
        }
        // "Enchant creature an opponent controls" (Dead Man's Chest):
        // only an opponent's permanent can wear it, so whatever it does pays its controller off
        // from the opponent's side of the table. With nothing on the host to read (Dead Man's
        // Chest's whole card is a dies trigger for its controller) the enchant slot is aimed at an
        // opponent's creature, the removal ranking's side.
        val aura = card.script.auraTarget
        // Only when nothing at all reads the host — an UNKNOWN from an unread host effect
        // stays a gap rather than hiding behind the enchant restriction.
        if (reading == TargetPolarity.UNKNOWN && aura != null && isOpponentSide(aura) &&
            attachmentReadings(card, definitions, hostIs = null).isEmpty()
        ) return TargetPolarity.HARMFUL
        // The mirror, "Enchant creature you control" (Journey to Eternity, whose whole card is a
        // dies trigger that brings the creature back): only our own creature can wear it, so the
        // slot is a gift on our side — the best creature is the one to name.
        if (reading == TargetPolarity.UNKNOWN && aura != null && isOwnSide(aura) &&
            attachmentReadings(card, definitions, hostIs = null).isEmpty()
        ) return TargetPolarity.BENEFICIAL
        return reading
    }

    /** An attachment can use its host as the source of a trigger or a library instead of
     * addressing it as the target of the payoff. */
    private fun linkedAuraPolarity(card: CardDefinition): TargetPolarity? {
        // Goad beside a gift can arm an opponent against someone else or boost our own attacker.
        if (card.script.staticAbilities.any { it is Goaded && reachesHost(it.filter) }) {
            return TargetPolarity.FLEXIBLE
        }
        for (ability in card.script.triggeredAbilities) {
            val leaves = EffectWalker.payoffLeaves(ability.effect)
            val trigger = ability.trigger
            val combatant = when (trigger) {
                is EventPattern.BlockEvent -> trigger.filter
                is EventPattern.BecomesBlockedEvent -> trigger.filter
                else -> null
            }
            if (combatant != null && StatePredicate.IsAttachedToBySource in combatant.statePredicates &&
                leaves.any { it is AddCountersEffect && it.target == EffectTarget.TriggeringEntity &&
                    it.counterType == CounterType.PLUS_ONE_PLUS_ONE }
            ) return TargetPolarity.BENEFICIAL
            if (ability.binding == TriggerBinding.ATTACHED) {
                // The attacker is ours. Its combat takes the opposing creature or taps their lands.
                if (trigger is EventPattern.DealsDamageEvent && trigger.recipient == Recipient.AnyCreature &&
                    leaves.any { it is GainControlEffect && it.target == EffectTarget.TriggeringEntity }
                ) return TargetPolarity.BENEFICIAL
                if (trigger is EventPattern.BecomesBlockedEvent && leaves.filterIsInstance<ForEachEffect>().any { loop ->
                        val group = loop.space as? IterationSpace.Group
                        group?.filter?.baseFilter?.controllerPredicate ==
                            ControllerPredicate.ControlledByReferencedPlayer(EffectTarget.PlayerRef(Player.DefendingPlayer)) &&
                            EffectWalker.payoffLeaves(loop.body).any { it is TapUntapEffect && it.tap && it.target == EffectTarget.IterationEntity }
                    }
                ) return TargetPolarity.BENEFICIAL
            }
            when (val event = ability.trigger) {
                is EventPattern.ZoneChangeEvent -> if (GroupFilter(event.filter).reachesEnchantedPlayer() &&
                    leaves.any { it is CreateTokenEffect && it.controller == null }
                ) {
                    // Enchant whoever is likely to supply the most events. Exiling their
                    // dying creatures as well makes an opponent the natural host.
                    return if (leaves.any { it is MoveToZoneEffect && it.target == EffectTarget.TriggeringEntity &&
                            it.destination == Zone.EXILE }) TargetPolarity.HARMFUL else TargetPolarity.FLEXIBLE
                }
                is EventPattern.SpellCastEvent -> if (event.player == Player.EnchantedPlayer &&
                    leaves.any { it is DealDamageEffect && it.target == EffectTarget.PlayerRef(Player.TriggeringPlayer) }
                ) return TargetPolarity.HARMFUL
                is EventPattern.StepEvent -> if (event.player == Player.EnchantedPlayer &&
                    leaves.any { it is GatherUntilMatchEffect && it.player == Player.ActivePlayer &&
                        libraryTopPolarity(setOf(it.storeMatch), ability.effect) == TargetPolarity.HARMFUL }
                ) return TargetPolarity.HARMFUL
                is EventPattern.AttackEvent -> if (ability.binding == TriggerBinding.ATTACHED &&
                    leaves.any { it is GatherUntilMatchEffect && it.player == Player.You &&
                        libraryTopPolarity(setOf(it.storeMatch), ability.effect) == TargetPolarity.HARMFUL }
                ) return TargetPolarity.BENEFICIAL
                else -> Unit
            }
        }
        return null
    }

    private fun hostReading(card: CardDefinition, definitions: CardLookup): TargetPolarity {
        if (hostTrait(card) == null) {
            val readings = attachmentReadings(card, definitions, hostIs = null)
            // "When this Aura enters, it deals 1 damage to enchanted creature. Enchanted creature
            // gets +3/+0 and has trample" (Tilonalli's Crown): the lasting gift is the point on a
            // creature that survives the damage, and the damage is the point on one that doesn't —
            // their X/1 dies with the Crown on it. Both sides are understood, so the slot is
            // FLEXIBLE and the simulation, which sees who survives, picks the host. A -1/-1 counter
            // its own ability puts there ("enchanted creature has infect" and "at the beginning of
            // your upkeep, put a -1/-1 counter on enchanted creature", Glistening Oil) wears the
            // host down as the damage does. Any other harm (a static -N/-N, a "can't block") still
            // makes the gift a contradiction and stays unread.
            if (readings.toSet() == setOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL) && hostHarmIsOnlyWear(card, definitions)) {
                return TargetPolarity.FLEXIBLE
            }
            // Opposite stat adjustments with mutually exclusive conditions (Tahngarth's Rage)
            // reward one use of the host and punish the other. Either side may be worth targeting.
            val pair = card.script.staticAbilities.filterIsInstance<ConditionalStaticAbility>()
            if (pair.size == 2 && pair.all { it.ability is ModifyStats } &&
                ((pair[0].condition as? NotCondition)?.condition == pair[1].condition ||
                    (pair[1].condition as? NotCondition)?.condition == pair[0].condition) &&
                readings.size == 2 && readings.toSet() == setOf(TargetPolarity.HARMFUL, TargetPolarity.BENEFICIAL)
            ) return TargetPolarity.FLEXIBLE
            return combine(readings)
        }
        // Read once per kind of host; a world where nothing applies takes the other's reading.
        val (whenIs, otherwise) = hostWorlds(card, definitions)
        return when {
            whenIs == null || otherwise == null -> whenIs ?: otherwise ?: TargetPolarity.UNKNOWN
            whenIs == otherwise -> whenIs
            TargetPolarity.UNKNOWN in listOf(whenIs, otherwise) -> TargetPolarity.UNKNOWN
            else -> TargetPolarity.FLEXIBLE
        }
    }

    /**
     * [card]'s attachment reading for a host with its [hostTrait], and for any other host — null
     * for a world in which none of its abilities applies.
     */
    private fun hostWorlds(card: CardDefinition, definitions: CardLookup): Pair<TargetPolarity?, TargetPolarity?> {
        fun world(hostIs: Boolean) =
            attachmentReadings(card, definitions, hostIs).takeIf { it.isNotEmpty() }?.let(::combine)
        return world(hostIs = true) to world(hostIs = false)
    }

    /**
     * The one host trait every conditional static of [card] turns on — "as long as enchanted
     * creature is a Pirate" (its creature type), "as long as it's an enchantment" (Nyx Infusion's
     * card type, an `EntityMatches` on the enchanted permanent), "as long as it's white" (Serra's Boon), or their "otherwise" — or null when
     * it has none, or any conditional static reads something else.
     */
    private fun conditionalHostTrait(card: CardDefinition): HostTrait? {
        val conditional = card.script.staticAbilities.filterIsInstance<ConditionalStaticAbility>()
        if (conditional.isEmpty()) return null
        val traits = conditional.map { hostTraitOf(it.condition) ?: return null }
        return traits.distinct().singleOrNull()
    }

    /**
     * What [card]'s abilities turn on about the host: the trait its conditional statics name ([conditionalHostTrait]), or the one
     * card type every host-type gate of its statics and replacements names ([hostTypeGate]) — Armament
     * of Nyx's double strike "as long as it's an enchantment" and its prevention "otherwise". Null when
     * neither, or when its gates name more than one card type.
     */
    private fun hostTrait(card: CardDefinition): HostTrait? {
        conditionalHostTrait(card)?.let { return it }
        if (card.script.staticAbilities.any { it is ConditionalStaticAbility }) return null
        val gates = card.script.staticAbilities.mapNotNull { hostTypeGate(it) } +
            card.script.replacementEffects.mapNotNull { hostTypeGate(it) }
        return gates.map { it.first }.distinct().singleOrNull()?.let(HostTrait::CardType)
    }

    /**
     * The card type a host-scoped static is gated on, and whether it applies to a host of that type
     * (true) or to any other (false): "enchanted creature has double strike as long as it's an
     * enchantment" is a grant over `Enchantment.attachedToBySource()`. Null when ungated.
     */
    private fun hostTypeGate(static: StaticAbility): Pair<String, Boolean>? = when (static) {
        is GrantKeyword -> static.filter.takeIf(::reachesHost)?.baseFilter?.let(::typeGate)
        else -> null
    }

    /** [hostTypeGate] for a [hostDamagePrevention] replacement, gated by the damage source's type. */
    private fun hostTypeGate(replacement: ReplacementEffect): Pair<String, Boolean>? =
        if (!hostDamagePrevention(replacement)) null
        else typeGate(((replacement as PreventDamage).appliesTo as EventPattern.DamageEvent).source)

    private fun typeGate(filter: GameObjectFilter): Pair<String, Boolean>? =
        filter.cardPredicates.firstNotNullOfOrNull { predicate ->
            HOST_GATE_TYPES[predicate]?.let { it to true }
                ?: (predicate as? CardPredicate.Not)?.predicate?.let { HOST_GATE_TYPES[it] }?.let { it to false }
        }

    /** The card-type predicates a [hostTypeGate] reads, as [ProjectedState.hasType] spells the type. */
    private val HOST_GATE_TYPES: Map<CardPredicate, String> = mapOf(
        CardPredicate.IsEnchantment to "ENCHANTMENT",
        CardPredicate.IsArtifact to "ARTIFACT",
    )

    // A Magemark makes its host enchanted. Its bonus reaches that host when we control it,
    // alongside the other creatures we control that already have an Aura.
    private val ENCHANTED_CREATURES_YOU_CONTROL = GroupFilter(GameObjectFilter.Creature.youControl().enchanted())

    /**
     * Whether a group filter names the permanent its source is attached to — [Scope.AttachedTo], or
     * a battlefield group narrowed to it with `attachedToBySource()` (the form a type-gated grant
     * takes, so the layer system re-checks the gate as the host's types change).
     */
    private fun reachesHost(filter: GroupFilter): Boolean =
        filter.scope == Scope.AttachedTo ||
            (filter.scope == Scope.Battlefield && StatePredicate.IsAttachedToBySource in filter.baseFilter.statePredicates)

    /**
     * "Prevent all combat damage that would be dealt to enchanted creature" (Gaseous Form), or all
     * damage of any kind (Heart of Light), optionally limited to a chosen color (Prismatic Ward).
     */
    private fun hostDamageProtection(replacement: ReplacementEffect): Boolean {
        if (replacement !is PreventDamage || replacement.amount != null || replacement.half || replacement.allBut != null) return false
        val event = replacement.appliesTo as? EventPattern.DamageEvent ?: return false
        return event.recipient == Recipient.EnchantedCreature &&
            (event.source == GameObjectFilter.Any || event.source == GameObjectFilter.Any.sharingChosenColorWithSource()) &&
            (event.damageType == DamageType.Combat || event.damageType == DamageType.Any)
    }

    /**
     * "All damage that would be dealt to you is dealt to enchanted creature instead" (Pariah): the
     * host soaks every point aimed at the Aura's controller. On an opponent's creature that is a
     * shield for us paid for with their creature's life, so it reads as a curse on the host.
     */
    internal fun hostSoaksControllersDamage(replacement: ReplacementEffect): Boolean {
        if (replacement !is RedirectDamage || replacement.condition != null || replacement.redirectTo != EffectTarget.EnchantedCreature) return false
        val event = replacement.appliesTo as? EventPattern.DamageEvent ?: return false
        return event.recipient == Recipient.You
    }

    /** Exiling the creatures damaged by the host denies their controllers death triggers and recursion. */
    private fun hostExilesDamageVictims(replacement: ReplacementEffect): Boolean {
        if (replacement !is RedirectZoneChange || replacement.selfOnly || replacement.newDestination != Zone.EXILE) return false
        val event = replacement.appliesTo as? EventPattern.ZoneChangeEvent ?: return false
        return event.from == Zone.BATTLEFIELD && event.to == Zone.GRAVEYARD &&
            event.filter.statePredicates.any { predicate ->
                predicate is StatePredicate.WasDealtDamageThisTurnBy &&
                    StatePredicate.IsAttachedToBySource in predicate.sourceFilter.statePredicates
            }
    }

    /**
     * Whether [replacement] keeps the enchanted player's cards out of their graveyard — "if a card
     * would be put into enchanted player's graveyard from anywhere, instead …" (Wheel of Sun and
     * Moon): Leyline of the Void scoped to the player an Aura enchants. Graveyard hate, so the Aura
     * belongs on an opponent.
     */
    internal fun hostGraveyardDenial(replacement: ReplacementEffect): Boolean {
        if (replacement !is RedirectZoneChange || replacement.selfOnly || replacement.newDestination == Zone.GRAVEYARD) return false
        val event = replacement.appliesTo as? EventPattern.ZoneChangeEvent ?: return false
        if (event.to != Zone.GRAVEYARD) return false
        val owner = event.filter.controllerPredicate as? ControllerPredicate.OwnedByReferencedPlayer ?: return false
        return (owner.target as? EffectTarget.PlayerRef)?.player == Player.EnchantedPlayer
    }

    /**
     * "Prevent all damage that would be dealt by enchanted creature" (Armament of Nyx's otherwise
     * half): every point the host deals — in a fight or by its abilities — comes to nothing, so it
     * attacks, blocks and burns for no effect. A curse on the host, as "can't attack or block" is.
     */
    internal fun hostDamagePrevention(replacement: ReplacementEffect): Boolean {
        if (replacement !is PreventDamage || replacement.amount != null || replacement.half || replacement.allBut != null) return false
        val event = replacement.appliesTo as? EventPattern.DamageEvent ?: return false
        return StatePredicate.IsAttachedToBySource in event.source.statePredicates && event.recipient == Recipient.Any &&
            event.source.controllerPredicate == null
    }

    /**
     * The host trait a conditional static's condition (or its "otherwise", a [NotCondition]) asks
     * about: the enchanted creature's subtype or color, or the enchanted permanent being exactly one of the
     * [HOST_GATE_TYPES] card types ("as long as it's an enchantment").
     */
    private fun hostTraitOf(condition: Condition): HostTrait? {
        val match = ((condition as? NotCondition)?.condition ?: condition) as? EntityMatches ?: return null
        if (match.entity != EffectTarget.EnchantedPermanent) return null
        val filter = match.filter
        if (filter.statePredicates.isNotEmpty() || filter.controllerPredicate != null || filter.anyOf.isNotEmpty()) return null
        return when (val predicate = filter.cardPredicates.singleOrNull() ?: return null) {
            is CardPredicate.HasSubtype -> HostTrait.CreatureType(predicate.subtype)
            is CardPredicate.HasColor -> HostTrait.Colored(predicate.color)
            else -> HOST_GATE_TYPES[predicate]?.let(HostTrait::CardType)
        }
    }

    /**
     * Every reading [attachmentPolarity] combines. With [hostIs] set, a static gated on the host's
     * creature or card type ([conditionalHostTrait]) or card type ([hostTypeGate]) counts only in the world where its
     * condition holds.
     */
    private fun attachmentReadings(printed: CardDefinition, definitions: CardLookup, hostIs: Boolean?): List<TargetPolarity> {
        val script = HostCounterFade.without(printed.script)
        val card = if (script === printed.script) printed else printed.copy(script = script)
        val readings = mutableListOf<TargetPolarity>()
        // An ability granted to the host is its controller's to activate or ignore — a gift when it
        // is all the Aura does (Abundant Growth), but beside a curse only the consolation the curse
        // leaves them: Compulsory Rest's "{2}, Sacrifice this creature: You gain 2 life" on a
        // creature that can't attack or block, Imprisoned in the Moon's mana ability on a creature
        // that became a land. It never turns the curse into a gift, so a harm outranks it.
        val consolations = mutableListOf<TargetPolarity>()
        // A triggered ability granted to the host that only hurts it, beside a gift the Aura gives
        // outright — Consuming Fervor's "+3/+3" and "at the beginning of your upkeep, put a -1/-1
        // counter on this creature" — is the gift's price, paid a turn at a time after the bonus has
        // landed: a pump that fades, not a curse. With no gift beside it, the harm is the card.
        val prices = mutableListOf<TargetPolarity>()
        // "Enchanted creature gets +3/+3 and doesn't untap during its controller's untap step"
        // (Leaden Fists, Vulshok Gauntlets): the lock only bites once the host taps — a blocker
        // never pays it, an attacker pays it after the bonus has landed — so beside a gift the Aura
        // gives outright, and no other harm, it is the gift's price. Alone (Dehydration), beside a
        // tap on entry (Claustrophobia), or beside only a granted ability (Sinking Feeling's way to
        // untap it) it is the lock the Aura is for.
        val untapLocks = mutableListOf<TargetPolarity>()
        val steals = ControlEnchantedPermanent in card.script.staticAbilities
        // Umbra armor replaces destruction of the host even on a token with no other text.
        if (Keyword.UMBRA_ARMOR in card.keywords) readings += TargetPolarity.BENEFICIAL
        val neutralizes = card.script.staticAbilities.any { it is LoseAllAbilities && reachesHost(it.filter) } &&
            card.script.staticAbilities.any { it is SetBasePowerToughnessStatic && reachesHost(it.filter) && it.shrinksToSmallBase() }
        val goads = card.script.staticAbilities.any { it is Goaded && reachesHost(it.filter) }
        val animates = animatesHost(card.script.staticAbilities)
        val damageDenied = card.script.replacementEffects.any { hostDamagePrevention(it) && hostTypeGate(it) == null }
        for (static in card.script.staticAbilities) {
            // "Enchanted creature attacks each combat if able" (Skin Invasion): its controller loses
            // the choice to hold it back, so it runs into the blockers of whoever cast it — a curse
            // on its own. Beside a gift ("gets +2/+2 and attacks each combat if able", Furor of the
            // Bitten) it is the gift's price, as a harmful granted trigger is, not a veto on it.
            if (static is MustAttack && static.filter.scope == Scope.AttachedTo) {
                prices += TargetPolarity.HARMFUL
                continue
            }
            // "Enchanted creature gets +2/+2 and can't block" (Maniacal Rage, Undying Rage): the
            // host keeps its body and its attacks and loses only its blocks, which a power boost
            // says it was never meant for — the aggressive pump put on our own attacker, priced like
            // the "attacks each combat" above. Beside anything but a power boost ([pumpsHostPower])
            // it stays the curse it reads as alone.
            if (static is CantBlock && static.filter.scope == Scope.AttachedTo && pumpsHostPower(card.script.staticAbilities)) {
                prices += TargetPolarity.HARMFUL
                continue
            }
            if (hostIs != null && static is ConditionalStaticAbility) {
                val holds = when (static.condition) {
                    is NotCondition -> !hostIs
                    else -> hostIs
                }
                if (!holds) continue
            }
            if (hostIs != null && hostTypeGate(static)?.second?.let { it != hostIs } == true) continue
            val reading = staticPolarity(static) ?: continue
            when {
                static is GrantActivatedAbility -> consolations += reading
                // An indestructible blank is still neutralized. A goad's power boost
                // makes the forced attack more dangerous to somebody else.
                neutralizes && static is GrantKeyword && static.keyword == Keyword.INDESTRUCTIBLE.name ->
                    consolations += reading
                goads && static is ModifyStats && reading == TargetPolarity.BENEFICIAL -> consolations += reading
                // A larger defender can be useful on our side, or we can shut down their
                // attacker at the cost of giving them a larger blocker (Cagemail).
                static is CantAttack && static.filter.scope == Scope.AttachedTo && pumpsHostPower(card.script.staticAbilities) ->
                    readings += TargetPolarity.FLEXIBLE
                // A Vow can boost our own attacker or keep an opposing threat from attacking us.
                // Without a power boost the restriction alone still reads as a curse.
                static is CantAttackYou && pumpsHostPower(card.script.staticAbilities) ->
                    readings += TargetPolarity.FLEXIBLE
                // A pump can be worth the attack obligation on our own creature too.
                // A penalty paid by its controller on each attack rules that out.
                static is Goaded && pumpsHostPower(card.script.staticAbilities) &&
                    card.script.triggeredAbilities.none(::penalizesHost) -> readings += TargetPolarity.FLEXIBLE
                // "Enchanted creature has shadow. Prevent all damage that would be dealt by enchanted
                // creature" (Temporal Isolation): getting past blockers is worth nothing to a creature
                // that can't hurt anyone, so the evasion never softens the curse beside it.
                damageDenied && static is GrantKeyword && reading == TargetPolarity.BENEFICIAL &&
                    CardIntentAnalyzer.isEvasionKeyword(static.keyword) -> consolations += reading
                // "You control enchanted creature. Enchanted creature gets +2/+2 and has flying"
                // (Spirit Away): the steal lands first, so every gift beside it goes to the creature
                // once it is ours — a bonus on the theft, never a gift to the host's owner.
                steals && static != ControlEnchantedPermanent && reading == TargetPolarity.BENEFICIAL ->
                    consolations += reading
                static is GrantTriggeredAbility && reading == TargetPolarity.HARMFUL -> prices += reading
                // "Enchanted land is a 2/6 white Wall creature with defender" (Guardian Zendikon):
                // the drawback keyword is part of the body the Aura raises on a land — a creature
                // that can't attack is still a creature gained, so it prices the gift, not vetoes it.
                animates && static is GrantKeyword && static.filter.scope == Scope.AttachedTo &&
                    reading == TargetPolarity.HARMFUL -> prices += reading
                // An untap lock on the host is judged once every reading is in — see [untapLocks].
                static is GrantKeyword && static.filter.scope == Scope.AttachedTo &&
                    static.keyword in UNTAP_LOCK_FLAGS -> untapLocks += reading
                else -> readings += reading
            }
        }
        // "Enchanted artifact is a creature with base power and toughness 4/4" (Mightstone's
        // Animation, Zoetic Glyph, Puppet Crafting): the creature type and the body arrive together,
        // so the host's controller gains a creature. The base P/T alone stays unread above — on a
        // creature it can shrink as well as grow — and the type alone could leave a 0/0.
        if (animates) readings += TargetPolarity.BENEFICIAL
        for (ability in card.script.triggeredAbilities) readings += hostDamageTriggerReadings(ability)
        for (ability in card.script.triggeredAbilities) readings += hostStepTriggerReadings(ability)
        // A death drain on the host's controller is a curse when it is the whole Aura (Banewasp
        // Affliction), and the price of a gift beside one (Impending Doom's "+3/+3 … when enchanted
        // creature dies, this Aura deals 3 damage to that creature's controller").
        for (ability in card.script.triggeredAbilities) prices += hostDeathCurseReadings(ability)
        for (ability in card.script.triggeredAbilities) readings += hostTapTriggerReadings(ability)
        for (ability in card.script.triggeredAbilities) {
            readings += hostAttackCopyReadings(ability)
            // Contempt taxes the enchanted attacker by bouncing it at end of combat.
            if (ability.binding == TriggerBinding.ATTACHED && ability.trigger is EventPattern.AttackEvent &&
                EffectWalker.leaves(ability.effect).any { delay ->
                    delay is CreateDelayedTriggerEffect && delay.watchedTarget == EffectTarget.TriggeringEntity &&
                        MoveToZoneEffect(EffectTarget.TriggeringEntity, Zone.HAND) in EffectWalker.leaves(delay.effect)
                }
            ) readings += TargetPolarity.HARMFUL
        }
        for (ability in card.script.triggeredAbilities) readings += hostCopySourceReadings(ability)
        for (ability in card.script.triggeredAbilities) readings += hostReferenceReadings(ability)
        for (ability in card.script.triggeredAbilities) readings += hostBlockPayoffReadings(ability)
        for (ability in card.script.triggeredAbilities) readings += hostWeaponReadings(ability)
        for (ability in card.script.triggeredAbilities) readings += enchantedPlayerSpellCopyReadings(ability)
        for (ability in card.script.triggeredAbilities) readings += enchantedPlayerDamageRewardReadings(ability)
        for (ability in card.script.triggeredAbilities) {
            if (penalizesHost(ability)) {
                readings += if (rewardsAttackingAnOpponent(ability)) TargetPolarity.FLEXIBLE else TargetPolarity.HARMFUL
            }
        }
        // "{1}{G}{U}, Return this Aura to its owner's hand: Put two +1/+1 counters on enchanted
        // creature" (Krasis Incubation): an activation whose cost takes the attachment off the
        // board ends whatever else it does to the host, and only its controller chooses to pay
        // it — a parting gift that lifts the curse, a consolation as a granted ability is. Beside
        // an Arrest lock it never makes the Aura a gift, so a harm outranks it.
        val (releases, keeps) = card.script.activatedAbilities.partition { removesAttachment(it.cost) }
        val abilityEffects = card.script.triggeredAbilities.map { it.effect to hostNames(it) } +
            keeps.map { it.effect to HOST_TARGETS }
        for (effect in releases.map { it.effect }) {
            consolations += EffectWalker.payoffLeaves(effect).flatMap { leaf ->
                classify(leaf, definitions).filter { (target, _) -> target in HOST_TARGETS }.map { it.second }
            }
        }
        // "{T}: Tap enchanted creature. {T}: Untap enchanted creature." (Second Wind), "{U}: Tap … {U}:
        // Untap …" (Freed from the Real): one activation helps the host and another hurts it, and
        // the attachment's controller activates only the one that serves them. That is a choice, not
        // a contradiction — a tapper on their creature, an untapper on ours — so the pair reads
        // FLEXIBLE and the simulation picks the host.
        val eitherWay = opposedActivations(keeps.map { it.effect }, definitions)
        if (eitherWay.isNotEmpty()) readings += TargetPolarity.FLEXIBLE
        for ((effect, names) in abilityEffects) {
            if (eitherWay.any { it === effect }) continue
            // "Enchanted creature" and "enchanted permanent" (Flood the Engine's "tap
            // enchanted permanent") both name the object the Aura is cast on, and so does the "it"
            // of a trigger about that object ([hostNames]). The token copy of an attacking host
            // (Mirror Mockery) is [hostAttackCopyReadings]' reading, not this one's.
            fun hostReadingsOf(leaves: List<Effect>): List<TargetPolarity> = leaves
                .filterNot { it is CreateTokenCopyOfTargetEffect && it.target !in HOST_TARGETS }
                .flatMap { leaf ->
                    // An activated animation gives the land's controller a creature. Reuse the
                    // spell-slot test so a rebase on an existing creature keeps its usual reading.
                    if (leaf is BecomeCreatureEffect && leaf.target in names &&
                        card.script.auraTarget?.let(::animatesNoncreature) == true &&
                        baseStatsPolarity(leaf.power, leaf.toughness) == null
                    ) listOf(TargetPolarity.BENEFICIAL)
                    else classify(leaf, definitions).filter { (target, _) -> target in names }.map { it.second }
                }
            val (modals, plain) = EffectWalker.payoffLeaves(effect).partition { it is ModalEffect }
            // "At the beginning of your upkeep, choose one — destroy enchanted permanent; or you gain
            // 2 life" (Quiet Disrepair): the Aura's controller picks the mode, so each mode that
            // touches the host is an option they hold over it. Modes that agree read as one side —
            // a destroy mode beside a hostless one is removal on a timer; modes that pull the host
            // both ways are the controller's choice, FLEXIBLE.
            val modeReadings = modals.flatMap { modal ->
                val perMode = (modal as ModalEffect).modes
                    .map { hostReadingsOf(EffectWalker.payoffLeaves(it.effect)) }
                    .filter { it.isNotEmpty() }
                    .map(::combine)
                if (perMode.toSet() == setOf(TargetPolarity.BENEFICIAL, TargetPolarity.HARMFUL)) {
                    listOf(TargetPolarity.FLEXIBLE)
                } else perMode
            }
            val hostReadings = hostReadingsOf(plain) + modeReadings
            // A reveal can either destroy the host or pump it (Paroxysm). The
            // simulation can weigh the gamble on either side of the battlefield.
            if (plain.any { it is GatherCardsEffect && it.source is CardSource.TopOfLibrary } &&
                plain.any { it is MoveToZoneEffect && it.byDestruction && it.target in names } &&
                plain.any { it is ModifyStatsEffect && it.target in names } &&
                hostReadings.toSet() == setOf(TargetPolarity.BENEFICIAL, TargetPolarity.HARMFUL)
            ) {
                readings += TargetPolarity.FLEXIBLE
                continue
            }
            // "+1/-1 or -1/+1", its controller's pick on resolution, serves whichever side the
            // host is on: branches that don't add up to one side are a choice, not a veto on the
            // other abilities.
            if (choosesOwnBranchSomewhere(effect) && combine(hostReadings) == TargetPolarity.UNKNOWN) continue
            // "When this Aura enters, if enchanted permanent is tapped, untap it. You control
            // enchanted permanent" (Volition Reins): the steal lands with the Aura, so a gift its
            // abilities give the host goes to a permanent that is already ours — a bonus on the
            // theft, as a gift static beside the steal is above, never a gift to its owner.
            // A temporary theft's untap and haste belong to the player taking control.
            val takesHost = (effect as? com.wingedsheep.sdk.scripting.effects.CompositeEffect)?.effects
                ?.any { it is GainControlEffect && it.target in names } == true
            if (steals || takesHost) {
                val (gifts, rest) = hostReadings.partition { it == TargetPolarity.BENEFICIAL }
                consolations += gifts
                readings += rest
            } else {
                readings += hostReadings
            }
            // "Enchant player … at the beginning of enchanted player's upkeep, that player loses 3
            // life unless they sacrifice a nonland permanent or discard a card" (Torment of Scarabs):
            // the host is the player, named by the leaves that act on them.
            readings += EffectWalker.payoffLeaves(effect).mapNotNull(::enchantedPlayerLeafPolarity)
            readings += enchantedPlayerCurseMoves(effect)
            readings += enchantedPlayerCardLosses(effect)
            readings += hostControllerHarms(effect)
            readings += hostCarrierHarms(effect)
            // "That player sacrifices it unless they pay {X}" (Soul Tithe), "destroy that land unless
            // that player pays {1} or 1 life" (Erosion): the host's controller pays every upkeep or
            // loses it — a curse on the host either way ([CardIntentAnalyzer.hostTaxSuffer] only
            // answers for a suffer that takes the host off the battlefield).
            if (EffectWalker.payoffLeaves(effect).any { CardIntentAnalyzer.hostTaxSuffer(it) != null }) {
                readings += TargetPolarity.HARMFUL
            }
        }
        // A replacement effect on an Aura (Sandskin's "prevent all combat damage dealt to and by
        // enchanted creature") is read nowhere above, and is often the whole card. Without it the
        // statics alone could call an either-way Aura one-sided, so its presence is a veto — except
        // for an entry choice (Traveler's Cloak's land type), which only parameterises a static.
        // A self-only zone redirect (disturb's "if this would be put into a graveyard, exile it
        // instead") moves the Aura itself and never touches the creature, so it is no veto either.
        // Preventing all damage the host would deal ([hostDamagePrevention]) reads as a curse, and
        // when its source filter is gated on the host's card type (Armament of Nyx's "otherwise")
        // it counts only for the side of the HostSplit whose host it can apply to.
        // "Prevent all combat damage that would be dealt to and dealt by enchanted creature"
        // (Sandskin, Ghostly Possession) takes the host out of combat on both sides: an attacker
        // that can't hurt anyone, or a blocker that never dies. Either side can want it, so the
        // pair is FLEXIBLE and the simulation picks the host.
        val damageInert = card.script.replacementEffects.any(::hostDamagePrevention) &&
            card.script.replacementEffects.any(::hostDamageProtection)
        for (replacement in card.script.replacementEffects) {
            when {
                replacement.affectsOnlyTheAuraItself() -> Unit
                // A creature we enchant returns to hand if it would die (Necromancer's Magemark).
                replacement is RedirectZoneChange && replacement.newDestination == Zone.HAND &&
                    (replacement.appliesTo as? EventPattern.ZoneChangeEvent)?.let {
                        it.from == Zone.BATTLEFIELD && it.to == Zone.GRAVEYARD &&
                            it.filter == ENCHANTED_CREATURES_YOU_CONTROL.baseFilter
                    } == true -> readings += TargetPolarity.BENEFICIAL
                damageInert && (hostDamageProtection(replacement) || hostDamagePrevention(replacement)) ->
                    readings += TargetPolarity.FLEXIBLE
                hostDamageProtection(replacement) || hostExilesDamageVictims(replacement) -> readings += TargetPolarity.BENEFICIAL
                // "Nontoken creatures you control enter as a copy of enchanted creature" (Infinite
                // Reflection): the host is only the copy source — untouched, and worth copying
                // whichever side it is on, so the simulation picks the best creature to name.
                replacement is EntersAsCopy && replacement.copyOf in HOST_TARGETS ->
                    readings += TargetPolarity.FLEXIBLE
                hostDamagePrevention(replacement) ->
                    if (hostIs == null || hostTypeGate(replacement)?.second?.let { it != hostIs } != true) {
                        readings += TargetPolarity.HARMFUL
                    }
                // "If a source would deal damage to enchanted player, it deals double that damage
                // instead" (Curse of Bloodletting): more damage to the host is a curse on it.
                DamageAmplifiers.cursesHost(replacement) -> readings += TargetPolarity.HARMFUL
                // "If a card would be put into enchanted player's graveyard from anywhere, instead …"
                // (Wheel of Sun and Moon): the host loses its graveyard — hate aimed at an opponent.
                hostGraveyardDenial(replacement) -> readings += TargetPolarity.HARMFUL
                // "All damage that would be dealt to you is dealt to enchanted creature instead"
                // (Pariah): the host takes the hits meant for us — best on an opponent's creature.
                hostSoaksControllersDamage(replacement) -> readings += TargetPolarity.HARMFUL
                // Treacherous Link redirects damage from a host to the player who controls it.
                replacement is RedirectDamage && replacement.condition == null &&
                    replacement.redirectTo == EffectTarget.TargetController &&
                    (replacement.appliesTo as? EventPattern.DamageEvent)?.recipient == Recipient.EnchantedCreature ->
                    readings += TargetPolarity.HARMFUL
                else -> readings += TargetPolarity.UNKNOWN
            }
        }
        if (TargetPolarity.BENEFICIAL in readings && TargetPolarity.HARMFUL !in readings) prices += untapLocks
        else readings += untapLocks
        // A price needs a gift the Aura gives outright, so judge it before any consolation joins.
        val payPrices = TargetPolarity.BENEFICIAL !in readings || TargetPolarity.HARMFUL in readings
        if (TargetPolarity.HARMFUL !in readings) readings += consolations
        // A payoff off the host's death (Fruit of the First Tree) is the same kind of consolation
        // beside a curse — Gremlin Infestation's Gremlin when the artifact it burns dies — and the
        // whole point of an Aura that does nothing else. Only then: a static no reader handles
        // leaves no trace in [readings] (Public Enemy's "all creatures attack enchanted creature's
        // controller" beside its death draw), so an Aura with statics or activations keeps its gap.
        if (TargetPolarity.HARMFUL !in readings && card.script.auraTarget != null &&
            card.script.staticAbilities.isEmpty() && card.script.activatedAbilities.isEmpty()
        ) {
            for (ability in card.script.triggeredAbilities) readings += hostDeathPayoffReadings(ability)
        }
        // An activation returning both Aura and host can save ours or bounce theirs.
        if (card.script.auraTarget != null && card.script.activatedAbilities.any { returnsAuraAndHost(it.effect) }) {
            readings += TargetPolarity.FLEXIBLE
        }
        // An ability we'd rather our own creature had beside a return under our control (Shade's Form's
        // "{B}: This creature gets +1/+1") settles which side: on theirs, it arms them until it dies.
        val gifted = TargetPolarity.BENEFICIAL in readings && TargetPolarity.HARMFUL !in readings
        for (ability in card.script.triggeredAbilities) {
            readings += hostDeathReturnReadings(ability).filterNot { gifted && it == TargetPolarity.FLEXIBLE }
        }
        if (payPrices) readings += prices
        return readings
    }

    /**
     * The one-sided host abilities among [activations] when they pull both ways — at least one only
     * helps the host and at least one only hurts it. Empty when they agree.
     */
    private fun opposedActivations(activations: List<Effect>, definitions: CardLookup): List<Effect> {
        val bySide = activations.groupBy { effect ->
            combine(
                EffectWalker.payoffLeaves(effect).flatMap { leaf ->
                    classify(leaf, definitions).filter { (target, _) -> target in HOST_TARGETS }.map { it.second }
                }
            )
        }
        val helps = bySide[TargetPolarity.BENEFICIAL].orEmpty()
        val hurts = bySide[TargetPolarity.HARMFUL].orEmpty()
        return if (helps.isEmpty() || hurts.isEmpty()) emptyList() else helps + hurts
    }

    /** Whether paying [cost] takes the attachment itself off the battlefield (return, sacrifice, exile it). */
    private fun removesAttachment(cost: AbilityCost): Boolean = when (cost) {
        AbilityCost.ReturnSelfToHand, AbilityCost.SacrificeSelf, AbilityCost.ExileSelf -> true
        is AbilityCost.Composite -> cost.costs.any(::removesAttachment)
        else -> false
    }

    /**
     * Whether [statics] make the attached permanent a creature with a real body: a "CREATURE"
     * [GrantCardType] on the host beside a [SetBasePowerToughnessStatic] of at least 2/2 on it or a
     * [SetBasePowerToughnessDynamicStatic] sized by the board ("power and toughness each equal to its
     * mana value", Animate Artifact), or an [AnimateLandGroup] over the host ("Enchanted land is a 2/2
     * blue Elemental creature with flying. It's still a land." — the Zendikons), which sets type and
     * body together. The parts may sit in one [CompositeStaticAbility].
     */
    internal fun animatesHost(statics: List<StaticAbility>): Boolean {
        val parts = statics.flatMap { if (it is CompositeStaticAbility) it.abilities else listOf(it) }
        return parts.any { it is AnimateLandGroup && it.filter.scope == Scope.AttachedTo && it.power >= 1 && it.toughness >= 1 } ||
            parts.any { it is GrantCardType && it.cardType == "CREATURE" && reachesHost(it.filter) } &&
            parts.any {
                (it is SetBasePowerToughnessStatic && reachesHost(it.filter) &&
                    (it.power ?: 0) >= 2 && (it.toughness ?: 0) >= 2) ||
                    (it is SetBasePowerToughnessDynamicStatic && reachesHost(it.filter))
            }
    }

    /** What [card] asks of the host it animates, or null when it is no such Aura. */
    fun hostAnimation(card: CardDefinition): HostAnimation? {
        if (card.script.auraTarget == null || !animatesHost(card.script.staticAbilities)) return null
        val parts = card.script.staticAbilities.flatMap { if (it is CompositeStaticAbility) it.abilities else listOf(it) }
        return HostAnimation(
            skipsCreatures = parts.any { part ->
                part is GrantCardType && part.cardType == "CREATURE" &&
                    part.filter.baseFilter.cardPredicates.any {
                        it == CardPredicate.IsNoncreature || it == CardPredicate.Not(CardPredicate.IsCreature)
                    }
            },
            sizedByManaValue = parts.any {
                it is SetBasePowerToughnessDynamicStatic && it.toughness == DynamicAmount.EntityProperty(
                    EffectTarget.AffectedEntity, EntityNumericProperty.ManaValue,
                )
            },
        )
    }

    /**
     * Whether every harm [card] does to its host is damage from one of its triggered or activated
     * abilities, or a toughness-shrinking counter one of them puts there — no static of it reads as
     * a curse, and no harmful host leaf is anything but a [DealDamageEffect] or such an
     * [AddCountersEffect].
     */
    private fun hostHarmIsOnlyWear(card: CardDefinition, definitions: CardLookup): Boolean {
        if (card.script.staticAbilities.any { staticPolarity(it) == TargetPolarity.HARMFUL }) return false
        val harmful = (
            card.script.triggeredAbilities.map { it.effect to hostNames(it) } +
                card.script.activatedAbilities.map { it.effect to HOST_TARGETS }
            ).flatMap { (effect, names) ->
                EffectWalker.payoffLeaves(effect).filter { leaf ->
                    classify(leaf, definitions).any { (target, polarity) -> target in names && polarity == TargetPolarity.HARMFUL }
                }
            }
        // Consuming Ferocity grows the host before a counter threshold destroys it.
        // Both hosts are plausible: rush with ours or put a clock on an opposing creature.
        val growsThenDestroys = card.script.triggeredAbilities.any { trigger ->
            val effects = CardIntentAnalyzer.gateInteriorLeaves(trigger.effect)
            effects.any { it is AddCountersEffect && it.target in HOST_TARGETS && (it.counterType.ptDelta?.first ?: 0) > 0 } &&
                effects.any { it is MoveToZoneEffect && it.target in HOST_TARGETS && it.byDestruction }
        }
        // Evasion or combat keywords beside "destroy it if it didn't attack" can serve
        // either side, depending on which creature is actually able to attack (Aggression).
        val destroysIdleHost = card.script.triggeredAbilities.any { trigger ->
            val gate = trigger.effect as? GatedEffect ?: return@any false
            val check = (gate.gate as? Gate.WhenCondition)?.condition as? EntityMatches ?: return@any false
            val names = hostNames(trigger)
            check.entity in names && StatePredicate.Not(StatePredicate.AttackedThisTurn) in check.filter.statePredicates &&
                EffectWalker.payoffLeaves(gate.then).any { it is MoveToZoneEffect && it.target in names && it.byDestruction }
        }
        // Fading puts a deadline on the bonus. The Aura can also remove an enemy
        // creature when it leaves, so simulate either side of the battlefield.
        val fadesThenDestroys = card.keywordAbilities.any { it.keyword == Keyword.FADING } &&
            pumpsHostPower(card.script.staticAbilities) &&
            harmful.any { it is MoveToZoneEffect && it.byDestruction }
        if ((growsThenDestroys || destroysIdleHost || fadesThenDestroys) && harmful.all { it is MoveToZoneEffect || it is CantBeRegeneratedEffect }) return true
        return harmful.isNotEmpty() && harmful.all { leaf ->
            leaf is DealDamageEffect || (leaf is AddCountersEffect && (leaf.counterType.ptDelta?.second ?: 0) < 0)
        }
    }

    /**
     * Whether [statics] hold a plain, unconditional "enchanted/equipped creature gets +N/+M" with
     * N > 0 and M ≥ 0 — a power boost to the host that costs it no toughness, the gift a
     * combat-only drawback ("can't block") is the price of. [CardIntentAnalyzer] asks it too, so
     * the price never reads as the Aura's plan.
     */
    internal fun pumpsHostPower(statics: List<StaticAbility>): Boolean = statics.any {
        it is ModifyStats && it.filter.scope == Scope.AttachedTo && it.powerBonus > 0 && it.toughnessBonus >= 0
    }

    private fun choosesOwnBranchSomewhere(effect: Effect): Boolean =
        EffectWalker.leaves(effect).any { it is ChooseActionEffect && EffectWalker.choosesOwnBranch(it) }

    private fun ReplacementEffect.affectsOnlyTheAuraItself(): Boolean = when (this) {
        is EntersWithChoice -> true
        is EntersWithCounters -> selfOnly
        is EntersWithDynamicCounters -> !otherOnly
        is RedirectZoneChange -> selfOnly
        is RedirectZoneChangeWith -> selfOnly
        else -> false
    }

    /**
     * What a triggered ability granted to the enchanted creature does for that creature's
     * controller, who controls the granted ability: its leaves aimed at the creature itself
     * ([EffectTarget.Self] inside the quotes) read like any other slot, and a card draw, life
     * gain or token for its controller is a benefit. A target the granted ability names is its
     * controller's to pick — Spare Dagger's "deals 1 damage to any target" goes where they aim it —
     * so a slot reads as a benefit too, unless its filter keeps it on their own side and the leaf
     * hurts it ("sacrifice target creature you control" is a price). A granted ability with no
     * readable leaf, or with any leaf this cannot call, reads [TargetPolarity.UNKNOWN] —
     * "enchanted creature has '…'" can be a curse as easily as a gift.
     */
    internal fun grantedTriggerPolarity(ability: TriggeredAbility): TargetPolarity =
        // A granted upkeep payment with sacrifice as the alternative taxes the host.
        if (CardIntentAnalyzer.deathRewardsOpponents(ability).isNotEmpty()) TargetPolarity.HARMFUL
        else if (CardIntentAnalyzer.sacrificesUnlessPaid(ability.effect)) TargetPolarity.HARMFUL
        else if (replacesGrantedHost(ability.effect)) TargetPolarity.FLEXIBLE
        else if (EffectWalker.leaves(ability.effect).filterIsInstance<GatedEffect>().any {
                it.gate is Gate.MayPay && when (val unpaid = it.otherwise) {
                    is SacrificeTargetEffect -> unpaid.target == EffectTarget.Self
                    is MoveToZoneEffect -> unpaid.target == EffectTarget.Self && unpaid.byDestruction
                    else -> false
                }
            }) TargetPolarity.HARMFUL
        // "Sacrifice this creature unless you discard a card" (Coral Net): the same tax in its pay-or-suffer form.
        else if (CardIntentAnalyzer.sacrificesUnlessPaid(ability.effect)) TargetPolarity.HARMFUL
        else if (onlyDestroysTheCreatureItFights(ability)) TargetPolarity.BENEFICIAL
        else grantedEffectPolarity(
            ability.effect, listOfNotNull(ability.targetRequirement),
            if (damagesAnOpponent(ability.trigger, ability.binding)) OPPONENT_PLAYERS + THAT_PLAYER else OPPONENT_PLAYERS,
        )

    /**
     * "Whenever this creature deals combat damage to a creature, destroy that creature at end of
     * combat" (Simic Basilisk's grant), "whenever this creature deals damage to a creature, destroy
     * that creature" (Cruel Deceiver): the holder kills whatever it fights, at once or on a delay —
     * the deathtouch it paraphrases, and [hostWeaponReadings]' Venom handed out as a trigger. Any
     * other step beside the destruction (one that takes the holder with it) leaves it to the leaf reading.
     */
    private fun onlyDestroysTheCreatureItFights(ability: TriggeredAbility): Boolean {
        if (ability.binding != TriggerBinding.SELF) return false
        val fights = when (val trigger = ability.trigger) {
            is EventPattern.DealsDamageEvent -> trigger.recipient is Recipient.Object
            is EventPattern.BlocksOrBecomesBlockedByEvent -> true
            else -> false
        }
        fun steps(effect: Effect): List<Effect> = EffectWalker.payoffLeaves(effect).flatMap {
            if (it is CreateDelayedTriggerEffect) steps(it.effect) else listOf(it)
        }
        return fights && steps(ability.effect).singleOrNull() is MoveToZoneEffect && destroysCombatPartner(ability.effect)
    }

    // A granted self-destruction that replaces the creature and transfers the Aura can
    // trade up a small body or get rid of a large threat. Both sides can be right.
    private fun replacesGrantedHost(effect: Effect): Boolean {
        val leaves = EffectWalker.payoffLeaves(effect)
        if (leaves.none { it is MoveToZoneEffect && it.byDestruction && it.target == EffectTarget.Self }) return false
        val entered = leaves.filterIsInstance<MoveCollectionEffect>().mapNotNull { move ->
            move.storeMovedAs?.takeIf { (move.destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD &&
                leaves.any { it is GatherUntilMatchEffect && it.storeMatch == move.from && it.player == Player.You } }
        }
        return leaves.any { it is AttachTargetEquipmentToCreatureEffect && it.equipmentTarget == EffectTarget.GrantingSource &&
            (it.creatureTarget as? EffectTarget.PipelineTarget)?.collectionName in entered }
    }

    // Contract boosts an attacker pointed at an opponent of the Aura's controller, but charges
    // its controller life for attacking elsewhere. Either side can supply a useful host.
    private fun rewardsAttackingAnOpponent(ability: TriggeredAbility): Boolean {
        if (ability.binding != TriggerBinding.ATTACHED || ability.trigger !is EventPattern.AttackEvent) return false
        val gate = ability.effect as? GatedEffect ?: return false
        val condition = (gate.gate as? Gate.WhenCondition)?.condition as? EntityMatches ?: return false
        val boost = gate.then as? ModifyStatsEffect ?: return false
        val penalty = gate.otherwise as? LoseLifeEffect ?: return false
        return condition.entity == EffectTarget.TriggeringEntity &&
            StatePredicate.IsAttackingAnOpponent in condition.filter.statePredicates &&
            boost.target == condition.entity && raisesOnly(boost) &&
            penalty.target == EffectTarget.ControllerOfTriggeringEntity
    }

    // The same "that player" can be a victim (the player drawing a card)
    // or a beneficiary (the attacking player). Bind it through the event.
    private fun penalizesHost(ability: TriggeredAbility): Boolean {
        val trigger = ability.trigger
        val leaves = EffectWalker.payoffLeaves(ability.effect)
        return when (trigger) {
            // Their draws cost them life, or feed us (Psychic Possession): on ourselves a "whenever
            // enchanted player draws, you draw" would only be answering its own draws.
            is EventPattern.DrawEvent -> trigger.player == Player.EnchantedPlayer && leaves.any {
                (it is LoseLifeEffect && it.target == THAT_PLAYER) || controllerPolarity(it) == TargetPolarity.BENEFICIAL
            }
            // A reward for the enchanted player losing is only collectable on another player.
            is EventPattern.PlayerLostGameEvent -> trigger.player == Player.EnchantedPlayer &&
                leaves.any { controllerPolarity(it) == TargetPolarity.BENEFICIAL }
            is EventPattern.AttackEvent -> when {
                ability.binding == TriggerBinding.ATTACHED -> leaves.any {
                    it is LoseLifeEffect && it.target == EffectTarget.ControllerOfTriggeringEntity
                }
                trigger.filter?.statePredicates?.contains(StatePredicate.IsAttackingEnchantedPlayer) == true ->
                    leaves.any { leaf ->
                        (leaf is GainLifeEffect && leaf.target == EffectTarget.ControllerOfTriggeringEntity) ||
                            (leaf is AddCountersEffect && leaf.target == EffectTarget.TriggeringEntity &&
                                counterPolarity(leaf.counterType) == TargetPolarity.BENEFICIAL)
                    }
                else -> false
            }
            is EventPattern.CreaturesAttackYouEvent -> trigger.attackedPlayer == Player.EnchantedPlayer &&
                rewardsAttackingPlayer(ability.effect)
            else -> false
        }
    }

    private fun attacksEnchantedPlayer(effect: Effect): Boolean {
        val gate = (effect as? GatedEffect)?.gate as? Gate.WhenCondition ?: return false
        val exists = gate.condition as? Exists ?: return false
        return !exists.negate && exists.player == Player.You && exists.zone == Zone.BATTLEFIELD &&
            StatePredicate.IsAttackingEnchantedPlayer in exists.filter.statePredicates
    }

    private fun rewardsAttackingPlayer(effect: Effect): Boolean = CardIntentAnalyzer.gateInteriorLeaves(effect).any { leaf ->
        when (leaf) {
            is CreateTokenEffect -> leaf.controller == THAT_PLAYER
            is ForEachEffect -> {
                val players = (leaf.space as? IterationSpace.Players)?.players
                val body = targetLeaves(leaf.body)
                // An attacker receives a choice to loot or tap/untap. In the shared reward
                // form each opponent checks whether they are attacking the enchanted player.
                val attacker = players == Player.TriggeringPlayer ||
                    (players == Player.EachOpponent && attacksEnchantedPlayer(leaf.body))
                attacker && body.any { reward ->
                    controllerPolarity(reward) == TargetPolarity.BENEFICIAL ||
                        untapsOwnGroup(reward) || tapOrUntapTargets(reward).isNotEmpty()
                }
            }
            else -> false
        }
    }

    private val THAT_PLAYER = EffectTarget.PlayerRef(Player.TriggeringPlayer)

    /**
     * "Whenever this creature deals combat damage to a player, that player gets three poison
     * counters" (poisonous, Snake Cult Initiation's grant): the player the holder's combat damage
     * reaches — bound as [Player.TriggeringPlayer] — is always one it is attacking, an opponent of
     * the trigger's controller; so is the player of "deals damage to an opponent". Damage of any
     * kind to "a player" could be its own controller, and stays unread; so does combat damage
     * watched on any creature but the holder (a non-[TriggerBinding.SELF] binding).
     */
    private fun damagesAnOpponent(trigger: EventPattern, binding: TriggerBinding): Boolean {
        val damage = trigger as? EventPattern.DealsDamageEvent ?: return false
        return when (val recipient = damage.recipient) {
            is Recipient.Player -> recipient.player == Player.EachOpponent ||
                (recipient.player == Player.Any && damage.damageType == DamageType.Combat && binding == TriggerBinding.SELF)
            is Recipient.AnotherPlayer -> damage.damageType == DamageType.Combat && binding == TriggerBinding.SELF
            else -> false
        }
    }

    /**
     * The steps of a fateseal among [payoff] ([CardIntentAnalyzer.fatesealsOpponentLibraryTop]):
     * the opponent it names, the cards gathered off their library top, the pick, and the moves that
     * put them back. Empty when [payoff] holds none.
     */
    private fun fatesealStages(payoff: List<Effect>): List<Effect> {
        if (!CardIntentAnalyzer.fatesealsOpponentLibraryTop(payoff)) return emptyList()
        val pile = payoff.filterIsInstance<GatherCardsEffect>()
            .filter { ((it.source as? CardSource.TopOfLibrary)?.player in CardIntentAnalyzer.OPPONENT_PLAYERS) }
            .mapTo(HashSet()) { it.storeAs }
        CardIntentAnalyzer.expandDerivedCollections(payoff, pile)
        return payoff.filter { leaf ->
            leaf is ChooseOpponentForSourceEffect ||
                (leaf is GatherCardsEffect && leaf.storeAs in pile) ||
                (leaf is SelectFromCollectionEffect && leaf.from in pile) ||
                (leaf is MoveCollectionEffect && leaf.from in pile)
        }
    }

    /**
     * Whether an attachment's own statics curse its host — a harmful static beside any ability it
     * grants (Imprisoned in the Moon's lost abilities, Compulsory Rest's "can't attack or block").
     * What the curse hands its host is then the opponent's consolation, never the Aura's payoff.
     */
    internal fun cursesHost(statics: List<StaticAbility>): Boolean = statics.any { static ->
        static !is GrantActivatedAbility && static !is GrantTriggeredAbility &&
            staticPolarity(static) == TargetPolarity.HARMFUL
    }

    /**
     * How a granted activated ability reads for the permanent holding it: a mana ability is the
     * holder's controller's mana; any other does what its effect does for the player activating it.
     */
    internal fun grantedActivatedPolarity(ability: ActivatedAbility): TargetPolarity =
        if (ability.isManaAbility) TargetPolarity.BENEFICIAL
        else grantedEffectPolarity(ability.effect, ability.targetRequirements)

    private fun grantedEffectPolarity(
        effect: Effect,
        requirements: List<TargetRequirement>,
        opponents: Set<EffectTarget> = OPPONENT_PLAYERS,
    ): TargetPolarity {
        val readings = mutableListOf<TargetPolarity>()
        val payoff = EffectWalker.payoffLeaves(effect)
        // A granted firebending trigger gives mana to the attacking creature's controller.
        // The bend notification is part of the same ability and does not change its recipient.
        if (payoff.any { it is AddManaEffect } && payoff.all { it is AddManaEffect || it is EmitBendEventEffect }) {
            return TargetPolarity.BENEFICIAL
        }
        val milled = HashSet<String>()
        // "All Slivers have 'When this permanent enters, you may fateseal 1'" (Mesmeric Sliver):
        // the holder's controller picks which of an opponent's top cards to bury — scry pointed at
        // their draws, card selection for the trigger's controller, as a granted scry is.
        val fatesealed = fatesealStages(payoff)
        if (fatesealed.isNotEmpty()) readings += TargetPolarity.BENEFICIAL
        // "Copy the exiled card. You may cast the copy without paying its mana cost" (Massimo, the
        // Magician): the spell is the payoff, and the steps that line it up are only its set-up.
        val castsForController = payoff.any { it is CastFromCollectionWithoutPayingCostEffect && it.caster == Chooser.Controller }
        for (leaf in payoff) {
            if (castsForController) {
                if (leaf is CastFromCollectionWithoutPayingCostEffect) readings += TargetPolarity.BENEFICIAL
                if (leaf is CastFromCollectionWithoutPayingCostEffect || leaf is GatherCardsEffect && leaf.source !is CardSource.TopOfLibrary ||
                    leaf is FilterCollectionEffect || leaf is SelectFromCollectionEffect ||
                    leaf is com.wingedsheep.sdk.scripting.effects.CopyCollectionIntoCollectionEffect
                ) continue
            }
            if (fatesealed.any { it === leaf }) continue
            // "{1}{U}, {T}: Target player mills three cards" (Evanescent Intellect's grant): a mill
            // of a chosen player is aimed by whoever activates it — at an opponent, as the printed
            // ability's harmful slot is — and its move to the graveyard is the same mill.
            val top = (leaf as? GatherCardsEffect)?.source as? CardSource.TopOfLibrary
            if (top != null && top.isMill && playerSlotOf(top.player, requirements) != null) {
                milled += leaf.storeAs
                readings += TargetPolarity.BENEFICIAL
                continue
            }
            if (leaf is MoveCollectionEffect && leaf.from in milled) continue
            // "Create a 4/4 Angel that's tapped and attacking. Exile that token at end of combat"
            // (Invocation of Saint Traft): a delayed step that only takes back what the trigger made
            // is its price; what else it does when it fires reads like any other step.
            if (leaf is CreateDelayedTriggerEffect) {
                readings += EffectWalker.firedLeaves(leaf, payoff).map { grantedEffectPolarity(it, requirements, opponents) }
                continue
            }
            // "You may sacrifice Spare Dagger. When you do, it deals 1 damage to any target": the
            // optional action is a price the controller opts into, the reflexive effect the payoff.
            if (leaf is ReflexiveTriggerEffect && leaf.optional) {
                readings += grantedEffectPolarity(leaf.reflexiveEffect, leaf.reflexiveTargetRequirements, opponents)
                continue
            }
            // "Whenever this creature attacks, it gains your choice of trample or deathtouch"
            // (Hunter's Axe): the trigger's controller picks the mode, so it does what its modes
            // do — when they agree. Each mode's slots are its own.
            if (leaf is ModalEffect) {
                readings += leaf.modes.map { mode ->
                    grantedEffectPolarity(mode.effect, mode.targetRequirements, opponents)
                }
                continue
            }
            // "When this creature dies, return it to its owner's hand" (Verdant Rebirth, Ashnod's
            // Intervention): a trigger that brings its own holder back out of the graveyard or
            // exile is recursion for the creature's side — the same gift an Aura's would be.
            if (returnsItselfFromAGraveyard(leaf)) {
                readings += TargetPolarity.BENEFICIAL
                continue
            }
            // "Return Razor Boomerang to its owner's hand" (Razor Boomerang, Trusty Boomerang): the
            // Equipment comes home to be cast and equipped again — the granted ability's own price,
            // never a cost to the creature holding it, so it doesn't sway who the ability serves.
            if (returnsGranterToHand(leaf)) continue
            // "{T}: This creature deals damage equal to its power to target creature. That creature
            // deals damage equal to its power to this creature" (Predatory Urge's grant, Tracker): the
            // blow the bitten creature strikes back at the holder is the bite's own price, as a fight's
            // return damage is — the ability serves whoever aims the bite.
            if (isBiteReturnBlow(leaf, payoff)) continue
            // "At the beginning of your upkeep, sacrifice this creature" (Necrotic Plague, Instill
            // Furor's "if it didn't attack"): a trigger the holder can't decline that throws the
            // holder away — removal on a delay, never something its controller wants.
            if (leaf is SacrificeTargetEffect && leaf.target == EffectTarget.Self) {
                readings += TargetPolarity.HARMFUL
                continue
            }
            // "Whenever this creature attacks, untap all lands you control" (Bear Umbra's grant):
            // untapping a group of the trigger controller's own permanents is theirs to use again
            // — mana after attacking, blockers after combat — never a cost to the holder.
            if (untapsOwnGroup(leaf)) {
                readings += TargetPolarity.BENEFICIAL
                continue
            }
            val classified = classify(leaf)
            val reading = when {
                classified.isNotEmpty() -> classified.map { (target, polarity) ->
                    when {
                        target == EffectTarget.Self -> polarity
                        target.isSlot() -> controllersPick(target, polarity, requirements)
                        else -> controllerPolarity(leaf) ?: opponentHarmPolarity(leaf, opponents) ?: TargetPolarity.UNKNOWN
                    }
                }
                else -> listOf(controllerPolarity(leaf) ?: opponentHarmPolarity(leaf, opponents) ?: TargetPolarity.UNKNOWN)
            }
            readings += reading
        }
        return combine(readings)
    }

    /**
     * "Choose target creature. Whenever it deals combat damage to a player this turn, you draw that
     * many cards" (The Inner Light II, Captain Howler), "this turn, when target creature you control
     * attacks and isn't blocked, you may gain life equal to its power" (Delif's Cone): a delayed
     * trigger that watches a target and fires on that object's own offence — it attacks, goes
     * unblocked, deals damage to anything but us — pays its controller for the watched creature
     * connecting, so the creature to name is one that attacks for us. Not when what it fires harms
     * the creature it watched on a slot that can name theirs.
     */
    private fun offenceWatchSlot(leaf: Effect, requirements: List<TargetRequirement>): Int? {
        if (leaf !is CreateDelayedTriggerEffect) return null
        val watched = leaf.watchedTarget ?: return null
        val offence = when (val event = leaf.trigger?.event) {
            is EventPattern.AttackEvent, is EventPattern.BecomesUnblockedEvent -> true
            is EventPattern.DealsDamageEvent -> event.recipient != Recipient.You
            else -> false
        }
        if (!offence) return null
        val harmsWatched = EffectWalker.firedLeaves(leaf).any { fired ->
            classify(fired).any { (target, polarity) ->
                polarity == TargetPolarity.HARMFUL && (target == EffectTarget.TriggeringEntity || target == watched)
            }
        }
        // Only an object watched attacks or deals the damage; a player slot names no attacker.
        val slot = slotOf(watched, requirements)?.takeIf { it in objectSlots(requirements) } ?: return null
        // On a slot kept to our own creatures, a harm the payoff sets on the watched one is its
        // price (Delif's Cone: "if you do, it assigns no combat damage"), and still ours to pick.
        return if (!harmsWatched || isOwnSide(requirements[slot])) slot else null
    }

    /**
     * "When target creature dies this turn, return that card to the battlefield under its owner's
     * control" (Graceful Reprieve): a delayed trigger that watches a target, fires when it dies,
     * and brings that very card back out of the graveyard — a shield against dying, so the
     * creature to name is one of ours.
     */
    private fun deathShieldSlot(leaf: Effect, requirements: List<TargetRequirement>): Int? {
        if (leaf !is CreateDelayedTriggerEffect) return null
        val watched = leaf.watchedTarget ?: return null
        val dies = leaf.trigger?.event as? EventPattern.ZoneChangeEvent ?: return null
        if (dies.from != Zone.BATTLEFIELD || dies.to != Zone.GRAVEYARD) return null
        val fired = EffectWalker.firedLeaves(leaf)
        val returns = fired.isNotEmpty() && fired.all {
            it is MoveToZoneEffect && (it.target == EffectTarget.TriggeringEntity || it.target == watched) &&
                it.fromZone == Zone.GRAVEYARD && (it.destination == Zone.BATTLEFIELD || it.destination == Zone.HAND)
        }
        if (!returns) return null
        return slotOf(watched, requirements)?.takeIf { it in objectSlots(requirements) }
    }

    /**
     * "Choose target creature. Whenever that creature is dealt damage this turn, it deals that much
     * damage to each other creature and each player" (Arcbond): a delayed trigger that watches a
     * target and fires on that object being dealt damage, firing nothing that helps or harms the
     * watched object itself. The object only says *when* it fires — whichever creature is about to
     * take the most damage, an attacker of ours walking into a block or their creature our burn is
     * aimed at — so either side's can be the one to name: open for the simulation to compare.
     */
    private fun damageWatchSlot(leaf: Effect, requirements: List<TargetRequirement>): Int? {
        if (leaf !is CreateDelayedTriggerEffect) return null
        val watched = leaf.watchedTarget ?: return null
        if (leaf.trigger?.event !is EventPattern.DamageReceivedEvent) return null
        val touchesWatched = EffectWalker.firedLeaves(leaf).any { fired ->
            classify(fired).any { (target, _) -> target == EffectTarget.TriggeringEntity || target == watched }
        }
        if (touchesWatched) return null
        return slotOf(watched, requirements)?.takeIf { it in objectSlots(requirements) }
    }

    /** A loop over a group of its controller's own permanents whose body only untaps each one. */
    private fun untapsOwnGroup(leaf: Effect): Boolean {
        val group = ((leaf as? ForEachEffect)?.space as? IterationSpace.Group)?.filter ?: return false
        if (group.baseFilter.anyOf.isNotEmpty() || group.baseFilter.controllerPredicate != ControllerPredicate.ControlledByYou) return false
        val body = EffectWalker.payoffLeaves(leaf.body)
        return body.isNotEmpty() && body.all { it is TapUntapEffect && !it.tap && it.target == EffectTarget.IterationEntity }
    }

    /**
     * The return blow of a bite: damage to the holder ([EffectTarget.Self]) dealt by a target slot
     * that another leaf of the same ability has the holder damage first.
     */
    private fun isBiteReturnBlow(leaf: Effect, payoff: List<Effect>): Boolean {
        if (leaf !is DealDamageEffect || leaf.target != EffectTarget.Self) return false
        val biter = leaf.damageSource?.takeIf { it.isSlot() } ?: return false
        return payoff.any {
            it !== leaf && it is DealDamageEffect && it.target == biter &&
                (it.damageSource == null || it.damageSource == EffectTarget.Self)
        }
    }

    private fun returnsGranterToHand(leaf: Effect): Boolean =
        leaf is MoveToZoneEffect && leaf.target == EffectTarget.GrantingSource && leaf.destination == Zone.HAND

    private fun returnsItselfFromAGraveyard(leaf: Effect): Boolean =
        leaf is MoveToZoneEffect && leaf.target == EffectTarget.Self &&
            (leaf.fromZone == Zone.GRAVEYARD || leaf.fromZone == Zone.EXILE) &&
            (leaf.destination == Zone.HAND || leaf.destination == Zone.BATTLEFIELD)

    /**
     * A slot of an ability its controller resolves: they aim a harmful leaf at someone else and a
     * helpful one at their own, so either way it serves them — except a harmful leaf whose filter
     * allows only their own objects. A slot whose requirement isn't in [requirements] (a reflexive
     * trigger's own target), or isn't an object filter ("any target"), has no such filter to keep
     * it home.
     */
    private fun controllersPick(
        target: EffectTarget,
        polarity: TargetPolarity,
        requirements: List<TargetRequirement>,
    ): TargetPolarity {
        if (polarity != TargetPolarity.HARMFUL) return TargetPolarity.BENEFICIAL
        // "Another target creature you control" keeps the same side as "target creature you control".
        val requirement = slotOf(target, requirements)?.let { requirements[it] }
            ?.let { (it as? TargetOther)?.baseRequirement ?: it } ?: return TargetPolarity.BENEFICIAL
        val filter = (requirement as? TargetObject)?.filter ?: return TargetPolarity.BENEFICIAL
        val ownSideOnly = filter.alternatives.isEmpty() &&
            filter.baseFilter.controllerPredicate == ControllerPredicate.ControlledByYou
        return if (ownSideOnly) TargetPolarity.HARMFUL else TargetPolarity.BENEFICIAL
    }

    /**
     * "Whenever this creature attacks, defending player sacrifices two permanents" (annihilator
     * granted by Eldrazi Conscription): a sacrifice or life loss the holder's trigger forces on the
     * player it is attacking, or on every opponent, hurts only the other side of the table — a gift
     * to the holder's controller, who controls the trigger. Null for any other leaf or player.
     */
    private fun opponentHarmPolarity(leaf: Effect, opponents: Set<EffectTarget> = OPPONENT_PLAYERS): TargetPolarity? {
        val player = when (leaf) {
            is ForceSacrificeEffect -> leaf.target
            is LoseLifeEffect -> leaf.target
            is DealDamageEffect -> leaf.target
            // A poison counter on that player is the same clock as life loss (poisonous).
            is AddCountersEffect -> if (leaf.counterType == CounterType.POISON) leaf.target else return null
            else -> return null
        }
        return TargetPolarity.BENEFICIAL.takeIf { player in opponents }
    }

    private val OPPONENT_PLAYERS: Set<EffectTarget> = setOf(
        EffectTarget.PlayerRef(Player.DefendingPlayer),
        EffectTarget.PlayerRef(Player.EachDefendingPlayer),
        EffectTarget.PlayerRef(Player.EachOpponent),
    )

    /** A player-facing leaf's polarity for the ability's controller, when it is aimed at them. */
    private fun controllerPolarity(leaf: Effect): TargetPolarity? {
        fun isController(target: EffectTarget) =
            target == EffectTarget.Controller || target == EffectTarget.PlayerRef(Player.You)
        return when (leaf) {
            is DrawCardsEffect -> if (isController(leaf.target)) TargetPolarity.BENEFICIAL else null
            // "{T}: Scry 1, then draw a card" (Oracle's Insight's grant): the compact scry and
            // surveil nodes always look at their controller's own library — card selection for them.
            is ScryEffect, is SurveilEffect -> TargetPolarity.BENEFICIAL
            // A granted mana trigger pays the host's controller, even when the Aura belongs to someone else.
            is AddManaEffect -> TargetPolarity.BENEFICIAL
            is GainLifeEffect -> if (isController(leaf.target)) TargetPolarity.BENEFICIAL else null
            is LoseLifeEffect -> if (isController(leaf.target)) TargetPolarity.HARMFUL else null
            // "At the beginning of your upkeep, this land deals 1 damage to you" (Obsidian Fireheart's
            // blaze grant): damage to the holder's own controller is a curse on that side.
            is DealDamageEffect -> if (isController(leaf.target)) TargetPolarity.HARMFUL else null
            // "At the beginning of each end step, if it's not your turn, take an extra turn after
            // this one" (Lighthouse Chronologist's LEVEL 7+ grant): an extra turn for the holder's
            // controller is theirs to want.
            is TakeExtraTurnEffect -> if (isController(leaf.target)) TargetPolarity.BENEFICIAL else null
            // A token with no other controller named is the ability controller's (Ceremonial
            // Knife's Blood, Infantry Shield's mobilized Warriors).
            is CreateTokenEffect -> if (leaf.controller.let { it == null || isController(it) }) TargetPolarity.BENEFICIAL else null
            is CreatePredefinedTokenEffect -> if (leaf.controller.let { it == null || isController(it) }) TargetPolarity.BENEFICIAL else null
            // "Enchanted creature has '{T}: Create a token that's a copy of this creature, except it
            // has haste'" (Splinter Twin): the copy of the holder is made under the holder's
            // controller — another body of theirs, worth handing to a creature of our own.
            is CreateTokenCopyOfTargetEffect -> TargetPolarity.BENEFICIAL.takeIf { leaf.target == EffectTarget.Self && leaf.controller == null }
            else -> null
        }
    }

    /**
     * What a triggered or activated leaf of an "Enchant player" Aura does to the player it
     * enchants: life lost, damage dealt, or an unless-clause they must pay or suffer from is a
     * curse. Gifts (life, cards) stay unread: Tenuous Truce enchants an opponent yet gives both players
     * cards, and reading it as BENEFICIAL would aim it only at our own side. Null otherwise.
     */
    private fun enchantedPlayerLeafPolarity(leaf: Effect): TargetPolarity? {
        val enchanted = EffectTarget.PlayerRef(Player.EnchantedPlayer)
        return when (leaf) {
            is LoseLifeEffect -> TargetPolarity.HARMFUL.takeIf { leaf.target == enchanted }
            is DealDamageEffect -> TargetPolarity.HARMFUL.takeIf { leaf.target == enchanted }
            is PayOrSufferEffect -> TargetPolarity.HARMFUL.takeIf {
                leaf.player == enchanted &&
                    EffectWalker.payoffLeaves(leaf.suffer).all { enchantedPlayerLeafPolarity(it) == TargetPolarity.HARMFUL }
            }
            else -> null
        }
    }

    /**
     * "Search your library for a Curse card …, put it onto the battlefield attached to that player"
     * (Curse of Misfortunes): a pipeline gathers Curse cards and moves them onto the enchanted
     * player. Every Curse is an Aura aimed at its player's harm, so each such move hurts the host —
     * the enchant slot is cast on the side the Curses will pile onto.
     */
    private fun enchantedPlayerCurseMoves(effect: Effect): List<TargetPolarity> {
        val curses = curseGatherKeys(effect)
        if (curses.isEmpty()) return emptyList()
        val enchanted = EffectTarget.PlayerRef(Player.EnchantedPlayer)
        return EffectWalker.leaves(effect).filterIsInstance<MoveCollectionEffect>()
            .filter { it.from in curses && it.attachTo == enchanted }
            .map { TargetPolarity.HARMFUL }
    }

    /**
     * Pipeline keys holding cards gathered by an exact card name that [definitions] resolves to an
     * Aura (Arachnus Spinner's Arachnus Web), mapped to that Aura — with the selections drawn from them.
     */
    private fun namedAuraGathers(effect: Effect, definitions: CardLookup): Map<String, CardDefinition> {
        // [targetLeaves] opens the controller's own branch choice (Arachnus Spinner's "graveyard
        // and/or library"), where the gather and its move both sit.
        val leaves = targetLeaves(effect)
        val keys = HashMap<String, CardDefinition>()
        for (gather in leaves.filterIsInstance<GatherCardsEffect>()) {
            val filter = when (val source = gather.source) {
                is CardSource.FromZone -> source.filter
                is CardSource.FromMultipleZones -> source.filter
                else -> continue
            }
            val name = filter.cardPredicates.firstNotNullOfOrNull { (it as? CardPredicate.NameEquals)?.name } ?: continue
            val card = definitions(name)?.takeIf { it.script.auraTarget != null } ?: continue
            keys[gather.storeAs] = card
        }
        if (keys.isEmpty()) return keys
        for (select in leaves.filterIsInstance<SelectFromCollectionEffect>()) {
            keys[select.from]?.let { keys[select.storeSelected] = it }
        }
        return keys
    }

    /**
     * The collections [effect]'s pipeline holds Curse cards in: the gather of a search for "a Curse
     * card", and the piles chosen out of it (choosing narrows a pile without changing what it holds).
     */
    private fun curseGatherKeys(effect: Effect): Set<String> {
        val leaves = EffectWalker.leaves(effect)
        val keys = leaves.filterIsInstance<GatherCardsEffect>().filter { gather ->
            val filter = (gather.source as? CardSource.FromZone)?.filter ?: return@filter false
            filter.cardPredicates.any { it == CardPredicate.HasSubtype(Subtype("Curse")) }
        }.mapTo(mutableSetOf()) { it.storeAs }
        if (keys.isEmpty()) return keys
        for (select in leaves.filterIsInstance<SelectFromCollectionEffect>()) {
            if (select.from in keys) keys += select.storeSelected
        }
        return keys
    }

    /**
     * "That player mills two cards" (Curse of the Bloody Tome), "that player exiles two cards from
     * their graveyard" (Curse of Oblivion): a pipeline gathers cards from the enchanted player's
     * library, graveyard or hand and moves them into their graveyard or exile — cards the enchanted
     * player loses, so each such move is a harm to the host. A graveyard-to-graveyard move loses
     * nothing and stays unread.
     */
    private fun enchantedPlayerCardLosses(effect: Effect): List<TargetPolarity> {
        val leaves = EffectWalker.leaves(effect)
        val sourceZones = HashMap<String, Zone>()
        for (gather in leaves.filterIsInstance<GatherCardsEffect>()) {
            when (val source = gather.source) {
                is CardSource.TopOfLibrary ->
                    if (source.player == Player.EnchantedPlayer) sourceZones[gather.storeAs] = Zone.LIBRARY
                is CardSource.FromZone ->
                    if (source.player == Player.EnchantedPlayer && source.zone in LOSABLE_ZONES) sourceZones[gather.storeAs] = source.zone
                else -> Unit
            }
        }
        if (sourceZones.isEmpty()) return emptyList()
        // "Choose two of them" narrows a gathered pile without changing where it came from.
        for (select in leaves.filterIsInstance<SelectFromCollectionEffect>()) {
            sourceZones[select.from]?.let { sourceZones[select.storeSelected] = it }
        }
        return leaves.filterIsInstance<MoveCollectionEffect>().mapNotNull { move ->
            val from = sourceZones[move.from] ?: return@mapNotNull null
            val to = (move.destination as? CardDestination.ToZone)?.zone ?: return@mapNotNull null
            TargetPolarity.HARMFUL.takeIf { (to == Zone.GRAVEYARD || to == Zone.EXILE) && to != from }
        }
    }

    private val LOSABLE_ZONES = setOf(Zone.LIBRARY, Zone.GRAVEYARD, Zone.HAND)

    /**
     * "Whenever a creature deals combat damage to enchanted player, put a +1/+1 counter on that
     * creature" (Curse of Stalked Prey): a reward for whoever hits the enchanted player — their
     * attackers grow, never the enchanted player's own creatures. A curse on the host.
     */
    private fun enchantedPlayerDamageRewardReadings(ability: TriggeredAbility): List<TargetPolarity> {
        val recipient = when (val trigger = ability.trigger) {
            is EventPattern.DealsDamageEvent -> trigger.recipient
            is EventPattern.DamageEvent -> trigger.recipient
            else -> return emptyList()
        }
        if (recipient != Recipient.EnchantedPlayer) return emptyList()
        return EffectWalker.payoffLeaves(ability.effect).filterIsInstance<AddCountersEffect>()
            .filter { it.target == EffectTarget.TriggeringEntity && it.counterType == CounterType.PLUS_ONE_PLUS_ONE }
            .map { TargetPolarity.HARMFUL }
    }

    /**
     * "This Aura deals 2 damage to enchanted artifact's controller" (Gremlin Infestation), "enchanted
     * creature deals 1 damage to its owner" (Enslave): damage or drain aimed at the player controlling
     * or owning the host. That player is whoever the Aura is cast onto the side of, so each such leaf
     * is a harm to the host's slot.
     */
    private fun hostControllerHarms(effect: Effect): List<TargetPolarity> {
        fun hostPlayer(target: EffectTarget): Boolean = when (val player = (target as? EffectTarget.PlayerRef)?.player) {
            is Player.ControllerOf -> player.entity in HOST_TARGETS
            is Player.OwnerOf -> player.entity in HOST_TARGETS
            else -> false
        }
        return EffectWalker.leaves(effect).mapNotNull { leaf ->
            when (leaf) {
                is DealDamageEffect -> TargetPolarity.HARMFUL.takeIf { hostPlayer(leaf.target) }
                is LoseLifeEffect -> TargetPolarity.HARMFUL.takeIf { hostPlayer(leaf.target) }
                else -> null
            }
        }
    }

    /**
     * Whether [filter] names the permanent the source's own host is attached to —
     * `hasAttached(attachedToBySource())`, "the creature enchanted Equipment is attached to"
     * (Artificer's Hex). At most one permanent ever matches.
     */
    internal fun carriesSourceHost(filter: GameObjectFilter): Boolean =
        filter.statePredicates.any {
            it is StatePredicate.HasAttached && StatePredicate.IsAttachedToBySource in it.filter.statePredicates
        }

    /**
     * "If enchanted Equipment is attached to a creature, destroy that creature" (Artificer's Hex):
     * a pipeline gathers the permanent carrying the host ([carriesSourceHost]) and moves it off the
     * battlefield — destroyed, exiled, bounced or tucked. Whoever controls the host loses the
     * creature wearing it, so each such move is a harm to the host's slot.
     */
    private fun hostCarrierHarms(effect: Effect): List<TargetPolarity> {
        val leaves = EffectWalker.leaves(effect)
        val carrierKeys = leaves.filterIsInstance<GatherCardsEffect>()
            .filter { gather -> (gather.source as? CardSource.BattlefieldMatching)?.filter?.let(::carriesSourceHost) == true }
            .mapTo(HashSet()) { it.storeAs }
        if (carrierKeys.isEmpty()) return emptyList()
        return leaves.filterIsInstance<MoveCollectionEffect>()
            .filter { move ->
                move.from in carrierKeys &&
                    (move.destination as? CardDestination.ToZone)?.zone in CARRIER_REMOVAL_ZONES
            }
            .map { TargetPolarity.HARMFUL }
    }

    private val CARRIER_REMOVAL_ZONES = setOf(Zone.GRAVEYARD, Zone.EXILE, Zone.HAND, Zone.LIBRARY)

    /**
     * What an attachment's "whenever enchanted creature deals / is dealt damage" trigger does to
     * the host's side. Its controller there is named off the damage event rather than as
     * "enchanted creature": [EffectTarget.ControllerOfDamageSource] when the host deals the damage
     * (Visions of Brutality's "its controller loses that much life"), the damaged permanent's
     * controller — [Player.TriggeringPlayer] or [EffectTarget.ControllerOfTriggeringEntity] — when
     * it is dealt it (Ragged Veins). Draining or burning that player is a curse on the host. A
     * gain for the attachment's own controller off its host's damage (Spirit Link's "you gain that
     * much life", Curiosity's "you may draw a card") pays off only while the host keeps dealing
     * damage, so it belongs on one of ours.
     */
    private fun hostDamageTriggerReadings(ability: TriggeredAbility): List<TargetPolarity> {
        if (ability.binding != TriggerBinding.ATTACHED) return emptyList()
        val dealsDamage = ability.trigger is EventPattern.DealsDamageEvent
        if (!dealsDamage && ability.trigger !is EventPattern.DamageReceivedEvent) return emptyList()
        fun hostController(target: EffectTarget) = if (dealsDamage) {
            target == EffectTarget.ControllerOfDamageSource
        } else {
            target == EffectTarget.PlayerRef(Player.TriggeringPlayer) || target == EffectTarget.ControllerOfTriggeringEntity
        }
        return EffectWalker.payoffLeaves(ability.effect).mapNotNull { leaf ->
            when (leaf) {
                is CreateTokenEffect -> TargetPolarity.BENEFICIAL.takeIf {
                    leaf.controller?.let(::hostController) == true
                }
                // The enchanted attacker forces the player it hit to sacrifice (Destructive Urge).
                is ForceSacrificeEffect -> TargetPolarity.BENEFICIAL.takeIf {
                    dealsDamage && leaf.target == THAT_PLAYER
                }
                is MoveToZoneEffect -> TargetPolarity.BENEFICIAL.takeIf {
                    val victim = (ability.targetRequirement as? TargetObject)?.filter?.baseFilter?.controllerPredicate
                    dealsDamage && leaf.destination == Zone.GRAVEYARD && leaf.byDestruction &&
                        (leaf.target == EffectTarget.TriggeringEntity ||
                            (leaf.target.isSlot() && victim == ControllerPredicate.ControlledByTriggeringPlayer))
                }
                is LoseLifeEffect -> TargetPolarity.HARMFUL.takeIf { hostController(leaf.target) }
                is DealDamageEffect -> TargetPolarity.HARMFUL.takeIf { hostController(leaf.target) }
                is GainLifeEffect -> TargetPolarity.BENEFICIAL.takeIf {
                    dealsDamage && leaf.target == EffectTarget.Controller
                }
                // So is a card for its controller each time the host hits an opponent (Curiosity,
                // Keen Sense): the draw only comes while one of ours keeps connecting.
                is DrawCardsEffect -> TargetPolarity.BENEFICIAL.takeIf {
                    dealsDamage && leaf.target == EffectTarget.Controller
                }
                else -> null
            }
        }
    }

    /**
     * What an attachment's "when enchanted creature dies" trigger does to the dead host's controller,
     * named [EffectTarget.ControllerOfTriggeringEntity]: burning or draining that player (Creature
     * Bond's "this Aura deals damage equal to that creature's toughness to the creature's
     * controller", Banewasp Affliction's "that creature's controller loses life equal to its
     * toughness") is a curse on the host's side, so the Aura belongs on an opponent's creature —
     * unless a gift beside it makes it that gift's price (Impending Doom).
     */
    private fun hostDeathCurseReadings(ability: TriggeredAbility): List<TargetPolarity> {
        if (ability.binding != TriggerBinding.ATTACHED) return emptyList()
        val dies = ability.trigger as? EventPattern.ZoneChangeEvent ?: return emptyList()
        if (dies.from != Zone.BATTLEFIELD || (dies.to != null && dies.to != Zone.GRAVEYARD)) return emptyList()
        // A leaves trigger binds "that player" to the host's last controller, even if stolen.
        fun hostController(target: EffectTarget) = target == EffectTarget.ControllerOfTriggeringEntity || target == THAT_PLAYER
        return EffectWalker.payoffLeaves(ability.effect).mapNotNull { leaf ->
            when (leaf) {
                is ForceSacrificeEffect -> TargetPolarity.HARMFUL.takeIf { hostController(leaf.target) }
                is LoseLifeEffect -> TargetPolarity.HARMFUL.takeIf { hostController(leaf.target) }
                is DealDamageEffect -> TargetPolarity.HARMFUL.takeIf { hostController(leaf.target) }
                else -> null
            }
        }
    }

    private fun taxesPlayer(leaf: PayOrSufferEffect, player: EffectTarget): Boolean =
        leaf.player == player && EffectWalker.payoffLeaves(leaf.suffer).any {
            (it is DealDamageEffect && it.target == player) || (it is LoseLifeEffect && it.target == player)
        }

    /**
     * What an attachment's "at the beginning of the upkeep of enchanted permanent's controller"
     * trigger does to that player (`Triggers.attached.beginningOf`): the step is the host
     * controller's, bound as [Player.TriggeringPlayer], so burning or draining "that player" is a
     * curse on the host's side — Feedback, Wanderlust, Cursed Land, Power Leak ("this Aura deals 2
     * damage to that player", whatever X they pay to prevent).
     */
    private fun hostStepTriggerReadings(ability: TriggeredAbility): List<TargetPolarity> {
        if (ability.binding != TriggerBinding.ATTACHED || ability.trigger !is EventPattern.StepEvent) return emptyList()
        val thatPlayer = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        return EffectWalker.payoffLeaves(ability.effect).mapNotNull { leaf ->
            when (leaf) {
                is LoseLifeEffect -> TargetPolarity.HARMFUL.takeIf { leaf.target == thatPlayer }
                is PayOrSufferEffect -> TargetPolarity.HARMFUL.takeIf {
                    taxesPlayer(leaf, thatPlayer) || (leaf.player == thatPlayer &&
                        EffectWalker.payoffLeaves(leaf.suffer).any { unpaid ->
                            unpaid is SacrificeTargetEffect && unpaid.target == EffectTarget.TriggeringEntity
                        })
                }
                is DealDamageEffect -> TargetPolarity.HARMFUL.takeIf { leaf.target == thatPlayer }
                else -> null
            }
        }
    }

    /**
     * What an attachment's "whenever enchanted land becomes tapped" trigger does to the host's
     * side (`Triggers.attached.becomesTapped`): the tapped host is the triggering entity, so
     * draining or burning its controller is a tax on using it — Psychic Venom, Contaminated Ground.
     * Milling that player is the same tax (Chronic Flooding's "that land's controller mills three cards"),
     * and so is a poison counter on them (Relic Putrescence's "its controller gets a poison counter").
     * What it does to the triggering entity itself is done to the host ([hostNames]).
     */
    private fun hostTapTriggerReadings(ability: TriggeredAbility): List<TargetPolarity> {
        if (ability.binding != TriggerBinding.ATTACHED || ability.trigger !is EventPattern.TapEvent) return emptyList()
        val hostController = EffectTarget.ControllerOfTriggeringEntity
        return EffectWalker.payoffLeaves(ability.effect).mapNotNull { leaf ->
            when (leaf) {
                is LoseLifeEffect -> TargetPolarity.HARMFUL.takeIf { leaf.target == hostController }
                is PayOrSufferEffect -> TargetPolarity.HARMFUL.takeIf { taxesPlayer(leaf, hostController) }
                is DealDamageEffect -> TargetPolarity.HARMFUL.takeIf { leaf.target == hostController }
                is AddCountersEffect -> TargetPolarity.HARMFUL.takeIf {
                    leaf.counterType == CounterType.POISON && leaf.target == hostController
                }
                is GatherCardsEffect -> TargetPolarity.HARMFUL.takeIf {
                    val top = leaf.source as? CardSource.TopOfLibrary
                    top != null && top.isMill && top.player == Player.ControllerOfTriggeringEntity
                }
                else -> null
            }
        }
    }

    /**
     * What an Aura's "when enchanted creature dies, return that card to the battlefield under its
     * owner's control" trigger (Gift of Immortality) does to its host: the creature comes straight
     * back to whoever owns it, a death undone — a gift on our own creature, wasted on an opponent's.
     * Read off the pipeline that gathers the dying card itself and moves it onto the battlefield
     * under its owner's control.
     *
     * A return under the Aura controller's own control (Unhallowed Pact) serves them on either
     * side: on our creature it undoes the death, on theirs it steals the card when it dies. That
     * reads [TargetPolarity.FLEXIBLE] — both sides stay eligible and simulation picks the host.
     */
    private fun hostDeathReturnReadings(ability: TriggeredAbility): List<TargetPolarity> {
        if (ability.binding != TriggerBinding.ATTACHED) return emptyList()
        val dies = ability.trigger as? EventPattern.ZoneChangeEvent ?: return emptyList()
        if (dies.from != Zone.BATTLEFIELD || dies.to != Zone.GRAVEYARD) return emptyList()
        val leaves = EffectWalker.payoffLeaves(ability.effect)
        val direct = leaves.singleOrNull() as? MoveToZoneEffect
        if (direct?.target == EffectTarget.TriggeringEntity && direct.destination == Zone.BATTLEFIELD &&
            direct.controllerOverride == EffectTarget.Controller
        ) return listOf(TargetPolarity.FLEXIBLE)
        val dyingCard = leaves.filterIsInstance<GatherCardsEffect>()
            .filter { (it.source as? CardSource.Entity)?.entity == EffectTarget.TriggeringEntity }
            .map { it.storeAs }.toSet()
        val returns = leaves.filterIsInstance<MoveCollectionEffect>().filter { move ->
            move.from in dyingCard && (move.destination as? CardDestination.ToZone)?.zone == Zone.BATTLEFIELD
        }
        return when {
            returns.any { it.underOwnersControl } -> listOf(TargetPolarity.BENEFICIAL)
            returns.any { (it.destination as CardDestination.ToZone).player == Player.You } ->
                listOf(TargetPolarity.FLEXIBLE)
            else -> emptyList()
        }
    }

    /**
     * What an Aura's "when enchanted creature dies, you gain X life and draw X cards" trigger (Fruit
     * of the First Tree) does to the host's side: every payoff leaf is a gift to the Aura's own
     * controller, collected when its host dies. On our own creature that death is ours to time — a
     * chump block, a trade, a sacrifice — while an opponent's creature is kept alive by the player
     * who doesn't want us paid, so the slot belongs on one of ours. A death trigger that hurts the
     * host's controller (Creature Bond) or moves the Aura (Angelic Destiny) isn't this shape.
     */
    private fun hostDeathPayoffReadings(ability: TriggeredAbility): List<TargetPolarity> {
        val dies = ability.trigger as? EventPattern.ZoneChangeEvent ?: return emptyList()
        if (dies.from != Zone.BATTLEFIELD || dies.to != Zone.GRAVEYARD) return emptyList()
        // Putting the Aura on our own sacrifice fodder lets us time a separate targeted payoff,
        // whether the trigger watches the Aura itself or the creature dying under it.
        if (ability.binding in setOf(TriggerBinding.SELF, TriggerBinding.ATTACHED) && ability.targetRequirement != null &&
            EffectWalker.payoffLeaves(ability.effect).any {
                (it is MoveToZoneEffect && it.byDestruction && it.target.isSlot()) ||
                    (it is DealDamageEffect && it.target.isSlot()) ||
                    (it is MoveCollectionEffect && it.moveType == MoveType.Discard)
            }
        ) return listOf(TargetPolarity.BENEFICIAL)
        if (ability.binding != TriggerBinding.ATTACHED) return emptyList()
        // Drawing three and discarding one of them still rewards the Aura's controller.
        val leaves = EffectWalker.payoffLeaves(ability.effect)
        val drawsAndDiscards = leaves.filterIsInstance<DrawCardsEffect>().any {
            it.target == EffectTarget.Controller && (it.count as? DynamicAmount.Fixed)?.amount == 3
        } && leaves.filterIsInstance<MoveCollectionEffect>().singleOrNull()?.moveType == MoveType.Discard
        if (!drawsAndDiscards && !servesController(ability.effect) && !servesDeadHostController(ability.effect)) return emptyList()
        return listOf(TargetPolarity.BENEFICIAL)
    }

    private fun returnsAuraAndHost(effect: Effect): Boolean {
        val steps = (effect as? CompositeEffect)?.effects ?: return false
        val host = steps.firstOrNull() as? GatherCardsEffect ?: return false
        if (host.source != CardSource.Entity(EffectTarget.EnchantedCreature)) return false
        val gather = steps.getOrNull(1) as? GatherCardsEffect ?: return false
        val filter = (gather.source as? CardSource.BattlefieldMatching)?.group?.baseFilter ?: return false
        val move = steps.getOrNull(2) as? MoveCollectionEffect ?: return false
        val both = GameObjectFilter.Any.sourceItself() or
            GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(EffectTarget.PipelineTarget(host.storeAs)))
        return filter == both && move.from == gather.storeAs && move.destination == CardDestination.ToZone(Zone.HAND)
    }

    /**
     * Whether every payoff of an attached dies trigger is a gift to the dead host's own controller
     * — "when enchanted creature dies, its controller draws a card" (Fate Foretold), named
     * [EffectTarget.ControllerOfTriggeringEntity]. The card goes to whoever controlled the host, so
     * the Aura is a gift to the host's side and belongs on one of ours, like a payoff for the Aura's
     * controller ([hostDeathPayoffReadings]).
     */
    private fun servesDeadHostController(effect: Effect): Boolean =
        EffectWalker.payoffLeaves(effect).let { leaves ->
            leaves.isNotEmpty() && leaves.all { leaf ->
                when (leaf) {
                    is ForEachEffect -> (leaf.space as? IterationSpace.Players)?.players == Player.TriggeringPlayer &&
                        EffectWalker.payoffLeaves(leaf.body).any { step ->
                            val zone = (step as? GatherCardsEffect)?.source as? CardSource.FromZone
                            step is GatherCardsEffect && step.search && zone?.zone == Zone.LIBRARY && zone.player == Player.You
                        }
                    is DrawCardsEffect -> leaf.target == EffectTarget.ControllerOfTriggeringEntity
                    is GainLifeEffect -> leaf.target == EffectTarget.ControllerOfTriggeringEntity
                    else -> false
                }
            }
        }

    /**
     * An attachment's trigger that makes other permanents copies of its host — "when this Aura enters
     * attached to a creature, each other nontoken creature you control becomes a copy of that
     * creature" (Infinite Reflection): the host is the copy source, left as it is, and the best
     * creature on either side is the one to copy, so the reading is [TargetPolarity.FLEXIBLE].
     */
    private fun hostCopySourceReadings(ability: TriggeredAbility): List<TargetPolarity> =
        EffectWalker.payoffLeaves(ability.effect).mapNotNull { leaf ->
            TargetPolarity.FLEXIBLE.takeIf {
                leaf is EachPermanentBecomesCopyOfTargetEffect && leaf.affected == null &&
                    (leaf.target in HOST_TARGETS || leaf.target == EffectTarget.AttachedToTriggeringPermanent)
            }
        }

    /**
     * An attachment's trigger that only *reads* its host's creature types to pick cards for its
     * controller — "at the beginning of your upkeep, you may look at the top five cards of your
     * library … put a creature card that shares a creature type with enchanted creature from among
     * them onto the battlefield" (Call to the Kindred). The host is left untouched; it names the
     * tribe the controller's own library is built around, which their own creature carries, so the
     * Aura belongs on our side: [TargetPolarity.BENEFICIAL]. So does one that adds mana equal to its
     * host's mana cost (Elemental Resonance): our own costly permanent is the one that stays put for it.
     */
    private fun hostReferenceReadings(ability: TriggeredAbility): List<TargetPolarity> =
        EffectWalker.payoffLeaves(ability.effect).mapNotNull { leaf ->
            TargetPolarity.BENEFICIAL.takeIf {
                (leaf is SelectFromCollectionEffect && sharesTypeWithHost(leaf.filter)) ||
                    (leaf is AddManaEqualToManaCostEffect && leaf.of in HOST_TARGETS)
            }
        }

    private fun sharesTypeWithHost(filter: GameObjectFilter): Boolean =
        filter.cardPredicates.any { it is CardPredicate.SharesCreatureTypeWith && it.entity in HOST_TARGETS } ||
            filter.anyOf.any(::sharesTypeWithHost)

    /**
     * What an attachment's "whenever enchanted creature attacks, you may create a token that's a
     * copy of that creature" trigger (Mirror Mockery) does: the copy arrives on the Aura
     * controller's side, untapped and not attacking, in the middle of the host's attack. On an
     * opponent's attacker it is a blocker made of the very creature coming at us — a deterrent
     * that curses the host's attacks; on our own attacker it only stands beside it. So the slot is
     * aimed at an opponent's creature. A copy made attacking, or for someone else, isn't this shape.
     */
    private fun hostAttackCopyReadings(ability: TriggeredAbility): List<TargetPolarity> {
        if (ability.binding != TriggerBinding.ATTACHED || ability.trigger !is EventPattern.AttackEvent) return emptyList()
        return EffectWalker.payoffLeaves(ability.effect).mapNotNull { leaf ->
            TargetPolarity.HARMFUL.takeIf {
                leaf is CreateTokenCopyOfTargetEffect && leaf.target == EffectTarget.TriggeringEntity &&
                    leaf.controller == null && !leaf.attacking
            }
        }
    }

    /**
     * What an attachment's "whenever enchanted creature blocks, you gain 3 life" trigger (Favor of
     * the Woods) does: every payoff is a gift to the attachment's own controller, collected each
     * time the host blocks. Its controller chooses its blocks, so on our creature we cash it in at
     * will, while an opponent's creature only blocks when that suits them — the slot belongs on one
     * of ours, as a gain off the host's damage does ([hostDamageTriggerReadings]). Attacking is the
     * host controller's choice too, so "whenever enchanted creature attacks or blocks, you gain 4
     * life" (Luminous Wake, an [EventPattern.AnyOf] of the two) reads the same way. When the trigger
     * drains or burns the host's own controller instead (Contaminated Bond, Sinister Possession), it
     * taxes every use of the creature: a curse for an opponent's.
     */
    private fun hostBlockPayoffReadings(ability: TriggeredAbility): List<TargetPolarity> {
        if (ability.binding != TriggerBinding.ATTACHED || !hostChosenCombatEvent(ability.trigger)) return emptyList()
        val taxesHost = EffectWalker.payoffLeaves(ability.effect).any {
            (it is LoseLifeEffect && it.target == EffectTarget.ControllerOfTriggeringEntity) ||
                (it is DealDamageEffect && it.target == EffectTarget.ControllerOfTriggeringEntity)
        }
        return when {
            taxesHost -> listOf(TargetPolarity.HARMFUL)
            servesController(ability.effect) -> listOf(TargetPolarity.BENEFICIAL)
            else -> emptyList()
        }
    }

    /**
     * What an attachment's combat trigger that turns its host into a weapon does: "whenever enchanted
     * creature attacks, it deals 2 damage to any target" (Extra Arms), aimed by the attachment's
     * controller, or "whenever enchanted creature blocks or becomes blocked by a creature, destroy
     * the other creature" (Venom, Infinite Authority), at once or at end of combat. Either makes the
     * host a better fighter for its side, so it belongs on a creature of ours. Destroying both
     * creatures (Dead-Iron Sledge) isn't this shape.
     */
    private fun hostWeaponReadings(ability: TriggeredAbility): List<TargetPolarity> {
        if (ability.binding != TriggerBinding.ATTACHED) return emptyList()
        val armed = when (ability.trigger) {
            is EventPattern.AttackEvent -> EffectWalker.payoffLeaves(ability.effect).any {
                it is DealDamageEffect && it.damageSource in hostNames(ability) && it.target.isSlot()
            }
            is EventPattern.BlocksOrBecomesBlockedByEvent -> destroysCombatPartner(ability.effect)
            else -> false
        }
        return if (armed) listOf(TargetPolarity.BENEFICIAL) else emptyList()
    }

    /** The delayed sweep destroys the watched object's combat partners, leaving it intact. */
    private fun combatPartnerSweepSlot(leaf: Effect, requirements: List<TargetRequirement>): Int? {
        if (leaf !is CreateDelayedTriggerEffect) return null
        val slot = leaf.watchedTarget?.let { slotOf(it, requirements) } ?: return null
        val fired = EffectWalker.firedLeaves(leaf)
        val victims = fired.filterIsInstance<GatherCardsEffect>().filter { gather ->
            val filter = (gather.source as? CardSource.BattlefieldMatching)?.filter ?: return@filter false
            filter.statePredicates.any { it is StatePredicate.BlockPairedWithEntity && it.reference == EffectTarget.TriggeringEntity }
        }
        return slot.takeIf {
            fired.any { move ->
                move is MoveCollectionEffect && move.moveType == MoveType.Destroy && victims.any { it.storeAs == move.from }
            }
        }
    }

    /** Whether [effect], or a delayed trigger it sets up, destroys the triggering entity itself. */
    private fun destroysCombatPartner(effect: Effect, gathered: Set<String> = emptySet()): Boolean {
        val leaves = EffectWalker.leaves(effect)
        val partner = gathered + leaves.filterIsInstance<GatherCardsEffect>()
            .filter { (it.source as? CardSource.Entity)?.entity == EffectTarget.TriggeringEntity }
            .map { it.storeAs }
        return leaves.any { leaf ->
            when (leaf) {
                is MoveToZoneEffect -> leaf.target == EffectTarget.TriggeringEntity && leaf.destination == Zone.GRAVEYARD
                is MoveCollectionEffect -> leaf.from in partner &&
                    (leaf.destination as? CardDestination.ToZone)?.zone == Zone.GRAVEYARD
                is CreateDelayedTriggerEffect -> destroysCombatPartner(leaf.effect, partner)
                else -> false
            }
        }
    }

    /** An attack or block — or any mix of the two — whose host's controller decides whether it happens. */
    private fun hostChosenCombatEvent(trigger: EventPattern): Boolean = when (trigger) {
        is EventPattern.BlockEvent, is EventPattern.AttackEvent -> true
        is EventPattern.AnyOf -> trigger.events.isNotEmpty() && trigger.events.all(::hostChosenCombatEvent)
        else -> false
    }

    /**
     * What an "Enchant player" Aura's "whenever enchanted player casts an instant or sorcery spell,
     * each other player may copy that spell" trigger (Curse of Echoes) does to that player: every
     * other player gets their spell too, with new targets — each copy aimed back at them or their
     * board. Read off a loop over players whose body copies the triggering spell only for players
     * other than the caster, so the enchanted player never shares in it: a curse on the host.
     */
    private fun enchantedPlayerSpellCopyReadings(ability: TriggeredAbility): List<TargetPolarity> {
        val cast = ability.trigger as? EventPattern.SpellCastEvent ?: return emptyList()
        if (cast.player != Player.EnchantedPlayer) return emptyList()
        return EffectWalker.payoffLeaves(ability.effect).filterIsInstance<ForEachEffect>()
            .filter { it.space is IterationSpace.Players && copiesForOthersOnly(it.body) }
            .map { TargetPolarity.HARMFUL }
    }

    /** Whether [effect] copies the triggering spell under an "if that player isn't the caster" gate. */
    private fun copiesForOthersOnly(effect: Effect): Boolean = when (effect) {
        is GatedEffect -> {
            val condition = (effect.gate as? com.wingedsheep.sdk.scripting.effects.Gate.WhenCondition)?.condition
            val skipsCaster = condition is NotCondition && condition.condition ==
                com.wingedsheep.sdk.scripting.conditions.PlayerIs(Player.You, Player.TriggeringPlayer)
            (skipsCaster && copiesTriggeringSpell(effect.then)) || copiesForOthersOnly(effect.then)
        }
        is com.wingedsheep.sdk.scripting.effects.CompositeEffect -> effect.effects.any(::copiesForOthersOnly)
        else -> false
    }

    private fun copiesTriggeringSpell(effect: Effect): Boolean = when (effect) {
        is CopyTargetSpellEffect -> effect.target == EffectTarget.TriggeringEntity
        is GatedEffect -> copiesTriggeringSpell(effect.then)
        is com.wingedsheep.sdk.scripting.effects.CompositeEffect -> effect.effects.any(::copiesTriggeringSpell)
        else -> false
    }

    internal fun staticPolarity(static: StaticAbility): TargetPolarity? =
        enchantedPlayerPolarity(static) ?: hostStaticPolarity(static)

    /**
     * What an "Enchant player" Aura's static does to the player it enchants, read through that
     * player's own actions ("enchanted player can't activate abilities …") or the permanents they
     * control ("creatures enchanted player controls lose all abilities and have base power and
     * toughness 1/1" — Overwhelming Splendor). Null for any static that doesn't name them.
     */
    private fun enchantedPlayerPolarity(static: StaticAbility): TargetPolarity? = when (static) {
        is PlayersCantActivateAbilities -> if (static.affected == Player.EnchantedPlayer) TargetPolarity.HARMFUL else null
        is PlayersCantCastSpells -> TargetPolarity.HARMFUL.takeIf {
            static.affected == Player.EnchantedPlayer || (static.affected as? Player.ControllerOf)?.entity in HOST_TARGETS
        }
        is RestrictSpellsCastPerTurn -> if (static.affected == Player.EnchantedPlayer) TargetPolarity.HARMFUL else null
        is LoseAllAbilities -> if (static.filter.reachesEnchantedPlayer()) TargetPolarity.HARMFUL else null
        is SetBasePowerToughnessStatic ->
            if (static.filter.reachesEnchantedPlayer() && static.shrinksToSmallBase()) TargetPolarity.HARMFUL else null
        // "Creatures enchanted player controls get -1/-1" (Curse of Death's Hold): a shrink with no
        // upside on any of them. A mixed bonus ("+1/-1") stays unread.
        is ModifyStats -> if (static.filter.reachesEnchantedPlayer() && static.powerBonus <= 0 && static.toughnessBonus <= 0 &&
            (static.powerBonus < 0 || static.toughnessBonus < 0)) TargetPolarity.HARMFUL else null
        // "Creatures enchanted player controls attack each combat if able" (Curse of the Nightly
        // Hunt): they lose the choice to hold back, and run into the blockers of whoever cast it.
        is MustAttack -> if (static.filter.reachesEnchantedPlayer()) TargetPolarity.HARMFUL else null
        else -> null
    }

    /** -X/-Y where Y is X capped at the host's toughness minus one (Snowblind). */
    private fun shrinksToOneToughness(stats: GrantDynamicStats): Boolean {
        val power = stats.powerBonus as? DynamicAmount.Multiply ?: return false
        val toughness = stats.toughnessBonus as? DynamicAmount.Multiply ?: return false
        if (power.multiplier != -1 || toughness.multiplier != -1 || AmountSign.of(power.amount) != AmountSign.GAIN) return false
        val cap = toughness.amount as? DynamicAmount.Min ?: return false
        val limit = cap.right as? DynamicAmount.Subtract ?: return false
        val host = limit.left as? DynamicAmount.EntityProperty ?: return false
        return cap.left == power.amount && (host.entity == EffectTarget.AffectedEntity || host.entity in HOST_TARGETS) &&
            host.numericProperty == EntityNumericProperty.Toughness && limit.right == DynamicAmount.Fixed(1)
    }

    private fun hostStaticPolarity(static: StaticAbility): TargetPolarity? = when (static) {
        is com.wingedsheep.sdk.scripting.BlockTax ->
            TargetPolarity.BENEFICIAL.takeIf { static.attackers?.let(::reachesHost) == true }
        is ModifyStats -> if (static.filter.scope != Scope.AttachedTo && static.filter != ENCHANTED_CREATURES_YOU_CONTROL) null
            else statsPolarity(DynamicAmount.Fixed(static.powerBonus), DynamicAmount.Fixed(static.toughnessBonus))
                ?: lastingTradePolarity(static.powerBonus, static.toughnessBonus)
        is GrantKeyword -> if (reachesHost(static.filter) || static.filter == ENCHANTED_CREATURES_YOU_CONTROL)
            keywordPolarity(static.keyword) else null
        // "Enchanted creature loses flying" (Grounded): the grant turned around — taking away a
        // keyword that helps its holder is a curse, taking away defender a gift.
        is RemoveKeywordStatic -> if (!reachesHost(static.filter)) null else keywordPolarity(static.keyword)?.let(::opposite)
        is GrantLandwalkOfChosenType -> if (static.filter.scope != Scope.AttachedTo) null else TargetPolarity.BENEFICIAL
        // "Enchanted land has 'Untap this land during each other player's untap step'" (Urban
        // Burgeoning): the host untaps for its controller on every other turn — a gift to it.
        is GrantStaticAbility -> if (!reachesHost(static.filter)) null else when (static.ability) {
            is UntapSelfDuringOtherUntapSteps -> TargetPolarity.BENEFICIAL
            else -> null
        }
        is CantAttackYou -> TargetPolarity.HARMFUL.takeIf { reachesHost(static.filter) && static.protectedPlayer == Player.You }
        is Goaded -> TargetPolarity.HARMFUL.takeIf { reachesHost(static.filter) }
        is MustBeBlocked -> TargetPolarity.BENEFICIAL.takeIf { static.filter?.scope == Scope.AttachedTo }
        is CantAttack -> if (static.filter.scope != Scope.AttachedTo) null else TargetPolarity.HARMFUL
        is CantBlock -> if (static.filter.scope != Scope.AttachedTo) null else TargetPolarity.HARMFUL
        // "Enchanted creature's activated abilities can't be activated" (Detainment Spell, Arrest's
        // ability half): the host's controller loses every ability it has — the activation lock
        // [CardIntentAnalyzer] reads as neutralizing it, and a curse on whatever wears it.
        is PreventActivatedAbilities ->
            if (StatePredicate.IsAttachedToBySource in static.filter.statePredicates) TargetPolarity.HARMFUL else null
        // "Enchanted creature can't attack unless its controller pays {3}" (Brainwash): a price on
        // the host's every attack. No filter: on an Aura it only ever reads the host. On a creature's
        // own script (Qal Sisma Behemoth) it reads HARMFUL too, which only matters to [cursesHost],
        // and that is consulted for AttachedTo grants — which a bare creature never carries.
        is CantAttackOrBlockUnlessPay -> TargetPolarity.HARMFUL
        is GrantTriggeredAbility -> if (static.filter.scope != Scope.AttachedTo) null else grantedTriggerPolarity(static.ability)
        is GrantWard -> if (static.filter.scope != Scope.AttachedTo) null else TargetPolarity.BENEFICIAL
        is GrantProtection -> if (static.filter.scope != Scope.AttachedTo) null else TargetPolarity.BENEFICIAL
        is GrantProtectionFromCardType -> if (static.filter.scope != Scope.AttachedTo) null else TargetPolarity.BENEFICIAL
        is GrantProtectionFromToGroup -> if (static.filter.scope != Scope.AttachedTo) null else TargetPolarity.BENEFICIAL
        // Protection from the chosen color (Flickering Ward), or from the colors of permanents you
        // control (Pledge of Loyalty): a shield for the host, whatever the quality turns out to be.
        is GrantProtectionFromChosenColorToGroup -> if (static.filter.scope != Scope.AttachedTo) null else TargetPolarity.BENEFICIAL
        is GrantProtectionFromControlledColors -> if (static.filter.scope != Scope.AttachedTo) null else TargetPolarity.BENEFICIAL
        is CantBeBlocked -> if (static.filter.scope != Scope.AttachedTo) null else TargetPolarity.BENEFICIAL
        // "Enchanted creature can't be blocked except by creatures with flying or reach" (Canopy
        // Cover): narrows who may block the host and takes nothing from it — evasion, like CantBeBlocked.
        is com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy ->
            TargetPolarity.BENEFICIAL.takeIf { static.filter.scope == Scope.AttachedTo || static.filter == ENCHANTED_CREATURES_YOU_CONTROL }
        // "Enchanted creature can't be the target of spells or abilities your opponents control"
        // (Canopy Cover): a zone lock scoped to the permanent this Aura is attached to — a shield
        // for the host, like hexproof or shroud. A lock on anything else isn't about the host.
        is CardsInZonesCantBeTargeted ->
            if (Zone.BATTLEFIELD in static.zones && static.spellFilter == null &&
                StatePredicate.IsAttachedToBySource in static.filter.statePredicates
            ) TargetPolarity.BENEFICIAL else null
        // "Enchanted Wall can attack as though it didn't have defender" (Animate Wall): lifts a
        // restriction off the host and takes nothing from it — the static form of the one-turn
        // [CanAttackDespiteDefenderThisTurnEffect], read the same way.
        is CanAttackDespiteDefender -> if (!reachesHost(static.filter)) null else TargetPolarity.BENEFICIAL
        is GrantDynamicStats -> if (static.filter.scope != Scope.AttachedTo) null
            else statsPolarity(static.powerBonus, static.toughnessBonus)
                ?: TargetPolarity.HARMFUL.takeIf { shrinksToOneToughness(static) }
        // An ability only the enchanted permanent's controller can activate, and only when they
        // choose to — Abundant Growth's mana ability, Squirrel Nest's token maker — is theirs to use.
        is GrantActivatedAbility -> if (static.filter.scope != Scope.AttachedTo) null else TargetPolarity.BENEFICIAL
        // "Loses all abilities" (Lignify, Imprisoned in the Moon) is the curse shape.
        is LoseAllAbilities -> if (static.filter.scope != Scope.AttachedTo) null else TargetPolarity.HARMFUL
        // "Enchanted land is an Island" (Sea's Claim, Spreading Seas, Phantasmal Terrain): the land
        // loses its other land types, their colours and its printed abilities (CR 305.7) — colour
        // screw and a stripped utility land on the opponent's side of the table.
        is SetEnchantedLandType, SetEnchantedLandTypeFromChosen -> TargetPolarity.HARMFUL
        // The same overwrite as a group static on the host ("Enchanted land is a Mountain, Forest,
        // and Plains", Lush Growth): one type is Spreading Seas' colour screw, but several basic
        // types tap for several colours — fixing for whoever's land it enchants, a basic only gains.
        // "Loses all land types" (no types, Lithoform Blight) reads through what else it grants.
        is SetLandTypesForGroup -> when {
            !reachesHost(static.filter) || static.landTypes.isEmpty() -> null
            static.landTypes.size == 1 -> TargetPolarity.HARMFUL
            static.landTypes.all { it in Subtype.ALL_BASIC_LAND_TYPES } -> TargetPolarity.BENEFICIAL
            else -> null
        }
        // "Whenever enchanted land is tapped for mana, its controller adds an additional {G}{G}"
        // (Overgrowth, Wild Growth, Fertile Ground): the bonus goes to the land's controller, so
        // it is ramp for whoever's land it enchants. No filter: it only ever reads the host.
        is AdditionalManaOnTap -> TargetPolarity.BENEFICIAL
        // "Enchanted land is every basic land type in addition to its other types" (Nylea's
        // Presence): each added basic land type brings its mana ability with it, so the host's
        // controller can tap it for more colours. Additive only — a land-type change that
        // replaces the land's types is a different static and stays unread here.
        is GrantSubtype -> if (static.filter.scope != Scope.AttachedTo || static.subtype !in Subtype.ALL_BASIC_LAND_TYPES) null
            else TargetPolarity.BENEFICIAL
        is GrantAdditionalTypesToGroup -> TargetPolarity.BENEFICIAL.takeIf {
            static.filter.scope == Scope.AttachedTo && static.addCardTypes.isEmpty() &&
                static.addSubtypes.isNotEmpty() && static.addSubtypes.all { it in Subtype.ALL_BASIC_LAND_TYPES }
        }
        // Control Magic, Annex, Confiscate: the host changes sides.
        ControlEnchantedPermanent -> TargetPolarity.HARMFUL
        // A condition gates the ability without turning it around ("as long as enchanted creature
        // is a Vampire, it gets +2/+2"); rival conditional halves disagree and combine to UNKNOWN.
        is ConditionalStaticAbility -> staticPolarity(static.ability)
        is CompositeStaticAbility -> static.abilities.mapNotNull(::staticPolarity).takeIf { it.isNotEmpty() }?.let(::combine)
        // "Has base power and toughness 1/1" (Cursed Role) shrinks nearly anything it lands on, and
        // a toothless 0/2 (Illusory Wrappings) takes away all it does in combat but block — the
        // line [baseStatsPolarity] draws for the one-shot effect. A larger base is a gift or a
        // curse depending on the creature, so it stays unread.
        is SetBasePowerToughnessStatic -> if (static.filter.scope != Scope.AttachedTo) null
            else baseStatsPolarity(static.power?.let(DynamicAmount::Fixed), static.toughness?.let(DynamicAmount::Fixed))
        else -> null
    }

    /** How an ability names the permanent its source is attached to. */
    private val HOST_TARGETS = setOf(
        EffectTarget.EnchantedCreature, EffectTarget.EquippedCreature, EffectTarget.EnchantedPermanent,
    )

    /**
     * Every name the attachment's triggered [ability] can give its host: [HOST_TARGETS], plus the
     * "it" of a trigger about the host itself — "whenever enchanted creature attacks, it gets
     * +X/+0" (Thunderous Might), "when enchanted creature is dealt damage, destroy it" (Mire
     * Blight). That is the triggering entity, or the damage's source when the host dealt it
     * (Guilty Conscience).
     */
    internal fun hostNames(ability: TriggeredAbility): Set<EffectTarget> = when {
        ability.binding != TriggerBinding.ATTACHED -> HOST_TARGETS
        ability.trigger is EventPattern.DealsDamageEvent -> HOST_TARGETS + EffectTarget.DamageSource
        bindsHostAsTriggering(ability.trigger) -> HOST_TARGETS + EffectTarget.TriggeringEntity
        else -> HOST_TARGETS
    }

    /**
     * Whether an attached trigger's triggering entity is the host. A block filtered by the other
     * creature ("becomes blocked by a Wall") binds that creature, and a dead host is only a card.
     */
    private fun bindsHostAsTriggering(trigger: EventPattern): Boolean = when (trigger) {
        is EventPattern.AttackEvent, is EventPattern.BecomesUnblockedEvent, is EventPattern.TapEvent,
        is EventPattern.UntapEvent, is EventPattern.TurnFaceUpEvent, is EventPattern.DamageReceivedEvent,
        // "At the beginning of enchanted creature's controller's end step, destroy that creature" (Aggression).
        is EventPattern.StepEvent -> true
        is EventPattern.BlockEvent -> trigger.attackerFilter == null
        is EventPattern.BecomesBlockedEvent -> trigger.filter == null || trigger.oncePerCombat
        is EventPattern.AnyOf -> trigger.events.all(::bindsHostAsTriggering)
        else -> false
    }

    private val BENEFICIAL_KEYWORDS = setOf(
        Keyword.BANDING, Keyword.FLANKING,
        Keyword.FLYING, Keyword.MENACE, Keyword.INTIMIDATE, Keyword.FEAR, Keyword.SHADOW,
        Keyword.HORSEMANSHIP, Keyword.SKULK, Keyword.SWAMPWALK, Keyword.FORESTWALK, Keyword.ISLANDWALK,
        Keyword.MOUNTAINWALK, Keyword.PLAINSWALK, Keyword.DESERTWALK, Keyword.FIRST_STRIKE, Keyword.DOUBLE_STRIKE,
        Keyword.TRAMPLE, Keyword.DEATHTOUCH, Keyword.LIFELINK, Keyword.VIGILANCE, Keyword.REACH,
        Keyword.HASTE, Keyword.INDESTRUCTIBLE, Keyword.HEXPROOF, Keyword.SHROUD, Keyword.WARD,
        Keyword.PROTECTION,
        // Damage as -1/-1 counters or poison, a return from death, a copy attacking each other
        // opponent, every creature type for the tribal payoffs (Oko, Lorwyn Liege's +2): none of
        // them costs the creature that gains it anything.
        Keyword.WITHER, Keyword.INFECT, Keyword.PERSIST, Keyword.UNDYING, Keyword.MYRIAD,
        Keyword.CHANGELING,
        // N of every source's damage prevented.
        Keyword.ABSORB,
    )
}

/**
 * The target slot a granted "can't be the target of spells or abilities your opponents control"
 * lock is pinned to (Vines of Vastwood's `IsEntity(<its target>)`, positional or named), or null
 * for any other grant.
 */
private fun pinnedTargetLockSlot(ability: StaticAbility): EffectTarget? {
    val lock = ability as? CardsInZonesCantBeTargeted ?: return null
    if (lock.sourceController != Player.EachOpponent || Zone.BATTLEFIELD !in lock.zones) return null
    return lock.filter.statePredicates.firstNotNullOfOrNull {
        ((it as? StatePredicate.IsEntity)?.reference)
            ?.takeIf { ref -> ref is EffectTarget.ContextTarget || ref is EffectTarget.BoundVariable }
    }
}
