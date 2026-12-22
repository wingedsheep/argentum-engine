package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RedirectDamage
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Weathered Bodyguards — Time Spiral #46
 * {5}{W} · Creature — Human Soldier · 2/5 · Rare
 *
 * As long as this creature is untapped, all combat damage that would be dealt to you by unblocked
 * creatures is dealt to this creature instead.
 * Morph {3}{W}
 *
 * Veteran Bodyguard's redirect narrowed to combat damage. A blocked creature stays blocked even if
 * its blocker leaves combat, so its trample damage is never redirected.
 */
val WeatheredBodyguards = card("Weathered Bodyguards") {
    manaCost = "{5}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 5
    oracleText = "As long as this creature is untapped, all combat damage that would be dealt to you by unblocked creatures is dealt to this creature instead.\n" +
        "Morph {3}{W} (You may cast this card face down as a 2/2 creature for {3}. Turn it face up any time for its morph cost.)"

    replacementEffect(
        RedirectDamage(
            redirectTo = EffectTarget.Self,
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.You,
                source = GameObjectFilter.Creature.unblocked(),
                damageType = DamageType.Combat,
            ),
            condition = Conditions.SourceIsUntapped,
        )
    )

    morph = "{3}{W}"

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "46"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/991a18e5-a183-4b84-b157-5a3609b3f910.jpg?1783943248"
        ruling("2006-09-25", "Weathered Bodyguards affects only combat damage from unblocked creatures. It won’t affect noncombat damage, and it won’t affect trample damage.")
    }
}
