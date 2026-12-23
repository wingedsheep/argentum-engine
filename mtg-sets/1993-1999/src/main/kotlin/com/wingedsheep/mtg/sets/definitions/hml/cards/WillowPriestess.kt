package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val WillowPriestess = card("Willow Priestess") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Faerie Druid"
    power = 2
    toughness = 2
    oracleText = "{T}: You may put a Faerie permanent card from your hand onto the battlefield.\n" +
        "{2}{G}: Target green creature gains protection from black until end of turn."

    activatedAbility {
        cost = Costs.Tap
        effect = Patterns.Hand.putFromHand(
            filter = GameObjectFilter.Permanent.withSubtype("Faerie"),
            count = 1,
            prompt = "Put a Faerie permanent card onto the battlefield?"
        )
    }

    activatedAbility {
        cost = Costs.Mana("{2}{G}")
        val creature = target(TargetFilter(GameObjectFilter.Creature.withColor(Color.GREEN)))
        effect = Effects.GrantProtectionFromColor(Color.BLACK, creature)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "100"
        artist = "Susan Van Camp"
        flavorText = "\"Those of faith are those of strength.\"\n—Autumn Willow"
        imageUri = "https://cards.scryfall.io/normal/front/c/6/c636a608-26d7-4154-8052-a093b11362b1.jpg?1783947276"
        ruling("2007-05-01", "Putting the card onto the battlefield is optional. When the ability resolves, you can choose not to.")
    }
}
