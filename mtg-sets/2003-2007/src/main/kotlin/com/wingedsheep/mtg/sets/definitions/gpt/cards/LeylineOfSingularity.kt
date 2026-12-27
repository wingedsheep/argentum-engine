package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mayBeginGameOnBattlefield
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantSupertype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val LeylineOfSingularity = card("Leyline of Singularity") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "If this card is in your opening hand, you may begin the game with it on the battlefield.\n" +
        "All nonland permanents are legendary."

    mayBeginGameOnBattlefield()

    staticAbility {
        ability = GrantSupertype("LEGENDARY", GroupFilter(GameObjectFilter.NonlandPermanent))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Zoltan Boros & Gabor Szikszai"
        flavorText = "Where renown and solitude converge."
        imageUri = "https://cards.scryfall.io/normal/front/d/4/d40d7e5c-3b6d-4e42-b495-b3cd7ae0d808.jpg"
        ruling("2006-02-01", "Adding a supertype doesn't overwrite other supertypes. Each nonland permanent will be legendary in addition to its other supertypes.")
        ruling("2013-07-01", "If the game starts with more than one Leyline of Singularity under a single player's control, all but one of them will be put into their owners' graveyards right after the upkeep of the first turn starts. If the game started with multiple copies of any other Leylines under a single player's control, that player will also put all but one of them into their graveyard at that time.")
        ruling("2013-07-01", "The \"legend rule\" says that if a player controls two or more legendary permanents with the same name, that player chooses one of them and the rest are put into their owners' graveyards. Notably, if you control Leyline of Singularity and two or more creature tokens with the same name, only one of the tokens will be allowed to remain on the battlefield.")
        ruling("2021-03-19", "A player's \"opening hand\" is the hand of cards the player has after all players have taken mulligans. If players have any cards in hand that allow actions to be taken with them from a player's opening hand, the starting player takes all such actions first in any order, followed by each other player in turn order. Then the first turn begins.")
    }
}
