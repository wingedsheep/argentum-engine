package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RuthlessWaterbender = card("Ruthless Waterbender") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Soldier Ally"
    power = 1
    toughness = 3
    oracleText = "Waterbend {2}: This creature gets +1/+1 until end of turn. Activate only during your turn. (While " +
        "paying a waterbend cost, you can tap your artifacts and creatures to help. Each one pays for {1}.)"

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
        hasWaterbend = true
        restrictions = listOf(ActivationRestriction.OnlyDuringYourTurn)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "110"
        artist = "Tubaki Halsame"
        flavorText = "\"If the Fire Nation thinks they can invade my home, it'll be the last mistake they ever make.\""
        imageUri = "https://cards.scryfall.io/normal/front/8/6/864f3e70-d56b-4419-8e1c-80a672f28a72.jpg?1783904823"
        ruling("2025-10-02", "If a waterbend cost is part of the total cost to cast a spell or activate an ability, you may tap an untapped artifact or creature you control rather than pay one generic mana in that total cost any number of times up to a maximum of the amount of generic mana in the waterbend component of that total cost.")
        ruling("2025-10-02", "If an artifact or creature you control has a mana ability with {T} in the cost, activating that ability while casting a spell or activating an ability with waterbend will result in the artifact or creature being tapped before you pay the spell's costs. You won't be able to tap it again for waterbend. Similarly, if you sacrifice an artifact or creature to activate a mana ability to pay a cost with waterbend, that artifact or creature won't be on the battlefield when you pay the spell's costs, so you won't be able to tap it for waterbend.")
        ruling("2025-10-02", "You can tap any untapped creature or artifact you control to pay a waterbend cost, even one you haven't controlled continuously since the beginning of your most recent turn.")
        ruling("2025-10-02", "Even if the cost of the spell or ability that waterbend is part of increases or decreases, you still may only tap artifacts or creatures to pay for costs up to the amount of the generic mana in the waterbend cost.")
        ruling("2025-10-02", "\"Waterbend [cost]\" means \"Pay [cost]. For each generic mana in that cost, you may tap an untapped artifact or creature you control rather than pay that mana.\"")
    }
}
