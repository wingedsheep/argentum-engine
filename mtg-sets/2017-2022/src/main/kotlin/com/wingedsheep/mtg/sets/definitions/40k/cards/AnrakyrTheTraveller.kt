package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player

val AnrakyrTheTraveller = card("Anrakyr the Traveller") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Artifact Creature — Necron"
    power = 4
    toughness = 4
    oracleText = "Lord of the Pyrrhian Legions — Whenever Anrakyr the Traveller attacks, you may cast an artifact " +
        "spell from your hand or graveyard by paying life equal to its mana value rather than paying its " +
        "mana cost."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val artifacts = gather(CardSource.FromMultipleZones(
                listOf(Zone.HAND, Zone.GRAVEYARD), Player.You, GameObjectFilter.Artifact
            ))
            val spell = chooseSpell(
                from = artifacts, prompt = "Cast an artifact by paying life equal to its mana value?",
                selectedLabel = "Cast by paying life"
            )
            run(Effects.CastFromCollectionByPaying(spell, Costs.additional.PayLifeEqualToManaValueOfSpell))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "28★"
        artist = "L J Koh"
        flavorText = "\"Though it may take an eternity, I will see the myriad dynasties united once more.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3bf144d8-fc0e-4e21-87b9-4d32b545bead.jpg?1783920931"
        ruling("2022-10-07", "You may only cast a spell this way by paying the appropriate amount of life. You may not pay its normal cost and may not pay any other alternative costs. You may still pay for additional costs, such as kicker costs. If the spell has mandatory additional costs, you must pay those.")
        ruling("2022-10-07", "If you cast a spell with {X} in its mana cost this way, the only legal choice for X is 0.")
    }
}
