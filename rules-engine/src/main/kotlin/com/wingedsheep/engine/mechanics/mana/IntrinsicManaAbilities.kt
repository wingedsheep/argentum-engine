package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.mechanics.layers.ProjectedState
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.AbilityId
import com.wingedsheep.sdk.scripting.ActivatedAbility
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.effects.AddManaEffect

/**
 * Intrinsic mana abilities granted by basic land subtypes (CR 305.7).
 *
 * A land with the Plains/Island/Swamp/Mountain/Forest subtype has the intrinsic
 * mana ability "{T}: Add {W/U/B/R/G}.", regardless of whether the card definition
 * declares it. This applies to non-basic lands that gain a basic land type via
 * type-changing effects (e.g. shock lands like Steam Vents, fetches, Sea's Claim)
 * and to basic lands themselves.
 *
 * Both [com.wingedsheep.engine.legalactions.enumerators.ManaAbilityEnumerator] and
 * [com.wingedsheep.engine.handlers.actions.ability.ActivateAbilityHandler] derive
 * intrinsic abilities from the projected basic-land subtypes via this helper, so
 * legal-action enumeration, validation, and resolution all agree.
 */
object IntrinsicManaAbilities {

    private val SUBTYPE_TO_COLOR: Map<String, Color> = mapOf(
        "Plains" to Color.WHITE,
        "Island" to Color.BLUE,
        "Swamp" to Color.BLACK,
        "Mountain" to Color.RED,
        "Forest" to Color.GREEN,
    )

    /** A land gaining a basic land type keeps its own mana abilities (CR 305.7). Setting
     * the type instead strips its rules text. Some definitions (snow basics) spell out the
     * subtype's implicit tap ability, which should still appear only once.
     */
    internal fun printedManaAbility(
        ability: ActivatedAbility,
        projected: ProjectedState,
        entityId: EntityId
    ): Boolean {
        if (!ability.isManaAbility || ability.activateFromZone != Zone.BATTLEFIELD ||
            projected.hasLostManaAbilities(entityId) || projected.hasBasicLandTypesSetByEffect(entityId)
        ) return false
        val mana = ability.effect as? AddManaEffect ?: return true
        if (ability.cost != AbilityCost.Tap || !projected.hasType(entityId, "LAND")) return true
        // A newly gained subtype can give a second copy of a genuine printed ability
        // (Urborg plus Blanket of Night, CR 113.2c). Deduplicate only a printed land type — also
        // when a text change has since reworded it: the spelled-out ability is the type's own.
        val printed = projected.getBaseState().getEntity(entityId)?.get<CardComponent>()?.typeLine ?: return true
        return !printed.isLand || printed.subtypes.none { subtype ->
            SUBTYPE_TO_COLOR[subtype.value] == mana.color && mana == AddManaEffect(mana.color)
        }
    }

    /**
     * Ability removal strips the intrinsic tap too, unless it accompanies a basic type change.
     * Face-down status hides printed abilities but a basic land subtype on the public face
     * still grants its own intrinsic ability (CR 305.6, Yedora).
     */
    internal fun retainsIntrinsic(projected: ProjectedState, entityId: EntityId): Boolean {
        val values = projected.getProjectedValues(entityId) ?: return false
        return !values.lostAllAbilities || values.keepsManaAbilities || projected.hasBasicLandTypesSetByEffect(entityId)
    }

    /**
     * Derives the intrinsic mana abilities a battlefield entity has from its
     * projected basic-land subtypes. Returns an empty list for non-lands and for
     * lands without basic land subtypes (those use the card definition's own
     * activated abilities instead).
     */
    fun forEntity(
        state: GameState,
        projected: ProjectedState,
        entityId: EntityId,
    ): List<ActivatedAbility> {
        if (!projected.hasType(entityId, "LAND")) return emptyList()

        return forSubtypes(projected.getSubtypes(entityId))
    }

    /**
     * The intrinsic mana abilities a land *card* has off the battlefield, from its printed basic
     * land types — for effects that read abilities of cards in other zones (Mirran Safehouse's
     * "all activated abilities of all land cards in all graveyards"). Off the battlefield there is
     * no projection, so the base type line is the card's type line.
     */
    fun forCard(card: CardComponent): List<ActivatedAbility> {
        if (!card.typeLine.isLand) return emptyList()
        return forSubtypes(card.typeLine.subtypes.map { it.value }.toSet())
    }

    private fun forSubtypes(subtypes: Set<String>): List<ActivatedAbility> =
        SUBTYPE_TO_COLOR.entries
            .filter { (subtype, _) -> subtype in subtypes }
            .map { build(it.value) }

    /**
     * Looks up an intrinsic mana ability by id. Used by the activation handler so
     * that an `ActivateAbility` action carrying [AbilityId.intrinsicMana] resolves
     * even though no card definition declares it.
     */
    fun lookup(abilityId: AbilityId): ActivatedAbility? {
        if (!abilityId.value.startsWith(INTRINSIC_PREFIX)) return null
        val symbol = abilityId.value.removePrefix(INTRINSIC_PREFIX).singleOrNull() ?: return null
        val color = Color.fromSymbol(symbol) ?: return null
        return build(color)
    }

    private fun build(color: Color): ActivatedAbility = ActivatedAbility(
        id = AbilityId.intrinsicMana(color.symbol),
        cost = AbilityCost.Tap,
        effect = AddManaEffect(color),
        isManaAbility = true,
        timing = TimingRule.ManaAbility,
    )

    private const val INTRINSIC_PREFIX = "intrinsic_mana_"
}
