package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ThatWhichWasTaken = card("That Which Was Taken") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Legendary Artifact"
    oracleText = "{4}, {T}: Put a divinity counter on target permanent other than That Which Was Taken.\n" +
        "Each permanent with a divinity counter on it has indestructible."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        val t = target(TargetFilter.Permanent.other())
        effect = Effects.AddCounters(CounterType.DIVINITY, 1, t)
    }

    staticAbility {
        ability = GrantKeyword(
            Keyword.INDESTRUCTIBLE,
            GroupFilter(GameObjectFilter.Permanent.withCounter(CounterType.DIVINITY))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "162"
        artist = "Adam Rex"
        flavorText = "\"This god held prisoner in human hands has put all humanity in the hands of angry gods.\"\n—Masako the Humorless"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d80c84ad-171f-42c3-94b4-a9fe25b877e7.jpg?1783944177"
        ruling("2005-02-01", "The divinity counters created by That Which Was Taken are the same type of counter as those used by the Myojin creatures in the Champions of Kamigawa set.")
        ruling("2013-07-01", "Permanents with divinity counters on them have indestructible only while That Which Was Taken is on the battlefield.")
        ruling("2014-02-01", "One That Which Was Taken can put divinity counters on another That Which Was Taken.")
    }
}
