package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val QuicksilverBehemoth = card("Quicksilver Behemoth") {
    manaCost = "{6}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Beast"
    power = 4
    toughness = 5
    oracleText = "Affinity for artifacts (This spell costs {1} less to cast for each artifact you control.)\n" +
        "When this creature attacks or blocks, return it to its owner's hand at end of combat. (Return it " +
        "only if it's on the battlefield.)"

    keywordAbility(KeywordAbility.Affinity(CardType.ARTIFACT))

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.attacks(), Triggers.self.blocks())
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.ReturnToHand(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "30"
        artist = "Anthony S. Waters & Cara Mitten"
        imageUri = "https://cards.scryfall.io/normal/front/6/4/645bfe2d-845b-4cf3-88b6-b2b62b8531e4.jpg?1783944447"
    }
}
