package com.wingedsheep.engine.view

import com.wingedsheep.sdk.scripting.VariantEventKind
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.engine.core.*
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.nameVisibleToAll
import com.wingedsheep.engine.state.components.identity.CardComponent
import com.wingedsheep.engine.state.faceDownDisplayName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Client-facing game events.
 *
 * These are simplified versions of internal GameEvents that:
 * - Only include information relevant to the client
 * - Use consistent naming conventions
 * - Are stable for client consumption
 * - Don't leak internal implementation details
 */
@Serializable
sealed interface ClientEvent {
    /** A description of what happened for display */
    val description: String

    // =========================================================================
    // Life/Damage Events
    // =========================================================================

    @Serializable
    @SerialName("lifeChanged")
    data class LifeChanged(
        val playerId: EntityId,
        val oldLife: Int,
        val newLife: Int,
        val change: Int,
        val isYours: Boolean? = null,
        override val description: String = when {
            isYours == true && change > 0 -> "You gained $change life"
            isYours == true && change < 0 -> "You lost ${-change} life"
            isYours == false && change > 0 -> "Opponent gained $change life"
            isYours == false && change < 0 -> "Opponent lost ${-change} life"
            change > 0 -> "Player gained $change life"
            else -> "Player lost ${-change} life"
        }
    ) : ClientEvent

    /**
     * A player's speed went up (Aetherdrift, CR 702.179) — either "Start your engines!" starting it
     * at 1 ([oldSpeed] 0) or the inherent speed trigger raising it.
     *
     * Surfaced as a real client event rather than left to a silent state diff so the speed gauge can
     * animate the step and call out reaching max speed. Speed only rises and stops at
     * [com.wingedsheep.sdk.core.Speed.MAX], so [reachedMaxSpeed] fires at most once per player per game.
     */
    @Serializable
    @SerialName("speedChanged")
    data class SpeedChanged(
        val playerId: EntityId,
        val oldSpeed: Int,
        val newSpeed: Int,
        val isYours: Boolean? = null,
        val reachedMaxSpeed: Boolean = newSpeed >= com.wingedsheep.sdk.core.Speed.MAX,
        override val description: String = when {
            isYours == true && reachedMaxSpeed -> "You reached max speed"
            isYours == false && reachedMaxSpeed -> "Opponent reached max speed"
            reachedMaxSpeed -> "Player reached max speed"
            isYours == true && oldSpeed == 0 -> "Your speed started at $newSpeed"
            isYours == false && oldSpeed == 0 -> "Opponent's speed started at $newSpeed"
            isYours == true -> "Your speed increased to $newSpeed"
            isYours == false -> "Opponent's speed increased to $newSpeed"
            else -> "Player's speed increased to $newSpeed"
        }
    ) : ClientEvent

    /**
     * The game's day/night designation changed (Innistrad, CR 731). [oldDesignation] is `null` when the
     * game leaves the "neither" state it starts in (CR 731.1); a non-null → non-null change is a
     * "day becomes night" / "night becomes day" flip (CR 731.1a).
     *
     * Surfaced as a real client event rather than left to a silent state diff so the UI can announce the
     * shift (and any daybound/nightbound permanents transforming with it). [sourceName] attributes the
     * cause — the untap-step turn-based action, a daybound/nightbound keyword, or an effect.
     */
    @Serializable
    @SerialName("dayNightChanged")
    data class DayNightChanged(
        val oldDesignation: com.wingedsheep.sdk.core.DayNight?,
        val newDesignation: com.wingedsheep.sdk.core.DayNight,
        val sourceName: String,
        override val description: String = when (newDesignation) {
            com.wingedsheep.sdk.core.DayNight.DAY -> "It becomes day"
            com.wingedsheep.sdk.core.DayNight.NIGHT -> "It becomes night"
        }
    ) : ClientEvent

    /**
     * The monarch changed hands (CR 725). [newMonarchId] is `null` only when the monarch left the game
     * and nobody still in it could take the title (CR 725.4). The crown itself is rendered from the
     * player's active-effect badge; this event is the log line and the cue to animate the hand-off.
     */
    @Serializable
    @SerialName("monarchChanged")
    data class MonarchChanged(
        val previousMonarchId: EntityId?,
        val newMonarchId: EntityId?,
        val sourceName: String,
        val isYours: Boolean? = null,
        override val description: String = when {
            newMonarchId == null -> "There is no longer a monarch"
            isYours == true -> "You become the monarch"
            isYours == false -> "Opponent becomes the monarch"
            else -> "A player becomes the monarch"
        }
    ) : ClientEvent

    /**
     * A player took the initiative (CR 726) — from an effect, by dealing combat damage to the holder,
     * or by inheriting it from a player who left (CR 726.4). [previousHolderId] equals [newHolderId]
     * when the holder took it again (CR 726.5). The badge is the player's active-effect chip; this is
     * the log line. [playerName] / [previousHolderName] name the players for multiplayer logs.
     */
    @Serializable
    @SerialName("initiativeTaken")
    data class InitiativeTaken(
        val previousHolderId: EntityId?,
        val newHolderId: EntityId,
        val sourceName: String,
        val playerName: String? = null,
        val previousHolderName: String? = null,
        val isYours: Boolean? = null,
        override val description: String = buildString {
            append(
                when (isYours) {
                    true -> "You take the initiative"
                    else -> "${playerName ?: "Opponent"} takes the initiative"
                }
            )
            if (previousHolderId != null && previousHolderId != newHolderId) {
                append(" from ${previousHolderName ?: "an opponent"}")
            }
            if (sourceName != "The Initiative") append(" ($sourceName)")
        }
    ) : ClientEvent

    /**
     * A player ventured into the dungeon (CR 701.49) and moved their marker into [roomName] of
     * [dungeonName] — its first room when [enteredDungeon]. The log line; the dungeon panel itself is
     * drawn from [ClientPlayer.dungeon].
     */
    @Serializable
    @SerialName("venturedIntoDungeon")
    data class VenturedIntoDungeon(
        val playerId: EntityId,
        val dungeonName: String,
        val roomName: String,
        val enteredDungeon: Boolean,
        val playerName: String? = null,
        val isYours: Boolean? = null,
        override val description: String = run {
            val who = if (isYours == true) "You" else (playerName ?: "Opponent")
            val verb = if (isYours == true) "venture" else "ventures"
            if (enteredDungeon) "$who $verb into $dungeonName — $roomName"
            else "$who $verb deeper into $dungeonName — $roomName"
        }
    ) : ClientEvent

    /** A player completed a dungeon (CR 309.7); [completedCount] is their total so far. */
    @Serializable
    @SerialName("dungeonCompleted")
    data class DungeonCompleted(
        val playerId: EntityId,
        val dungeonName: String,
        val completedCount: Int,
        val playerName: String? = null,
        val isYours: Boolean? = null,
        override val description: String =
            if (isYours == true) "You completed $dungeonName"
            else "${playerName ?: "Opponent"} completed $dungeonName"
    ) : ClientEvent

    @Serializable
    @SerialName("damageDealt")
    data class DamageDealt(
        val sourceId: EntityId?,
        val sourceName: String?,
        val targetId: EntityId,
        val targetName: String,
        val amount: Int,
        val targetIsPlayer: Boolean,
        val isCombatDamage: Boolean,
        /** The source had deathtouch as it dealt this damage, so any amount of it is lethal to a creature. */
        val deathtouch: Boolean = false,
        /** The source had a form of trample as it dealt this combat damage: what hits the defender came over the blockers. */
        val trample: Boolean = false,
        override val description: String = "${sourceName?.let { "$it dealt " } ?: "Dealt "}$amount damage to $targetName"
    ) : ClientEvent

    @Serializable
    @SerialName("statsModified")
    data class StatsModified(
        val targetId: EntityId,
        val targetName: String,
        val powerChange: Int,
        val toughnessChange: Int,
        val sourceName: String,
        override val description: String = "$sourceName gave $targetName ${if (powerChange >= 0) "+" else ""}$powerChange/${if (toughnessChange >= 0) "+" else ""}$toughnessChange"
    ) : ClientEvent

    // =========================================================================
    // Card Movement Events
    // =========================================================================

