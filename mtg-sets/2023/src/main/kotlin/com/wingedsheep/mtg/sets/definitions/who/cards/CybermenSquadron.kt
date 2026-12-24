package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CybermenSquadron = card("Cybermen Squadron") {
    manaCost = "{7}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Cyberman"
    power = 5
    toughness = 5
    oracleText = "Nonlegendary artifact creatures you control have myriad. (Whenever a creature with myriad " +
        "attacks, for each opponent other than defending player, you may create a token copy that's tapped " +
        "and attacking that player or a planeswalker they control. Exile the tokens at end of combat.)"

    staticAbility {
        ability = GrantKeyword(Keyword.MYRIAD, GroupFilter(GameObjectFilter.ArtifactCreature.youControl().nonlegendary()))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "176"
        artist = "Craig J Spearing"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7ce660ef-0c6f-413d-8ddd-b755a19ab731.jpg?1783914615"
        ruling("2023-10-13", "Multiple instances of myriad trigger separately.")
        ruling("2023-10-13", "Although the tokens enter the battlefield attacking, they were never declared as attackers. Abilities that trigger whenever a creature attacks won't trigger, including the myriad ability of the tokens. If there any costs to have a creature attack, those costs won't apply to the tokens.")
        ruling("2023-10-13", "The token creatures all enter the battlefield at the same time.")
        ruling("2023-10-13", "The term \"defending player\" in the myriad rules (or any other ability of an attacking creature) refers to the player the creature with myriad was attacking at the time it became an attacking creature this combat, or the controller of the planeswalker or the protector of the battle the creature was attacking at the time it became an attacking creature this combat.")
        ruling("2023-10-13", "If myriad creates more than one token for any given player (due to an effect such as the one Doubling Season creates), you may choose separately for each token whether it's attacking the player or a planeswalker they control.")
        ruling("2023-10-13", "If the defending player is your only opponent, no tokens are put onto the battlefield.")
        ruling("2023-10-13", "Cybermen Squadron will itself have myriad as long as it remains a nonlegendary artifact creature.")
        ruling("2023-10-13", "Any enters-the-battlefield abilities of the copied creature will trigger when the token enters the battlefield. Any \"as [this permanent] enters the battlefield\" or \"[this permanent] enters the battlefield with\" abilities of the copied creature will also work.")
        ruling("2023-10-13", "You choose whether each token is attacking the player or a planeswalker they control as the token is created.")
        ruling("2023-10-13", "Each token copies exactly what was printed on the original creature and nothing else. It doesn't copy whether that creature is tapped or untapped, whether it has any counters on it or Auras and Equipment attached to it, or any non-copy effects that have changed its power, toughness, types, color, and so on.")
    }
}
