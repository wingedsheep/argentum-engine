package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val LyzoldaTheBloodWitch = card("Lyzolda, the Blood Witch") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Human Cleric"
    power = 3
    toughness = 1
    oracleText = "{2}, Sacrifice a creature: Lyzolda deals 2 damage to any target if the sacrificed creature " +
        "was red. Draw a card if the sacrificed creature was black."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Sacrifice(GameObjectFilter.Creature))
        val victim = target(Targets.Any)
        effect = Effects.If(
            Conditions.SacrificedPermanentMatches(GameObjectFilter.Any.withColor(Color.RED)),
            Effects.DealDamage(2, victim)
        ) then Effects.If(
            Conditions.SacrificedPermanentMatches(GameObjectFilter.Any.withColor(Color.BLACK)),
            Effects.DrawCards(1)
        )
        description = "{2}, Sacrifice a creature: Lyzolda deals 2 damage to any target if the sacrificed " +
            "creature was red. " +
            "Draw a card if the sacrificed creature was black."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "117"
        artist = "Jim Nelson"
        flavorText = "Sacrificial rites take place before an audience of cheering cultists, each begging to be " +
            "the next on stage."
        imageUri = "https://cards.scryfall.io/normal/front/1/8/18df285f-4cb9-4998-bd26-eefbe28f80c7.jpg?1783943400"
        ruling(
            "2006-05-01",
            "You can sacrifice any creature you control to pay for this ability. If the creature was neither " +
                "red nor black, the ability has no effect."
        )
        ruling(
            "2006-05-01",
            "You must choose a target for the ability, even if the creature you sacrifice isn't red. If the " +
                "target becomes illegal before the ability resolves, the ability won't resolve; you won't draw " +
                "a card, even if the creature you sacrificed was black."
        )
    }
}
