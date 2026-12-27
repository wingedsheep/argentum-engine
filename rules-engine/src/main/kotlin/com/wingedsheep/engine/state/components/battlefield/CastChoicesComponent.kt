package com.wingedsheep.engine.state.components.battlefield

import com.wingedsheep.engine.state.Component
import com.wingedsheep.engine.state.ComponentContainer
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.ObjectRef
import com.wingedsheep.engine.state.components.stack.SpellOnStackComponent
import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.ChoiceSlot
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * One value locked into a [ChoiceSlot] as a spell was cast / as a permanent entered. A heterogeneous
 * bag needs a small sealed value type so color / type / mode / creature / number / flag choices can
 * all live in one map.
 */
@Serializable
sealed interface ChoiceValue {
    /** A chosen color (e.g. Riptide Replicator's chosen color). */
    @SerialName("ChoiceValue.Color")
    @Serializable
    data class ColorChoice(val color: Color) : ChoiceValue

    /**
     * Several distinct chosen colors, in WUBRG order — "choose two colors" (Tablet of the Guilds,
     * `EntersWithChoice(COLOR, colorCount = 2)`). Never a single color: one is a [ColorChoice], so
     * the "the chosen color" readers keep their one-color meaning. Read through [chosenColors].
     */
    @SerialName("ChoiceValue.Colors")
    @Serializable
    data class ColorsChoice(val colors: List<Color>) : ChoiceValue {
        init { require(colors.size > 1) { "ColorsChoice holds two or more colors; one is a ColorChoice" } }
    }

    /** A chosen string — creature type, basic land type, or named mode id. */
    @SerialName("ChoiceValue.Text")
    @Serializable
    data class TextChoice(val text: String) : ChoiceValue

    /** Public mode choices made by each player as the permanent entered. */
    @SerialName("ChoiceValue.ModesByPlayer")
    @Serializable
    data class ModesByPlayer(val answers: Map<EntityId, String>) : ChoiceValue

    /**
     * A chosen entity (e.g. Dauntless Bodyguard's chosen creature). [generation] is the chosen
     * object's [com.wingedsheep.engine.state.ObjectRef.generation] when it was chosen, so a reader
     * can tell that object from a later one the same card becomes (CR 400.7); null for a player or
     * a choice recorded before the stamp existed.
     */
    @SerialName("ChoiceValue.Entity")
    @Serializable
    data class EntityChoice(val entityId: EntityId, val generation: Long? = null) : ChoiceValue {
        /** The chosen object, or null when it was recorded without a generation. */
        val objectRef: ObjectRef? get() = generation?.let { ObjectRef(entityId, it) }
    }

    /** A chosen number (e.g. the X declared for a `blight X` additional cost). */
    @SerialName("ChoiceValue.Number")
    @Serializable
    data class NumberChoice(val amount: Int) : ChoiceValue

    /**
     * An ordered set of entities, each with the battlefield-entry stamp it had when recorded, so a
     * reader can tell whether an entity is still that same object (CR 400.7) — e.g. the creatures
     * that convoked a spell ([ChoiceSlot.CONVOKED_CREATURES]).
     */
    @SerialName("ChoiceValue.Entities")
    @Serializable
    data class EntitiesChoice(val entryStamps: Map<EntityId, Long>) : ChoiceValue {
        val entityIds: Set<EntityId> get() = entryStamps.keys
    }

    /** A boolean choice that is simply present or absent (e.g. "this spell was kicked"). */
    @SerialName("ChoiceValue.Flag")
    @Serializable
    data object Flag : ChoiceValue
}

/**
 * The choices locked in as a spell was cast / as a permanent entered (CR 601.2b), carried durably on
 * the same entity as it resolves onto the battlefield. This is the immutable-ECS analogue of Forge's
 * per-object SVar bag and mtgish's named bindings (`ValueX` / `TheChosenColor`): a permanent can read
 * "the X I was cast with" or "the color I was made with" from a triggered or activated ability long
 * after the spell has left the stack.
 *
 * Phase 2 of the cast-time-choices design (`backlog/cast-time-choices-and-inherited-x.md`) folds the
 * former one-off components (`ChosenColorComponent`, `ChosenCreatureTypeComponent`,
 * `ChosenLandTypeComponent`, `ChosenModeComponent`, `ChosenCreatureComponent`, `WasKickedComponent`)
 * into this single bag, plus the blight additional-cost amount. The reads happen through the
 * accessor helpers below ([chosenColor], [chosenCreatureType], …) and the SDK readers
 * [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastX] /
 * [com.wingedsheep.sdk.scripting.values.DynamicAmount.CastChoice] /
 * [com.wingedsheep.sdk.scripting.conditions.CastChoiceMade] /
 * [com.wingedsheep.sdk.scripting.conditions.CastChoiceIs].
 *
 * Lifecycle (relies on the entity id being stable across the stack→battlefield boundary):
 *  - The cast-determined choices ([x], kicked, blight) are stamped in
 *    `StackResolver.enterPermanentOnBattlefield`; the as-it-enters choices ([chosen] color / type /
 *    mode / …) are merged in by the `EntersWithChoice` continuation resumers. While on the stack the
 *    cast X still lives on `SpellOnStackComponent.xValue`, so `CastX` reads that there.
 *  - Stripped on leaving the battlefield ([com.wingedsheep.engine.handlers.effects.ZoneMovementUtils.stripBattlefieldComponents]):
 *    a card that changes zones is a new object (CR 400.7) and no longer remembers how it was cast.
 *    The cast X is preserved as last-known information on the leave
 *    [com.wingedsheep.engine.core.ZoneChangeEvent] so dies/leaves triggers can still read it.
 *  - Not a copiable value (CR 707.2): a copy of a *permanent* (Clone) never receives it.
 */
