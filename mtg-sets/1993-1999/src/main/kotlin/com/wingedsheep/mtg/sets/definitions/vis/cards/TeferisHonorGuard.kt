package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val TeferisHonorGuard = card("Teferi's Honor Guard") {
    manaCost = "{2}{W}"
    colorIdentity = "WU"
    typeLine = "Creature — Human Knight"
    power = 2
    toughness = 2
    oracleText = "Flanking (Whenever a creature without flanking blocks this creature, the blocking creature gets " +
        "-1/-1 until end of turn.)\n" +
        "{U}{U}: This creature phases out. (While it's phased out, it's treated as though it doesn't " +
        "exist. It phases in before you untap during your next untap step.)"

    keywords(Keyword.FLANKING)

    activatedAbility {
        cost = Costs.Mana("{U}{U}")
        effect = Effects.PhaseOut()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "22"
        artist = "Cecil Fernando"
        flavorText = "\"They may seem ceremonial, but their swords are still sharp.\"\n—Kipkemboi, Kukemssa pirate"
        imageUri = "https://cards.scryfall.io/normal/front/4/1/4177d5bf-db48-4bbf-bbd4-ee6313031920.jpg?1783947003"
    }
}
