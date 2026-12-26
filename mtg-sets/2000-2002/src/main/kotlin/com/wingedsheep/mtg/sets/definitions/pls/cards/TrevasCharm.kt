package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TrevasCharm = card("Treva's Charm") {
    manaCost = "{G}{W}{U}"
    colorIdentity = "WUG"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Destroy target enchantment.\n" +
        "• Exile target attacking creature.\n" +
        "• Draw a card, then discard a card."

    spell {
        modal(chooseCount = 1) {
            mode("Destroy target enchantment") {
                val t = target(TargetFilter.Enchantment)
                effect = Effects.Destroy(t)
            }
            mode("Exile target attacking creature") {
                val t = target(TargetFilter.AttackingCreature)
                effect = Effects.Exile(t)
            }
            mode("Draw a card, then discard a card") {
                effect = Effects.DrawCards(1) then Effects.Discard(1, EffectTarget.Controller)
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "129"
        artist = "David Martin"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72acb67d-01cb-4fde-8b0b-199e8d1e396a.jpg?1783945601"
    }
}
