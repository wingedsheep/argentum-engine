package com.wingedsheep.mtg.sets.definitions.tmc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ManholeCover = card("Manhole Cover") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Flash (You may cast this spell any time you could cast an instant.)\n" +
        "When this artifact enters, target creature gains indestructible until end of turn. (Damage and effects that say \"destroy\" don't destroy it.)\n" +
        "{2}, Sacrifice this artifact: Target player draws a card."

    keywords(Keyword.FLASH)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.GrantKeyword(Keyword.INDESTRUCTIBLE, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.SacrificeSelf)
        val t = target(Targets.Player)
        effect = Effects.DrawCards(1, t)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "130"
        artist = "Anthony Devine"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5eeb4a0e-20d4-461b-954e-ef65c8612f68.jpg?1783904132"
    }
}
