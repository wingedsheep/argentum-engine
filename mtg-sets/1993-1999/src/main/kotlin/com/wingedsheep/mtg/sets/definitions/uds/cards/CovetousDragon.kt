package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CovetousDragon = card("Covetous Dragon") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon"
    power = 6
    toughness = 5
    oracleText = "Flying\n" +
        "When you control no artifacts, sacrifice this creature."

    keywords(Keyword.FLYING)

    stateTriggeredAbility {
        condition = Conditions.YouControl(GameObjectFilter.Artifact, negate = true)
        effect = Effects.SacrificeTarget(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80"
        artist = "rk post"
        flavorText = "Gatha survived as long as he did by giving all Keld's predators exactly what they wanted."
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5f37e36-c004-4b89-a668-5cd984c59019.jpg?1783946068"
        ruling("2004-10-04", "The ability will trigger if you don’t control an artifact, even for a brief moment during the resolution of another spell or ability.")
        ruling("2004-10-04", "The ability only checks if you control no artifacts at the time it triggers. It does not check again on resolution. So gaining control of an artifact before then will not save the Dragon.")
    }
}
