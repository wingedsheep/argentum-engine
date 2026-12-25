package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

val Metalworker = card("Metalworker") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Construct"
    power = 1
    toughness = 2
    oracleText = "{T}: Reveal any number of artifact cards in your hand. Add {C}{C} for each card revealed this way."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val cards = gather(Zone.HAND, Player.You, GameObjectFilter.Artifact)
            val revealed = chooseAnyNumber(
                from = cards, prompt = "Reveal any number of artifact cards from your hand"
            )
            reveal(revealed)
            run(Effects.AddColorlessMana(revealed.count * 2))
        }
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Don Hazeltine"
        flavorText = "\"At this rate I fully expect to be replaced by a clockwork golem by year's end.\"\n—Barrin"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/2050d414-71c7-4c42-a1ff-4c04068ba7f2.jpg?1783946056"
        ruling("2004-10-04", "This is a mana ability. It does not go on the stack and can’t be responded to.")
        ruling("2004-10-04", "You can reveal zero cards to gain zero mana.")
    }
}
