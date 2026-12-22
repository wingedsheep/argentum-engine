package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ZombieMob = card("Zombie Mob") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 2
    toughness = 0
    oracleText = "This creature enters with a +1/+1 counter on it for each creature card in your graveyard.\n" +
        "When this creature enters, exile all creature cards from your graveyard."

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.creatureCardsInYourGraveyard()))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            exile(gather(Zone.GRAVEYARD, filter = GameObjectFilter.Creature))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "153"
        artist = "Terese Nielsen"
        imageUri = "https://cards.scryfall.io/normal/front/a/b/ab85551f-c9cc-409c-9fb5-a45de695e521.jpg?1783947085"
    }
}