    @Serializable
    @SerialName("cardDrawn")
    data class CardDrawn(
        val playerId: EntityId,
        /** The drawn card, sent only to players entitled to its identity at draw time. */
        val cardId: EntityId?,
        val cardName: String?,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> if (cardName != null) "You drew $cardName" else "You drew a card"
            false -> if (cardName != null) "Opponent drew $cardName" else "Opponent drew a card"
            null -> if (cardName != null) "Drew $cardName" else "Drew a card"
        }
    ) : ClientEvent

    @Serializable
    @SerialName("cardDiscarded")
    data class CardDiscarded(
        val playerId: EntityId,
        val cardId: EntityId?,
        val cardName: String,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You discarded $cardName"
            false -> "Opponent discarded $cardName"
            null -> "Discarded $cardName"
        }
    ) : ClientEvent

    @Serializable
    @SerialName("permanentEntered")
    data class PermanentEntered(
        val cardId: EntityId,
        val cardName: String,
        val controllerId: EntityId,
        val enteredTapped: Boolean,
        val isYours: Boolean? = null,
        val copyOf: String? = null,
        override val description: String = run {
            val copyText = if (copyOf != null) " as a copy of $cardName" else ""
            val tappedText = if (enteredTapped) " tapped" else ""
            val displayName = copyOf ?: cardName
            when (isYours) {
                true -> "Your $displayName entered the battlefield$copyText$tappedText"
                false -> "Opponent's $displayName entered the battlefield$copyText$tappedText"
                null -> "$displayName entered the battlefield$copyText$tappedText"
            }
        }
    ) : ClientEvent

    @Serializable
    @SerialName("permanentLeft")
    data class PermanentLeft(
        /** `null` when the card moved between hidden zones and the viewer can't know which it was. */
        val cardId: EntityId?,
        val cardName: String,
        val destination: String,
        val ownerId: EntityId? = null,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "Your $cardName went to $destination"
            false -> "Opponent's $cardName went to $destination"
            null -> "$cardName went to $destination"
        }
    ) : ClientEvent

    // =========================================================================
    // Combat Events
    // =========================================================================

    @Serializable
    @SerialName("creatureAttacked")
    data class CreatureAttacked(
        val creatureId: EntityId,
        val creatureName: String,
        val attackingPlayerId: EntityId,
        val defendingPlayerId: EntityId,
        override val description: String = "$creatureName attacked"
    ) : ClientEvent

    @Serializable
    @SerialName("creatureBlocked")
    data class CreatureBlocked(
        val blockerId: EntityId,
        val blockerName: String,
        val attackerId: EntityId,
        val attackerName: String,
        override val description: String = "$blockerName blocked $attackerName"
    ) : ClientEvent

    @Serializable
    @SerialName("creatureDied")
    data class CreatureDied(
        val creatureId: EntityId,
        val creatureName: String,
        val controllerId: EntityId? = null,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "Your $creatureName died"
            false -> "Opponent's $creatureName died"
            null -> "$creatureName died"
        }
    ) : ClientEvent

    // =========================================================================
    // Spell/Ability Events
    // =========================================================================

    @Serializable
    @SerialName("spellCast")
    data class SpellCast(
        val spellId: EntityId,
        val spellName: String,
        val casterId: EntityId,
        val isYours: Boolean? = null,
        val targetNames: List<String> = emptyList(),
        val xValue: Int? = null,
        /**
         * How the spell was cast — `"disturb, from graveyard"`, `"from command zone"` — or null for
         * an ordinary cast from hand. Folded into [description] below; kept as its own field so the
         * client can style it separately later without re-deriving it. See [CastProvenance].
         */
        val castProvenance: String? = null,
        override val description: String = run {
            val xText = if (xValue != null) " (X=$xValue)" else ""
            val targetText = if (targetNames.isNotEmpty()) " targeting ${targetNames.joinToString(", ")}" else ""
            // Provenance sits with the card it qualifies, before the targets, so the line reads
            // "cast Silent Departure (flashback, from graveyard) targeting Grizzly Bears".
            val provenanceText = if (castProvenance != null) " ($castProvenance)" else ""
            when (isYours) {
                true -> "You cast $spellName$xText$provenanceText$targetText"
                false -> "Opponent cast $spellName$xText$provenanceText$targetText"
                null -> "Cast $spellName$xText$provenanceText$targetText"
            }
        }
    ) : ClientEvent

    @Serializable
    @SerialName("spellResolved")
    data class SpellResolved(
        val spellId: EntityId,
        val spellName: String,
        override val description: String = "$spellName resolved"
    ) : ClientEvent

    @Serializable
    @SerialName("spellCountered")
    data class SpellCountered(
        val spellId: EntityId,
        val spellName: String,
        override val description: String = "$spellName was countered"
    ) : ClientEvent

    @Serializable
    @SerialName("abilityTriggered")
    data class AbilityTriggered(
        val sourceId: EntityId,
        val sourceName: String,
        val abilityDescription: String,
        val controllerId: EntityId? = null,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "Your $sourceName triggered: $abilityDescription"
            false -> "Opponent's $sourceName triggered: $abilityDescription"
            null -> "$sourceName triggered: $abilityDescription"
        }
    ) : ClientEvent

    @Serializable
    @SerialName("abilityActivated")
    data class AbilityActivated(
        val sourceId: EntityId,
        val sourceName: String,
        val abilityDescription: String,
        val controllerId: EntityId? = null,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You activated $sourceName"
            false -> "Opponent activated $sourceName"
            null -> "Activated $sourceName"
        }
    ) : ClientEvent

    /**
     * A triggered or activated ability finished resolving — the ability-side counterpart of
     * [SpellResolved], so a client can react at the moment an ability resolves without diffing
     * the stack. [abilityId] is the stack object that just left; [abilityDescription] is empty for
     * an activated ability, as in [AbilityActivated].
     */
    @Serializable
    @SerialName("abilityResolved")
    data class AbilityResolved(
        val sourceId: EntityId,
        val sourceName: String,
        val abilityDescription: String,
        val abilityId: EntityId? = null,
        val controllerId: EntityId? = null,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "Your $sourceName's ability resolved"
            false -> "Opponent's $sourceName's ability resolved"
            null -> "$sourceName's ability resolved"
        }
    ) : ClientEvent

    /**
     * A "you may" may-question was auto-resolved from the viewer's persistent yield (backlog §C).
     * Surfaced subtly in the log so the player knows the system acted for them.
     */
    @Serializable
    @SerialName("abilityAutoAnswered")
    data class AbilityAutoAnswered(
        val sourceId: EntityId,
        val sourceName: String,
        val answer: Boolean,
        override val description: String =
            if (answer) "Auto-answered Yes to $sourceName (yield)"
            else "Auto-answered No to $sourceName (yield)"
    ) : ClientEvent

    /**
     * Automatic ordering put [count] of the viewer's simultaneous triggered abilities on the stack
     * in an order they could have chosen (CR 603.3b). The client points out, once, that they can.
     */
    @Serializable
    @SerialName("triggersOrderedAutomatically")
    data class TriggersOrderedAutomatically(
        val count: Int,
        override val description: String = "Your $count triggered abilities went on the stack in the order they triggered"
    ) : ClientEvent

    // =========================================================================
    // State Change Events
    // =========================================================================

    @Serializable
    @SerialName("permanentTapped")
    data class PermanentTapped(
        val permanentId: EntityId,
        val permanentName: String,
        override val description: String = "Tapped $permanentName"
    ) : ClientEvent

    @Serializable
    @SerialName("permanentSaddled")
    data class PermanentSaddled(
        val permanentId: EntityId,
        val permanentName: String,
        override val description: String = "$permanentName became saddled"
    ) : ClientEvent

    /** A crew ability of a Vehicle resolved (CR 702.122e): it is a creature until end of turn. */
    @Serializable
    @SerialName("permanentCrewed")
    data class PermanentCrewed(
        val permanentId: EntityId,
        val permanentName: String,
        override val description: String = "$permanentName became crewed"
    ) : ClientEvent

    /** What a creature was tapped for; the serial names are the client's vocabulary. */
    @Serializable
    enum class PowerUse { CREW, SADDLE, STATION }

    /**
     * A creature was tapped to crew, saddle or station a permanent. One event per creature, as the
     * cost is paid; what becomes of it is told when the ability resolves. [power] is what the
     * creature counts for.
     */
    @Serializable
    @SerialName("creatureLentPower")
    data class CreatureLentPower(
        val creatureId: EntityId,
        val creatureName: String,
        val permanentId: EntityId,
        val permanentName: String,
        val controllerId: EntityId,
        val use: PowerUse,
        val power: Int,
        override val description: String = "$creatureName " + when (use) {
            PowerUse.CREW -> "crews"
            PowerUse.SADDLE -> "saddles"
            PowerUse.STATION -> "stations"
        } + " $permanentName"
    ) : ClientEvent

    /** The game's turn order now runs the other way (Aeon Engine). */
    @Serializable
    @SerialName("turnOrderReversed")
    data class TurnOrderReversed(
        override val description: String = "The turn order was reversed"
    ) : ClientEvent

    /** An attacking creature was reselected to attack someone or something else. */
    @Serializable
    @SerialName("attackRedirected")
    data class AttackRedirected(
        val attackerId: EntityId,
        val attackerName: String,
        val defenderName: String,
        override val description: String = "$attackerName is now attacking $defenderName"
    ) : ClientEvent

    /** A Case became solved (CR 719.3b) — its "Solved —" abilities are now switched on. */
    @Serializable
    @SerialName("caseSolved")
    data class CaseSolved(
        val permanentId: EntityId,
        val permanentName: String,
        override val description: String = "$permanentName was solved"
    ) : ClientEvent

    /**
     * A player paid {3} to put their revealed companion into their hand (CR 702.139a). The
     * companion was public while outside the game, so every viewer is told which card it was.
     */
    @Serializable
    @SerialName("companionPutIntoHand")
    data class CompanionPutIntoHand(
        val playerId: EntityId,
        val cardId: EntityId,
        val cardName: String,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You paid {3} to put your companion $cardName into your hand"
            false -> "Opponent paid {3} to put their companion $cardName into their hand"
            null -> "A player paid {3} to put their companion $cardName into their hand"
        }
    ) : ClientEvent

    /** A player paid to ignore a permanent's static effect until end of turn (CR 116.2d, Leonin Arbiter). */
    @Serializable
    @SerialName("staticEffectIgnored")
    data class StaticEffectIgnored(
        val playerId: EntityId,
        val sourceId: EntityId,
        val sourceName: String,
        val cost: String,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You paid $cost to ignore $sourceName's effect this turn"
            false -> "Opponent paid $cost to ignore $sourceName's effect this turn"
            null -> "A player paid $cost to ignore $sourceName's effect this turn"
        }
    ) : ClientEvent

    /** A player paid to stop a delayed triggered ability before it triggered (CR 116.2c, Quenchable Fire). */
    @Serializable
    @SerialName("delayedTriggerStopped")
    data class DelayedTriggerStopped(
        val playerId: EntityId,
        val sourceId: EntityId,
        val sourceName: String,
        val cost: String,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You paid $cost to stop $sourceName's delayed trigger"
            false -> "Opponent paid $cost to stop $sourceName's delayed trigger"
            null -> "A player paid $cost to stop $sourceName's delayed trigger"
        }
    ) : ClientEvent

    /** A creature became renowned (CR 702.112b) — its renown payoffs are now switched on. */
    @Serializable
    @SerialName("permanentRenowned")
    data class PermanentRenowned(
        val permanentId: EntityId,
        val permanentName: String,
        override val description: String = "$permanentName became renowned"
    ) : ClientEvent

    /** A permanent became monstrous (CR 701.37b) — its monstrous payoffs are now switched on. */
    @Serializable
    @SerialName("permanentMonstrous")
    data class PermanentMonstrous(
        val permanentId: EntityId,
        val permanentName: String,
        override val description: String = "$permanentName became monstrous"
    ) : ClientEvent

    @Serializable
    @SerialName("attackCancelled")
    data class AttackCancelled(val playerId: EntityId,
        override val description: String = "Attack cancelled") : ClientEvent

    @Serializable
    @SerialName("creatureEnlisted")
    data class CreatureEnlisted(
        val attackerId: EntityId,
        val enlistedId: EntityId,
        override val description: String,
    ) : ClientEvent

    @Serializable
    @SerialName("permanentExerted")
    data class PermanentExerted(
        val permanentId: EntityId,
        val permanentName: String,
        override val description: String = "$permanentName was exerted — it won't untap next turn"
    ) : ClientEvent

    @Serializable
    @SerialName("permanentUntapped")
    data class PermanentUntapped(
        val permanentId: EntityId,
        val permanentName: String,
        override val description: String = "Untapped $permanentName"
    ) : ClientEvent

    /**
     * Two creatures became soulbond-paired (CR 702.95b). This is the **game-log** line; the visual is
     * driven off the resulting `pairedWithId` on each card instead (`SoulbondBonds` derives both the
     * persistent bond and its forming flourish from when a pair first appears in the card map), so
     * that a reconnect or a mid-game spectator join renders existing pairs without replaying events.
     */
    @Serializable
    @SerialName("creaturesPaired")
    data class CreaturesPaired(
        val firstId: EntityId,
        val firstName: String,
        val secondId: EntityId,
        val secondName: String,
        override val description: String = "$firstName paired with $secondName"
    ) : ClientEvent

    /** A soulbond pair was broken (CR 702.95e). */
    @Serializable
    @SerialName("creaturesUnpaired")
    data class CreaturesUnpaired(
        val permanentId: EntityId,
        val permanentName: String,
        override val description: String = "$permanentName is no longer paired"
    ) : ClientEvent

    @Serializable
    @SerialName("permanentPhasedOut")
    data class PermanentPhasedOut(
        val permanentId: EntityId,
        val permanentName: String,
        override val description: String = "$permanentName phased out"
    ) : ClientEvent

    @Serializable
    @SerialName("permanentPhasedIn")
    data class PermanentPhasedIn(
        val permanentId: EntityId,
        val permanentName: String,
        override val description: String = "$permanentName phased in"
    ) : ClientEvent

    @Serializable
    @SerialName("counterAdded")
    data class CounterAdded(
        val permanentId: EntityId,
        val permanentName: String,
        val counterType: String,
        val count: Int,
        override val description: String = "Put $count $counterType counter(s) on $permanentName"
    ) : ClientEvent

    @Serializable
    @SerialName("counterRemoved")
    data class CounterRemoved(
        val permanentId: EntityId,
        val permanentName: String,
        val counterType: String,
        val count: Int,
        override val description: String = "Removed $count $counterType counter(s) from $permanentName"
    ) : ClientEvent

    // =========================================================================
    // Mana Events
    // =========================================================================

    @Serializable
    @SerialName("manaAdded")
    data class ManaAdded(
        val playerId: EntityId,
        val manaString: String,
        override val description: String = "Added $manaString"
    ) : ClientEvent

    // =========================================================================
    // Game State Events
    // =========================================================================

    @Serializable
    @SerialName("playerLost")
    data class PlayerLost(
        val playerId: EntityId,
        val reason: String,
        override val description: String = "Player lost: $reason"
    ) : ClientEvent

    @Serializable
    @SerialName("gameEnded")
    data class GameEnded(
        val winnerId: EntityId?,
        override val description: String = if (winnerId != null) "Game ended - player won" else "Game ended in a draw"
    ) : ClientEvent

    // =========================================================================
    // Information Events
    // =========================================================================

    @Serializable
    @SerialName("handLookedAt")
    data class HandLookedAt(
        val viewingPlayerId: EntityId,
        val targetPlayerId: EntityId,
        val cardIds: List<EntityId>,
        override val description: String = "Looked at opponent's hand (${cardIds.size} cards)"
    ) : ClientEvent

    @Serializable
    @SerialName("handRevealed")
    data class HandRevealed(
        val revealingPlayerId: EntityId,
        val cardIds: List<EntityId>,
        override val description: String = "Hand revealed (${cardIds.size} cards)"
    ) : ClientEvent

    @Serializable
    @SerialName("cardsRevealed")
    data class CardsRevealed(
        val revealingPlayerId: EntityId,
        val cardIds: List<EntityId>,
        val cardNames: List<String>,
        val imageUris: List<String?> = emptyList(),
        val source: String? = null,
        /** Owner of each revealed card (parallel to [cardIds]); set when any card isn't the revealing player's own. */
        val cardOwnerIds: List<EntityId> = emptyList(),
        /** Zone the card came from, when the reveal represents a zone transition. */
        val fromZone: com.wingedsheep.sdk.core.Zone? = null,
        /** Zone the card moved to, when the reveal represents a zone transition. */
        val toZone: com.wingedsheep.sdk.core.Zone? = null,
        /** The finds of a search that went card by card; null when the cards were revealed all at once. */
        val soughtIds: List<EntityId>? = null,
        override val description: String = "Revealed ${cardNames.joinToString(", ")}${source?.let { " ($it)" } ?: ""}"
    ) : ClientEvent

    /**
     * Both cards of a clash (CR 701.30) are face up and scored; the players have yet to choose top
     * or bottom. [ClashEnded] follows for each of them.
     */
    @Serializable
    @SerialName("clashRevealed")
    data class ClashRevealed(
        /** The two clashing players, the one who started the clash first. */
        val sides: List<com.wingedsheep.engine.core.ClashSide>,
        /** Null on a tie, which nobody wins. */
        val winnerId: EntityId?,
        val sourceName: String,
        override val description: String
    ) : ClientEvent

    /** One player's half of a clash is over: who won, and where their card went. */
    @Serializable
    @SerialName("clashEnded")
    data class ClashEnded(
        val playerId: EntityId,
        val won: Boolean,
        val putOnBottom: Boolean,
        override val description: String
    ) : ClientEvent

    // =========================================================================
    // Player Choice Events
    // =========================================================================

    /** Two creatures fought (CR 701.14); their damage comes as its own events. */
    @Serializable
    @SerialName("creaturesFought")
    data class CreaturesFought(
        val creatureId: EntityId,
        val opponentId: EntityId,
        val controllerId: EntityId,
        override val description: String,
    ) : ClientEvent

    /**
     * A vote that everyone may see (CR 701.38). [choices] is the whole ballot when it offers words,
     * [candidateId] the object voted for when it offers objects; [stillToVote] votes after this one.
     */
    @Serializable
    @SerialName("voteCast")
    data class VoteCast(
        val playerId: EntityId,
        val choice: String,
        val choices: List<String>,
        val candidateId: EntityId?,
        val stillToVote: List<EntityId>,
        val sourceName: String?,
        override val description: String,
    ) : ClientEvent

    /** The last vote is in; [description] sums them up. */
    @Serializable
    @SerialName("votingFinished")
    data class VotingFinished(override val description: String) : ClientEvent

    /**
     * A creature type chosen secretly earlier is now public — "Reveal the creature type you chose".
     */
    @Serializable
    @SerialName("creatureTypeRevealed")
    data class CreatureTypeRevealed(
        val playerId: EntityId,
        val sourceId: EntityId,
        val sourceName: String,
        val revealedType: String,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You revealed $revealedType ($sourceName)"
            else -> "Opponent revealed $revealedType ($sourceName)"
        }
    ) : ClientEvent

    @Serializable
    @SerialName("permanentsSacrificed")
    data class PermanentsSacrificed(
        val playerId: EntityId,
        val permanentNames: List<String>,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You sacrificed ${permanentNames.joinToString(", ")}"
            false -> "Opponent sacrificed ${permanentNames.joinToString(", ")}"
            null -> "Sacrificed ${permanentNames.joinToString(", ")}"
        }
    ) : ClientEvent

    // =========================================================================
    // Morph Events
    // =========================================================================

    // =========================================================================
    // Coin Flip Events
    // =========================================================================

    @Serializable
    @SerialName("variantDeck")
    data class VariantDeck(
        val playerId: EntityId,
        val cardId: EntityId?,
        override val description: String
    ) : ClientEvent

    @Serializable
    @SerialName("dieRolled")
    data class DieRolled(
        val playerId: EntityId,
        val sides: Int,
        val result: Int,
        val sourceId: EntityId?,
        val sourceName: String,
        val isYours: Boolean? = null,
        /** True when a "roll that many dice plus one and ignore the lowest" replacement discarded this roll. */
        val ignored: Boolean = false,
        /** The face that came up; differs from [result] when the instruction modifies the roll. */
        val natural: Int = result,
        override val description: String = "${if (isYours == true) "You" else if (isYours == false) "Opponent" else "A player"} rolled a d$sides ($sourceName): ${if (natural != result) "$natural, result $result" else "$result"}${if (ignored) ", ignored" else ""}",
    ) : ClientEvent

    @Serializable
    @SerialName("coinFlipped")
    data class CoinFlipped(
        val playerId: EntityId,
        /** Whether the flipper won; null when nobody wins or loses this flip (heads/tails only, or [ignored]). */
        val won: Boolean?,
        val sourceId: EntityId,
        val sourceName: String,
        /** The side. Logs saved before this field existed carried it as [won]. */
        @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
        @kotlinx.serialization.EncodeDefault
        val heads: Boolean = won == true,
        val isYours: Boolean? = null,
        /** True when a "flip N coins and ignore all but one" replacement discarded this flip
         *  (Krark's Thumb). The coin was really flipped, so it is shown, but its result was not
         *  used — the log says so rather than reporting a win the player never got. */
        val ignored: Boolean = false,
        override val description: String = when {
            won == null -> "${if (isYours == true) "You flipped" else if (isYours == false) "Opponent flipped" else "Flipped"} a coin ($sourceName) — ${if (heads) "heads" else "tails"}${if (ignored) ", ignored" else ""}"
            isYours == true -> "You flipped a coin ($sourceName) — ${if (won) "you won" else "you lost"}"
            isYours == false -> "Opponent flipped a coin ($sourceName) — ${if (won) "they won" else "they lost"}"
            else -> "Flipped a coin ($sourceName) — ${if (won) "won" else "lost"}"
        }
    ) : ClientEvent

    /**
     * A card was flipped onto the battlefield (Chaos Orb). Carries the table as it lay when the
     * card was thrown, so every client can replay the flight and landing.
     */
    @Serializable
    @SerialName("cardFlippedOntoBattlefield")
    data class CardFlippedOntoBattlefield(
        val playerId: EntityId,
        val sourceId: EntityId?,
        val sourceName: String,
        val sourceImageUri: String?,
        val table: com.wingedsheep.engine.mechanics.dexterity.FlipTable,
        val landing: com.wingedsheep.engine.mechanics.dexterity.FlipLanding,
        val turnedOver: Boolean,
        val touched: List<EntityId>,
        val affected: List<EntityId>,
        val isYours: Boolean? = null,
        override val description: String = run {
            val who = when (isYours) { true -> "You"; false -> "Opponent"; null -> "A player" }
            val names = affected.mapNotNull { id -> table.cards.firstOrNull { it.entityId == id } }
                .map { it.name ?: "a face-down permanent" }
            when {
                !turnedOver -> "$who flipped $sourceName — it didn't turn over, so nothing happens"
                names.isEmpty() -> "$who flipped $sourceName — it touched nothing"
                else -> "$who flipped $sourceName onto ${names.joinToString(", ")}"
            }
        },
    ) : ClientEvent

    /** A mutating creature spell merged with a creature (CR 702.140c). */
    @Serializable
    @SerialName("mutated")
    data class Mutated(
        val cardId: EntityId,
        val mutatingCardId: EntityId,
        val mutatingCardName: String,
        val targetName: String,
        val controllerId: EntityId,
        val onTop: Boolean,
        override val description: String = "$mutatingCardName mutated ${if (onTop) "over" else "under"} $targetName"
    ) : ClientEvent

    @Serializable
    @SerialName("turnedFaceUp")
    data class TurnedFaceUp(
        val cardId: EntityId,
        val cardName: String,
        val controllerId: EntityId,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "Your $cardName was turned face up"
            false -> "Opponent's $cardName was turned face up"
            null -> "$cardName was turned face up"
        }
    ) : ClientEvent

    @Serializable
    @SerialName("transformed")
    data class Transformed(
        val cardId: EntityId,
        val newFaceName: String,
        val intoBackFace: Boolean,
        val controllerId: EntityId,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "Your permanent transformed into $newFaceName"
            false -> "Opponent's permanent transformed into $newFaceName"
            null -> "A permanent transformed into $newFaceName"
        }
    ) : ClientEvent

    // =========================================================================
    // Turn Events
    // =========================================================================

    @Serializable
    @SerialName("turnChanged")
    data class TurnChanged(
        val turnNumber: Int,
        val activePlayerId: EntityId,
        val isYourTurn: Boolean? = null,
        val extraTurn: Boolean = false,
        override val description: String = when (isYourTurn) {
            true -> "--- Turn $turnNumber (Your ${if (extraTurn) "extra " else ""}turn) ---"
            false -> "--- Turn $turnNumber (Opponent's ${if (extraTurn) "extra " else ""}turn) ---"
            null -> "--- Turn $turnNumber ---"
        }
    ) : ClientEvent

    @Serializable
    @SerialName("gameRestarted")
    data class GameRestarted(
        val startingPlayerId: EntityId,
        val isYourTurn: Boolean? = null,
        override val description: String = when (isYourTurn) {
            true -> "--- The game restarted (you take the first turn) ---"
            false -> "--- The game restarted (opponent takes the first turn) ---"
            null -> "--- The game restarted ---"
        }
    ) : ClientEvent

    /** A Magic subgame began (CR 729); the board now shows it until [SubgameEnded]. */
    @Serializable
    @SerialName("subgameStarted")
    data class SubgameStarted(
        val startingPlayerId: EntityId,
        val depth: Int,
        val sourceName: String? = null,
        val isYourTurn: Boolean? = null,
        override val description: String = buildString {
            append("--- ")
            sourceName?.let { append("$it: ") }
            append(if (depth > 1) "a subgame within the subgame begins" else "a subgame begins")
            when (isYourTurn) {
                true -> append(" (you go first)")
                false -> append(" (opponent goes first)")
                null -> {}
            }
            append(" ---")
        }
    ) : ClientEvent

    /** A Magic subgame ended (CR 729.5) and its main game resumed. */
    @Serializable
    @SerialName("subgameEnded")
    data class SubgameEnded(
        val winnerIds: List<EntityId>,
        val nonWinnerIds: List<EntityId>,
        val depth: Int,
        val sourceName: String? = null,
        /** Whether the viewing player won the subgame; null for a spectator. */
        val youWon: Boolean? = null,
        override val description: String = buildString {
            append("--- The subgame is over")
            when {
                winnerIds.isEmpty() -> append(" — it's a draw")
                youWon == true -> append(" — you won it")
                youWon == false -> append(" — you didn't win it")
            }
            append("; the main game resumes ---")
        }
    ) : ClientEvent

    // =========================================================================
    // Control Events
    // =========================================================================

    /** A card changed owner — only the ante cards do this (CR 407.3). */
    @Serializable
    @SerialName("ownershipChanged")
    data class OwnershipChanged(
        val cardName: String,
        val newOwnerId: EntityId,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You now own $cardName"
            false -> "Opponent now owns $cardName"
            null -> "Ownership of $cardName changed"
        }
    ) : ClientEvent

    @Serializable
    @SerialName("controlChanged")
    data class ControlChanged(
        val permanentName: String,
        val newControllerId: EntityId,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You gained control of $permanentName"
            false -> "Opponent gained control of $permanentName"
            null -> "Control of $permanentName changed"
        }
    ) : ClientEvent

    // =========================================================================
    // Cycling Events
    // =========================================================================

    @Serializable
    @SerialName("cardCycled")
    data class CardCycled(
        val playerId: EntityId,
        val cardName: String,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You cycled $cardName"
            false -> "Opponent cycled $cardName"
            null -> "Cycled $cardName"
        }
    ) : ClientEvent

    @Serializable
    @SerialName("cardPlotted")
    data class CardPlotted(
        val playerId: EntityId,
        val cardName: String,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You plotted $cardName"
            false -> "Opponent plotted $cardName"
            null -> "Plotted $cardName"
        }
    ) : ClientEvent

    // =========================================================================
    // Gift Events
    // =========================================================================

    @Serializable
    @SerialName("giftGiven")
    data class GiftGiven(
        val playerId: EntityId,
        val sourceName: String?,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You gave a gift${sourceName?.let { " with $it" } ?: ""}"
            false -> "Opponent gave a gift${sourceName?.let { " with $it" } ?: ""}"
            null -> "A gift was given${sourceName?.let { " with $it" } ?: ""}"
        }
    ) : ClientEvent

    // =========================================================================
    // Library Events
    // =========================================================================

    /**
     * A player scried or surveilled. Everyone at the table sees how many cards went where (CR 701.22,
     * 701.25), just not which.
     */
    @Serializable
    @SerialName("libraryLooked")
    data class LibraryLooked(
        val playerId: EntityId,
        val top: Int,
        val bottom: Int = 0,
        val graveyard: Int = 0,
        val sourceName: String,
        override val description: String
    ) : ClientEvent

    /** What the players had chosen in secret, turned over together. The log has a line per player already. */
    @Serializable
    @SerialName("secretChoicesRevealed")
    data class SecretChoicesRevealed(
        val sourceName: String?,
        val choices: List<com.wingedsheep.engine.core.RevealedChoice>,
        override val description: String = ""
    ) : ClientEvent

    @Serializable
    @SerialName("optionDrawnAtRandom")
    data class OptionDrawnAtRandom(
        val sourceName: String?,
        val options: List<String>,
        val chosen: String,
        override val description: String = "Chosen at random${sourceName?.let { " ($it)" }.orEmpty()}: $chosen"
    ) : ClientEvent

    @Serializable
    @SerialName("libraryShuffled")
    data class LibraryShuffled(
        val playerId: EntityId,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You shuffled your library"
            false -> "Opponent shuffled their library"
            null -> "Library shuffled"
        }
    ) : ClientEvent

    // =========================================================================
    // Fizzle Events
    // =========================================================================

    @Serializable
    @SerialName("abilityCountered")
    data class AbilityCountered(
        val abilityDescription: String,
        override val description: String = "Ability was countered: $abilityDescription"
    ) : ClientEvent

    @Serializable
    @SerialName("abilityFizzled")
    data class AbilityFizzled(
        val abilityDescription: String,
        val reason: String,
        override val description: String = "Ability fizzled: $reason"
    ) : ClientEvent

    // =========================================================================
    // Decision Events
    // =========================================================================

    @Serializable
    @SerialName("decisionMade")
    data class DecisionMade(
        val playerId: EntityId,
        val isYours: Boolean? = null,
        override val description: String
    ) : ClientEvent

    // =========================================================================
    // Target Reselection Events
    // =========================================================================

    @Serializable
    @SerialName("targetReselected")
    data class TargetReselected(
        val spellOrAbilityId: EntityId,
        val spellOrAbilityName: String,
        val oldTargetId: EntityId?,
        val oldTargetName: String,
        val newTargetId: EntityId?,
        val newTargetName: String,
        val sourceName: String,
        override val description: String = "$sourceName changed $spellOrAbilityName's target from $oldTargetName to $newTargetName"
    ) : ClientEvent

    /** The game picked [chosenId] at random out of [candidateIds]; clients animate the draw. */
    @Serializable
    @SerialName("randomTargetChosen")
    data class RandomTargetChosen(
        val controllerId: EntityId,
        val sourceId: EntityId?,
        val sourceName: String,
        val candidateIds: List<EntityId>,
        val chosenId: EntityId,
        val chosenName: String,
        override val description: String = "$sourceName: $chosenName was chosen at random"
    ) : ClientEvent

    /** The game picked cards at random out of a zone; clients animate the draw. */
    @Serializable
    @SerialName("cardsChosenAtRandom")
    data class CardsChosenAtRandom(
        val playerId: EntityId,
        val zone: Zone?,
        val sourceId: EntityId?,
        val sourceName: String?,
        /** What it could have been. Empty for a viewer who can't see those cards, nor may count them. */
        val candidateIds: List<EntityId>,
        val chosen: List<RandomlyChosenCard>,
        val discarding: Boolean,
        override val description: String
    ) : ClientEvent

    /** One card picked at random; all null for a viewer who may not know which. */
    @Serializable
    data class RandomlyChosenCard(val cardId: EntityId?, val name: String?, val imageUri: String?)

    // =========================================================================
    // Room Events (CR 709.5)
    // =========================================================================

    @Serializable
    @SerialName("doorUnlocked")
    data class DoorUnlocked(
        val roomId: EntityId,
        val roomName: String,
        val faceName: String,
        val controllerId: EntityId,
        val becameFullyUnlocked: Boolean,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You unlocked $faceName"
            false -> "Opponent unlocked $faceName"
            null -> "Unlocked $faceName"
        }
    ) : ClientEvent

    @Serializable
    @SerialName("roomFullyUnlocked")
    data class RoomFullyUnlocked(
        val roomId: EntityId,
        val roomName: String,
        val controllerId: EntityId,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You fully unlocked $roomName"
            false -> "Opponent fully unlocked $roomName"
            null -> "$roomName is fully unlocked"
        }
    ) : ClientEvent

    @Serializable
    @SerialName("doorLocked")
    data class DoorLocked(
        val roomId: EntityId,
        val roomName: String,
        val faceName: String,
        val controllerId: EntityId,
        val isYours: Boolean? = null,
        override val description: String = when (isYours) {
            true -> "You locked $faceName"
            false -> "Opponent locked $faceName"
            null -> "Locked $faceName"
        }
    ) : ClientEvent
}

