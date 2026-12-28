package com.wingedsheep.engine.mechanics

import com.wingedsheep.engine.event.GrantedActivatedAbility
import com.wingedsheep.engine.event.GrantedStaticAbility
import com.wingedsheep.engine.event.GrantedTriggeredAbility
import com.wingedsheep.engine.mechanics.layers.ContinuousEffect
import com.wingedsheep.engine.mechanics.layers.Modification
import com.wingedsheep.engine.state.GameState
import com.wingedsheep.engine.state.components.battlefield.AttachedToComponent
import com.wingedsheep.engine.state.components.battlefield.TimestampComponent
import com.wingedsheep.engine.state.components.identity.*
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.StickerAbilities
import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GrantKeyword

/** Recomputed from the current public objects, never placed in a card's copiable text. */
internal class StickerGrants(
    val characteristics: List<ContinuousEffect> = emptyList(),
    val activated: List<GrantedActivatedAbility> = emptyList(),
    val triggered: List<GrantedTriggeredAbility> = emptyList(),
    val statics: List<GrantedStaticAbility> = emptyList(),
) {
    companion object {
        val EMPTY = StickerGrants()

        /** Cast permissions function before a permanent enters, including on cards
         * stickered directly in the graveyard. Preserve any cheaper printed option. */
        fun castingPermissions(
            state: GameState, cardId: EntityId,
            definition: com.wingedsheep.sdk.model.CardDefinition,
        ): List<com.wingedsheep.sdk.scripting.MayCastSelfFromZones> = buildList {
            val projected = state.projectedState
            // Losing abilities in the graveyard removes the printed permission and
            // any earlier grant, but a later ability sticker can add it anew.
            if (!projected.hasLostAbilitiesInGraveyard(cardId)) definition.script.staticAbilities.filterIsInstanceTo(this)
            val card = state.getEntity(cardId) ?: return@buildList
            for (item in card.get<StickersComponent>()?.placed.orEmpty()) {
                if (item.kind != StickerKind.ABILITY || projected.graveyardGrantLost(cardId, item.timestamp)) continue
                StickerAbilities.get(item.number, item.slot).script.staticAbilities.filterIsInstanceTo(this)
            }
        }

        fun collect(state: GameState): StickerGrants {
            val characteristics = mutableListOf<ContinuousEffect>()
            val activated = mutableListOf<GrantedActivatedAbility>()
            val triggered = mutableListOf<GrantedTriggeredAbility>()
            val statics = mutableListOf<GrantedStaticAbility>()
            val battlefield = state.getBattlefield()
            // Chameleon reads layer 2's controller. Pin cannot share if Pin itself has
            // lost its abilities. Project without these sharing effects so neither
            // query depends on its own result. The direct sticker grants remain live.
            val sharingProjection by lazy(LazyThreadSafetyMode.NONE) {
                var independent = state
                for (id in battlefield) {
                    if (state.getEntity(id)?.has<StickerSharingComponent>() != true) continue
                    independent = independent.updateEntity(id) { it.without<StickerSharingComponent>() }
                }
                independent.projectedState
            }

            fun grant(holder: EntityId, item: PlacedSticker, source: EntityId = holder, timestamp: Long = item.timestamp) {
                val ability = StickerAbilities.get(item.number, item.slot)
                val qualifier = "sticker-${item.sheetIndex}-${item.slot}-$source"
                for (a in ability.script.activatedAbilities) {
                    activated += GrantedActivatedAbility(holder, a.copy(id = a.id.qualifiedBy(qualifier)),
                        Duration.Permanent, source, timestamp = timestamp)
                }
                for (a in ability.script.triggeredAbilities) {
                    triggered += GrantedTriggeredAbility(holder, a.copy(id = a.id.qualifiedBy(qualifier)),
                        Duration.Permanent, source, timestamp = timestamp)
                }
                for (a in ability.script.staticAbilities + ability.keywords.map { GrantKeyword(it, Filters.Self) }) {
                    statics += GrantedStaticAbility(holder, a, Duration.Permanent, source, layerTimestamp = timestamp)
                }
            }

            for (id in battlefield) {
                val card = state.getEntity(id) ?: continue
                for (item in card.get<StickersComponent>()?.placed.orEmpty()) {
                    val sticker = item.sticker
                    val modification = when (sticker.kind) {
                        StickerKind.ART -> continue
                        StickerKind.ABILITY -> {
                            grant(id, item)
                            continue
                        }
                        StickerKind.NAME -> Modification.SetName(sticker.text, insertAfter = item.position)
                        StickerKind.POWER_TOUGHNESS ->
                            Modification.SetPowerToughness(sticker.power, sticker.toughness, creaturesOnly = true)
                    }
                    characteristics += ContinuousEffect(id, item.timestamp, modification, setOf(id), fromStaticAbility = false)
                }

                val sharing = card.get<StickerSharingComponent>() ?: continue
                if (card.hasHiddenText || sharingProjection.hasLostAllAbilities(id)) continue
                val timestamp = card.get<TimestampComponent>()?.timestamp ?: 0
                if (sharing.equippedCreature) {
                    val host = card.get<AttachedToComponent>()?.targetId ?: continue
                    for (item in card.get<StickersComponent>()?.placed.orEmpty()) {
                        if (item.kind == StickerKind.ABILITY) grant(host, item, id, timestamp)
                    }
                } else {
                    val controller = sharingProjection.getController(id) ?: continue
                    for (donor in battlefield + state.getZone(controller, Zone.GRAVEYARD)) {
                        val other = state.getEntity(donor) ?: continue
                        if (id == donor || other.get<CardComponent>()?.ownerId != controller) continue
                        for (item in other.get<StickersComponent>()?.placed.orEmpty()) {
                            if (item.kind == StickerKind.ABILITY) grant(id, item, id, timestamp)
                        }
                    }
                }
            }
            return StickerGrants(characteristics, activated, triggered, statics)
        }
    }
}
