package com.wingedsheep.mtg.sets.definitions.bbd.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val StadiumVendors = card("Stadium Vendors") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, choose a player. That player adds two mana of any one color they choose."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Pipeline {
            val recipient = selectTarget(Targets.Player, nonTargeting = true)
            forEachPlayer(recipient.asPlayers) { run(Effects.AddAnyColorMana(2)) }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "63"
        artist = "Sidharth Chaturvedi"
        flavorText = "\"Potions! Mana potions, health potions, energy potions—get your potions here!\""
        imageUri = "https://cards.scryfall.io/normal/front/2/d/2d25baa1-4794-4bed-bf0c-7d99f39f9656.jpg?1783934856"
    }
}
