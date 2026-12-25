package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val KaslaTheBrokenHalo = card("Kasla, the Broken Halo") {
    manaCost = "{3}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Angel Ally"
    power = 5
    toughness = 4
    oracleText = "Convoke (Your creatures can help cast this spell. Each creature you tap while casting this spell " +
        "pays for {1} or one mana of that creature's color.)\n" +
        "Flying, vigilance, haste\n" +
        "Whenever you cast another spell that has convoke, scry 2, then draw a card."

    keywords(Keyword.CONVOKE, Keyword.FLYING, Keyword.VIGILANCE, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withKeyword(Keyword.CONVOKE))
        effect = Effects.Scry(2) then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Martina Fačková"
        imageUri = "https://cards.scryfall.io/normal/front/a/2/a209bda2-f0bf-4417-94f9-b73eff0b4217.jpg?1783917296"
        ruling("2023-04-14", "Kasla's last ability will trigger whether you tapped any creatures to pay for the spell or not, as long as it has convoke.")
        ruling("2024-01-12", "If a creature you control has a mana ability with {T} in the cost, activating that ability while casting a spell with convoke will result in the creature being tapped before you pay the spell's costs. You won't be able to tap it again for convoke. Similarly, if you sacrifice a creature to activate a mana ability while casting a spell with convoke, that creature won't be on the battlefield when you pay the spell's costs, so you won't be able to tap it for convoke.")
        ruling("2024-01-12", "Because convoke isn't an alternative cost, it can be used in conjunction with alternative costs.")
        ruling("2024-01-12", "Tapping an untapped creature that's attacking or blocking to convoke a spell won't cause that creature to stop attacking or blocking.")
        ruling("2024-01-12", "Tapping a multicolored creature using convoke will pay for {1} or one mana of your choice of any of that creature's colors.")
        ruling("2024-01-12", "When calculating a spell's total cost, include any alternative costs, additional costs, or anything else that increases or reduces the cost to cast the spell. Convoke applies after the total cost is calculated. Convoke doesn't change a spell's mana cost or mana value.")
        ruling("2024-01-12", "You can tap any untapped creature you control to convoke a spell, even one you haven't controlled continuously since the beginning of your most recent turn.")
    }
}
