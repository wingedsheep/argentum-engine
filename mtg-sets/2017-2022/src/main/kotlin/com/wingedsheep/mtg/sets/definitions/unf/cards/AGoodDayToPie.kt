package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AGoodDayToPie = card("A Good Day to Pie") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Tap up to two target creatures.\n" +
        "Whenever you put a name sticker on a creature, you may return this card from your graveyard to your hand."

    spell {
        targets(TargetFilter.Creature, count = 2, optional = true)
        effect = Effects.TapEachTarget()
    }

    triggeredAbility {
        trigger = Triggers.you.placesSticker(StickerKind.NAME, onCreature = true)
        triggerZone = Zone.GRAVEYARD
        optional = true
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "12"
        artist = "Zoltan Boros"
        flavorText = "\"What could be funnier than one big pie to the face? Unless . . . no. Could it be that simple?\"\n—Pietra, Crafter of Clowns"
        imageUri = "https://cards.scryfall.io/normal/front/9/c/9cc2b6b4-399d-411a-a057-8dd1fff0d3b7.jpg?1783920614"
    }
}
