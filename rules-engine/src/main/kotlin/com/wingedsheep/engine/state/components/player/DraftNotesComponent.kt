package com.wingedsheep.engine.state.components.player

import com.wingedsheep.engine.state.Component
import com.wingedsheep.sdk.model.DraftAbility
import com.wingedsheep.sdk.model.DraftNotes
import com.wingedsheep.sdk.model.EntityId
import kotlinx.serialization.Serializable

/** The player's draft record. [trackers] are table seats translated into this game's player IDs.
 * [exiled] holds those sideboard objects the player exiled while preparing the deck. */
@Serializable
data class DraftNotesComponent(
    val notes: DraftNotes = DraftNotes(),
    val trackers: Set<EntityId> = emptySet(),
    val exiled: Map<DraftAbility, List<EntityId>> = emptyMap(),
    /** Layer projection has no card registry when it checks the names added by Spy Kit. */
    val nonlegendaryCreatureNames: Set<String> = emptySet(),
    val revealedBeforeShuffle: List<String> = emptyList(),
) : Component
