package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.RemoveCardType

val TheWarringTriad = card("The Warring Triad") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Legendary Artifact Creature — God"
    power = 5
    toughness = 5
    oracleText = "Flying, trample, haste\n" +
        "As long as there are fewer than eight cards in your graveyard, The Warring Triad isn't a creature.\n" +
        "{T}, Mill a card: Target player adds one mana of any color. (Activate only as an instant.)"

    keywords(Keyword.FLYING, Keyword.TRAMPLE, Keyword.HASTE)

    staticAbility {
        ability = RemoveCardType("CREATURE")
        condition = Conditions.Not(Conditions.CardsInGraveyardAtLeast(8))
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.MillCard)
        val t = target(Targets.Player)
        effect = Effects.AddManaOfChoice(recipient = t, colorChosenByRecipient = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "99"
        artist = "Norikatsu Miyoshi"
        imageUri = "https://cards.scryfall.io/normal/front/9/9/99fd1cd5-4740-4a0f-b773-3d3b66861d77.jpg?1783906340"
        ruling("2025-06-06", "As The Warring Triad enters the battlefield, the number of cards in your graveyard will determine whether any replacement effects that affect creatures entering the battlefield apply to The Warring Triad.")
        ruling("2025-06-06", "If The Warring Triad is attacking or blocking and it stops being a creature, it will be removed from combat. It won't rejoin combat if it resumes being a creature later during that combat.")
        ruling("2025-06-06", "Counters put on The Warring Triad remain on it while it's not a creature, even if they have no effect.")
        ruling("2025-06-06", "The Warring Triad's last ability isn't a mana ability. It uses the stack and can be responded to.")
        ruling("2025-06-06", "The Warring Triad's abilities function while it's on the battlefield, regardless of whether it's a creature.")
        ruling("2025-06-06", "The type-changing ability that can make The Warring Triad not be a creature functions only on the battlefield. It's always a creature card in other zones, regardless of how many cards are in your graveyard. It's always a creature spell while it's on the stack.")
        ruling("2025-06-06", "If The Warring Triad stops being a creature, it loses the type creature and the creature type God. It continues to be a legendary artifact.")
        ruling("2025-06-06", "If an effect causes The Warring Triad to lose all abilities, its ability that causes it to stop being a creature still applies if appropriate.")
        ruling("2025-06-06", "When The Warring Triad enters the battlefield, the number of cards in your graveyard will determine if a creature entered the battlefield or not for abilities that trigger whenever a creature enters the battlefield.")
    }
}
