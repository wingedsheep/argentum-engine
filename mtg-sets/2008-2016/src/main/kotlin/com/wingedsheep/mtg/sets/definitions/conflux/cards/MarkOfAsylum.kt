package com.wingedsheep.mtg.sets.definitions.conflux.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient

/**
 * Mark of Asylum
 * {1}{W}
 * Enchantment
 * Prevent all noncombat damage that would be dealt to creatures you control.
 *
 * Crystal Barricade's shape without `notSourceItself()` (the Mark isn't a creature): a continuous
 * [PreventDamage] replacement (`amount = null` = prevent all) restricted to `DamageType.NonCombat`
 * and to creatures you control, re-evaluated per damage instance.
 */
val MarkOfAsylum = card("Mark of Asylum") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Prevent all noncombat damage that would be dealt to creatures you control."

    replacementEffect(
        PreventDamage(
            amount = null,
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.Object(GameObjectFilter.Creature.youControl()),
                damageType = DamageType.NonCombat,
            ),
        ),
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "10"
        artist = "Sal Villagran"
        flavorText = "A paragon of honor, Galo Aher fell to a blast of fire. The Order of the White Orchid " +
            "was so saddened that they forged a new sigil in his likeness."
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d9801e68-9a03-491f-be23-f0b830c4a0c5.jpg?1783942492"
    }
}
