package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val HeroesForHire = card("Heroes for Hire") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, create three Treasure tokens. (They're artifacts with \"{T}, " +
        "Sacrifice this token: Add one mana of any color.\")\n" +
        "Sacrifice a Treasure: Exile the top card of your library. You may play it this turn."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateTreasure(3)
    }

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Artifact.withSubtype("Treasure"))
        effect = Patterns.Exile.impulse(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "688"
        artist = "Irvin Rodriguez"
        imageUri = "https://cards.scryfall.io/normal/front/3/7/37759556-ea31-47b4-8457-a83d17a51e28.jpg?1783903050"
    }
}
