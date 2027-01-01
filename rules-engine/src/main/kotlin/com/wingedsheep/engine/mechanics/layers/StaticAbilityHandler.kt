package com.wingedsheep.engine.mechanics.layers

import com.wingedsheep.engine.state.components.battlefield.GrantsDamageAsThoughSourceHadComponent
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.scripting.predicates.StatePredicate
import com.wingedsheep.sdk.scripting.DamageAsThoughSourceHad
import com.wingedsheep.sdk.scripting.RevealChosenOpponentDraws
import com.wingedsheep.sdk.scripting.SpendManaAsColor
import com.wingedsheep.sdk.scripting.SetColors
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.engine.state.components.battlefield.ManaSpendingGrant
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.components.battlefield.CantBeBlockedWhilePropertyAtMostComponent
import com.wingedsheep.engine.mechanics.targeting.UntargetableByRules
import com.wingedsheep.engine.state.components.battlefield.CantBeTargetedByOpponentAbilitiesComponent
import com.wingedsheep.engine.state.components.battlefield.ClassLevelComponent
import com.wingedsheep.engine.state.components.battlefield.GrantsCantLoseGameComponent
import com.wingedsheep.engine.state.components.battlefield.GrantsCantWinGameComponent
import com.wingedsheep.engine.state.components.battlefield.GrantsCantLoseGameFromLifeComponent
import com.wingedsheep.engine.state.components.battlefield.GrantsControllerHexproofComponent
import com.wingedsheep.engine.state.components.battlefield.GrantsDiscardImmunityComponent
import com.wingedsheep.engine.state.components.battlefield.GrantsSacrificeImmunityComponent
import com.wingedsheep.engine.state.components.battlefield.GrantsControllerProtectionComponent
import com.wingedsheep.engine.state.components.battlefield.GrantsStationUsingToughnessComponent
import com.wingedsheep.engine.state.components.battlefield.ProtectionGrant
import com.wingedsheep.engine.state.components.battlefield.GrantsControllerShroudComponent
import com.wingedsheep.engine.state.components.battlefield.ReplacementEffectSourceComponent
import com.wingedsheep.engine.state.components.battlefield.SuppressesHexproofForGroupComponent
import com.wingedsheep.engine.state.components.battlefield.SuppressesWardForGroupComponent
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.components.identity.GrantsDredgeToGraveyardCardsComponent
import com.wingedsheep.engine.state.components.identity.GrantsMadnessToOwnedCardsComponent
import com.wingedsheep.engine.state.components.identity.RoomFaceStatics
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.scripting.DoubleDamage
import com.wingedsheep.sdk.scripting.ModifyDamageAmount
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.PreventLifeGain
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.CrewSaddleContribution
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.MustBlock
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.MustAttackDefender
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.ZoneScopedStaticAbility
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.conditions.Compare
import com.wingedsheep.sdk.scripting.ControlEnchantedPermanent
import com.wingedsheep.sdk.scripting.EquipAbilitiesAtInstantSpeed
import com.wingedsheep.sdk.scripting.FreeFirstEquipEachTurn
import com.wingedsheep.sdk.scripting.ReduceEquipCost
import com.wingedsheep.sdk.scripting.SetEnchantedLandType
import com.wingedsheep.sdk.scripting.SetEnchantedLandTypeFromChosen
import com.wingedsheep.sdk.scripting.GrantProtection
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.GrantChosenSubtype
import com.wingedsheep.sdk.scripting.IsAllCreatureTypes
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantCardType
import com.wingedsheep.sdk.scripting.RemoveCardType
import com.wingedsheep.sdk.scripting.GrantSupertype
import com.wingedsheep.sdk.scripting.GrantProtectionFromChosenColorToGroup
import com.wingedsheep.sdk.scripting.GrantProtectionFromCardType
import com.wingedsheep.sdk.scripting.GrantProtectionFromControlledColors
import com.wingedsheep.sdk.scripting.GrantProtectionFromLinkedExiledCardTypes
import com.wingedsheep.sdk.scripting.GrantHexproofFromOwnColorsToGroup
import com.wingedsheep.sdk.scripting.GrantHexproofFromToGroup
import com.wingedsheep.sdk.scripting.GrantProtectionFromToGroup
import com.wingedsheep.sdk.scripting.AnimateLandGroup
import com.wingedsheep.sdk.scripting.GrantAdditionalTypesToGroup
import com.wingedsheep.sdk.scripting.SetLandTypesForGroup
import com.wingedsheep.sdk.scripting.GrantColor
import com.wingedsheep.sdk.scripting.GrantChosenColor
import com.wingedsheep.sdk.scripting.CantBeTurnedFaceUp
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.SetName
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.TransformPermanent
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessDynamicStatic
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.engine.handlers.SourceTypeTargeting
import com.wingedsheep.sdk.scripting.CantBeTargetedBy
import com.wingedsheep.sdk.scripting.CantBeTargetedBySourceTypeAbilities
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.CantBeTargetedByOpponentAbilities
import com.wingedsheep.sdk.scripting.CantBeSacrificed
import com.wingedsheep.sdk.scripting.CantReceiveCounters
import com.wingedsheep.sdk.scripting.GrantCantLoseGameFromLife
import com.wingedsheep.sdk.scripting.GrantHexproofToController
import com.wingedsheep.sdk.scripting.GrantCantWinGame
import com.wingedsheep.sdk.scripting.GrantProtectionToController
import com.wingedsheep.sdk.scripting.GrantShroudToController
import com.wingedsheep.sdk.scripting.CompelledAction
import com.wingedsheep.sdk.scripting.OpponentsCantCauseYouTo
import com.wingedsheep.sdk.scripting.StationUsingToughness
import com.wingedsheep.sdk.scripting.AdditionalAttackTriggers
import com.wingedsheep.sdk.scripting.AdditionalCastOrCopyTriggers
import com.wingedsheep.sdk.scripting.AdditionalDamageTriggers
import com.wingedsheep.sdk.scripting.AdditionalLifeGainTriggers
import com.wingedsheep.sdk.scripting.AdditionalDungeonRoomTriggers
import com.wingedsheep.sdk.scripting.AdditionalDeathTriggers
import com.wingedsheep.sdk.scripting.AdditionalETBOrLTBTriggers
import com.wingedsheep.sdk.scripting.AdditionalManaOnSourceTap
import com.wingedsheep.sdk.scripting.AdditionalManaOnTap
import com.wingedsheep.sdk.scripting.AdditionalSourceTriggers
import com.wingedsheep.sdk.scripting.AssignCombatDamageAsUnblocked
import com.wingedsheep.sdk.scripting.AssignDamageEqualToToughness
import com.wingedsheep.sdk.scripting.AttackTax
import com.wingedsheep.sdk.scripting.BlockTax
import com.wingedsheep.sdk.scripting.CantAttackOrBlockUnlessPay
import com.wingedsheep.sdk.scripting.AttackerCountLimit
import com.wingedsheep.sdk.scripting.BlockerCountLimit
import com.wingedsheep.sdk.scripting.CanAttackDespiteDefender
import com.wingedsheep.sdk.scripting.CanBlockAnyNumber
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.CantAttackUnlessCoAttacker
import com.wingedsheep.sdk.scripting.CantBeAttackedBy
import com.wingedsheep.sdk.scripting.CantBeAttackedWhileAttached
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.CantBeBlockedByCreaturesWithLessPower
import com.wingedsheep.sdk.scripting.CantBeBlockedByMoreThan
import com.wingedsheep.sdk.scripting.CantBeBlockedIfCastSpellType
import com.wingedsheep.sdk.scripting.CantBeBlockedIfDefenderControls
import com.wingedsheep.sdk.scripting.CantBeBlockedUnlessDefenderSharesCreatureType
import com.wingedsheep.sdk.scripting.CantBlockCreaturesWithGreaterPower
import com.wingedsheep.sdk.scripting.CantBlockUnless
import com.wingedsheep.sdk.scripting.CantBlockUnlessCoBlocker
import com.wingedsheep.sdk.scripting.CantCastSpellsSharingColorWithLastCast
import com.wingedsheep.sdk.scripting.CastSpellTypesFromTopOfLibrary
import com.wingedsheep.sdk.scripting.DamagePersistsThroughCleanup
import com.wingedsheep.sdk.scripting.DampLandManaProduction
import com.wingedsheep.sdk.scripting.DivideCombatDamageFreely
import com.wingedsheep.sdk.scripting.LoyaltyActivationPermission
import com.wingedsheep.sdk.scripting.GainActivatedAbilitiesOfPermanents
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.HasAllActivatedAbilitiesOfCards
import com.wingedsheep.sdk.scripting.SpendAnyManaTypeForActivatedAbilities
import com.wingedsheep.sdk.scripting.GrantAdditionalLandDrop
import com.wingedsheep.sdk.scripting.GrantAlternativeCastingCost
import com.wingedsheep.sdk.scripting.GrantCantBeCountered
import com.wingedsheep.sdk.scripting.GrantCantLoseGame
import com.wingedsheep.sdk.scripting.GrantFlashToSpellType
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.GrantMayCastFromLinkedExile
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.GrantWarpToCardsInHand
import com.wingedsheep.sdk.scripting.GrantEmergeToOwnSpells
import com.wingedsheep.sdk.scripting.GrantMiracleToCardsInHand
import com.wingedsheep.sdk.scripting.GraveyardCardsHaveCastKeyword
import com.wingedsheep.sdk.scripting.LookAtFaceDownCreatures
import com.wingedsheep.sdk.scripting.LookAtTopOfLibrary
import com.wingedsheep.sdk.scripting.MayCastFromGraveyard
import com.wingedsheep.sdk.scripting.MayCastSelfFromZones
import com.wingedsheep.sdk.scripting.MayCastWithoutPayingManaCost
import com.wingedsheep.sdk.scripting.MayPlayLandsFromGraveyard
import com.wingedsheep.sdk.scripting.MayPlayPermanentsFromGraveyard
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.NoMaximumHandSize
import com.wingedsheep.sdk.scripting.ReduceActivatedAbilityCost
import com.wingedsheep.sdk.scripting.SetMaximumHandSize
import com.wingedsheep.sdk.scripting.NoncombatDamageBonus
import com.wingedsheep.sdk.scripting.OpponentsPlayWithHandsRevealed
import com.wingedsheep.sdk.scripting.OverrideEnchantedLandManaColor
import com.wingedsheep.sdk.scripting.PlayFromTopOfLibrary
import com.wingedsheep.sdk.scripting.PlotFromTopOfLibrary
import com.wingedsheep.sdk.scripting.PlayLandsAndCastFilteredFromTopOfLibrary
import com.wingedsheep.sdk.scripting.PlayersCantActivateAbilities
import com.wingedsheep.sdk.scripting.PlayersCantCastSpells
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.PreventCycling
import com.wingedsheep.sdk.scripting.SuppressZoneChangeTriggers
import com.wingedsheep.sdk.scripting.ConvertEmptyingMana
import com.wingedsheep.sdk.scripting.PreventManaPoolEmptying
import com.wingedsheep.sdk.scripting.RetainUnspentColoredMana
import com.wingedsheep.sdk.scripting.MultiplyManaOnSourceTap
import com.wingedsheep.sdk.scripting.ReplaceLandManaColor
import com.wingedsheep.sdk.scripting.RestrictSpellsCastPerTurn
import com.wingedsheep.sdk.scripting.RevealFirstDrawEachTurn
import com.wingedsheep.sdk.scripting.WinCoinFlips
import com.wingedsheep.sdk.scripting.RevealTopOfLibrary
import com.wingedsheep.sdk.scripting.SuppressTargetingKeywordForGroup
import com.wingedsheep.sdk.scripting.SuppressWardForGroup
import com.wingedsheep.sdk.scripting.UntapDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.UntapFilteredDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.UntapLimitPerStep
import com.wingedsheep.sdk.scripting.SacrificePerManaSymbol
import com.wingedsheep.sdk.scripting.ReplaceUntapWithCounterRemoval
import com.wingedsheep.sdk.scripting.UntapSelfDuringOtherUntapSteps
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.conditions.IsYourTurn
import com.wingedsheep.sdk.scripting.conditions.NotCondition
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordGrantReach
import com.wingedsheep.sdk.scripting.GrantLandwalkOfChosenType
import com.wingedsheep.sdk.scripting.RemoveKeywordStatic
import com.wingedsheep.sdk.scripting.CantBeBlockedWhilePropertyAtMost
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.GrantWard
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.StaticAbility

