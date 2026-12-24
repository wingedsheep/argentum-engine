package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val HeatStroke = card("Heat Stroke") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "At end of combat, destroy each creature that blocked or was blocked this turn."

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END_COMBAT)
        effect = Effects.DestroyAll(GameObjectFilter.Creature.blockedThisTurn() or GameObjectFilter.Creature.wasBlockedThisTurn())
        description = "At end of combat, destroy each creature that blocked or was blocked this turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Andrew Robinson"
        flavorText = "\"Stroke of heat or stroke of blade. Choose your fate, traitor.\"\n—Maraxus of Keld, to Starke"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1baf2a6c-57ec-4b38-8b08-4b3f800dbe99.jpg?1783946725"
        ruling("2007-05-01", "This doesn’t trigger until the end of combat.")
    }
}
