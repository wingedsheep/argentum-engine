package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BellowingMauler = card("Bellowing Mauler") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Ogre Warrior"
    power = 4
    toughness = 6
    oracleText = "At the beginning of your end step, each player loses 4 life unless they sacrifice a nontoken " +
        "creature of their choice."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.PayOrSuffer(
                cost = Costs.pay.Sacrifice(GameObjectFilter.Creature.nontoken()),
                suffer = Effects.LoseLife(4, EffectTarget.Controller)
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "33"
        artist = "Daarken"
        flavorText = "He's pretty sure he can't get charged with murder if he calls it \"organic demolition.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d885b5af-f77f-481c-be6c-bfc1980638c4.jpg?1783923367"
    }
}
