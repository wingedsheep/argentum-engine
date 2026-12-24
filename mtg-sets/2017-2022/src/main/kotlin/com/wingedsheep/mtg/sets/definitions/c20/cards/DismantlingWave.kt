package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DismantlingWave = card("Dismantling Wave") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "For each opponent, destroy up to one target artifact or enchantment that player controls.\n" +
        "Cycling {6}{W}{W} ({6}{W}{W}, Discard this card: Draw a card.)\n" +
        "When you cycle this card, destroy all artifacts and enchantments."

    spell {
        targets(
            TargetFilter(GameObjectFilter.ArtifactOrEnchantment.opponentControls()),
            optional = true,
            dynamicMaxCount = DynamicAmounts.playerCount(Player.EachOpponent),
            differentControllers = true,
        )
        effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0)))
    }

    keywordAbility(KeywordAbility.cycling("{6}{W}{W}"))

    triggeredAbility {
        trigger = Triggers.self.isCycled()
        effect = Effects.DestroyAll(GameObjectFilter.ArtifactOrEnchantment)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Raoul Vitale"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9db4c1ec-ddd6-4443-8d93-8628e67aa6bb.jpg?1783931228"
        ruling("2020-04-17", "Some cards with cycling have an ability that triggers when you cycle them, and some cards have an ability that triggers whenever you cycle any card. These triggered abilities resolve before you draw from the cycling ability.")
        ruling("2020-04-17", "Triggered abilities from cycling a card and the cycling ability itself aren't spells. Effects that interact with spells (such as that of Cancel) won't affect them.")
        ruling("2020-04-17", "You can cycle a card even if it has a triggered ability from cycling that won't have a legal target. This is because the cycling ability and the triggered ability are separate. This also means that if either ability is countered (with Disallow, for example), the other ability will still resolve.")
    }
}
