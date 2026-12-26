package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Twigwalker = card("Twigwalker") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Insect"
    power = 2
    toughness = 2
    oracleText = "{1}{G}, Sacrifice this creature: Two target creatures each get +2/+2 until end of turn."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{G}"), Costs.SacrificeSelf)
        val creatures = targets(TargetFilter.Creature, 2)
        effect = Effects.ForEachTargetOf(creatures, Effects.ModifyStats(2, 2, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "279"
        artist = "Carl Critchlow"
        flavorText = "\"Break one in half and you'll get a decent—if gooey—pair of weapons.\"\n—Centaur warrior"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90b8ba27-c3bb-48cf-b831-518f5d255c2e.jpg?1783945209"
    }
}
