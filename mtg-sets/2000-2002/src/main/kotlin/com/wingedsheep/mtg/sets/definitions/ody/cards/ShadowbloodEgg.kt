package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity


/**
 * Shadowblood Egg
 * {1}
 * Artifact
 * {2}, {T}, Sacrifice this artifact: Add {B}{R}. Draw a card.
 *
 * Not a mana ability. CR 605.1a (August 7, 2026) disqualifies an activated ability whose cost or
 * effect moves a card to or from a library, so the draw makes this an ordinary activated ability:
 * it uses the stack, can be responded to, and can't be activated while paying a cost. Before that
 * update the whole ability resolved mid-payment and the drawn card stayed unseen until the spell
 * being cast was finished.
 */
val ShadowbloodEgg = card("Shadowblood Egg") {
    manaCost = "{1}"
    colorIdentity = "BR"
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Sacrifice this artifact: Add {B}{R}. Draw a card. (Activate only as an instant.)"
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.AddMana(Color.BLACK, 1) then Effects.AddMana(Color.RED, 1) then Effects.DrawCards(1)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "308"
        artist = "David Martin"
        flavorText = "\"Does your passion for power consume your soul?\"\n—Watnik, master glassblower"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/044bbf15-e71d-4f47-bac3-bba8021118bd.jpg"
    }
}
