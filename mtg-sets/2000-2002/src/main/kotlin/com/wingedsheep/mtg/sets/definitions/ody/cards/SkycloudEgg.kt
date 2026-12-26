package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity


/**
 * Skycloud Egg
 * {1}
 * Artifact
 * {2}, {T}, Sacrifice this artifact: Add {W}{U}. Draw a card.
 *
 * Not a mana ability. CR 605.1a (August 7, 2026) disqualifies an activated ability whose cost or
 * effect moves a card to or from a library, so the draw makes this an ordinary activated ability:
 * it uses the stack, can be responded to, and can't be activated while paying a cost. Before that
 * update the whole ability resolved mid-payment and the drawn card stayed unseen until the spell
 * being cast was finished.
 */
val SkycloudEgg = card("Skycloud Egg") {
    manaCost = "{1}"
    colorIdentity = "WU"
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Sacrifice this artifact: Add {W}{U}. Draw a card. (Activate only as an instant.)"
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.AddMana(Color.WHITE, 1) then Effects.AddMana(Color.BLUE, 1) then Effects.DrawCards(1)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "309"
        artist = "David Martin"
        flavorText = "\"Have your dreams of a better society become an obsession?\"\n—Watnik, master glassblower"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e588cc41-4b86-4e93-94e8-dd765b27ab63.jpg"
    }
}
