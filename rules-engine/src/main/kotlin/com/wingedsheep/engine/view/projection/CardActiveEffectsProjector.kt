package com.wingedsheep.engine.view.projection

import com.wingedsheep.engine.state.components.identity.functioningCardDefinition
import com.wingedsheep.sdk.scripting.ProtectionScope
import com.wingedsheep.engine.state.components.identity.FaceDownModeComponent
import com.wingedsheep.engine.state.components.identity.TextBoxExchangeComponent
import com.wingedsheep.sdk.scripting.MustAttackDefender
import com.wingedsheep.engine.handlers.PredicateContext
import com.wingedsheep.engine.handlers.PredicateEvaluator
import com.wingedsheep.engine.handlers.effects.DamageUtils
import com.wingedsheep.engine.event.GrantedKeywordAbility
import com.wingedsheep.engine.mechanics.abilityFor
import com.wingedsheep.engine.mechanics.combat.CombatDamageUtils
import com.wingedsheep.engine.mechanics.combat.GoadRules
import com.wingedsheep.engine.mechanics.combat.rules.DefenderBypass
import com.wingedsheep.engine.mechanics.combat.rules.TappedBlockBypass
import com.wingedsheep.engine.mechanics.layers.ActiveFloatingEffect
import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.mechanics.layers.SerializableModification
import com.wingedsheep.engine.mechanics.targeting.ControllerProtection
import com.wingedsheep.engine.registry.CardRegistry
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.engine.state.components.battlefield.*
import com.wingedsheep.engine.state.components.combat.*
import com.wingedsheep.engine.state.components.identity.*
import com.wingedsheep.engine.state.components.player.*
import com.wingedsheep.engine.view.ClientCardEffect
import com.wingedsheep.engine.view.ClientToughnessCombatDamage
import com.wingedsheep.engine.view.Visibility
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.CantBeBlockedByMoreThan
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceDamageWith
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.effects.RedirectScope
import com.wingedsheep.sdk.scripting.filters.unified.Scope

/**
 * Projects the badges shown on a card: restrictions and requirements from floating effects, damage
 * shields, combat requirements, intervening-if progress, type and colour changes, and abilities
 * granted to it that its printed text doesn't show.
 *
 * Each badge family is its own function; [project] concatenates them in a fixed order, which is the
 * order the client lists them in.
 */
