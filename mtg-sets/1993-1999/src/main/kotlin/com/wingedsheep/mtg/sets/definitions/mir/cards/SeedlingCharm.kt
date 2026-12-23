package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SeedlingCharm = card("Seedling Charm") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Return target Aura attached to a creature to its owner's hand.\n" +
        "• Regenerate target green creature.\n" +
        "• Target creature gains trample until end of turn."

    spell {
        modal(chooseCount = 1) {
            mode("Return target Aura attached to a creature to its owner's hand") {
                val aura = target(TargetFilter(
                    GameObjectFilter.Enchantment.withSubtype("Aura").attachedTo(GameObjectFilter.Creature)
                ))
                effect = Effects.ReturnToHand(aura)
            }
            mode("Regenerate target green creature") {
                val creature = target(TargetFilter(GameObjectFilter.Creature.withColor(Color.GREEN)))
                effect = Effects.Regenerate(creature)
            }
            mode("Target creature gains trample until end of turn") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.GrantKeyword(Keyword.TRAMPLE, creature)
            }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "240"
        artist = "Stuart Griffin"
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e42746e1-f422-4453-a860-3993d5796479.jpg?1783947060"
    }
}
