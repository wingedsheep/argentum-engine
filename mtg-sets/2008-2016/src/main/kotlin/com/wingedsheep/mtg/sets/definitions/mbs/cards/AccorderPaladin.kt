package com.wingedsheep.mtg.sets.definitions.mbs.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Accorder Paladin
 * {1}{W}
 * Creature — Human Knight
 * 3/1
 *
 * Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 until end
 * of turn.)
 *
 * Battle cry is modeled from its reminder text, as on Hero of Bladehold.
 */
val AccorderPaladin = card("Accorder Paladin") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Knight"
    power = 3
    toughness = 1
    oracleText = "Battle cry (Whenever this creature attacks, each other attacking creature gets +1/+0 " +
        "until end of turn.)"

    // Battle cry
    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.ForEachInGroup(
            GroupFilter(
                baseFilter = GameObjectFilter.Creature.attacking(),
                excludeSelf = true,
            ),
            Effects.ModifyStats(1, 0, EffectTarget.IterationEntity),
        )
        description = "Battle cry (Whenever this creature attacks, each other attacking creature gets " +
            "+1/+0 until end of turn.)"
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "1"
        artist = "Kekai Kotaki"
        flavorText = "\"I fight for the suns, the surface, and everything in between.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df0a4370-729d-40e7-b68b-21902648492d.jpg?1783941394"
    }
}