/**
 * Transforms internal GameEvents into client-friendly ClientEvents.
 */
object ClientEventTransformer {

    /** Zones whose cards no opponent sees: a move between two of them names no card. */
    private val HIDDEN_ZONES = setOf(Zone.LIBRARY, Zone.HAND, Zone.SIDEBOARD)

    /**
     * Transform internal events to client events.
     *
     * @param events The internal events
     * @param viewingPlayerId The player viewing these events (for masking)
     * @param state The state after the events, for masking cards that ended up face down
     * @param visibility Who may look under which face-down object; without one, a face-down object
     *   is named only to its controller (no "look at face-down creatures" effects are honoured)
     * @return Client-friendly events
     */
    fun transform(
        events: List<GameEvent>,
        viewingPlayerId: EntityId,
        state: GameState? = null,
        visibility: Visibility? = null,
    ): List<ClientEvent> {
        val clashes = events.filterIsInstance<com.wingedsheep.engine.core.ClashRevealedEvent>()
        val transformed = events
            // A clash tells of its two cards itself; each card's plain reveal would only repeat it.
            .filterNot { event ->
                event is CardsRevealedEvent && clashes.any { clash ->
                    clash.sourceName == event.source && clash.sides.mapNotNull { it.cardId }.containsAll(event.cardIds)
                }
            }
            .flatMap { event -> transformEventToList(event, viewingPlayerId, state) }
        if (state == null) return transformed
        val masker = visibility?.let(::FaceDownEventMasker) ?: controllerOnlyMasker
        return masker.mask(transformed, state, viewingPlayerId, isSpectator = viewingPlayerId == SPECTATOR)
    }