@Serializable
data class CastChoicesComponent(
    /** The value chosen for `{X}` as this object was cast. Only present for spells cast with `{X}`. */
    val x: Int? = null,
    /** The per-[ChoiceSlot] values locked in for this object. */
    val chosen: Map<ChoiceSlot, ChoiceValue> = emptyMap(),
    /**
     * The spell's "as you cast this spell" captures (CR 601.2i), by name, carried over from
     * `SpellOnStackComponent.castTimeValues` as the spell resolved into this permanent, so its
     * enters trigger or enters-with replacement can read "if you controlled a Dragon as you cast
     * this spell" (Orator of Ojutai, Scaleguard Sentinels) via
     * [com.wingedsheep.sdk.scripting.values.DynamicAmount.CapturedAtCast].
     */
    val castTimeValues: Map<String, Int> = emptyMap(),
    /** Card names already chosen by this object's resolving abilities, including declined copies. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val notedCardNames: Set<String> = emptySet()
) : Component {
    /** Return a copy with [slot] set to [value], replacing any prior value for that slot. */
    fun withChoice(slot: ChoiceSlot, value: ChoiceValue): CastChoicesComponent =
        copy(chosen = chosen + (slot to value))
}

// =============================================================================
// Accessor helpers — read the unified bag off an entity's component container.
// These replace the former direct `.get<Chosen*Component>()` / `.has<WasKickedComponent>()` reads.
// =============================================================================

/** The color chosen as this object entered, or null. */
fun ComponentContainer.chosenColor(): Color? =
    (get<CastChoicesComponent>()?.chosen?.get(ChoiceSlot.COLOR) as? ChoiceValue.ColorChoice)?.color

/**
 * Every color chosen as this object entered, in WUBRG order — one for a "choose a color" choice,
 * several for "choose two colors" — or empty when none was recorded.
 */
fun ComponentContainer.chosenColors(): List<Color> =
    when (val v = get<CastChoicesComponent>()?.chosen?.get(ChoiceSlot.COLOR)) {
        is ChoiceValue.ColorChoice -> listOf(v.color)
        is ChoiceValue.ColorsChoice -> v.colors
        else -> emptyList()
    }

/**
 * The [ChoiceValue] a color answer records: a single [ChoiceValue.ColorChoice], or a
 * [ChoiceValue.ColorsChoice] (WUBRG order) when the answer named several colors.
 */
fun colorChoiceValue(color: Color, colors: List<Color>): ChoiceValue =
    if (colors.size > 1) ChoiceValue.ColorsChoice(Color.entries.filter { it in colors })
    else ChoiceValue.ColorChoice(color)

/** The creature type chosen as this object entered, or null. */
fun ComponentContainer.chosenCreatureType(): String? =
    (get<CastChoicesComponent>()?.chosen?.get(ChoiceSlot.CREATURE_TYPE) as? ChoiceValue.TextChoice)?.text
        ?: get<SpellOnStackComponent>()?.chosenCreatureType

/** The planeswalker type chosen as this object entered (Deification), or null. */
fun ComponentContainer.chosenPlaneswalkerType(): String? =
    (get<CastChoicesComponent>()?.chosen?.get(ChoiceSlot.PLANESWALKER_TYPE) as? ChoiceValue.TextChoice)?.text

/**
 * The subtype [com.wingedsheep.sdk.scripting.predicates.CardPredicate.HasChosenSubtype] matches:
 * the creature type chosen as this object entered, else its chosen planeswalker or land type.
 */
fun ComponentContainer.chosenSubtype(): String? = chosenCreatureType() ?: chosenPlaneswalkerType() ?: chosenLandType()

/** The land type chosen as this object entered, or null. */
fun ComponentContainer.chosenLandType(): String? =
    (get<CastChoicesComponent>()?.chosen?.get(ChoiceSlot.LAND_TYPE) as? ChoiceValue.TextChoice)?.text

/** Each player’s answer if everyone chose a mode on entry. */
fun ComponentContainer.playerModes(): Map<EntityId, String> =
    (get<CastChoicesComponent>()?.chosen?.get(ChoiceSlot.MODE) as? ChoiceValue.ModesByPlayer)?.answers.orEmpty()