/**
 * Converts static abilities from card definitions into ContinuousEffectSourceComponent.
 *
 * When a permanent enters the battlefield, this handler checks if it has any static
 * abilities that should generate continuous effects (like "Other creatures you control
 * have flying" or "Other tapped creatures you control have indestructible").
 *
 * These effects are converted to ContinuousEffectData which the StateProjector then
 * uses to calculate the projected game state.
 */
class StaticAbilityHandler(
    private val cardRegistry: CardRegistry
) {
    companion object {
        // Lowering reads the registry only to classify the card names an ability mentions
        // ([nameClassifier]), so a registry-free instance serves callers that have none — the projector.
        private val lowering by lazy { StaticAbilityHandler(CardRegistry()) }

        /**
         * Registry-free [lowerToContinuousEffectData], for [StateProjector] lowering statics a
         * permanent gained at runtime ([com.wingedsheep.engine.event.GrantedStaticAbility]).
         */
        fun lower(staticAbilities: List<StaticAbility>): List<ContinuousEffectData> =
            lowering.lowerToContinuousEffectData(staticAbilities).map { it.notCharacteristicDefining() }

        /** A granted or conditional ability defines no characteristics (CR 604.3a), so it sets power and toughness in layer 7b. */
        private fun ContinuousEffectData.notCharacteristicDefining(): ContinuousEffectData {
            val stats = modification as? Modification.SetPowerToughnessDynamic ?: return this
            return if (stats.characteristicDefining) copy(modification = stats.copy(characteristicDefining = false)) else this
        }

        /**
         * Lower a card's [ZoneScopedStaticAbility]s — the statics that function from a zone other
         * than the battlefield (CR 113.6b) — into the card-intrinsic [ZoneStaticEffectsComponent],
         * keyed by the zone they function from. Null when the card has none (the common case).
         *
         * A wrapped ability is one of the kinds the zone readers understand: a spell-cost
         * modifier ([ModifySpellCost], read by the cost calculator), a layer-projected static
         * (read by the projector; each zone's are grouped exactly as battlefield statics are,
         * CR 613.6, [lowerToContinuousEffectData]), or, in the command zone only, a casting rule
         * ([PlayersCantCastSpells], [SpendAnyManaTypeForSpells], read by the cast permissions).
         * Fails loudly on anything else: those are the only readers, so such an ability would otherwise sit silently inert.
         */
        fun lowerZoneScoped(staticAbilities: List<StaticAbility>): ZoneStaticEffectsComponent? {
            val scoped = staticAbilities.filterIsInstance<ZoneScopedStaticAbility>()
            if (scoped.isEmpty()) return null
            // Stack statics are read from the spell at query time, including copies.
            val zones = scoped.flatMapTo(LinkedHashSet()) { it.activeZones } - com.wingedsheep.sdk.core.Zone.STACK
            if (zones.isEmpty()) return null
            val effects = LinkedHashMap<com.wingedsheep.sdk.core.Zone, List<ContinuousEffectData>>()
            val costModifiers = LinkedHashMap<com.wingedsheep.sdk.core.Zone, List<ModifySpellCost>>()
            var commandZoneRules = emptyList<StaticAbility>()
            for (zone in zones) {
                val (rules, inZone) = scoped.filter { zone in it.activeZones }.map { it.ability }
                    .partition { it is PlayersCantCastSpells || it is com.wingedsheep.sdk.scripting.SpendAnyManaTypeForSpells }
                if (zone == com.wingedsheep.sdk.core.Zone.COMMAND) commandZoneRules = rules
                else check(rules.isEmpty()) {
                    "ZoneScopedStaticAbility wraps '${rules.first().description}', which is only read from the command zone, not $zone"
                }
                val cost = inZone.filterIsInstance<ModifySpellCost>()
                val layered = inZone.filterNot { it is ModifySpellCost }
                cost.forEach { ability ->
                    // The optional-life-payment variant (K'rrik-style "you may pay life") is offered
                    // and charged only from battlefield sources; from another zone it would sit inert.
                    check(ability.optionalLifePayment == null) {
                        "ZoneScopedStaticAbility wraps '${ability.description}', a cost modifier with an " +
                            "optional life payment; that variant is only read from the battlefield, not $zone"
                    }
                }
                layered.forEach { ability ->
                    check(lowering.lowerToContinuousEffectData(listOf(ability))
                        .any { it.modification !is Modification.GrantUnprojectedAbility }) {
                        "ZoneScopedStaticAbility wraps '${ability.description}', which is neither a " +
                            "spell-cost modifier nor lowers to a continuous effect; nothing reads it from $zone"
                    }
                }
                if (layered.isNotEmpty()) effects[zone] = lowering.lowerToContinuousEffectData(layered)
                if (cost.isNotEmpty()) costModifiers[zone] = cost
            }
            return ZoneStaticEffectsComponent(effects, costModifiers, commandZoneRules)
        }
    }

    /**
     * Creates a ContinuousEffectSourceComponent for a permanent if it has any
     * static abilities that should generate continuous effects.
     *
     * @param container The entity's component container
     * @return The updated container with ContinuousEffectSourceComponent, or original if no static abilities
     */
    fun addContinuousEffectComponent(container: ComponentContainer): ComponentContainer {
        val cardComponent = container.get<CardComponent>() ?: return container

        // Get the card definition to access static abilities
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId)
            ?: return addContinuousEffectComponentFromAbilities(container, cardComponent.copyStaticAbilities)

        return addContinuousEffectComponent(container, cardDef)
    }

    /**
     * Creates a ContinuousEffectSourceComponent for a permanent using a CardDefinition directly.
     *
     * @param container The entity's component container
     * @param cardDefinition The card definition with static abilities
     * @return The updated container with ContinuousEffectSourceComponent, or original if no static abilities
     */
    fun addContinuousEffectComponent(
        container: ComponentContainer,
        cardDefinition: CardDefinition
    ): ComponentContainer {
        // A Room's mana cost and colors follow its doors (CR 709.5), so settle them with its abilities.
        val container = com.wingedsheep.engine.mechanics.RoomCharacteristics.settle(container, cardDefinition)
        var result = container

        // Effective static abilities, including class-level abilities and — for a Room permanent —
        // the static abilities of every currently-unlocked face (CR 709.5). Routing through
        // RoomFaceStatics is what lets a Room face's continuous statics project once its door is
        // unlocked; the component is re-baked on later unlocks by RoomDoorUnlocker.
        // A printed "[this] is also a [subtype]" is a CDA already folded into the entity's own type
        // line ([CardDefinition.selfDefinedSubtypes], CR 604.3), so it isn't projected again as a
        // timestamped layer-4 effect — CDAs apply before every other effect in their layer.
        // A printed "[this] is all colors" is folded into the card's own colors the same way
        // ([CardDefinition.selfDefinedColors]); projecting it again with the permanent's timestamp
        // would wrongly override an older "all creatures are black" (CR 613.3: CDAs apply first).
        val foldedCdas = cardDefinition.selfDefinedSubtypes
        val foldsColorCda = cardDefinition.selfDefinedColors != null
        val allStaticAbilities = RoomFaceStatics.printedStaticAbilities(container, cardDefinition)
            .filterNot { it is GrantSubtype && it.filter == GroupFilter.source() && com.wingedsheep.sdk.core.Subtype(it.subtype) in foldedCdas }
            .filterNot { foldsColorCda && it is com.wingedsheep.sdk.scripting.SetColors && it.isSelfColorShape } +
            container.get<CardComponent>()?.copyStaticAbilities.orEmpty() +
            printedBandsWithOther(cardDefinition)

        val sharing = allStaticAbilities.filterIsInstance<com.wingedsheep.sdk.scripting.ShareStickerAbilities>().firstOrNull()
        result = if (sharing != null) result.with(
            com.wingedsheep.engine.state.components.identity.StickerSharingComponent(sharing.equippedCreature)
        ) else result.without<com.wingedsheep.engine.state.components.identity.StickerSharingComponent>()

        val spending = mutableListOf<ManaSpendingGrant>()
        fun collectSpending(ability: StaticAbility, conditions: List<Condition> = emptyList()) {
            when (ability) {
                is SpendManaAsColor -> spending.add(
                    ManaSpendingGrant(ability, conditions)
                )
                is ConditionalStaticAbility -> collectSpending(ability.ability, conditions + ability.condition)
                is CompositeStaticAbility -> ability.abilities.forEach { collectSpending(it, conditions) }
                else -> Unit
            }
        }
        allStaticAbilities.forEach { collectSpending(it) }
        val card = result.get<CardComponent>()
        if (card != null && card.manaSpendingGrants != spending) {
            result = result.with(card.copy(manaSpendingGrants = spending.toList()))
        }

        // Convert static abilities to continuous effect data, tagging each ability's effects with
        // a shared group id when it touches more than one layer (CR 613.6 — see toGroupedEffectData).
        val effectsData = allStaticAbilities.toGroupedEffectData()

        if (effectsData.isNotEmpty()) {
            result = result.with(ContinuousEffectSourceComponent(effectsData))
        }

        // Marker components for the grants that live outside the layer system (see
        // [ControllerGrantMarker]). Every one of these goes through controllerGrant<A>(), which
        // matches the ability bare *or* behind an "as long as …" gate and carries the condition
        // onto the marker for readers to re-evaluate. A bare `any { it is A }` here would make a
        // gated grant silently inert.
        allStaticAbilities.controllerGrant<GrantShroudToController>()?.let {
            result = result.with(GrantsControllerShroudComponent(it.condition))
        }
        allStaticAbilities.controllerGrant<GrantHexproofToController>()?.let {
            result = result.with(GrantsControllerHexproofComponent(it.condition))
        }
        // One marker per compelled action. An ungated grant wins over a gated one (as
        // controllerGrant does); otherwise the first gated grant naming the action supplies the gate.
        val compelledGrants = allStaticAbilities.controllerGrants<OpponentsCantCauseYouTo>()
        fun compelledGate(action: CompelledAction): ControllerGrant? {
            val naming = compelledGrants.filter { (ability, _) -> action in ability.actions }
            if (naming.isEmpty()) return null
            return ControllerGrant(naming.firstOrNull { it.second == null }?.second ?: naming.first().second)
        }
        compelledGate(CompelledAction.SACRIFICE)?.let { result = result.with(GrantsSacrificeImmunityComponent(it.condition)) }
        compelledGate(CompelledAction.DISCARD)?.let { result = result.with(GrantsDiscardImmunityComponent(it.condition)) }
        // One marker per scope-bearing grant: a bare instance wins over a gated one, as in
        // controllerGrant; the marker keeps the instance's scope ("you" / "your opponents").
        allStaticAbilities.controllerGrants<GrantCantLoseGame>().preferBare()?.let { (ability, condition) ->
            result = result.with(GrantsCantLoseGameComponent(condition, ability.affected))
        }
        allStaticAbilities.controllerGrants<GrantCantWinGame>().preferBare()?.let { (ability, condition) ->
            result = result.with(GrantsCantWinGameComponent(condition, ability.affected))
        }
        allStaticAbilities.controllerGrant<GrantCantLoseGameFromLife>()?.let {
            result = result.with(GrantsCantLoseGameFromLifeComponent(it.condition))
        }
        // One marker per permanent, from its first instance (a bare one preferred): no card prints two.
        allStaticAbilities.controllerGrants<DamageAsThoughSourceHad>().preferBare()?.let { (ability, condition) ->
            result = result.with(GrantsDamageAsThoughSourceHadComponent(ability.keyword, ability.recipients, condition))
        }
        allStaticAbilities.controllerGrant<StationUsingToughness>()?.let {
            result = result.with(GrantsStationUsingToughnessComponent(it.condition))
        }
        allStaticAbilities.controllerGrant<CantBeTargetedByOpponentAbilities>()?.let {
            result = result.with(CantBeTargetedByOpponentAbilitiesComponent(it.condition))
        }

        // "Players can't pay life to cast spells or activate abilities" (Karn's Sylex) — read by
        // GameState.canPayLife. Bare only: see ForbidsLifePaymentForCostsComponent.
        allStaticAbilities.filterIsInstance<com.wingedsheep.sdk.scripting.PlayersCantPayLifeForCosts>()
            .firstOrNull()?.let {
                result = result.with(
                    com.wingedsheep.engine.state.components.battlefield.ForbidsLifePaymentForCostsComponent(it.excludeManaAbilities)
                )
            }

        // "Players can't search libraries" (Stranglehold, Ashiok) — read by LibrarySearchRestrictions.
        allStaticAbilities.filterIsInstance<com.wingedsheep.sdk.scripting.PlayersCantSearchLibraries>()
            .takeIf { it.isNotEmpty() }?.let {
                result = result.with(
                    com.wingedsheep.engine.state.components.battlefield.ForbidsLibrarySearchComponent(it)
                )
            }

        // "Players can't get counters" (Solemnity) — read by GameState.cantGetCounters.
        allStaticAbilities.filterIsInstance<com.wingedsheep.sdk.scripting.PlayersCantGetCounters>()
            .takeIf { it.isNotEmpty() }?.let {
                result = result.with(
                    com.wingedsheep.engine.state.components.battlefield.ForbidsPlayerCountersComponent(it)
                )
            }

        // "You can't lose life" (Platinum Emperion) — read by GameState.isLifeLossLocked.
        allStaticAbilities.filterIsInstance<com.wingedsheep.sdk.scripting.PlayersCantLoseLife>()
            .takeIf { it.isNotEmpty() }?.let {
                result = result.with(
                    com.wingedsheep.engine.state.components.battlefield.ForbidsLifeLossComponent(it)
                )
            }

        // "You control your opponents while they're searching their libraries" (Opposition Agent) —
        // read by LibrarySearchControl.
        if (allStaticAbilities.any { it is com.wingedsheep.sdk.scripting.ControlOpponentsLibrarySearches }) {
            result = result.with(com.wingedsheep.engine.state.components.battlefield.ControlsOpponentsLibrarySearchesComponent)
        }

        // "Your devotion to each color … is increased by one" (Altar of the Pantheon) — read where
        // devotion is counted. A marker, not a layer effect: the gods read devotion in Layer 4.
        allStaticAbilities.filterIsInstance<com.wingedsheep.sdk.scripting.ModifyDevotion>()
            .sumOf { it.amount }.takeIf { it != 0 }?.let {
                result = result.with(com.wingedsheep.engine.state.components.battlefield.IncreasesDevotionComponent(it))
            }

        // Global Layer 3 color-word change (Swirl the Mists): read by TextChanges, which scans the
        // battlefield for this marker and reads the source's chosen color live.
        if (allStaticAbilities.any { it is com.wingedsheep.sdk.scripting.ChangeAllColorWordsToChosenColor }) {
            result = result.with(com.wingedsheep.engine.state.components.identity.ChangesAllColorWordsComponent)
        }

        // Player-level protection is the one grant gated *per scope* rather than per permanent: a
        // card may carry several GrantProtectionToController abilities and gate them
        // independently, so each keeps its own condition rather than collapsing to one marker.
        val protectionGrants = allStaticAbilities.controllerGrants<GrantProtectionToController>()
            .map { (ability, condition) -> ProtectionGrant(ability.scope, condition) }
        if (protectionGrants.isNotEmpty()) {
            result = result.with(GrantsControllerProtectionComponent(protectionGrants))
        }

        // Add component for the power/toughness-gated evasion (Tetsuko Umezawa's "creatures you
        // control with power or toughness N or less can't be blocked", Stature, Size Shifter's
        // self-scoped "if her power is 1 or less"). Kept out of the layer system on purpose — see
        // CantBeBlockedWhilePropertyAtMost: the gate reads Layer 7 stats, so it is resolved in a
        // post-layer projector pass rather than as a Layer 6 grant.
        // One component per permanent, so only the first such ability is carried. No printed card
        // has two, and a second would have to differ in threshold or scope to matter; widen the
        // component to a list if one ever ships.
        val propertyEvasion = allStaticAbilities
            .filterIsInstance<CantBeBlockedWhilePropertyAtMost>()
            .firstOrNull()
        if (propertyEvasion != null) {
            result = result.with(
                CantBeBlockedWhilePropertyAtMostComponent(
                    maxValue = propertyEvasion.maxValue,
                    checkPower = EntityNumericProperty.Power in propertyEvasion.properties,
                    checkToughness = EntityNumericProperty.Toughness in propertyEvasion.properties,
                    affects = convertGroupFilter(propertyEvasion.filter)
                )
            )
        }

        // Add component for "permanents matching filter (and the named players) can be targeted as
        // though they didn't have hexproof / shroud"
        val suppressTargeting = allStaticAbilities
            .filterIsInstance<com.wingedsheep.sdk.scripting.SuppressTargetingKeywordForGroup>()
        if (suppressTargeting.isNotEmpty()) {
            val (hexproof, shroud) = suppressTargeting.partition { it.keyword == Keyword.HEXPROOF }
            result = result.with(
                SuppressesHexproofForGroupComponent(
                    filters = hexproof.map { it.filter },
                    players = hexproof.mapNotNull { it.players },
                    shroudFilters = shroud.map { it.filter }
                )
            )
        }

        // Add component for "each [filter] card you own that isn't on the battlefield has madness"
        // (Falkenrath Gorger) — read off the permanent by MadnessGrants at discard time.
        val madnessGrantFilters = allStaticAbilities
            .filterIsInstance<com.wingedsheep.sdk.scripting.GrantMadnessToOwnedCards>()
            .map { it.filter }
        if (madnessGrantFilters.isNotEmpty()) {
            result = result.with(GrantsMadnessToOwnedCardsComponent(madnessGrantFilters))
        }

        // Add component for "[filter] cards in your graveyard have dredge N" (The Necrobloom) —
        // read off the permanent by DredgeReplacements at draw time.
        val dredgeGrants = allStaticAbilities
            .filterIsInstance<com.wingedsheep.sdk.scripting.GraveyardCardsHaveDredge>()
        if (dredgeGrants.isNotEmpty()) {
            result = result.with(GrantsDredgeToGraveyardCardsComponent(dredgeGrants))
        }

        // Add component for "ward abilities of creatures matching filter don't trigger"
        val suppressWardFilters = allStaticAbilities
            .filterIsInstance<com.wingedsheep.sdk.scripting.SuppressWardForGroup>()
            .map { it.filter }
        if (suppressWardFilters.isNotEmpty()) {
            result = result.with(SuppressesWardForGroupComponent(suppressWardFilters))
        }

        return result
    }

    /**
     * A printed "bands with other [quality]" (CR 702.22b — Old Fogey) has no [com.wingedsheep.sdk.core.Keyword]
     * constant for the base keyword set to carry, so it projects the way a granted one does: as the
     * permanent's own `GrantKeyword(ability, source)`. Removal (CR 702.22b's "loses banding", Shelkin
     * Brownie's "loses all 'bands with other' abilities") and losing all abilities then strip it
     * exactly as they strip a granted one.
     */
    private fun printedBandsWithOther(cardDefinition: CardDefinition): List<StaticAbility> =
        cardDefinition.keywordAbilities
            .filterIsInstance<com.wingedsheep.sdk.scripting.KeywordAbility.BandsWithOther>()
            .map {
                com.wingedsheep.sdk.scripting.GrantKeyword(
                    it, com.wingedsheep.sdk.scripting.filters.unified.GroupFilter.source()
                )
            }

    /**
     * A controller-granting static ability that is present on the permanent, together with the
     * "as long as …" gate it sits behind ([condition] `null` when the grant is unconditional).
     */
    private data class ControllerGrant(val condition: Condition?)

    /**
     * Find a controller-granting static ability [A], whether written bare or wrapped in a
     * [ConditionalStaticAbility], returning `null` when the card doesn't have it at all.
     *
     * Controller grants ("you have hexproof", "you have shroud", …) are stamped as marker
     * components once, as the permanent enters, rather than projected each pass — so a gate on one
     * cannot be resolved at stamp time and has to travel on the marker to be re-evaluated on every
     * read. Matching only the bare type, as this used to, made a gated grant *silently inert*: the
     * marker was never stamped and the ability did nothing at all rather than switching on and off.
     *
     * A bare grant wins over a gated one if a card somehow carries both, and only the first gated
     * grant is taken — no printed card has two, and a second would need a different condition to
     * mean anything. Use [controllerGrants] instead for the grants where a card legitimately
     * carries several, each with its own gate.
     *
     * **Every** [com.wingedsheep.engine.state.components.battlefield.ControllerGrantMarker] is
     * stamped through this helper (or [controllerGrants]); `ConditionalControllerGrantsTest` fails
     * the build if a new one regresses to a bare type check.
     */
    private inline fun <reified A : StaticAbility> List<StaticAbility>.controllerGrant(): ControllerGrant? =
        when {
            any { it is A } -> ControllerGrant(condition = null)
            else -> filterIsInstance<ConditionalStaticAbility>()
                .firstOrNull { it.ability is A }
                ?.let { ControllerGrant(it.condition) }
        }

    /** The bare grant if there is one, else the first gated one — [controllerGrant]'s precedence. */
    private fun <A> List<Pair<A, Condition?>>.preferBare(): Pair<A, Condition?>? =
        firstOrNull { it.second == null } ?: firstOrNull()

    /**
     * Every static ability of type [A] the permanent carries, each paired with the gate it sits
     * behind (`null` when written bare) — the many-per-card counterpart of [controllerGrant], for
     * grants that stack rather than collapsing into a single marker
     * ([GrantProtectionToController]: "you have protection from red, and from blue as long as you
     * control an Island" is two abilities with two different gates).
     */
    private inline fun <reified A : StaticAbility> List<StaticAbility>.controllerGrants(): List<Pair<A, Condition?>> =
        mapNotNull { ability ->
            when {
                ability is A -> ability to null
                ability is ConditionalStaticAbility ->
                    (ability.ability as? A)?.let { it to ability.condition }
                else -> null
            }
        }

    /**
     * Add continuous effect component from a list of static abilities directly.
     * Used for tokens with static abilities that don't have a CardDefinition.
     */
    fun addContinuousEffectComponentFromAbilities(
        container: ComponentContainer,
        staticAbilities: List<StaticAbility>
    ): ComponentContainer {
        val effectsData = lowerToContinuousEffectData(staticAbilities)
        return if (effectsData.isNotEmpty()) container.with(ContinuousEffectSourceComponent(effectsData))
        else container
    }

    /**
     * Lower a list of static abilities to the [ContinuousEffectData] the projector consumes,
     * without touching any container. The pure half of
     * [addContinuousEffectComponentFromAbilities], for callers that need to *append* to a
     * permanent's existing [ContinuousEffectSourceComponent] rather than replace it — a resolved
     * effect handing a permanent a new static ability it keeps for as long as it stays on the
     * battlefield (`BecomeArtifactEffect.grantedStaticAbilities`: The Irencrag gaining "Equipped
     * creature gets +3/+3"). Multi-layer abilities are group-tagged exactly as they are when baked
     * from a card definition (CR 613.6 — see [toGroupedEffectData]).
     */
    fun lowerToContinuousEffectData(staticAbilities: List<StaticAbility>): List<ContinuousEffectData> =
        staticAbilities.toGroupedEffectData()

    /**
     * Lower a list of static abilities to [ContinuousEffectData], stamping every effect that comes
     * from the *same* multi-layer ability with a shared [ContinuousEffectData.groupId] (CR 613.6).
     *
     * An ability that lowers to more than one effect (an animate/transform ability, a
     * [com.wingedsheep.sdk.scripting.CompositeStaticAbility], Blood Moon's type+ability pair, ...)
     * is one continuous effect spanning multiple layers: each affected-object set it names must be
     * locked in at the first layer that uses it and reused in the rest, and it keeps applying even if the ability is
     * removed mid-sequence. The shared groupId lets [StateProjector] enforce that. Single-effect
     * abilities need no grouping and keep a null groupId. The id is the ability's index in this
     * list — stable and unique per source permanent (the lock key also includes the source id, so
     * ids never collide across permanents).
     */
    private fun List<StaticAbility>.toGroupedEffectData(): List<ContinuousEffectData> =
        flatMapIndexed { index, ability ->
            val effects = convertStaticAbilities(ability.applyTextReplacement(nameClassifier))
            if (effects.size > 1) effects.map { it.copy(groupId = "g$index") } else effects
        }

    /** Marks the names of nonlegendary creature cards, which the registry-free projector can't look up. */
    private val nameClassifier = object : com.wingedsheep.sdk.scripting.text.TextReplacer {
        override fun replaceCreatureType(subtype: String) = subtype
        override fun replaceSubtype(subtype: com.wingedsheep.sdk.core.Subtype) = subtype
        override fun replaceColor(color: com.wingedsheep.sdk.core.Color) = color
        override fun replaceName(predicate: CardPredicate.NameEquals): CardPredicate.NameEquals {
            val type = cardRegistry.getCard(predicate.name)?.typeLine ?: return predicate
            return if (type.isCreature && !type.isLegendary) predicate.copy(nonlegendaryCreatureName = true) else predicate
        }
    }

    /**
     * Convert a static ability to a list of ContinuousEffectData.
     * Most abilities produce a single effect, but some (like AnimateLandGroup) produce multiple.
     */
    private fun convertStaticAbilities(ability: StaticAbility): List<ContinuousEffectData> {
        return when (ability) {
            is AnimateLandGroup -> convertAnimateLandGroup(ability)
            is GrantAdditionalTypesToGroup -> convertGrantAdditionalTypesToGroup(ability)
            is SetLandTypesForGroup -> convertSetLandTypesForGroup(ability)
            // "Enchanted land is an [type]" / "... is the chosen type" (CR 305.7): Layer 4 replaces
            // every land subtype; Layer 6 strips the land's rules-text abilities, keeping granted
            // ones. The chosen type is resolved at projection time from the Aura's CastChoicesComponent.
            is SetEnchantedLandType -> enchantedLandTypeEffects(Modification.SetBasicLandTypes(setOf(ability.landType)))
            is SetEnchantedLandTypeFromChosen -> enchantedLandTypeEffects(Modification.SetBasicLandTypesFromChosen)
            is TransformPermanent -> convertTransformPermanent(ability)
            // A CompositeStaticAbility is one printed ability whose single effect spans several
            // layers (CR 613.6): flatten its component abilities. The shared groupId is stamped by
            // toGroupedEffectData at the call site, so parts with the same filter lock one affected set.
            is CompositeStaticAbility -> ability.abilities.flatMap { convertStaticAbilities(it) }
            // A ConditionalStaticAbility wrapping a multi-effect ability (e.g. TransformPermanent)
            // must lower through the plural converter too, then gate every resulting effect on the
            // condition — otherwise the singular path returns null and the whole gated ability is
            // silently dropped (Enduring's "becomes an enchantment" return).
            is ConditionalStaticAbility ->
                convertStaticAbilities(ability.ability).map { it.notCharacteristicDefining().copy(sourceCondition = ability.condition) }
            // Functions only outside the battlefield (CR 113.6b) — never part of a permanent's
            // battlefield statics. Lowered separately by [lowerZoneScoped] into a card-intrinsic
            // ZoneStaticEffectsComponent that the projector and cost calculator read off the zone.
            is ZoneScopedStaticAbility -> emptyList()
            else -> listOfNotNull(convertStaticAbility(ability))
        }
    }

    /**
     * Convert AnimateLandGroup to multiple continuous effects across layers.
     * "Forests you control are 1/1 green Elf creatures that are still lands."
     */
    private fun convertAnimateLandGroup(ability: AnimateLandGroup): List<ContinuousEffectData> {
        val filter = convertGroupFilter(ability.filter)
        val effects = mutableListOf<ContinuousEffectData>()

        // Layer 4 (TYPE): Add "Creature" type
        effects.add(ContinuousEffectData(
            modification = Modification.AddType("CREATURE"),
            affectsFilter = filter
        ))

        // Layer 4 (TYPE): Add creature subtypes (e.g., "Elf")
        for (subtype in ability.creatureSubtypes) {
            effects.add(ContinuousEffectData(
                modification = Modification.AddSubtype(subtype),
                affectsFilter = filter
            ))
        }

        // Layer 5 (COLOR): Set colors (e.g., GREEN); a new color replaces the old ones (CR 105.3)
        if (ability.colors.isNotEmpty()) {
            effects.add(ContinuousEffectData(
                modification = Modification.ChangeColor(ability.colors.map { it.name }.toSet()),
                affectsFilter = filter
            ))
        }

        // Layer 7b (POWER_TOUGHNESS, SET_VALUES): Set P/T
        effects.add(ContinuousEffectData(
            modification = Modification.SetPowerToughness(ability.power, ability.toughness),
            affectsFilter = filter
        ))

        return effects
    }

    /**
     * Convert GrantAdditionalTypesToGroup to multiple Layer 4 continuous effects.
     * "Other creatures are Food artifacts in addition to their other types."
     */
    private fun convertGrantAdditionalTypesToGroup(ability: GrantAdditionalTypesToGroup): List<ContinuousEffectData> {
        val filter = convertGroupFilter(ability.filter)
        val effects = mutableListOf<ContinuousEffectData>()

        for (cardType in ability.addCardTypes) {
            effects.add(ContinuousEffectData(
                modification = Modification.AddType(cardType),
                affectsFilter = filter
            ))
        }

        // All five together are "every basic land type", which prints none of them.
        val unprinted = Subtype.ALL_BASIC_LAND_TYPES.takeIf(ability.addSubtypes::containsAll).orEmpty()
        for (subtype in ability.addSubtypes) {
            effects.add(ContinuousEffectData(
                modification = Modification.AddSubtype(subtype, fixedWord = subtype in unprinted),
                affectsFilter = filter
            ))
        }

        return effects
    }

    /**
     * "Enchanted land is an [type]" / "is the chosen type" (CR 305.7): Layer 4 [setTypes] replaces
     * the enchanted land's land types; Layer 6 strips its rules-text abilities, keeping granted ones.
     */
    private fun enchantedLandTypeEffects(setTypes: Modification): List<ContinuousEffectData> = listOf(
        ContinuousEffectData(modification = setTypes, affectsFilter = AffectsFilter.AttachedPermanent),
        ContinuousEffectData(
            modification = Modification.RemoveAllAbilities(rulesTextOnly = true),
            affectsFilter = AffectsFilter.AttachedPermanent
        ),
    )

    /**
     * Convert SetLandTypesForGroup to two continuous effects, realizing CR 305.7 for a whole
     * group of lands (Blood Moon / Magus of the Moon / Zhao's "nonbasic lands are Mountains").
     * - Layer 4 (TYPE): SetBasicLandTypes replaces every old land type (CR 205.3i) with the new ones.
     * - Layer 6 (ABILITY): a rules-text RemoveAllAbilities strips the lands' printed abilities and
     *   keeps those other effects grant (Chromatic Lantern under Blood Moon). The new type's
     *   intrinsic mana ability (Mountain → "{T}: Add {R}") is derived from the projected subtypes
     *   by IntrinsicManaAbilities and survives the ability suppression, so the lands still tap for
     *   the appropriate color.
     */
    private fun convertSetLandTypesForGroup(ability: SetLandTypesForGroup): List<ContinuousEffectData> {
        val filter = convertGroupFilter(ability.filter)
        return listOf(
            ContinuousEffectData(
                modification = Modification.SetBasicLandTypes(ability.landTypes, ability.fixedWord),
                affectsFilter = filter
            ),
            // Setting basic land types strips only rules-text abilities (CR 305.7); the empty set
            // is Lithoform Blight's explicit "loses all land types and abilities", a timestamped
            // removal that also takes abilities granted before it.
            ContinuousEffectData(
                modification = Modification.RemoveAllAbilities(rulesTextOnly = ability.landTypes.isNotEmpty()),
                affectsFilter = filter
            ),
        )
    }

    /**
     * Convert TransformPermanent to multiple continuous effects across layers.
     * "Enchanted permanent is a colorless Food artifact..."
     */
    private fun convertTransformPermanent(ability: TransformPermanent): List<ContinuousEffectData> {
        val filter = convertGroupFilter(ability.filter)
        val effects = mutableListOf<ContinuousEffectData>()

        // Layer 3 (TEXT): Set name (CR 612.8 — overwrites any existing name)
        val newName = ability.setName
        if (newName != null) {
            effects.add(ContinuousEffectData(
                modification = Modification.SetName(newName),
                affectsFilter = filter
            ))
        }

        // Layer 4 (TYPE): Set card types (replaces all existing)
        if (ability.setCardTypes.isNotEmpty()) {
            effects.add(ContinuousEffectData(
                modification = Modification.SetCardTypes(ability.setCardTypes),
                affectsFilter = filter
            ))
        }

        // Layer 4 (TYPE): Set subtypes (replaces all existing). A non-empty set replaces all
        // subtypes; clearSubtypes replaces them with the empty set ("has no subtypes").
        if (ability.setSubtypes.isNotEmpty() || ability.clearSubtypes) {
            effects.add(ContinuousEffectData(
                modification = Modification.SetAllSubtypes(ability.setSubtypes),
                affectsFilter = filter
            ))
        }

        // Layer 4 (TYPE): "is a [creature type]" — replace only the creature types (CR 205.1a).
        if (ability.setCreatureSubtypes.isNotEmpty() || ability.clearCreatureSubtypes) {
            effects.add(ContinuousEffectData(
                modification = Modification.SetCreatureSubtypes(ability.setCreatureSubtypes),
                affectsFilter = filter
            ))
        }

        // Layer 5 (COLOR): Set colors (empty set = colorless)
        val colors = ability.setColors
        if (colors != null) {
            effects.add(ContinuousEffectData(
                modification = Modification.ChangeColor(colors.map { it.name }.toSet()),
                affectsFilter = filter
            ))
        }

        return effects
    }

    /**
     * Convert a static ability to ContinuousEffectData.
     *
     * @param ability The static ability to convert
     * @return The continuous effect data, or null if this ability type isn't supported yet
     */
    private fun convertStaticAbility(ability: StaticAbility): ContinuousEffectData? {
        return when (ability) {
            com.wingedsheep.sdk.scripting.GrantStickerKicker -> ContinuousEffectData(
                modification = Modification.GrantStaticAbility(ability), affectsFilter = AffectsFilter.Self,
            )
            is com.wingedsheep.sdk.scripting.ShareStickerAbilities -> null
            is ModifySpellCost -> if (ability.optionalLifePayment != null) ContinuousEffectData(
                modification = Modification.GrantStaticAbility(ability), affectsFilter = AffectsFilter.Self,
            ) else null
            is com.wingedsheep.sdk.scripting.ColorlessDamageSources,
            is com.wingedsheep.sdk.scripting.Enlist -> ContinuousEffectData(
                modification = Modification.GrantStaticAbility(ability),
                affectsFilter = AffectsFilter.Self,
            )
            // Read at the counter-placement chokepoint from the holder's projected statics
            // (ReplacementEffectUtils.applyCounterPlacementModifiers).
            is com.wingedsheep.sdk.scripting.MaxCounters -> ContinuousEffectData(
                modification = Modification.GrantStaticAbility(ability),
                affectsFilter = AffectsFilter.Self,
            )
            // Read at cleanup from the holder's projected statics (MaximumHandSize), so the
            // printed, resolved-effect and GrantStaticAbility routes all meet in Layer 6.
            is NoMaximumHandSize, is com.wingedsheep.sdk.scripting.ModifyMaximumHandSize -> ContinuousEffectData(
                modification = Modification.GrantStaticAbility(ability),
                affectsFilter = AffectsFilter.Self,
            )
            // Land-play permissions, read from the holder's projected statics (LandDropUtils.getAdditionalLandDrops /
            // hasGraveyardLandPlayPermission), so printed, resolved-effect and GrantStaticAbility routes all count
            // and a ConditionalStaticAbility gate is honored by projection itself.
            // Read by the untap step (BeginningPhaseManager) from each permanent's projected statics,
            // so a printed one and one granted by GrantStaticAbility (Urban Burgeoning) both count.
            is com.wingedsheep.sdk.scripting.ReplaceColoredMana,
            is SacrificePerManaSymbol,
            is ReplaceUntapWithCounterRemoval,
            is UntapSelfDuringOtherUntapSteps -> ContinuousEffectData(
                modification = Modification.GrantStaticAbility(ability),
                affectsFilter = AffectsFilter.Self,
            )
            is GrantAdditionalLandDrop, is MayPlayLandsFromGraveyard -> ContinuousEffectData(
                modification = Modification.GrantStaticAbility(ability),
                affectsFilter = AffectsFilter.Self,
            )
            // Printed, these are also stamped as controller-grant markers (addContinuousEffectComponent);
            // projecting them too is what lets a resolved-effect grant count ("It gains 'You can't
            // lose the game…'" — The Book of Exalted Deeds): PlayerLifeLossCheck reads both routes.
            is GrantCantLoseGame -> ContinuousEffectData(
                modification = Modification.GrantStaticAbility(ability),
                affectsFilter = AffectsFilter.Self,
            )
            is com.wingedsheep.sdk.scripting.GrantCantWinGame -> ContinuousEffectData(
                modification = Modification.GrantStaticAbility(ability),
                affectsFilter = AffectsFilter.Self,
            )
            // Read at every targeting site from the holder's projected statics
            // (UntargetableByRules.zoneLocks), so losing all abilities lifts the lock.
            is com.wingedsheep.sdk.scripting.OpponentsMustTargetSubtype,
            is com.wingedsheep.sdk.scripting.CardsInZonesCantBeTargeted -> ContinuousEffectData(
                modification = Modification.GrantStaticAbility(ability),
                affectsFilter = AffectsFilter.Self,
            )
            // A point-of-use ability is read off the holder's projected statics; any other kind
            // must lower, and the holder generates its effects (StateProjector step 1). A granted
            // GrantActivatedAbility is read off projection too — CastPermissionUtils's
            // getStaticGrantedAbilitiesWithGranter scans each permanent's projected statics for it
            // (Bludgeon Brawl's "is an Equipment with equip {X}").
            is com.wingedsheep.sdk.scripting.GrantStaticAbility -> ContinuousEffectData(
                modification = Modification.GrantStaticAbility(
                    ability.ability,
                    holderEffects = if (ability.ability is com.wingedsheep.sdk.scripting.ProjectedStaticAbility ||
                        ability.ability is GrantActivatedAbility
                    ) {
                        emptyList()
                    } else {
                        lowerToContinuousEffectData(listOf(ability.ability)).map { it.notCharacteristicDefining() }.also {
                            check(it.any { data -> data.modification !is Modification.GrantUnprojectedAbility }) {
                                "GrantStaticAbility grants '${ability.ability.description}', which is neither a " +
                                    "ProjectedStaticAbility nor lowers to a continuous effect, so it would do nothing"
                            }
                        }
                    }
                ),
                affectsFilter = convertGroupFilter(ability.filter),
            )
            // The holder has the replacement as its own ability (Layer 6); replacement readers meet it
            // through GameState.activeReplacementSource.
            is com.wingedsheep.sdk.scripting.GrantReplacementEffect -> ContinuousEffectData(
                modification = Modification.GrantReplacementEffect(ability.replacement),
                affectsFilter = convertGroupFilter(ability.filter),
            )
            is com.wingedsheep.sdk.scripting.CanAttackAsThoughHasty -> {
                ContinuousEffectData(
                    modification = Modification.CanAttackAsThoughHasty(ability.defendingPlayers),
                    affectsFilter = if (ability.filter.scope is com.wingedsheep.sdk.scripting.filters.unified.Scope.Battlefield) {
                        AffectsFilter.Generic(ability.filter)
                    } else {
                        convertGroupFilter(ability.filter)
                    }
                )
            }
            is com.wingedsheep.sdk.scripting.PreventEnchantment -> {
                ContinuousEffectData(
                    modification = Modification.PreventEnchantment(ability.auras, ability.exceptSource),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantKeyword -> when (ability.reach) {
                KeywordGrantReach.PERMANENTS -> ContinuousEffectData(
                    modification = Modification.GrantKeyword(ability.keyword, ability.fixedWord),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
                // No affectsFilter: the effect marks its own source, and the readers of a card off
                // the battlefield ask [ProjectedState.offBattlefieldGrantedKeywords].
                KeywordGrantReach.OWNED_CARDS_OFF_BATTLEFIELD -> ContinuousEffectData(
                    modification = Modification.GrantKeywordOffBattlefield(
                        ability.keyword,
                        com.wingedsheep.sdk.scripting.GameObjectFilter(cardPredicates = ability.filter.baseFilter.cardPredicates),
                        ability.fixedWord
                    )
                )
            }
            is GrantWard -> {
                // Grant the WARD keyword for display; the triggered ability is generated
                // by TriggerAbilityResolver.getWardTriggeredAbilities()
                ContinuousEffectData(
                    modification = Modification.GrantKeyword("WARD"),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantProtectionFromChosenColorToGroup -> {
                ContinuousEffectData(
                    modification = Modification.GrantProtectionFromChosenColor(ability.spares),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantHexproofFromOwnColorsToGroup -> {
                ContinuousEffectData(
                    modification = Modification.GrantHexproofFromOwnColors,
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantHexproofFromToGroup -> {
                ContinuousEffectData(
                    modification = Modification.GrantHexproofFrom(
                        com.wingedsheep.engine.mechanics.targeting.HexproofFromRules.keywordsFor(ability.scope)
                    ),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantProtectionFromToGroup -> {
                val scope = ability.scope
                ContinuousEffectData(
                    // A chosen card type or subtype is bound to this permanent's entry choice, read at apply time.
                    modification = if (com.wingedsheep.engine.mechanics.targeting.ProtectionKeywords.isSourceBound(scope)) {
                        Modification.GrantProtectionFromChosen(scope, ability.spares)
                    } else {
                        Modification.GrantProtectionFrom(
                            com.wingedsheep.engine.mechanics.targeting.ProtectionKeywords.keywordsFor(scope),
                            ability.spares
                        )
                    },
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantProtectionFromControlledColors -> {
                ContinuousEffectData(
                    modification = Modification.GrantProtectionFromControlledColors(ability.spares, ability.qualities),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is com.wingedsheep.sdk.scripting.GainKeywordsOfCards -> {
                ContinuousEffectData(
                    modification = Modification.GrantKeywordsOfCards(
                        keywords = ability.keywords.mapTo(linkedSetOf()) { it.name },
                        families = ability.families,
                        cards = ability.cards,
                        requiredCounter = ability.requiredCounter,
                    ),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantProtectionFromLinkedExiledCardTypes -> {
                ContinuousEffectData(
                    modification = Modification.GrantProtectionFromLinkedExiledCardTypes,
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantProtectionFromCardType -> {
                ContinuousEffectData(
                    modification = Modification.GrantProtectionFromCardType(ability.cardType.name, ability.spares),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is CantBeTargetedBySourceTypeAbilities -> {
                // Projected as the keyword CANT_BE_TARGETED_BY_CARDTYPE_<TYPE>_SOURCE_ABILITIES;
                // enforced at targeting by SourceTypeTargeting.cantBeTargetedBySourceTypeAbility
                // (Artifact Ward). Mirrors the PROTECTION_FROM_CARDTYPE_<TYPE> keyword idiom.
                ContinuousEffectData(
                    modification = Modification.GrantKeyword(
                        if (ability.sourceController == Player.EachOpponent) {
                            SourceTypeTargeting.opponentKeyword(ability.sourceType.name)
                        } else {
                            SourceTypeTargeting.keyword(ability.sourceType.name)
                        }
                    ),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is CantBeTargetedBy -> {
                // Enforced at every targeting site by UntargetableByRules.
                ContinuousEffectData(
                    modification = Modification.GrantKeyword(UntargetableByRules.keyword(ability.quality)),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is ModifyStats -> {
                ContinuousEffectData(
                    modification = Modification.ModifyPowerToughness(
                        ability.powerBonus, ability.toughnessBonus,
                        crossZoneReach(ability.filter, ability.includeControlledSpells, ability.includeOwnedCardsOutsideBattlefield)
                    ),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantDynamicStats -> {
                ContinuousEffectData(
                    modification = Modification.ModifyPowerToughnessDynamic(ability.powerBonus, ability.toughnessBonus),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is RemoveKeywordStatic -> {
                ContinuousEffectData(
                    modification = Modification.RemoveKeyword(ability.keyword, prohibitsGain = ability.cantHaveOrGain),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is CantBeBlocked -> {
                ContinuousEffectData(
                    modification = Modification.GrantKeyword(com.wingedsheep.sdk.core.AbilityFlag.CANT_BE_BLOCKED.name),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is CantAttack -> {
                ContinuousEffectData(
                    modification = Modification.SetCantAttack,
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is CantBlock -> {
                ContinuousEffectData(
                    modification = Modification.SetCantBlock,
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is com.wingedsheep.sdk.scripting.LethalDamageDeterminedByPower -> {
                ContinuousEffectData(
                    modification = Modification.SetLethalDamageByPower,
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is MustBlock -> {
                ContinuousEffectData(
                    modification = Modification.SetMustBlock,
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            // Enforced directly by BlockPhaseManager (scans attackers' statics); no continuous effect.
            is MustBeBlocked -> null
            is CanBlockAdditionalForCreatureGroup -> {
                ContinuousEffectData(
                    modification = Modification.CanBlockAdditional(ability.count, ability.dynamicCount),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is com.wingedsheep.sdk.scripting.ManaAbilitiesCostAdditionalLife -> {
                ContinuousEffectData(
                    modification = Modification.ManaAbilitiesCostLife(ability.amount),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is MustAttack -> if (ability.joins != null) null else when (ability.defender) {
                MustAttackDefender.Any -> ContinuousEffectData(
                    modification = Modification.SetMustAttack,
                    affectsFilter = convertGroupFilter(ability.filter)
                )
                MustAttackDefender.APlayer -> ContinuousEffectData(
                    modification = Modification.SetMustAttackPlayer,
                    affectsFilter = convertGroupFilter(ability.filter)
                )
                // Attacking is projected; the "a player other than you" half names the holder's
                // controller, so GoadRules reads it at declaration with goad's own half.
                MustAttackDefender.PlayerOtherThanYou -> ContinuousEffectData(
                    modification = Modification.SetMustAttack,
                    affectsFilter = convertGroupFilter(ability.filter)
                )
                // Whether it binds a creature depends on who is declaring attackers, so it is
                // enforced at declaration (DirectedAttackRequirements), never projected.
                MustAttackDefender.NotedPlayer,
                MustAttackDefender.OpponentWithMostLife,
                MustAttackDefender.EnchantedCreatureController -> null
                // Rejected by MustAttack's init: only a resolved group effect names its source.
                MustAttackDefender.Source -> null
            }
            is com.wingedsheep.sdk.scripting.DesignationControlsEnchantedPermanent -> ContinuousEffectData(
                modification = Modification.ChangeControllerToHolder(ability.designation),
                affectsFilter = AffectsFilter.AttachedPermanent
            )
            is ControlEnchantedPermanent -> {
                // "You control enchanted permanent" - Layer 2 control-changing effect
                // The actual newControllerId is resolved dynamically by the StateProjector
                // using a placeholder; the Aura's controller is used at projection time
                ContinuousEffectData(
                    modification = Modification.ChangeControllerToSourceController,
                    affectsFilter = AffectsFilter.AttachedPermanent
                )
            }
            is GrantLandwalkOfChosenType -> {
                // "Enchanted creature has landwalk of the chosen type" - Layer 6 ability-adding.
                // The landwalk keyword is resolved at projection time from the source's
                // CastChoicesComponent (Plains→Plainswalk, Island→Islandwalk, etc.).
                ContinuousEffectData(
                    modification = Modification.GrantLandwalkFromChosen,
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantSubtype -> {
                ContinuousEffectData(
                    modification = Modification.AddSubtype(
                        ability.subtype,
                        crossZoneReach(ability.filter, spells = false, ownedCards = ability.includeOwnedCardsOutsideBattlefield)
                    ),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantChosenSubtype -> {
                ContinuousEffectData(
                    modification = Modification.AddChosenSubtype(
                        includeControlledSpells = ability.includeControlledSpells,
                        includeOwnedCardsOutsideBattlefield = ability.includeOwnedCardsOutsideBattlefield,
                        replacesCreatureTypes = ability.replacesCreatureTypes,
                        cardZone = ability.filter.baseFilter.statePredicates.filterIsInstance<StatePredicate.InZone>()
                            .singleOrNull()?.zone
                    ),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is IsAllCreatureTypes -> {
                ContinuousEffectData(
                    modification = Modification.AddAllCreatureTypes(
                        includeControlledSpells = ability.includeControlledSpells,
                        includeOwnedCardsOutsideBattlefield = ability.includeOwnedCardsOutsideBattlefield
                    ),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantSupertype -> {
                ContinuousEffectData(
                    modification = Modification.AddType(
                        ability.supertype.uppercase(),
                        crossZoneReach(
                            ability.filter, spells = false, ownedCards = ability.ownedZones.isNotEmpty(),
                            zones = ability.ownedZones
                        )
                    ),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantCardType -> {
                val crossZone = crossZoneReach(
                    ability.filter, ability.includeControlledSpells, ability.includeOwnedCardsOutsideBattlefield
                )
                ContinuousEffectData(
                    modification = Modification.AddType(ability.cardType.uppercase(), crossZone),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is RemoveCardType -> {
                ContinuousEffectData(
                    modification = Modification.RemoveType(ability.cardType.uppercase()),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantProtection -> {
                ContinuousEffectData(
                    modification = Modification.GrantProtectionFromColor(ability.color.name, ability.spares, ability.fixedColor),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is CantReceiveCounters -> {
                ContinuousEffectData(
                    modification = Modification.GrantKeyword(
                        ability.counterType?.let(ProjectedState::cantReceiveCountersKeyword)
                            ?: com.wingedsheep.sdk.core.AbilityFlag.CANT_RECEIVE_COUNTERS.name
                    ),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is CantBeSacrificed -> {
                val flag = when (ability.scope) {
                    CantBeSacrificed.Scope.ANY -> com.wingedsheep.sdk.core.AbilityFlag.CANT_BE_SACRIFICED
                    CantBeSacrificed.Scope.CASTING_AND_ACTIVATION_COSTS ->
                        com.wingedsheep.sdk.core.AbilityFlag.CANT_BE_SACRIFICED_FOR_COSTS
                }
                ContinuousEffectData(
                    modification = Modification.GrantKeyword(flag.name),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy -> {
                ContinuousEffectData(
                    modification = Modification.CantBeBlockedExceptBy(ability.blockerFilter),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith -> {
                ContinuousEffectData(
                    modification = Modification.CanOnlyBlockCreaturesWith(ability.blockerFilter),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantColor -> {
                ContinuousEffectData(
                    modification = Modification.AddColor(setOf(ability.color.name)),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is SetColors -> {
                ContinuousEffectData(
                    modification = Modification.ChangeColor(
                        ability.colors.mapTo(linkedSetOf()) { it.name },
                        ability.offBattlefield?.let { players ->
                            Modification.OffBattlefieldReach(
                                players = players,
                                // Off the battlefield only the card predicates qualify an object.
                                eligibility = com.wingedsheep.sdk.scripting.GameObjectFilter(
                                    cardPredicates = ability.filter.baseFilter.cardPredicates
                                )
                            )
                        },
                        ability.fixedColor
                    ),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is GrantChosenColor -> {
                ContinuousEffectData(
                    modification = Modification.AddChosenColor(
                        ability.offBattlefield?.let { players ->
                            Modification.OffBattlefieldReach(
                                players = players,
                                eligibility = com.wingedsheep.sdk.scripting.GameObjectFilter(
                                    cardPredicates = ability.filter.baseFilter.cardPredicates
                                )
                            )
                        }
                    ),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is SetBasePowerToughnessStatic -> {
                val power = ability.power
                val toughness = ability.toughness
                ContinuousEffectData(
                    modification = when {
                        power == null -> Modification.SetToughness(checkNotNull(toughness))
                        toughness == null -> Modification.SetPower(power)
                        else -> Modification.SetPowerToughness(power, toughness)
                    },
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is SetBasePowerToughnessDynamicStatic -> {
                ContinuousEffectData(
                    modification = Modification.SetPowerToughnessDynamic(
                        ability.power, ability.toughness, characteristicDefining = ability.filter == GroupFilter.source(),
                    ),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is com.wingedsheep.sdk.scripting.HasCreatureTypesOf -> {
                // "has the creature types of [that object]" — Layer 4 (TYPE). The referenced object
                // is resolved on every projection pass by the applicator, not here, so the gainer's
                // types track it live (Duplicant).
                ContinuousEffectData(
                    modification = Modification.SetCreatureSubtypesFrom(ability.source, ability.retainedTypes),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is LoseAllAbilities -> if (ability.affectedZone == Zone.GRAVEYARD) {
                // No affectsFilter: the effect marks its own source, and the graveyard readers ask
                // [ProjectedState.graveyardAbilitiesLostAt] whether any marked source still works.
                ContinuousEffectData(modification = Modification.RemoveGraveyardAbilities)
            } else {
                ContinuousEffectData(
                    modification = Modification.RemoveAllAbilities(ability.exceptManaAbilities),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is SetName -> {
                // "named X" — Layer 3 (TEXT) name override (CR 612 / 613.1c).
                ContinuousEffectData(
                    modification = Modification.SetName(ability.name, ability.addNonlegendaryCreatureNames),
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is CantBeTurnedFaceUp -> {
                ContinuousEffectData(
                    modification = Modification.SetCantBeTurnedFaceUp,
                    affectsFilter = convertGroupFilter(ability.filter)
                )
            }
            is ConditionalStaticAbility -> convertConditionalStaticAbility(ability)
            // The granted ability itself is read off the granting static by its own subsystem
            // (TriggerAbilityResolver; CastPermissionUtils.getStaticGrantedAbilitiesWithGranter).
            // Projection only records that the object has one (Modification.GrantUnprojectedAbility).
            is GrantTriggeredAbility -> unprojectedGrant(ability.filter)
            is GrantActivatedAbility ->
                if (ability.recipientZone == com.wingedsheep.sdk.core.Zone.BATTLEFIELD) {
                    unprojectedGrant(ability.filter, isManaAbility = ability.ability.isManaAbility)
                } else null
            is HasAllActivatedAbilitiesOfCards -> unprojectedGrant(ability.receivedBy, ability)
            // "Equipped creature has 'If a creature dying causes …'" (The Masamune). TriggerDetector reads it.
            is AdditionalDeathTriggers ->
                if (ability.attachedCreature) unprojectedGrant(GroupFilter.attachedCreature()) else null
            // Off on the battlefield; see convertStaticAbilities.
            is ZoneScopedStaticAbility -> null

            // ------------------------------------------------------------------
            // Everything below is NOT projected through the layer system — each
            // type is consulted by the dedicated subsystem named in its group
            // comment. They are listed explicitly (no `else`) so this `when` is
            // exhaustiveness-checked: a new StaticAbility subtype fails
            // compilation here until a deliberate decision is made about its
            // engine half.
            // ------------------------------------------------------------------

            // Multi-effect conversions handled by convertStaticAbilities before
            // this function is reached:
            is AnimateLandGroup,
            is GrantAdditionalTypesToGroup,
            is SetLandTypesForGroup,
            is SetEnchantedLandType,
            is SetEnchantedLandTypeFromChosen,
            is TransformPermanent,
            is CompositeStaticAbility,

            // Trigger system (TriggerDetector / TriggerAbilityResolver / TriggerIndex):
            is AdditionalAttackTriggers,
            is AdditionalCastOrCopyTriggers,
            is AdditionalDungeonRoomTriggers,
            is AdditionalETBOrLTBTriggers,
            is AdditionalDamageTriggers,
            is AdditionalLifeGainTriggers,
            is AdditionalSourceTriggers,

            // Mana production (ManaSolver / ActivateAbilityHandler / ManaAbilityEnumerator):
            is AdditionalManaOnSourceTap,
            is AdditionalManaOnTap,
            is DampLandManaProduction,
            is MultiplyManaOnSourceTap,
            is OverrideEnchantedLandManaColor,
            is ReplaceLandManaColor,

            // Combat: attack/block legality (AttackPhaseManager / BlockPhaseManager /
            // AttackRestrictionRules / BlockEvasionRules / CombatEnumerator):
            is AttackTax,
            is BlockTax,
            is CantAttackOrBlockUnlessPay,
            is AttackerCountLimit,
            is BlockerCountLimit,
            is CanAttackDespiteDefender,
            is CanBlockAnyNumber,
            is com.wingedsheep.sdk.scripting.MustBlockEachAttacker,
            is com.wingedsheep.sdk.scripting.CanBlockAsThoughUntapped,
            is com.wingedsheep.sdk.scripting.SuppressLandwalkForGroup,
            is com.wingedsheep.sdk.scripting.CanBlockAsThough,
            is CantAttackUnless,
            is com.wingedsheep.sdk.scripting.CantAttackUnlessPermanentCost,
            is com.wingedsheep.sdk.scripting.ExertAsItAttacks,
            is CantAttackUnlessCoAttacker,
            is com.wingedsheep.sdk.scripting.CanOnlyAttackAlone,
            is CantBeAttackedBy,
            is com.wingedsheep.sdk.scripting.CantAttackYou,
            is com.wingedsheep.sdk.scripting.Goaded,
            is CantBeAttackedWhileAttached,
            is com.wingedsheep.sdk.scripting.OpponentsMustAttackYou,
            is CantBeBlockedBy,
            is CantBeBlockedByCreaturesWithLessPower,
            is CantBeBlockedByMoreThan,
            is com.wingedsheep.sdk.scripting.CantBeBlockedByFewerThan,
            is com.wingedsheep.sdk.scripting.CantBeBlockedUnlessAllDefendersBlock,
            is CantBeBlockedIfCastSpellType,
            is CantBeBlockedIfDefenderControls,
            is CantBeBlockedUnlessDefenderSharesCreatureType,
            is CantBlockCreaturesWithGreaterPower,
            is CantBlockUnless,
            is CantBlockUnlessCoBlocker,
            is CrewSaddleContribution,
            is com.wingedsheep.sdk.scripting.AlternativeCrewCost, // read by CrewRequirement.alternativePayments

            // Attachment legality (AttachmentMover / UnattachedAurasCheck):
            is com.wingedsheep.sdk.scripting.EquipmentAttachRestriction,

            // Combat: damage assignment (CombatDamageManager / CombatDamageUtils / DamageUtils):
            is com.wingedsheep.sdk.scripting.CreaturesDamagedBySourceAreDoomed,
            is AssignCombatDamageAsUnblocked,
            is com.wingedsheep.sdk.scripting.AssignUnblockedCombatDamageToDefendingCreature,
            is AssignDamageEqualToToughness,
            is DivideCombatDamageFreely,
            is NoncombatDamageBonus,

            // Casting permissions, zones and land drops (CastPermissionUtils /
            // CastZoneResolver / CastFromZoneEnumerator / CastSpellHandler /
            // CastSpellEnumerator / PlayLandHandler):
            is CantCastSpellsSharingColorWithLastCast,
            is CastSpellTypesFromTopOfLibrary,
            is com.wingedsheep.sdk.scripting.SpendAnyManaTypeForSpells,
            is com.wingedsheep.sdk.scripting.PayLifeForColoredMana,
            is SpendManaAsColor,
            is GrantFlashToSpellType,
            is GrantMayCastFromLinkedExile,
            is GrantWarpToCardsInHand,
            is GrantEmergeToOwnSpells,
            is GrantMiracleToCardsInHand,
            is com.wingedsheep.sdk.scripting.GrantCyclingToCardsInHand,
            is MayCastFromGraveyard,
            is com.wingedsheep.sdk.scripting.GraveyardPlayRule,
            is GraveyardCardsHaveCastKeyword,
            is com.wingedsheep.sdk.scripting.GraveyardCardsHaveEscape,
            is com.wingedsheep.sdk.scripting.GraveyardCreaturesHaveSneak,
            is MayCastSelfFromZones,
            is MayCastWithoutPayingManaCost,
            is MayPlayPermanentsFromGraveyard,
            is com.wingedsheep.sdk.scripting.MayPlayCardsFromExile,
            // Equip-timing/cost permissions (consulted by CastPermissionUtils /
            // ActivatedAbilityEnumerator / ActivateAbilityHandler, not continuous effects):
            is EquipAbilitiesAtInstantSpeed,
            is FreeFirstEquipEachTurn,
            is com.wingedsheep.sdk.scripting.FreeFirstOnceOnlyAbilityEachTurn,
            is com.wingedsheep.sdk.scripting.FreeCyclingCosts,
            is com.wingedsheep.sdk.scripting.FreeKeywordCosts,
            is ReduceEquipCost,
            is ReduceActivatedAbilityCost,
            is com.wingedsheep.sdk.scripting.IncreaseActivatedAbilityCost,
            is PlayFromTopOfLibrary,
            is com.wingedsheep.sdk.scripting.PlayFromTopWithAlternativeCost,
            is com.wingedsheep.sdk.scripting.PlayFromHandOf,
            is PlayLandsAndCastFilteredFromTopOfLibrary,
            is PlotFromTopOfLibrary,
            is PlayersCantCastSpells,
            is com.wingedsheep.sdk.scripting.PlayersCantPlayLands,
            is com.wingedsheep.sdk.scripting.CantEnterTheBattlefield,
            // Phase-in prohibition (PhaseInLocks, read by the untap step + linked phase-in):
            is com.wingedsheep.sdk.scripting.CantPhaseIn,
            is RestrictSpellsCastPerTurn,
            // Per-turn draw cap (DrawRestrictions, read by DrawLoop / DrawUpToExecutor):
            is com.wingedsheep.sdk.scripting.RestrictCardsDrawnPerTurn,
            // Per-turn venture cap (VentureRestrictions, read by VentureIntoTheDungeonExecutor):
            is com.wingedsheep.sdk.scripting.RestrictVenturesPerTurn,
            // Cascade riders (CascadeExecutor.riders, read where cascade resolves):
            is com.wingedsheep.sdk.scripting.CascadeMayPutOntoBattlefield,

            // Spell costs (CostCalculator):
            is GrantAlternativeCastingCost,

            // Special-action costs — plot, unlock, foretell (SpecialActionCostReducer, read by
            // each action's enumerator + handler):
            is com.wingedsheep.sdk.scripting.ModifySpecialActionCost,

            // Foretell grants and timing (ForetellGrants, read by ForetellEnumerator /
            // ForetellCardHandler):
            is com.wingedsheep.sdk.scripting.GrantForetellToCardsInHand,
            is com.wingedsheep.sdk.scripting.MayForetellOnAnyTurn,

            // Spells on the stack (StackResolver / GrantedKeywordResolver):
            is GrantCantBeCountered,
            is GrantKeywordToOwnSpells,
            is com.wingedsheep.sdk.scripting.GrantAssist,
            is com.wingedsheep.sdk.scripting.GrantWebSlingingToSpells,
            // Cast-time optional additional mana (AdditionalManaForCounters / CastSpellHandler /
            // CastSpellEnumerator; counters placed by StackResolver):
            is com.wingedsheep.sdk.scripting.AdditionalManaForEntryCounters,
            // Cast-time granted offspring (OffspringGrants / CastSpellEnumerator / CastValidator;
            // the token-copy trigger is synthesized by TriggerAbilityResolver):
            is com.wingedsheep.sdk.scripting.GrantOffspringToOwnSpells,

            // Activated abilities (ActivateAbilityHandler / ActivatedAbilityEnumerator):
            is LoyaltyActivationPermission,
            is com.wingedsheep.sdk.scripting.LoyaltyAbilitiesCostAdditional,
            is com.wingedsheep.sdk.scripting.HasAbilitiesOfChosenLinkedExiledCard,
            is GainActivatedAbilitiesOfPermanents,
            is SpendAnyManaTypeForActivatedAbilities,
            is PreventActivatedAbilities,
            is PlayersCantActivateAbilities,
            is com.wingedsheep.sdk.scripting.ExtraOnceOnlyActivations,
            is PreventCycling,

            // Trigger detection (TriggerDetector.suppressZoneChangeTriggers) — not a continuous
            // projection effect; consulted as a final filter over the batch's pending triggers:
            is SuppressZoneChangeTriggers,

            // Turn-based actions (BeginningPhaseManager / CleanupPhaseManager):
            is DamagePersistsThroughCleanup,
            is com.wingedsheep.sdk.scripting.SkipStepOrPhase,
            is SetMaximumHandSize,
            is PreventManaPoolEmptying,
            is com.wingedsheep.sdk.scripting.LoseLifeForUnspentMana,
            is ConvertEmptyingMana,
            is RetainUnspentColoredMana,
            is com.wingedsheep.sdk.scripting.LegendRuleDoesNotApplyTo,
            is UntapDuringOtherUntapSteps,
            is com.wingedsheep.sdk.scripting.DrawDuringOtherDrawSteps,
            is UntapFilteredDuringOtherUntapSteps,
            is UntapLimitPerStep,

            // Visibility / information (ClientStateTransformer / DrawCardPrimitive):
            is LookAtFaceDownCreatures,
            is com.wingedsheep.sdk.scripting.MayLookAtLinkedExile,
            is LookAtTopOfLibrary,
            is OpponentsPlayWithHandsRevealed,
            is com.wingedsheep.sdk.scripting.PlayersPlayWithHandsRevealed,
            is com.wingedsheep.sdk.scripting.PlayWithHandRevealed,
            RevealChosenOpponentDraws,
            is RevealFirstDrawEachTurn,
            is RevealTopOfLibrary,
            is com.wingedsheep.sdk.scripting.PlayersRevealTopOfLibrary,

            // Coin-flip replacements, queried by CoinFlipService via CoinFlipModifiers — the
            // result-dictating one (CR 705.3) and the flip-more-coins one (CR 614). Neither is a
            // Rule 613 continuous effect:
            is WinCoinFlips,
            is com.wingedsheep.sdk.scripting.FlipAdditionalCoins,
            // The die-roll replacement (CR 614), queried by RollDiceExecutor via DiceRollModifiers:
            is com.wingedsheep.sdk.scripting.ModifyDieRoll,
            is com.wingedsheep.sdk.scripting.RollAdditionalDice,

            // Stamped as marker components by addContinuousEffectComponent in this
            // handler and read from those components by their subsystems:
            is CantBeTargetedByOpponentAbilities,
            is CantBeBlockedWhilePropertyAtMost,
            is com.wingedsheep.sdk.scripting.ChangeAllColorWordsToChosenColor,
            is com.wingedsheep.sdk.scripting.PlayersCantPayLifeForCosts,
            is com.wingedsheep.sdk.scripting.PlayersCantSearchLibraries,
            is com.wingedsheep.sdk.scripting.PlayersCantGetCounters,
            is com.wingedsheep.sdk.scripting.PlayersCantLoseLife,
            is com.wingedsheep.sdk.scripting.ControlOpponentsLibrarySearches,
            is com.wingedsheep.sdk.scripting.ModifyDevotion,
            is com.wingedsheep.sdk.scripting.GrantCantLoseGameFromLife,
            is DamageAsThoughSourceHad,
            is GrantHexproofToController,
            is GrantProtectionToController,
            is GrantShroudToController,
            is OpponentsCantCauseYouTo,
            is StationUsingToughness,
            is SuppressTargetingKeywordForGroup,
            is com.wingedsheep.sdk.scripting.GrantMadnessToOwnedCards,
            is com.wingedsheep.sdk.scripting.GraveyardCardsHaveDredge,
            is SuppressWardForGroup -> null
        }
    }

    /**
     * Convert a ConditionalStaticAbility to ContinuousEffectData. The SDK [Condition] is
     * passed through unchanged; [ConditionEvaluator] evaluates it under
     * [ConditionEvaluationContext.Projection] during layer application.
     */
    private fun convertConditionalStaticAbility(conditional: ConditionalStaticAbility): ContinuousEffectData? {
        val baseEffect = convertStaticAbility(conditional.ability) ?: return null
        return baseEffect.notCharacteristicDefining().copy(sourceCondition = conditional.condition)
    }

    /**
     * Re-bakes both ability components of a Room after one of its doors locks or unlocks
     * (CR 709.5): the door's statics and replacement effects start or stop existing. Both
     * components are stripped first because the add-helpers leave a container untouched when
     * nothing remains, which would keep a just-locked door's abilities alive.
     */
    fun rebakeRoomAbilityComponents(container: ComponentContainer): ComponentContainer {
        val bare = container.without<ContinuousEffectSourceComponent>().without<ReplacementEffectSourceComponent>()
        return addReplacementEffectComponent(addContinuousEffectComponent(bare))
    }

    /**
     * Creates a ReplacementEffectSourceComponent for a permanent if it has any
     * runtime-relevant replacement effects (e.g., PreventDamage).
     * Zone-change replacement effects like EntersTapped are handled elsewhere.
     */
    fun addReplacementEffectComponent(container: ComponentContainer): ComponentContainer {
        val cardComponent = container.get<CardComponent>() ?: return container
        val cardDef = cardRegistry.getCard(cardComponent.cardDefinitionId) ?: return container
        return addReplacementEffectComponent(container, cardDef)
    }

    /**
     * Creates a ReplacementEffectSourceComponent using a CardDefinition directly.
     */
    fun addReplacementEffectComponent(
        container: ComponentContainer,
        cardDefinition: CardDefinition
    ): ComponentContainer {
        val runtimeEffects = collectRuntimeReplacementEffects(container, cardDefinition)
        if (runtimeEffects.isEmpty()) return container
        return container.with(ReplacementEffectSourceComponent(runtimeEffects))
    }

    /**
     * Runtime replacement effects of the permanent: its top-level script's, its reached Class
     * levels', and — for a Room (CR 709.5) — those of every unlocked door, via [RoomFaceStatics].
     */
    private fun collectRuntimeReplacementEffects(
        container: ComponentContainer,
        cardDefinition: CardDefinition,
    ): List<com.wingedsheep.sdk.scripting.ReplacementEffect> {
        val classLevel = container.get<ClassLevelComponent>()?.currentLevel
        val effects = cardDefinition.script.replacementEffects.filter { isRuntimeReplacementEffect(it) }.toMutableList()
        RoomFaceStatics.unlockedFaceReplacementEffects(container, cardDefinition)
            .filterTo(effects) { isRuntimeReplacementEffect(it) }
        if (classLevel != null) {
            for (level in cardDefinition.script.classLevels) {
                if (level.level <= classLevel) {
                    effects.addAll(level.replacementEffects.filter { isRuntimeReplacementEffect(it) })
                }
            }
        }
        return effects
    }

    /**
     * Classifies every [com.wingedsheep.sdk.scripting.ReplacementEffect] as either
     * runtime-relevant (stamped into [ReplacementEffectSourceComponent] and consulted while
     * the permanent is on the battlefield) or entry-time (consumed once by the ETB paths in
     * StackResolver / PlayLandHandler / the clone continuations).
     *
     * Exhaustive `when` with no `else` on purpose: a new ReplacementEffect subtype fails
     * compilation here until it's deliberately classified.
     */
    private fun isRuntimeReplacementEffect(it: com.wingedsheep.sdk.scripting.ReplacementEffect): Boolean =
        when (it) {
            is com.wingedsheep.sdk.scripting.OnEnterRun ->
                it.appliesTo is com.wingedsheep.sdk.scripting.EventPattern.BecomesAttachedEvent
            // Damage replacement/modification:
            is PreventDamage,
            is com.wingedsheep.sdk.scripting.PreventDamageByRemovingCounter,
            is com.wingedsheep.sdk.scripting.PreventDamagePerCounter,
            is DoubleDamage,
            is com.wingedsheep.sdk.scripting.HalveDamage,
            is ModifyDamageAmount,
            is com.wingedsheep.sdk.scripting.SetDamageAmount,
            is com.wingedsheep.sdk.scripting.SetMinimumDamage,
            is com.wingedsheep.sdk.scripting.RedirectDamage,
            is com.wingedsheep.sdk.scripting.DamageCantBePrevented,
            is com.wingedsheep.sdk.scripting.ReplaceDamageWith,
            is com.wingedsheep.sdk.scripting.HealOtherDamage,
            is com.wingedsheep.sdk.scripting.LoyaltyDamageFloor,
            // Counter replacement (Guile):
            is com.wingedsheep.sdk.scripting.ExileCounteredSpellInstead,
            // Life gain/loss:
            is PreventLifeGain,
            is com.wingedsheep.sdk.scripting.ModifyLifeGain,
            is com.wingedsheep.sdk.scripting.ReplaceLifeGainWith,
            is com.wingedsheep.sdk.scripting.ModifyLifeLoss,
            is com.wingedsheep.sdk.scripting.LifeLossFloor,
            is com.wingedsheep.sdk.scripting.ReplaceLifeReductionToZero,
            // Game loss (Exquisite Archangel) — consulted by GameLoss wherever a player would lose.
            is com.wingedsheep.sdk.scripting.ReplaceGameLossWith,
            is com.wingedsheep.sdk.scripting.GainLifeInsteadOfLosingLife,
            // Life payment (Ashiok, Wicked Manipulator) — consulted from the battlefield by
            // LifePaymentService every time its controller would pay life.
            is com.wingedsheep.sdk.scripting.ReplaceLifePaymentWithLibraryExile,
            // Draws:
            is com.wingedsheep.sdk.scripting.PreventDraw,
            is com.wingedsheep.sdk.scripting.ReplaceDrawWith,
            is com.wingedsheep.sdk.scripting.OptionalEffectDiscardDestination,
            is com.wingedsheep.sdk.scripting.OptionalSkipTurnWith,
            is com.wingedsheep.sdk.scripting.ModifyDrawAmount,
            // Mill / scry / surveil counts:
            is com.wingedsheep.sdk.scripting.ModifyKeywordActionAmount,
            is com.wingedsheep.sdk.scripting.LimitLibrarySearch,
            // Counter placement:
            is com.wingedsheep.sdk.scripting.ModifyCounterPlacement,
            is com.wingedsheep.sdk.scripting.ScaleCounterPlacement,
            is com.wingedsheep.sdk.scripting.CapCounterPlacementThisTurn,
            is com.wingedsheep.sdk.scripting.EntersWithCounters,
            is com.wingedsheep.sdk.scripting.EntersRemovingCounters,
            is com.wingedsheep.sdk.scripting.EntersWithDynamicCounters,
            is com.wingedsheep.sdk.scripting.EntersWithAbilities,
            is com.wingedsheep.sdk.scripting.EntersAs,
            // "Lands you control enter untapped" (The Wandering Minstrel): a static effect
            // consulted from the battlefield against OTHER permanents as they enter.
            is com.wingedsheep.sdk.scripting.EntersUntapped,
            // "Nonbasic lands enter tapped" (Zhao, the Moon Slayer): the global counterpart of
            // the self-only EntersTapped, consulted from the battlefield against OTHER permanents.
            is com.wingedsheep.sdk.scripting.PermanentsEnterTapped,
            // "…that player instead puts it onto the battlefield, then …" (Land Equilibrium):
            // consulted from the battlefield as OTHER permanents enter (EntryRiderReplacements).
            is com.wingedsheep.sdk.scripting.PutOntoBattlefieldThen,
            // Zone changes and turns:
            is com.wingedsheep.sdk.scripting.RedirectZoneChange,
            is com.wingedsheep.sdk.scripting.RedirectZoneChangeWith,
            is com.wingedsheep.sdk.scripting.ReplaceDestructionWith,
            is com.wingedsheep.sdk.scripting.RegenerateInsteadOfDestruction,
            is com.wingedsheep.sdk.scripting.SkipExtraTurns,
            // Keyword-action modification, consulted from the battlefield when the action happens:
            // explore (Twists and Turns), connive (Leader, Super-Genius), proliferate (Tekuthal),
            // learn (Retriever Phoenix — from the graveyard, swept by KeywordActionReplacements).
            is com.wingedsheep.sdk.scripting.ModifyKeywordAction,
            is com.wingedsheep.sdk.scripting.RepeatKeywordAction,
            is com.wingedsheep.sdk.scripting.ReplaceKeywordAction,
            // Token creation:
            is com.wingedsheep.sdk.scripting.RedirectEntryController,
            is com.wingedsheep.sdk.scripting.ReplaceTokenCreationWithCopy,
            is com.wingedsheep.sdk.scripting.MultiplyTokenCreation,
            is com.wingedsheep.sdk.scripting.CreateAdditionalToken,
            is com.wingedsheep.sdk.scripting.ReplaceTokenCreationWithToken -> true

            // A printed copy that applies to *other* entrants ("nontoken creatures you control enter
            // as a copy of enchanted creature") is read off the battlefield by GrantedEntryCopy; the
            // classic Clone self-copy (no copyOf) is consumed once as the permanent itself enters.
            is com.wingedsheep.sdk.scripting.EntersAsCopy -> it.copyOf != null

            // Entry-time replacements, consumed once as the permanent enters
            // (StackResolver / PlayLandHandler / ModalAndCloneContinuations):
            is com.wingedsheep.sdk.scripting.EntersTapped,
            is com.wingedsheep.sdk.scripting.EntersWithChoice,
            is com.wingedsheep.sdk.scripting.EntersWithDevour,
            is com.wingedsheep.sdk.scripting.EntersWithRevealCounters,
            is com.wingedsheep.sdk.scripting.EntersWithExileCounters,
            is com.wingedsheep.sdk.scripting.OnEnterRun,
            is com.wingedsheep.sdk.scripting.EntersOnlyIfPaid,
            // Transform-time: read off the new face by flipDfcInPlace as it turns over (CR 712.20).
            is com.wingedsheep.sdk.scripting.AttachToPlayerAsTransforms,
            is com.wingedsheep.sdk.scripting.BecomesCopyAsTransforms -> false
        }

    /** Records in layer 6 that the objects [filter] names have an ability another subsystem reads. */
    private fun unprojectedGrant(
        filter: GroupFilter,
        donated: HasAllActivatedAbilitiesOfCards? = null,
        isManaAbility: Boolean = false,
    ): ContinuousEffectData? =
        // A permanent granting itself an ability prints that ability already.
        if (filter.scope is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self) null
        else ContinuousEffectData(Modification.GrantUnprojectedAbility(donated, isManaAbility), convertGroupFilter(filter))

    /**
     * The off-battlefield half of a static over [filter], or null when it has none. Off the
     * battlefield only the card predicates qualify an object; the controller and state half of the
     * filter describes the battlefield group. [zones] narrows the owned cards; empty means every zone.
     */
    private fun crossZoneReach(
        filter: GroupFilter,
        spells: Boolean,
        ownedCards: Boolean,
        zones: Set<com.wingedsheep.sdk.core.Zone> = emptySet(),
    ): Modification.CrossZoneReach? {
        if (!spells && !ownedCards) return null
        fun cardHalf(node: GameObjectFilter): GameObjectFilter =
            GameObjectFilter(cardPredicates = node.cardPredicates, anyOf = node.anyOf.map(::cardHalf))
        return Modification.CrossZoneReach(spells, ownedCards, cardHalf(filter.baseFilter), zones.ifEmpty { null })
    }

    /**
     * Convert a GroupFilter to an AffectsFilter.
     */
    private fun convertGroupFilter(filter: GroupFilter): AffectsFilter {
        // Scope short-circuits — non-Battlefield filters refer to specific entities
        // relative to the source rather than scanning the battlefield.
        when (val scope = filter.scope) {
            is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self -> return AffectsFilter.Self
            is com.wingedsheep.sdk.scripting.filters.unified.Scope.AttachedTo -> return AffectsFilter.AttachedPermanent
            is com.wingedsheep.sdk.scripting.filters.unified.Scope.SoulbondPair -> return AffectsFilter.SoulbondPair
            is com.wingedsheep.sdk.scripting.filters.unified.Scope.ChosenCreature -> return AffectsFilter.ChosenCreature
            is com.wingedsheep.sdk.scripting.filters.unified.Scope.Specific ->
                return AffectsFilter.SpecificEntities(setOf(scope.entityId))
            is com.wingedsheep.sdk.scripting.filters.unified.Scope.Battlefield -> { /* fall through */ }
        }

        // Only exact matches can use a shortcut. Inferring one from the presence
        // of a subtype or tap predicate loses the remaining restrictions.
        return when (filter) {
            GroupFilter.AllCreatures -> AffectsFilter.AllCreatures
            GroupFilter.AllCreaturesYouControl -> AffectsFilter.AllCreaturesYouControl
            GroupFilter.AllCreaturesOpponentsControl -> AffectsFilter.AllCreaturesOpponentsControl
            GroupFilter.AllOtherCreatures -> AffectsFilter.AllOtherCreatures
            GroupFilter.OtherCreaturesYouControl -> AffectsFilter.OtherCreaturesYouControl
            GroupFilter.OtherTappedCreaturesYouControl -> AffectsFilter.OtherTappedCreaturesYouControl
            else -> AffectsFilter.Generic(filter)
        }
    }
}
