package com.wingedsheep.mtg.sets.definitions.eve.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Indigo Faerie
 * {1}{U}
 * Creature — Faerie Wizard
 * 1/1
 * Flying
 * {U}: Target permanent becomes blue in addition to its other colors until end of turn.
 *
 * The colour change is additive ([Effects.AddColor], a layer-5 floating effect that keeps the
 * target's other colours); a colourless permanent simply becomes blue, and a later colour-setting
 * effect overwrites it by timestamp, as the rulings describe.
 */
val IndigoFaerie = card("Indigo Faerie") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Faerie Wizard"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "{U}: Target permanent becomes blue in addition to its other colors until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{U}")
        val permanent = target(TargetFilter.Permanent)
        effect = Effects.AddColor(Color.BLUE, permanent, Duration.EndOfTurn)
        description = "{U}: Target permanent becomes blue in addition to its other colors until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "24"
        artist = "Steve Prescott"
        flavorText = "\"You should see your face right now.\""
        imageUri = "https://cards.scryfall.io/normal/front/6/2/62e6e481-a050-4515-a557-d59ba6136ff6.jpg?1783942690"
        ruling("2008-08-01", "This ability doesn't overwrite any previous colors. Rather, it adds another color.")
        ruling("2008-08-01", "If something affected by Indigo Faerie's ability is normally colorless, it will simply be blue. It won't be both blue and colorless.")
        ruling("2008-08-01", "After Indigo Faerie's ability resolves, an effect that changes the affected permanent's colors will overwrite Indigo Faerie's effect. For example, if Indigo Faerie's ability is activated on Llanowar Elves, the Elves will be blue and green; if Aphotic Wisps is then cast on the same creature, it'll be just black.")
    }
}
