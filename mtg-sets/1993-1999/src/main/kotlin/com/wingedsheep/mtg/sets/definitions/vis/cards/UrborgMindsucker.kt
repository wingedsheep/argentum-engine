package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val UrborgMindsucker = card("Urborg Mindsucker") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 2
    toughness = 2
    oracleText = "{B}, Sacrifice this creature: Target opponent discards a card at random. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.SacrificeSelf)
        timing = TimingRule.SorcerySpeed
        val opponent = target(Targets.Opponent)
        effect = Patterns.Hand.discardRandom(1, opponent)
        description = "{B}, Sacrifice this creature: Target opponent discards a card at random. Activate only as a sorcery."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "71"
        artist = "DiTerlizzi"
        flavorText = "\"My pet will pick the ripe fruit from your tortured brain as if it were hanging from a vine.\"\n—Kaervek"
        imageUri = "https://cards.scryfall.io/normal/front/7/8/78405864-fc83-47ab-9238-8e0464a700ec.jpg?1783946991"
        ruling("2013-04-15", "If you cast this as normal during your main phase, it will enter the battlefield and you’ll receive priority. If no abilities trigger because of this, you can activate its ability immediately, before any other player has a chance to remove it from the battlefield.")
    }
}
