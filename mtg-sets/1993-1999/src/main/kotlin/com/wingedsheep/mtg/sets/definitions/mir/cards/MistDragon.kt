package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MistDragon = card("Mist Dragon") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 4
    oracleText = "{0}: This creature gains flying. (This effect lasts indefinitely.)\n" +
        "{0}: This creature loses flying. (This effect lasts indefinitely.)\n" +
        "{3}{U}{U}: This creature phases out. (While it's phased out, it's treated as though it doesn't " +
        "exist. It phases in before you untap during your next untap step.)"

    activatedAbility {
        cost = Costs.Mana("{0}")
        effect = Effects.GrantKeyword(Keyword.FLYING, EffectTarget.Self, Duration.Permanent)
    }

    activatedAbility {
        cost = Costs.Mana("{0}")
        effect = Effects.RemoveKeyword(Keyword.FLYING, EffectTarget.Self, Duration.Permanent)
    }

    activatedAbility {
        cost = Costs.Mana("{3}{U}{U}")
        effect = Effects.PhaseOut()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Al Davidson"
        flavorText = "\"Across the plains, farmers who braved the mists began to vanish. Most blamed the goblins; none guessed the truth.\"\n—Hakim, Loreweaver"
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b9b4be4-74c8-4fe5-a5e4-de57c11e8ec1.jpg?1783947105"
    }
}
