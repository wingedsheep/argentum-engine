package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Reach of Branches — Morningtide #132
 * {4}{G} · Kindred Instant — Treefolk
 *
 * Create a 2/5 green Treefolk Shaman creature token.
 * Whenever a Forest you control enters, you may return this card from your graveyard to your hand.
 *
 * The recursion reads *Forest the land type* (ruling), so any land with the Forest subtype counts;
 * the trigger only functions from the graveyard.
 */
val ReachOfBranches = card("Reach of Branches") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Kindred Instant — Treefolk"
    oracleText = "Create a 2/5 green Treefolk Shaman creature token.\nWhenever a Forest you control " +
        "enters, you may return this card from your graveyard to your hand."

    spell {
        effect = Effects.CreateToken(
            power = 2,
            toughness = 5,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Treefolk", "Shaman"),
            imageUri = "https://cards.scryfall.io/normal/front/5/5/55c82ec9-692e-48eb-9337-c350fe815a3e.jpg?1783942773",
        )
    }

    triggeredAbility {
        trigger = Triggers.a(Filters.ForestCard.youControl()).enters()
        triggerZone = Zone.GRAVEYARD
        effect = Effects.May(Effects.ReturnToHandFromGraveyard(EffectTarget.Self))
        description = "Whenever a Forest you control enters, you may return this card from your " +
            "graveyard to your hand."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "132"
        artist = "Scott Hampton"
        flavorText = "Growth has no limits."
        imageUri = "https://cards.scryfall.io/normal/front/7/4/74e2215c-fdc0-4135-83ef-ddf4151318ba.jpg?1783942777"
        ruling(
            "2024-06-07",
            "This cards was originally printed with the \"tribal\" card type. That card type has been " +
                "replaced with \"kindred\". This change does not affect the gameplay function of this card."
        )
        ruling(
            "2008-04-01",
            "The triggered ability will trigger whenever any land with the subtype Forest enters under " +
                "your control, not just one named Forest."
        )
        ruling(
            "2008-04-01",
            "If Reach of Branches leaves your graveyard before its triggered ability resolves, the " +
                "ability will have no effect, even if the card returns to your graveyard before then."
        )
    }
}
