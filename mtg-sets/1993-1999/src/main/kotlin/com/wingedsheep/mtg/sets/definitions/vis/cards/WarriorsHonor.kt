package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget


/**
 * Warrior's Honor
 * {2}{W}
 * Instant
 * Creatures you control get +1/+1 until end of turn.
 */
val WarriorsHonor = card("Warrior's Honor") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Creatures you control get +1/+1 until end of turn."
    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl()),
            Effects.ModifyStats(1, 1, EffectTarget.IterationEntity)
        )
    }
    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "24"
        artist = "D. Alexander Gregory"
        flavorText = "\"We are to be bound together as the reeds of a basket.\"\n—Asmira, Rashida, and Jabari, unity chant"
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7babd273-3e20-4cf9-bf21-c602eb729fc5.jpg"
        ruling("2007-07-15", "Warrior’s Honor affects creatures you control that are on the battlefield at the time it resolves. If you put a creature onto the battlefield later in the turn, that creature won’t get the bonus.")
    }
}
