package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Decimate {2}{R}{G}
 * Sorcery
 *
 * Destroy target artifact, target creature, target enchantment, and target land.
 * (You can't cast this spell unless you have legal choices for all its targets.)
 */
val Decimate = card("Decimate") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Sorcery"
    oracleText = "Destroy target artifact, target creature, target enchantment, and target land. " +
        "(You can't cast this spell unless you have legal choices for all its targets.)"

    spell {
        target(TargetFilter.Artifact)
        target(TargetFilter.Creature)
        target(TargetFilter.Enchantment)
        target(TargetFilter.Land)
        effect = Effects.Pipeline {
            destroy(gather(CardSource.ChosenTargets))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "287"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/912c398a-e49a-4399-ac41-7b1d4328a59d.jpg?1783945206"
        flavorText = "\"Anyone can admire creation. Only a barbarian sees the beauty in demolition.\"\n—Kamahl, pit fighter"
    }
}