    /**
     * The events as someone outside the game may see them. No seat is theirs, so every player is
     * somebody else: nothing private to any player gets through, not even what a player could look at.
     */
    fun transformForSpectators(
        events: List<GameEvent>,
        state: GameState,
        visibility: Visibility,
    ): List<ClientEvent> = transform(events, SPECTATOR, state, visibility)

    /** The viewer id of someone who holds no seat; the engine never mints it. */
    private val SPECTATOR = EntityId("spectator")

    /** Masks with no card registry, so no static grants anyone a look under a face-down object. */
    private val controllerOnlyMasker by lazy {
        FaceDownEventMasker(
            Visibility(
                com.wingedsheep.engine.registry.CardRegistry(),
                conditionEvaluator = com.wingedsheep.engine.handlers.PredicateEvaluator(cardRegistry = null).conditions,
            )
        )
    }

    private fun transformEventToList(
        event: GameEvent,
        viewingPlayerId: EntityId,
        state: GameState?,
    ): List<ClientEvent> {
        // AttackersDeclaredEvent and BlockersDeclaredEvent produce multiple client events
        when (event) {
            is AttackersDeclaredEvent -> {
                if (event.attackers.isEmpty()) return emptyList()
                val names = event.attackerNames.ifEmpty { event.attackers.map { "Creature" } }
                return event.attackers.zip(names).map { (id, name) ->
                    ClientEvent.CreatureAttacked(
                        creatureId = id,
                        creatureName = name,
                        attackingPlayerId = event.attackingPlayerId ?: id,
                        defendingPlayerId = id // Not available in event; client uses attackingPlayerId for coloring
                    )
                }
            }
            is BlockingRelationshipsEvent -> {
                if (event.blockers.isEmpty()) return emptyList()
                return event.blockers.flatMap { (blockerId, attackerIds) ->
                    val blockerName = event.blockerNames[blockerId] ?: "Creature"
                    attackerIds.map { attackerId ->
                        val attackerName = event.attackerNames[attackerId] ?: "Creature"
                        ClientEvent.CreatureBlocked(
                            blockerId = blockerId,
                            blockerName = blockerName,
                            attackerId = attackerId,
                            attackerName = attackerName
                        )
                    }
                }
            }
            else -> {
                val result = transformEvent(event, viewingPlayerId, state)
                return if (result != null) listOf(result) else emptyList()
            }
        }
    }

