package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Flamewright = card("Flamewright") {
    manaCost = "{R}{W}"
    colorIdentity = "RW"
    typeLine = "Creature — Human Artificer"
    power = 1
    toughness = 1
    oracleText = "{1}, {T}: Create a 1/1 colorless Construct artifact creature token with defender.\n" +
        "{T}, Sacrifice a creature with defender: This creature deals 1 damage to any target."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 1, toughness = 1,
            colors = emptySet(), creatureTypes = setOf("Construct"),
            keywords = setOf(Keyword.DEFENDER), artifactToken = true
        )
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Tap, Costs.Sacrifice(GameObjectFilter.Creature.withKeyword(Keyword.DEFENDER)))
        effect = Effects.DealDamage(1, target(Targets.Any))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "46"
        artist = "Mathias Kollros"
        flavorText = "Those who can't conspire, create."
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc0f2b5a-f9fd-4f58-bc98-201b4c0e8252.jpg?1783939372"
    }
}
