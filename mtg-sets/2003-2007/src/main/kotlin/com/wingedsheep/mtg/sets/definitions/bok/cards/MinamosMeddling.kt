package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MinamosMeddling = card("Minamo's Meddling") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Counter target spell. That spell's controller reveals their hand, then discards each card with the same name as a card spliced onto that spell."

    spell {
        val spell = target(TargetFilter.SpellOnStack)
        val controller = Player.ControllerOf("target spell", spell)
        effect = Effects.CounterSpell() then Effects.RevealHand(EffectTarget.PlayerRef(controller)) then Effects.Pipeline {
            val matches = gather(Zone.HAND, controller, GameObjectFilter.Any.sharingNameWithCardSplicedOnto(spell))
            discard(matches, controller)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "42"
        artist = "Alex Horley-Orlandelli"
        flavorText = "Like storm water through the segments of bamboo, the spell followed the links of magic. Then it destroyed them."
        imageUri = "https://cards.scryfall.io/normal/front/5/0/502c4aca-98f8-4c7d-89fd-ee42c938fac7.jpg?1783944206"
    }
}
