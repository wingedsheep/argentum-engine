package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TimingRule

val MotherBear = card("Mother Bear") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Bear"
    power = 2
    toughness = 2
    oracleText = "{3}{G}{G}, Exile this card from your graveyard: Create two 2/2 green Bear creature tokens. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{G}{G}"), Costs.ExileSelf)
        activateFromZone = Zone.GRAVEYARD
        timing = TimingRule.SorcerySpeed
        effect = Effects.CreateToken(
            power = 2, toughness = 2, count = 2,
            colors = setOf(Color.GREEN), creatureTypes = setOf("Bear")
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "171"
        artist = "Winona Nelson"
        flavorText = "Even without her, the cubs will always know their mother's love."
        imageUri = "https://cards.scryfall.io/normal/front/e/f/efae4d84-8134-461a-a352-a5bdff7259a7.jpg?1783933094"
    }
}
