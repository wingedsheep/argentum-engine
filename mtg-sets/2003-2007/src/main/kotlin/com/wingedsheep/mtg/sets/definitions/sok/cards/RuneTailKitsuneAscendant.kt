package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

private val RuneTailKitsuneAscendantUpright = card("Rune-Tail, Kitsune Ascendant") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Fox Monk"
    power = 2
    toughness = 2
    oracleText = "When you have 30 or more life, flip Rune-Tail."

    stateTriggeredAbility {
        condition = Conditions.LifeAtLeast(30)
        effect = Effects.Flip()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42ba0e13-d20f-47f9-9c86-2b0b13c39ada.jpg?1783944168"
        ruling("2005-06-01", "Each Ascendant is legendary in both its unflipped and flipped forms. This means that effects that look for legendary creature cards, such as Time of Need and Captain Sisay, can find an Ascendant.")
    }
}

private val RuneTailsEssence = card("Rune-Tail's Essence") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Enchantment"
    power = 2
    toughness = 2
    oracleText = "Prevent all damage that would be dealt to creatures you control."

    replacementEffect(
        PreventDamage(appliesTo = EventPattern.DamageEvent(recipient = Recipient.CreatureYouControl))
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "27"
        artist = "Randy Gallegos"
        imageUri = "https://cards.scryfall.io/normal/front/4/2/42ba0e13-d20f-47f9-9c86-2b0b13c39ada.jpg?1783944168"
        ruling("2005-06-01", "Each Ascendant is legendary in both its unflipped and flipped forms. This means that effects that look for legendary creature cards, such as Time of Need and Captain Sisay, can find an Ascendant.")
    }
}

val RuneTailKitsuneAscendant: CardDefinition = CardDefinition.flipCard(
    unflipped = RuneTailKitsuneAscendantUpright,
    flipped = RuneTailsEssence
)
