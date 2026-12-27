package com.wingedsheep.mtg.sets.definitions.clu.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val SumalaRumblers = card("Sumala Rumblers") {
    manaCost = "{2}{G/W}{G/W}"
    colorIdentity = "GW"
    typeLine = "Creature — Wurm"
    toughness = 4
    oracleText = "Sumala Rumblers's power is equal to the number of creatures you control.\n" +
        "Myriad (Whenever this creature attacks, for each opponent other than defending player, you may create a token copy that's tapped and attacking that player or a planeswalker they control. Exile the tokens at end of combat.)"

    keywords(Keyword.MYRIAD)

    dynamicPower(DynamicAmounts.creaturesYouControl())

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "45"
        artist = "Leon Tukker"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/314e1434-61a8-4587-812e-720a92493fb3.jpg?1783912570"
        ruling("2024-02-02", "Although the tokens enter the battlefield attacking, they were never declared as attackers. Abilities that trigger whenever a creature attacks won't trigger, including the myriad ability of the tokens. If there are any costs to have a creature attack, those costs won't apply to the tokens.")
        ruling("2024-02-02", "If myriad creates more than one token for any given player (due to an effect such as the one Doubling Season creates), you may choose separately for each token whether it's attacking the player or a planeswalker they control.")
        ruling("2024-02-02", "The ability that defines Sumala Rumblers's power works in all zones, not just the battlefield.")
        ruling("2024-02-02", "Each token copies exactly what was printed on the original creature and nothing else. It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
        ruling("2024-02-02", "The token creatures all enter the battlefield at the same time.")
        ruling("2024-02-02", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"as [this permanent] enters the battlefield\" or \"[this permanent] enters the battlefield with\" abilities of the copied creature will also work.")
        ruling("2024-02-02", "The term \"defending player\" in the myriad rules (or any other ability of an attacking creature) refers to the player the creature with myriad was attacking at the time it became an attacking creature this combat, the controller of the planeswalker the creature was attacking at the time it became an attacking creature this combat, or the protector of the battle this creature was attacking at the time it became an attacking creature this combat.")
        ruling("2024-02-02", "If the defending player is your only opponent, no tokens are put onto the battlefield.")
        ruling("2024-02-02", "You choose whether each token is attacking the player or a planeswalker they control as the token is created.")
    }
}
