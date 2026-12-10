package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Torrent of Souls
 * {4}{B/R}
 * Sorcery
 *
 * Return up to one target creature card from your graveyard to the battlefield if {B} was spent to
 * cast this spell. Creatures target player controls get +2/+0 and gain haste until end of turn if {R}
 * was spent to cast this spell. (Do both if {B}{R} was spent.)
 *
 * Both targets are declared on cast regardless of the mana paid; each half is gated by its own
 * `ManaSpentToCastIncludes` check, read against the whole cost's payment on resolution (River's Grasp
 * shape). The pump half affects the creatures that player controls as the spell resolves.
 */
val TorrentOfSouls = card("Torrent of Souls") {
    manaCost = "{4}{B/R}"
    typeLine = "Sorcery"
    oracleText = "Return up to one target creature card from your graveyard to the battlefield if {B} was " +
        "spent to cast this spell. Creatures target player controls get +2/+0 and gain haste until end of " +
        "turn if {R} was spent to cast this spell. (Do both if {B}{R} was spent.)"

    spell {
        val creatureCard = target(TargetFilter.CreatureInYourGraveyard, optional = true)
        val player = target(Targets.Player)
        effect = Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredBlack = 1),
            then = Effects.Move(creatureCard, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD),
        ) then Effects.If(
            condition = Conditions.ManaSpentToCastIncludes(requiredRed = 1),
            then = Effects.ForEachInGroup(
                filter = GroupFilter(GameObjectFilter.Creature.targetPlayerControls(player)),
                effect = Effects.ModifyStats(2, 0, EffectTarget.IterationEntity) then
                    Effects.GrantKeyword(Keyword.HASTE, EffectTarget.IterationEntity),
            ),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "199"
        artist = "Ian Edward Ameling"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4d1e3eff-d6b2-4758-ac50-91f79cd21b93.jpg?1783942724"
        ruling("2016-06-08", "This spell cares about what mana was spent to pay its total cost, not just what mana was spent to pay the hybrid mana symbol in its cost.")
        ruling("2016-06-08", "This spell checks on resolution to see if any mana of the appropriate colors were spent to pay its cost. It doesn't matter how much mana of that color was spent; the effect isn't multiplied.")
        ruling("2016-06-08", "If this spell is copied, the copy will not have had any colors of mana paid for it, no matter what colors were spent on the original spell.")
    }
}
