package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GiantSpaceAmoeba = card("Giant Space Amoeba") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Germ"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever this creature attacks, target creature defending player controls gets -3/-0 until end of " +
        "turn, then create a token that's a copy of this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val t = target(TargetFilter.Creature.defendingPlayerControls())
        effect = Effects.ModifyStats(-3, 0, t) then Effects.CreateTokenCopyOfSelf()
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "43"
        artist = "Arthur Haas"
        flavorText = "\"It is logical to assume that something within this zone absorbs all forms of energy.\"\n—Mr. Spock"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92791a77-c508-4411-8d5d-abc5c9f881a2.jpg?1793281203"
        ruling("2026-10-07", "Similarly, if the ability does trigger, but the target creature is an illegal target as the ability tries to resolve, the ability won't resolve and none of its effects will happen. You won't create a token copy in that case either.")
        ruling("2026-10-07", "If the defending player doesn't control any creatures, Giant Space Amoeba's triggered ability won't be put onto the stack. None of its effects will happen, and you won't create a token copy of it.")
        ruling("2026-10-07", "In the unusual case where Giant Space Amoeba becomes a copy of something else while its last ability is on the stack but before it resolves, the token will enter as a copy of whatever Giant Space Amoeba is copying.")
        ruling("2026-10-07", "The token doesn't copy whether Giant Space Amoeba is tapped or untapped, whether it has any counters on it or Auras attached to it, or any non-copy effects that have changed its types, color, and so on.")
        ruling("2026-10-07", "If Giant Space Amoeba leaves the battlefield before its last ability resolves, the token will still enter as a copy of Giant Space Amoeba, using its copiable values from when it was last on the battlefield.")
        ruling("2026-10-07", "The token copy will have Giant Space Amoeba's abilities, including the ability that creates token copies of itself.")
    }
}
