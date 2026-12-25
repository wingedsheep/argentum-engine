package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val OriginOfBlackWidow = card("Origin of Black Widow") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Saga"
    oracleText = "(As this Saga enters and after your draw step, add a lore counter. Sacrifice after III.)\n" +
        "I — Each opponent sacrifices a creature of their choice.\n" +
        "II — Creatures you control gain deathtouch until end of turn.\n" +
        "III — Each opponent loses 1 life for each creature card in their graveyard."

    sagaChapter(1) {
        effect = Effects.Sacrifice(GameObjectFilter.Creature, 1, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    sagaChapter(2) {
        effect = Patterns.Group.grantKeywordToAll(Keyword.DEATHTOUCH, GroupFilter.AllCreaturesYouControl)
    }

    sagaChapter(3) {
        effect = Effects.ForEachPlayer(Player.EachOpponent,
            Effects.LoseLife(DynamicAmounts.creatureCardsInYourGraveyard(), EffectTarget.Controller)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "664"
        artist = "Serena Malyon"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78e4cbed-41e0-46f8-89e4-88f24f026070.jpg?1784182910"
    }
}
