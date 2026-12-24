package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player

val BondersOrnament = card("Bonder's Ornament") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{T}: Add one mana of any color.\n" +
        "{4}, {T}: Each player who controls a permanent named Bonder's Ornament draws a card."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddManaOfChoice()
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{4}"), Costs.Tap)
        effect = Effects.ForEachPlayer(
            Player.Each,
            Effects.If(
                condition = Conditions.YouControl(GameObjectFilter.Permanent.named("Bonder's Ornament")),
                then = Effects.DrawCards(1),
            ),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "67"
        artist = "Lindsey Look"
        flavorText = "\"Found families deserve a family crest too.\"\n—Kinnan, bonder prodigy"
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5afe425c-50a7-4d29-ac14-0edb094fc770.jpg?1783931207"
        ruling("2020-04-17", "If one player controls more than one Bonder’s Ornament, that player draws just one card while resolving its second ability.")
    }
}