    /** Zones whose cards lie face up for everyone; a face-down card in one is masked by its id. */
    private val OPEN_ZONES = setOf(Zone.BATTLEFIELD, Zone.GRAVEYARD, Zone.EXILE, Zone.STACK, Zone.COMMAND)

    /** Whether [id] now lies face up where everyone can see it. */
    private fun isOpenlyVisible(state: GameState?, id: EntityId): Boolean =
        state != null && faceDownDisplayName(state, id) == null &&
            state.zones.any { (key, cards) -> key.zoneType in OPEN_ZONES && id in cards }

    /** The name every player may read for a player or a permanent. */
    private fun objectName(state: GameState?, id: EntityId): String? =
        playerName(state, id) ?: state?.let { faceDownDisplayName(it, id) ?: it.getEntity(id)?.get<CardComponent>()?.name }

    /** The source's abilities as it dealt the damage; it may have died or changed since. */
    private fun DamageDealtEvent.sourceHad(keyword: Keyword): Boolean =
        sourceLastKnown?.keywords?.contains(keyword.name) == true

    /** A player's display name, for log lines that name players in a multiplayer game. */
    private fun playerName(state: GameState?, playerId: EntityId): String? =
        state?.getEntity(playerId)?.get<com.wingedsheep.engine.state.components.identity.PlayerComponent>()?.name

