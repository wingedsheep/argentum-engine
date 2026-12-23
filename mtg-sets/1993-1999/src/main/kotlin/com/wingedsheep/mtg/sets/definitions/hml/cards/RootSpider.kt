package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RootSpider = card("Root Spider") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Spider"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature blocks, it gets +1/+0 and gains first strike until end of turn."

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "94"
        artist = "Mike Kimble"
        flavorText = "\"They're not half as fierce if they don't see you coming.\"\n—Devin, Faerie Noble"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/407d67b0-d496-401b-8844-8e3ea2fd2046.jpg?1783947277"
    }
}
