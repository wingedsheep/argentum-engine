package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity


/**
 * Sungrass Egg
 * {1}
 * Artifact
 * {2}, {T}, Sacrifice this artifact: Add {G}{W}. Draw a card.
 *
 * Not a mana ability. CR 605.1a (August 7, 2026) disqualifies an activated ability whose cost or
 * effect moves a card to or from a library, so the draw makes this an ordinary activated ability:
 * it uses the stack, can be responded to, and can't be activated while paying a cost. Before that
 * update the whole ability resolved mid-payment and the drawn card stayed unseen until the spell
 * being cast was finished.
 */
val SungrassEgg = card("Sungrass Egg") {
    manaCost = "{1}"
    colorIdentity = "WG"
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Sacrifice this artifact: Add {G}{W}. Draw a card. (Activate only as an instant.)"
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.AddMana(Color.GREEN, 1) then Effects.AddMana(Color.WHITE, 1) then
            Effects.DrawCards(1)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "311"
        artist = "David Martin"
        flavorText = "\"Has your peaceful nature led you on a crusade?\"\n—Watnik, master glassblower"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70e888f9-c583-478a-9ef0-2e89db8a8dbb.jpg"
    }
}
