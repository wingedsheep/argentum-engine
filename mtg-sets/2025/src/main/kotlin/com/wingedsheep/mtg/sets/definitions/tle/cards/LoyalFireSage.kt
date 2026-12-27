package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.firebending
import com.wingedsheep.sdk.model.Rarity

val LoyalFireSage = card("Loyal Fire Sage") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Cleric Ally"
    power = 3
    toughness = 3
    oracleText = "Firebending 1 (Whenever this creature attacks, add {R}. This mana lasts until end of combat.)\n" +
        "{5}: Create a 1/1 white Ally creature token."

    firebending(1)

    activatedAbility {
        cost = Costs.Mana("{5}")
        effect = Effects.CreateToken(1, 1, setOf(Color.WHITE), setOf("Ally"), count = 1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "242"
        artist = "Norikatsu Miyoshi"
        flavorText = "\"You wish to speak to Avatar Roku. I can take you to him.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/1/1126b572-1cac-44aa-8fec-e2c72a9fea47.jpg?1783904776"
        ruling("2025-10-02", "Firebending abilities aren't mana abilities. They use the stack and can be responded to.")
        ruling("2025-10-02", "Any other mana you add during combat will still be lost as normal when moving between steps of combat.")
        ruling("2025-10-02", "\"Firebending N\" is a keyword that represents the ability \"Whenever this creature attacks, add N {R}. Until end of combat, you don't lose this mana as steps end.\"")
        ruling("2025-10-02", "Multiple instances of firebending on the same creature trigger separately, each granting you the appropriate amount of mana.")
        ruling("2025-10-02", "Mana from firebending abilities isn't lost until you leave combat and go to your second main phase. It can be used at any time during combat, even after combat damage has been dealt.")
    }
}
