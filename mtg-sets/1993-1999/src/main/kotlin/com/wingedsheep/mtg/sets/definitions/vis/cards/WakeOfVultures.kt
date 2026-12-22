package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WakeOfVultures = card("Wake of Vultures") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Bird"
    power = 3
    toughness = 1
    oracleText = "Flying\n" +
        "{1}{B}, Sacrifice a creature: Regenerate this creature."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{B}"), Costs.Sacrifice(GameObjectFilter.Creature))
        effect = Effects.Regenerate(EffectTarget.Self)
        description = "{1}{B}, Sacrifice a creature: Regenerate this creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "74"
        artist = "Jeff Miracola"
        flavorText = "\"So the vulture said to the griffin, 'You gonna eat that?'\"\n—Azeworai, \"The Ugly Bird\""
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52420b80-7f34-4426-ac97-a6e15167c7a9.jpg?1783946990"
        ruling("2016-06-08", "You can sacrifice Wake of Vultures to activate its own ability. The ability will have no effect as it resolves.")
    }
}
