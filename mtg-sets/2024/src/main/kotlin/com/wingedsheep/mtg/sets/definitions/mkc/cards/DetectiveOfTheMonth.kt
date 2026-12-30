package com.wingedsheep.mtg.sets.definitions.mkc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val DetectiveOfTheMonth = card("Detective of the Month") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Detective"
    power = 2
    toughness = 3
    oracleText = "Ascend (If you control ten or more permanents, you get the city's blessing for the rest of the " +
        "game.)\n" +
        "As long as you have the city's blessing, Detectives you control can't be blocked.\n" +
        "Whenever you draw your second card each turn, create a 2/2 white and blue Detective creature token."

    keywords(Keyword.ASCEND)

    staticAbility {
        ability = CantBeBlocked(GroupFilter(GameObjectFilter.Permanent.withSubtype("Detective").youControl()))
        condition = Conditions.YouHaveCitysBlessing
    }

    triggeredAbility {
        trigger = Triggers.you.drawsNth(2)
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 1,
            creatureTypes = setOf("Detective"),
            colors = setOf(Color.WHITE, Color.BLUE),
            imageUri = "https://cards.scryfall.io/normal/front/3/0/30a109aa-99d4-4cfe-a9b1-1b40db5b7885.jpg?1783912606"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Stella Spente"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e63e381d-142c-4622-ad78-8cacd5778355.jpg?1783913048"
        ruling("2024-02-02", "Gaining the city’s blessing after a Detective you control has become blocked won’t cause that Detective to become unblocked.")
        ruling("2024-02-02", "If you cast a spell with ascend, you don't get the city’s blessing until it resolves. Players may respond to that spell by trying to change whether you get the city’s blessing.")
        ruling("2024-02-02", "Ascend on a permanent isn’t a triggered ability and doesn’t use the stack. Players can respond to a spell that will give you your tenth permanent, but they can’t respond to you getting the city’s blessing once you control that tenth permanent. This means that if your tenth permanent is a land you play, players can’t respond before you get the city’s blessing.")
        ruling("2024-02-02", "A permanent is any object on the battlefield, including tokens and lands. Spells and emblems aren’t permanents.")
        ruling("2024-02-02", "Once you have the city’s blessing, you have it for the rest of the game, even if you lose control of some or all your permanents. The city’s blessing isn’t a permanent itself and can’t be removed by any effect.")
        ruling("2024-02-02", "If your tenth permanent enters the battlefield and then a permanent leaves the battlefield immediately afterwards (most likely due to the “legend rule” or due to being a creature with 0 toughness), you get the city’s blessing before it leaves the battlefield.")
        ruling("2024-02-02", "If you control ten permanents but don’t control a permanent or resolving spell with ascend, you don’t get the city’s blessing. For example, if you control ten permanents, lose control of two, then cast Detective of the Month, you won’t have the city’s blessing.")
    }
}
