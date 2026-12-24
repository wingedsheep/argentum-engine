package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FledglingDjinn = card("Fledgling Djinn") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Djinn"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "At the beginning of your upkeep, this creature deals 1 damage to you."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.You))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "69"
        artist = "Thomas Gianni"
        flavorText = "\"The young can be quite dangerous. Trust me, I should know.\"\n—Ertai, wizard adept"
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b0fdf2a-d6d2-42da-8f41-0f67dd0bf4d2.jpg?1783946734"
    }
}
