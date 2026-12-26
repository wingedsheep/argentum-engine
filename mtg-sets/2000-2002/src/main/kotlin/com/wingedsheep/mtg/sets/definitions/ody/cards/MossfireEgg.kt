package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity


/**
 * Mossfire Egg
 * {1}
 * Artifact
 * {2}, {T}, Sacrifice this artifact: Add {R}{G}. Draw a card.
 *
 * Not a mana ability. CR 605.1a (August 7, 2026) disqualifies an activated ability whose cost or
 * effect moves a card to or from a library, so the draw makes this an ordinary activated ability:
 * it uses the stack, can be responded to, and can't be activated while paying a cost. Before that
 * update the whole ability resolved mid-payment and the drawn card stayed unseen until the spell
 * being cast was finished.
 */
val MossfireEgg = card("Mossfire Egg") {
    manaCost = "{1}"
    colorIdentity = "RG"
    typeLine = "Artifact"
    oracleText = "{2}, {T}, Sacrifice this artifact: Add {R}{G}. Draw a card. (Activate only as an instant.)"
    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.AddMana(Color.RED, 1) then Effects.AddMana(Color.GREEN, 1) then Effects.DrawCards(1)
    }
    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "304"
        artist = "David Martin"
        flavorText = "\"Can you feel your instincts overwhelm your reason?\"\n—Watnik, master glassblower"
        imageUri = "https://cards.scryfall.io/normal/front/1/f/1fd66433-b0e9-453d-9a27-ea0efb158dac.jpg"
    }
}