    private fun transformEvent(
        event: GameEvent,
        viewingPlayerId: EntityId,
        state: GameState?,
    ): ClientEvent? {
        return when (event) {
            // Public identity bookkeeping has no separate client animation or log entry.
            is SourceObjectsRecordedEvent -> null
            // The land-play signal drives triggers only; the client renders the land entering via
            // the accompanying ZoneChangeEvent, so no separate client event is emitted.
            is LandPlayedEvent -> null
            is SpeedChangedEvent -> ClientEvent.SpeedChanged(
                playerId = event.playerId,
                oldSpeed = event.oldSpeed,
                newSpeed = event.newSpeed,
                isYours = event.playerId == viewingPlayerId
            )

            is MonarchChangedEvent -> ClientEvent.MonarchChanged(
                previousMonarchId = event.previousMonarchId,
                newMonarchId = event.newMonarchId,
                sourceName = event.sourceName,
                isYours = event.newMonarchId?.let { it == viewingPlayerId }
            )

            is InitiativeTakenEvent -> ClientEvent.InitiativeTaken(
                previousHolderId = event.previousHolderId,
                newHolderId = event.newHolderId,
                sourceName = event.sourceName,
                playerName = playerName(state, event.newHolderId),
                previousHolderName = event.previousHolderId?.let { playerName(state, it) },
                isYours = event.newHolderId == viewingPlayerId
            )

            is VenturedIntoDungeonEvent -> ClientEvent.VenturedIntoDungeon(
                playerId = event.playerId,
                dungeonName = event.dungeonName,
                roomName = event.roomName,
                enteredDungeon = event.enteredDungeon,
                playerName = playerName(state, event.playerId),
                isYours = event.playerId == viewingPlayerId
            )

            is DungeonCompletedEvent -> ClientEvent.DungeonCompleted(
                playerId = event.playerId,
                dungeonName = event.dungeonName,
                completedCount = event.completedCount,
                playerName = playerName(state, event.playerId),
                isYours = event.playerId == viewingPlayerId
            )

            is DayNightChangedEvent -> ClientEvent.DayNightChanged(
                oldDesignation = event.oldDesignation,
                newDesignation = event.newDesignation,
                sourceName = event.sourceName
            )

            is LifeChangedEvent -> ClientEvent.LifeChanged(
                playerId = event.playerId,
                oldLife = event.oldLife,
                newLife = event.newLife,
                change = event.newLife - event.oldLife,
                isYours = event.playerId == viewingPlayerId
            ).let { client ->
                if (event.reason == LifeChangeReason.RADIATION) client.copy(description = "${client.description} from radiation")
                else client
            }

            is DamageDealtEvent -> ClientEvent.DamageDealt(
                sourceId = event.sourceId,
                sourceName = event.sourceName,
                targetId = event.targetId,
                targetName = when {
                    !event.targetIsPlayer -> event.targetName ?: "Target"
                    event.targetId == viewingPlayerId -> "you"
                    else -> playerName(state, event.targetId) ?: "opponent"
                },
                amount = event.amount,
                targetIsPlayer = event.targetIsPlayer,
                isCombatDamage = event.isCombatDamage,
                deathtouch = event.sourceHad(Keyword.DEATHTOUCH),
                trample = event.isCombatDamage &&
                    (event.sourceHad(Keyword.TRAMPLE) || event.sourceHad(Keyword.TRAMPLE_OVER_PLANESWALKERS))
            )

            // Internal signal that fires the linked "when damage is prevented this way" delayed
            // trigger; the trigger's own ability events carry the player-visible effects.
            is DamagePreventedEvent -> null

            is CardsDrawnEvent -> cardsDrawn(event, viewingPlayerId)

            is CardsDiscardedEvent -> cardsDiscarded(event, viewingPlayerId)

            is ZoneChangeEvent -> zoneChange(event, viewingPlayerId, state)

            is CreatureDestroyedEvent -> ClientEvent.CreatureDied(
                creatureId = event.entityId,
                creatureName = event.name,
                controllerId = event.controllerId,
                isYours = event.controllerId?.let { it == viewingPlayerId }
            )

            is SpellCastEvent -> ClientEvent.SpellCast(
                spellId = event.spellEntityId,
                // Legacy events already stored an event-time public name. Current events select
                // through the captured audience without consulting a later game state.
                spellName = event.cardPresentation?.nameFor(viewingPlayerId, isSpectator = viewingPlayerId == SPECTATOR) ?: event.cardName,
                casterId = event.casterId,
                isYours = event.casterId == viewingPlayerId,
                targetNames = event.targetNames,
                xValue = event.xValue,
                castProvenance = CastProvenance.logPhrase(
                    event.alternativeCost,
                    event.castFromZone,
                    event.sacrificedAsCostNames,
                    event.totalManaSpent,
                )
            )

            is ResolvedEvent -> ClientEvent.SpellResolved(
                spellId = event.entityId,
                spellName = event.name
            )

            is SpellCounteredEvent -> ClientEvent.SpellCountered(
                spellId = event.spellEntityId,
                spellName = event.cardName
            )

            is SpellFizzledEvent -> ClientEvent.SpellCountered(
                spellId = event.spellEntityId,
                spellName = event.cardName
            )

            is AbilityTriggeredEvent -> ClientEvent.AbilityTriggered(
                sourceId = event.sourceId,
                sourceName = event.sourceName,
                abilityDescription = event.description,
                controllerId = event.controllerId,
                isYours = event.controllerId == viewingPlayerId
            )

            // Mana abilities never used the stack and so never showed up in the game log; the
            // engine now emits AbilityActivatedEvent for them too (so "whenever you activate an
            // ability" triggers can see them — Elrond, Moon-Reader), but they stay out of the log.
            // A line whose description is empty says nothing the ManaAddedEvent doesn't already.
            // A cycling activation is narrated by its CardCycledEvent.
            is AbilityActivatedEvent -> if (event.isManaAbility || event.keyword == com.wingedsheep.sdk.core.Keyword.CYCLING) null else ClientEvent.AbilityActivated(
                sourceId = event.sourceId,
                sourceName = event.sourceName,
                abilityDescription = "", // Description not available
                controllerId = event.controllerId,
                isYours = event.controllerId == viewingPlayerId
            )

            is AbilityResolvedEvent -> ClientEvent.AbilityResolved(
                sourceId = event.sourceId,
                sourceName = event.sourceName,
                abilityDescription = event.description,
                abilityId = event.abilityEntityId,
                controllerId = event.controllerId,
                isYours = event.controllerId == viewingPlayerId
            )

            // Only the controller (whose yield acted) sees the auto-answer note; it's their own
            // private preference, so opponents get nothing.
            is AbilityAutoAnsweredEvent ->
                if (event.controllerId == viewingPlayerId) {
                    ClientEvent.AbilityAutoAnswered(
                        sourceId = event.sourceId,
                        sourceName = event.sourceName,
                        answer = event.answer
                    )
                } else null

            // Only the player whose triggers the game ordered hears about it; it's their preference.
            is TriggersOrderedAutomaticallyEvent ->
                if (event.playerId == viewingPlayerId) ClientEvent.TriggersOrderedAutomatically(event.count) else null

            is TappedEvent -> ClientEvent.PermanentTapped(
                permanentId = event.entityId,
                permanentName = event.entityName
            )

            is BecameSaddledEvent -> ClientEvent.PermanentSaddled(
                permanentId = event.entityId,
                permanentName = event.entityName
            )

            is CompanionPutIntoHandEvent -> ClientEvent.CompanionPutIntoHand(
                playerId = event.playerId,
                cardId = event.cardId,
                cardName = event.cardName,
                isYours = event.playerId == viewingPlayerId
            )

            is StaticEffectIgnoredEvent -> ClientEvent.StaticEffectIgnored(
                playerId = event.playerId,
                sourceId = event.sourceId,
                sourceName = event.sourceName,
                cost = event.cost,
                isYours = event.playerId == viewingPlayerId
            )

            is DelayedTriggerStoppedEvent -> ClientEvent.DelayedTriggerStopped(
                playerId = event.playerId,
                sourceId = event.sourceId,
                sourceName = event.sourceName,
                cost = event.cost,
                isYours = event.playerId == viewingPlayerId
            )

            is CaseSolvedEvent -> ClientEvent.CaseSolved(
                permanentId = event.entityId,
                permanentName = event.entityName
            )

            is BecameRenownedEvent -> ClientEvent.PermanentRenowned(
                permanentId = event.entityId,
                permanentName = event.entityName
            )

            is BecameMonstrousEvent -> ClientEvent.PermanentMonstrous(
                permanentId = event.entityId,
                permanentName = event.entityName
            )

            is AttackDeclarationCancelledEvent -> ClientEvent.AttackCancelled(event.playerId)
            is EnlistedEvent -> ClientEvent.CreatureEnlisted(event.attackerId, event.enlistedId, "${event.attackerName} enlisted ${event.enlistedName}")
            is ExertedEvent -> ClientEvent.PermanentExerted(
                permanentId = event.entityId,
                permanentName = event.entityName
            )

            is UntappedEvent -> ClientEvent.PermanentUntapped(
                permanentId = event.entityId,
                permanentName = event.entityName
            )

            is CreaturesPairedEvent -> ClientEvent.CreaturesPaired(
                firstId = event.firstId,
                firstName = event.firstName,
                secondId = event.secondId,
                secondName = event.secondName
            )

            is CreaturesUnpairedEvent -> ClientEvent.CreaturesUnpaired(
                permanentId = event.entityId,
                permanentName = event.entityName
            )

            is PhasedOutEvent -> ClientEvent.PermanentPhasedOut(
                permanentId = event.entityId,
                permanentName = event.entityName
            )

            is PhasedInEvent -> ClientEvent.PermanentPhasedIn(
                permanentId = event.entityId,
                permanentName = event.entityName
            )

            is CountersAddedEvent -> ClientEvent.CounterAdded(
                permanentId = event.entityId,
                permanentName = event.entityName,
                counterType = event.counterType.printed,
                count = event.amount
            )

            is CountersRemovedEvent -> ClientEvent.CounterRemoved(
                permanentId = event.entityId,
                permanentName = event.entityName,
                counterType = event.counterType.printed,
                count = event.amount
            )

            is StatsModifiedEvent -> ClientEvent.StatsModified(
                targetId = event.targetId,
                targetName = event.targetName,
                powerChange = event.powerChange,
                toughnessChange = event.toughnessChange,
                sourceName = event.sourceName
            )

            is ManaAddedEvent -> {
                val parts = mutableListOf<String>()
                repeat(event.white) { parts.add("{W}") }
                repeat(event.blue) { parts.add("{U}") }
                repeat(event.black) { parts.add("{B}") }
                repeat(event.red) { parts.add("{R}") }
                repeat(event.green) { parts.add("{G}") }
                repeat(event.colorless) { parts.add("{C}") }
                ClientEvent.ManaAdded(
                    playerId = event.playerId,
                    manaString = parts.joinToString("")
                )
            }

            is PlayerLostEvent -> ClientEvent.PlayerLost(
                playerId = event.playerId,
                reason = event.reason.name
            )

            // The player-left cleanup is a consequence of the already-announced loss; the
            // multiplayer board-teardown UX is Phase 3 of backlog/multiplayer.md.
            is PlayerLeftGameEvent -> null

            is GameEndedEvent -> ClientEvent.GameEnded(
                winnerId = event.winnerId
            )

            is HandLookedAtEvent -> {
                // Preserve the observers entitled to the look at event time
                if (event.viewingPlayerId == viewingPlayerId || viewingPlayerId in event.identityViewers) {
                    ClientEvent.HandLookedAt(
                        viewingPlayerId = event.viewingPlayerId,
                        targetPlayerId = event.targetPlayerId,
                        cardIds = event.cardIds
                    )
                } else {
                    null  // Don't reveal to other players that their hand was looked at
                }
            }

            is HandRevealedEvent -> {
                // Public reveal - all players see this event
                ClientEvent.HandRevealed(
                    revealingPlayerId = event.revealingPlayerId,
                    cardIds = event.cardIds
                )
            }

            is CardsRevealedEvent -> {
                // Skip reveal overlay for the revealing player when revealToSelf is false
                // (e.g., behold from hand — the caster already knows what they chose)
                if (!event.revealToSelf && event.revealingPlayerId == viewingPlayerId) {
                    return null
                }
                ClientEvent.CardsRevealed(
                    revealingPlayerId = event.revealingPlayerId,
                    cardIds = event.cardIds,
                    cardNames = event.cardNames,
                    imageUris = event.imageUris,
                    source = event.source,
                    cardOwnerIds = event.cardOwnerIds,
                    fromZone = event.fromZone,
                    toZone = event.toZone,
                    soughtIds = event.soughtIds
                )
            }

            is com.wingedsheep.engine.core.ClashRevealedEvent -> {
                fun who(id: EntityId) = if (id == viewingPlayerId) "You" else playerName(state, id) ?: "Opponent"
                val cards = event.sides.joinToString(" vs ") { side ->
                    "${who(side.playerId)}: ${side.cardName?.let { "$it (mana value ${side.manaValue})" } ?: "no card"}"
                }
                val outcome = when (val winner = event.winnerId) {
                    null -> "nobody wins"
                    viewingPlayerId -> "you win"
                    else -> "${who(winner)} wins"
                }
                ClientEvent.ClashRevealed(
                    sides = event.sides,
                    winnerId = event.winnerId,
                    sourceName = event.sourceName,
                    description = "Clash (${event.sourceName}) — $cards — $outcome"
                )
            }

            is ClashedEvent -> {
                val who = if (event.playerId == viewingPlayerId) "You" else playerName(state, event.playerId) ?: "Opponent"
                ClientEvent.ClashEnded(
                    playerId = event.playerId,
                    won = event.won,
                    putOnBottom = event.putOnBottom,
                    description = when {
                        event.cardName == null -> "$who had no card to clash with"
                        event.putOnBottom -> "$who put ${event.cardName} on the bottom"
                        else -> "$who left ${event.cardName} on top"
                    }
                )
            }

            // The per-die events animate the roll; the instruction summary only feeds triggers.
            is DiceRolledEvent -> null

            is DieRolledEvent -> ClientEvent.DieRolled(event.playerId, event.sides, event.result, event.sourceId, event.sourceName, event.playerId == viewingPlayerId, event.ignored, event.natural)

            is StickerPlacedEvent -> ClientEvent.VariantDeck(
                event.playerId, event.recipient,
                "${playerName(state, event.playerId)} puts a sticker (${event.text}) on " +
                    (objectName(state, event.recipient) ?: "an object")
            )
            is CoinFlipEvent -> ClientEvent.CoinFlipped(
                playerId = event.playerId,
                heads = event.heads,
                won = event.won.takeIf { event.hasWinner && !event.ignored },
                sourceId = event.sourceId,
                sourceName = event.sourceName,
                isYours = event.playerId == viewingPlayerId,
                ignored = event.ignored
            )

            is CardFlippedOntoBattlefieldEvent -> ClientEvent.CardFlippedOntoBattlefield(
                playerId = event.playerId,
                sourceId = event.sourceId,
                sourceName = event.sourceName,
                sourceImageUri = event.sourceImageUri,
                table = event.table,
                landing = event.landing,
                turnedOver = event.landing.turnedOver,
                touched = event.touched,
                affected = event.affected,
                isYours = event.playerId == viewingPlayerId,
            )

            is MutatedEvent -> ClientEvent.Mutated(
                cardId = event.permanentId,
                mutatingCardId = event.mutatingCardId,
                mutatingCardName = event.mutatingCardName,
                targetName = event.targetName,
                controllerId = event.controllerId,
                onTop = event.onTop,
            )

            is TurnFaceUpEvent -> ClientEvent.TurnedFaceUp(
                cardId = event.entityId,
                cardName = event.cardName,
                controllerId = event.controllerId,
                isYours = event.controllerId == viewingPlayerId
            )

            is TransformedEvent -> ClientEvent.Transformed(
                cardId = event.entityId,
                newFaceName = event.newFaceName,
                intoBackFace = event.intoBackFace,
                controllerId = event.controllerId,
                isYours = event.controllerId == viewingPlayerId
            )

            is GameRestartedEvent -> ClientEvent.GameRestarted(
                startingPlayerId = event.startingPlayerId,
                isYourTurn = event.startingPlayerId == viewingPlayerId
            )

            is SubgameStartedEvent -> ClientEvent.SubgameStarted(
                startingPlayerId = event.startingPlayerId,
                depth = event.depth,
                sourceName = event.sourceName,
                isYourTurn = event.startingPlayerId == viewingPlayerId,
            )

            is SubgameEndedEvent -> ClientEvent.SubgameEnded(
                winnerIds = event.winnerIds,
                nonWinnerIds = event.nonWinnerIds,
                depth = event.depth,
                sourceName = event.sourceName,
                youWon = viewingPlayerId in event.winnerIds,
            )

            is TurnChangedEvent -> ClientEvent.TurnChanged(
                turnNumber = event.turnNumber,
                activePlayerId = event.activePlayerId,
                isYourTurn = event.activePlayerId == viewingPlayerId,
                extraTurn = event.extraTurn
            )

            // AttackersDeclaredEvent and BlockersDeclaredEvent are handled in transformEventToList()
            is AttackersDeclaredEvent,
            is BlockersDeclaredEvent, is BlocksCreatedEvent, is RemovedFromCombatEvent -> null

            is TurnOrderReversedEvent -> ClientEvent.TurnOrderReversed()

            is AttackDefenderChangedEvent -> ClientEvent.AttackRedirected(
                attackerId = event.attackerId,
                attackerName = objectName(state, event.attackerId) ?: "A creature",
                defenderName = when {
                    event.defenderId == viewingPlayerId -> "you"
                    else -> objectName(state, event.defenderId) ?: "another defender"
                },
            )

is PermanentsSacrificedEvent -> {
                val names = event.permanentNames.ifEmpty { event.permanentIds.map { "Permanent" } }
                if (names.isNotEmpty()) {
                    ClientEvent.PermanentsSacrificed(
                        playerId = event.playerId,
                        permanentNames = names,
                        isYours = event.playerId == viewingPlayerId
                    )
                } else null
            }

            is com.wingedsheep.engine.core.OwnershipChangedEvent -> ClientEvent.OwnershipChanged(
                cardName = event.cardName,
                newOwnerId = event.newOwnerId,
                isYours = event.newOwnerId == viewingPlayerId
            )

            is ControlChangedEvent -> ClientEvent.ControlChanged(
                permanentName = event.permanentName,
                newControllerId = event.newControllerId,
                isYours = event.newControllerId == viewingPlayerId
            )

            is CreatureTypeRevealedEvent -> ClientEvent.CreatureTypeRevealed(
                playerId = event.playerId,
                sourceId = event.sourceId,
                sourceName = event.sourceName,
                revealedType = event.revealedType,
                isYours = event.playerId == viewingPlayerId
            )

            is com.wingedsheep.engine.core.VotingFinishedEvent -> {
                val tallies = event.ballots.groupingBy { it.choice }.eachCount().entries.sortedByDescending { it.value }
                // A secret choice that only counts as a vote names its picks as it reveals them.
                if (tallies.isEmpty() || event.ballots.any { it.candidateId?.value == it.choice }) null
                else ClientEvent.VotingFinished(
                    "Votes${event.ballots.first().sourceName?.let { " ($it)" }.orEmpty()}: " +
                        tallies.joinToString(", ") { "${it.key} ${it.value}" }
                )
            }
            // Emitted once the vote is public: as it is cast, or when secret votes are revealed.
            is VoteCastEvent -> ClientEvent.VoteCast(
                playerId = event.playerId,
                choice = event.choice,
                choices = event.choices,
                candidateId = event.candidateId,
                stillToVote = event.stillToVote,
                sourceName = event.sourceName,
                description = if (event.playerId == viewingPlayerId) "You voted for ${event.choice}"
                    else "${playerName(state, event.playerId) ?: "Opponent"} voted for ${event.choice}",
            )

            // Each fighter has its own event; whoever comes second has already been told of.
            is CreatureFoughtEvent -> {
                fun name(id: EntityId) = state?.getEntity(id)?.get<CardComponent>()
                    ?.let { nameVisibleToAll(state, id, it.name) } ?: "A creature"
                if (event.second) null else ClientEvent.CreaturesFought(
                    creatureId = event.creatureId,
                    opponentId = event.opponentId,
                    controllerId = event.controllerId,
                    description = if (event.creatureId == event.opponentId) "${name(event.creatureId)} fought itself"
                        else "${name(event.creatureId)} fought ${name(event.opponentId)}",
                )
            }

            is CardCycledEvent -> ClientEvent.CardCycled(
                playerId = event.playerId,
                cardName = event.cardName,
                isYours = event.playerId == viewingPlayerId
            )

            // Internal trigger signal. The tap, activated ability, and resulting continuous effect
            // already provide the player-visible narration and state change.
            is CrewOrSaddleContributionEvent -> ClientEvent.CreatureLentPower(
                creatureId = event.contributorId,
                creatureName = objectName(state, event.contributorId) ?: "A creature",
                permanentId = event.permanentId,
                permanentName = objectName(state, event.permanentId) ?: "a permanent",
                controllerId = event.controllerId,
                use = when (event.kind) {
                    CrewOrSaddleKind.CREW -> ClientEvent.PowerUse.CREW
                    CrewOrSaddleKind.SADDLE -> ClientEvent.PowerUse.SADDLE
                },
                power = event.power
            )
            is CreatureStationedEvent -> ClientEvent.CreatureLentPower(
                creatureId = event.creatureId,
                creatureName = objectName(state, event.creatureId) ?: "A creature",
                permanentId = event.permanentId,
                permanentName = objectName(state, event.permanentId) ?: "a permanent",
                controllerId = event.controllerId,
                use = ClientEvent.PowerUse.STATION,
                power = event.power
            )
            is com.wingedsheep.engine.core.BecameCrewedEvent -> ClientEvent.PermanentCrewed(
                permanentId = event.entityId,
                permanentName = event.entityName
            )

            // Internal signal that drives the CR 702.35a madness trigger. The player-visible
            // narration is already complete without it: the CardsDiscardedEvent says the card was
            // discarded, the redirected ZoneChangeEvent shows it landing in exile, and the madness
            // trigger itself appears on the stack with its own description.
            is CardExiledWithMadnessEvent -> null
            // Internal signal that drives the CR 702.94a miracle trigger. The table sees the reveal
            // through the CardsRevealedEvent emitted beside it, and the trigger on the stack.
            is CardRevealedForMiracleEvent -> null
            // The milled cards' own zone changes already narrate the mill; this event exists for
            // mill triggers and the milled-this-turn stamp.
            is com.wingedsheep.engine.core.CardsMilledEvent -> null

            is CardPlottedEvent -> ClientEvent.CardPlotted(
                playerId = event.playerId,
                cardName = event.cardName,
                isYours = event.playerId == viewingPlayerId
            )

            is GiftGivenEvent -> ClientEvent.GiftGiven(
                playerId = event.controllerId,
                sourceName = event.sourceName,
                isYours = event.controllerId == viewingPlayerId
            )

            is ScriedEvent -> libraryLooked(event.playerId, "scried", event.count, event.sourceName, viewingPlayerId, state, bottom = event.bottomCount)
            is SurveiledEvent -> libraryLooked(event.playerId, "surveilled", event.count, event.sourceName, viewingPlayerId, state, graveyard = event.graveyardCount)

            is LibraryShuffledEvent -> ClientEvent.LibraryShuffled(
                playerId = event.playerId,
                isYours = event.playerId == viewingPlayerId
            )

            is AbilityCounteredEvent -> ClientEvent.AbilityCountered(
                abilityDescription = event.description
            )

            is AbilityFizzledEvent -> ClientEvent.AbilityFizzled(
                abilityDescription = event.description,
                reason = event.reason
            )

            // Internal signal only — TriggerDetector turns this into a real PendingTrigger for the
            // reflexive ability, which emits its own AbilityTriggeredEvent/AbilityResolvedEvent (and
            // AbilityFizzledEvent if its target becomes illegal) once it's actually on the stack.
            is ReflexiveAbilityTriggeredEvent -> null

            is CardRevealedFromDrawEvent -> {
                ClientEvent.CardsRevealed(
                    revealingPlayerId = event.playerId,
                    cardIds = listOf(event.cardEntityId),
                    cardNames = listOf(event.cardName),
                    // The overlay shows `source` as a card (its art and hover preview), so name the
                    // permanent whose reveal this is — Primitive Etchings, God-Eternal Kefnet.
                    source = event.revealedBy.firstNotNullOfOrNull { id ->
                        state?.getEntity(id)?.get<com.wingedsheep.engine.state.components.identity.CardComponent>()?.name
                    }
                )
            }

            // Carries the ids so FaceDownEventMasker hides a face-down object's name per viewer.
            is TargetReselectedEvent -> ClientEvent.TargetReselected(
                spellOrAbilityId = event.spellOrAbilityId,
                spellOrAbilityName = event.spellOrAbilityName,
                oldTargetId = event.oldTargetId,
                oldTargetName = event.oldTargetName,
                newTargetId = event.newTargetId,
                newTargetName = event.newTargetName,
                sourceName = event.sourceName
            )

            is CardsChosenAtRandomEvent -> cardsChosenAtRandom(event, viewingPlayerId, state)
            is SecretChoicesRevealedEvent -> ClientEvent.SecretChoicesRevealed(event.sourceName, event.choices)
            is OptionDrawnAtRandomEvent -> ClientEvent.OptionDrawnAtRandom(event.sourceName, event.options, event.chosen)

            is RandomTargetChosenEvent -> ClientEvent.RandomTargetChosen(
                controllerId = event.controllerId,
                sourceId = event.sourceId,
                sourceName = event.sourceName,
                candidateIds = event.candidateIds,
                chosenId = event.chosenId,
                chosenName = event.chosenName
            )

            is TeamBlockerChoiceEvent -> ClientEvent.DecisionMade(
                playerId = event.playerId,
                isYours = event.playerId == viewingPlayerId,
                description = event.description,
            )

            is DecisionSubmittedEvent -> {
                if (event.description != null) {
                    val isYours = event.playerId == viewingPlayerId
                    val desc = when (isYours) {
                        true -> "You: ${event.privateSourceName?.let { "($it) " } ?: ""}${event.description}"
                        false -> "Opponent: ${event.description}"
                    }
                    ClientEvent.DecisionMade(
                        playerId = event.playerId,
                        isYours = isYours,
                        description = desc
                    )
                } else null
            }

            // Events that don't need client representation or are handled differently
            is DrawFailedEvent,
            is PhaseChangedEvent,
            is StepChangedEvent,
            is TurnEndedByEffectEvent,
            is TurnSkippedEvent,
            is PriorityChangedEvent,
            is ManaSpentEvent,
            is ManaPoolChangedEvent,
            is StaticAbilityGrantedEvent,
            is CopiableCharacteristicsChangedEvent,
            is SpellXChangedEvent,
            is CopiableTriggeredAbilityAddedEvent,
            is DamagePreventionShieldCreatedEvent,
            is BlockerDeclarationPolicyChangedEvent,
            is TextChangedEvent,
            is com.wingedsheep.engine.core.TextBoxesExchangedEvent,
            is PermanentTappedForManaEvent,
            is ManaAbilityResolvedEvent,
            is DecisionRequestedEvent,
            is SagaChapterResolvedEvent,
            is DiscardRequiredEvent,
            is LookedAtCardsEvent,
            is GraveyardOrderedEvent,
            is LibraryReorderedEvent,
            is KeywordGrantedEvent,
            is CitysBlessingGainedEvent,
            is EnduringStoryGainedEvent,
            is MaximumHandSizeRemovedEvent,
            is MaximumHandSizeReducedEvent,
            is RingTemptedEvent,
            // Internal signal for "whenever you face a dilemma" triggers; the cast, activation or
            // trigger whose modes were chosen is what the log shows.
            is DilemmaFacedEvent,
            // Internal signal for "whenever you proliferate" triggers; the counters themselves are
            // surfaced by their own CountersAddedEvents.
            is ProliferatedEvent,
            // Internal signal that fires "whenever you discover" watcher triggers (Curator of
            // Sun's Creation); the reveal/exile/cast moves are surfaced by their own events, so no
            // separate client event.
            is DiscoveredEvent,
            // Internal signal that fires "whenever you collect evidence" watcher triggers
            // (Surveillance Monitor, Evidence Examiner); the exiles themselves are already
            // surfaced by their own zone-change events, so no separate client event.
            is EvidenceCollectedEvent,
            // Internal signal that fires "whenever you forage" watcher triggers (Corpseberry
            // Cultivator); the three exiles or the Food's sacrifice are already surfaced by their
            // own zone-change / sacrifice events, so no separate client event.
            is ForagedEvent,
            // Internal signal that fires "whenever you foretell a card" watcher triggers (Dream
            // Devourer); the face-down exile is already surfaced by its own zone-change event, and
            // the card's identity is hidden from opponents.
            is ForetoldEvent,
            // Internal signal that fires "whenever you investigate" watcher triggers (Erdwal
            // Illuminator); the Clue itself is already surfaced by its own zone-change event.
            is InvestigatedEvent,
            // Internal signal that fires "whenever a creature you control explores" watcher
            // triggers; the reveal/hand/counter moves are already surfaced by their own events, so
            // no separate client event.
            is PermanentExploredEvent,
            // Internal signal that fires "whenever a creature you control connives" watcher
            // triggers; the draw, the discard and the +1/+1 counter are already surfaced by their
            // own events, so no separate client event.
            is PermanentConnivedEvent,
            // Internal signal that fires "exploits a creature" watcher triggers (Skull Skaab); the
            // sacrifice is already surfaced by PermanentsSacrificedEvent and the payoff by the
            // exploiting creature's own triggered/reflexive ability, so no separate client event.
            is ExploitedEvent,
            // Internal signal that fires "when this creature trains" watcher triggers (Savior of
            // Ollenbock); the +1/+1 counter the training ability placed is already surfaced by its
            // own CountersAddedEvent (animation + log), so no separate client event.
            is TrainedEvent,
            // Same for "whenever this creature evolves" (Watchful Radstag): the evolve counter is
            // already surfaced by its own CountersAddedEvent.
            is EvolvedEvent,
            // Internal signal that fires "when this creature's echo cost is paid" (Shah of Naar
            // Isle); the payment itself is already surfaced by its own mana / discard / sacrifice events.
            is KeywordCostPaidEvent,
            // Internal signal that fires "when a [quality] is championed with this creature"
            // watcher triggers (Mistbind Clique); the exile itself is already surfaced by its own
            // zone-change event, so no separate client event.
            is ChampionedEvent,
            is BendPerformedEvent,
            is ManifestedDreadEvent,
            is LibrarySearchedEvent,
            is TurnedFaceDownEvent,
            // The flip shows in state — the new name and a 180° `imageRotation` — so no
            // separate client event.
            is FlippedEvent,
            is CreatureTypeChangedEvent,
            is BecomesTargetEvent,
            is SpellCopiedEvent,
            is CreatureGoadedEvent,
            is CreatureNoLongerGoadedEvent,
            is ClassLevelChangedEvent -> null

            is RoomFullyUnlockedEvent -> ClientEvent.RoomFullyUnlocked(
                roomId = event.roomId,
                roomName = event.roomName,
                controllerId = event.controllerId,
                isYours = event.controllerId == viewingPlayerId
            )

            is DoorUnlockedEvent -> ClientEvent.DoorUnlocked(
                roomId = event.roomId,
                roomName = event.roomName,
                faceName = event.faceName,
                controllerId = event.controllerId,
                becameFullyUnlocked = event.becameFullyUnlocked,
                isYours = event.controllerId == viewingPlayerId
            )

            is DoorLockedEvent -> ClientEvent.DoorLocked(
                roomId = event.roomId,
                roomName = event.roomName,
                faceName = event.faceName,
                controllerId = event.controllerId,
                isYours = event.controllerId == viewingPlayerId
            )

            // Internal: drives "becomes attached" triggers; the attach itself is already
            // reflected by the attachment's zone-change/move animation, so no separate client event.
            is PermanentAttachedEvent -> null

            // Internal: the unattach is reflected by the attachment re-rendering loose on the
            // battlefield, so no separate client event.
            is PermanentUnattachedEvent -> null

            is ResolutionControlEvent,
            is TurnHijackedEvent,
            is CommitCrimeEvent,
            is CardPlayedFromPermissionEvent,
            is TargetsChosenEvent,
            is PlayerActionPermissionsChangedEvent,
            is PlayerActionTakenEvent -> null

            is VariantDeckEvent -> {
                val player = playerName(state, event.playerId)
                val text = when (event.kind) {
                    VariantEventKind.OPEN -> "$player opens ${event.cardName}"
                    VariantEventKind.VISIT -> "$player visits ${event.cardName}"
                    VariantEventKind.PRIZE -> "$player claims the prize of ${event.cardName}"
                    VariantEventKind.ARRIVE -> "$player planeswalks to ${event.cardName}"
                    VariantEventKind.ENCOUNTER -> "$player encounters ${event.cardName}"
                    VariantEventKind.MOTION -> "$player sets ${event.cardName} in motion"
                    VariantEventKind.CHAOS -> "Chaos ensues on ${event.cardName}"
                    VariantEventKind.BLANK -> "$player rolled a blank"
                    VariantEventKind.PLANESWALK_SYMBOL -> "$player rolled the Planeswalker symbol"
                    else -> null
                }
                text?.let { ClientEvent.VariantDeck(event.playerId, event.cardId, it) }
            }
        }
    }

