package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule

val TheFaceOfBoe = card("The Face of Boe") {
    manaCost = "{1}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Alien Advisor"
    power = 0
    toughness = 4
    oracleText = "{T}: You may cast a spell with suspend from your hand. If you do, pay its suspend cost rather " +
        "than its mana cost. Activate only as a sorcery."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.Pipeline {
            val suspended = chooseUpTo(1, gather(Zone.HAND), filter = GameObjectFilter.Any.withKeyword(Keyword.SUSPEND))
            run(Effects.CastForSuspendCost(suspended))
        }
        timing = TimingRule.SorcerySpeed
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "126"
        artist = "Greg Staples"
        flavorText = "\"You are not alone.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b207088-b63c-4d9f-9a42-377736855101.jpg?1783914636"
        ruling("2023-10-13", "You cast the spell immediately as The Face of Boe's ability resolves.")
    }
}