internal class CardActiveEffectsProjector(
    private val cardRegistry: CardRegistry,
    private val visibility: Visibility,
    private val conditionBadges: ConditionBadgeProjector,
    private val predicateEvaluator: PredicateEvaluator
) {
    /**
     * Build a list of active effects on a card for display as badges.
     *
     * [projectedState] is null for a face-down permanent seen by someone who may not know what it
     * is: the badges read off the projection (type, colour and creature-type changes) are then * withheld.
     */
    fun project(
        state: GameState,
        entityId: EntityId,
        projectedState: ProjectedState? = null
    ): List<ClientCardEffect> {
        val effects = mutableListOf<ClientCardEffect>()
        state.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.identity.StickersComponent>()?.placed?.forEach { item ->
            effects += ClientCardEffect(
                effectId = "sticker_${item.sheetIndex}_${item.slot}",
                name = "${item.kind.label.replaceFirstChar { it.uppercase() }} sticker",
                description = "${item.sticker.text} · Sheet ${item.number}",
                icon = "counter",
            )
        }
        state.getEntity(entityId)?.get<com.wingedsheep.engine.state.components.battlefield.StoredDiceComponent>()
            ?.takeIf { state.isCurrentObject(it.source) && it.results.isNotEmpty() }?.let { stored ->
                effects += ClientCardEffect(
                    effectId = "stored_dice",
                    name = "Stored rolls",
                    description = stored.results.joinToString { "d${it.sides} → ${it.value}" },
                    icon = "counter"
                )
            }
        effects += graveyardAttachmentBadges(state, entityId)
        effects += graveyardAbilityLossBadges(state, entityId)
        effects += textReplacementBadges(state, entityId)
        state.getEntity(entityId)?.get<FaceDownModeComponent>()?.notedName?.let { name ->
            effects += ClientCardEffect(
                effectId = "noted_card_name",
                name = "Noted spell",
                description = "Noted the name $name as this permanent entered.",
                icon = "text-change"
            )
        }
        state.sectorOf(entityId)?.let { sector ->
            val restriction = if (state.restrictBlockingToSectorThisTurn)
                " Only creatures in this sector can block it this turn." else ""
            effects += ClientCardEffect(
                effectId = "sector",
                name = sector.label,
                description = "Assigned to ${sector.label} sector.$restriction",
                icon = "counter"
            )
        }
        effects += outgoingDamageDoublerBadges(state, entityId)
        if (state.floatingEffects.isNotEmpty()) {
            effects += floatingEffectBadges(state, entityId, projectedState)
            effects += temporaryEffectBadges(state, entityId)
            effects += damageShieldBadges(state, entityId)
            effects += sourceShieldBadges(state, entityId)
            effects += redirectRecipientBadges(state, entityId)
        }
        effects += nextDamageReplacedBadges(state, entityId)
        effects += combatRequirementBadges(state, entityId)
        // Check for triggered ability condition indicators (intervening-if progress)
        if (!state.projectedState.hasLostAbilitiesInGraveyard(entityId)) {
            effects += conditionBadges.triggerConditionBadges(state, entityId)
        }
        if (projectedState != null) {
            effects += typeChangeBadges(state, entityId, projectedState)
            effects += colorChangeBadges(state, entityId, projectedState)
            effects += matchingSourceDamagePreventedBadges(state, entityId, projectedState)
        }
        // Granted abilities, printed block restrictions and the defender bypass share one set of
        // shown descriptions, so the same ability reached by two routes shows once.
        val seenDescriptions = HashSet<String>()
        effects += grantedAbilityBadges(state, entityId, seenDescriptions)
        effects += blockRestrictionBadges(state, entityId, seenDescriptions)
        effects += defenderBypassBadges(state, entityId, seenDescriptions)
        effects += tappedBlockBypassBadges(state, entityId)
        return effects
    }

    /**
     * An Aura on a card in a graveyard (Spellweaver Volute) has no host on the battlefield to be drawn
     * on, so each side of the attachment names the other: the Aura says which card it enchants and
     * whose graveyard that is in, and the card says what enchants it.
     */
    private fun graveyardAttachmentBadges(state: GameState, entityId: EntityId): List<ClientCardEffect> {
        val container = state.getEntity(entityId) ?: return emptyList()
        fun nameOf(id: EntityId) = state.getEntity(id)?.get<CardComponent>()?.name
        if (entityId in state.getBattlefield()) {
            val hostId = container.get<AttachedToComponent>()?.targetId ?: return emptyList()
            val zone = state.logicalZone(hostId)?.takeIf { it.zoneType == Zone.GRAVEYARD } ?: return emptyList()
            val host = nameOf(hostId) ?: return emptyList()
            val owner = state.getEntity(zone.ownerId)?.get<PlayerComponent>()?.name
            return listOf(
                ClientCardEffect(
                    effectId = "enchants_graveyard_card_${hostId.value}",
                    name = "Enchants $host",
                    description = "Attached to $host in ${owner?.let { "$it's" } ?: "a"} graveyard"
                )
            )
        }
        if (state.logicalZone(entityId)?.zoneType != Zone.GRAVEYARD) return emptyList()
        return container.get<AttachmentsComponent>()?.attachedIds.orEmpty().mapNotNull { auraId ->
            nameOf(auraId)?.let {
                ClientCardEffect(
                    effectId = "enchanted_by_${auraId.value}",
                    name = "Enchanted",
                    description = "Enchanted by $it"
                )
            }
        }
    }

    /** "Cards in graveyards lose all abilities" (Yixlid Jailer), shown on each card that had any to lose. */
    private fun graveyardAbilityLossBadges(state: GameState, entityId: EntityId): List<ClientCardEffect> {
        if (!state.projectedState.hasLostAbilitiesInGraveyard(entityId)) return emptyList()
        val card = state.getEntity(entityId)?.get<CardComponent>() ?: return emptyList()
        if (!com.wingedsheep.engine.mechanics.AbilityPresence.printsAbility(card.oracleText)) return emptyList()
        return listOf(
            ClientCardEffect(
                effectId = "lost_all_abilities",
                name = "No Abilities",
                description = "This card has lost all abilities while it's in a graveyard",
                icon = "lost-abilities"
            )
        )
    }

    /**
     * The combat damage [entityId] assigns because it uses its toughness rather than its power
     * (Tapestry Warden's "each creature you control with toughness greater than its power"), and
     * which permanent makes it — read through [CombatDamageUtils.toughnessDamageSource], the same
     * rule combat applies, so the readout can't disagree with the damage dealt. `null` when it
     * assigns by power, or when the substitution doesn't change the number.
     */
    fun toughnessCombatDamage(
        state: GameState,
        entityId: EntityId,
        projectedState: ProjectedState,
    ): ClientToughnessCombatDamage? {
        if (!projectedState.isCreature(entityId)) return null
        val source = CombatDamageUtils.toughnessDamageSource(
            state, projectedState, entityId, cardRegistry, predicateEvaluator
        ) ?: return null
        val amount = (projectedState.getToughness(entityId) ?: return null).coerceAtLeast(0)
        // Compare against what it would deal by power (a power of 0 or less deals nothing; Loot's
        // absolute-power flag reads a negative power as positive), not the raw power figure.
        val power = projectedState.getPower(entityId) ?: return null
        val byPower = CombatDamageUtils.powerForAssignment(projectedState, entityId, power).coerceAtLeast(0)
        if (amount == byPower) return null
        // Never name a face-down permanent: its card is hidden information (CR 708.2).
        val sourceName = source.sourceId?.let { id ->
            val container = state.getEntity(id)
            if (container == null || container.has<FaceDownComponent>()) null
            else projectedState.getName(id) ?: container.get<CardComponent>()?.name
        }
        return ClientToughnessCombatDamage(amount = amount, sourceName = sourceName)
    }

    fun opponentChoiceBadges(
        state: GameState,
        container: ComponentContainer,
        viewingPlayerId: EntityId,
        isSpectator: Boolean,
    ): List<ClientCardEffect> {
        val note = container.get<NotedOpponentComponent>() ?: return emptyList()
        if (!note.revealed && (isSpectator || !note.canReveal(viewingPlayerId))) return emptyList()
        val player = state.getEntity(note.opponentId)?.get<PlayerComponent>() ?: return emptyList()
        return listOf(ClientCardEffect(
            effectId = "chosen_opponent",
            name = if (note.revealed) "Revealed opponent" else "Secret opponent",
            description = player.name,
            icon = "creature-type",
        ))
    }

    /**
     * Badge the creature types this permanent has noted — Long List of the Ents' running list, and
     * A Killer Among Us's single secret choice.
     *
     * A *secret* note (`NotedCreatureTypesComponent.secretTo`) is hidden information: only the
     * player who made it gets the badge, so an opponent's view of the permanent looks exactly the
     * same whichever type was chosen. A spectator sees neither, since they'd otherwise leak the
     * answer to anyone watching. Paying the reveal cost clears `secretTo`, and the badge becomes
     * public in the same update.
     *
     * Without this the chooser has no way to remember what they picked — the whole point of the
     * note is that the *engine* keeps track of the piece of paper (CR 702.106b) for them.
     */
    fun notedCreatureTypeBadges(
        container: ComponentContainer,
        viewingPlayerId: EntityId,
        isSpectator: Boolean
    ): List<ClientCardEffect> {
        val noted = container.get<NotedCreatureTypesComponent>() ?: return emptyList()
        if (noted.types.isEmpty()) return emptyList()
        val secret = noted.secretTo != null
        if (secret && (isSpectator || !noted.isVisibleTo(viewingPlayerId))) return emptyList()
        return listOf(
            ClientCardEffect(
                effectId = "noted_creature_types_${noted.types.sorted().joinToString("_")}",
                name = if (secret) "Chosen (secret)" else "Noted",
                description = noted.types.sorted().joinToString(", ") +
                    if (secret) " — only you can see this" else "",
                icon = "creature-type"
            )
        )
    }

    /**
     * Check for text replacements. A global color-word change (Swirl the Mists) is one badge per
     * chosen color rather than one per replaced word, so it doesn't stack four badges on every card.
     */
    private fun textReplacementBadges(state: GameState, entityId: EntityId): List<ClientCardEffect> =
        textBoxExchangeBadges(state, entityId) + wordReplacementBadges(state, entityId)

    /**
     * An exchanged text box (Deadpool, Trading Card): the card image still shows the printed text,
     * so the badge says whose rules text the permanent has now and spells it out.
     */
    private fun textBoxExchangeBadges(state: GameState, entityId: EntityId): List<ClientCardEffect> {
        val exchange = state.getEntity(entityId)?.get<TextBoxExchangeComponent>() ?: return emptyList()
        val text = exchange.textOf.oracleText.ifBlank { "no rules text" }
        if (exchange.fromGraveyard) return listOf(
            ClientCardEffect(
                effectId = "graveyard_full_text",
                name = exchange.textOf.name,
                description = "${exchange.ownCard.name} has the full text of ${exchange.textOf.name}: $text",
                icon = "text-change"
            )
        )
        return listOf(
            ClientCardEffect(
                effectId = "text_box_exchanged",
                name = "Text Swapped",
                description = "Has ${exchange.textOf.name.ifBlank { "a face-down permanent" }}'s rules text: $text",
                icon = "text-change"
            )
        )
    }

    private fun wordReplacementBadges(state: GameState, entityId: EntityId): List<ClientCardEffect> {
        val all = TextChanges.of(state, entityId)?.replacements ?: return emptyList()
        val own = state.getEntity(entityId)?.get<TextReplacementComponent>()?.replacements.orEmpty()
        val global = if (all.size > own.size) state.globalTextChanges else emptyList()
        val globalBadges = global.map { it.toWord }.distinct().map { toWord ->
            ClientCardEffect(
                effectId = "text_modified_all_colors_$toWord",
                name = "Text Modified",
                description = "All color words → $toWord",
                icon = "text-change"
            )
        }
        return globalBadges + own.map { r ->
            ClientCardEffect(
                effectId = "text_modified_${r.fromWord}_${r.toWord}",
                name = "Text Modified",
                description = "${r.fromWord} → ${r.toWord}",
                icon = "text-change"
            )
        }
    }

    /**
     * Damage this creature deals is doubled by an Equipment/Aura attached to it (Mjölnir, Hammer of
     * Thor). This is the source-side mirror of the player badges built in
     * [PlayerActiveEffectsProjector]: the doubling is a property of *this* creature's outgoing
     * damage, so it belongs here rather than warning every player that damage dealt to them is
     * doubled. Attachment is checked by the engine, so the badge is absent while the Equipment is
     * unequipped.
     */
    private fun outgoingDamageDoublerBadges(state: GameState, entityId: EntityId): List<ClientCardEffect> =
        DamageUtils.damageDoublersAffectingSource(state, entityId, predicateEvaluator = predicateEvaluator).map { doubler ->
            val scope = when (doubler.damageType) {
                is DamageType.Combat -> "Combat damage"
                is DamageType.NonCombat -> "Noncombat damage"
                is DamageType.Any -> "Damage"
            }
            ClientCardEffect(
                effectId = "damage_doubled_source_${doubler.sourceId.value}",
                name = "Damage ${doubler.multiplierVerb.replaceFirstChar { it.uppercase() }}",
                description = "$scope this creature deals is ${doubler.multiplierVerb} by ${doubler.sourceName}",
                icon = "double-damage"
            )
        }

    /**
     * A dynamic-group floating effect locks no entity set, so whether it reaches this card is read
     * off the projection — which also honours its condition (Johan's "if Johan is untapped").
     * Only modifications with a projected flag of their own can be answered this way. "Can't
     * block" / "can't attack" flags have other causes too (Decayed, a static), so those also ask
     * whether the card is in this effect's group — Temur Charm's "power 3 or less", Rumbling Ruin's
     * frozen count.
     */
    private fun appliesThroughDynamicGroup(
        state: GameState,
        floating: ActiveFloatingEffect,
        entityId: EntityId,
        projectedState: ProjectedState?
    ): Boolean {
        val group = floating.effect.dynamicGroupFilter
        if (group == null || projectedState == null) return false
        fun inGroup() = entityId !in group.excludedEntities && predicateEvaluator.matches(
            state, projectedState, entityId, group.baseFilter, PredicateContext(controllerId = floating.controllerId)
        )
        return when (val mod = floating.effect.modification) {
            is SerializableModification.SetCantBlock -> projectedState.cantBlock(entityId) && inGroup()
            is SerializableModification.SetCantAttack -> projectedState.cantAttack(entityId) && inGroup()
            is SerializableModification.SetCantBeBlocked ->
                projectedState.hasKeyword(entityId, com.wingedsheep.sdk.core.AbilityFlag.CANT_BE_BLOCKED) && inGroup()
            is SerializableModification.SetAttacksWithoutTapping -> projectedState.attacksWithoutTapping(entityId)
            is SerializableModification.SetMustAttack -> when (mod.defender) {
                MustAttackDefender.PlayerOtherThanYou -> mod.otherThan in projectedState.mustAttackOtherThan(entityId)
                MustAttackDefender.APlayer -> projectedState.mustAttackPlayer(entityId)
                // Projection keeps the ref after the source leaves; only a current object binds.
                MustAttackDefender.Source -> mod.defenderRef?.let(state::isCurrentObject) == true &&
                    mod.defenderRef in projectedState.mustAttackDefenders(entityId)
                else -> projectedState.mustAttack(entityId)
            }
            else -> false
        }
    }

    /**
     * One badge per restriction, requirement or redirection on this card. The same restriction
     * applied twice is one badge listing each ending, so every badge keeps a distinct effectId.
     */
    private fun floatingEffectBadges(
        state: GameState,
        entityId: EntityId,
        projectedState: ProjectedState?
    ): List<ClientCardEffect> =
        state.floatingEffects
            .filter { entityId in it.effect.affectedEntities || appliesThroughDynamicGroup(state, it, entityId, projectedState) }
            // A granted "exile it instead" ability stripped by a later lose-all-abilities effect.
            .filterNot { floating ->
                val mod = floating.effect.modification
                mod is SerializableModification.ExileOnDeath && mod.grantedAbility &&
                    projectedState?.hasExileOnDeathAbility(entityId) != true
            }
            .mapNotNull { floating ->
                modificationBadge(state, floating.effect.modification)?.let { it to durationPhrase(state, floating) }
            }
            .groupBy({ it.first }, { it.second })
            .map { (badge, ends) -> badge.lasting(combinedEnding(ends)) }

    /**
     * Temporary floating effects that have no badge of their own: a pump, a granted keyword, a
     * set P/T. The card shows the result but not its source or its end, so an end-of-turn pump
     * would read as a lasting change. One badge per source name and duration; repeated pumps
     * from one name add up ("+6/+6" for two Giant Growths).
     */
    private fun temporaryEffectBadges(state: GameState, entityId: EntityId): List<ClientCardEffect> =
        state.floatingEffects
            .filter { floating ->
                entityId in floating.effect.affectedEntities &&
                    floating.duration != Duration.Permanent &&
                    !hasOwnBadge(state, floating.effect.modification) &&
                    !grantedKeywordLost(state, floating, entityId)
            }
            .groupBy { publicSourceName(state, it) to durationPhrase(state, it) }
            .filterNot { (_, group) -> onlyCrewed(state, entityId, group) }
            .map { (key, group) ->
                val (sourceName, ending) = key
                ClientCardEffect(
                    effectId = "temporary_${sourceName.orEmpty().lowercase().replace(" ", "_")}_" +
                        ending.orEmpty().replace(" ", "_"),
                    name = sourceName ?: "Temporary effect",
                    description = temporaryChanges(state, group).joinToString(", ").ifEmpty { null },
                    icon = "temporary-effect"
                ).lasting(ending)
            }

    /** Whether [group] is a crewed Vehicle's own "becomes a creature", which its "Crewed" mark already says. */
    private fun onlyCrewed(state: GameState, entityId: EntityId, group: List<ActiveFloatingEffect>): Boolean =
        state.getEntity(entityId)?.get<CrewSaddleContributorsComponent>()?.isCrewed == true &&
            group.all { it.sourceId == entityId } && temporaryChanges(state, group).isEmpty()

    /** A keyword or protection [floating] granted [entityId] that a later "loses all abilities" effect took (CR 613.7). */
    private fun grantedKeywordLost(state: GameState, floating: ActiveFloatingEffect, entityId: EntityId): Boolean {
        val projected = state.projectedState
        val gone = when (val modification = floating.effect.modification) {
            is SerializableModification.GrantKeyword -> !projected.hasKeyword(entityId, modification.keyword)
            is SerializableModification.GrantProtectionFromColor,
            is SerializableModification.GrantProtectionFromCardType -> true
            else -> false
        }
        return gone && projected.abilityGrantLost(entityId, floating.timestamp)
    }

    /**
     * The source's name as every player may read it: a face-down source (a morph that granted the
     * pump) shows its face-down name, not its face.
     */
    private fun publicSourceName(state: GameState, floating: ActiveFloatingEffect): String? {
        val name = floating.sourceName ?: return null
        return floating.sourceId?.let { nameVisibleToAll(state, it, name) } ?: name
    }

    /**
     * What a group of floating effects does: unconditional P/T changes summed into one, then each
     * other change once. A change that only holds under a condition (Restless Spire's first strike
     * "as long as it's your turn") says so, since the card may not show it right now.
     */
    private fun temporaryChanges(state: GameState, group: List<ActiveFloatingEffect>): List<String> {
        val (conditional, unconditional) = group.partition { it.effect.sourceCondition != null }
        val pumps = unconditional.mapNotNull { it.effect.modification as? SerializableModification.ModifyPowerToughness }
        val summedPump = if (pumps.isEmpty()) emptyList() else listOf(
            "${signed(pumps.sumOf { it.powerMod })}/${signed(pumps.sumOf { it.toughnessMod })}"
        )
        val others = unconditional.filter { it.effect.modification !is SerializableModification.ModifyPowerToughness }
            .mapNotNull { modificationSummary(state, it.effect.modification) }
        val whileTrue = conditional.mapNotNull { floating ->
            modificationSummary(state, floating.effect.modification)?.let { "$it as long as ${floating.effect.sourceCondition!!.description}" }
        }
        return summedPump + (others + whileTrue).distinct()
    }

    /** "Alice", "Gideon, Battle-Forged" or "Alice or Bob" — the defenders a must-attack mark names. */
    private fun defenderNames(state: GameState, defenderIds: Set<EntityId>): String =
        defenderIds
            .mapNotNull { id -> state.getEntity(id)?.let { it.get<PlayerComponent>()?.name ?: it.get<CardComponent>()?.name } }
            .ifEmpty { listOf("a chosen defender") }
            .joinToString(" or ")

    /** Whether a modification already has a badge that [lasting] can date: its own, or a damage or source shield's. */
    private fun hasOwnBadge(state: GameState, modification: SerializableModification): Boolean =
        modificationBadge(state, modification) != null ||
            modification is SerializableModification.PreventNextDamage ||
            modification is SerializableModification.RegenerationShield ||
            modification is SerializableModification.RemoveDamageShield ||
            modification is SerializableModification.PreventNextDamageFromSourceShield

    /** A short account of a stat or keyword change, or null for one the card's own display covers. */
    private fun modificationSummary(state: GameState, modification: SerializableModification): String? = when (modification) {
        is SerializableModification.ModifyPowerToughness ->
            "${signed(modification.powerMod)}/${signed(modification.toughnessMod)}"
        is SerializableModification.SetPowerToughness -> "base ${modification.power}/${modification.toughness}"
        is SerializableModification.SwitchPowerToughness -> "power and toughness switched"
        is SerializableModification.GrantKeyword -> keywordName(state, modification.keyword)
        is SerializableModification.RemoveKeyword -> "loses ${keywordName(state, modification.keyword)}"
        is SerializableModification.SetCantBeBlocked -> "can't be blocked"
        is SerializableModification.SetAssignsNoCombatDamage -> "assigns no combat damage"
        // A prevent-all shield's temporary badge says what it shields against (Indestructible
        // Aura, Fleeting Flight, Silhouette's targeted-cause form).
        is SerializableModification.PreventAllDamageTo -> when {
            modification.onlyCausedByObjectTargetingIt ->
                "damage from spells and abilities that target it is prevented"
            modification.sourceFilter != null ->
                "${if (modification.combatOnly) "combat damage" else "damage"} to it from ${modification.sourceFilter!!.sourcesPhrase()} is prevented"
            modification.combatOnly -> "combat damage to it is prevented"
            else -> "damage to it is prevented"
        }
        else -> null
    }

    private fun signed(amount: Int): String = if (amount >= 0) "+$amount" else "$amount"

    private fun keywordName(state: GameState, keyword: String): String =
        // "Bands with other" keywords carry their quality (and a card name) inside the string, so
        // they are decoded rather than lower-cased: `"bands with other legendary creatures"`.
        // So do card-type protections: "protection from creatures your opponents control"
        // (Crypsis), "protection from artifacts" (Razor Barrier).
        when {
            keyword.startsWith(com.wingedsheep.sdk.scripting.KeywordAbility.BandsWithOther.FAMILY_KEYWORD) ||
                keyword.startsWith(ProtectionScope.CardType.OPPONENTS_KEYWORD_PREFIX) ->
                com.wingedsheep.sdk.scripting.util.keywordDisplayText(keyword)
            keyword.startsWith(ProtectionScope.CardType.KEYWORD_PREFIX) ->
                "protection from ${com.wingedsheep.sdk.scripting.util.pluralNounPhrase(keyword.removePrefix(ProtectionScope.CardType.KEYWORD_PREFIX).lowercase())}"
            keyword.startsWith(ControllerProtection.PLAYER_KEYWORD_PREFIX) -> {
                val player = EntityId.of(keyword.removePrefix(ControllerProtection.PLAYER_KEYWORD_PREFIX))
                "protection from ${state.getEntity(player)?.get<PlayerComponent>()?.name ?: "that player"}"
            }
            else -> keyword.lowercase().replace('_', ' ')
        }

    /** This badge with its effect's end stated, both as a field and in the text a tooltip shows. */
    private fun ClientCardEffect.lasting(phrase: String?): ClientCardEffect {
        if (phrase == null) return this
        return copy(
            description = description?.let { "$it ($phrase)" } ?: phrase.replaceFirstChar { it.uppercase() },
            duration = phrase
        )
    }

    private fun modificationBadge(
        state: GameState,
        modification: SerializableModification
    ): ClientCardEffect? = when (modification) {
        // "Prevent all damage that would be dealt to this creature by target creature this turn"
        // (Stonewise Fortifier), or by a source chosen on resolution: name the muzzled source.
        is SerializableModification.PreventAllDamageFromSource -> {
            val sourceId = modification.damageSourceId
            val sourceName = state.getEntity(sourceId)?.get<CardComponent>()?.name
                ?.let { nameVisibleToAll(state, sourceId, it) } ?: "a chosen source"
            ClientCardEffect(
                effectId = "prevent_damage_from_${sourceId.value}",
                name = "Shielded from $sourceName",
                description = "Damage $sourceName would deal to this is prevented",
                icon = "prevent-damage"
            )
        }
        is SerializableModification.CantBeBlockedExceptByColor -> {
            val colorName = modification.color.lowercase().replaceFirstChar { it.uppercase() }
            ClientCardEffect(
                effectId = "cant_be_blocked_except_by_${modification.color.lowercase()}",
                name = "Evasion",
                description = "Can't be blocked except by $colorName creatures",
                icon = "evasion"
            )
        }
        // The filter-based sibling of the color case above (Speed, Young Avenger's "can't be
        // blocked this turn except by creatures with haste", Resilient Roadrunner). It routes
        // through the same projected evasion channel, so the block rules already enforced it
        // — only the badge was missing, leaving the restriction invisible to both players.
        is SerializableModification.CantBeBlockedExceptByCollection -> ClientCardEffect(
            effectId = "cant_be_blocked_except_by_collection",
            name = "Evasion",
            description = "Can't be blocked except by the chosen creatures or ${modification.alternativeFilter.description}",
            icon = "evasion"
        )
        is SerializableModification.CantBeBlockedExceptBy -> ClientCardEffect(
            effectId = "cant_be_blocked_except_by",
            name = "Evasion",
            description = "Can't be blocked except by ${modification.blockerFilter.description}",
            icon = "evasion"
        )
        is SerializableModification.MustBeBlockedByAll -> ClientCardEffect(
            effectId = "must_be_blocked_by_all",
            name = "Lure",
            description = "Must be blocked by all creatures able to block it",
            icon = "lure"
        )
        is SerializableModification.MustBeBlockedIfAble -> ClientCardEffect(
            effectId = "must_be_blocked",
            name = "Must Be Blocked",
            description = "Must be blocked if able",
            icon = "lure"
        )
        is SerializableModification.SetCantBlock -> ClientCardEffect(
            effectId = "cant_block",
            name = "Can't Block",
            description = "This creature can't block",
            icon = "cant-block"
        )
        // PreventNextDamage, RegenerationShield and RemoveDamageShield are totalled across all
        // floating effects into one badge each — see damageShieldBadges.
        is SerializableModification.PreventAllDamageDealtBy -> ClientCardEffect(
            effectId = "prevent_all_damage_dealt_by",
            name = "Silenced",
            description = if (modification.combatOnly) "All combat damage this creature would deal is prevented"
                else "All damage this creature would deal is prevented",
            icon = "prevent-damage"
        )
        is SerializableModification.SetCantAttack -> ClientCardEffect(
            effectId = "cant_attack",
            name = "Can't Attack",
            description = "This creature can't attack",
            icon = "cant-attack"
        )
        is SerializableModification.SetAttacksWithoutTapping -> ClientCardEffect(
            effectId = "attacks_without_tapping",
            name = "Won't Tap",
            description = "Attacking doesn't cause this creature to tap",
            icon = "condition-met"
        )
        is SerializableModification.AdaptAsThoughNoCountersShield -> ClientCardEffect(
            effectId = "adapt_as_though_no_counters",
            name = "Adapt Ready",
            description = "The next time this creature adapts this turn, it adapts as though it had no +1/+1 counters on it",
            icon = "condition-met"
        )
        is SerializableModification.CantBeRegenerated -> ClientCardEffect(
            effectId = "cant_be_regenerated",
            name = "No Regen",
            description = "This creature can't be regenerated",
            icon = "cant-attack"
        )
        is SerializableModification.ExileOnDeath -> ClientCardEffect(
            effectId = "exile_on_death",
            name = "Exile on Death",
            description = "If this creature would die, exile it instead",
            icon = "exile-on-death"
        )
        is SerializableModification.MustBlockSpecificAttacker -> {
            // Name the attacker. The pinned creature is not always the obvious one — an
            // ANY-bound "blocks that Wolf" trigger (Tolsimir, Midnight's Light) pins the
            // blocker to a creature other than the ability's source, and a defender who
            // guesses wrong only finds out when their declaration is rejected.
            val attackerName = state.getEntity(modification.attackerId)
                ?.get<CardComponent>()?.name
            ClientCardEffect(
                effectId = "must_block_${modification.attackerId}",
                name = "Must Block",
                description = if (attackerName != null) {
                    "This creature must block $attackerName this combat if able"
                } else {
                    "This creature must block a specific attacker if able"
                },
                icon = "must-attack"
            )
        }
        // The restriction mirror. Same reason to badge it: the defender otherwise discovers
        // the pairwise ban only when the block declaration bounces back.
        is SerializableModification.CantBlockSpecificAttacker -> {
            val attackerName = state.getEntity(modification.attackerId)
                ?.get<CardComponent>()?.name
            ClientCardEffect(
                effectId = "cant_block_${modification.attackerId}",
                name = "Can't Block",
                description = if (attackerName != null) {
                    "This creature can't block $attackerName"
                } else {
                    "This creature can't block a specific attacker"
                },
                icon = "cant-block"
            )
        }
        // Kardur, Doomscourge's group requirement. Badged on each creature it binds, like goad, so
        // the attacking player sees whom to send it at before declaring. One id per requirement
        // shape, so two of them on one creature stay two badges.
        is SerializableModification.SetMustAttack -> ClientCardEffect(
            effectId = "must_attack_group_${modification.otherThan?.value ?: modification.defenderRef?.entityId?.value ?: modification.defender.name}",
            name = "Must Attack",
            description = when (modification.defender) {
                MustAttackDefender.APlayer -> "This creature attacks a player each combat if able"
                MustAttackDefender.PlayerOtherThanYou -> {
                    val name = modification.otherThan
                        ?.let { state.getEntity(it)?.get<PlayerComponent>()?.name } ?: "the player who created this requirement"
                    "This creature attacks each combat if able and attacks a player other than $name if able"
                }
                MustAttackDefender.Source -> {
                    val name = modification.defenderRef
                        ?.let { state.getEntity(it.entityId)?.get<CardComponent>()?.name } ?: "the permanent that created this requirement"
                    "This creature attacks $name if able"
                }
                else -> "This creature attacks each combat if able"
            },
            icon = "must-attack"
        )
        // The unrestricted requirement (Culvert Ambusher). Badged for the same reason as
        // "Must Attack": the defending player finds out about it when their declaration is
        // rejected, which is far too late to be the first they hear of it.
        is SerializableModification.SetMustBlock -> ClientCardEffect(
            effectId = "must_block_this_turn",
            name = "Must Block",
            description = "This creature must block if able",
            icon = "must-attack"
        )
        // PreventAllCombatDamage and PreventCombatDamageFromGroup are not card-scoped — they hold
        // no affected entity at all — so they are badged on the player in
        // PlayerActiveEffectsProjector instead.
        is SerializableModification.PreventCombatDamageToAndBy -> ClientCardEffect(
            effectId = "prevent_combat_damage_to_and_by",
            name = "No Combat Dmg",
            description = "All combat damage dealt to and dealt by this creature is prevented",
            icon = "prevent-damage"
        )
        is SerializableModification.RedirectNextDamage -> {
            val amountText = modification.amount?.let { "$it" } ?: "all"
            ClientCardEffect(
                effectId = "redirect_next_damage",
                name = "Redirect $amountText",
                description = "${redirectedDamage(modification)} that would be dealt to this is redirected",
                icon = "redirect"
            )
        }
        is SerializableModification.RedirectCombatDamageToController -> ClientCardEffect(
            effectId = "redirect_combat_damage_to_controller",
            name = "Redirected",
            description = "Combat damage this creature would deal is dealt to its controller instead",
            icon = "redirect"
        )
        is SerializableModification.RemoveAllAbilities -> ClientCardEffect(
            effectId = "lost_all_abilities",
            name = "No Abilities",
            description = "This permanent has lost all abilities",
            icon = "lost-abilities"
        )
        // SetCreatureSubtypes is surfaced once in typeChangeBadges, using the projected state,
        // so superseded floating effects (e.g., an earlier Scout transform that
        // a later Soldier transform overrode) don't produce duplicate badges.
        // ChangeColor is surfaced once in colorChangeBadges from projected state (same reasoning).
        // Other modifications don't need badges (stats/keywords/types are shown elsewhere)
        else -> null
    }

    /**
     * Damage-prevention, regeneration and remove-damage shields on this card, each totalled across
     * every floating effect into one badge.
     */
    private fun damageShieldBadges(state: GameState, entityId: EntityId): List<ClientCardEffect> {
        // Each shield's amount and ending, so a shield that ends this turn and one that doesn't
        // read differently even when their totals match.
        val prevent = mutableListOf<Pair<String?, Int>>()
        val regeneration = mutableListOf<String?>()
        val removeDamage = mutableListOf<String?>()
        for (floatingEffect in state.floatingEffects) {
            if (entityId !in floatingEffect.effect.affectedEntities) continue
            val ending = durationPhrase(state, floatingEffect)
            when (val modification = floatingEffect.effect.modification) {
                is SerializableModification.PreventNextDamage -> prevent += ending to modification.remainingAmount
                is SerializableModification.RegenerationShield -> regeneration += ending
                is SerializableModification.RemoveDamageShield -> removeDamage += ending
                else -> {}
            }
        }

        val effects = mutableListOf<ClientCardEffect>()
        val preventDamageTotal = prevent.sumOf { it.second }
        if (preventDamageTotal > 0) {
            effects.add(
                ClientCardEffect(
                    effectId = "prevent_damage",
                    name = "Prevent $preventDamageTotal",
                    description = "Prevents the next $preventDamageTotal damage that would be dealt to this creature",
                    icon = "prevent-damage"
                ).lasting(combinedEnding(prevent.map { it.first }, prevent.map { it.second }))
            )
        }

        val regenerationShieldCount = regeneration.size
        if (regenerationShieldCount > 0) {
            val name = if (regenerationShieldCount > 1) "Regen x$regenerationShieldCount" else "Regen"
            effects.add(
                ClientCardEffect(
                    effectId = "regeneration",
                    name = name,
                    description = if (regenerationShieldCount > 1)
                        "Has $regenerationShieldCount regeneration shields (prevents destruction, taps, removes damage and from combat)"
                    else
                        "Has a regeneration shield (prevents destruction, taps, removes damage and from combat)",
                    icon = "regeneration"
                ).lasting(combinedEnding(regeneration, regeneration.map { 1 }))
            )
        }

        val removeDamageShieldCount = removeDamage.size
        if (removeDamageShieldCount > 0) {
            val name = if (removeDamageShieldCount > 1) "Shielded x$removeDamageShieldCount" else "Shielded"
            effects.add(
                ClientCardEffect(
                    effectId = "remove_damage_shield",
                    name = name,
                    description = "The next time this permanent would be destroyed this turn, " +
                        "remove all damage marked on it instead",
                    icon = "regeneration"
                ).lasting(combinedEnding(removeDamage, removeDamage.map { 1 }))
            )
        }
        return effects
    }

    /**
     * "The next time damage would be dealt to target creature this turn, destroy that creature
     * instead" (Kill-Suit Cultist): nothing about the creature changes until it would be dealt damage,
     * so badge it. Several alike each wait for a damage event of their own, and share one badge.
     */
    private fun nextDamageReplacedBadges(state: GameState, entityId: EntityId): List<ClientCardEffect> =
        state.grantedReplacementEffects
            .filter { it.duration is Duration.NextUse && it.replacement is ReplaceDamageWith && it.isSelfScopedTo(entityId) }
            .groupBy { it.replacement as ReplaceDamageWith }.entries.mapIndexed { index, (replacement, grants) ->
                val outcome = replacement.replacementEffect.description.replaceFirstChar { it.lowercase() }
                val times = if (grants.size > 1) "Each of the next ${grants.size} times" else "The next time"
                ClientCardEffect(
                    effectId = "next_damage_replaced_$index",
                    name = if (grants.size > 1) "Next damage replaced x${grants.size}" else "Next damage replaced",
                    description = "$times damage would be dealt to this permanent, $outcome instead",
                    icon = "redirect"
                ).lasting(Duration.EndOfTurn.description)
            }

    /**
     * A one-shot source shield ("the next time target creature would deal damage this turn, prevent
     * that damage" — Dazzling Reflection; with a reaction, Awe Strike and Deflecting Palm) is keyed
     * to the damage *source*, not to anything it protects, so badge the source: it is the permanent
     * whose next hit won't land.
     */
    private fun sourceShieldBadges(state: GameState, entityId: EntityId): List<ClientCardEffect> =
        state.floatingEffects.mapNotNull { floating ->
            val change = floating.effect.modification
            if (change is SerializableModification.AmplifyDamage && change.nextInstanceOf != null &&
                change.nextInstanceOf == state.objectRef(entityId) && change.multiplier == 2
            ) {
                val dealt = if (change.appliesTo.damageType == com.wingedsheep.sdk.scripting.events.DamageType.Combat) "combat damage" else "damage"
                return@mapNotNull ClientCardEffect(
                    effectId = "double_next_${floating.id}",
                    name = "Double next damage",
                    description = "The next time this would deal $dealt, it deals double that damage",
                    icon = "double-damage"
                ).lasting(durationPhrase(state, floating))
            }
            if (change is SerializableModification.AmplifyDamage && change.onlyFromSource != null &&
                change.onlyFromSource == state.objectRef(entityId) && change.multiplier == 2
            ) {
                return@mapNotNull ClientCardEffect(
                    effectId = "double_each_${floating.id}",
                    name = "Double damage",
                    description = "Each time this would deal damage this turn, it deals double that damage",
                    icon = "double-damage"
                ).lasting(durationPhrase(state, floating))
            }
            val mod = change as? SerializableModification.PreventNextDamageFromSourceShield
                ?: return@mapNotNull null
            if (mod.chosenSourceRef != null && mod.chosenSourceRef != state.objectRef(entityId)) return@mapNotNull null
            if (mod.damageSourceId != entityId) return@mapNotNull null
            val kind = if (mod.combatOnly) "combat damage" else "damage"
            val protectedName = floating.effect.affectedEntities.firstNotNullOfOrNull { protectedId ->
                if (protectedId in state.turnOrder) state.getEntity(protectedId)?.get<PlayerComponent>()?.name
                else state.getEntity(protectedId)?.get<CardComponent>()?.name
            }
            val recipient = when {
                mod.playersOnly -> " to a player"
                protectedName != null -> " to $protectedName"
                else -> ""
            }
            val outcome = when {
                !mod.preventDamage -> "it is still dealt, and a triggered ability resolves"
                mod.hasReaction -> "that damage is prevented and a triggered ability resolves"
                else -> "that damage is prevented"
            }
            ClientCardEffect(
                effectId = "source_shield_${floating.id}",
                name = if (mod.hasReaction) "Deflect" else "Prevent next damage",
                description = "The next time this would deal $kind$recipient, $outcome",
                icon = if (mod.hasReaction) "redirect" else "prevent-damage"
            ).lasting(durationPhrase(state, floating))
        }

    /**
     * The damage a redirection shield takes: "All combat damage from unblocked creatures" (Kjeldoran
     * Royal Guard), "The next 2 damage from Lightning Bolt" (Harm's Way).
     */
    private fun redirectedDamage(shield: SerializableModification.RedirectNextDamage): String = buildString {
        append(if (shield.amount == null && shield.scope == RedirectScope.CONTINUOUS) "All " else "The next ")
        shield.amount?.let { append("$it ") }
        if (shield.damageType != DamageType.Any) append("${shield.damageType.description} ")
        append("damage")
        (shield.chosenSource?.name ?: shield.sourceFilter?.pluralPermanentDescription)?.let { append(" from $it") }
    }

    /**
     * A class-wide redirection shield ("all damage that would be dealt to creatures you control is
     * dealt to that creature instead", Ascent of the Worthy) protects no listed permanent, so nothing
     * would show it. Badge the permanent that soaks the damage instead, worded as the card words it.
     */
    private fun redirectRecipientBadges(state: GameState, entityId: EntityId): List<ClientCardEffect> =
        state.floatingEffects.mapNotNull { floating ->
            val mod = floating.effect.modification as? SerializableModification.RedirectNextDamage
                ?: return@mapNotNull null
            val filter = mod.protectedFilter ?: return@mapNotNull null
            if (mod.redirectToId != entityId) return@mapNotNull null
            val verb = if (mod.optional) "may be dealt" else "is dealt"
            val source = publicSourceName(state, floating)?.let { "$it: " }.orEmpty()
            // A listed player rides alongside the class (Gideon's Sacrifice: "you and permanents you control").
            val you = if (floating.controllerId in floating.effect.affectedEntities) "you and " else ""
            ClientCardEffect(
                effectId = "redirect_recipient_${floating.id}",
                name = "Takes damage",
                description = "$source${redirectedDamage(mod)} that would be dealt to " +
                    "$you${filter.pluralPermanentDescription} $verb to this instead",
                icon = "redirect"
            ).lasting(durationPhrase(state, floating))
        }

    /** One [GoadRules] per state: it scans the whole battlefield, and [project] runs once per card. */
    @Volatile private var goadRulesCache: Pair<GameState, GoadRules>? = null

    private fun goadRulesFor(state: GameState): GoadRules {
        goadRulesCache?.let { (cached, rules) -> if (cached === state) return rules }
        return GoadRules(state, cardRegistry, predicateEvaluator).also { goadRulesCache = state to it }
    }

    /** Standing attack requirements that live on the creature as components: must attack, goad. */
    private fun combatRequirementBadges(state: GameState, entityId: EntityId): List<ClientCardEffect> {
        val effects = mutableListOf<ClientCardEffect>()

        // Check for MustAttackThisTurnComponent (e.g., Walking Desecration effect)
        val mustAttack = state.getEntity(entityId)?.has<MustAttackThisTurnComponent>() == true
        if (mustAttack) {
            effects.add(
                ClientCardEffect(
                    effectId = "must_attack_this_turn",
                    name = "Must Attack",
                    description = "This creature must attack this turn if able",
                    icon = "must-attack"
                )
            )
        }

        // Directed mark (encore tokens, Gideon, Battle-Forged): "attacks <defender> this turn if able".
        state.getEntity(entityId)?.get<MustAttackDefendersThisTurnComponent>()?.let { mark ->
            fun addRequirement(defenders: NamedAttackDefenders, window: String) {
                if (defenders.isEmpty()) return
                effects.add(
                    ClientCardEffect(
                        effectId = "must_attack_player_this_$window",
                        name = "Must Attack",
                        description = "This creature must attack ${defenderNames(state, defenders.current(state))} this $window if able",
                        icon = "must-attack"
                    )
                )
            }
            addRequirement(mark.defenders, "turn")
            addRequirement(mark.thisCombat, "combat")
        }

        // Waiting for its controller's next turn (Gideon, Battle-Forged).
        state.getEntity(entityId)?.get<MustAttackNextTurnComponent>()?.let { mark ->
            val named = mark.defenders.current(state)
            val whom = if (named.isEmpty()) "" else " ${defenderNames(state, named)}"
            effects.add(
                ClientCardEffect(
                    effectId = "must_attack_next_turn",
                    name = "Must Attack",
                    description = "This creature must attack$whom during its controller's next turn if able",
                    icon = "must-attack"
                )
            )
        }

        if (state.getEntity(entityId)?.has<MustAttackNextCombatComponent>() == true) {
            effects.add(
                ClientCardEffect(
                    effectId = "must_attack_next_combat",
                    name = "Must Attack",
                    description = "This creature must attack during its controller's next combat if able",
                    icon = "must-attack"
                )
            )
        }

        // Goaded (CR 701.15), by a resolved goad or a Goaded static. Surfaces the standing
        // combat requirement on the creature so opposing combat decisions are obvious
        // without the player having to recall who goaded it.
        val goaderIds = if (entityId in state.getBattlefield()) goadRulesFor(state).goadersOf(entityId) else emptySet()
        if (goaderIds.isNotEmpty()) {
            val goaderNames = goaderIds
                .mapNotNull { state.getEntity(it)?.get<PlayerComponent>()?.name }
                .ifEmpty { listOf("an opponent") }
            val goaderList = when (goaderNames.size) {
                1 -> goaderNames.single()
                2 -> "${goaderNames[0]} and ${goaderNames[1]}"
                else -> goaderNames.dropLast(1).joinToString(", ") + ", and " + goaderNames.last()
            }
            effects.add(
                ClientCardEffect(
                    effectId = "goaded",
                    name = "Goaded",
                    description = "This creature attacks each combat if able and attacks " +
                        "a player other than $goaderList if able",
                    icon = "must-attack"
                )
            )
        }
        return effects
    }

    /**
     * "type-change" badges: creature subtypes set or added, card types replaced, basic land types
     * replaced. Each is computed from projected state (rather than per floating effect) so
     * superseded transformations don't produce duplicate badges (e.g., Figure of Fable Scout →
     * Soldier).
     */
    private fun typeChangeBadges(
        state: GameState,
        entityId: EntityId,
        projectedState: ProjectedState
    ): List<ClientCardEffect> {
        val baseCardComponent = state.getEntity(entityId)?.get<CardComponent>()
        val baseSubtypes = baseCardComponent?.typeLine?.subtypes?.map { it.value }?.toSet() ?: emptySet()
        return creatureSubtypeChangeBadges(state, entityId, projectedState, baseCardComponent, baseSubtypes) +
            cardTypeChangeBadges(state, entityId, projectedState, baseCardComponent) +
            landTypeChangeBadges(state, entityId, projectedState, baseSubtypes)
    }

    /**
     * Surface a single "type-change" badge when projected creature subtypes diverge from what the
     * printed card art shows.
     */
    private fun creatureSubtypeChangeBadges(
        state: GameState,
        entityId: EntityId,
        projectedState: ProjectedState,
        baseCardComponent: CardComponent?,
        baseSubtypes: Set<String>
    ): List<ClientCardEffect> {
        val projectedSubtypes = projectedState.getSubtypes(entityId)
        val hasSetCreatureSubtypes = state.floatingEffects.any {
            entityId in it.effect.affectedEntities &&
                it.effect.modification is SerializableModification.SetCreatureSubtypes
        }
        // "Is all creature types" (Undercover Skrull's graveyard-gated static, Stalactite
        // Dagger) projects every creature type. The type line deliberately collapses back to the
        // printed subtypes rather than rendering ~150 of them, and a *granted* all-types has no
        // CHANGELING keyword to badge — so without this the state is invisible. Checked before
        // the diff branches below, which would otherwise try to list every type.
        val isEveryCreatureType = hasEveryCreatureType(projectedSubtypes)
        val hasChangelingKeyword = baseCardComponent?.baseKeywords?.contains(Keyword.CHANGELING) == true
        if (isEveryCreatureType) {
            // A *native* changeling already reads off its printed keyword badge; only a
            // granted all-types needs one of its own.
            if (hasChangelingKeyword) return emptyList()
            return listOf(
                ClientCardEffect(
                    effectId = "all_creature_types",
                    name = "All types",
                    description = "Is every creature type",
                    icon = "type-change"
                )
            )
        }
        if (hasSetCreatureSubtypes) {
            if (projectedSubtypes.isEmpty() || projectedSubtypes == baseSubtypes) return emptyList()
            val joined = projectedSubtypes.joinToString(" ")
            return listOf(
                ClientCardEffect(
                    effectId = "type_changed",
                    name = joined,
                    description = "Creature types are now $joined",
                    icon = "type-change"
                )
            )
        }
        // AddSubtype floating effects (e.g. Curious Colossus "becomes a Coward
        // in addition to its other types") don't replace the printed subtypes,
        // so the projected vs base diff is the right signal — but we read the
        // values straight from the floating effects so CHANGELING (which
        // projects every creature type) doesn't flood the badge.
        val addedSubtypes = state.floatingEffects
            .filter { entityId in it.effect.affectedEntities }
            .mapNotNull { (it.effect.modification as? SerializableModification.AddSubtype)?.subtype }
            .filter { it !in baseSubtypes }
            .distinct()
        if (addedSubtypes.isEmpty()) return emptyList()
        val joined = addedSubtypes.joinToString(" ")
        return listOf(
            ClientCardEffect(
                effectId = "type_added",
                name = "+$joined",
                description = "Also ${if (joined.first().lowercaseChar() in "aeiou") "an" else "a"} $joined in addition to its other types",
                icon = "type-change"
            )
        )
    }

    /**
     * Surface a "type-change" badge when a permanent's CARD TYPES are replaced by a type-changing
     * effect (Kitesail Larcenist "becomes a Treasure artifact", Song of the Dryads "becomes a Forest
     * land", Polymorphist's Jest "becomes a Frog"). This is the full-replacement modification
     * (SetCardTypes); additive "becomes a creature in addition to its other types" animate effects
     * use AddType and don't trip this. The printed art still reads as the original object, so the
     * badge makes the new type visible and pairs with the P/T box vanishing (CR 208.3). Driven from
     * projected state so superseded transformations don't stack, and the projected subtypes ride
     * along ("Artifact — Treasure").
     */
    private fun cardTypeChangeBadges(
        state: GameState,
        entityId: EntityId,
        projectedState: ProjectedState,
        baseCardComponent: CardComponent?
    ): List<ClientCardEffect> {
        val hasSetCardTypes = state.floatingEffects.any {
            entityId in it.effect.affectedEntities &&
                it.effect.modification is SerializableModification.SetCardTypes
        }
        if (!hasSetCardTypes) return emptyList()
        val baseTypes = baseCardComponent?.typeLine?.cardTypes?.map { it.name }?.toSet() ?: emptySet()
        val projectedTypes = projectedState.getTypes(entityId)
        if (projectedTypes.isEmpty() || projectedTypes == baseTypes) return emptyList()
        val typeWords = CardType.entries
            .filter { it.name in projectedTypes }
            .map { it.displayName }
        val subtypeWords = projectedState.getSubtypes(entityId).toList()
        val newTypeLine = buildString {
            append(typeWords.joinToString(" "))
            if (subtypeWords.isNotEmpty()) append(" — ").append(subtypeWords.joinToString(" "))
        }
        return listOf(
            ClientCardEffect(
                effectId = "card_type_changed",
                name = newTypeLine,
                description = "Card type is now $newTypeLine",
                icon = "type-change"
            )
        )
    }

    /**
     * Surface a "type-change" badge when a land's basic land types are replaced (e.g., Slimy Kavu /
     * Dream Thrush "target land becomes a Swamp"). The type line text already reflects this, but a
     * battlefield permanent is read by its art, so the badge makes the change visible. Driven from
     * projected state so superseded transformations (re-targeting the same land) don't stack.
     * Dream Thrush's chosen-type variant resolves to a concrete SetBasicLandTypes at execution time,
     * so the floating effect is always SetBasicLandTypes here.
     */
    private fun landTypeChangeBadges(
        state: GameState,
        entityId: EntityId,
        projectedState: ProjectedState,
        baseSubtypes: Set<String>
    ): List<ClientCardEffect> {
        val hasSetBasicLandTypes = state.floatingEffects.any {
            entityId in it.effect.affectedEntities &&
                it.effect.modification is SerializableModification.SetBasicLandTypes
        }
        if (!hasSetBasicLandTypes) return emptyList()
        val basicLandTypes = Subtype.ALL_BASIC_LAND_TYPES
        val baseLandTypes = baseSubtypes.filter { it in basicLandTypes }.toSet()
        val projectedLandTypes = projectedState.getSubtypes(entityId)
            .filter { it in basicLandTypes }
        if (projectedLandTypes.isEmpty() || projectedLandTypes.toSet() == baseLandTypes) return emptyList()
        val joined = projectedLandTypes.joinToString(" ")
        return listOf(
            ClientCardEffect(
                effectId = "land_type_changed",
                name = joined,
                description = "Land types are now $joined",
                icon = "type-change"
            )
        )
    }

    /**
     * Surface a single "color-change" badge when a ChangeColor floating effect is replacing this
     * entity's colors. Driven from projected state so superseded transformations don't stack (Tam
     * re-targeting same creature).
     */
    private fun colorChangeBadges(
        state: GameState,
        entityId: EntityId,
        projectedState: ProjectedState
    ): List<ClientCardEffect> {
        val hasChangeColor = state.floatingEffects.any {
            entityId in it.effect.affectedEntities &&
                it.effect.modification is SerializableModification.ChangeColor
        }
        if (!hasChangeColor) return emptyList()
        val baseCardComponent = state.getEntity(entityId)?.get<CardComponent>()
        val baseColors = baseCardComponent?.colors?.map { it.name }?.toSet() ?: emptySet()
        val projectedColors = projectedState.getColors(entityId)
        if (projectedColors == baseColors) return emptyList()
        val name = when {
            projectedColors.isEmpty() -> "Colorless"
            projectedColors.size == 5 -> "All Colors"
            else -> projectedColors.joinToString(" ") {
                it.lowercase().replaceFirstChar { c -> c.uppercase() }
            }
        }
        return listOf(
            ClientCardEffect(
                effectId = "color_changed",
                name = name,
                description = "Colors are now $name",
                icon = "color-change"
            )
        )
    }

    /**
     * Badge a permanent whose next damage a [SerializableModification.PreventNextDamageFromMatching]
     * shield would prevent (Circle of Solace's chosen creature type), so the attacking player can
     * see it before damage.
     */
    private fun matchingSourceDamagePreventedBadges(
        state: GameState,
        entityId: EntityId,
        projectedState: ProjectedState
    ): List<ClientCardEffect> {
        val floatingEffect = state.floatingEffects.firstOrNull { floatingEffect ->
            val modification = floatingEffect.effect.modification
            modification is SerializableModification.PreventNextDamageFromMatching &&
                predicateEvaluator.matches(
                    state, projectedState, entityId, modification.filter,
                    PredicateContext(controllerId = floatingEffect.controllerId)
                )
        } ?: return emptyList()
        val protectedName = floatingEffect.effect.affectedEntities.firstNotNullOfOrNull { protectedId ->
            state.getEntity(protectedId)?.let { it.get<PlayerComponent>()?.name ?: it.get<CardComponent>()?.name }
        } ?: "its recipient"
        return listOf(
            ClientCardEffect(
                effectId = "damage_prevented_next_${floatingEffect.id.value}",
                name = "Damage Prevented",
                description = "The next time this would deal damage to $protectedName this turn, that damage is prevented",
                icon = "prevent-damage"
            )
        )
    }

    /**
     * Surface temporarily-granted abilities (triggered / activated / cast-keyword / static). E.g.
     * Sygg, Wanderwine Wisdom grants a draw-on-combat-damage trigger until end of turn; Songcrafter
     * Mage grants harmonize to a graveyard spell. The grant is real game state but the printed
     * oracle text on the recipient doesn't reflect it, so without a badge a player can't see it.
     *
     * The *same* ability can be granted to one permanent more than once — a land earthbended
     * twice holds two separate grant entries of the identical "return it tapped" trigger. To the
     * player they're one ability, so dedupe by the shown description and emit a single badge
     * instead of stacking duplicate "Granted Ability" tiles.
     */
    private fun grantedAbilityBadges(
        state: GameState,
        entityId: EntityId,
        seenDescriptions: MutableSet<String>
    ): List<ClientCardEffect> {
        val effects = mutableListOf<ClientCardEffect>()
        fun grant(effectId: String, description: String, name: String = "Granted Ability") {
            if (!seenDescriptions.add(description)) return
            effects.add(
                ClientCardEffect(
                    effectId = effectId,
                    name = name,
                    description = description,
                    icon = "granted-ability"
                )
            )
        }
        val copyContainer = state.getEntity(entityId)
        if (copyContainer?.has<com.wingedsheep.engine.state.components.identity.FaceDownComponent>() != true &&
            !state.projectedState.hasLostAllAbilities(entityId)
        ) {
            for (ability in copyContainer?.get<CardComponent>()?.copyTriggeredAbilities.orEmpty()) {
                grant("copy_trig_${ability.id.value}", ability.description)
            }
            for (ability in copyContainer?.get<CardComponent>()?.copyActivatedAbilities.orEmpty()) {
                grant("copy_act_${ability.id.value}", ability.description)
            }
        }
        val triggers = if (state.stickerSheets.isEmpty()) state.grantedTriggeredAbilities
            else state.grantedTriggeredAbilities + state.stickerGrants.triggered
        for (granted in triggers) {
            if (granted.entityId != entityId) continue
            if (!com.wingedsheep.engine.mechanics.durations.GrantDurationGate.triggeredGrantLive(state, granted)) continue
            grant("granted_trig_${granted.ability.id.value}", granted.ability.description)
        }
        for (granted in state.grantedStateTriggeredAbilities) {
            if (granted.entityId != entityId) continue
            if (state.projectedState.abilityGrantLost(entityId, granted.timestamp)) continue
            grant("granted_state_trig_${granted.ability.id.value}", granted.ability.description)
        }
        for (granted in state.activeActivatedGrants) {
            if (granted.entityId != entityId) continue
            if (com.wingedsheep.engine.mechanics.durations.GrantDurationGate.activatedGrantLost(state.projectedState, granted)) continue
            if (state.projectedState.graveyardGrantLost(entityId, granted.timestamp)) continue
            grant("granted_act_${granted.ability.id.value}", granted.ability.description)
        }
        for (granted in state.grantedKeywordAbilities) {
            if (granted.entityId != entityId) continue
            if (state.projectedState.abilityGrantLost(entityId, granted.timestamp)) continue
            if (state.projectedState.graveyardGrantLost(entityId, granted.timestamp)) continue
            grant("granted_kw_${granted.ability.keyword?.name ?: "keyword"}", grantedKeywordDescription(state, granted))
        }
        // Granted *static* abilities (e.g. Cavern Stomper's "{3}{G}: can't be blocked by creatures
        // with power 2 or less"). These live in their own GameState list — combat reads them directly
        // rather than through the layer system — so they never reach the projected keyword set that
        // feeds `abilityFlags`. Without this badge the grant is invisible after it resolves.
        for (granted in state.projectedState.liveStaticGrants) {
            if (granted.entityId != entityId) continue
            // A quality the effect only states (detain) is no ability, so the badge doesn't claim one.
            grant(
                "granted_static_${granted.ability.description.hashCode()}",
                granted.ability.description,
                name = if (granted.isAbility) "Granted Ability" else "Ongoing Effect",
            )
        }
        return effects
    }

    /**
     * The text of a granted keyword ability. One that costs "its mana cost" has a price per half on a
     * split card, so both are shown ("Flashback {G} or Flashback {W}"), never the combined cost no
     * cast pays (CR 709.3a).
     */
    private fun grantedKeywordDescription(state: GameState, granted: GrantedKeywordAbility): String {
        val cardDef = state.getEntity(granted.entityId)?.get<CardComponent>()?.let { cardRegistry.getCard(it.cardDefinitionId) }
        if (!granted.costIsManaCost || cardDef?.isSplit != true) return granted.ability.description
        return cardDef.cardFaces
            .mapNotNull { granted.abilityFor(state, cardDef, castAs = cardDef.copy(manaCost = it.manaCost))?.description }
            .distinct().joinToString(" or ")
    }

    /**
     * Printed "can't be blocked by more than N" restrictions (incl. the conditional descend form,
     * e.g. Akawalli's descend-8) are read directly by BlockPhaseManager, never through the layer
     * system, so they never reach the projected keyword set / abilityFlags and get no keyword chip.
     * Surface an active one as a badge so the restriction is visible in play.
     */
    private fun blockRestrictionBadges(
        state: GameState,
        entityId: EntityId,
        seenDescriptions: MutableSet<String>
    ): List<ClientCardEffect> {
        val container = state.getEntity(entityId) ?: return emptyList()
        val cardDefForRestrictions = state.functioningCardDefinition(entityId, cardRegistry) ?: return emptyList()
        val restrictionController = state.projectedState.getController(entityId) ?: return emptyList()
        val effects = mutableListOf<ClientCardEffect>()
        for (ability in cardDefForRestrictions.script.staticAbilities.withTextChangesOf(state, entityId)) {
            val active = visibility.activeStaticAbility(state, ability, entityId, restrictionController)
            if (active is CantBeBlockedByMoreThan && active.filter.scope is Scope.Self) {
                val description = active.description.replaceFirstChar { it.uppercase() }
                if (seenDescriptions.add(description)) {
                    effects.add(
                        ClientCardEffect(
                            effectId = "block_restriction_${description.hashCode()}",
                            name = "Evasion",
                            description = description,
                            icon = "evasion"
                        )
                    )
                }
            }
        }
        return effects
    }

    /**
     * Printed "can attack despite defender" (Shipwreck Sentry, Mechan Shieldmate, …) and the
     * temporary Krotiq-style grant are read directly by AttackRestrictionRules, never through the
     * layer system, so they never reach the projected keyword set / abilityFlags. Surface a badge
     * while the creature actually has Defender AND the restriction is currently lifted, so the
     * player can see a Defender that can presently attack (e.g. after an artifact entered this
     * turn). Shares DefenderBypass with the attack-legality rule so the badge shows exactly when
     * the attack would be allowed.
     */
    private fun defenderBypassBadges(
        state: GameState,
        entityId: EntityId,
        seenDescriptions: MutableSet<String>
    ): List<ClientCardEffect> {
        val restrictionController = state.projectedState.getController(entityId) ?: return emptyList()
        if (!state.projectedState.hasKeyword(entityId, Keyword.DEFENDER)) return emptyList()
        if (!DefenderBypass.isActive(state, entityId, restrictionController, cardRegistry, predicateEvaluator = predicateEvaluator)) return emptyList()
        val description = "Can attack despite defender"
        if (!seenDescriptions.add(description)) return emptyList()
        return listOf(
            ClientCardEffect(
                effectId = "can_attack_despite_defender",
                name = "Can Attack",
                description = description,
                icon = "can-attack"
            )
        )
    }

    /**
     * A tapped creature that a `CanBlockAsThoughUntapped` static (Masako the Humorless) currently
     * covers. Tapped normally reads as "can't block", so the badge tells the player this one still
     * can. Shares TappedBlockBypass with the blocker-legality paths so the badge shows exactly when
     * the block would be allowed.
     */
    private fun tappedBlockBypassBadges(state: GameState, entityId: EntityId): List<ClientCardEffect> {
        val container = state.getEntity(entityId) ?: return emptyList()
        if (!container.has<TappedComponent>()) return emptyList()
        if (!state.projectedState.isCreature(entityId)) return emptyList()
        if (!TappedBlockBypass.isActive(state, entityId, cardRegistry, predicateEvaluator)) return emptyList()
        return listOf(
            ClientCardEffect(
                effectId = "can_block_while_tapped",
                name = "Can Block",
                description = "Can block as though it were untapped",
                icon = "can-block"
            )
        )
    }
}

