package com.wingedsheep.mtg.sets.definitions.c17.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MagusOfTheMind = card("Magus of the Mind") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Wizard"
    power = 4
    toughness = 5
    oracleText = "{U}, {T}, Sacrifice this creature: Shuffle your library, then exile the top X cards, where X is " +
        "one plus the number of spells cast this turn. Until end of turn, you may play lands and cast " +
        "spells from among cards exiled this way without paying their mana costs."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap, Costs.SacrificeSelf)
        effect = Effects.ShuffleLibrary() then Effects.Pipeline {
            val x = DynamicAmounts.spellsCastThisTurn(Player.Each) + 1
            val top = gather(CardSource.TopOfLibrary(x))
            val exiled = moveTracked(top, CardDestination.ToZone(Zone.EXILE))
            run(Effects.ForEachInCollection(exiled, Effects.GrantFreeCastTargetFromExile(EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "12"
        artist = "John Stanko"
        flavorText = "\"I'll show you what you truly desire.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34a0d8a1-8564-4d4a-9390-06a06312e668.jpg?1783935947"
        ruling("2017-08-25", "If you cast a card “without paying its mana cost,” you can’t pay any alternative costs. You can, however, pay additional costs. If the card has any mandatory additional costs, such as that of Tormenting Voice, those must be paid to cast the card.")
        ruling("2017-08-25", "Any of the cards you don’t play will remain in exile.")
        ruling("2017-08-25", "If the card has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2017-08-25", "You must follow the normal timing permissions and restrictions for cards you cast this way.")
        ruling("2017-08-25", "If no spells have been cast in the turn you activate Magus of the Mind’s ability, X is one.")
        ruling("2017-08-25", "You may play a land exiled this way only if you have an available land play this turn.")
    }
}
