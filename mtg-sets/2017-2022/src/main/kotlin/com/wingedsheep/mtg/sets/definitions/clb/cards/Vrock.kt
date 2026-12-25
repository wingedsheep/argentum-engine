package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Vrock = card("Vrock") {
    manaCost = "{3}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Bird Demon"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Toxic Spores — At the beginning of your end step, if a permanent you controlled left the " +
        "battlefield this turn, each opponent loses 3 life."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        interveningIf = Conditions.YouHadPermanentLeaveBattlefieldThisTurn
        effect = Effects.LoseLife(3, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "157"
        artist = "Dave Kendall"
        flavorText = "\"Don't try to bribe them. They'll take your gold *and* your liver.\"\n—Volo's field notes"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/5111905c-3d19-4a06-b8c6-a253260b5d24.jpg?1783922748"
    }
}