/** The named mode id chosen as this object entered, or null. */
fun ComponentContainer.chosenModeId(): String? =
    (get<CastChoicesComponent>()?.chosen?.get(ChoiceSlot.MODE) as? ChoiceValue.TextChoice)?.text

/** The card name chosen as this object entered (e.g. Petrified Hamlet), or null. */
fun ComponentContainer.chosenCardName(): String? =
    (get<CastChoicesComponent>()?.chosen?.get(ChoiceSlot.CARD_NAME) as? ChoiceValue.TextChoice)?.text

/** Every card name chosen as this object entered, in the order asked (Null Chamber has two). */
fun ComponentContainer.chosenCardNames(): List<String> =
    listOf(ChoiceSlot.CARD_NAME, ChoiceSlot.SECOND_CARD_NAME).mapNotNull {
        (get<CastChoicesComponent>()?.chosen?.get(it) as? ChoiceValue.TextChoice)?.text
    }

/** The card type chosen as this object entered (e.g. Arachne, Psionic Weaver), or null. */
fun ComponentContainer.chosenCardType(): String? =
    (get<CastChoicesComponent>()?.chosen?.get(ChoiceSlot.CARD_TYPE) as? ChoiceValue.TextChoice)?.text

/** The creature chosen as this object entered, or null. */
fun ComponentContainer.chosenCreatureRef(): EntityId? = chosenCreatureChoice()?.entityId

/** The recorded choice behind [chosenCreatureRef], carrying the chosen object's generation. */
fun ComponentContainer.chosenCreatureChoice(): ChoiceValue.EntityChoice? =
    get<CastChoicesComponent>()?.chosen?.get(ChoiceSlot.CREATURE) as? ChoiceValue.EntityChoice

/**
 * The creature [sourceId] chose as it entered, while that is still the same object (CR 400.7): a
 * chosen creature that left the battlefield — even one whose card has since come back — is gone for
 * good ("if the chosen creature leaves the battlefield, you can't choose a new creature"). A choice
 * recorded without a generation falls back to the bare entity id.
 */
fun GameState.chosenCreatureOf(sourceId: EntityId): EntityId? {
    val choice = getEntity(sourceId)?.chosenCreatureChoice() ?: return null
    return choice.currentIn(this)
}

/** [choice]'s entity while it is still the chosen object, else null. */
fun ChoiceValue.EntityChoice.currentIn(state: GameState): EntityId? {
    val ref = objectRef ?: return entityId
    return entityId.takeIf { state.isCurrentObject(ref) }
}

/** A spell copy inherits the original promise. Permanents carry the choice in their cast slots. */
fun ComponentContainer.chosenOpponent(): EntityId? =
    get<SpellOnStackComponent>()?.giftRecipient
        ?: get<SpellOnStackComponent>()?.modeChooserId
        ?: (get<CastChoicesComponent>()?.chosen?.get(ChoiceSlot.OPPONENT) as? ChoiceValue.EntityChoice)?.entityId

/** The player (any player) recorded as this object entered ([ChoiceSlot.PLAYER]), or null. */
fun ComponentContainer.chosenPlayer(): EntityId? =
    (get<CastChoicesComponent>()?.chosen?.get(ChoiceSlot.PLAYER) as? ChoiceValue.EntityChoice)?.entityId

/** Whether this object was cast kicked. */
fun ComponentContainer.wasKickedChoice(): Boolean =
    get<CastChoicesComponent>()?.chosen?.containsKey(ChoiceSlot.KICKED) == true

/** The X declared for a `blight X` additional cost when cast, or null. */
fun ComponentContainer.blightAmountChoice(): Int? =
    (get<CastChoicesComponent>()?.chosen?.get(ChoiceSlot.BLIGHT_AMOUNT) as? ChoiceValue.NumberChoice)?.amount

/** The number chosen and stored under [slot] (e.g. [ChoiceSlot.CHOSEN_NUMBER]), or null. */
fun ComponentContainer.numberChoice(slot: ChoiceSlot): Int? =
    (get<CastChoicesComponent>()?.chosen?.get(slot) as? ChoiceValue.NumberChoice)?.amount

/** The entities recorded under [slot] with their entry stamps (e.g. [ChoiceSlot.CONVOKED_CREATURES]), or null. */
fun ComponentContainer.entitiesChoice(slot: ChoiceSlot): ChoiceValue.EntitiesChoice? =
    get<CastChoicesComponent>()?.chosen?.get(slot) as? ChoiceValue.EntitiesChoice

/** Return a container with [slot] set to [value] in its (possibly new) [CastChoicesComponent]. */
fun ComponentContainer.withCastChoice(slot: ChoiceSlot, value: ChoiceValue): ComponentContainer {
    val bag = get<CastChoicesComponent>() ?: CastChoicesComponent()
    return with(bag.withChoice(slot, value))
}

/** A private opponent choice belongs to the player who made it, even after a control change. */
@Serializable
data class NotedOpponentComponent(
    val opponentId: EntityId,
    val chooserId: EntityId,
    val revealed: Boolean = false,
) : Component {
    fun canReveal(playerId: EntityId) = !revealed && chooserId == playerId
}