private val CREATURE_TYPE_COUNT = Subtype.ALL_CREATURE_TYPES.toSet().size

/**
 * Whether [subtypes] covers every creature type — printed changeling, granted changeling, or an
 * "is all creature types" static (Undercover Skrull, Stalactite Dagger). Two places need the
 * same answer and must not drift: the type line collapses back to the printed subtypes rather
 * than rendering ~150 entries, and the badge builder substitutes a single "All types" badge.
 */
internal fun hasEveryCreatureType(subtypes: Collection<String>): Boolean {
    if (subtypes.size < CREATURE_TYPE_COUNT) return false
    // Hash once: one caller hands us a List, and a linear `in` per creature type would make
    // this ~150 scans of it on every card of every state transform.
    val lookup = if (subtypes is Set<String>) subtypes else subtypes.toSet()
    return Subtype.ALL_CREATURE_TYPES.all { it in lookup }
}

/**
 * A source filter as the sources it names: a bare color reads "colorless sources" / "red sources"
 * (Lithomancer's Focus), anything with a type noun reads as its own description ("attacking
 * creatures").
 */
internal fun GameObjectFilter.sourcesPhrase(): String {
    val bareColor = cardPredicates.isNotEmpty() && cardPredicates.all {
        it is CardPredicate.HasColor || it is CardPredicate.NotColor || it == CardPredicate.IsColorless ||
            it == CardPredicate.IsMulticolored || it == CardPredicate.IsMonocolored
    } && statePredicates.isEmpty() && controllerPredicate == null && anyOf.isEmpty()
    return if (bareColor) "$description sources" else description
}
