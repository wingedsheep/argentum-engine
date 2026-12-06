package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.conditions.WasKicked
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Marsh Casualties
 * {B}{B}
 * Sorcery
 * Kicker {3}
 * Creatures target player controls get -1/-1 until end of turn. If this spell was kicked, those
 * creatures get -2/-2 until end of turn instead.
 */
val MarshCasualties = card("Marsh Casualties") {
    manaCost = "{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Kicker {3} (You may pay an additional {3} as you cast this spell.)\n" +
        "Creatures target player controls get -1/-1 until end of turn. If this spell was kicked, " +
        "those creatures get -2/-2 until end of turn instead."

    keywordAbility(KeywordAbility.kicker("{3}"))

    spell {
        val player = target(Targets.Player)
        val creatures = GroupFilter(GameObjectFilter.Creature.targetPlayerControls(player))
        effect = Effects.If(
            condition = WasKicked,
            then = Effects.ForEachInGroup(creatures, Effects.ModifyStats(-2, -2, EffectTarget.IterationEntity)),
            otherwise = Effects.ForEachInGroup(creatures, Effects.ModifyStats(-1, -1, EffectTarget.IterationEntity))
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "101"
        artist = "Scott Chou"
        imageUri = "https://cards.scryfall.io/normal/front/2/8/28476d0d-60ea-4d08-890c-0e6502ee3d2a.jpg?1783942151"
    }
}
