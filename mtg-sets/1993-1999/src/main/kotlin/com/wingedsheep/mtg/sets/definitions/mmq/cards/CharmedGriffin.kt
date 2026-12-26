package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.references.Player

val CharmedGriffin = card("Charmed Griffin") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Griffin"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature enters, each other player may put an artifact or enchantment card onto the " +
        "battlefield from their hand."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val chosen = collectFrom(Player.EachOtherPlayer) {
                val eligible = gather(Zone.HAND, Player.You, GameObjectFilter.ArtifactOrEnchantment)
                chooseUpTo(1, eligible, prompt = "You may put an artifact or enchantment card onto the battlefield")
            }
            move(chosen, CardDestination.ToZone(Zone.BATTLEFIELD), underOwnersControl = true)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "7"
        artist = "Ray Lago"
        flavorText = "Are you sure you can afford such a luxury?"
        imageUri = "https://cards.scryfall.io/normal/front/6/6/66d36960-3c78-4032-9325-8002b2a48503.jpg?1783945983"
    }
}
