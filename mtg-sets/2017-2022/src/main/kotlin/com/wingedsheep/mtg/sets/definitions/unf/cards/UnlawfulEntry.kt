package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.model.StickerKind
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UnlawfulEntry = card("Unlawful Entry") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Target creature gets +1/+0 and gains flying until end of turn.\n" +
        "Whenever you put an art sticker on a creature, you may return this card from your graveyard to your hand."

    spell {
        val creature = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 0, creature) then Effects.GrantKeyword(Keyword.FLYING, creature)
    }

    triggeredAbility {
        trigger = Triggers.you.placesSticker(StickerKind.ART, onCreature = true)
        triggerZone = Zone.GRAVEYARD
        optional = true
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "62"
        artist = "Francis Tneh"
        flavorText = "\"Glaxxar, Security Bot 254 has wandered off. After lunch, throw on a spacesuit and go find it.\"\n—Truss, chief engineer"
        imageUri = "https://cards.scryfall.io/normal/front/4/0/402a29c1-1270-4a2a-8099-4c489e3c1adf.jpg?1783920588"
    }
}
