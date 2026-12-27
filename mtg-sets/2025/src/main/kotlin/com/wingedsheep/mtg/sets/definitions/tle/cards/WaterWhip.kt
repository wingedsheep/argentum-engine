package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WaterWhip = card("Water Whip") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery — Lesson"
    oracleText = "As an additional cost to cast this spell, waterbend {5}. (While paying a waterbend cost, you can " +
        "tap your artifacts and creatures to help. Each one pays for {1}.)\n" +
        "Return up to two target creatures to their owners' hands. Draw two cards."

    waterbendCost(5)

    spell {
        targets(TargetFilter.Creature, count = 2, optional = true)
        effect = Effects.ForEachTarget(Effects.ReturnToHand(EffectTarget.ContextTarget(0))) then Effects.DrawCards(2)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "227"
        artist = "Rose Benjamin"
        flavorText = "\"The key is getting the wrist movement right.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/8/f8783863-699b-4362-a211-7db7ab8f36ad.jpg?1783904782"
        ruling("2025-10-02", "You can tap any untapped creature or artifact you control to pay a waterbend cost, even one you haven't controlled continuously since the beginning of your most recent turn.")
        ruling("2025-10-02", "If a waterbend cost is part of the total cost to cast a spell or activate an ability, you may tap an untapped artifact or creature you control rather than pay one generic mana in that total cost any number of times up to a maximum of the amount of generic mana in the waterbend component of that total cost.")
        ruling("2025-10-02", "\"Waterbend [cost]\" means \"Pay [cost]. For each generic mana in that cost, you may tap an untapped artifact or creature you control rather than pay that mana.\"")
        ruling("2025-10-02", "Even if the cost of the spell or ability that waterbend is part of increases or decreases, you still may only tap artifacts or creatures to pay for costs up to the amount of the generic mana in the waterbend cost.")
        ruling("2025-10-02", "If an artifact or creature you control has a mana ability with {T} in the cost, activating that ability while casting a spell or activating an ability with waterbend will result in the artifact or creature being tapped before you pay the spell's costs. You won't be able to tap it again for waterbend. Similarly, if you sacrifice an artifact or creature to activate a mana ability to pay a cost with waterbend, that artifact or creature won't be on the battlefield when you pay the spell's costs, so you won't be able to tap it for waterbend.")
    }
}
