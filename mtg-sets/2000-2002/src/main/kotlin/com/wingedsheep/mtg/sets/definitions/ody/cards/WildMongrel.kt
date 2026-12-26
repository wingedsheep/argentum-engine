package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WildMongrel = card("Wild Mongrel") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Dog"
    power = 2
    toughness = 2
    oracleText = "Discard a card: This creature gets +1/+1 and becomes the color of your choice until end of turn."

    activatedAbility {
        cost = Costs.Discard()
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self) then
            Effects.ChooseColorThen(Effects.ChangeColorToChosen(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "283"
        artist = "Anthony S. Waters"
        flavorText = "It teaches *you* to play dead."
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5bb8dd5c-a79a-4afc-80b2-64645bb17a34.jpg?1783945208"
    }
}