    /** Where a card went, as far as this viewer may know. */
    private fun zoneChange(event: ZoneChangeEvent, viewingPlayerId: EntityId, state: GameState?): ClientEvent? {
        val isYours = event.ownerId == viewingPlayerId
        // A move between hidden zones (a mulligan, a card put back from hand, a tuck
        // within a library) is identified only to an owner who held the card in hand at
        // one end. Anything else learns that a card moved, not which one: a reveal that
        // makes it public arrives as its own event.
        // A conjured card comes from no zone at all, so one made in a hidden zone is just as unseen.
        val hiddenOrigin = event.fromZone == null || event.fromZone in HIDDEN_ZONES || event.fromFaceDownExile
        val hiddenMove = hiddenOrigin && event.toZone in HIDDEN_ZONES
        val identified = !hiddenMove ||
            (isYours && (event.fromZone == Zone.HAND || event.toZone == Zone.HAND))
        // A card that landed face down (manifested, foretold, exiled face down) keeps its
        // face from everyone but its owner, who may look at it.
        val faceDownName = if (isYours) null else state?.let { faceDownDisplayName(it, event.entityId) }
        val movedCardId = if (identified) event.entityId else null
        val movedCardName = when {
            !identified -> "card"
            faceDownName != null -> faceDownName
            else -> event.entityName
        }
        return when (event.toZone) {
            com.wingedsheep.sdk.core.Zone.BATTLEFIELD -> ClientEvent.PermanentEntered(
                cardId = event.entityId,
                cardName = movedCardName,
                controllerId = event.ownerId,
                enteredTapped = false, // Would need to check state
                isYours = isYours,
                copyOf = event.copyOfOriginalName
            )
            com.wingedsheep.sdk.core.Zone.GRAVEYARD -> ClientEvent.PermanentLeft(
                cardId = event.entityId,
                cardName = movedCardName,
                destination = "graveyard",
                ownerId = event.ownerId,
                isYours = isYours
            )
            com.wingedsheep.sdk.core.Zone.EXILE -> ClientEvent.PermanentLeft(
                cardId = event.entityId,
                cardName = movedCardName,
                destination = "exile",
                ownerId = event.ownerId,
                isYours = isYours
            )
            com.wingedsheep.sdk.core.Zone.HAND -> ClientEvent.PermanentLeft(
                cardId = movedCardId,
                cardName = movedCardName,
                destination = "hand",
                ownerId = event.ownerId,
                isYours = isYours
            )
            com.wingedsheep.sdk.core.Zone.LIBRARY -> ClientEvent.PermanentLeft(
                cardId = movedCardId,
                cardName = movedCardName,
                destination = "library",
                ownerId = event.ownerId,
                isYours = isYours
            )
            else -> null
        }
    }

