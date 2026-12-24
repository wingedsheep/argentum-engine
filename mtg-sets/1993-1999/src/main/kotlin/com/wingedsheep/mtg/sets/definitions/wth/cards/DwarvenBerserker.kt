package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DwarvenBerserker = card("Dwarven Berserker") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf Berserker"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature becomes blocked, it gets +3/+0 and gains trample until end of turn."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.ModifyStats(3, 0, EffectTarget.Self) then
            Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.Self)
        description = "Whenever this creature becomes blocked, it gets +3/+0 and gains trample until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "97"
        artist = "Douglas Shuler"
        flavorText = "\"I may be small, but I can kick *your* butt.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7bc734e9-fb09-4094-94b6-76c0458649e9.jpg?1783946727"
    }
}
