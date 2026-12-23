package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CinderWall = card("Cinder Wall") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Wall"
    power = 3
    toughness = 3
    oracleText = "Defender\n" +
        "When this creature blocks, destroy it at end of combat."

    keywords(Keyword.DEFENDER)
    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.Destroy(EffectTarget.Self)
        )
        description = "When this creature blocks, destroy it at end of combat."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "94"
        artist = "Randy Gallegos"
        flavorText = "\"Easy. All ya gotta do is push somebody into it.\"\n—Squee, goblin cabin hand, scouting report"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6c1e429c-2e66-4363-b50a-b12b72efa060.jpg?1783946728"
    }
}