    /** A draw; the cards are named only to those who see them. */
    private fun cardsDrawn(event: CardsDrawnEvent, viewingPlayerId: EntityId): ClientEvent? {
        val isYours = event.playerId == viewingPlayerId
        val canSeeIdentity = isYours || viewingPlayerId in event.identityViewers
        return if (event.cardIds.isNotEmpty()) {
            if (event.count > 1) {
                // For multiple cards, show the count and names if visible
                val cardNamesList = if (canSeeIdentity && event.cardNames.isNotEmpty()) {
                    event.cardNames
                } else emptyList()
                val desc = when {
                    isYours && cardNamesList.isNotEmpty() ->
                        "You drew ${event.count} cards: ${cardNamesList.joinToString(", ")}"
                    isYours -> "You drew ${event.count} cards"
                    canSeeIdentity && cardNamesList.isNotEmpty() ->
                        "Opponent drew ${event.count} cards: ${cardNamesList.joinToString(", ")}"
                    else -> "Opponent drew ${event.count} cards"
                }
                ClientEvent.CardDrawn(
                    playerId = event.playerId,
                    cardId = if (canSeeIdentity) event.cardIds.first() else null,
                    cardName = if (canSeeIdentity) event.cardNames.firstOrNull() else null,
                    isYours = isYours,
                    description = desc
                )
            } else {
                val firstName = event.cardNames.firstOrNull()
                ClientEvent.CardDrawn(
                    playerId = event.playerId,
                    cardId = if (canSeeIdentity) event.cardIds.first() else null,
                    cardName = if (canSeeIdentity) firstName else null,
                    isYours = isYours
                )
            }
        } else null
    }

    /** A discard, unless it paid for cycling. */
    private fun cardsDiscarded(event: CardsDiscardedEvent, viewingPlayerId: EntityId): ClientEvent? {
        // A cycling cost's discard is already narrated by its CardCycledEvent — logging
        // both would read as two separate actions.
        return if (event.cardIds.isNotEmpty() && !event.asCyclingCost) {
            val isYours = event.playerId == viewingPlayerId
            val visibleNames = event.cardIds.mapIndexed { index, id ->
                if (!isYours && id in event.undefinedCharacteristics) "a card"
                else event.cardNames.getOrNull(index) ?: "Card"
            }
            val firstId = event.cardIds.first().takeUnless { !isYours && it in event.undefinedCharacteristics }
            if (visibleNames.size > 1) {
                val names = visibleNames.joinToString(", ")
                val desc = when (isYours) {
                    true -> "You discarded $names"
                    false -> "Opponent discarded $names"
                }
                ClientEvent.CardDiscarded(
                    playerId = event.playerId,
                    cardId = firstId,
                    cardName = visibleNames.firstOrNull() ?: "Card",
                    isYours = isYours,
                    description = desc
                )
            } else {
                val firstName = visibleNames.firstOrNull() ?: "Card"
                ClientEvent.CardDiscarded(
                    playerId = event.playerId,
                    cardId = firstId,
                    cardName = firstName,
                    isYours = isYours
                )
            }
        } else null
    }

    /** A random choice of cards, with the candidates this viewer may see. */
    private fun cardsChosenAtRandom(event: CardsChosenAtRandomEvent, viewingPlayerId: EntityId, state: GameState?): ClientEvent? {
        // Everyone sees the cards of a public zone; only its owner sees a hand.
        val poolSeen = event.zone in OPEN_ZONES || (event.zone == Zone.HAND && event.playerId == viewingPlayerId)
        val chosen = event.chosenIds.mapIndexed { i, id ->
            if (poolSeen || event.discarding || isOpenlyVisible(state, id)) {
                ClientEvent.RandomlyChosenCard(
                    id, event.chosenNames.getOrNull(i), state?.getEntity(id)?.get<CardComponent>()?.imageUri
                )
            } else ClientEvent.RandomlyChosenCard(null, null, null)
        }
        val names = chosen.map { it.name ?: "a card" }
        val what = if (names.size == 1) names.single() else names.dropLast(1).joinToString(", ") + " and " + names.last()
        val said = "$what ${if (names.size == 1) "was" else "were"} chosen at random"
        return ClientEvent.CardsChosenAtRandom(
            playerId = event.playerId,
            zone = event.zone,
            sourceId = event.sourceId,
            sourceName = event.sourceName,
            candidateIds = if (poolSeen) event.candidateIds else emptyList(),
            chosen = chosen,
            discarding = event.discarding,
            description = (event.sourceName?.let { "$it: $said" } ?: said.replaceFirstChar(Char::uppercase)) +
                if (event.discarding) " to be discarded" else ""
        )
    }

    /** What the whole table sees of a scry or a surveil; null when there was no card to look at. */
    private fun libraryLooked(
        playerId: EntityId, verb: String, count: Int, sourceName: String,
        viewingPlayerId: EntityId, state: GameState?, bottom: Int = 0, graveyard: Int = 0,
    ): ClientEvent? {
        if (count <= 0) return null
        val top = (count - bottom - graveyard).coerceAtLeast(0)
        val where = listOfNotNull(
            "$top on top".takeIf { top > 0 }, "$bottom on the bottom".takeIf { bottom > 0 },
            "$graveyard into the graveyard".takeIf { graveyard > 0 },
        ).joinToString(", ")
        val who = if (playerId == viewingPlayerId) "You" else playerName(state, playerId) ?: "Opponent"
        return ClientEvent.LibraryLooked(playerId, top, bottom, graveyard, sourceName, "$who $verb $count: $where")
    }
}
