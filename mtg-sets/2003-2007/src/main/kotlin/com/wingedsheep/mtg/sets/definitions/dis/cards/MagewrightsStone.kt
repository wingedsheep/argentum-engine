package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.TapSymbolInCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val MagewrightsStone = card("Magewright's Stone") {
    manaCost = "{2}"
    typeLine = "Artifact"
    oracleText = "{1}, {T}: Untap target creature that has an activated ability with {T} in its cost."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}"), Costs.Tap)
        val creature = target(TargetFilter.Creature.withActivatedAbilities(tapInCost = TapSymbolInCost.WITH))
        effect = Effects.Untap(creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "162"
        artist = "Carl Critchlow"
        flavorText = "The stones hark back to an age before civilization, when the living earth blessed all who trod its untamed wilds."
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d27e8442-91ce-4106-bfc6-a1f6e0e34c2d.jpg?1783943382"
    }
}
