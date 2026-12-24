package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeepLife
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.Recipient

val InnerSanctum = card("Inner Sanctum") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Cumulative upkeep—Pay 2 life. (At the beginning of your upkeep, put an age counter on this " +
        "permanent, then sacrifice it unless you pay its upkeep cost for each age counter on it.)\n" +
        "Prevent all damage that would be dealt to creatures you control."

    cumulativeUpkeepLife(life = 2)

    replacementEffect(
        PreventDamage(appliesTo = EventPattern.DamageEvent(recipient = Recipient.CreatureYouControl))
    )

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "18"
        artist = "D. Alexander Gregory"
        flavorText = "\"Save me from Maraxus,\" Starke pleaded, \"or condemn me to his wrath. Either way, do not ignore me!\""
        imageUri = "https://cards.scryfall.io/normal/front/2/2/2298faae-370e-4b87-bf32-d20c2282a928.jpg?1783946747"
    }
}
