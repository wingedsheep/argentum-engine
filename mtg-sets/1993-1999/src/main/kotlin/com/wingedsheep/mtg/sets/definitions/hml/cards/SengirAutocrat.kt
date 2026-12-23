package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SengirAutocrat = card("Sengir Autocrat") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, create three 0/1 black Serf creature tokens.\n" +
        "When this creature leaves the battlefield, exile all Serf tokens."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            count = 3, power = 0, toughness = 1,
            colors = setOf(Color.BLACK),
            creatureTypes = setOf("Serf")
        )
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.Pipeline {
            exile(gather(GameObjectFilter.Permanent.token().withSubtype("Serf")))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "David A. Cherry"
        flavorText = "\"A thankless job, and a death sentence besides.\"\n—Eron the Relentless"
        imageUri = "https://cards.scryfall.io/normal/front/0/d/0d16e024-7865-43d0-8cd8-8933ef741d05.jpg?1794569432"
        ruling("2016-06-08", "Sengir Autocrat’s last ability exiles all Serf tokens, not just the Serf tokens its first ability created.")
        ruling("2016-06-08", "If Sengir Autocrat leaves the battlefield while its first ability is on the stack, its second ability triggers and exiles any Serf tokens that happen to be on the battlefield, and then its first ability resolves and gives you three Serf tokens.")
    }
}
